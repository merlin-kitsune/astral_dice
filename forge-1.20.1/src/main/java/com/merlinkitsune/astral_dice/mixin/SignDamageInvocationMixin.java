package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 在常规的 HEAD 取消处理之后开始跟踪。
@Mixin(value = LivingEntity.class, priority = 100)
abstract class SignDamageInvocationMixin {
    @Inject(method = "hurt", at = @At("HEAD"))
    private void astralDice$beginSignDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        SignHealthDamage.beginDamageInvocation((LivingEntity) (Object) this, source);
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void astralDice$endSignDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        SignHealthDamage.endDamageInvocation((LivingEntity) (Object) this, source);
    }
}
