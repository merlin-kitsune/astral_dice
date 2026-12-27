package com.merlinkitsune.astral_dice.event;

import net.minecraft.world.entity.Mob;

/** 仅门控死亡时的单件护甲投掷，不改实体保存的掉率、装备替换或战利品表。 */
public final class EliteArmorDrops {
    private EliteArmorDrops() {}

    public static float filterChance(Mob mob, float chance) {
        // 原版用大于 1 的值标记捡拾物。也保留整合包显式设置的必掉和禁掉。
        if (!(chance > 0.0F && chance < 1.0F)
                || !DiceKillLootHandler.isResearchElite(mob) || DiceKillLootHandler.isBoss(mob)) {
            return chance;
        }
        // 独立放行四分之一，放行时继续原版完整判定，使抢夺增量也同比降低。
        return mob.getRandom().nextInt(4) == 0 ? chance : 0.0F;
    }
}
