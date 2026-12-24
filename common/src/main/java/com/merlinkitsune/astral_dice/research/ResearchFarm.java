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
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.HEALING;

public final class ResearchFarm {
    private static final String BREEDER = "astral_dice:research_breeder";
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

    public static void beginHarvestProbe(ServerLevel level, ServerPlayer player, BlockPos center, int radius) {
        if (level == null || player == null || center == null || player.isSpectator()) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p == null || p.done(1)) return;
        ResearchPlots plots = ResearchPlots.get(level);
        UUID playerId = player.getUUID();
        String ownerPrefix = playerId + ":";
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
                    int crop = crop(state);
                    if (crop < 0 || !((CropBlock) state.getBlock()).isMaxAge(state)) continue;
                    long key = cursor.asLong();
                    if (!plots.owns(key, ownerPrefix + crop)) continue;
                    if (target == null) {
                        PendingHarvest existing = PENDING_HARVESTS.get(playerId);
                        if (existing != null && existing.dimension().equals(level.dimension())) {
                            target = existing.candidates();
                        } else {
                            target = new LinkedHashMap<>();
                            PENDING_HARVESTS.put(playerId, new PendingHarvest(level.dimension(), target));
                        }
                    }
                    target.put(key, new MatureCandidate(cursor.immutable(), state));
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

    private static int crop(BlockState state) {
        if (state.is(Blocks.WHEAT)) return 0;
        if (state.is(Blocks.CARROTS)) return 1;
        if (state.is(Blocks.POTATOES)) return 2;
        if (state.is(Blocks.BEETROOTS)) return 3;
        return -1;
    }

    public static void plant(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        int crop = crop(state);
        if (crop < 0) return;
        Project p = player == null ? null : ResearchTasks.active(player, HEALING);
        String owner = p != null && !p.done(1) && p.value("crop" + crop) < 32
                && ((CropBlock) state.getBlock()).getAge(state) == 0 ? player.getUUID() + ":" + crop : null;
        ResearchPlots.get(level).plant(pos.asLong(), owner);
    }

    public static void harvest(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        int crop = crop(state);
        if (crop < 0) return;
        if (!ResearchPlots.get(level).harvest(pos.asLong(), player == null ? "" : player.getUUID() + ":" + crop)
                || player == null || !((CropBlock) state.getBlock()).isMaxAge(state)) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p != null) harvest(p, crop, ResearchPlatform.dimension(level) + "/" + pos.asLong());
    }

    static void harvest(Project p, int crop, String plot) {
        if (p.done(1) || p.value("crop" + crop) >= 32) return;
        int count = p.remember("plots" + crop, plot, 32);
        p.set("crop" + crop, count);
        if (count == 32) {
            p.tag().remove("plots" + crop);
            p.increment(1);
        }
    }

    public static void newborn(ServerPlayer player, Mob a, Mob b, AgeableMob offspring) {
        if (offspring == null || a == null || b == null) return;
        Project p = ResearchTasks.active(player, HEALING);
        if (p == null || p.done(2) || offspring.getPersistentData().contains(BREEDER)) return;
        String id = player.getUUID().toString();
        boolean next = id.equals(ResearchNbt.text(a.getPersistentData(), BREEDER))
                || id.equals(ResearchNbt.text(b.getPersistentData(), BREEDER));
        offspring.getPersistentData().putString(BREEDER, id);
        birth(p, BuiltInRegistries.ENTITY_TYPE.getKey(offspring.getType()).toString(),
                offspring.getUUID().toString(), next);
    }

    static void birth(Project p, String species, String offspring, boolean next) {
        if (p.done(2)) return;
        CompoundTag record = child(child(p.tag(), "species"), species);
        if (record.contains("passed")) return;
        CompoundTag young = child(record, "young");
        if (young.contains(offspring)) return;
        if (young.size() < 4) young.putBoolean(offspring, true);
        if (next) record.putBoolean("generation", true);
        p.set("lastBirths", young.size());
        p.set("lastGeneration", record.contains("generation") ? 1 : 0);
        if (young.size() == 4 && record.contains("generation")) {
            record.putBoolean("passed", true);
            if (p.increment(2)) p.tag().remove("species");
        }
    }
}
