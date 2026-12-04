package com.merlinkitsune.astral_dice.mixin.trade;

import java.util.List;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LootItemConditionalFunction.class)
public interface TradeLootConditionAccess {
    @Accessor("predicates")
    List<LootItemCondition> astralDice$getPredicates();
}
