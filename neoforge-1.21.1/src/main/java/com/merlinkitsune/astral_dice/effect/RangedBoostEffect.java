package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import com.merlinkitsune.astral_dice.event.DamageEffectCardHandler;

/** 保留旧存档中的伤害效果牌状态。 */
public class RangedBoostEffect extends MobEffect {
    public RangedBoostEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}
