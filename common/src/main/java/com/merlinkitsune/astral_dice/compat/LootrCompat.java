package com.merlinkitsune.astral_dice.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Optional reflection bridge for Lootr across 1.20.1 (0.7.x), 1.21.1 (1.11.x), and 26.1.2 (1.23.x).
 * Avoids any compile-time dependency on Lootr while resolving exact per-player container identities
 * and skipping Lootr's no-op {@code unpackLootTable} on backing block entities/entities.
 */
public final class LootrCompat {
    public record Target(BlockPos pos, UUID entityId) {}

    private static volatile Hooks hooks;

    private LootrCompat() {}

    public static boolean isLootrContainer(Object obj) {
        if (obj == null) return false;
        return hooks().isLootrObject(obj);
    }

    public static boolean isLootrInventory(Container container) {
        if (container == null) return false;
        return hooks().isLootrInventory(container);
    }

    /**
     * Resolves the backing block position or entity UUID for a Lootr container during either
     * {@code LootTable.fill} or {@code PlayerContainerEvent.Close}.
     */
    public static Target resolveTarget(Level level, Container container) {
        if (container == null) return null;
        return hooks().resolveTarget(level, container);
    }

    private static Hooks hooks() {
        Hooks current = hooks;
        if (current == null) {
            synchronized (LootrCompat.class) {
                current = hooks;
                if (current == null) {
                    current = Hooks.probe();
                    hooks = current;
                }
            }
        }
        return current;
    }

    private static Class<?> findClass(String name) {
        try {
            return Class.forName(name, false, LootrCompat.class.getClassLoader());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findMethod(Class<?> owner, String name, Class<?>... params) {
        if (owner == null) return null;
        try {
            return owner.getMethod(name, params);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invoke(Method method, Object target, Object... args) {
        if (method == null) return null;
        try {
            return method.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class Hooks {
        private final Class<?>[] containerClasses;
        private final Class<?>[] inventoryClasses;

        // 1.20.1: noobanidus.mods.lootr.api.inventory.ILootrInventory
        private final Class<?> inv120;
        private final Method inv120Entity;
        private final Method inv120Pos;

        // 1.21.1: DefaultLootFiller.getFillerState() -> provider() -> ILootrInfo; LootrInventory.getInfo() -> ILootrInfo
        private final Method filler121State;
        private final Method filler121Container;
        private final Method filler121Provider;
        private final Class<?> inv121;
        private final Method inv121GetInfo;
        private final Method info121IsEntity;
        private final Method info121Uuid;
        private final Method info121Pos;

        // 26.1.2: DefaultLootFiller.getFillerState() -> provider() -> ILootrData; LootrInventory.getInventoryStore().getData() -> ILootrData
        private final Method filler26State;
        private final Method filler26Container;
        private final Method filler26Provider;
        private final Class<?> inv26;
        private final Method inv26GetStore;
        private final Method store26GetData;
        private final Method data26GetType;
        private final Method type26IsEntity;
        private final Method data26Id;
        private final Method data26Pos;

        private Hooks() {
            Class<?> be120 = findClass("noobanidus.mods.lootr.api.blockentity.ILootBlockEntity");
            Class<?> cart120 = findClass("noobanidus.mods.lootr.api.entity.ILootCart");
            Class<?> beModern = findClass("noobanidus.mods.lootr.common.api.data.blockentity.ILootrBlockEntity");
            Class<?> entityModern = findClass("noobanidus.mods.lootr.common.api.data.entity.ILootrEntity");

            this.inv120 = findClass("noobanidus.mods.lootr.api.inventory.ILootrInventory");
            this.inv121 = findClass("noobanidus.mods.lootr.common.api.data.inventory.ILootrInventory");
            this.inv26 = findClass("noobanidus.mods.lootr.common.api.interfaces.inventory.ILootrInventory");

            this.containerClasses = compact(be120, cart120, beModern, entityModern, inv120, inv121, inv26);
            this.inventoryClasses = compact(inv120, inv121, inv26);

            // 1.20.1 hooks
            this.inv120Entity = findMethod(inv120, "getEntity", Level.class);
            this.inv120Pos = findMethod(inv120, "getPos");

            // 1.21.1 hooks
            Class<?> filler121 = findClass("noobanidus.mods.lootr.common.api.data.DefaultLootFiller");
            Class<?> state121 = findClass("noobanidus.mods.lootr.common.api.data.LootFiller$LootFillerState");
            Class<?> info121 = findClass("noobanidus.mods.lootr.common.api.data.ILootrInfo");
            Class<?> lootrInvClass = findClass("noobanidus.mods.lootr.common.data.LootrInventory");
            this.filler121State = findMethod(filler121, "getFillerState");
            this.filler121Container = findMethod(state121, "container");
            this.filler121Provider = findMethod(state121, "provider");
            this.inv121GetInfo = inv121 != null ? findMethod(lootrInvClass, "getInfo") : null;
            this.info121IsEntity = findMethod(info121, "isEntity");
            this.info121Uuid = findMethod(info121, "getInfoUUID");
            this.info121Pos = findMethod(info121, "getInfoPos");

            // 26.1.2 hooks
            Class<?> filler26 = findClass("noobanidus.mods.lootr.common.api.filler.DefaultLootFiller");
            Class<?> state26 = findClass("noobanidus.mods.lootr.common.api.filler.ILootFiller$LootFillerState");
            Class<?> data26 = findClass("noobanidus.mods.lootr.common.api.data.ILootrData");
            Class<?> store26 = findClass("noobanidus.mods.lootr.common.api.data.ILootrInventoryStore");
            Class<?> type26 = findClass("noobanidus.mods.lootr.common.api.interfaces.type.ILootrType");
            this.filler26State = findMethod(filler26, "getFillerState");
            this.filler26Container = findMethod(state26, "container");
            this.filler26Provider = findMethod(state26, "provider");
            this.inv26GetStore = inv26 != null ? findMethod(lootrInvClass, "getInventoryStore") : null;
            this.store26GetData = findMethod(store26, "getData");
            this.data26GetType = findMethod(data26, "getDataType");
            this.type26IsEntity = findMethod(type26, "isEntity");
            this.data26Id = findMethod(data26, "getDataId");
            this.data26Pos = findMethod(data26, "getDataPos");
        }

        private static Hooks probe() {
            return new Hooks();
        }

        private static Class<?>[] compact(Class<?>... candidates) {
            int count = 0;
            for (Class<?> c : candidates) {
                if (c != null) count++;
            }
            Class<?>[] result = new Class<?>[count];
            int idx = 0;
            for (Class<?> c : candidates) {
                if (c != null) result[idx++] = c;
            }
            return result;
        }

        boolean isLootrObject(Object obj) {
            for (Class<?> c : containerClasses) {
                if (c.isInstance(obj)) return true;
            }
            return false;
        }

        boolean isLootrInventory(Container container) {
            for (Class<?> c : inventoryClasses) {
                if (c.isInstance(container)) return true;
            }
            return false;
        }

        Target resolveTarget(Level level, Container container) {
            // 1.21.1: prefer live DefaultLootFiller state when it matches this fill's container.
            if (filler121State != null) {
                Object state = invoke(filler121State, null);
                if (state != null && invoke(filler121Container, state) == container) {
                    Target target = targetFromInfo121(invoke(filler121Provider, state));
                    if (target != null) return target;
                }
            }
            // 26.1.2: prefer live DefaultLootFiller state when it matches this fill's container.
            if (filler26State != null) {
                Object state = invoke(filler26State, null);
                if (state != null && invoke(filler26Container, state) == container) {
                    Target target = targetFromData26(invoke(filler26Provider, state));
                    if (target != null) return target;
                }
            }
            // 1.21.1 menu close / fallback: LootrInventory.getInfo().
            if (inv121 != null && inv121.isInstance(container)) {
                Target target = targetFromInfo121(invoke(inv121GetInfo, container));
                if (target != null) return target;
            }
            // 26.1.2 menu close / fallback: LootrInventory.getInventoryStore().getData().
            if (inv26 != null && inv26.isInstance(container)) {
                Object store = invoke(inv26GetStore, container);
                Target target = targetFromData26(invoke(store26GetData, store));
                if (target != null) return target;
            }
            // 1.20.1 fill & menu close: SpecialChestInventory implements ILootrInventory.
            if (inv120 != null && inv120.isInstance(container)) {
                Object entityObj = level != null ? invoke(inv120Entity, container, level) : null;
                if (entityObj instanceof Entity entity) {
                    return new Target(null, entity.getUUID());
                }
                Object posObj = invoke(inv120Pos, container);
                if (posObj instanceof BlockPos pos) {
                    return new Target(pos, null);
                }
            }
            return null;
        }

        private Target targetFromInfo121(Object info) {
            if (info == null) return null;
            Object isEntity = invoke(info121IsEntity, info);
            if (Boolean.TRUE.equals(isEntity)) {
                Object uuidObj = invoke(info121Uuid, info);
                return uuidObj instanceof UUID uuid ? new Target(null, uuid) : null;
            }
            Object posObj = invoke(info121Pos, info);
            return posObj instanceof BlockPos pos ? new Target(pos, null) : null;
        }

        private Target targetFromData26(Object data) {
            if (data == null) return null;
            Object type = invoke(data26GetType, data);
            Object isEntity = invoke(type26IsEntity, type);
            if (Boolean.TRUE.equals(isEntity)) {
                Object uuidObj = invoke(data26Id, data);
                return uuidObj instanceof UUID uuid ? new Target(null, uuid) : null;
            }
            Object posObj = invoke(data26Pos, data);
            return posObj instanceof BlockPos pos ? new Target(pos, null) : null;
        }
    }
}
