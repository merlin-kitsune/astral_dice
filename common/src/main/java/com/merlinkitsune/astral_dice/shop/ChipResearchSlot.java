package com.merlinkitsune.astral_dice.shop;

import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Keep direct slot assignments (e.g. /item and /loot replace) subject to the recipient's permission. */
public record ChipResearchSlot(Player player, SlotAccess delegate) implements SlotAccess {
    @Override
    public ItemStack get() {
        return delegate.get();
    }

    @Override
    public boolean set(ItemStack stack) {
        return !ChipResearch.locked(player, stack) && delegate.set(stack);
    }
}
