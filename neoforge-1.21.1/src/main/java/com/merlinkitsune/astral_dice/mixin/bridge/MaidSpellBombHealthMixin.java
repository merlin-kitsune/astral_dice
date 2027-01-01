package com.merlinkitsune.astral_dice.mixin.bridge;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.merlinkitsune.astral_dice.damage.MoneyBombSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Let the optional health guard release its own protection for this non-friendly hit. */
@Pseudo
@Mixin(targets = "com.github.yimeng261.maidspell.utils.FriendlyDamageHealthGuard", remap = false)
abstract class MaidSpellBombHealthMixin {
    @ModifyExpressionValue(method = {
            "onDamageAttempt(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)V",
            "shouldBlockDeath(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)Z"
    }, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/github/yimeng261/maidspell/compat/MaidSpellAllyResolver;isFriendlyDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Z"),
            remap = false, require = 0)
    private static boolean astralDice$checkBombVictim(boolean friendly, LivingEntity victim, DamageSource source) {
        return friendly && !MoneyBombSource.hitsSelf(source, victim);
    }
}
