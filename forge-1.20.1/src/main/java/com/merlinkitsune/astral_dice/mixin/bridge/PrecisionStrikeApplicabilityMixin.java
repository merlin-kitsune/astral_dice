package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.effect.PrecisionStrikeApplication;
import com.merlinkitsune.astral_dice.effect.PrecisionStrikeEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class PrecisionStrikeApplicabilityMixin {
    @Redirect(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private boolean astralDice$checkPrecisionStrike(LivingEntity target, MobEffectInstance effect) {
        if (effect.getEffect() instanceof PrecisionStrikeEffect
                && PrecisionStrikeApplication.consumeApproval(target, effect)) return true;
        return target.canBeAffected(effect);
    }
}
