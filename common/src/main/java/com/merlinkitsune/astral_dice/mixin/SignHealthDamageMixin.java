package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
abstract class SignHealthDamageMixin {
    @Shadow
    protected abstract void actuallyHurt(DamageSource source, float amount);

    @Redirect(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private void astralDice$measureHealthDamage(LivingEntity target, DamageSource source, float amount) {
        SignHealthDamage.measure(target, source, () -> this.actuallyHurt(source, amount));
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void astralDice$finishFatalSignDamage(DamageSource source, float amount,
                                                 CallbackInfoReturnable<Boolean> cir) {
        SignHealthDamage.finishFatalDamage((LivingEntity) (Object) this, source);
    }
}
