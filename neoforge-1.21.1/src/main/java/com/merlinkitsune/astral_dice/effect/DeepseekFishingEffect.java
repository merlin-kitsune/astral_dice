package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Legacy registry entry. Login removes old instances without granting any immunity. */
public class DeepseekFishingEffect extends MobEffect {
    public DeepseekFishingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x4FC3F7);
    }
}
