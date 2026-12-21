package com.merlinkitsune.astral_dice.resource;

import com.merlinkitsune.astral_dice.economy.StarCoinCurrency;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.starengine.economy.StarEngineEconomy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 点数流派转化工具:集中管理各流派点数与物品/伤害之间的转换比例。
 * 筹码/立牌需要点数转化时统一调用本类,禁止散落硬编码比例。
 * 新增转化(如未来"反击"流派的转化)在此扩展。
 */
public final class ResourceConversion {
    // 星光→星币比例:2 点星光 = 1 个星币
    public static final int STARLIGHT_PER_COIN = 2;

    private ResourceConversion() {
    }

    /**
     * 星光 → 星币(按 2:1 比例)。
     *
     * @param player 玩家
     * @param amount 用于兑换的星光数;-1 = 消耗全部星光(余数保留);其他 = 最多消耗 amount 点。
     *               无实际扣除则阻止兑换
     * @return 实际获得的星币数
     */
    public static int starlightToStarCoins(Player player, int amount) {
        if (player.level().isClientSide()) return 0;
        // 可兑换的星光 = 当前值(星光只有发放与消耗,不再有不可兑换的下限)
        int spendable = StarLightManager.get(player);
        int use = amount < 0 ? spendable : Math.min(amount, spendable);
        int coins = use / STARLIGHT_PER_COIN;
        if (coins <= 0) return 0;
        // 先扣:按「实际扣除量」发币;若实际没有任何扣除(理论上不可达),阻止兑换
        int before = StarLightManager.get(player);
        StarLightManager.spend(player, coins * STARLIGHT_PER_COIN);
        int gained = Math.max(0, before - StarLightManager.get(player)) / STARLIGHT_PER_COIN;
        // ⚠️ 2026-10-08 用户裁决「重写 ATM 机筹码」:原「兑换量 +40%」已移除(ATM 现为转账奖励筹码);
        // 星光兑换的加成改由经商立牌被动「传奇商人」第 5 条承担(+50%,结算在 CardShopMenu#tryExchange)。
        if (gained > 0) {
            // 兑换成功后才按当前佩戴补充星光(普通 add,不写装备账本)
            StarLightManager.replenishOnExchange(player);
            giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), gained));
        }
        return gained;
    }

    /**
     * 发放物品(背包满则掉落)。
     *
     * <p><b>星币钱包钩子</b>:钱包启用且「获得星币时直接入钱包」打开时,星币/星币袋在**此处**
     * 被折算进钱包(不进物品栏)。本方法是全模组「给玩家发星币」的中央漏斗,经商立牌
     * ({@code ParunanSignItem} → {@link #starlightToStarCoins})同样经过它 ⇒ 无需各自改道;
     * 关闭开关时行为与改动前**逐字一致**。
     */
    public static void giveItem(Player player, ItemStack stack) {
        giveItem(player, stack, false);
    }

    private static void giveItem(Player player, ItemStack stack, boolean splitCoinRemainder) {
        if (stack.is(ModItems.STAR_COIN.get()) && (splitCoinRemainder || stack.getCount() <= stack.getMaxStackSize())) {
            depositStarCoins(player, stack);
            if (!splitCoinRemainder) {
                givePhysicalCoins(player, stack);
                return;
            }
            while (!stack.isEmpty()) {
                givePhysicalCoins(player, stack.split(Math.min(stack.getCount(), stack.getMaxStackSize())));
            }
            return;
        }
        if (StarCoinCurrency.tryAbsorbIntoWallet(player, stack)) {
            return;
        }
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    /** 发放主动技能按实际入包战斗牌数结算的星币。 */
    public static void giveBattleCardReward(Player player, int amount) {
        giveStarCoins(player, amount);
    }

    /** Wallet first, then physical stacks of legal size, including pooled starlight proceeds. */
    public static void giveStarCoins(Player player, int amount) {
        if (amount <= 0) return;
        giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), amount), true);
    }

    private static void depositStarCoins(Player player, ItemStack coins) {
        int walletAmount = (int) Math.min(coins.getCount(), Long.MAX_VALUE - StarEngineEconomy.getBalance(player));
        if (walletAmount > 0 && StarCoinCurrency.tryAbsorbIntoWallet(player, coins.copyWithCount(walletAmount))) {
            coins.shrink(walletAmount);
        }
    }

    private static void givePhysicalCoins(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;
        player.getInventory().add(stack);
        if (!stack.isEmpty()) {
            player.drop(stack, false);
        }
    }
}
