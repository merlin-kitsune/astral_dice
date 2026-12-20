package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** The duration shown to the player is driven by their equipped Recurrence chip. */
public final class RecurrenceEffect extends MobEffect {
    public RecurrenceEffect() {
        super(MobEffectCategory.NEUTRAL, 0x7CB9B4);
    }
}
