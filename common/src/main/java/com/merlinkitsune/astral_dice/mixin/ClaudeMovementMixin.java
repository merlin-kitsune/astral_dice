package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class ClaudeMovementMixin {
    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void astralDice$banMovement(MoverType type, Vec3 movement, CallbackInfo ci) {
        if ((Object) this instanceof LivingEntity living && ClaudeBanEffect.banned(living)) {
            living.setDeltaMovement(Vec3.ZERO);
            ci.cancel();
        }
    }
}
