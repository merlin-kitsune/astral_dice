package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.MagicCoreRewards.Pending;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class MagicCoreRewardStorage extends SavedData {
    private static final SavedDataType<MagicCoreRewardStorage> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("astral_dice", "magic_core_rewards"),
            () -> new MagicCoreRewardStorage(new Pending()),
            Pending.CODEC.xmap(MagicCoreRewardStorage::new, storage -> storage.pending), null);

    final Pending pending;

    private MagicCoreRewardStorage(Pending pending) {
        this.pending = pending;
    }

    static MagicCoreRewardStorage get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    static MagicCoreRewardStorage find(MinecraftServer server) {
        return server.overworld().getDataStorage().get(TYPE);
    }
}
