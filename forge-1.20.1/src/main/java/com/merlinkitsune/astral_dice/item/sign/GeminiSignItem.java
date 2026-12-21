package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class GeminiSignItem extends BaseSignItem {
    public static final String SIGN_ID = "astral_dice:gemini_sign";

    public GeminiSignItem(Properties properties) { super(properties); }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
        return player instanceof ServerPlayer owner && GeminiSkill.start(owner) ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
    }

    @Override protected boolean startActiveLockOnUse(Player player, long now) {
        beginActiveLock(player, SIGN_ID, now + GeminiSkill.DURATION);
        return true;
    }

    @Override protected boolean isGateEffectActive(Player player) { return AiEffect.TWINS.has(player); }

    @Override protected int actorLockTicks(LivingEntity actor) {
        var effect = actor.getEffect(ModEffects.GEMINI_TWINS.get());
        return effect == null ? 0 : Math.max(0, effect.getDuration());
    }

    @Override protected boolean activateForEntity(LivingEntity owner) {
        return owner != null && !owner.level().isClientSide() && GeminiSkill.start(owner);
    }

    @Override protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        AiSignRuntime.unequipGemini(player);
    }

    @Override public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        AiSignRuntime.unequipGemini(holder);
    }
}
