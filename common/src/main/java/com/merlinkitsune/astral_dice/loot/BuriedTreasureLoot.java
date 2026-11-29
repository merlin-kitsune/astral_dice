package com.merlinkitsune.astral_dice.loot;

import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 在埋藏宝箱的战利品溢出时，优先放入已掷出的空白筹码。 */
public final class BuriedTreasureLoot {
    private BuriedTreasureLoot() {
    }

    public static void keepBlankChip(List<ItemStack> shuffledLoot, int availableSlots) {
        if (availableSlots <= 0 || shuffledLoot.size() <= availableSlots) return;

        Item blankChip = ModItems.BLANK_CHIP.get();
        for (int index = 0; index < shuffledLoot.size(); index++) {
            ItemStack stack = shuffledLoot.get(index);
            if (!stack.is(blankChip)) continue;
            if (index >= availableSlots) {
                shuffledLoot.remove(index);
                shuffledLoot.add(0, stack);
            }
            return;
        }
    }
}
