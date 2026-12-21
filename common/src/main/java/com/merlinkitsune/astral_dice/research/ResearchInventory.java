package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Ingredient;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Reward;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.ArrayList;

/** Prepare the entire bill or bundle on copies. Preserve the held terminal and untouched stack identities. */
final class ResearchInventory {
    private final Inventory inventory;
    private final ItemStack[] live = new ItemStack[36];
    private final InventoryPlan<ItemStack> plan;

    ResearchInventory(Inventory inventory, ItemStack terminal) {
        this.inventory = inventory;
        var contents = new ArrayList<InventoryPlan.Slot<ItemStack>>(live.length);
        for (int i = 0; i < live.length; i++) {
            var stack = live[i] = inventory.getItem(i);
            contents.add(new InventoryPlan.Slot<>(stack.copy(), stack.getCount(), stack == terminal));
        }
        plan = new InventoryPlan<>(contents, ResearchPlatform::same);
    }

    static int count(Inventory inventory, ItemStack terminal, Ingredient cost) {
        ItemStack expected = cost.item().getDefaultInstance();
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack != terminal && !stack.isEmpty() && ResearchPlatform.same(stack, expected))
                count = (int) Math.min(Integer.MAX_VALUE, (long) count + stack.getCount());
        }
        return count;
    }

    boolean pay(List<Ingredient> bill) {
        for (Ingredient cost : bill) {
            if (!plan.take(cost.item().getDefaultInstance(), cost.count())) return false;
        }
        return commit();
    }

    Result deliver(List<Reward> rewards) {
        for (var reward : rewards) for (ItemStack stack : reward.items()) {
            if (ChipResearch.locked(inventory.player, stack)) return Result.LOCKED_REWARD;
            int limit = Math.min(inventory.getMaxStackSize(), stack.getMaxStackSize());
            if (!plan.give(stack, stack.getCount(), limit)) return Result.INVENTORY_FULL;
        }
        return commit() ? Result.OK : Result.STALE;
    }

    private boolean unchanged(int index, InventoryPlan.Slot<ItemStack> before) {
        ItemStack current = inventory.getItem(index);
        return current == live[index] && current.getCount() == before.count()
                && (current.isEmpty() || ResearchPlatform.same(current, before.sample()));
    }

    private boolean commit() {
        boolean success = plan.commit(this::unchanged, (index, slot) ->
                inventory.setItem(index, slot.count() == 0 ? ItemStack.EMPTY : slot.sample().copyWithCount(slot.count())));
        if (success) inventory.setChanged();
        return success;
    }
}
