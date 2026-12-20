package com.merlinkitsune.astral_dice.loot;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.research.ResearchTopic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public final class FirstLootChestGift {
    private FirstLootChestGift() {
    }

    public static boolean grantDice(Container container, ServerPlayer player, RandomSource random, boolean keepBlankChip) {
        if (placeDice(container, random, keepBlankChip)) return true;
        if (container.getContainerSize() <= 0) return false;
        // A tiny container may only contain a guaranteed chip and a rolled flash.
        Level level = player.level();
        ItemEntity gift = new ItemEntity(level, player.getX(), player.getEyeY() - 0.3D, player.getZ(),
                new ItemStack(ModItems.DICE.get()));
        gift.setDeltaMovement(player.getLookAngle().scale(0.3D).add(0.0D, 0.1D, 0.0D));
        gift.setDefaultPickUpDelay();
        return level.addFreshEntity(gift);
    }

    /** 优先选择随机空槽，满箱时用骰子替换一堆物品，并为埋藏宝箱保留一堆空白筹码。 */
    public static boolean placeDice(Container container, RandomSource random, boolean keepBlankChip) {
        List<Integer> empty = new ArrayList<>();
        List<Integer> replaceable = new ArrayList<>();
        boolean keptBlankChip = false;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.isEmpty()) {
                empty.add(slot);
            } else if (keepBlankChip && !keptBlankChip && stack.is(ModItems.BLANK_CHIP.get())) {
                keptBlankChip = true;
            } else if (com.merlinkitsune.astral_dice.research.ResearchTopic.flashOf(stack) == null) {
                replaceable.add(slot);
            }
        }
        List<Integer> slots = empty.isEmpty() ? replaceable : empty;
        if (slots.isEmpty()) return false;
        int slot = slots.get(random.nextInt(slots.size()));
        container.setItem(slot, new ItemStack(ModItems.DICE.get()));
        container.setChanged();
        return true;
    }
}
