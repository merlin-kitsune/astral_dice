package com.merlinkitsune.astral_dice.item.sign;

/** Base values and Sword Aura rules shared by the supported Misaki implementations. */
public final class MisakiSkill {
    public static final int ACTIVE_RANGE = 16;
    public static final int ACTIVE_DAMAGE = 3;
    public static final int ACTIVE_ATTACK_BONUS = 4;
    public static final int ACTIVE_DURATION_TICKS = 120 * 20;
    public static final int MAX_SWORD_AURA = 3;
    public static final int MEITO_EXCHANGE_COST = 2;

    private MisakiSkill() {}

    static int swordAuraAfterCast(int stacks, int exchangeCost) {
        return stacks >= MAX_SWORD_AURA ? MAX_SWORD_AURA - exchangeCost : Math.max(0, stacks) + 1;
    }
}
