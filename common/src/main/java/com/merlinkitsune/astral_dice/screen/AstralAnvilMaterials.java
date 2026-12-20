package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

final class AstralAnvilMaterials {
    private AstralAnvilMaterials() {
    }

    static List<ItemStack> reserve(Inventory inventory, Container slots, int required,
                                   ToIntFunction<ItemStack> denomination, BiPredicate<ItemStack, ItemStack> canStack) {
        List<Material> materials = new ArrayList<>();
        for (int slot = 0; slot <= Inventory.INVENTORY_SIZE; slot++) {
            int index = slot == Inventory.INVENTORY_SIZE ? Inventory.SLOT_OFFHAND : slot;
            ItemStack stack = inventory.getItem(index);
            int value = stack.isEmpty() ? 0 : denomination.applyAsInt(stack);
            if (value <= 0) {
                continue;
            }
            Material group = materials.stream()
                    .filter(material -> canStack.test(material.stack, stack))
                    .findFirst()
                    .orElse(null);
            if (group == null) {
                group = new Material(stack, value, slots.getMaxStackSize());
                materials.add(group);
            }
            group.inventorySlots.add(index);
            group.count += stack.getCount();
        }

        Allocation allocation = bestAllocation(materials, required);
        if (allocation == null) {
            return List.of();
        }
        List<ItemStack> reserved = new ArrayList<>(2);
        if (allocation.firstCount > 0) {
            reserved.add(allocation.first.remove(inventory, allocation.firstCount));
        }
        if (allocation.secondCount > 0) {
            reserved.add(allocation.second.remove(inventory, allocation.secondCount));
        }
        inventory.setChanged();
        return reserved;
    }

    static SignReservation reserveSign(Inventory inventory, SignLevelUpgrade.Cost cost) {
        return reserveSign(inventory, cost.starCoins(), cost.catalystId(), cost.catalystCount());
    }

    static SignReservation reservePotential(Inventory inventory) {
        return reserveSign(inventory, SignPotentialUpgrade.COST);
    }

    private static SignReservation reserveSign(Inventory inventory, int coinCount, String catalystId, int catalystCount) {
        // Keep the real stacks separate even when their item IDs can share one display slot.
        SimpleContainer originals = new SimpleContainer(Inventory.INVENTORY_SIZE + 1);
        ItemStack coins = withdrawSignMaterial(inventory, originals, SignLevelUpgrade.STAR_COIN, coinCount);
        ItemStack catalyst = withdrawSignMaterial(inventory, originals, catalystId, catalystCount);
        if (!coins.isEmpty() || !catalyst.isEmpty()) {
            inventory.setChanged();
        }
        return new SignReservation(originals, coins, catalyst);
    }

    private static ItemStack withdrawSignMaterial(Inventory inventory, Container originals, String itemId, int remaining) {
        ItemStack display = ItemStack.EMPTY;
        for (int slot = 0; slot <= Inventory.INVENTORY_SIZE && remaining > 0; slot++) {
            int index = slot == Inventory.INVENTORY_SIZE ? Inventory.SLOT_OFFHAND : slot;
            if (!SignLevelUpgrade.matchesMaterial(inventory.getItem(index), itemId)) {
                continue;
            }
            ItemStack taken = inventory.removeItem(index, remaining);
            if (!taken.isEmpty()) {
                originals.setItem(slot, taken);
                remaining -= taken.getCount();
                if (display.isEmpty()) {
                    display = new ItemStack(taken.getItem(), taken.getCount());
                } else {
                    display.grow(taken.getCount());
                }
            }
        }
        return display;
    }

    record SignReservation(Container originals, ItemStack coins, ItemStack catalyst) {
    }

    private static Allocation bestAllocation(List<Material> materials, int required) {
        Allocation best = null;
        long bestTotal = 0;
        for (int i = 0; i < materials.size(); i++) {
            Material first = materials.get(i);
            for (int j = i; j < materials.size(); j++) {
                Material second = materials.get(j);
                for (int count = 0; count <= Math.min(first.slotLimit, first.count); count++) {
                    long firstValue = (long) first.value * count;
                    int secondAvailable = second.count - (first == second ? count : 0);
                    int secondCount = Math.min(Math.min(second.slotLimit, secondAvailable),
                            unitsFor(required - firstValue, second.value));
                    long total = firstValue + (long) second.value * secondCount;
                    if (total == required) {
                        return new Allocation(first, count, second, secondCount);
                    }
                    // Prefer a payable combination with the least overpayment.
                    // When neither combination can pay, present the available materials.
                    boolean better = total >= required
                            ? bestTotal < required || total < bestTotal
                            : bestTotal < required && total > bestTotal;
                    if (better) {
                        best = new Allocation(first, count, second, secondCount);
                        bestTotal = total;
                    }
                }
            }
        }
        return best;
    }

    static int unitsFor(long value, int denomination) {
        return value <= 0 ? 0 : (int) ((value + denomination - 1) / denomination);
    }

    private static final class Material {
        private final ItemStack stack;
        private final int value;
        private final int slotLimit;
        private final List<Integer> inventorySlots = new ArrayList<>();
        private int count;

        private Material(ItemStack stack, int value, int containerLimit) {
            this.stack = stack.copy();
            this.value = value;
            this.slotLimit = Math.min(stack.getMaxStackSize(), containerLimit);
        }

        private ItemStack remove(Inventory inventory, int count) {
            int remaining = count;
            for (int index : this.inventorySlots) {
                if (remaining == 0) {
                    break;
                }
                remaining -= inventory.removeItem(index, remaining).getCount();
            }
            return this.stack.copyWithCount(count - remaining);
        }
    }

    private record Allocation(Material first, int firstCount, Material second, int secondCount) {
    }
}
