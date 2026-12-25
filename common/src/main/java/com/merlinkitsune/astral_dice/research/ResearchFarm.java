package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.HEALING;

public final class ResearchFarm {
    static final int CROP_GOAL = 16;
    static final int BIRTHS_PER_SPECIES = 1;
    private static final int MAX_DETAIL_ENTRIES = 32;
    private static final String PLACED_FRUIT = "placed_fruit";
    private static final String[] LEGACY_CROPS = {
            "minecraft:wheat", "minecraft:carrots", "minecraft:potatoes", "minecraft:beetroots"
    };

    private record MatureCandidate(BlockPos pos, BlockState state) {}
    private record PendingHarvest(ResourceKey<Level> dimension, Map<Long, MatureCandidate> candidates) {}
    private static final Map<UUID, PendingHarvest> PENDING_HARVESTS = new HashMap<>();

    private ResearchFarm() {}

    public static void clearPending(ServerPlayer player) {
        if (player != null) PENDING_HARVESTS.remove(player.getUUID());
    }

    public static void clearAllPending() {
        PENDING_HARVESTS.clear();
    }

    private static void removePending(ServerPlayer player, long posKey) {
        if (player == null) return;
        UUID id = player.getUUID();
        PendingHarvest pending = PENDING_HARVESTS.get(id);
        if (pending == null) return;
        pending.candidates().remove(posKey);
        if (pending.candidates().isEmpty()) {
            PENDING_HARVESTS.remove(id);
        }
    }

    private static String blockId(BlockState state) {
        if (state == null) return null;
        var key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key == null ? null : key.toString();
    }

    private static String normalizeCropId(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        return switch (raw) {
            case "minecraft:pumpkin_stem", "minecraft:attached_pumpkin_stem" -> "minecraft:pumpkin";
            case "minecraft:melon_stem", "minecraft:attached_melon_stem" -> "minecraft:melon";
            case "farmersdelight:budding_tomatoes" -> "farmersdelight:tomatoes";
            case "farmersdelight:rice_panicles" -> "farmersdelight:rice";
            default -> raw;
        };
    }

    static String plantCropId(BlockState state) {
        if (state == null) return null;
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.getAge(state) == 0 ? normalizeCropId(blockId(state)) : null;
        }
        if (state.getBlock() instanceof SweetBerryBushBlock) {
            return state.getValue(SweetBerryBushBlock.AGE) == 0 ? "minecraft:sweet_berry_bush" : null;
        }
        if (state.getBlock() instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) == 0 ? "minecraft:nether_wart" : null;
        }
        if (state.getBlock() instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) == 0 ? "minecraft:cocoa" : null;
        }
        if (state.getBlock() instanceof PitcherCropBlock) {
            return state.getValue(PitcherCropBlock.AGE) == 0 ? "minecraft:pitcher_crop" : null;
        }
        if (state.is(Blocks.PUMPKIN_STEM)) return "minecraft:pumpkin";
        if (state.is(Blocks.MELON_STEM)) return "minecraft:melon";
        String raw = blockId(state);
        if ("farmersdelight:budding_tomatoes".equals(raw) || "farmersdelight:rice".equals(raw)) {
            return normalizeCropId(raw);
        }
        return null;
    }

    static String harvestCropId(BlockState state) {
        if (state == null) return null;
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state) ? normalizeCropId(blockId(state)) : null;
        }
        if (state.getBlock() instanceof SweetBerryBushBlock) {
            return state.getValue(SweetBerryBushBlock.AGE) >= 2 ? "minecraft:sweet_berry_bush" : null;
        }
        if (state.getBlock() instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE ? "minecraft:nether_wart" : null;
        }
        if (state.getBlock() instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) >= CocoaBlock.MAX_AGE ? "minecraft:cocoa" : null;
        }
        if (state.getBlock() instanceof PitcherCropBlock) {
            return state.getValue(PitcherCropBlock.AGE) >= PitcherCropBlock.MAX_AGE
                    && state.getValue(PitcherCropBlock.HALF) == DoubleBlockHalf.LOWER ? "minecraft:pitcher_crop" : null;
        }
        if (state.is(Blocks.PUMPKIN)) return "minecraft:pumpkin";
        if (state.is(Blocks.MELON)) return "minecraft:melon";
        return null;
    }

    private static boolean wasHarvested(BlockState before, BlockState now) {
        if (before == null || now == null) return false;
        if (!now.is(before.getBlock())) return true;
        if (now.getBlock() instanceof CropBlock crop) {
            return !crop.isMaxAge(now);
        }
        if (now.getBlock() instanceof SweetBerryBushBlock) {
            return now.getValue(SweetBerryBushBlock.AGE) < before.getValue(SweetBerryBushBlock.AGE);
        }
        if (now.getBlock() instanceof NetherWartBlock) {
            return now.getValue(NetherWartBlock.AGE) < before.getValue(NetherWartBlock.AGE);
        }
        if (now.getBlock() instanceof CocoaBlock) {
            return now.getValue(CocoaBlock.AGE) < before.getValue(CocoaBlock.AGE);
        }
        if (now.getBlock() instanceof PitcherCropBlock) {
            return now.getValue(PitcherCropBlock.AGE) < before.getValue(PitcherCropBlock.AGE);
        }
        return false;
    }

    private static boolean isTrackedCrop(Project p, String cropId) {
        if (p == null || cropId == null || p.done(1)) return false;
        if (!(p.tag().get("crops") instanceof CompoundTag all)) return false;
        if (!(all.get(cropId) instanceof CompoundTag entry)) return false;
        return !entry.contains("passed");
    }

    private static boolean isFruitBlock(BlockState state) {
        return state != null && (state.is(Blocks.PUMPKIN) || state.is(Blocks.MELON));
    }

    public static void beginHarvestProbe(ServerLevel level, ServerPlayer player, BlockPos center, int radius) {
        if (level == null || player == null || center == null || player.isSpectator()) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p == null || p.done(1)) return;
        migrateCrops(p);
        ResearchPlots plots = ResearchPlots.get(level);
        UUID playerId = player.getUUID();
        int r = Math.max(0, radius);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        Map<Long, MatureCandidate> target = null;
        for (int dy = -1; dy <= 1; dy++) {
            int y = center.getY() + dy;
            for (int dx = -r; dx <= r; dx++) {
                int x = center.getX() + dx;
                for (int dz = -r; dz <= r; dz++) {
                    cursor.set(x, y, center.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    String id = harvestCropId(state);
                    if (id == null || !isTrackedCrop(p, id)) continue;
                    if (isFruitBlock(state) && plots.owns(cursor.asLong(), PLACED_FRUIT)) continue;
                    if (target == null) {
                        PendingHarvest existing = PENDING_HARVESTS.get(playerId);
                        if (existing != null && existing.dimension().equals(level.dimension())) {
                            target = existing.candidates();
                        } else {
                            target = new LinkedHashMap<>();
                            PENDING_HARVESTS.put(playerId, new PendingHarvest(level.dimension(), target));
                        }
                    }
                    target.put(cursor.asLong(), new MatureCandidate(cursor.immutable(), state));
                }
            }
        }
    }

    public static void finishHarvestProbe(ServerLevel level, ServerPlayer player, boolean clearRemaining) {
        if (player == null) return;
        UUID playerId = player.getUUID();
        PendingHarvest pending = PENDING_HARVESTS.get(playerId);
        if (pending == null) return;
        if (level == null || !level.dimension().equals(pending.dimension())) {
            if (clearRemaining) PENDING_HARVESTS.remove(playerId);
            return;
        }
        Iterator<Map.Entry<Long, MatureCandidate>> it = pending.candidates().entrySet().iterator();
        while (it.hasNext()) {
            MatureCandidate cand = it.next().getValue();
            BlockState now = level.getBlockState(cand.pos());
            if (wasHarvested(cand.state(), now)) {
                if (!isFruitBlock(cand.state()) || !ResearchPlots.get(level).harvest(cand.pos().asLong(), PLACED_FRUIT)) {
                    Project p = ResearchTasks.active(player, HEALING);
                    if (p != null) harvest(p, harvestCropId(cand.state()));
                }
                it.remove();
            }
        }
        if (clearRemaining || pending.candidates().isEmpty()) {
            PENDING_HARVESTS.remove(playerId);
        }
    }

    public static void flushPendingHarvests(MinecraftServer server) {
        if (server == null || PENDING_HARVESTS.isEmpty()) return;
        for (UUID id : new ArrayList<>(PENDING_HARVESTS.keySet())) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null && player.level() instanceof ServerLevel level) {
                finishHarvestProbe(level, player, true);
            } else {
                PENDING_HARVESTS.remove(id);
            }
        }
    }

    public static void plant(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        if (level == null || pos == null || state == null) return;
        if (isFruitBlock(state)) {
            ResearchPlots.get(level).plant(pos.asLong(), PLACED_FRUIT);
            return;
        }
        if (player == null) return;
        String id = plantCropId(state);
        if (id == null) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p != null) registerCrop(p, id);
    }

    public static void harvest(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        if (level == null || pos == null || state == null) return;
        long posKey = pos.asLong();
        if (isFruitBlock(state)) {
            boolean placedByPlayer = ResearchPlots.get(level).harvest(posKey, PLACED_FRUIT);
            removePending(player, posKey);
            if (placedByPlayer) return;
        }
        String id = harvestCropId(state);
        if (id == null || player == null) return;
        removePending(player, posKey);
        Project p = ResearchTasks.active(player, HEALING);
        if (p != null) harvest(p, id);
    }

    private static int nextOrder(CompoundTag parent) {
        int max = 0;
        for (String key : ResearchNbt.keys(parent)) {
            if (parent.get(key) instanceof CompoundTag entry) {
                max = Math.max(max, ResearchNbt.number(entry, "order"));
            }
        }
        return max + 1;
    }

    static void registerCrop(Project p, String cropId) {
        if (p == null || p.done(1) || cropId == null || cropId.isEmpty()) return;
        migrateCrops(p);
        CompoundTag all = child(p.tag(), "crops");
        if (!all.contains(cropId)) {
            int order = nextOrder(all);
            CompoundTag entry = child(all, cropId);
            entry.putInt("order", order);
            entry.putInt("count", 0);
            entry.putBoolean("planted", true);
        } else if (all.get(cropId) instanceof CompoundTag entry) {
            entry.putBoolean("planted", true);
        }
    }

    static void migrateCrops(Project p) {
        if (p == null || p.done(1)) return;
        for (int i = 0; i < LEGACY_CROPS.length; i++) {
            String countKey = "crop" + i;
            String plotsKey = "plots" + i;
            if (!p.tag().contains(countKey) && !p.tag().contains(plotsKey)) continue;
            CompoundTag entry = child(child(p.tag(), "crops"), LEGACY_CROPS[i]);
            int plotCount = p.tag().get(plotsKey) instanceof CompoundTag oldPlots ? oldPlots.size() : 0;
            if (entry.get("plots") instanceof CompoundTag innerPlots) {
                plotCount = Math.max(plotCount, innerPlots.size());
            }
            int count = Math.min(CROP_GOAL, Math.max(Math.max(p.value(countKey), ResearchNbt.number(entry, "count")), plotCount));
            entry.putInt("count", count);
            entry.putBoolean("planted", true);
            if (count >= CROP_GOAL) {
                entry.putBoolean("passed", true);
                entry.remove("plots");
            }
            p.tag().remove(countKey);
            p.tag().remove(plotsKey);
        }
        if (!(p.tag().get("crops") instanceof CompoundTag all)) return;
        List<String> keys = new ArrayList<>(ResearchNbt.keys(all));
        Collections.sort(keys);
        int orderCursor = 0;
        for (String key : keys) {
            if (all.get(key) instanceof CompoundTag entry) {
                orderCursor = Math.max(orderCursor, ResearchNbt.number(entry, "order"));
            }
        }
        int passedCount = 0;
        for (String key : keys) {
            if (!(all.get(key) instanceof CompoundTag entry)) continue;
            if (ResearchNbt.number(entry, "order") <= 0) {
                entry.putInt("order", ++orderCursor);
            }
            entry.putBoolean("planted", true);
            int innerPlots = entry.get("plots") instanceof CompoundTag oldPlots ? oldPlots.size() : 0;
            int count = Math.min(CROP_GOAL, Math.max(ResearchNbt.number(entry, "count"), innerPlots));
            entry.putInt("count", count);
            if (entry.contains("passed") || count >= CROP_GOAL) {
                entry.putBoolean("passed", true);
                entry.putInt("count", CROP_GOAL);
                entry.remove("plots");
                passedCount++;
            } else {
                entry.remove("plots");
            }
        }
        if (passedCount > p.progress(1)) {
            int target = Math.min(HEALING.goal(1), passedCount);
            while (p.progress(1) < target) {
                if (p.increment(1)) {
                    p.tag().remove("crops");
                    return;
                }
            }
        }
    }

    static int cropCount(Project p, String cropId) {
        if (p == null || cropId == null) return 0;
        migrateCrops(p);
        if (!(p.tag().get("crops") instanceof CompoundTag all)) return 0;
        if (!(all.get(cropId) instanceof CompoundTag entry)) return 0;
        return entry.contains("passed") ? CROP_GOAL : ResearchNbt.number(entry, "count");
    }

    static int[] topCropCounts(Project p) {
        if (p.done(1)) return new int[]{CROP_GOAL, CROP_GOAL, CROP_GOAL, CROP_GOAL};
        migrateCrops(p);
        List<Integer> counts = new ArrayList<>();
        if (p.tag().get("crops") instanceof CompoundTag all) {
            for (String key : ResearchNbt.keys(all)) {
                if (all.get(key) instanceof CompoundTag entry) {
                    counts.add(entry.contains("passed") ? CROP_GOAL : Math.min(CROP_GOAL, ResearchNbt.number(entry, "count")));
                }
            }
        }
        counts.sort(Collections.reverseOrder());
        int[] top = new int[4];
        for (int i = 0; i < Math.min(4, counts.size()); i++) top[i] = counts.get(i);
        return top;
    }

    static void harvest(Project p, String cropId) {
        if (p == null || p.done(1) || cropId == null || cropId.isEmpty()) return;
        migrateCrops(p);
        if (!(p.tag().get("crops") instanceof CompoundTag all)) return;
        if (!(all.get(cropId) instanceof CompoundTag entry)) return;
        if (entry.contains("passed")) return;
        int count = Math.min(CROP_GOAL, ResearchNbt.number(entry, "count") + 1);
        entry.putInt("count", count);
        if (count >= CROP_GOAL) {
            entry.putBoolean("passed", true);
            entry.remove("plots");
            if (p.increment(1)) p.tag().remove("crops");
        }
    }

    static void reconcileLegacy(Project p) {
        migrateCrops(p);
        if (p.done(2)) return;
        if (p.progress(2) >= HEALING.goal(2)) {
            p.finish(2);
            p.tag().remove("species");
            return;
        }
        if (p.tag().get("species") instanceof CompoundTag all) {
            List<String> keys = new ArrayList<>(ResearchNbt.keys(all));
            Collections.sort(keys);
            int orderCursor = 0;
            for (String key : keys) {
                if (all.get(key) instanceof CompoundTag rec) {
                    orderCursor = Math.max(orderCursor, ResearchNbt.number(rec, "order"));
                }
            }
            for (String key : keys) {
                if (!(all.get(key) instanceof CompoundTag rec)) continue;
                if (ResearchNbt.number(rec, "order") <= 0) {
                    rec.putInt("order", ++orderCursor);
                }
                if (rec.contains("passed")) continue;
                if (rec.get("young") instanceof CompoundTag young && young.size() >= BIRTHS_PER_SPECIES) {
                    rec.putBoolean("passed", true);
                    if (p.increment(2)) {
                        p.tag().remove("species");
                        return;
                    }
                }
            }
        }
    }

    public static void newborn(ServerPlayer player, Mob a, Mob b, AgeableMob offspring) {
        if (offspring == null || a == null || b == null) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p == null || p.done(2)) return;
        birth(p, BuiltInRegistries.ENTITY_TYPE.getKey(offspring.getType()).toString(),
                offspring.getUUID().toString());
    }

    static void birth(Project p, String species, String offspring) {
        if (p.done(2) || species == null || species.isEmpty() || offspring == null || offspring.isEmpty()) return;
        reconcileLegacy(p);
        if (p.done(2)) return;
        CompoundTag all = child(p.tag(), "species");
        boolean isNew = !all.contains(species);
        CompoundTag record = child(all, species);
        if (isNew || ResearchNbt.number(record, "order") <= 0) {
            record.putInt("order", nextOrder(all));
        }
        if (record.contains("passed")) return;
        CompoundTag young = child(record, "young");
        if (young.contains(offspring)) return;
        young.putBoolean(offspring, true);
        if (young.size() >= BIRTHS_PER_SPECIES) {
            record.putBoolean("passed", true);
            if (p.increment(2)) p.tag().remove("species");
        }
    }

    private record OrderedEntry(int order, String id, int count, boolean done) {}

    static List<ProjectProtocol.DetailEntry> cropEntries(Project p) {
        if (p == null || p.done(1)) return List.of();
        migrateCrops(p);
        if (!(p.tag().get("crops") instanceof CompoundTag all)) return List.of();
        List<OrderedEntry> ordered = new ArrayList<>();
        for (String key : ResearchNbt.keys(all)) {
            if (!(all.get(key) instanceof CompoundTag entry)) continue;
            boolean done = entry.contains("passed");
            int count = done ? CROP_GOAL : Math.min(CROP_GOAL, ResearchNbt.number(entry, "count"));
            ordered.add(new OrderedEntry(ResearchNbt.number(entry, "order"), key, count, done));
        }
        ordered.sort(Comparator.comparingInt(OrderedEntry::order).thenComparing(OrderedEntry::id));
        List<ProjectProtocol.DetailEntry> result = new ArrayList<>(Math.min(MAX_DETAIL_ENTRIES, ordered.size()));
        for (OrderedEntry item : ordered) {
            if (result.size() >= MAX_DETAIL_ENTRIES) break;
            result.add(new ProjectProtocol.DetailEntry(ResearchPlatform.blockNameKey(item.id()), item.count(), CROP_GOAL, item.done()));
        }
        return result;
    }

    static List<ProjectProtocol.DetailEntry> speciesEntries(Project p) {
        if (p == null || p.done(2)) return List.of();
        reconcileLegacy(p);
        if (!(p.tag().get("species") instanceof CompoundTag all)) return List.of();
        List<OrderedEntry> ordered = new ArrayList<>();
        for (String key : ResearchNbt.keys(all)) {
            if (!(all.get(key) instanceof CompoundTag rec) || !rec.contains("passed")) continue;
            ordered.add(new OrderedEntry(ResearchNbt.number(rec, "order"), key, 1, true));
        }
        ordered.sort(Comparator.comparingInt(OrderedEntry::order).thenComparing(OrderedEntry::id));
        List<ProjectProtocol.DetailEntry> result = new ArrayList<>(Math.min(MAX_DETAIL_ENTRIES, ordered.size()));
        for (OrderedEntry item : ordered) {
            if (result.size() >= MAX_DETAIL_ENTRIES) break;
            result.add(new ProjectProtocol.DetailEntry(ResearchPlatform.entityNameKey(item.id()), 1, 1, true));
        }
        return result;
    }

    public static ProjectProtocol.Details detailsSnapshot(int menuId, ServerPlayer player, ResearchTopic installed) {
        if (player == null || installed == null) {
            return new ProjectProtocol.Details(menuId, List.of(), List.of(), List.of());
        }
        ResearchJournal journal = ResearchJournal.of(player);
        if (installed == HEALING) {
            Project p = journal.project(HEALING);
            return p == null
                    ? new ProjectProtocol.Details(menuId, List.of(), List.of(), List.of())
                    : new ProjectProtocol.Details(menuId, cropEntries(p), speciesEntries(p), List.of());
        }
        if (installed == ResearchTopic.MARK) {
            Project p = journal.project(ResearchTopic.MARK);
            return p == null
                    ? new ProjectProtocol.Details(menuId, List.of(), List.of(), List.of())
                    : new ProjectProtocol.Details(menuId, List.of(), List.of(), ResearchChallenges.pursuitEliteEntries(p));
        }
        return new ProjectProtocol.Details(menuId, List.of(), List.of(), List.of());
    }
}
