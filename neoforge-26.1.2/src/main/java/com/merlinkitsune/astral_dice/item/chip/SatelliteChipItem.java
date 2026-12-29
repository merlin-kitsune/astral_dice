package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 探天卫星筹码:
 * - 物品栏中"轨道炮"少于 6 张时,每 1:00 补充 1 张轨道炮;
 * - 使用一张"轨道炮"后,本轮出牌数 +1(每 1:00 至多触发一次);
 * - 佩戴时，效果牌的目标选择距离 +50%。
 */
public class SatelliteChipItem extends BaseChipItem {
    /** 轨道炮库存目标数量 */
    public static final int TARGET_ORBITAL_STRIKE_COUNT = 6;
    /** 补充轨道炮间隔(tick,1 分钟) */
    public static final int GIVE_INTERVAL_TICKS = 1200;
    /** "使用轨道炮后出牌数+1"触发冷却(tick,1 分钟) */
    public static final int PLAY_BONUS_COOLDOWN_TICKS = 1200;

    /**
     * 「效果牌目标选择距离」加成(2026-10-03 用户裁决,取代原「击杀返还随机效果牌」):
     * **佩戴即生效**的常驻加成,对**全部效果牌**动作生效(立牌动作不受影响)。
     *
     * <p>唯一读取点 = {@code target/SelectorRangeModifiers}(与调查员立牌的「书页射程」状态按
     * **相加**合并,合计后按 {@code SelectorRangeModifiers#MAX_ENHANCED_RADIUS} = 64 格夹取)。
     * 0.5 = +50%。
     */
    public static final double EFFECT_CARD_RANGE_BONUS = 0.5D;

    public SatelliteChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        return CompanionChips.equipped(player, ModItems.SATELLITE_CHIP.get());
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide() || slotContext.cosmetic()) return;
        // 总闸门:未佩戴骰子或同伴筹码停用 ⇒ 本筹码的持续效果不生效(数值保留)
        if (!isEquipped(holder)) return;
        PlayerLikeTargets.Handler handler = holder instanceof Player ? null : PlayerLikeTargets.find(holder);
        if (!(holder instanceof Player) && handler == null) return;
        // 每 1:00 尝试补充轨道炮
        long now = holder.level().getGameTime();
        long cdEnd = ModAttachments.getSatelliteGiveCooldownEnd(holder);
        if (now < cdEnd) return;
        if (countOrbitalStrike(holder, handler) < TARGET_ORBITAL_STRIKE_COUNT) {
            if (holder instanceof Player player) {
                // 固定公共牌统一经公共发牌类(不走私有发牌)
                RandomCardHandler.giveFixedCardTo(player, ModItems.ORBITAL_STRIKE_CARD.get());
            } else {
                // 非玩家同伴满包时跳过不掉地，仍按周期推进冷却
                PlayerLikeTargets.giveCardFrom(null, holder, new ItemStack(ModItems.ORBITAL_STRIKE_CARD.get()));
            }
        }
        ModAttachments.setSatelliteGiveCooldownEnd(holder, now + GIVE_INTERVAL_TICKS);
    }

    // 使用一张"轨道炮"后调用:本轮出牌数 +1(每 1:00 至多触发一次;标记随效果牌周期归零清除)
    public static void onOrbitalStrikeUsed(Player player) {
        onOrbitalStrikeUsed((LivingEntity) player);
    }

    public static void onOrbitalStrikeUsed(LivingEntity actor) {
        if (actor == null || actor.level().isClientSide()) return;
        if (!isEquipped(actor)) return;
        long now = actor.level().getGameTime();
        if (now < ModAttachments.getSatellitePlayBonusCooldownEnd(actor)) return;
        if (ModAttachments.isSatellitePlayBonusActive(actor)) return;
        ModAttachments.setSatellitePlayBonusActive(actor, true);
        ModAttachments.setSatellitePlayBonusCooldownEnd(actor, now + PLAY_BONUS_COOLDOWN_TICKS);
    }

    @Override
    protected void onChipUnequip(Player player, ItemStack stack) {
        // 卸下筹码:清除"本轮出牌数+1"标记(每 1:00 触发冷却保留,防装卸刷新)
        ModAttachments.setSatellitePlayBonusActive(player, false);
    }

    @Override
    protected void onActorUnequip(LivingEntity actor, ItemStack stack) {
        // 卸下筹码:清除"本轮出牌数+1"标记(每 1:00 触发冷却保留,防装卸刷新)
        ModAttachments.setSatellitePlayBonusActive(actor, false);
    }

    // 统计物品栏中轨道炮总数
    private static int countOrbitalStrike(LivingEntity holder, PlayerLikeTargets.Handler handler) {
        int count = 0;
        Iterable<ItemStack> stacks = holder instanceof Player player
                ? player.getInventory().getNonEquipmentItems()
                : handler == null ? java.util.List.of() : handler.inventory(holder);
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty() && stack.is(ModItems.ORBITAL_STRIKE_CARD.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

}
