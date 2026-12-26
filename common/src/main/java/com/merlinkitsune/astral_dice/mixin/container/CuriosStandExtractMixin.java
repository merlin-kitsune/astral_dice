package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignCounterTransfer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.common.inventory.DynamicStackHandler;

import java.util.function.Function;

@Mixin(value = DynamicStackHandler.class, remap = false)
public abstract class CuriosStandExtractMixin {
    @Shadow
    protected Function<Integer, SlotContext> ctxBuilder;

    @Inject(method = "extractItem", at = @At("RETURN"))
    private void astralDice$onExtractStandSign(int slot, int amount, boolean simulate,
                                               CallbackInfoReturnable<ItemStack> cir) {
        if (simulate) return;
        ItemStack removed = cir.getReturnValue();
        if (removed == null || removed.isEmpty() || !(removed.getItem() instanceof BaseSignItem)) return;
        SlotContext ctx = SignCounterTransfer.standContext(ctxBuilder, slot);
        SignCounterTransfer.onCuriosSlotRemoved(ctx, removed);
    }
}
