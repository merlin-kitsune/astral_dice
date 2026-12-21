package com.merlinkitsune.astral_dice.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Global Events targets online, non-spectating players from every dimension of the server. */
public final class GlobalEventAudience {
    private GlobalEventAudience() {
    }

    public static List<Player> collect(ServerLevel level, Player triggerer) {
        List<Player> players = new ArrayList<>();
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (!player.isSpectator()) {
                players.add(player);
            }
        }
        // Preserve the triggerer's precedence when an effect compares tied players.
        if (players.remove(triggerer)) {
            players.add(0, triggerer);
        }
        return players;
    }

    public static List<Player> resolve(ServerLevel level, List<Player> audience, boolean acrossDimensions) {
        List<Player> players = new ArrayList<>(audience.size());
        for (Player original : audience) {
            ServerPlayer player = acrossDimensions ? findLive(level, original.getUUID()) : findEligible(level, original.getUUID());
            if (player != null && (acrossDimensions || player.level() == level)) {
                players.add(player);
            }
        }
        return players;
    }

    static ServerPlayer findLive(ServerLevel level, UUID id) {
        ServerPlayer player = findEligible(level, id);
        return player != null && player.isAlive() && !player.isRemoved() ? player : null;
    }

    public static ServerPlayer findEligible(ServerLevel level, UUID id) {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
        return player == null || player.isSpectator() ? null : player;
    }
}
