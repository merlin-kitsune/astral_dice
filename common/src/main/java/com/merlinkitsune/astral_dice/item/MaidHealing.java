package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.event.EventCardService;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/** 女仆使用自己的治愈层数和截止时间，不借用主人的筹码或立牌。 */
public final class MaidHealing {
    private MaidHealing() {}

    public static boolean isMaid(LivingEntity entity) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id != null && id.getNamespace().equals("touhou_little_maid") && id.getPath().equals("maid");
    }

    static boolean supports(LivingEntity target) {
        return !(target instanceof Player) && (isMaid(target) || PlayerLikeTargets.isPlayerLike(target)
                || com.merlinkitsune.starengine.api.party.PartyApi.companionOwner(target).isPresent());
    }

    public static void add(LivingEntity maid, int amount) {
        if (amount <= 0 || !(maid.level() instanceof ServerLevel level) || !maid.isAlive() || !supports(maid)) return;
        boolean start = ModAttachments.getHealingTimerEnd(maid) <= level.getGameTime();
        HealingManager.add(maid, amount);
        if (start) schedule(level, maid);
    }

    /** 区块卸载会暂停原版效果的剩余时长，重载时按治愈截止刻校准。 */
    public static void resume(LivingEntity maid) {
        if (!(maid.level() instanceof ServerLevel level) || !maid.isAlive() || !supports(maid)
                || ModAttachments.getHealingTimerEnd(maid) <= 0) return;
        HealingManager.updateEffect(maid);
        schedule(level, maid);
    }

    private static void schedule(ServerLevel level, LivingEntity maid) {
        long end = ModAttachments.getHealingTimerEnd(maid);
        if (end <= 0) return;
        UUID id = maid.getUUID();
        int delay = (int) Math.max(1L, end - level.getGameTime());
        EventCardService.schedule(level, delay, world -> {
            if (!(world.getEntity(id) instanceof LivingEntity current) || !current.isAlive()
                    || !supports(current) || ModAttachments.getHealingTimerEnd(current) != end) return;
            int points = ModAttachments.getHealingPoints(current) / 2;
            ModAttachments.setHealingPoints(current, points);
            ModAttachments.setHealingTimerEnd(current, 0);
            HealingManager.updateEffect(current);
            if (points > 0) {
                schedule(world, current);
                current.heal(points * AstralGameplayConstants.HEALING_HP_PER_POINT);
            }
        });
    }
}
