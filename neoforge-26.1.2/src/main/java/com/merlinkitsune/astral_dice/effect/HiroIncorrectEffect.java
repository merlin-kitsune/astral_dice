package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.item.sign.HiroSignItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class HiroIncorrectEffect extends MobEffect {
    public HiroIncorrectEffect() {
        super(MobEffectCategory.HARMFUL, 0x972D45);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity holder, int amplifier) {
        if (holder instanceof Mob mob) HiroSignItem.enforceMarkedTarget(mob);
        return true;
    }
}
