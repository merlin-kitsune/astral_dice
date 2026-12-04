package com.merlinkitsune.astral_dice.mixin.trade;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VillagerTrade.class)
public interface VillagerTradeTemplateAccess {
    @Accessor("wants")
    TradeCost astralDice$getWants();

    @Accessor("additionalWants")
    Optional<TradeCost> astralDice$getAdditionalWants();

    @Accessor("gives")
    ItemStackTemplate astralDice$getGives();

    @Accessor("givenItemModifiers")
    List<LootItemFunction> astralDice$getGivenItemModifiers();
    @Accessor("doubleTradePriceEnchantments")
    Optional<HolderSet<Enchantment>> astralDice$getDoubleTradePriceEnchantments();
}
