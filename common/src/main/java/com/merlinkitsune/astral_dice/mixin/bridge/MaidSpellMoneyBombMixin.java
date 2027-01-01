package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.MoneyBombSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Maid Spell checks the same non-player entity as an ally in both Incoming and Pre. */
@Pseudo
@Mixin(targets = "com.github.yimeng261.maidspell.event.MaidSpellAllyEvents", remap = false)
abstract class MaidSpellMoneyBombMixin {
    @Inject(method = "isFriendlyDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)Z",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void astralDice$allowBombSelfHit(LivingEntity victim, DamageSource source,
                                                    CallbackInfoReturnable<Boolean> callback) {
        if (MoneyBombSource.hitsSelf(source, victim)) callback.setReturnValue(false);
    }
}
