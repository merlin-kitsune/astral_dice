package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.event.EventEffects;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.FriendlyHealing;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class FriendshipBadgeChipItem extends BaseChipItem {
    public static final int HEALING_POINTS = 2;
    private static final long HEAL_INTERVAL = 20;
    private static final Map<LivingEntity, Map<UUID, Long>> LAST_HEAL = new WeakHashMap<>();

    public FriendshipBadgeChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return holder != null && CurioSlotUtil.hasDiceEquipped(holder)
                && CurioSlotUtil.hasAnyCurioMatching(holder,
                stack -> stack.is(ModItems.FRIENDSHIP_BADGE.get()) && !ChipResearch.locked(holder, stack));
    }

    private static boolean eligible(LivingEntity giver, LivingEntity target) {
        return giver != null && target != null && !giver.getUUID().equals(target.getUUID())
                && !giver.level().isClientSide() && !target.level().isClientSide()
                && giver.isAlive() && !giver.isSpectator() && target.isAlive() && !target.isSpectator()
                && FriendlyHealing.canReceive(target)
                && isEquipped(giver);
    }

    /** 同一治疗者对同一目标的混合治疗、赠层和药水回调沿用 1 秒去重。 */
    public static void onHealApplied(Player healer, LivingEntity target) {
        onHealApplied((LivingEntity) healer, target);
    }

    public static void onHealApplied(LivingEntity healer, LivingEntity target) {
        if (healer == null) return;
        if (!(healer instanceof Player)
                && !com.merlinkitsune.astral_dice.target.PlayerLikeTargets.supports(healer,
                com.merlinkitsune.astral_dice.target.PlayerLikeTargets.Capability.CHIPS)) return;
        if (!eligible(healer, target)) return;
        long now = healer.level().getGameTime();
        var recent = LAST_HEAL.computeIfAbsent(healer, ignored -> new HashMap<>());
        recent.values().removeIf(tick -> now < tick || now - tick >= HEAL_INTERVAL);
        if (recent.putIfAbsent(target.getUUID(), now) == null) reward(healer, target);
    }

    static void reward(LivingEntity giver, LivingEntity target) {
        FriendlyHealing.addPersonal(giver, HEALING_POINTS);
        FriendlyHealing.addPersonal(target, HEALING_POINTS);
    }

    public static void onHealingEffect(Entity source, LivingEntity target) {
        // 治疗失效只拦截回血，仍可转账或单独赠送治愈层数。
        if (target == null || EventEffects.isHealBlocked(target)) return;
        if (source instanceof Projectile projectile) source = projectile.getOwner();
        else if (source instanceof AreaEffectCloud cloud) source = cloud.getOwner();
        if (source instanceof LivingEntity healer) onHealApplied(healer, target);
    }
}
