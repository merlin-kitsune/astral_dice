package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.data.AstralDiceDataStore;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
import com.merlinkitsune.astral_dice.item.dice.DiceTierRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/** 铁砧升星与工作台合成共用的骰子规则。 */
public final class DiceStarUpgrade {
    private DiceStarUpgrade() {}

    public static boolean isDice(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (DiceTierRegistry.isDice(stack)) return true;
        return stack.is(ModItems.DICE.get()) || stack.is(ModItems.GOLDEN_DICE.get()) || stack.is(ModItems.DIAMOND_DICE.get())
                || stack.is(ModItems.NETHERITE_DICE.get()) || stack.is(ModItems.EMERALD_DICE.get())
                || stack.is(ModItems.GLASS_DICE.get()) || stack.is(ModItems.NETHERRACK_DICE.get())
                || stack.is(ModItems.OBSIDIAN_DICE.get()) || stack.is(ModItems.WEIRD_DICE.get())
                || stack.is(ModItems.AMETHYST_DICE.get()) || stack.is(ModItems.CRIMSON_DICE.get())
                || stack.is(ModItems.ENDER_DICE.get()) || stack.is(ModItems.NETHER_STAR_DICE.get());
    }

    /** 骰子当前星级，非骰子返回 -1。 */
    public static int starLevel(ItemStack stack) {
        if (!isDice(stack)) return -1;
        return DiceLoadoutAccess.enhancement(stack).starLevel();
    }

    /** 升星星币成本：0★→15 / 1★→20 / 2★→25；不可升（≥3★ 或非法星阶）⇒ -1。 */
    public static int starCoinCost(int starLevel) {
        int fromData = AstralDiceDataStore.anvil().starCoinCostFor(starLevel);
        return fromData > 0 ? fromData : fallbackStarCoinCost(starLevel);
    }

    private static int fallbackStarCoinCost(int starLevel) {
        return switch (starLevel) {
            case 0 -> 15;
            case 1 -> 20;
            case 2 -> 25;
            default -> -1;
        };
    }

    /**
     * 便捷重载：按输入骰子当前星阶取星币成本（预览/菜单侧按栈取价时用）。
     *
     * @return 与 {@link #starCoinCost(int)} 同一组数值；非骰子 ⇒ -1
     */
    public static int starCoinCost(ItemStack input) {
        if (!isDice(input)) return -1;
        return starCoinCost(DiceLoadoutAccess.enhancement(input).starLevel());
    }

    public static int xpCost() {
        return AstralDiceDataStore.anvil().xpCostNormal();
    }

    /** 两种铁砧都只升一星，保留装牌、耐久、费用与临时牌归属。 */
    public static ItemStack resultFor(ItemStack input) {
        if (!isDice(input)) return ItemStack.EMPTY;
        WeaponEnhancement current = DiceLoadoutAccess.enhancement(input);
        if (starCoinCost(current.starLevel()) < 0) return ItemStack.EMPTY;
        ItemStack output = input.copy();
        DiceLoadoutAccess.setEnhancement(output, nextStar(current));
        return output;
    }

    static WeaponEnhancement nextStar(WeaponEnhancement current) {
        int star = current.starLevel() + 1;
        int capacity = AstralGameplayConstants.cardCostForStar(star);
        return new WeaponEnhancement(current.usedCost(), capacity, current.usedDefenseCost(), capacity,
                star, current.appliedStones());
    }

    /** 缺少品阶标签时不能推断升阶，保留原有数据。 */
    private static boolean raisesTier(int from, int to) {
        return from >= 0 && to > from;
    }

    static WeaponEnhancement craftedData(WeaponEnhancement current, int from, int to) {
        if (!raisesTier(from, to)) return current;
        int capacity = AstralGameplayConstants.cardCostForStar(0);
        return new WeaponEnhancement(0, capacity, 0, capacity, 0, List.of());
    }

    /** 仅写入新产物，反复预览不会扣除或返还卡牌。 */
    public static ItemStack craft(ItemStack input, ItemStack output) {
        if (isDice(output)) {
            DiceLoadoutAccess.setEnhancement(output, craftedData(
                    DiceLoadoutAccess.enhancement(input), diceTier(input), diceTier(output)));
        }
        return output;
    }

    public record CraftInputs(ItemStack source, boolean upgraded, List<ItemStack> unload) {}

    /** 配方只继承第一枚骰子的数据。其他作为材料消耗的骰子也要退牌。 */
    public static CraftInputs inputs(int size, IntFunction<ItemStack> at, ItemStack output) {
        ItemStack source = ItemStack.EMPTY;
        boolean upgraded = false;
        var unload = new ArrayList<ItemStack>();
        if (isDice(output)) {
            for (int i = 0; i < size; i++) {
                ItemStack die = at.apply(i);
                if (!isDice(die)) continue;
                if (source.isEmpty()) {
                    source = die;
                    upgraded = raisesTier(diceTier(source), diceTier(output));
                    if (!upgraded) continue;
                }
                if (!DiceLoadoutAccess.enhancement(die).appliedStones().isEmpty()) unload.add(die);
            }
        }
        return new CraftInputs(source, upgraded, List.copyOf(unload));
    }

    /** 无人合成时由原版合成器排出剩余物。手动合成已在取走成品时卸牌。 */
    public static NonNullList<ItemStack> remainders(CraftInputs inputs, NonNullList<ItemStack> base) {
        if (inputs.unload().isEmpty()) return base;
        var refunds = new ArrayList<ItemStack>();
        for (ItemStack die : inputs.unload()) {
            for (var card : DiceLoadoutAccess.enhancement(die).appliedStones()) {
                ItemStack stack = CardReturnHelper.buildCard(null, card);
                if (!stack.isEmpty()) refunds.add(stack);
            }
        }
        return mergeRemainders(base, refunds, ItemStack::isEmpty);
    }

    // 合成器逐项吐出剩余物。满装骰子可有 12 张卡，不能按 9 格截断。
    static <T> NonNullList<T> mergeRemainders(List<T> base, List<T> refunds, Predicate<T> isEmpty) {
        NonNullList<T> result = NonNullList.create();
        result.addAll(base);
        int slot = 0;
        for (T item : refunds) {
            while (slot < result.size() && !isEmpty.test(result.get(slot))) slot++;
            if (slot == result.size()) result.add(item);
            else result.set(slot, item);
            slot++;
        }
        return result;
    }

    public static int diceTier(ItemStack input) {
        if (input == null || input.isEmpty()) return -1;
        int registered = DiceTierRegistry.tierLevel(input);
        if (registered >= 0) return registered;
        if (input.is(ModTags.Items.DICE_T0)) return 0;
        if (input.is(ModTags.Items.DICE_T1)) return 1;
        if (input.is(ModTags.Items.DICE_T2)) return 2;
        if (input.is(ModTags.Items.DICE_T3)) return 3;
        if (input.is(ModTags.Items.DICE_T4)) return 4;
        return -1;
    }
}
