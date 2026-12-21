package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.party.PartyApi;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Never resolves a chunk or reuses a previously observed owner after a transfer. */
public final class ActorAuthority {
    private ActorAuthority() {}

    public static boolean live(LivingEntity actor) {
        if (actor == null || !(actor.level() instanceof ServerLevel level) || !level.getServer().isSameThread()
                || !actor.isAlive() || actor.isRemoved() || actor.isSpectator()) return false;
        return actor instanceof Player ? level.getServer().getPlayerList().getPlayer(actor.getUUID()) == actor
                : level.getEntity(actor.getUUID()) == actor;
    }

    public static boolean registered(LivingEntity actor) {
        return live(actor) && !(actor instanceof Player) && PlayerLikeTargets.isPlayerLike(actor);
    }

    /** Commit is final even when an addon's optional synchronization hook fails. */
    public static void changed(PlayerLikeTargets.Handler handler, LivingEntity actor) {
        if (handler == null) return;
        try {
            handler.inventoryChanged(actor);
        } catch (RuntimeException failure) {
            org.slf4j.LoggerFactory.getLogger(ActorAuthority.class).error("Actor inventory sync failed", failure);
        }
    }

    public static boolean companion(LivingEntity actor) {
        return live(actor) && PartyApi.companionOwner(actor).isPresent();
    }

    public static ServerPlayer owner(LivingEntity actor) {
        if (!live(actor)) return null;
        var server = ((ServerLevel) actor.level()).getServer();
        var owner = PartyApi.companionOwner(actor).map(server.getPlayerList()::getPlayer).orElse(null);
        return live(owner) ? owner : null;
    }
}
