package com.merlinkitsune.astral_dice.event;

import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import com.merlinkitsune.astral_dice.damage.DamageRuleReloadListener;
import com.merlinkitsune.astral_dice.data.AnvilUpgradeReloadListener;
import com.merlinkitsune.astral_dice.data.LootInjectionReloadListener;
import com.merlinkitsune.astral_dice.data.ShopDataReloadListener;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * 注册服务端数据包监听器。此时战利品注册表已完成加载，监听器使用本次重载的最终表。
 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class AstralDataReloadHandler {

    private AstralDataReloadHandler() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new AnvilUpgradeReloadListener());
        event.addListener(new LootInjectionReloadListener(event.getRegistryAccess().registryOrThrow(Registries.LOOT_TABLE)));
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
