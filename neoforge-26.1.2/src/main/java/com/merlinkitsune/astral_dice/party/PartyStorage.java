package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.party.PartyPersistence;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.util.Either;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class PartyStorage extends SavedData {
    private static final SavedDataType<PartyStorage> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("astral_dice", "parties"),
            () -> new PartyStorage(new PartySave()),
            Codec.either(PartySave.CODEC, PartyPersistence.CODEC)
                    .xmap(data -> data.map(PartyStorage::new, book -> new PartyStorage(new PartySave(book))),
                            storage -> Either.left(storage.state)), null);

    private final PartySave state;
    final PartyManager manager;

    private PartyStorage(PartySave state) {
        this.state = state;
        state.ledger().attach(this::setDirty);
        this.manager = new PartyManager(this, state);
    }

    static PartyStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }
}
