package com.merlinkitsune.astral_dice.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.function.Predicate;

/** Shared damage and particle effect for the two lightning chips. */
public final class ElectricShockDamage {
    public static final double RADIUS = 3.0D;

    public record Result(boolean landed, boolean usesHurtWindow) {
        public static final Result MISSED = new Result(false, false);
    }

    private ElectricShockDamage() {
    }

    public static Result strike(ServerLevel level, Vec3 center, DamageSource damageSource, float damage,
                                Predicate<LivingEntity> targets, Set<LivingEntity> attemptedVictims, Runnable onHit) {
        boolean hit = false;
        boolean usesHurtWindow = false;
        for (LivingEntity victim : RadiusTargets.find(level, LivingEntity.class, center, RADIUS,
                entity -> entity.isAlive() && !attemptedVictims.contains(entity) && targets.test(entity))) {
            int immunityBefore = victim.invulnerableTime;
            boolean accepted;
            boolean landed;
            StrikeDamageSource source = new StrikeDamageSource(damageSource);
            DiceCombatEvents.beginAoe();
            try {
                accepted = victim.hurtServer(level, source, damage);
            } finally {
                DiceCombatEvents.endAoe();
            }
            landed = source.landed;
            if (accepted || landed || victim.invulnerableTime > immunityBefore) {
                // An accepted hit can activate death protection even when it deals no damage.
                attemptedVictims.add(victim);
                // Vanilla only rejects weaker damage during the first half of the hurt timer.
                usesHurtWindow |= victim.invulnerableTime > 10;
            }
            if (landed) {
                hit = true;
                ElectricShockFx.sparksAt(level, ElectricShockFx.victimCenter(victim));
                onHit.run();
            }
        }
        if (hit) {
            ElectricShockFx.shockSound(level, center.add(0.0D, 1.0D, 0.0D));
        }
        return hit || usesHurtWindow ? new Result(hit, usesHurtWindow) : Result.MISSED;
    }

    static void confirmSettledStrike(DamageSource source, float damage) {
        if (source instanceof StrikeDamageSource strike && damage > 0.0F) {
            strike.landed = true;
        }
    }

    private static final class StrikeDamageSource extends DamageSource {
        private boolean landed;

        private StrikeDamageSource(DamageSource source) {
            super(source.typeHolder(), source.getDirectEntity(), source.getEntity());
        }
    }
}
