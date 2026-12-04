package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage.FatalPlayerDamage;
import com.merlinkitsune.astral_dice.combat.SignHealthDamage.FatalPlayerDamageTarget;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntity.class)
abstract class FatalSignDamageMixin implements FatalPlayerDamageTarget {
    @Unique
    private FatalPlayerDamage astralDice$fatalSignDamage;

    @Override
    public void astralDice$saveFatalSignDamage(FatalPlayerDamage damage) {
        this.astralDice$fatalSignDamage = damage;
    }

    @Override
    public FatalPlayerDamage astralDice$takeFatalSignDamage(DamageSource source) {
        FatalPlayerDamage damage = this.astralDice$fatalSignDamage;
        if (damage == null || damage.source() != source) return null;
        this.astralDice$fatalSignDamage = null;
        return damage;
    }
}
