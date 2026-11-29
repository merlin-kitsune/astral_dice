package com.merlinkitsune.astral_dice.loot;

import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 保证埋藏宝箱在战利品堆数超出空槽数时仍能放入空白筹码。 */
public final class BuriedTreasureLoot {
    private BuriedTreasureLoot() {
    }

    public static void keepBlankChip(List<ItemStack> shuffledLoot, int availableSlots) {
        if (availableSlots <= 0) return;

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

        // 数据包或后置战利品修改也可能移除已掷出的筹码。
        shuffledLoot.add(0, new ItemStack(blankChip));
    }
}
