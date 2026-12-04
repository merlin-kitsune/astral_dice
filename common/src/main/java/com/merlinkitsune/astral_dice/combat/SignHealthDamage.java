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
        if (!(target instanceof Player player) || healthLost <= 0.0F) return;
        float meleeHealthLost = healthLost > 10.0F && isMelee(hit.source) ? healthLost : 0.0F;
        int healing = PaparaSignItem.hasBite(player) && isHostileHit(player, hit.source)
                ? biteHealing(healthLost) : 0;
        if (meleeHealthLost == 0.0F && healing == 0) return;
        if (player.isAlive()) {
            applyPlayerHealthLoss(player, meleeHealthLost, healing);
        } else {
            // 原版图腾与末影骰子各自在复活时结算。安全气囊抵消本次伤害。
            ((FatalPlayerDamageTarget) player).astralDice$saveFatalSignDamage(
                    new FatalPlayerDamage(hit.source, meleeHealthLost, healing));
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

    private static void applyPlayerHealthLoss(Player player, float meleeHealthLost, int healing) {
        if (meleeHealthLost > 0.0F) {
            AlanaSignItem.onMeleeHealthDamage(player, meleeHealthLost);
        }
        if (healing > 0 && player.isAlive()) {
            player.heal(healing);
        }
    }

    public static void onRevived(Player player, DamageSource source) {
        FatalPlayerDamage damage = ((FatalPlayerDamageTarget) player).astralDice$takeFatalSignDamage(source);
        if (damage != null) {
            applyPlayerHealthLoss(player, damage.meleeHealthLost(), damage.healing());
        }
    }

    public static void finishFatalDamage(LivingEntity target, DamageSource source) {
        if (!(target instanceof Player player)) return;
        FatalPlayerDamage damage = ((FatalPlayerDamageTarget) player).astralDice$takeFatalSignDamage(source);
        if (damage != null && !player.isAlive()) {
            applyPlayerHealthLoss(player, damage.meleeHealthLost(), 0);
        }
    }

    public record FatalPlayerDamage(DamageSource source, float meleeHealthLost, int healing) {
    }

    public interface FatalPlayerDamageTarget {
        void astralDice$saveFatalSignDamage(FatalPlayerDamage damage);

        FatalPlayerDamage astralDice$takeFatalSignDamage(DamageSource source);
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
