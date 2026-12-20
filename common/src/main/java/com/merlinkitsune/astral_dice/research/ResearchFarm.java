package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchTopic.HEALING;

public final class ResearchFarm {
    private static final String BREEDER = "astral_dice:research_breeder";

    private ResearchFarm() {}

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
