package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
abstract class ClaudeMobMixin {
    // Suppress decisions only while banned. Never serialize a temporary NoAI flag.
    @Inject(method = "isEffectiveAi", at = @At("HEAD"), cancellable = true)
    private void astralDice$banAi(CallbackInfoReturnable<Boolean> cir) {
        if (ClaudeBanEffect.suppressesAi((Mob) (Object) this)) cir.setReturnValue(false);
    }
}
