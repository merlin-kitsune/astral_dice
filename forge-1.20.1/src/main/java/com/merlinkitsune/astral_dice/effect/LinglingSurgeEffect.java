package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** 能量突击持续 2:00，LinglingSignManager 根据实时充能更新攻击力。 */
public class LinglingSurgeEffect extends MobEffect {
    /** 效果时长:2:00 = 2400 tick */
    public static final int DURATION_TICKS = 2400;

    public LinglingSurgeEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF6B2A);
    }
}
