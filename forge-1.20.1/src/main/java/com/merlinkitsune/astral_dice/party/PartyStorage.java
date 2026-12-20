package com.merlinkitsune.astral_dice.party;


import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

final class PartyStorage extends SavedData {
    private static final String KEY = "astral_dice_parties";
    private static final Codec<PartySave> CODEC = PartySave.CODEC;

    private final PartySave state;
    final PartyManager manager;

    private PartyStorage(PartySave state) {
        this.state = state;
        state.ledger().attach(this::setDirty);
        this.manager = new PartyManager(this, state);
    }

    private static PartyStorage load(CompoundTag tag) {
        return new PartyStorage(CODEC.parse(NbtOps.INSTANCE, tag)
                .result().orElseThrow(() -> new IllegalStateException("Invalid Astral Dice party save")));
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow(false, message -> { throw new IllegalStateException(message); });
    }

    static PartyStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(PartyStorage::load, () -> new PartyStorage(new PartySave()), KEY);
    }
}
