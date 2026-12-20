package com.merlinkitsune.astral_dice.network;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

final class ActionBarTransport {
    private ActionBarTransport() {}

    static void send(ServerPlayer player, Component message, int ticks) {
        PacketDistributor.sendToPlayer(player, new ActionBarPayload(message, ticks));
    }
}
