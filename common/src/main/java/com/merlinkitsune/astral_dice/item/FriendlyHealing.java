package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.advancement.WitherChallenge;
import com.merlinkitsune.astral_dice.item.chip.FriendshipBadgeChipItem;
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

    public static void giveLayers(Player giver, LivingEntity target, int points) {
        if (points <= 0 || target.level().isClientSide() || !target.isAlive() || !canReceive(target)) return;
        addPersonal(target, points);
        FriendshipBadgeChipItem.onHealApplied(giver, target);
    }

    public static float heal(Player giver, LivingEntity target, float amount) {
        return applyHealing(giver, target, amount, true);
    }

    /** 外包结算保留施治者和挑战进度，不发放徽章奖励，也不占用治疗触发间隔。 */
    public static float healWithoutBadge(Player giver, LivingEntity target, float amount) {
        return applyHealing(giver, target, amount, false);
    }

    private static float applyHealing(Player giver, LivingEntity target, float amount, boolean notifyBadge) {
        float before = target.getHealth();
        target.heal(amount);
        float restored = target.getHealth() - before;
        WitherChallenge.healed(giver, target, before);
        // 满血也可接受治疗。受伤时若本次回血被取消，则不消耗徽章的触发机会。
        if (notifyBadge && amount > 0 && (restored > 0 || before >= target.getMaxHealth())) {
            FriendshipBadgeChipItem.onHealingEffect(giver, target);
        }
        return restored;
    }
}
