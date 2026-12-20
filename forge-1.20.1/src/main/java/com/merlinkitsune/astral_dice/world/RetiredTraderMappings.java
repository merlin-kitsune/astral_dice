package com.merlinkitsune.astral_dice.world;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.MissingMappingsEvent;

@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class RetiredTraderMappings {
    private RetiredTraderMappings() {
    }

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(Registries.VILLAGER_PROFESSION, AstralDiceMod.MODID)) {
            if (RetiredTraders.isRetiredProfession(mapping.getKey().toString())) {
                mapping.ignore();
            }
        }
        for (var mapping : event.getMappings(Registries.POINT_OF_INTEREST_TYPE, AstralDiceMod.MODID)) {
            String path = mapping.getKey().getPath();
            if ("card_shop".equals(path) || "chip_shop".equals(path)) {
                mapping.ignore();
            }
        }
    }
}
