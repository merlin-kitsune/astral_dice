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
import java.util.function.BooleanSupplier;

/** 记录每次原版受击调用的实际扣血，供需要红心伤害的立牌结算。 */
public final class SignHealthDamage {
    private static final ThreadLocal<Deque<Hit>> HITS = ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<DamageInvocation> INVOCATION = new ThreadLocal<>();

    private SignHealthDamage() {
    }

    static void noteDiceAttack(Player attacker, LivingEntity target, DamageSource source) {
        if (!PaparaSignItem.hasBite(attacker)) return;
        Hit hit = HITS.get().peek();
        if (matches(hit, target, source, currentInvocation(target, source))) {
            hit.bitingAttacker = attacker;
        }
    }

    public static void measure(LivingEntity target, DamageSource source, Runnable applyDamage) {
        if (target.level().isClientSide()) {
            applyDamage.run();
            return;
        }
        Deque<Hit> hits = HITS.get();
        Hit hit = new Hit(target, source, currentInvocation(target, source));
        hits.push(hit);

        try {
            try {
                applyDamage.run();
            } finally {
                hits.pop();
            }
            settle(hit);
        } finally {
            if (hit.invocation == null) {
                recordNestedChange(enclosingHit(hits, target), target, hit.healthBefore, hit.absorptionBefore);
            }
            if (hits.isEmpty()) HITS.remove();
        }
    }

    private static void settle(Hit hit) {
        float healthLost = hit.recordedAtPost ? hit.postHealthLost : healthLost(hit);
        float absorptionLost = hit.recordedAtPost ? hit.postAbsorptionLost : absorptionLost(hit);
        DamageInvocation current = hit.invocation;
        if (current != null && current.negated) return;
        if (hit.bitingAttacker != null && (healthLost > 0.0F || absorptionLost > 0.0F)) {
            hit.bitingAttacker.heal(biteHealing(healthLost));
        }
        if (!(hit.target instanceof Player player) || healthLost <= 0.0F) return;
        float meleeHealthLost = healthLost > 10.0F && isMelee(hit.source) ? healthLost : 0.0F;
        int healing = drainsHealth(player, hit.source) ? biteHealing(healthLost) : 0;
        if (current != null && !player.isAlive()) {
            current.meleeHealthLost = meleeHealthLost;
            current.healing = healing;
        } else {
            applyPlayerHealthLoss(player, meleeHealthLost, healing);
        }
    }

    private static float healthLost(Hit hit) {
        return Math.max(0.0F, hit.healthBefore - hit.target.getHealth() - hit.nestedHealthLost);
    }

    private static float absorptionLost(Hit hit) {
        return hit.absorptionBefore - hit.target.getAbsorptionAmount() - hit.nestedAbsorptionLost;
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

    private static boolean drainsHealth(Player player, DamageSource source) {
        return PaparaSignItem.hasBite(player) && isHostileHit(player, source);
    }

    public static boolean withDamageInvocation(LivingEntity target, DamageSource source, BooleanSupplier hurt) {
        if (target.level().isClientSide()) return hurt.getAsBoolean();
        Deque<Hit> hits = HITS.get();
        Hit enclosing = outerHitToAdjust(hits, target);
        if (hits.isEmpty()) HITS.remove();
        float healthBefore = target.getHealth();
        float absorptionBefore = target.getAbsorptionAmount();
        DamageInvocation current = push(target, source);
        try {
            boolean result = hurt.getAsBoolean();
            finish(current);
            return result;
        } finally {
            restore(current);
            // 内层保命与回补也计入内层净变化，外层只读取自己的实扣血。
            recordNestedChange(enclosing, target, healthBefore, absorptionBefore);
        }
    }

    private static Hit outerHitToAdjust(Deque<Hit> hits, LivingEntity target) {
        Hit hit = enclosingHit(hits, target);
        if (hit == null) return null;
        // 同一目标的中层调用若尚未进入 actuallyHurt，由中层完整记录其生命变化。
        for (DamageInvocation parent = INVOCATION.get(); parent != null && parent != hit.invocation;
             parent = parent.outer) {
            if (parent.target == target) return null;
        }
        return hit;
    }

    private static Hit enclosingHit(Deque<Hit> hits, LivingEntity target) {
        for (Hit hit : hits) {
            if (hit.target == target) return hit;
        }
        return null;
    }

    private static void recordNestedChange(Hit enclosing, LivingEntity target, float healthBefore,
                                           float absorptionBefore) {
        if (enclosing == null) return;
        enclosing.nestedHealthLost += healthBefore - target.getHealth();
        enclosing.nestedAbsorptionLost += absorptionBefore - target.getAbsorptionAmount();
    }

    private static DamageInvocation push(LivingEntity target, DamageSource source) {
        DamageInvocation current = new DamageInvocation(target, source, INVOCATION.get());
        INVOCATION.set(current);
        return current;
    }

    private static void restore(DamageInvocation current) {
        if (current.outer == null) {
            INVOCATION.remove();
        } else {
            INVOCATION.set(current.outer);
        }
    }

    private static boolean matches(Hit hit, LivingEntity target, DamageSource source, DamageInvocation invocation) {
        return hit != null && hit.target == target && hit.source == source && hit.invocation == invocation;
    }

    static void beforePost(LivingEntity target, DamageSource source) {
        Deque<Hit> hits = HITS.get();
        Hit hit = hits.peek();
        if (hits.isEmpty()) HITS.remove();
        DamageInvocation invocation = currentInvocation(target, source);
        if (matches(hit, target, source, invocation)) {
            // 旧版在 actuallyHurt 内通知 POST。记录脚本可能恢复生命之前的读数。
            if (!hit.recordedAtPost) {
                hit.postHealthLost = healthLost(hit);
                hit.postAbsorptionLost = absorptionLost(hit);
                hit.recordedAtPost = true;
            }
            return;
        }
        // 新版在保命判定后发送 POST，先结算本次立牌效果。
        if (invocation != null) finish(invocation);
    }

    public static void negateFatalDamage(Player player, DamageSource source) {
        DamageInvocation pending = currentInvocation(player, source);
        if (pending == null) return;
        pending.negated = true;
        pending.meleeHealthLost = 0.0F;
        pending.healing = 0;
    }

    private static DamageInvocation currentInvocation(LivingEntity target, DamageSource source) {
        DamageInvocation current = INVOCATION.get();
        return current != null && current.target == target && current.source == source ? current : null;
    }

    private static void finish(DamageInvocation damage) {
        float meleeHealthLost = damage.meleeHealthLost;
        int healing = damage.healing;
        damage.meleeHealthLost = 0.0F;
        damage.healing = 0;
        if (damage.target instanceof Player player) applyPlayerHealthLoss(player, meleeHealthLost, healing);
    }

    private static final class DamageInvocation {
        private final LivingEntity target;
        private final DamageSource source;
        private final DamageInvocation outer;
        private float meleeHealthLost;
        private int healing;
        private boolean negated;

        private DamageInvocation(LivingEntity target, DamageSource source, DamageInvocation outer) {
            this.target = target;
            this.source = source;
            this.outer = outer;
        }
    }

    private static int biteHealing(float healthLost) {
        return Math.max(1, (int) healthLost / 2);
    }

    private static final class Hit {
        private final LivingEntity target;
        private final DamageSource source;
        private final DamageInvocation invocation;
        private final float healthBefore;
        private final float absorptionBefore;
        private float nestedHealthLost;
        private float nestedAbsorptionLost;
        private Player bitingAttacker;
        private float postHealthLost;
        private float postAbsorptionLost;
        private boolean recordedAtPost;

        private Hit(LivingEntity target, DamageSource source, DamageInvocation invocation) {
            this.target = target;
            this.source = source;
            this.invocation = invocation;
            this.healthBefore = target.getHealth();
            this.absorptionBefore = target.getAbsorptionAmount();
        }
    }
}
