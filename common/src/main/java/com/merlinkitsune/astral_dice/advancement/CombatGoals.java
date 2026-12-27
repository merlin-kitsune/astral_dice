package com.merlinkitsune.astral_dice.advancement;

import com.merlinkitsune.astral_dice.network.ChatNotices;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.sign.JasmineSignItem;
import com.merlinkitsune.astral_dice.item.sign.PandamanSignItem;
import com.merlinkitsune.astral_dice.item.sign.PandamanSkill;
import com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem;
import net.minecraft.world.damagesource.DamageSource;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/** Captured alongside the dice roll. No rerolls and no extra damage sources. */
public final class CombatGoals {
    public boolean naturalOne, soup, floor, forced, guided, bypass, attackCard, meito, temporary;
    public boolean shieldBreak, repulsion;
    public java.util.UUID investigationOwner;
    private java.util.List<Player> ninthFans;
    private Attempt previousSoup;
    private boolean overflow;

    public static void meleePower(LivingEntity attacker, LivingEntity target, DamageSource source) {
        if (Attempt.find(attacker, "curse") == null || ZhaoSignItem.activeOverflowAttackBonus(attacker) <= 0) return;
        var hit = DamageRuleRegistry.currentHit(source, target);
        if (hit != null && hit.meleeAttacker() == attacker && PartyRelations.isHostileTo(attacker, target))
            hit.goals().overflow = true;
    }

    /** Consume the streak at attack entry. Only a confirmed hit may carry it forward. */
    public static DamageRuleRegistry.Hit beginHit(
            DamageRuleRegistry.Hit hit) {
        if (hit.meleeAttacker() instanceof ServerPlayer p && !hit.isCounter()) {
            var streak = Attempt.take(p, "soup");
            if (streak != null) hit.goals().previousSoup = streak;
        }
        return hit;
    }

    public void mappedHit(ServerPlayer p, int face, boolean paired) {
        if (!soup) return;
        var next = Attempt.begin(p, "soup");
        next.count = nextStreak(previousSoup == null ? 0 : previousSoup.count,
                previousSoup == null ? 0 : previousSoup.face, face, paired);
        next.face = face;
        if (next.count >= 3) Adv.award(p, "h63");
    }

    static int nextStreak(int previous, int last, int face, boolean paired) {
        return paired && last + face == 7 && (face == 1 || face == 6) ? Math.min(3, previous + 1) : 1;
    }

    public void ninth(Player kangel) {
        if (ninthFans == null) ninthFans = new java.util.ArrayList<>();
        ninthFans.add(kangel);
    }

    public void settle(LivingEntity target, LivingEntity attacker, boolean active, int attackRoll,
                       int defenseRoll, float lost) {
        if (overflow) Adv.award(attacker, "h45");
        if (shieldBreak && lost == 0 && target instanceof Player p
                && ModAttachments.getRenShieldHealth(p) <= 0) Adv.award(p, "h44");
        if (ninthFans != null && attacker instanceof Player ame)
            for (var kangel : ninthFans) SocialGoals.ninth(ame, kangel, target);
        if (!(attacker instanceof ServerPlayer p) || !active || attackRoll <= 0) return;
        // 接头成功只看这次已确认的标记命中，不依赖是否另有独立追加伤害。
        if (investigationOwner != null) Adv.pair(p, Adv.online(p, investigationOwner), "n24");
        if (repulsion) Adv.award(p, "h50");
        TrialGoals.attack(p, target);
        boolean enemy = target instanceof Mob && PartyRelations.isHostileTo(p, target);
        boolean fatal = lost > 0 && target.getHealth() <= 0;
        if (attackCard) {
            Adv.award(p, "n04");
            if (meito && Adv.has(p, "h06", "exchanged")) Adv.award(p, "h06");
            if (enemy && lost > 0 && Float.isFinite(lost)) personalBest(p, lost);
        }
        if (enemy) {
            if (lost > 0) Adv.award(p, "n02");
            if (BattleChipItem.snakeStacks(p) >= 3) Adv.award(p, "h60");
            if (fatal) {
                Adv.award(p, "n06");
                if (naturalOne && attackRoll == 1 && defenseRoll == 6) Adv.award(p, "h10");
                if (ModAttachments.getFeatherAttack(p) >= BattleChipItem.FEATHER_CAP
                        && BattleChipItem.equipped(p, ModItems.ELEGANT_FEATHER_CHIP)) Adv.award(p, "h58");
                if (JasmineSignItem.isPotentialFullStackActive(p)) Adv.award(p, "h72");
            }
        }
        if (forced && bypass) Adv.award(p, "h36");
        if (guided && !forced && Attempt.take(p, "guided") != null) Adv.award(p, "h38");
        if (floor && attackRoll == 6) Adv.award(p, "h70");
        if (temporary) temporary(p, false);
    }

    private static void personalBest(ServerPlayer player, float lost) {
        if (lost <= AdvBridge.bestHit(player)) return;
        Adv.state(player).putFloat("BestHit", lost);
        if (lost >= 15) Adv.step(player, "h01", "15");
        if (lost >= 20) Adv.step(player, "h01", "20");
        if (lost >= 25) Adv.award(player, "h01");
        var display = java.math.BigDecimal.valueOf(lost).setScale(2, java.math.RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
        ChatNotices.send(player, "advancement.astral_dice.best", display);
    }

    public static void temporary(Player p, boolean effect) {
        var a = Attempt.find(p, "nardis");
        if (a == null) return;
        a.count |= effect ? 1 : 2;
        if (a.count == 3) Adv.award(p, "h47");
    }

    public static void opening(Player p, int spent) {
        var a = Attempt.begin(p, "counter");
        a.count = spent;
        var pendant = Attempt.take(p, "pendant");
        if (pendant != null) a.target = pendant.target;
        var cleanup = Attempt.take(p, "drag");
        if (cleanup != null) a.partner = cleanup.target;
    }

    public static void strike(Player p, LivingEntity victim, boolean opened, boolean broken) {
        var a = Attempt.find(p, "counter");
        if (a == null || !CounterStateManager.isActive(p)) return;
        if (opened) {
            Adv.award(p, "n25");
            if (a.matches(victim)) Adv.award(p, "h65");
            if (a.partner != null && !a.partner.equals(victim.getUUID())) Adv.award(p, "h56");
        }
        if (broken) Adv.award(p, "h02");
        if (a.count >= 3 && p.level().getGameTime() - a.start > 200
                && ModAttachments.getSpentCounterExtras(p) >= 2) Adv.award(p, "h66");
        if (victim instanceof Mob && BattleChipItem.equipped(p, ModItems.TEA_CAKE_CHIP)
                && a.targets.size() < 3 && a.targets.add(victim.getUUID()) && a.targets.size() == 3)
            Adv.award(p, "h59");
        var taunt = Attempt.find(p, "taunt");
        if (taunt != null && Attempt.find(p, "meal") != null && PandamanSignItem.isEquipped(p)
                && ModAttachments.getPandamanTauntSource(victim).filter(p.getUUID()::equals).isPresent()) {
            taunt.targets.add(victim.getUUID());
            taunt.ready |= PandamanSkill.counterBonus(p.getMaxHealth(), p.getHealth()) >= PandamanSkill.MAX_COUNTER_BONUS;
            if (taunt.ready && taunt.targets.size() >= 2) Adv.award(p, "h43");
        }
    }
}
