package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.MagicCoreRewards.Pending;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

final class MagicCoreRewardStorage extends SavedData {
    private static final String KEY = "astral_dice_magic_core_rewards";
    private static final Codec<Pending> CODEC = Pending.CODEC;

    final Pending pending;

    private MagicCoreRewardStorage(Pending pending) {
        this.pending = pending;
    }

    private static MagicCoreRewardStorage load(CompoundTag tag) {
        return new MagicCoreRewardStorage(CODEC.parse(NbtOps.INSTANCE, tag)
                .result().orElseGet(Pending::new));
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, pending).getOrThrow(false, message -> { throw new IllegalStateException(message); });
    }

    static MagicCoreRewardStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(MagicCoreRewardStorage::load, () -> new MagicCoreRewardStorage(new Pending()), KEY);
    }

    static MagicCoreRewardStorage find(MinecraftServer server) {
        return server.overworld().getDataStorage().get(MagicCoreRewardStorage::load, KEY);
    }
}
