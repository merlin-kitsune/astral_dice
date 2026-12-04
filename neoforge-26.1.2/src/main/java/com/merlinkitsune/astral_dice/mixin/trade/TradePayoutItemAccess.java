package com.merlinkitsune.astral_dice.mixin.trade;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.functions.SetItemFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SetItemFunction.class)
public interface TradePayoutItemAccess {
    @Accessor("item")
    Holder<Item> astralDice$getItem();
}
