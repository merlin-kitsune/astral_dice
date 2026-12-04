package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.sign.AlanaSignItem;
import com.merlinkitsune.astral_dice.item.sign.PaparaSignItem;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayDeque;
import java.util.Deque;

/** 记录每次原版受击调用的实际扣血，供需要红心伤害的立牌结算。 */
public final class SignHealthDamage {
    private static final ThreadLocal<Deque<Hit>> HITS = ThreadLocal.withInitial(ArrayDeque::new);

    private SignHealthDamage() {
    }

    static void noteDiceAttack(Player attacker, LivingEntity target, DamageSource source) {
        if (!PaparaSignItem.hasBite(attacker)) return;
        Hit hit = HITS.get().peek();
        if (hit != null && hit.target == target && hit.source == source) {
            hit.bitingAttacker = attacker;
        }
    }

    public static void measure(LivingEntity target, DamageSource source, Runnable applyDamage) {
        if (target.level().isClientSide()) {
            applyDamage.run();
            return;
        }
        Deque<Hit> hits = HITS.get();
        Hit hit = new Hit(target, source);
        hits.push(hit);

        try {
            try {
                applyDamage.run();
            } finally {
                hits.pop();
            }
            settle(hit);
        } finally {
            // 把同一目标的嵌套伤害从外层近战的读数中扣除。
            for (Hit parent : hits) {
                if (parent.target != target) continue;
                parent.nestedHealthLost += hit.healthBefore - target.getHealth();
                parent.nestedAbsorptionLost += hit.absorptionBefore - target.getAbsorptionAmount();
                break;
            }
            if (hits.isEmpty()) HITS.remove();
        }
    }

    private static void settle(Hit hit) {
        LivingEntity target = hit.target;
        float healthLost = Math.max(0.0F, hit.healthBefore - target.getHealth() - hit.nestedHealthLost);
        float absorptionLost = hit.absorptionBefore - target.getAbsorptionAmount() - hit.nestedAbsorptionLost;
        if (hit.bitingAttacker != null && (healthLost > 0.0F || absorptionLost > 0.0F)) {
            hit.bitingAttacker.heal(biteHealing(healthLost));
        }
        if (target instanceof Player player && healthLost > 0.0F) {
            if (isMelee(hit.source)) {
                AlanaSignItem.onMeleeHealthDamage(player, healthLost);
            }
            if (PaparaSignItem.hasBite(player) && isHostileHit(player, hit.source)) {
                healBiteVictim(player, hit.source, biteHealing(healthLost));
            }
        }
    }

    private static boolean isMelee(DamageSource source) {
        return source.getEntity() instanceof LivingEntity && source.getDirectEntity() == source.getEntity()
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                    || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)
                    || AstralDicePlatforms.get().isAdditionalMeleeDamage(source));
    }

    private static boolean isHostileHit(Player player, DamageSource source) {
        return !source.is(ModDamageTypes.EXTRA_DAMAGE) && !source.is(ModDamageTypes.UNREDUCIBLE_DAMAGE)
                && !source.is(ModDamageTypes.CARD_COST) && DiceCombatEvents.isHostileAttack(player, source);
    }

    private static void healBiteVictim(Player player, DamageSource source, int amount) {
        if (player.isAlive()) {
            player.heal(amount);
        } else {
            ((TotemDrainTarget) player).astralDice$prepareTotemDrain(source, amount);
        }
    }

    public static void finishProtection(LivingEntity target, DamageSource source) {
        if (target instanceof Player player) {
            ((TotemDrainTarget) player).astralDice$settleTotemDrain(source);
        }
    }

    public interface TotemDrainTarget {
        void astralDice$prepareTotemDrain(DamageSource source, int amount);

        void astralDice$settleTotemDrain(DamageSource source);
    }

    private static int biteHealing(float healthLost) {
        return Math.max(1, (int) healthLost / 2);
    }

    private static final class Hit {
        private final LivingEntity target;
        private final DamageSource source;
        private final float healthBefore;
        private final float absorptionBefore;
        private float nestedHealthLost;
        private float nestedAbsorptionLost;
        private Player bitingAttacker;

        private Hit(LivingEntity target, DamageSource source) {
            this.target = target;
            this.source = source;
            this.healthBefore = target.getHealth();
            this.absorptionBefore = target.getAbsorptionAmount();
        }
    }
}
