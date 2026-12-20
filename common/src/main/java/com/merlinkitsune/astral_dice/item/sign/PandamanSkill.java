package com.merlinkitsune.astral_dice.item.sign;

/** 肉弹战车「有好有坏」。缺血上限只限制追加部分。 */
public final class PandamanSkill {
    public static final int COUNTER_PER_MEAL = 1;
    public static final int MAX_COUNTER_BONUS = 10;

    private PandamanSkill() {}

    public static float counterBonus(float maxHealth, float health) {
        return Math.min(MAX_COUNTER_BONUS, Math.max(0.0F, maxHealth - health));
    }
}
