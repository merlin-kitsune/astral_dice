package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class SignActiveTargetStorage extends SavedData {
    private static final SavedDataType<SignActiveTargetStorage> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("astral_dice", "sign_active_targets"),
            () -> new SignActiveTargetStorage(new SignActiveTargetState()),
            SignActiveTargetState.CODEC.xmap(SignActiveTargetStorage::new, storage -> storage.state), null);

    final SignActiveTargetState state;

    private SignActiveTargetStorage(SignActiveTargetState state) {
        this.state = state;
    }

    static SignActiveTargetStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    static SignActiveTargetStorage find(MinecraftServer server) {
        return server.overworld().getDataStorage().get(TYPE);
    }
}
