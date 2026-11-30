package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.data.AnvilUpgradeReloadListener;
import com.merlinkitsune.astral_dice.data.LootInjectionReloadListener;
import com.merlinkitsune.astral_dice.data.ShopDataReloadListener;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

/** 把数据包 reload listener 挂到 NeoForge 26.1.2 的重载流程。 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class AstralDataReloadHandler {

    private AstralDataReloadHandler() {
    }

    @SubscribeEvent
    public static void onAddReloadListener(AddServerReloadListenersEvent event) {
        // The reload resources hold the final tables after compatibility mods finish rebuilding them.
        var lootTables = event.getServerResources().fullRegistries().lookup().lookupOrThrow(Registries.LOOT_TABLE);
        event.addListener(Identifier.fromNamespaceAndPath("astral_dice", "anvil_upgrade"), new AnvilUpgradeReloadListener());
        event.addListener(Identifier.fromNamespaceAndPath("astral_dice", "loot_injection"), new LootInjectionReloadListener(lootTables));
        event.addListener(Identifier.fromNamespaceAndPath("astral_dice", "shop_data"), new ShopDataReloadListener());
    }
}
