package com.merlinkitsune.astral_dice.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.merlinkitsune.astral_dice.combat.SignHealthDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
abstract class SignDamageInvocationMixin {
    @WrapMethod(method = "hurt")
    private boolean astralDice$trackSignDamage(DamageSource source, float amount, Operation<Boolean> original) {
        return SignHealthDamage.withDamageInvocation((LivingEntity) (Object) this, source,
                () -> original.call(source, amount));
    }
}
