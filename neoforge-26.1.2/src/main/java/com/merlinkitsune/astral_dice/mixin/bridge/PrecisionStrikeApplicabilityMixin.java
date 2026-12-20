package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.effect.PrecisionStrikeApplication;
import com.merlinkitsune.astral_dice.effect.PrecisionStrikeEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class PrecisionStrikeApplicabilityMixin {
    @Redirect(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/neoforged/neoforge/common/CommonHooks;canMobEffectBeApplied(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean astralDice$checkPrecisionStrike(LivingEntity target, MobEffectInstance effect, Entity source) {
        if (effect.getEffect().value() instanceof PrecisionStrikeEffect
                && PrecisionStrikeApplication.consumeApproval(target, effect)) return true;
        return CommonHooks.canMobEffectBeApplied(target, effect, source);
    }
}
