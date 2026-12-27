package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import net.minecraft.world.entity.LivingEntity;

/** 强化怪只享受精英档战斗加成。掉落和 Jade 只查正式身份，不读取战斗属性。 */
public enum MonsterRank {
    NORMAL, ENHANCED, ELITE, BOSS;

    public static MonsterRank of(LivingEntity target) {
        if (DiceKillLootHandler.isBoss(target)) return BOSS;
        if (!DiceKillLootHandler.canBeElite(target)) return NORMAL;
        if (DiceKillLootHandler.hasEliteTag(target)) return ELITE;
        if (!DiceKillLootHandler.isHostileMonster(target)) return NORMAL;
        if (DiceCombatModifiers.maxHealthForEliteCheck(target) >= DiceKillLootHandler.DYNAMIC_ELITE_MIN_MAX_HEALTH
                || DiceCombatModifiers.defenseForEliteCheck(target) >= DiceKillLootHandler.DYNAMIC_ELITE_MIN_DEFENSE) {
            return ENHANCED;
        }
        return NORMAL;
    }

    public boolean isEliteOrBoss() {
        return this == ELITE || this == BOSS;
    }
}
