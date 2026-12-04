package com.merlinkitsune.astral_dice.mixin.trade;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.merlinkitsune.astral_dice.trade.VillagerExchangeTracker;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractVillager.class)
public abstract class VillagerTradeGenerationMixin {
    @WrapOperation(method = {"addOffersFromItemListings", "addOffersFromItemListingsWithoutDuplicates"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/trading/VillagerTrade;getOffer("
                    + "Lnet/minecraft/world/level/storage/loot/LootContext;)Lnet/minecraft/world/item/trading/MerchantOffer;"))
    private static MerchantOffer astralDice$recordGeneratedOffer(VillagerTrade trade, LootContext context,
                                                                 Operation<MerchantOffer> original) {
        MerchantOffer offer = original.call(trade, context);
        if (offer != null && context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof VillagerExchangeTracker tracker) {
            tracker.astralDice$recordGeneratedExchange(trade);
        }
        return offer;
    }
}
