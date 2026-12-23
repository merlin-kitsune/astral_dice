package com.merlinkitsune.astral_dice.party;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.UUID;

/** Logical-client mirror. Never read to authorize a server action, even in a local game. */
public final class PartyMirror {
    private static volatile PartyProtocol.View current;
    private static volatile PartyProtocol.Page lastPage;
    public static PartyProtocol.Page page() { return lastPage; }
    private PartyMirror() {}

    public static void receive(PartyProtocol.View view) {
        if (view == null || view.page() != null) lastPage = view == null ? null : view.page();
        current = view;
    }
    public static PartyProtocol.View view() { return current; }

    public static boolean isTeammate(UUID playerId) {
        var view = current;
        return view != null && playerId != null && view.party() != null
                && !playerId.equals(view.viewer()) && view.allies().contains(playerId);
    }

    public static Component highlightTeammateName(UUID playerId, Component original) {
        if (original == null || !isTeammate(playerId)) return original;
        return original.copy().withStyle(style -> style.withColor(ChatFormatting.YELLOW));
    }

    static UUID id(UUID player) {
        var view = current;
        if (view == null) return null;
        return player.equals(view.viewer()) || view.allies().contains(player) ? view.party() : null;
    }

    static boolean hostile(UUID a, UUID b, boolean includeCombat) {
        var view = current;
        if (view == null) return false;
        UUID other = a.equals(view.viewer()) ? b : b.equals(view.viewer()) ? a : null;
        return other != null && (view.declared().contains(other) || includeCombat && view.temporary().contains(other));
    }
}
