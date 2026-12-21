package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.item.sign.ClaudeSignItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ClaudeBanEffect extends MobEffect {
    public ClaudeBanEffect() {
        super(MobEffectCategory.HARMFUL, 0xE24242);
    }

    public static boolean banned(LivingEntity entity) {
        return !entity.getActiveEffects().isEmpty() && entity.hasEffect(ModEffects.CLAUDE_BAN);
    }

    public static boolean suppressesAi(LivingEntity entity) {
        return banned(entity) && !ClaudeSignItem.isPlayerLike(entity);
    }

    public static boolean applyBan(LivingEntity target, int ticks, Player source) {
        return applyBan(target, ticks, (LivingEntity) source);
    }

    public static boolean applyBan(LivingEntity target, int ticks, LivingEntity source) {
        if (target.addEffect(new MobEffectInstance(ModEffects.CLAUDE_BAN, ticks, 0, false, false, true), source)) {
            immobilize(target);
            target.hurtMarked = true;
            if (target instanceof ServerPlayer player) {
                player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
            }
            return true;
        }
        return false;
    }

    private static void immobilize(LivingEntity entity) {
        if (entity.isPassenger()) entity.stopRiding();
        entity.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(net.minecraft.server.level.ServerLevel level, LivingEntity holder, int amplifier) {
        immobilize(holder);
        return true;
    }
}
