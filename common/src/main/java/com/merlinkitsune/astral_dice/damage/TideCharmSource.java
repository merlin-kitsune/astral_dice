package com.merlinkitsune.astral_dice.damage;

import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

/** 同属 self_damage，只有惊涛御守的逐张结算需要跳过受击冷却。 */
final class TideCharmSource extends DamageSource {
    TideCharmSource(Holder<DamageType> type) {
        super(type);
    }
}
