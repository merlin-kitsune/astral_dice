package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class KingPowerEffect extends MobEffect {
    public static final int ATTACK_BONUS_PER_LEVEL = 5;
    public static final int DURATION_TICKS = 20 * 180;

    public KingPowerEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFD700);
    }
}
