package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.MagicCoreRewards.Pending;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

final class MagicCoreRewardStorage extends SavedData {
    private static final String KEY = "astral_dice_magic_core_rewards";
    private static final Codec<Pending> CODEC = Pending.CODEC;

    private static final Factory<MagicCoreRewardStorage> FACTORY = new Factory<>(
            () -> new MagicCoreRewardStorage(new Pending()), MagicCoreRewardStorage::load, null);

    final Pending pending;

    private MagicCoreRewardStorage(Pending pending) {
        this.pending = pending;
    }

    private static MagicCoreRewardStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        return new MagicCoreRewardStorage(CODEC.parse(NbtOps.INSTANCE, tag)
                .result().orElseGet(Pending::new));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, pending).getOrThrow();
    }

    static MagicCoreRewardStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, KEY);
    }

    static MagicCoreRewardStorage find(MinecraftServer server) {
        return server.overworld().getDataStorage().get(FACTORY, KEY);
    }
}
