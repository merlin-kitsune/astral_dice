package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.client.EffectCardCooldownDisplay;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(GuiGraphics.class)
public abstract class EffectCardCooldownMixin {
    // 复用原版冷却遮罩。限定在查询冷却后的第一个 float 存储点，不改物品使用判定。
    @ModifyVariable(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemCooldowns;getCooldownPercent(Lnet/minecraft/world/item/Item;F)F")),
            at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private float astralDice$effectCardCooldown(float vanilla, Font font, ItemStack stack) {
        return EffectCardCooldownDisplay.progress(stack, vanilla);
    }
}
