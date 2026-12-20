package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.client.ChipResearchDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(ItemStack.class)
public abstract class LockedChipTooltipMixin {
    @Inject(method = {"getHoverName", "getDisplayName"}, at = @At("HEAD"), cancellable = true)
    private void astralDice$hideChipName(CallbackInfoReturnable<Component> cir) {
        if (ChipResearchDisplay.hidden((ItemStack) (Object) this)) cir.setReturnValue(ChipResearchDisplay.name());
    }

    @Inject(method = "getTooltipLines", at = @At("HEAD"), cancellable = true)
    private void astralDice$hideChipText(CallbackInfoReturnable<List<Component>> cir) {
        if (ChipResearchDisplay.hidden((ItemStack) (Object) this)) cir.setReturnValue(ChipResearchDisplay.tooltip());
    }

    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void astralDice$hideChipDetails(CallbackInfoReturnable<Optional<?>> cir) {
        if (ChipResearchDisplay.hidden((ItemStack) (Object) this)) cir.setReturnValue(Optional.empty());
    }

    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void astralDice$hideChipRarity(CallbackInfoReturnable<Rarity> cir) {
        if (ChipResearchDisplay.hidden((ItemStack) (Object) this)) cir.setReturnValue(Rarity.COMMON);
    }
}
