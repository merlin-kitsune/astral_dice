package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchNbt.number;
import static com.merlinkitsune.astral_dice.research.ResearchNbt.text;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.STARLIGHT;

public final class ResearchTrade {
    static final int CHEST_GOAL = 3, ORE_GOAL = 128;
    static final int ORE_GOLD = 0, ORE_DIAMOND = 1, ORE_REDSTONE = 2;
    private static final String[] ORE_KEYS = {"oreGold", "oreDiamond", "oreRedstone"};
    private static final Map<UUID, String> OPEN_CHESTS = new ConcurrentHashMap<>();

    private ResearchTrade() {}

    public static void traded(ServerPlayer player, LivingEntity villager, MerchantOffer offer) {
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null || p.done(1)) return;
        BlockPos pos = villager.blockPosition();
        sale(p, villager.getUUID().toString(), ResearchPlatform.dimension((ServerLevel) villager.level()),
                pos.getX(), pos.getZ(), emeralds(offer.getResult()),
                emeralds(offer.getCostA()) + emeralds(offer.getCostB()));
    }

    private static int emeralds(ItemStack stack) {
        return stack.is(Items.EMERALD) ? stack.getCount() : 0;
    }

    static void sale(Project p, String id, String dimension, int x, int z, int earned, int spent) {
        p.tag().putString("lastVendor", id);
        p.tag().putString("lastDimension", dimension);
        p.set("lastX", x);
        p.set("lastZ", z);
        if (!p.done(1)) recordVendor(p, id, earned, spent);
    }

    private static void recordVendor(Project p, String id, int earned, int spent) {
        CompoundTag vendor = child(child(p.tag(), "vendors"), id);
        if (vendor.contains("passed")) return;
        if (earned > 0) {
            vendor.putInt("sales", Math.min(4, number(vendor, "sales") + 1));
            vendor.putInt("in", Math.min(16, number(vendor, "in") + earned));
        }
        if (spent > 0) {
            vendor.putInt("buys", Math.min(4, number(vendor, "buys") + 1));
            vendor.putInt("out", Math.min(16, number(vendor, "out") + spent));
        }
        if (number(vendor, "sales") == 4 && number(vendor, "buys") == 4
                && number(vendor, "in") == 16 && number(vendor, "out") == 16) {
            vendor.putBoolean("passed", true);
            if (p.increment(1)) p.tag().remove("vendors");
        }
    }

    public static int lastVendor(Project p, String key) {
        if (p.tag().get("vendors") instanceof CompoundTag vendors
                && vendors.get(text(p.tag(), "lastVendor")) instanceof CompoundTag last) return number(last, key);
        return 0;
    }

    public static boolean isAstralItem(ItemStack stack) {
        return !stack.isEmpty() && "astral_dice".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
    }

    public static boolean hasAstralLoot(Container container) {
        if (container == null) return false;
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (isAstralItem(container.getItem(i))) return true;
        }
        return false;
    }

    private static boolean hasAstralLoot(AbstractContainerMenu menu, Player player) {
        for (Slot slot : menu.slots) {
            if (slot.container != player.getInventory() && isAstralItem(slot.getItem())) return true;
        }
        return false;
    }

    public static String blockKey(ServerLevel level, BlockPos pos) {
        return ResearchPlatform.dimension(level) + "/" + pos.asLong();
    }

    public static String entityKey(ServerLevel level, Entity entity) {
        return entityKey(level, entity.getUUID());
    }

    public static String entityKey(ServerLevel level, UUID entityId) {
        return ResearchPlatform.dimension(level) + "/" + entityId;
    }

    public static String containerKey(ServerLevel level, Container container) {
        LootrCompat.Target target = LootrCompat.resolveTarget(level, container);
        if (target != null) {
            String key = targetKey(ResearchPlatform.dimension(level), target);
            if (key != null) return key;
        }
        return container instanceof BlockEntity be ? blockKey(level, be.getBlockPos())
                : container instanceof Entity entity ? entityKey(level, entity) : null;
    }

    static String targetKey(String dimension, LootrCompat.Target target) {
        if (dimension == null || target == null) return null;
        if (target.entityId() != null) return dimension + "/" + target.entityId();
        if (target.pos() != null) return dimension + "/" + target.pos().asLong();
        return null;
    }

    public static void lootChestGenerated(ServerPlayer player, String key, boolean containsAstralLoot) {
        if (!containsAstralLoot || player.isSpectator()) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null) return;
        if (lootChestFound(p, key)) OPEN_CHESTS.put(player.getUUID(), key);
    }

    static boolean lootChestFound(Project p, String key) {
        if (p.done(2) || chestsDone(p) || key == null || key.isEmpty()) return false;
        if (p.tag().get("openedChests") instanceof CompoundTag opened && opened.contains(key)) return false;
        child(p.tag(), "pendingChests").putBoolean(key, true);
        return true;
    }

    public static void reopenPendingChest(ServerPlayer player, String key, String partnerKey) {
        if (player.isSpectator()) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null || p.done(2) || chestsDone(p)) return;
        if (p.tag().get("pendingChests") instanceof CompoundTag pending) {
            String matched = key != null && pending.contains(key) ? key
                    : partnerKey != null && pending.contains(partnerKey) ? partnerKey : null;
            if (matched != null) OPEN_CHESTS.put(player.getUUID(), matched);
        }
    }

    public static void lootChestClosed(ServerPlayer player, AbstractContainerMenu menu) {
        if (menu == player.inventoryMenu) return;
        String key = OPEN_CHESTS.remove(player.getUUID());
        if (key == null || !(menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu)) return;
        if (menu instanceof ChestMenu chest && player.level() instanceof ServerLevel level) {
            Container target = chest.getContainer();
            if (!(target instanceof CompoundContainer)) {
                String actual = containerKey(level, target);
                if (actual != null && !actual.equals(key)) return;
            }
        }
        if (hasAstralLoot(menu, player)) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p != null) lootChestCollected(p, key);
    }

    public static void clearOpenChest(ServerPlayer player) {
        OPEN_CHESTS.remove(player.getUUID());
    }

    static boolean lootChestCollected(Project p, String key) {
        if (p.done(2) || chestsDone(p) || key == null || key.isEmpty()) return false;
        if (!(p.tag().get("pendingChests") instanceof CompoundTag pending) || !pending.contains(key)) return false;
        pending.remove(key);
        CompoundTag opened = child(p.tag(), "openedChests");
        if (opened.contains(key)) return false;
        opened.putBoolean(key, true);
        p.set("chestCount", Math.min(CHEST_GOAL, opened.size()));
        syncTask2(p);
        return true;
    }

    public static int pendingChestCount(Project p) {
        return p.tag().get("pendingChests") instanceof CompoundTag pending ? pending.size() : 0;
    }

    public static void orePlaced(ServerLevel level, BlockPos pos, BlockState state) {
        if (ResearchPlatform.oreType(state) >= 0) ResearchPlots.get(level).placeOre(pos.asLong());
    }

    public static void oreBroken(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        int oreType = ResearchPlatform.oreType(state);
        if (oreType < 0) return;
        boolean placed = ResearchPlots.get(level).consumeOre(pos.asLong());
        if (player == null || placed || ResearchPlatform.hasSilkTouch(player)
                || !ResearchPlatform.canHarvest(player, state)) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p != null) mine(p, oreType);
    }

    static void mine(Project p, int oreType) {
        if (p.done(2) || oresDone(p) || oreType < 0 || oreType >= ORE_KEYS.length) return;
        String key = ORE_KEYS[oreType];
        p.set(key, Math.min(ORE_GOAL, p.value(key) + 1));
        syncTask2(p);
    }

    private static boolean chestsDone(Project p) {
        return p.value("chestCount") >= CHEST_GOAL;
    }

    private static boolean oresDone(Project p) {
        return p.value("oreGold") + p.value("oreDiamond") + p.value("oreRedstone") >= ORE_GOAL;
    }

    private static void syncTask2(Project p) {
        boolean chests = chestsDone(p);
        boolean ores = oresDone(p);
        if (chests) {
            p.tag().remove("openedChests");
            p.tag().remove("pendingChests");
            p.tag().remove("openedDims");
        }
        int done = (chests ? 1 : 0) + (ores ? 1 : 0);
        p.progress(2, done);
        if (done == 2) p.finish(2);
    }
}
