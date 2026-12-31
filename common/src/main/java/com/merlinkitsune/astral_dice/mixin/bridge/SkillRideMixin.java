package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.item.sign.LukaRide;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class SkillRideMixin {
    // Suppress the rider's request, never the vehicle's forced ejection or lifecycle cleanup.
    @Inject(method = "wantsToStopRiding", at = @At("HEAD"), cancellable = true, require = 1)
    private void astralDice$keepSkillSeat(CallbackInfoReturnable<Boolean> callback) {
        if (LukaRide.isRiding((Player) (Object) this)) callback.setReturnValue(false);
    }
}
