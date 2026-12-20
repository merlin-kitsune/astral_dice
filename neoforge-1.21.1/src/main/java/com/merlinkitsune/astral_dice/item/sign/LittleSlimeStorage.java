package com.merlinkitsune.astral_dice.item.sign;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

final class LittleSlimeStorage extends SavedData {
    private static final String KEY = "astral_dice_little_slimes";
    private static final Codec<LittleSlimeState> CODEC = LittleSlimeState.CODEC
            .fieldOf("placements").codec();

    private static final Factory<LittleSlimeStorage> FACTORY = new Factory<>(
            () -> new LittleSlimeStorage(new LittleSlimeState()), LittleSlimeStorage::load, null);

    final LittleSlimeState state;

    private LittleSlimeStorage(LittleSlimeState state) {
        this.state = state;
    }

    private static LittleSlimeStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        return new LittleSlimeStorage(CODEC.parse(NbtOps.INSTANCE, tag)
                .result().orElseGet(LittleSlimeState::new));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow();
    }

    static LittleSlimeStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, KEY);
    }

    static LittleSlimeStorage find(MinecraftServer server) {
        return server.overworld().getDataStorage().get(FACTORY, KEY);
    }
}
