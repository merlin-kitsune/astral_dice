package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 临时牌的**丢弃兜底守卫**(绿洲女王 nardis 主动「女王特权」)。
 *
 * <h2>为什么还需要这一道(已经有 {@code CardItem#onDroppedByPlayer} 拒绝)</h2>
 * {@code onDroppedByPlayer} 只覆盖「走 {@code ServerPlayer#drop(boolean)}」的 Q 键路径。
 * 而 {@code ItemTossEvent} 覆盖的是**更宽的集合**:① Q 键、② **把栈拖拽到物品栏 GUI 之外**
 * (原版 javadoc 原话 "or drag-n-drops a stack of items outside the inventory GUI screens")、
 * ③ 其它模组直接调 {@code Player#drop(ItemStack, boolean)} 的路径。临时牌的语义是
 * 「只能在物品栏和手中」,这些口子全部要堵住。
 *
 * <h2>时序与「尽力退还」</h2>
 * 事件在 {@code CommonHooks#onPlayerTossEvent} 内部、**物品实体真正进入世界之前**抛出
 * (实体此刻被 {@code captureDrops} 暂存):取消 ⇒ 该实体**永不**被 {@code addFreshEntity},
 * 即临时牌不会落地。但**取消不会把物品退回背包**(javadoc 明写 "will not prevent them being
 * removed from the inventory")⇒ 本处理器必须自己把栈**尽力退还**;退还失败(背包满)时**直接销毁**,
 * 绝不 {@code player.drop(...)} —— 临时牌不得进入世界。
 *
 * <p>{@code stack.setCount(0)} 是双保险:即使有其它处理器在取消后仍拿到同一个实体,它的栈也已经是空的。
 *
 * <p><b>26.1.2 迁移说明:</b>逐字节移植自 1.21.1,无需 API 改动 ——
 * {@code ItemTossEvent#getEntity()/getPlayer()}、{@code ItemEntity#getItem()}、
 * {@code Player#level()}、{@code Inventory#add()} 在 26.1.2 签名一致(已用 {@code javap} 核对)。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class TemporaryCardEvents {
    private static final Logger LOGGER = LoggerFactory.getLogger(TemporaryCardEvents.class);

    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        ItemEntity entity = event.getEntity();
        if (entity == null) return;
        ItemStack stack = entity.getItem();
        if (!TemporaryCardUtil.isTemporary(stack)) return;
        // 临时牌:取消抛出(不进入世界)
        event.setCanceled(true);
        ItemStack toReturn = stack.copy();
        stack.setCount(0);
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide()) return;
        if (!player.getInventory().add(toReturn)) {
            // 背包放不下 ⇒ 销毁(需求:临时牌只能在物品栏和手中,不得掉落进世界)
            LOGGER.warn("[Astral Dice][TemporaryCard] 背包放不下,临时牌已销毁(不落地): player={} item={}",
                    player.getName().getString(), toReturn);
        }
    }

    /**
     * 拾取即清(2026-10-27 用户裁决:临时牌只能由获得者持有)。
     *
     * <p>{@code Post} = 物品**已进背包之后**才触发,且 NeoForge 明确禁止在事件里调
     * {@code ItemEntity#setItem}(未定义行为)⇒ 这里不改实体,只在拾取完成的当拍把玩家身上
     * 「非法持有」的临时牌扫掉(判据同 {@link TemporaryCardUtil#isIllegalHold(ItemStack, Player)});
     * 即使本处理器晚一拍,{@link TemporaryCardUtil#tick(Player)} 的每 tick 巡查也会兜住。
     */
    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide()) return;
        TemporaryCardUtil.purgeIllegalHoldings(player);
    }

    @SubscribeEvent
    public static void onPrivilegeExpired(MobEffectEvent.Expired event) {
        LivingEntity entity = event.getEntity();
        if (entity == null || entity instanceof Player || entity.level().isClientSide()) return;
        var instance = event.getEffectInstance();
        if (instance != null && instance.is(ModEffects.NARDIS_PRIVILEGE)) {
            TemporaryCardUtil.purgeAll(entity);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPrivilegeRemoved(MobEffectEvent.Remove event) {
        if (event.isCanceled()) return;
        LivingEntity entity = event.getEntity();
        if (entity == null || entity instanceof Player || entity.level().isClientSide()) return;
        var instance = event.getEffectInstance();
        if (instance != null && instance.is(ModEffects.NARDIS_PRIVILEGE)) {
            TemporaryCardUtil.purgeAll(entity);
        }
    }
}
