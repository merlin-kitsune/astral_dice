package com.merlinkitsune.astral_dice.item.dice;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

/**
 * 骰子阶层注册表：按注册顺序存储全部骰子定义，并提供按物品匹配的查询。
 *
 * <p>内置骰子和附属通过 {@code AstralDiceApi.registerDiceTierView} 注册的骰子共用此表。
 * <p>注册表在 {@link #freeze()} 之后拒绝写入；冻结由模组在内容注册完成后调用。
 */
public final class DiceTierRegistry {

    private static final List<DiceTier> TIERS = new ArrayList<>();
    private static boolean frozen;

    private DiceTierRegistry() {
    }

    /** 登记一个骰子阶层；同 id 替换定义并保留原位置。 */
    public static synchronized void register(DiceTier tier) {
        if (tier == null) {
            throw new NullPointerException("tier");
        }
        if (frozen) {
            throw new IllegalStateException("dice tier registry is frozen");
        }
        boolean replaced = false;
        for (int i = 0; i < TIERS.size(); i++) {
            if (TIERS.get(i).id().equals(tier.id())) {
                TIERS.set(i, tier);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            TIERS.add(tier);
        }
    }

    /** 便捷重载：登记带显式品阶等级（{@code -1} 表示未指定）的骰子阶层。 */
    public static synchronized DiceTier register(String id, Supplier<Item> item,
                                                 IntUnaryOperator chipSlots,
                                                 int cardSlots,
                                                 int tierLevel) {
        DiceTier tier = new DiceTier(id, item, chipSlots, cardSlots, tierLevel);
        register(tier);
        return tier;
    }

    /** 返回已注册的骰子品阶等级（{@code >= 0}）；未匹配或未指定时返回 {@code -1}。 */
    public static synchronized int tierLevel(ItemStack stack) {
        DiceTier tier = get(stack);
        return tier == null ? -1 : tier.tierLevel();
    }

    /** 按物品栈匹配骰子阶层；未匹配返回 {@code null}。 */
    public static synchronized DiceTier get(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        for (DiceTier tier : TIERS) {
            if (tier.matches(stack)) {
                return tier;
            }
        }
        return null;
    }

    /** 按 id 取骰子阶层；不存在返回 {@code null}。 */
    public static synchronized DiceTier get(String id) {
        if (id == null) {
            return null;
        }
        for (DiceTier tier : TIERS) {
            if (tier.id().equals(id)) {
                return tier;
            }
        }
        return null;
    }

    /** 是否任意骰子（注册表为空时返回 false）。 */
    public static synchronized boolean isDice(ItemStack stack) {
        return get(stack) != null;
    }

    /** 全部已注册骰子；返回快照，调用方修改不影响注册表。 */
    public static synchronized List<DiceTier> all() {
        return List.copyOf(TIERS);
    }

    /** 冻结注册表。 */
    public static synchronized void freeze() {
        frozen = true;
    }

    public static synchronized boolean isFrozen() {
        return frozen;
    }
}
