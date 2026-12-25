package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.network.ActionBars;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchNbt.number;
import static com.merlinkitsune.astral_dice.research.ResearchNbt.text;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.STARLIGHT;

public final class ResearchTrade {
    static final int TRADES_PER_VENDOR = 5;
    static final int CHEST_GOAL = 3, ORE_GOAL = 128;
    static final int ORE_GOLD = 0, ORE_DIAMOND = 1, ORE_REDSTONE = 2;
    private static final String[] ORE_KEYS = {"oreGold", "oreDiamond", "oreRedstone"};
    record Candidate(String key, java.lang.ref.WeakReference<Container> generated) {}

    // A click may fail or be cancelled. It never proves that any window was opened.
    // Vanilla unpacks both halves before publishing the new menu in the same server tick.
    static final class Candidates {
        private record Batch(long tick, Map<String, Candidate> sources) {}
        private final Map<UUID, Batch> batches = new ConcurrentHashMap<>();

        void offer(UUID id, long tick, Candidate source) {
            Batch batch = batches.get(id);
            if (batch == null || batch.tick() != tick) {
                batch = new Batch(tick, new java.util.LinkedHashMap<>());
                batches.put(id, batch);
            }
            if (source.generated() == null) batch.sources().putIfAbsent(source.key(), source);
            else batch.sources().put(source.key(), source);
        }

        java.util.Collection<Candidate> take(UUID id, long tick) {
            Batch batch = batches.remove(id);
            return batch != null && batch.tick() == tick ? batch.sources().values() : java.util.List.of();
        }

        void clear(UUID id) { batches.remove(id); }
    }

    private static final Candidates CANDIDATES = new Candidates();

    private ResearchTrade() {}

    public static void traded(ServerPlayer player, LivingEntity villager, MerchantOffer offer) {
        if (offer == null || offer.getResult().isEmpty()) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null || p.done(1)) return;
        BlockPos pos = villager.blockPosition();
        boolean progressed = sale(p, villager.getUUID().toString(),
                ResearchPlatform.dimension((ServerLevel) villager.level()), pos.getX(), pos.getZ());
        if (progressed && !p.done(1)) {
            ActionBars.notice(player, "terminal.astral_dice.trade_progress",
                    lastVendorTrades(p), TRADES_PER_VENDOR, p.progress(1));
        }
    }

    static boolean sale(Project p, String id, String dimension, int x, int z) {
        p.tag().putString("lastVendor", id);
        p.tag().putString("lastDimension", dimension);
        p.set("lastX", x);
        p.set("lastZ", z);
        return !p.done(1) && recordVendor(p, id);
    }

    private static boolean recordVendor(Project p, String id) {
        CompoundTag vendor = child(child(p.tag(), "vendors"), id);
        if (vendor.contains("passed")) return false;
        int trades = number(vendor, "trades");
        if (trades == 0) trades = number(vendor, "sales") + number(vendor, "buys");
        trades = Math.min(TRADES_PER_VENDOR, trades + 1);
        vendor.putInt("trades", trades);
        if (trades >= TRADES_PER_VENDOR) {
            vendor.putBoolean("passed", true);
            if (p.increment(1)) p.tag().remove("vendors");
        }
        return true;
    }

    public static int lastVendorTrades(Project p) {
        if (p.tag().get("vendors") instanceof CompoundTag vendors
                && vendors.get(text(p.tag(), "lastVendor")) instanceof CompoundTag last) {
            int trades = number(last, "trades");
            if (trades == 0) trades = number(last, "sales") + number(last, "buys");
            return Math.min(TRADES_PER_VENDOR, trades);
        }
        return 0;
    }

    static void reconcileLegacy(Project p) {
        if (p == null || p.done(1)) return;
        if (!(p.tag().get("vendors") instanceof CompoundTag vendors)) return;
        for (String key : ResearchNbt.keys(vendors)) {
            if (!(vendors.get(key) instanceof CompoundTag vendor) || vendor.contains("passed")) continue;
            if (number(vendor, "trades") != 0) continue;
            int legacy = Math.min(TRADES_PER_VENDOR, number(vendor, "sales") + number(vendor, "buys"));
            if (legacy <= 0) continue;
            vendor.putInt("trades", legacy);
            if (legacy >= TRADES_PER_VENDOR) {
                vendor.putBoolean("passed", true);
                if (p.increment(1)) {
                    p.tag().remove("vendors");
                    return;
                }
            }
        }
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

    public static void lootChestGenerated(ServerPlayer player, String key, Container source) {
        if (source == null || player.isSpectator() || key == null
                || !(player.level() instanceof ServerLevel level) || resolveOrigin(level, source, key) == null) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null || !lootChestFound(p, key)) return;
        var candidate = new Candidate(key, new java.lang.ref.WeakReference<>(source));
        // A gift can populate a container after its open event.
        if (!bindNative(player, player.containerMenu, candidate))
            CANDIDATES.offer(player.getUUID(), player.level().getGameTime(), candidate);
    }

    public static void lootChestRolledAtOrigin(ServerPlayer player, ServerLevel level, Vec3 origin) {
        if (player == null || level == null || origin == null || player.isSpectator()) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null || p.done(2) || chestsDone(p)) return;
        BlockPos pos = BlockPos.containing(origin);
        String key = null;
        if (level.hasChunkAt(pos) && ResearchPlatform.isItemContainerBlock(level, pos, level.getBlockEntity(pos))) {
            key = blockKey(level, pos);
        } else {
            AABB box = new AABB(origin.x - 1.0, origin.y - 1.0, origin.z - 1.0,
                    origin.x + 1.0, origin.y + 1.0, origin.z + 1.0);
            for (Entity entity : level.getEntities(player, box, ResearchPlatform::isItemContainerEntity)) {
                key = entityKey(level, entity);
                break;
            }
        }
        if (key == null || !lootChestFound(p, key)) return;
        var candidate = new Candidate(key, null);
        if (!bindNative(player, player.containerMenu, candidate)) {
            CANDIDATES.offer(player.getUUID(), level.getGameTime(), candidate);
        }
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
            long tick = player.level().getGameTime();
            if (key != null && pending.contains(key))
                CANDIDATES.offer(player.getUUID(), tick, new Candidate(key, null));
            if (partnerKey != null && pending.contains(partnerKey))
                CANDIDATES.offer(player.getUUID(), tick, new Candidate(partnerKey, null));
        }
    }

    // One current menu per player. Tabs can hide slots after opening, so retain the
    // original containers and check their entire contents on close, not the visible slots.
    static final class OpenLoot<M, C> {
        private record Window<M, C>(M menu, Map<String, C> chests) {}
        private final Map<UUID, Window<M, C>> windows = new ConcurrentHashMap<>();

        void bind(UUID id, M menu, String key, C chest) {
            var active = windows.get(id);
            if (active == null || active.menu() != menu) {
                active = new Window<>(menu, new java.util.LinkedHashMap<>());
                windows.put(id, active);
            }
            active.chests().putIfAbsent(key, chest);
        }

        Map<String, C> close(UUID id, M menu) {
            var active = windows.get(id);
            if (active == null || active.menu() != menu || !windows.remove(id, active)) return Map.of();
            return active.chests();
        }

        void clear(UUID id) { windows.remove(id); }
    }

    private record OpenChest(Container inventory, String dimension, Object origin) {}

    // The viewing player can be in a different dimension from a remote storage menu.
    // A moved, unloaded or detached source does not prove collection at its previous coordinates.
    static String addonKey(ServerLevel viewer, Container source) {
        ServerLevel origin;
        if (source instanceof BlockEntity block) {
            if (block.isRemoved() || !(block.getLevel() instanceof ServerLevel level)
                    || !level.hasChunkAt(block.getBlockPos()) || level.getBlockEntity(block.getBlockPos()) != block) return null;
            origin = level;
        } else if (source instanceof Entity entity) {
            if (entity.isRemoved() || !(entity.level() instanceof ServerLevel level)
                    || level.getEntity(entity.getUUID()) != entity) return null;
            origin = level;
        } else return null; // An arbitrary remote view has no verifiable world of its own.
        return viewer.getServer() == origin.getServer() ? containerKey(origin, source) : null;
    }

    static String originKey(ServerLevel viewer, Object source) {
        if (source instanceof Container container) return addonKey(viewer, container);
        if (source instanceof BlockEntity block) {
            if (block.isRemoved() || !(block.getLevel() instanceof ServerLevel level)
                    || !level.hasChunkAt(block.getBlockPos()) || level.getBlockEntity(block.getBlockPos()) != block) return null;
            return viewer.getServer() == level.getServer() ? blockKey(level, block.getBlockPos()) : null;
        }
        if (source instanceof Entity entity) {
            if (entity.isRemoved() || !(entity.level() instanceof ServerLevel level)
                    || level.getEntity(entity.getUUID()) != entity) return null;
            return viewer.getServer() == level.getServer() ? entityKey(level, entity) : null;
        }
        return null;
    }

    // Vanilla opens the actual inventory. Lootr opens a per-player view instead.
    // Modded menus may wrap an IItemHandler/ResourceHandler with a non-Container BlockEntity or Entity.
    private static Object resolveOrigin(ServerLevel level, Container view, String key) {
        if (view instanceof BlockEntity || view instanceof Entity) {
            return key.equals(originKey(level, view)) ? view : null;
        }
        String prefix = ResearchPlatform.dimension(level) + "/";
        if (!key.startsWith(prefix)) return null;
        String location = key.substring(prefix.length());
        try {
            var pos = BlockPos.of(Long.parseLong(location));
            if (!level.hasChunkAt(pos)) return null;
            BlockEntity be = level.getBlockEntity(pos);
            return ResearchPlatform.isItemContainerBlock(level, pos, be) ? be : null;
        } catch (NumberFormatException notABlock) {
            UUID id;
            try {
                id = UUID.fromString(location);
            } catch (IllegalArgumentException invalid) {
                return null;
            }
            Entity entity = level.getEntity(id);
            return ResearchPlatform.isItemContainerEntity(entity) ? entity : null;
        }
    }

    private static final OpenLoot<AbstractContainerMenu, OpenChest> WINDOWS = new OpenLoot<>();

    public static void lootChestOpened(ServerPlayer player, AbstractContainerMenu menu) {
        for (Candidate candidate : CANDIDATES.take(player.getUUID(), player.level().getGameTime()))
            bindNative(player, menu, candidate);
    }

    private static boolean hasExternalSlots(AbstractContainerMenu menu, Player player) {
        for (var slot : menu.slots) {
            if (slot.container != player.getInventory()) return true;
        }
        return false;
    }

    private static boolean hasAstralLootInMenu(AbstractContainerMenu menu, Player player) {
        for (var slot : menu.slots) {
            if (slot.container != player.getInventory() && isAstralItem(slot.getItem())) return true;
        }
        return false;
    }

    private static boolean bindNative(ServerPlayer player, AbstractContainerMenu menu, Candidate candidate) {
        if (menu == null || menu == player.inventoryMenu || player.isSpectator()
                || !(player.level() instanceof ServerLevel level)) return false;
        Container inventory = null;
        if (menu instanceof ChestMenu chest) {
            inventory = chest.getContainer();
        } else {
            for (var slot : menu.slots) {
                if (slot.container != player.getInventory() && slot.container.getContainerSize() > 0) {
                    inventory = slot.container;
                    break;
                }
            }
        }
        if (inventory == player.getInventory()) inventory = null;
        if (inventory == null && !hasExternalSlots(menu, player)) return false;
        Container generated = candidate.generated() == null ? null : candidate.generated().get();
        String key = candidate.key();
        String dimension = ResearchPlatform.dimension(level);
        if (!key.startsWith(dimension + "/")) return false;
        Object origin = resolveOrigin(level, generated != null ? generated : inventory, key);
        if (origin == null) return false;
        if (inventory instanceof CompoundContainer pair) {
            if (!(origin instanceof Container c && pair.contains(c))
                    && (generated == null || !pair.contains(generated))) return false;
        } else if (inventory instanceof BlockEntity || inventory instanceof Entity) {
            if (!key.equals(originKey(level, inventory))) return false;
        }
        WINDOWS.bind(player.getUUID(), menu, key, new OpenChest(inventory, dimension, origin));
        return true;
    }

    static void trackAddonMenu(ServerPlayer player, Container source, Container inventory, String key, boolean generated) {
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null || p.done(2) || chestsDone(p)) return;
        if (generated && hasAstralLoot(source)) lootChestFound(p, key);
        if (!(p.tag().get("pendingChests") instanceof CompoundTag pending) || !pending.contains(key)) return;
        WINDOWS.bind(player.getUUID(), player.containerMenu, key,
                new OpenChest(inventory, ResearchPlatform.dimension((ServerLevel) player.level()), source));
    }

    public static void lootChestClosed(ServerPlayer player, AbstractContainerMenu menu) {
        if (menu == player.inventoryMenu) return;
        var registered = WINDOWS.close(player.getUUID(), menu);
        if (registered.isEmpty() || player.isSpectator() || !(player.level() instanceof ServerLevel level)) return;
        Project p = ResearchTasks.active(player, STARLIGHT);
        if (p == null) return;
        String dimension = ResearchPlatform.dimension(level);
        for (var entry : registered.entrySet()) {
            OpenChest chest = entry.getValue();
            if (!dimension.equals(chest.dimension())) continue;
            if (!entry.getKey().equals(originKey(level, chest.origin()))) continue;
            boolean hasAstral = (chest.inventory() != null && hasAstralLoot(chest.inventory()))
                    || hasAstralLootInMenu(menu, player);
            if (!hasAstral && lootChestCollected(p, entry.getKey()) && !p.done(2)) {
                ActionBars.notice(player, "terminal.astral_dice.chest_collected",
                        p.value("chestCount"), CHEST_GOAL);
            }
        }
    }

    public static void clearOpenChest(ServerPlayer player) {
        WINDOWS.clear(player.getUUID());
        CANDIDATES.clear(player.getUUID());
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
        if (player == null || placed || !ResearchPlatform.canHarvest(player, state)) return;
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
