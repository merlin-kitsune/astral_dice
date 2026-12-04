package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class SignHealthDamageServerMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void astralDice$beginSignDamage(ServerLevel level, DamageSource source, float amount,
                                           CallbackInfoReturnable<Boolean> cir) {
        SignHealthDamage.begin((LivingEntity) (Object) this, source);
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void astralDice$finishSignDamage(CallbackInfoReturnable<Boolean> cir) {
        SignHealthDamage.finish((LivingEntity) (Object) this);
    }
}
