package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.MoneyBombSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Only change the first friendly flag, so the guard still releases any preceding protection. */
@Pseudo
@Mixin(targets = "com.github.yimeng261.maidspell.utils.FriendlyDamageHealthGuard", remap = false)
abstract class MaidSpellBombHealthMixin {
    @ModifyVariable(method = {
            "onDamageAttempt(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)V",
            "shouldBlockDeath(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)Z"
    }, at = @At(value = "STORE", ordinal = 0), ordinal = 0, remap = false, require = 0)
    private static boolean astralDice$checkBombVictim(boolean friendly, LivingEntity victim, DamageSource source) {
        return friendly && !MoneyBombSource.hitsSelf(source, victim);
    }
}
