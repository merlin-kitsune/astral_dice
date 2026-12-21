package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.effect.ChargeEffect;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

final class RepulsionOwner {
    private RepulsionOwner() {}

    static LivingEntity resolve(ServerLevel level, UUID id) {
        var player = level.getServer().getPlayerList().getPlayer(id);
        if (player != null) return player;
        return level.getEntity(id) instanceof LivingEntity actor && ActorAuthority.registered(actor) ? actor : null;
    }

    static boolean hasSign(LivingEntity actor) {
        return SignEquipCheck.hasSign(actor, ModItems.LINGLING_SIGN.get());
    }

    static boolean active(LivingEntity actor) {
        if (actor == null || !CurioSlotUtil.hasDiceEquipped(actor)) return false;
        return actor instanceof Player || PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                && hasSign(actor);
    }

    static boolean charge(LivingEntity actor) {
        int before = ChargeEffect.getStacks(actor);
        if (actor instanceof Player player) ChargeManager.addStacks(player, 1);
        else ChargeEffect.addStacks(actor, 1);
        return ChargeEffect.getStacks(actor) > before;
    }
}
