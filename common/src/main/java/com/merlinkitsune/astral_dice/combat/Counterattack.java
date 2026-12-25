package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.advancement.CombatGoals;
import com.merlinkitsune.astral_dice.apiimpl.ActorTargets;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.ModItems;

import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.item.sign.MosesSignItem;
import com.merlinkitsune.astral_dice.item.sign.PandamanSkill;
import com.merlinkitsune.astral_dice.item.sign.SignHookDispatcher;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatContext;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 技能决定如何开启状态，反击共用同一次对骰和伤害派发。 */
public final class Counterattack {
    private static boolean resolving;

    private Counterattack() {}

    private static DamageSource settling;
    private static boolean confirmed;

    public static void confirm(DamageSource source) {
        if (resolving && source == settling) confirmed = true;
    }
    static boolean isResolving() {
        return resolving;
    }

    static void onHurt(LivingEntity player, DamageSource incoming, DamageRuleRegistry.Hit hit) {
        if (resolving || hit.isCounter() || hit.suppressesCounter() || DiceCombatEvents.isInternalAoe()) return;
        if (!(incoming.getEntity() instanceof LivingEntity attacker) || attacker == player) return;
        if (hit.meleeAttacker() != attacker) return;
        if (CounterStateManager.ready(player)) fire(player, attacker, false);
    }

    /** 锁零闪避已取消受伤事件，沿用同一扣层与防重逻辑。 */
    static void onBrokenDodge(LivingEntity player, LivingEntity attacker) {
        fire(player, attacker, true);
    }

    private static void fire(LivingEntity player, LivingEntity attacker, boolean lockedDodge) {
        if (!PartyRelations.isHostileTo(player, attacker)) return;
        // Protect both directions of a player/companion fight before taking a charge.
        // Hostile creatures with no player identity still follow creature hostility rules.
        if (PartyRelations.principalId(player) != null && PartyRelations.principalId(attacker) != null
                && !ActorTargets.mayDamage(player, attacker)) return;
        if (resolving || !(player.level() instanceof ServerLevel level)
                || attacker.level() != level || !attacker.isAlive() || !player.isAlive()) return;
        DamageSource source = ModDamageTypes.counterDamage(level, player);
        if (DamageRuleRegistry.isImmune(attacker, source)) return;
        resolving = true;
        try {
            boolean opened = !CounterStateManager.isActive(player);
            if (!DeathTriggerGuard.claimPair(attacker, player, "counter",
                    () -> CounterStateManager.onHit(player))) return;
            if (MosesSignItem.locksRoll(attacker, player)) {
                DiceCombatEvents.dodgeLockedCounter(attacker, player, source);
            } else {
                DiceCombatContext ctx = DiceCombatEvents.counterContext(player, attacker, false);
                CombatStatContext stats = new CombatStatContext(player, attacker, source, false);
                double attack = attackPower(player, ctx, stats);
                double defense = DiceCombatEvents.counterDefensePower(player, attacker, ctx, stats);
                double damage = MeleeCombatRules.diceBattleDamage(attack, defense) + bonus(player);
                int before = CounterStateManager.charges(player);
                settling = source;
                confirmed = false;
                DiceCombatEvents.dealCounterDamage(level, player, attacker, source, (float) damage);
                if (confirmed && player instanceof Player owner) CombatGoals.strike(owner, attacker, opened, lockedDodge
                        && CounterStateManager.charges(player) > before && !MosesSignItem.locksRoll(owner, attacker));
            }
            SignHookDispatcher.fireDodgeCounter(player, attacker);
        } finally {
            settling = null;
            resolving = false;
        }
    }

    static double beforeRolls(Player player) {
        DiceCombatContext ctx = DiceCombatEvents.counterContext(player, player, true);
        CombatStatContext stats = new CombatStatContext(player, player, null, true);
        return Math.max(0.0, attackPower(player, ctx, stats)) + bonus(player);
    }

    private static double bonus(LivingEntity player) {
        int sign = player instanceof Player owner ? SignSkillUpgrade.SOURI_COUNTER_DAMAGE.value(owner, 0)
                : SignSkillUpgrade.SOURI_COUNTER_DAMAGE.value(SignEquipCheck.findActiveSign(player, ModItems.SOURI_SIGN.get()), 0);
        return sign + BattleChipItem.counterBonus(player);
    }

    private static double attackPower(LivingEntity player, DiceCombatContext ctx, CombatStatContext stats) {
        double base = DiceCombatModifiers.builtinAttackPower(ctx, DiceCombatEvents.counterBase(player))
                + DiceCombatModifiers.investigationAttackPower(stats.attacker(), stats.target());
        double attack = DiceCombatEvents.applyAttackStatModifiers(ctx, stats, base);
        double multiplier = DiceCombatEvents.dicePointMultiplier(player);
        attack += ctx.baseDice * multiplier;
        if (SignEquipCheck.isEquipped(player, ModItems.PANDAMAN_SIGN.get())) {
            attack += PandamanSkill.counterBonus(player.getMaxHealth(), player.getHealth());
        }
        return DiceCombatEvents.finishDiceAttack(ctx, stats, attack, multiplier);
    }
}
