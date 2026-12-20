package com.merlinkitsune.astral_dice.network;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

final class ActionBarTransport {
    private ActionBarTransport() {}

    static void send(ServerPlayer player, Component message, int ticks) {
        ModNetwork.sendToPlayer(player, new ModNetwork.ActionBarMessage(message, ticks));
    }
}
