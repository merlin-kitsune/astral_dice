package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.advancement.WitherChallenge;
import com.merlinkitsune.astral_dice.event.EventEffects;
import com.merlinkitsune.astral_dice.item.chip.FriendshipBadgeChipItem;
import com.merlinkitsune.astral_dice.item.card.CardSettlement;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 保留施治者，区分向他人发放的治疗和自身结算。 */
public final class FriendlyHealing {
    private FriendlyHealing() {}

    public static boolean canReceive(LivingEntity target) {
        return target instanceof Player || MaidHealing.supports(target);
    }

    /** 拾取、自身补层和徽章奖励不派发施治事件。 */
    public static void addPersonal(LivingEntity target, int points) {
        if (points <= 0) return;
        if (target instanceof Player player) HealingManager.add(player, points);
        else MaidHealing.add(target, points);
    }

    public static void giveLayers(LivingEntity giver, LivingEntity target, int points) {
        if (points <= 0 || target.level().isClientSide() || !target.isAlive() || !canReceive(target)) return;
        addPersonal(target, points);
        notifyGiver(giver, () -> FriendshipBadgeChipItem.onHealApplied(giver, target));
    }

    public static void giveLayers(Player giver, LivingEntity target, int points) {
        giveLayers((LivingEntity) giver, target, points);
    }

    public static float heal(Player giver, LivingEntity target, float amount) {
        return heal((LivingEntity) giver, target, amount);
    }

    public static float heal(LivingEntity giver, LivingEntity target, float amount) {
        return applyHealing(giver, target, amount, true);
    }

    /** Full health still accepts healing cards and their successful-play passives. */
    public static boolean tryHeal(LivingEntity giver, LivingEntity target, float amount) {
        float before = target.getHealth();
        float restored = applyHealing(giver, target, amount, true);
        // Problem Delivery suppresses health restoration, not a legal card play.
        // The badge hook independently rejects healing during this event.
        return played(amount, restored, before, target.getMaxHealth(), EventEffects.isHealBlocked(target));
    }

    /** 外包结算保留施治者和挑战进度，不发放徽章奖励，也不占用治疗触发间隔。 */
    public static float healWithoutBadge(Player giver, LivingEntity target, float amount) {
        return healWithoutBadge((LivingEntity) giver, target, amount);
    }

    public static float healWithoutBadge(LivingEntity giver, LivingEntity target, float amount) {
        return applyHealing(giver, target, amount, false);
    }

    private static float applyHealing(LivingEntity giver, LivingEntity target, float amount, boolean notifyBadge) {
        float before = target.getHealth();
        target.heal(amount);
        float restored = target.getHealth() - before;
        if (giver instanceof Player) WitherChallenge.healed(giver, target, before);
        // 满血也可接受治疗。受伤时若本次回血被取消，则不消耗徽章的触发机会。
        if (notifyBadge && accepted(amount, restored, before, target.getMaxHealth())) {
            notifyGiver(giver, () -> FriendshipBadgeChipItem.onHealingEffect(giver, target));
        }
        return restored;
    }

    // Once a companion has supplied the heal, a passive exception must not refund its payment.
    private static void notifyGiver(LivingEntity giver, Runnable badge) {
        if (giver instanceof Player) badge.run();
        else CardSettlement.after("friendship badge", badge);
    }

    static boolean played(float amount, float restored, float before, float maximum, boolean blockedByEvent) {
        return blockedByEvent ? amount > 0 : accepted(amount, restored, before, maximum);
    }

    static boolean accepted(float amount, float restored, float before, float maximum) {
        return amount > 0 && (restored > 0 || before >= maximum);
    }
}
