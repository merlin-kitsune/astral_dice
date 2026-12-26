package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignCounterTransfer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotContext;

@Mixin(value = ItemStackHandler.class, remap = false)
public abstract class CuriosStandSetMixin {
    @Shadow
    protected NonNullList<ItemStack> stacks;

    @Inject(method = "setStackInSlot", at = @At("HEAD"))
    private void astralDice$onSetStandSign(int slot, ItemStack stack, CallbackInfo ci) {
        if (!((Object) this instanceof DynamicStackHandlerAccessor accessor)) return;
        if (slot < 0 || slot >= this.stacks.size()) return;
        ItemStack previous = this.stacks.get(slot);
        if (previous == null || previous.isEmpty() || previous == stack || !(previous.getItem() instanceof BaseSignItem)) return;
        SlotContext ctx = SignCounterTransfer.standContext(accessor.astralDice$ctxBuilder(), slot);
        SignCounterTransfer.onCuriosSlotRemoved(ctx, previous);
    }

    @Inject(method = "setStackInSlot", at = @At("TAIL"))
    private void astralDice$onSetStandSignTail(int slot, ItemStack stack, CallbackInfo ci) {
        if (!((Object) this instanceof DynamicStackHandlerAccessor accessor)) return;
        if (slot < 0 || slot >= this.stacks.size()) return;
        ItemStack current = this.stacks.get(slot);
        if (current == null || current.isEmpty() || !(current.getItem() instanceof BaseSignItem)) return;
        SlotContext ctx = SignCounterTransfer.standContext(accessor.astralDice$ctxBuilder(), slot);
        SignCounterTransfer.onCuriosSlotInserted(ctx, current);
    }

    @Inject(method = "insertItem", at = @At("RETURN"))
    private void astralDice$onInsertStandSign(int slot, ItemStack stack, boolean simulate,
                                              CallbackInfoReturnable<ItemStack> cir) {
        if (simulate || !((Object) this instanceof DynamicStackHandlerAccessor accessor)) return;
        if (slot < 0 || slot >= this.stacks.size() || stack == null || stack.isEmpty()) return;
        if (cir.getReturnValue() == stack) return;
        ItemStack current = this.stacks.get(slot);
        if (current == null || current.isEmpty() || !(current.getItem() instanceof BaseSignItem)) return;
        SlotContext ctx = SignCounterTransfer.standContext(accessor.astralDice$ctxBuilder(), slot);
        SignCounterTransfer.onCuriosSlotInserted(ctx, current);
    }
}
