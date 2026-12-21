package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.item.chip.CompanionChips;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.effect.ChargeEffect;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.item.chip.ExtraBatteryChipItem;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 充能流派管理器(玩家级资源)。
 *
 * <p>层数存储于 {@link ChargeEffect}(amplifier = 层数-1,上限见
 * {@link AstralGameplayConstants#CHARGE_MAX_STACKS})。
 * <p>至少有 1 层充能时，仅将效果牌的公共冷却限制在
 * {@value EffectCardPeriod#CHARGE_COOLDOWN_CAP_SECONDS} 秒。层数变化不改写已开始的倒计时。
 */
public final class ChargeManager {
    /** 死亡时暂存的充能层数:等待重生后恢复(仅内存态,用于跨死亡实体转移) */
    private static final Map<UUID, Integer> DEATH_PRESERVED_STACKS = new HashMap<>();

    private ChargeManager() {
    }

    public static boolean hasCharge(Player player) {
        return ChargeEffect.getStacks(player) > 0;
    }

    /**
     * 判断某物品是否是「**充能类筹码**」。
     *
     * <p>判定用**类**而不是 {@code ModItems} 的静态实例 —— 后者在静态字段里 {@code .get()}
     * 会有「注册未完成就被类加载」的顺序风险(DeferredItem/RegistryObject 未绑定)。
     *
     * <p>⚠️ 名单与筹码 tooltip 调用 {@code addChargeCounter} 的那批**同源**(共 11 枚):
     * 飞行引擎 / 能量回收器 / 电流剑 / 高级外设 / 永动机 / 电流核心 / 电击手套 / 安全气囊 /
     * 电磁炮 / 原初核心 / 无线输电杆。**新增充能类筹码时必须在此登记**,否则「未装备筹码 ⇒ 隐藏充能图标」
     * 的判定会漏(该筹码的持有者会看不到图标)。
     */
    private static boolean isChargeChipItem(net.minecraft.world.item.Item item) {
        return item instanceof com.merlinkitsune.astral_dice.item.chip.WarpEngineChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.EnergyRecyclerChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.ElectricSwordChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.AdvancedPeripheralsChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.PerpetualMotionChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.ElectricGloveChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.AirbagChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.RailgunChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.PrimordialCoreChipItem
                || item instanceof com.merlinkitsune.astral_dice.item.chip.InfiniteGridChipItem;
    }

    /**
     * 玩家是否装备了**任一充能类筹码**(饰品栏)。
     *
     * <p>用途:充能状态图标的可见性 —— 2026-10-03 用户裁决「玩家未装备任何充能筹码,但是有
     * 充能状态时,需要隐藏充能状态显示图标,只有装备回充能筹码才应该恢复显示」。
     */
    public static boolean isChargeChipEquipped(Player player) {
        if (player == null) return false;
        // 饰品遍历收敛到 CurioSlotUtil(各线 Curios 入口不同,统一在那里处理)
        return CurioSlotUtil.hasAnyCurioMatching(player, s -> isChargeChipItem(s.getItem()) && CompanionChips.usable(player, s));
    }

    public static int getStacks(Player player) {
        return ChargeEffect.getStacks(player);
    }

    /**
     * 增加充能层数,返回增加后的层数。
     *
     * <p>层数**实际增加**时统一在此挂钩「获得充能」回调
     * ({@link com.merlinkitsune.astral_dice.item.chip.InfiniteGridChipItem#onChargeGained}):
     * 佩戴「无线输电杆」筹码的玩家按本次实际增加量向周围友方玩家广播充能。
     * ⚠️ 与 {@link #consume} 挂钩 {@link EmpowerManager#onChargeConsumed} 的手法对称;
     * 只在**实际层数增加**(gained ≥ 1)时触发 —— 已到上限(或客户端侧)时 gained 为 0,不触发;
     * **一次调用只发放一次**(一次加 N 层也只广播一次)。
     */
    public static int addStacks(Player player, int stacks) {
        int before = ChargeEffect.getStacks(player);
        int total = ChargeEffect.addStacks(player, stacks);
        int gained = total - before;
        if (gained > 0) {
            com.merlinkitsune.astral_dice.item.chip.InfiniteGridChipItem.onChargeGained(player, gained);
        }
        return total;
    }

    /** 减少 1 层 */
    public static void consumeOne(Player player) {
        consume(player, 1);
    }

    /**
     * 一次性减少指定层数,返回实际消耗层数。
     *
     * <p>充能被消耗时统一在此挂钩 {@link EmpowerManager#onChargeConsumed}:
     * 佩戴「原初核心」筹码的玩家按实际消耗层数获得等量「赋能」。
     */
    public static int consume(Player player, int amount) {
        int consumed = ChargeEffect.consume(player, amount);
        if (consumed > 0) {
            EmpowerManager.onChargeConsumed(player, consumed);
        }
        return consumed;
    }

    /** 清空充能 */
    public static void removeAll(Player player) {
        ChargeEffect.removeAll(player);
    }

    /** 立牌主动冷却只在施放时结算额外电池的减免。 */
    public static long signCooldownTicks(Player player, long baseTicks) {
        return ExtraBatteryChipItem.applySignActiveCooldownReduction(player, baseTicks);
    }

    /** 命运的指引按立牌原始冷却抵扣，保留原有查询接口。 */
    public static long signCooldownTicksBase(Player player, long baseTicks) {
        return baseTicks;
    }

    /** 充能只限制本次效果牌冷却的上限，不延长更短的冷却。 */
    public static long effectCardCooldownTicks(Player player, long baseTicks) {
        return effectCardCooldownTicks((net.minecraft.world.entity.LivingEntity) player, baseTicks);
    }

    public static long effectCardCooldownTicks(net.minecraft.world.entity.LivingEntity actor, long baseTicks) {
        if (baseTicks <= 1 || ChargeEffect.getStacks(actor) <= 0) return baseTicks;
        return Math.min(baseTicks, EffectCardPeriod.CHARGE_COOLDOWN_CAP_SECONDS * 20L);
    }

    /** 玩家死亡前调用:暂存当前充能层数,供重生后恢复(死亡不丢失充能) */
    public static void preserveOnDeath(Player player) {
        if (player == null || player.level().isClientSide()) return;
        int stacks = ChargeEffect.getStacks(player);
        if (stacks > 0) {
            DEATH_PRESERVED_STACKS.put(player.getUUID(), stacks);
        } else {
            DEATH_PRESERVED_STACKS.remove(player.getUUID());
        }
    }

    /** 玩家重生后调用:恢复死亡前暂存的充能层数 */
    public static void restoreAfterDeath(Player player) {
        if (player == null || player.level().isClientSide()) return;
        UUID uuid = player.getUUID();
        Integer stacks = DEATH_PRESERVED_STACKS.remove(uuid);
        if (stacks != null && stacks > 0) {
            ChargeEffect.addStacks(player, stacks);
        }
    }

    /** 清理指定玩家的死亡暂存(登出/异常路径兜底) */
    public static void clearDeathPreserved(Player player) {
        if (player != null) {
            DEATH_PRESERVED_STACKS.remove(player.getUUID());
        }
    }
}
