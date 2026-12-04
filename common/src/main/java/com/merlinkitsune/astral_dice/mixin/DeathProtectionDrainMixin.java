package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage.TotemDrainTarget;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntity.class)
abstract class DeathProtectionDrainMixin implements TotemDrainTarget {
    @Unique
    private DamageSource astralDice$drainSource;
    @Unique
    private int astralDice$drainAmount;

    @Override
    public void astralDice$prepareTotemDrain(DamageSource source, int amount) {
        this.astralDice$drainSource = source;
        this.astralDice$drainAmount = amount;
    }

    @Override
    public void astralDice$settleTotemDrain(DamageSource source) {
        if (this.astralDice$drainSource != source) return;
        int amount = this.astralDice$drainAmount;
        this.astralDice$drainSource = null;
        this.astralDice$drainAmount = 0;
        if ((Object) this instanceof Player player && player.isAlive()) {
            player.heal(amount);
        }
    }
}
