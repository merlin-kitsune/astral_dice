package com.merlinkitsune.astral_dice.event;

import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import com.merlinkitsune.astral_dice.damage.DamageRuleReloadListener;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.data.AnvilUpgradeReloadListener;
import com.merlinkitsune.astral_dice.data.LootInjectionReloadListener;
import com.merlinkitsune.astral_dice.data.ShopDataReloadListener;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 把数据包 reload listener 挂到 Forge 1.20.1 的重载流程。 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class AstralDataReloadHandler {

    private AstralDataReloadHandler() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new AnvilUpgradeReloadListener());
        event.addListener(new LootInjectionReloadListener());
        event.addListener(new ShopDataReloadListener());
        event.addListener(new DamageRuleReloadListener());
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        DamageRuleReloadListener.activate(event.getServer().getResourceManager());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            DamageRuleReloadListener.activate(event.getPlayerList().getServer().getResourceManager());
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DamageRuleReloadListener.deactivate();
        com.merlinkitsune.astral_dice.item.sign.SignChoiceSessions.clearAll();
    }

}
