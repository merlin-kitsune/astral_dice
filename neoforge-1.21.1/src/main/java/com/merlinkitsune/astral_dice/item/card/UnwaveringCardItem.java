package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.UnwaveringEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

/** 岿然不动每级提供 6 点防御力，持续 2:00。 */
public class UnwaveringCardItem extends StackingEffectCardItem {
    public UnwaveringCardItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String cardTypeId() {
        return "unwavering";
    }

    @Override
    protected Holder<MobEffect> getEffect() {
        return ModEffects.UNWAVERING;
    }

    @Override
    protected int getEffectDuration() {
        return UnwaveringEffect.DURATION_TICKS;
    }
}
