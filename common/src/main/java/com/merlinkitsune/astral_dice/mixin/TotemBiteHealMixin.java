package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage.TotemDrainTarget;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class TotemBiteHealMixin implements TotemDrainTarget {
    @Unique
    private DamageSource astralDice$drainSource;
    @Unique
    private int astralDice$drainAmount;

    @Override
    public void astralDice$prepareTotemDrain(DamageSource source, int amount) {
        this.astralDice$drainSource = source;
        this.astralDice$drainAmount = amount;
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void astralDice$settleTotemDrain(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (this.astralDice$drainSource != source) return;
        int amount = this.astralDice$drainAmount;
        this.astralDice$drainSource = null;
        this.astralDice$drainAmount = 0;
        if (cir.getReturnValueZ() && (Object) this instanceof Player player) {
            player.heal(amount);
        }
    }
}
