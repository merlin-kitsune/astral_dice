package com.merlinkitsune.astral_dice.item.sign;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

final class SignActiveTargetStorage extends SavedData {
    private static final String KEY = "astral_dice_sign_active_targets";
    private static final Codec<SignActiveTargetState> CODEC = SignActiveTargetState.CODEC
            .fieldOf("casts").codec();

    private static final Factory<SignActiveTargetStorage> FACTORY = new Factory<>(
            () -> new SignActiveTargetStorage(new SignActiveTargetState()), SignActiveTargetStorage::load, null);

    final SignActiveTargetState state;

    private SignActiveTargetStorage(SignActiveTargetState state) {
        this.state = state;
    }

    private static SignActiveTargetStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        return new SignActiveTargetStorage(CODEC.parse(NbtOps.INSTANCE, tag)
                .result().orElseGet(SignActiveTargetState::new));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow();
    }

    static SignActiveTargetStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, KEY);
    }

    static SignActiveTargetStorage find(MinecraftServer server) {
        return server.overworld().getDataStorage().get(FACTORY, KEY);
    }
}
