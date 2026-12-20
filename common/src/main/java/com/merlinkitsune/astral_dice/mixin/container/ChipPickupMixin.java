package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ChipPickupMixin {
    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void astralDice$checkChipPickup(Player player, CallbackInfo ci) {
        if (ChipResearch.locked(player, ((ItemEntity) (Object) this).getItem())) ci.cancel();
    }
}
