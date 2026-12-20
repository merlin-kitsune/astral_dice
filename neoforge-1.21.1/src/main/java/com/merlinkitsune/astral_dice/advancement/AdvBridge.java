package com.merlinkitsune.astral_dice.advancement;

import net.neoforged.neoforge.common.util.FakePlayer;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

final class AdvBridge {
    private AdvBridge() {}

    static float bestHit(ServerPlayer player) {
        return Adv.state(player).getFloat("BestHit");
    }

    static AdvancementProgress progress(ServerPlayer player, String id) {
        if (player instanceof FakePlayer) return null;
        var entry = ((ServerLevel) player.level()).getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath("astral_dice", "party/" + id));
        return entry == null ? null : player.getAdvancements().getOrStartProgress(entry);
    }

    static boolean grant(ServerPlayer player, String id, String key) {
        if (player instanceof FakePlayer) return false;
        var entry = ((ServerLevel) player.level()).getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath("astral_dice", "party/" + id));
        if (entry == null) return false;
        var criterion = player.getAdvancements().getOrStartProgress(entry).getCriterion(key);
        return criterion != null && !criterion.isDone() && player.getAdvancements().award(entry, key);
    }
}
