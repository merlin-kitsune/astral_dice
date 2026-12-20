package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** 按持有者的治愈层数和本轮剩余时间显示。 */
public class HealingEffect extends MobEffect {
    public HealingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF69B4);
    }
}
