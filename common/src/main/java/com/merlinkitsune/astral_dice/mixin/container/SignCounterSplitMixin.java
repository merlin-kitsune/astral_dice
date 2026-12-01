package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.item.sign.SignCounterTransfer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class SignCounterSplitMixin {
    @Inject(method = "split", at = @At("RETURN"))
    private void astralDice$clearTransferredSign(int amount, CallbackInfoReturnable<ItemStack> cir) {
        SignCounterTransfer.afterSplit((ItemStack) (Object) this, cir.getReturnValue());
    }
}
