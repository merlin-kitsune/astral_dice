package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class LittleSlimeStorage extends SavedData {
    private static final SavedDataType<LittleSlimeStorage> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("astral_dice", "little_slimes"),
            () -> new LittleSlimeStorage(new LittleSlimeState()),
            LittleSlimeState.CODEC.xmap(LittleSlimeStorage::new, storage -> storage.state), null);

    final LittleSlimeState state;

    private LittleSlimeStorage(LittleSlimeState state) {
        this.state = state;
    }

    static LittleSlimeStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    static LittleSlimeStorage find(MinecraftServer server) {
        return server.overworld().getDataStorage().get(TYPE);
    }
}
