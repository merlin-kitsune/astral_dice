package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import net.minecraft.world.entity.player.Player;

/** 额外电池将立牌主动技能冷却缩短 30%，不改变已开始的倒计时。 */
public class ExtraBatteryChipItem extends BaseChipItem {

    public static final int COOLDOWN_REDUCTION_PERCENT = 30;
    public static final double COOLDOWN_MULTIPLIER = (100 - COOLDOWN_REDUCTION_PERCENT) / 100.0D;

    public ExtraBatteryChipItem(Properties properties) {
        super(properties);
    }

    /**
     * 是否**功能生效**地佩戴了本筹码：{@code chip} 槽装着本筹码，且骰子槽仍有骰子
     * （与 {@code BookmarkChipItem#isEquipped} 同一「未佩戴骰子 ⇒ 本件功能一律不生效」口径）。
     */
    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (player == null) return false;
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        return CurioSlotUtil.hasAnyCurioMatching(player,
                stack -> stack.getItem() instanceof ExtraBatteryChipItem && CompanionChips.usable(player, stack));
    }

    /** 保留无冷却和 1 tick 的原值。 */
    public static long applySignActiveCooldownReduction(Player player, long ticks) {
        return applySignActiveCooldownReduction((net.minecraft.world.entity.LivingEntity) player, ticks);
    }

    public static long applySignActiveCooldownReduction(net.minecraft.world.entity.LivingEntity player, long ticks) {
        if (ticks <= 1L) return ticks;
        if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.supports(player,
                com.merlinkitsune.astral_dice.target.PlayerLikeTargets.Capability.CHIPS) || !isEquipped(player)) return ticks;
        // 保留原先向下取整的规则，避免二进制小数将整刻再截去一刻。
        int keep = 100 - com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player instanceof Player viewer ? viewer : null, "chip", "extra_battery_chip", "reductionPercent", COOLDOWN_REDUCTION_PERCENT);
        return Math.max(1L, ticks / 100L * keep + ticks % 100L * keep / 100L);
    }
}
