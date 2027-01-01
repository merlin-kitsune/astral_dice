package com.merlinkitsune.astral_dice.damage;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

/** Keep the bomb's death and friendly-fire rules local to this particular self-hit. */
public final class MoneyBombSource extends DamageSource {
    MoneyBombSource(Holder<DamageType> selfDamage, Entity victim) {
        super(selfDamage, victim, victim);
    }

    public static boolean hitsSelf(DamageSource source, Entity victim) {
        return source instanceof MoneyBombSource && victim != null
                && source.getEntity() == victim && source.getDirectEntity() == victim;
    }
}
