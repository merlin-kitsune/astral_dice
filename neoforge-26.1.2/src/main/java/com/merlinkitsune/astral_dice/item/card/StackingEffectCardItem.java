package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A status card that raises the effect by one level and restarts its timer. */
abstract class StackingEffectCardItem extends BaseEffectCardItem {
    protected StackingEffectCardItem(Properties properties) {
        super(properties);
    }

    @Override
    protected abstract Holder<MobEffect> getEffect();

    @Override
    protected abstract int getEffectDuration();

    @Override
    protected final boolean isEffectAtLimit(LivingEntity target) {
        var current = target.getEffect(getEffect());
        return current != null && current.getAmplifier() >= AstralGameplayConstants.MAX_EFFECT_STACKS - 1;
    }

    @Override
    protected boolean tryApplyEffect(Level level, Player user, LivingEntity applyTo, ItemStack stack) {
        return applyStack(level, user, applyTo, stack);
    }

    boolean applyStack(Level level, LivingEntity user, LivingEntity applyTo, ItemStack stack) {
        var effect = getEffect();
        var current = applyTo.getEffect(effect);
        int nextAmplifier = current == null ? 0 : AstralGameplayConstants.stackedEffectLevel(current.getAmplifier());
        if (nextAmplifier >= AstralGameplayConstants.MAX_EFFECT_STACKS) return false;

        int duration = getEffectDuration();
        var next = new MobEffectInstance(effect, duration, nextAmplifier, false, false, true);
        if (current != null && (current.isInfiniteDuration() || current.getDuration() > duration)) {
            // A longer legacy effect would otherwise return from the hidden-effect queue.
            applyTo.forceAddEffect(next, user);
            return applyTo.getEffect(effect) == next;
        }
        return applyTo.addEffect(next, user);
    }
}
