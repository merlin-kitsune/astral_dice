package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** 反击状态的倒计时。待用层数独立保存，不使用药水等级。 */
public class RenCounterEffect extends MobEffect {
    public RenCounterEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF7A2E);
    }
}
