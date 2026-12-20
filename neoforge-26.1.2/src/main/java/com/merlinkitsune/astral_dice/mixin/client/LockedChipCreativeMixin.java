package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.client.ChipResearchDisplay;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class LockedChipCreativeMixin {
    @Inject(method = "getTooltipFromContainerItem", at = @At("HEAD"), cancellable = true)
    private void astralDice$hideChipTags(ItemStack stack, CallbackInfoReturnable<List<Component>> cir) {
        if (ChipResearchDisplay.hidden(stack)) cir.setReturnValue(ChipResearchDisplay.tooltip());
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void astralDice$blockLockedChip(Slot slot, int id, int button, ContainerInput type, CallbackInfo ci) {
        if (slot != null && ChipResearchDisplay.hidden(slot.getItem())) ci.cancel();
    }
}
