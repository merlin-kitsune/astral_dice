package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.combat.ForgeMeleeSettlement;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class RegisteredMitigationMixin {
    @Shadow
    protected abstract void hurtArmor(DamageSource source, float amount);

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"), cancellable = true)
    private void astralDice$skipSettledCounterArmor(DamageSource source, float amount,
                                                   CallbackInfoReturnable<Float> callback) {
        if (!DiceCombatEvents.hasSettledCounterDefense(source) || source.is(DamageTypeTags.BYPASSES_ARMOR)) return;
        hurtArmor(source, amount);
        callback.setReturnValue(amount);
    }

    // Both native actuallyHurt paths read this result before subtracting absorption.
    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void astralDice$applyPostArmorModifiers(DamageSource source, float amount,
                                                   CallbackInfoReturnable<Float> callback) {
        float current = callback.getReturnValueF();
        float adjusted = ForgeMeleeSettlement.applyDamageAfterArmor((LivingEntity) (Object) this, source, current);
        if (adjusted != current) callback.setReturnValue(adjusted);
    }
}
