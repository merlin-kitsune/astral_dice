package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.chip.InfiniteGridChipItem;
import com.merlinkitsune.astral_dice.item.chip.SatelliteChipItem;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.starengine.api.astral.EntityActions.CardCycle;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Lazy expiry keeps a preview read-only. Only a successful play starts a new round. */
public final class ActorCardRound {
    private ActorCardRound() {}
    private static final int CAP = AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS;

    static CardCycle view(int played, long deadline, long now, long fixed, long temporary) {
        boolean active = deadline > now;
        int maximum = (int) Math.min(CAP, EffectCardPeriod.BASE_PLAYS + Math.max(0L, fixed)
                + (active ? Math.max(0L, temporary) : 0L));
        return new CardCycle(active ? Math.max(0, played) : 0, maximum, active ? deadline - now : 0);
    }

    // A one-shot grant may precede the first play. Only an expired, non-zero
    // deadline belongs to a previous round. Accumulated card bonuses are separate.
    static boolean keepsGrant(long deadline, long now) {
        return deadline == 0 || deadline > now;
    }

    static CardCycle read(LivingEntity actor) {
        return read(actor, com.merlinkitsune.astral_dice.item.sign.Permissions.plays(actor));
    }

    static int ordinary(LivingEntity actor) {
        return read(actor, 0).maximum();
    }

    private static CardCycle read(LivingEntity actor, int permitPlays) {
        long now = actor.level().getGameTime();
        long deadline = ModAttachments.getEffectCardCooldownEnd(actor);
        long fixed = (EffectCardPeriod.fateExtraPlay(actor) ? 1 : 0) + Math.max(0L, permitPlays);
        if (keepsGrant(deadline, now)) {
            fixed += ModAttachments.getFuCardCycleBonus(actor);
        }
        long bonus = ModAttachments.getLivingPageCycleBonus(actor);
        if (CurioSlotUtil.hasDiceEquipped(actor)) {
            if (PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)) {
                ItemStack sign = BaseSignItem.equippedSignStack(actor);
                if (keepsGrant(deadline, now)
                        && !com.merlinkitsune.astral_dice.item.sign.KomachiSignItem.isActorGraceExpired(actor))
                    fixed += ModAttachments.getEffectCardBonusPlays(actor);
                fixed += SignSkillUpgrade.KOMACHI_EXTRA_PLAYS.value(sign, 0);
                if (sign.is(ModItems.LINGLING_SIGN.get())) bonus += ModAttachments.getRepulsionCycleBonus(actor);
                bonus += com.merlinkitsune.astral_dice.item.sign.EmaSignItem.extraPlaysThisRound(actor);
            }
            if (PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.CHIPS)) {
                if (BattleChipItem.equipped(actor, ModItems.BIG_BACKPACK_CHIP)) fixed++;
                if (BattleChipItem.equipped(actor, ModItems.NINJA_STAR_CHIP)) fixed++;
                if (InfiniteGridChipItem.isEquipped(actor)) fixed++;
                if (BattleChipItem.equipped(actor, ModItems.ANCIENT_STAFF_CHIP)) fixed += BattleChipItem.STAFF_PLAYS;
                if (ModAttachments.isSatellitePlayBonusActive(actor)) bonus++;
            }
        }
        return view(ModAttachments.getEffectCardPlayCount(actor), deadline, now, fixed, bonus);
    }

    public static void resetExpiredRound(LivingEntity actor) {
        com.merlinkitsune.astral_dice.item.sign.DragonSkill.newRound(actor);
        ModAttachments.setEffectCardCooldownEnd(actor, 0);
        ModAttachments.setEffectCardPlayCount(actor, 0);
        ModAttachments.setFuCardCycleBonus(actor, 0);
        ModAttachments.setLivingPageCycleBonus(actor, 0);
        ModAttachments.setRepulsionCycleBonus(actor, 0);
        ModAttachments.setEffectCardBonusPlays(actor, 0);
        ModAttachments.setEmaCycleBonus(actor, 0);
        ModAttachments.setSatellitePlayBonusActive(actor, false);
    }

    public static boolean grantCycleBonus(LivingEntity actor, int plays) {
        if (actor == null || plays <= 0) return false;
        long now = actor.level().getGameTime();
        long deadline = ModAttachments.getEffectCardCooldownEnd(actor);
        if (deadline > 0 && now >= deadline) {
            resetExpiredRound(actor);
        }
        int current = ModAttachments.getFuCardCycleBonus(actor);
        if (current >= CAP) return false;
        ModAttachments.setFuCardCycleBonus(actor, Math.min(CAP, current + plays));
        return true;
    }

    public static int nextEmaCycleBonus(int current, boolean emaExtraPlay) {
        return emaExtraPlay && current <= 0
                ? com.merlinkitsune.astral_dice.item.sign.EmaSignItem.EXTRA_EFFECT_CARD_PLAYS
                : current;
    }

    static long commit(LivingEntity actor, CardCycle before, BaseEffectCardItem card) {
        return commit(actor, before, card, false);
    }

    static long commit(LivingEntity actor, CardCycle before, BaseEffectCardItem card, boolean emaExtraPlay) {
        com.merlinkitsune.astral_dice.item.sign.ActorSigns.unlockKomachiIfExpired(actor);
        if (before.remainingTicks() == 0
                && !keepsGrant(ModAttachments.getEffectCardCooldownEnd(actor), actor.level().getGameTime())) {
            resetExpiredRound(actor);
        }
        int currentEma = ModAttachments.getEmaCycleBonus(actor);
        int nextEma = nextEmaCycleBonus(currentEma, emaExtraPlay);
        if (nextEma != currentEma) {
            ModAttachments.setEmaCycleBonus(actor, Math.min(CAP, nextEma));
        }
        if (card instanceof FuCardItem)
            ModAttachments.setFuCardCycleBonus(actor, Math.min(CAP, ModAttachments.getFuCardCycleBonus(actor) + 1));
        if (card instanceof RepulsionCardItem) {
            ItemStack sign = SignEquipCheck.findActiveSign(actor, ModItems.LINGLING_SIGN.get());
            int plays = SignSkillUpgrade.LINGLING_REPULSION_PLAYS.value(sign, 0);
            if (plays > 0)
                ModAttachments.setRepulsionCycleBonus(actor, Math.min(CAP, ModAttachments.getRepulsionCycleBonus(actor) + plays));
        }
        ModAttachments.setEffectCardPlayCount(actor, before.played() + 1);
        long ticks = ChargeManager.effectCardCooldownTicks(actor, EffectCardPeriod.COOLDOWN_SECONDS * 20L);
        ModAttachments.setEffectCardCooldownEnd(actor, actor.level().getGameTime() + ticks);
        com.merlinkitsune.astral_dice.item.sign.KomachiSignItem.onActorCardCommitted(actor);
        // The dessert flag grants the same round bonus as EffectCardPeriod.grantCycleBonusPlays.
        // This earned bonus survives gear changes. EffectCardBonusPlays is a different effect.
        CardSettlement.after("effect card chips", () -> {
            if (card instanceof OrbitalStrikeCardItem) SatelliteChipItem.onOrbitalStrikeUsed(actor);
            BattleChipItem.onCommittedPlay(actor,
                    card instanceof ChocolateCakeCardItem, () -> {
                        int value = ModAttachments.getFuCardCycleBonus(actor);
                        if (value >= CAP) return false;
                        ModAttachments.setFuCardCycleBonus(actor, Math.min(CAP, value + BattleChipItem.FLAG_PLAYS));
                        return true;
                    });
        });
        CardSettlement.after("effect card signs", () -> {
            if (card.isHealingEffectCard()) {
                com.merlinkitsune.astral_dice.item.sign.FenSignItem.onHealingCardUsed(actor);
            }
            if (card instanceof HamburgerCardItem || card instanceof ChocolateCakeCardItem) {
                com.merlinkitsune.astral_dice.item.sign.PandamanSignItem.onHealingFoodUsed(
                        actor, card instanceof HamburgerCardItem);
            }
            if (card instanceof HamburgerCardItem || card instanceof ChocolateCakeCardItem
                    || card instanceof DonutCardItem || card instanceof LuxuryFeastCardItem) {
                if (com.merlinkitsune.astral_dice.item.sign.PandamanSignItem.isEquipped(actor)) {
                    com.merlinkitsune.astral_dice.item.CounterStateManager.grantAndCheck(
                            actor, com.merlinkitsune.astral_dice.item.sign.PandamanSkill.COUNTER_PER_MEAL);
                }
            }
            com.merlinkitsune.astral_dice.item.sign.KomachiSignItem.onEffectCardUsed(actor, card.cardTypeId());
        });
        return ticks;
    }
}
