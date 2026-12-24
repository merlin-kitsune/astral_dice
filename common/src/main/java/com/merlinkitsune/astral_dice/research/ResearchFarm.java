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
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.HEALING;

public final class ResearchFarm {
    static final int CROP_GOAL = 32;
    static final int BIRTHS_PER_SPECIES = 1;
    private static final String BASE_SUFFIX = ":base";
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

    private static String cropId(BlockState state) {
        if (state == null || !(state.getBlock() instanceof CropBlock)) return null;
        var key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return key == null ? null : key.toString();
    }

    private static boolean isBasePlant(BlockState state) {
        return state != null && !(state.getBlock() instanceof CropBlock)
                && state.getBlock() instanceof BonemealableBlock && !state.canOcclude();
    }

    private static boolean ownsCrop(ResearchPlots plots, BlockPos pos, String playerId, String cropId) {
        long key = pos.asLong();
        return plots.owns(key, playerId + ":" + cropId)
                || plots.owns(key, playerId + BASE_SUFFIX)
                || plots.owns(pos.below().asLong(), playerId + BASE_SUFFIX);
    }

    public static void beginHarvestProbe(ServerLevel level, ServerPlayer player, BlockPos center, int radius) {
        if (level == null || player == null || center == null || player.isSpectator()) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p == null || p.done(1)) return;
        ResearchPlots plots = ResearchPlots.get(level);
        UUID playerId = player.getUUID();
        String pid = playerId.toString();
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
                    String id = cropId(state);
                    if (id == null || !((CropBlock) state.getBlock()).isMaxAge(state)) continue;
                    if (!ownsCrop(plots, cursor, pid, id)) continue;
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
            if (!now.is(cand.state().getBlock())) {
                harvest(level, player, cand.pos(), cand.state());
                it.remove();
            } else if (!((CropBlock) now.getBlock()).isMaxAge(now)) {
                harvest(level, player, cand.pos(), cand.state());
                if (((CropBlock) now.getBlock()).getAge(now) == 0) {
                    plant(level, player, cand.pos(), now);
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
        String id = cropId(state);
        if (id != null) {
            Project p = player == null ? null : ResearchTasks.active(player, HEALING);
            String owner = p != null && !p.done(1) && cropCount(p, id) < CROP_GOAL
                    && ((CropBlock) state.getBlock()).getAge(state) == 0 ? player.getUUID() + ":" + id : null;
            ResearchPlots.get(level).plant(pos.asLong(), owner);
        } else if (isBasePlant(state)) {
            Project p = player == null ? null : ResearchTasks.active(player, HEALING);
            String owner = p != null && !p.done(1) ? player.getUUID() + BASE_SUFFIX : null;
            ResearchPlots.get(level).plant(pos.asLong(), owner);
        }
    }

    public static void harvest(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        String id = cropId(state);
        if (id == null) {
            if (isBasePlant(state)) ResearchPlots.get(level).plant(pos.asLong(), null);
            return;
        }
        ResearchPlots plots = ResearchPlots.get(level);
        long posKey = pos.asLong();
        if (player == null || !((CropBlock) state.getBlock()).isMaxAge(state)) {
            plots.harvest(posKey, "");
            return;
        }
        String pid = player.getUUID().toString();
        boolean owned;
        if (plots.owns(posKey, pid + BASE_SUFFIX)) {
            owned = plots.harvest(posKey, pid + BASE_SUFFIX);
        } else {
            owned = plots.harvest(posKey, pid + ":" + id);
        }
        if (!owned) {
            owned = plots.owns(pos.below().asLong(), pid + BASE_SUFFIX);
        }
        if (!owned) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p != null) harvest(p, id, ResearchPlatform.dimension(level) + "/" + posKey);
    }

    static void migrateCrops(Project p) {
        for (int i = 0; i < LEGACY_CROPS.length; i++) {
            String countKey = "crop" + i;
            String plotsKey = "plots" + i;
            if (!p.tag().contains(countKey) && !p.tag().contains(plotsKey)) continue;
            CompoundTag entry = child(child(p.tag(), "crops"), LEGACY_CROPS[i]);
            CompoundTag plots = child(entry, "plots");
            if (p.tag().get(plotsKey) instanceof CompoundTag oldPlots) {
                for (String key : ResearchNbt.keys(oldPlots)) {
                    if (plots.size() < CROP_GOAL) plots.putBoolean(key, true);
                }
            }
            int count = Math.min(CROP_GOAL, Math.max(Math.max(p.value(countKey), ResearchNbt.number(entry, "count")), plots.size()));
            entry.putInt("count", count);
            if (count >= CROP_GOAL) {
                entry.putBoolean("passed", true);
                entry.remove("plots");
            }
            p.tag().remove(countKey);
            p.tag().remove(plotsKey);
        }
    }

    static int cropCount(Project p, String cropId) {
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

    static void harvest(Project p, String cropId, String plot) {
        if (p.done(1) || cropId == null || cropId.isEmpty()) return;
        migrateCrops(p);
        CompoundTag entry = child(child(p.tag(), "crops"), cropId);
        if (entry.contains("passed")) return;
        CompoundTag plots = child(entry, "plots");
        if (plots.size() < CROP_GOAL) plots.putBoolean(plot, true);
        int count = Math.min(CROP_GOAL, Math.max(ResearchNbt.number(entry, "count"), plots.size()));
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
            for (String key : new ArrayList<>(ResearchNbt.keys(all))) {
                if (!(all.get(key) instanceof CompoundTag rec) || rec.contains("passed")) continue;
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
        CompoundTag record = child(child(p.tag(), "species"), species);
        if (record.contains("passed")) return;
        CompoundTag young = child(record, "young");
        if (young.contains(offspring)) return;
        young.putBoolean(offspring, true);
        if (young.size() >= BIRTHS_PER_SPECIES) {
            record.putBoolean("passed", true);
            if (p.increment(2)) p.tag().remove("species");
        }
    }
}
