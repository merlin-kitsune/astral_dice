package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** 卡牌商店促销的状态栏指示器，实际到期时间由玩家附件决定。 */
public final class ShopBonanzaEffect extends MobEffect {
    public static final int DURATION_TICKS = 6000;

    public ShopBonanzaEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF3BD38);
    }
}
