package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class BerserkEffect extends MobEffect {
    public static final int ATTACK_BONUS_PER_LEVEL = 3;
    public static final int EXTRA_DAMAGE_TAKEN_PER_LEVEL = 1;
    public static final int DURATION_TICKS = 20 * 120;

    public BerserkEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xCC2222);
    }
}
