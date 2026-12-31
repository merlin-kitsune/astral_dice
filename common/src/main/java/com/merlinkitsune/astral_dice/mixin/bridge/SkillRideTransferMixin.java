package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.item.sign.LukaRide;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class SkillRideTransferMixin {
    // startRiding checks canRide before detaching the current passenger. Forced moves bypass it.
    @Inject(method = "canRide", at = @At("HEAD"), cancellable = true, require = 1)
    private void astralDice$keepSkillVehicle(Entity next, CallbackInfoReturnable<Boolean> callback) {
        if ((Object) this instanceof LivingEntity rider && LukaRide.isRiding(rider)) {
            callback.setReturnValue(false);
        }
    }
}
