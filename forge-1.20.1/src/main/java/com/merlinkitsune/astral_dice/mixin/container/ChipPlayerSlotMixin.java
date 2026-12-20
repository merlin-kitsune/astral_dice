package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.shop.ChipResearchSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class ChipPlayerSlotMixin {
    @Inject(method = "getSlot", at = @At("RETURN"), cancellable = true)
    private void astralDice$checkAssignedChip(int index, CallbackInfoReturnable<SlotAccess> cir) {
        SlotAccess slot = cir.getReturnValue();
        if (slot != null && slot != SlotAccess.NULL) cir.setReturnValue(new ChipResearchSlot((Player) (Object) this, slot));
    }
}
