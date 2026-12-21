package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;

public final class LukaSignItem extends BaseSignItem {
    public LukaSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (LukaRide.start(player, stack)) return InteractionResultHolder.success(stack);
        sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.luka_need_land");
        return InteractionResultHolder.fail(stack);
    }

    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        beginActiveLock(player, LukaSkill.SIGN_ID, 0L);
        return true;
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        return LukaRide.isRiding(player);
    }

    @Override
    protected int actorLockTicks(LivingEntity owner) {
        return LukaRide.remainingTicks(owner);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        LukaRide.cancel(player);
    }

    @Override
    public void clearEntitySignData(LivingEntity owner, ItemStack stack) {
        super.clearEntitySignData(owner, stack);
        LukaRide.cancel(owner);
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        return LukaRide.start(owner, SignEquipCheck.findActiveSign(owner, this));
    }

    static void showTimer(LivingEntity rider, int ticks) {
        if (!rider.hasEffect(ModEffects.LUKA_UNSTOPPABLE.get())) {
            rider.addEffect(new MobEffectInstance(ModEffects.LUKA_UNSTOPPABLE.get(), ticks, 0, false, false, true));
        }
    }

    static void clearTimer(LivingEntity rider) {
        ModEffectRemoval.remove(rider, ModEffects.LUKA_UNSTOPPABLE.get());
    }

    static LivingKnockBackEvent impactKnockback(LivingEntity target, double x, double z) {
        return ForgeHooks.onLivingKnockBack(target, (float) LukaSkill.IMPACT_KNOCKBACK, x, z);
    }

    static boolean impact(ServerLevel level, LivingEntity rider, LivingEntity target, float damage) {
        return target.hurt(ModDamageTypes.skillDamage(level, rider), damage);
    }
}
