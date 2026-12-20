package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** The server owns effect sources and progress, the vanilla instance supplies duration and HUD. */
public final class AiSignEffect extends MobEffect {
    public AiSignEffect(MobEffectCategory category, int color) { super(category, color); }
}
