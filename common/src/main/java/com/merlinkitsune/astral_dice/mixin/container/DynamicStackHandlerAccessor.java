package com.merlinkitsune.astral_dice.mixin.container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.common.inventory.DynamicStackHandler;

import java.util.function.Function;

@Mixin(value = DynamicStackHandler.class, remap = false)
public interface DynamicStackHandlerAccessor {
    @Accessor("ctxBuilder")
    Function<Integer, SlotContext> astralDice$ctxBuilder();
}
