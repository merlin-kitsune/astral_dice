package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Keeps portal placement invisibility independent of ordinary invisibility effects. */
public class InkShadowPlacingEffect extends MobEffect {
    public InkShadowPlacingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x5A2E8A);
    }
}
