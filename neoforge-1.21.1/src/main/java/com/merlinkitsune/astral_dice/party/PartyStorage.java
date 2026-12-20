package com.merlinkitsune.astral_dice.party;


import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

final class PartyStorage extends SavedData {
    private static final String KEY = "astral_dice_parties";
    private static final Codec<PartySave> CODEC = PartySave.CODEC;

    private static final Factory<PartyStorage> FACTORY = new Factory<>(
            () -> new PartyStorage(new PartySave()), PartyStorage::load, null);

    private final PartySave state;
    final PartyManager manager;

    private PartyStorage(PartySave state) {
        this.state = state;
        state.ledger().attach(this::setDirty);
        this.manager = new PartyManager(this, state);
    }

    private static PartyStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        return new PartyStorage(CODEC.parse(NbtOps.INSTANCE, tag)
                .result().orElseThrow(() -> new IllegalStateException("Invalid Astral Dice party save")));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow();
    }

    static PartyStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, KEY);
    }
}
