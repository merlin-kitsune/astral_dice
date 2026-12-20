package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.party.PartyManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Direct combat changes both players' disposition. Death and logout never delete a saved party. */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class PlayerHostilityTrackerEvents {

    private PlayerHostilityTrackerEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHealthLoss(LivingDamageEvent.Post event) {
        PartyManager.onHealthLoss(event.getEntity(), event.getSource(), event.getHealthDamage());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!event.isCanceled() && event.getEntity() instanceof ServerPlayer player)
            PartyManager.endCombat(player);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getEntity() instanceof ServerPlayer player)
            PartyManager.endCombat(player);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PartyManager.login(player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PartyManager.logout(player);
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        PartyManager.tick(event.getServer());
    }
}
