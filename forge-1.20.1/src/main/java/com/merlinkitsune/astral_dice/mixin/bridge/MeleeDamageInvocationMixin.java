package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.ForgeMeleeSettlement;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class MeleeDamageInvocationMixin {
    @Shadow
    protected abstract void actuallyHurt(DamageSource source, float amount);

    @Redirect(method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private void astralDice$scopeMeleeSnapshot(LivingEntity target, DamageSource source, float amount) {
        // Both call sites use this entity, including virtual dispatch to Player.actuallyHurt.
        ForgeMeleeSettlement.duringHit(target, source, amount, () -> this.actuallyHurt(source, amount));
    }
}
