package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.item.ModTags;
import com.merlinkitsune.astral_dice.item.AstralRarities;
import com.merlinkitsune.astral_dice.item.Rarity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 在卡牌商店和调酒师卡池中排除专属、巅峰和奇特卡牌。 */
public final class CardTradeFilter {

    private CardTradeFilter() {
    }

    /** 单一判据：非专属标签 ∧ 档位不属于 {巅峰, 奇特}。 */
    public static boolean isSellable(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModTags.Items.IS_EXCLUSIVE)) {
            return false;
        }
        Rarity tier = AstralRarities.tierOf(stack.getRarity());
        return tier != Rarity.PINNACLE && tier != Rarity.BIZARRE;
    }

    /** {@link #isSellable(ItemStack)} 的物品版本。 */
    public static boolean isSellable(Item item) {
        return item != null && isSellable(new ItemStack(item));
    }
}
