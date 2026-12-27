package com.merlinkitsune.astral_dice.combat;


import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.item.RenShieldHealth;
import com.merlinkitsune.astral_dice.item.RenShieldManager;
import com.merlinkitsune.astral_dice.item.chip.RailgunChipItem;
import com.merlinkitsune.starengine.api.combat.damage.DamagePhase;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/** State for a Forge damage call, from the attack event through the death check. */
public final class ForgeMeleeSettlement {
    private static final ThreadLocal<Hit> CURRENT = new ThreadLocal<>();

    private ForgeMeleeSettlement() {
    }

    public static Hit enter(LivingEntity target, DamageSource source, boolean playerEntry) {
        Hit previous = CURRENT.get();
        if (target.level().isClientSide()) return previous;
        if (previous != null && previous.target == target && previous.source == source
                && (previous.awaitingHurtEntry || (!playerEntry && previous.delegatingToLivingEntity))) {
            previous.awaitingHurtEntry = false;
            previous.delegatingToLivingEntity = false;
        } else {
            CURRENT.set(new Hit(target, source));
        }
        return previous;
    }

    enum HurtResult {
        REJECTED, ACCEPTED, DAMAGED
    }

    /** Forge may report success from hurt even when no damage reached health or absorption. */
    public static boolean hurtWithConfirmation(LivingEntity target, DamageSource source, float amount) {
        return hurtWithResult(target, source, amount) == HurtResult.DAMAGED;
    }

    static HurtResult hurtWithResult(LivingEntity target, DamageSource source, float amount) {
        if (target.level().isClientSide()) return HurtResult.REJECTED;
        Hit previous = CURRENT.get();
        Hit hit = new Hit(target, source);
        hit.awaitingHurtEntry = true;
        CURRENT.set(hit);
        try {
            if (!target.hurt(source, amount)) return HurtResult.REJECTED;
            return hit.inflictedDamage > 0.0F ? HurtResult.DAMAGED : HurtResult.ACCEPTED;
        } finally {
            exit(previous);
        }
    }

    public static void delegatePlayerHurt(LivingEntity target, DamageSource source) {
        Hit hit = currentHit(target, source);
        if (hit != null) hit.delegatingToLivingEntity = true;
    }

    public static DamageRuleRegistry.Hit damageHit(LivingEntity target, DamageSource source) {
        Hit hit = currentHit(target, source);
        return hit == null ? null : hit.damage;
    }

    public static void duringHit(LivingEntity target, DamageSource source, float rawDamage, Runnable applyDamage) {
        Hit hit = currentHit(target, source);
        if (hit == null) {
            applyDamage.run();
            return;
        }
        hit.rawDamage = rawDamage;
        hit.applyingDamage = true;
        try {
            applyDamage.run();
        } finally {
            hit.applyingDamage = false;
        }
        // 原版先扣吸收，骰战会覆盖这笔预扣。只按修正后的最终抵扣结算一次。
        if (hit.absorbedDamage > 0.0F) {
            RenShieldHealth.onAbsorbed(target, hit.absorbedDamage);
        }
        if (hit.healthDamage > 0.0F || hit.absorbedDamage > 0.0F) {
            hit.inflictedDamage = Math.max(0.0F, hit.settledHealthDamage) + hit.absorbedDamage;
        }
        if (hit.healthDamage > 0.0F) {
            com.merlinkitsune.astral_dice.party.PartyManager.onHealthLoss(target, source, hit.healthDamage);
            DamageBridge.fire(DamagePhase.POST, target, source, hit.healthDamage);
            com.merlinkitsune.astral_dice.item.sign.SignHookDispatcher.fireHealthDamage(target, source, hit.healthDamage, hit.settledHealthDamage);
        }
        if (hit.inflictedDamage > 0.0F) {
            hit.damage.actualLoss(hit.healthDamage);
            hit.damage.confirmHit(target, source);
            hit.damage.runSpellHitEffects();
            RailgunChipItem.onAttackHit(target, source, hit.inflictedDamage);
        }
    }

    public static boolean rememberSpellHit(LivingEntity target, DamageSource source, Consumer<LivingHurtEvent> onHit) {
        Hit hit = currentHit(target, source);
        if (hit == null) return false;
        hit.spellHit = onHit;
        return true;
    }

    public static boolean dispatchPreparedSpellHit(LivingHurtEvent event) {
        Hit hit = currentHit(event.getEntity(), event.getSource());
        if (hit == null || hit.spellHit == null) return false;
        Consumer<LivingHurtEvent> onHit = hit.spellHit;
        hit.spellHit = null;
        if (event.getAmount() > 0.0F) onHit.accept(event);
        return true;
    }

    public static void captureAbsorption(LivingEntity target, DamageSource source, float amount) {
        Hit hit = currentHit(target, source);
        if (hit == null || !(amount > 0.0F)) return;
        if (hit.damage.meleeAttacker() == null) return;
        float shield = RenShieldManager.remainingShieldAbsorption(target);
        // Use the amount returned by ForgeHooks.onLivingHurt for ordinary registered mob attacks.
        if (hit.damage.attackerUsesEquipment() && !hit.damage.isDiceBattle()
                && !(hit.damage.meleeAttacker() instanceof Player)) {
            // The first curse is applied again after defense, just as on NeoForge.
            hit.rawDamage = amount / hit.damage.firstCurseMultiplier();
        }
        hit.snapshot = new Snapshot(target.getAbsorptionAmount(), shield, hit.rawDamage);
    }

    public static float applyDamageAfterArmor(LivingEntity target, DamageSource source, float amount) {
        Hit hit = currentHit(target, source);
        if (hit == null || !hit.applyingDamage) return amount;
        hit.victimFactor = DiceCombatModifiers.victimDamageFactor(target, source);
        float adjusted = amount > 0.0F ? (float) (amount * hit.victimFactor) : amount;
        // Melee runs the same reduction after replacing vanilla's calculated damage.
        if (hit.damage.meleeAttacker() != null || adjusted <= 0.0F) return adjusted;
        float bonus = (float) ((DiceCombatModifiers.baseMarkDamageBonus(target, source)
                + DiceCombatModifiers.markedTargetDamageBonus(target, source)
                + DiceCombatModifiers.concealmentMarkDamageBonus(target, source)) * hit.victimFactor);
        float damage = DamageRuleRegistry.reduce(target, source, adjusted + bonus);
        // 与近战一致，非近战也在减免完成后按独立的护盾余额截断。
        float shield = RenShieldManager.remainingShieldAbsorption(target);
        if (shield > 0 && shield <= 2 && damage > shield) hit.damage.goals().shieldBreak = true;
        return shield > 0.0F ? Math.min(shield, damage) : damage;
    }

    static double victimFactorFor(LivingEntity target, DamageSource source) {
        Hit hit = currentHit(target, source);
        return hit == null ? 1.0 : hit.victimFactor;
    }

    public static boolean isApplyingDamageTo(LivingEntity target) {
        Hit hit = CURRENT.get();
        return hit != null && hit.target == target && hit.applyingDamage;
    }

    public static void beforeAbsorptionWrite(LivingEntity target) {
        Hit hit = CURRENT.get();
        if (hit != null && hit.target == target && hit.applyingDamage) {
            hit.absorptionBefore = target.getAbsorptionAmount();
        }
    }

    public static void afterAbsorptionWrite(LivingEntity target, DamageSource source) {
        Hit hit = currentHit(target, source);
        if (hit != null && hit.applyingDamage) {
            hit.absorbedDamage = Math.max(0.0F, hit.absorptionBefore - target.getAbsorptionAmount());
        }
    }

    static void recordMeleeAbsorption(LivingEntity target, DamageSource source, float absorbedDamage) {
        Hit hit = currentHit(target, source);
        if (hit != null) hit.absorbedDamage = absorbedDamage;
    }

    public static void beforeHealthWrite(LivingEntity target, float nextHealth) {
        Hit hit = CURRENT.get();
        if (hit == null || hit.target != target || !hit.applyingDamage) return;
        hit.healthBefore = target.getHealth();
        hit.settledHealthDamage = hit.healthBefore - nextHealth;
    }

    public static void afterHealthWrite(LivingEntity target, DamageSource source) {
        Hit hit = currentHit(target, source);
        if (hit != null) hit.healthDamage = hit.healthBefore - target.getHealth();
    }

    static Snapshot snapshotFor(LivingEntity target, DamageSource source) {
        Hit hit = currentHit(target, source);
        return hit == null ? null : hit.snapshot;
    }

    private static Hit currentHit(LivingEntity target, DamageSource source) {
        Hit hit = CURRENT.get();
        return hit != null && hit.target == target && hit.source == source ? hit : null;
    }

    public static void exit(Hit previous) {
        if (previous == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(previous);
        }
    }

    record Snapshot(float absorption, float shield, float rawDamage) {
    }

    public static final class Hit {
        private final LivingEntity target;
        private final DamageSource source;
        private final DamageRuleRegistry.Hit damage;
        private boolean awaitingHurtEntry;
        private boolean delegatingToLivingEntity;
        private float inflictedDamage;
        private boolean applyingDamage;
        private float rawDamage;
        private double victimFactor = 1.0;
        private Snapshot snapshot;
        private Consumer<LivingHurtEvent> spellHit;
        private float absorptionBefore;
        private float absorbedDamage;
        private float healthBefore;
        private float healthDamage;
        private float settledHealthDamage;

        private Hit(LivingEntity target, DamageSource source) {
            this.target = target;
            this.source = source;
            this.damage = DiceCombatEvents.beginHit(source, target);
        }
    }
}
