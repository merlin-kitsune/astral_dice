package com.merlinkitsune.astral_dice.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.merlinkitsune.astral_dice.combat.SignHealthDamage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class SignHealthDamageServerMixin {

    @WrapOperation(method = "hurtServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private void astralDice$measureHealthDamage(LivingEntity target, ServerLevel level, DamageSource source,
                                               float amount, Operation<Void> original) {
        SignHealthDamage.measure(target, source, () -> original.call(target, level, source, amount));
    }

    @WrapMethod(method = "hurtServer")
    private boolean astralDice$trackSignDamage(ServerLevel level, DamageSource source, float amount,
                                               Operation<Boolean> original) {
        return SignHealthDamage.withDamageInvocation((LivingEntity) (Object) this, source,
                () -> original.call(level, source, amount));
    }
}
