package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.ForgeMeleeSettlement;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Record health and absorption loss at the native writes, outside mod hook callbacks. */
@Mixin({LivingEntity.class, Player.class})
public abstract class LivingDamagePostBridgeMixin {
    @ModifyArg(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"),
            require = 0)
    private float astralDice$beforeLivingHealthWrite(float nextHealth) {
        ForgeMeleeSettlement.beforeHealthWrite((LivingEntity) (Object) this, nextHealth);
        return nextHealth;
    }

    @ModifyArg(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V"),
            require = 0)
    private float astralDice$beforePlayerHealthWrite(float nextHealth) {
        ForgeMeleeSettlement.beforeHealthWrite((LivingEntity) (Object) this, nextHealth);
        return nextHealth;
    }

    @Inject(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = {
                    @At(value = "INVOKE", shift = At.Shift.AFTER,
                            target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"),
                    @At(value = "INVOKE", shift = At.Shift.AFTER,
                            target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V")
            }, require = 1)
    private void astralDice$afterHealthWrite(DamageSource source, float amount, CallbackInfo callback) {
        ForgeMeleeSettlement.afterHealthWrite((LivingEntity) (Object) this, source);
    }

    @ModifyArg(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V", ordinal = 0),
            require = 0)
    private float astralDice$beforeLivingAbsorptionWrite(float nextAbsorption) {
        ForgeMeleeSettlement.beforeAbsorptionWrite((LivingEntity) (Object) this);
        return nextAbsorption;
    }

    @ModifyArg(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V", ordinal = 0),
            require = 0)
    private float astralDice$beforePlayerAbsorptionWrite(float nextAbsorption) {
        ForgeMeleeSettlement.beforeAbsorptionWrite((LivingEntity) (Object) this);
        return nextAbsorption;
    }

    @Inject(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = {
                    @At(value = "INVOKE", shift = At.Shift.AFTER, ordinal = 0,
                            target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V"),
                    @At(value = "INVOKE", shift = At.Shift.AFTER, ordinal = 0,
                            target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V")
            }, require = 1)
    private void astralDice$afterAbsorptionWrite(DamageSource source, float amount, CallbackInfo callback) {
        ForgeMeleeSettlement.afterAbsorptionWrite((LivingEntity) (Object) this, source);
    }
}
