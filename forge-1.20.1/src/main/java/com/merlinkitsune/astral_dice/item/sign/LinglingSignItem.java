package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.LinglingSurgeEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;

import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 「能量突击」生效期间按当前充能计算攻击力与移速，效果结束后开始立牌冷却。
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class LinglingSignItem extends BaseSignItem {

    public LinglingSignItem(Properties properties) {
        super(properties);
    }

    /**
     * 主动:立即得 1 张强化拒止 + 施加「能量突击」+ 立刻按实时层数挂修饰器。
     *
     * <p>动作栏文案用 {@code msg.astral_dice.lingling_active}(带当前有效充能层数,与蓝本同款)。
     */
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        return lockForEffect(player, now, player.getEffect(ModEffects.LINGLING_SURGE.get()));
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.LINGLING_SURGE.get());
    }

    @Override
    protected int actorLockTicks(LivingEntity holder) {
        MobEffectInstance effect = holder.getEffect(ModEffects.LINGLING_SURGE.get());
        return effect == null ? 0 : effect.getDuration();
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder instanceof Player || holder.level().isClientSide()) return;
        if (holder.tickCount % LinglingSignManager.REFRESH_INTERVAL_TICKS == 0) {
            LinglingSignManager.reconcileInventory(holder);
            LinglingSignManager.tickPassive(holder);
        }
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        LinglingSignManager.giveRepulsion(player, LinglingSignManager.ACTIVE_GRANT);
        PlayerEffectProtection.apply(player,
                new MobEffectInstance(ModEffects.LINGLING_SURGE.get(), LinglingSurgeEffect.DURATION_TICKS, 0,
                        false, true, true));
        LinglingSignManager.refreshActiveModifiers(player);
        ChatNotices.send(player, "msg.astral_dice.lingling_active", LinglingSignManager.effectiveCharge(player));
        return InteractionResultHolder.success(stack);
    }

    /** 卸下 / 死亡:摘净修饰器 + 移除「能量突击」(不回收已到账充能,2026-10-21 用户裁决) */
    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        LinglingSignManager.clearAll(player);
        // 立牌主动卸下 ⇒ 卡牌变回等张数路障、身上的强化拒止物品销毁、
        // 本人已放置的强化拒止立即销毁(死亡掉牌不算主动卸下,由 onSignLost 内部兜住)。
        LinglingSignManager.onSignLost(player);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        LinglingSignManager.clearAll(holder);
        LinglingSignManager.onSignLost(holder);
    }

    public static boolean canActivateForEntity(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide() || !LinglingSignManager.isEquipped(owner)) return false;
        MobEffectInstance surge = new MobEffectInstance(ModEffects.LINGLING_SURGE.get(),
                LinglingSurgeEffect.DURATION_TICKS, 0, false, true, true);
        return owner.canBeAffected(surge) && SignControls.replacesActive(owner, surge);
    }

    /**
     * 本立牌自己发动作栏文案 ⇒ 把基类默认的「立牌主动技能已触发」压掉
     * (与蓝本 {@code event.setHandled()} 同口径,照 NancyLuSignItem 先例)。
     */
    @SubscribeEvent
    public static void onSignActiveTriggered(com.merlinkitsune.starengine.event.SignActiveTriggeredEvent event) {
        if (event.getSignStack().is(ModItems.LINGLING_SIGN.get())) {
            event.setHandled();
        }
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (!canActivateForEntity(owner)) return false;
        MobEffectInstance surge = new MobEffectInstance(ModEffects.LINGLING_SURGE.get(),
                LinglingSurgeEffect.DURATION_TICKS, 0, false, true, true);
        if (!PlayerEffectProtection.apply(owner, surge)) return false;
        LinglingSignManager.giveRepulsion(owner, LinglingSignManager.ACTIVE_GRANT);
        LinglingSignManager.refreshActiveModifiers(owner);
        return SignEntitySkills.ok("lingling", owner, LinglingSignManager.effectiveCharge(owner));
    }
}
