package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

/** Stable terminal order, independent of ChipResearch's tag priority. */
public enum ResearchTopic {
    STARLIGHT(ChipResearch.STARLIGHT, () -> ModItems.MYSTERY_FLASH_STARLIGHT.get(), 5, 2,
            new Cost(() -> ModItems.STAR_COIN_DUST.get(), 48), new Cost(() -> Items.GOLD_INGOT, 16), plates(4), gold(1)),
    HEALING(ChipResearch.HEALING, () -> ModItems.MYSTERY_FLASH_HEALING.get(), 4, 4,
            new Cost(() -> ModItems.REGENERATION_REAGENT.get(), 18), new Cost(() -> Items.HAY_BLOCK, 8), plates(4), gold(1)),
    MARK(ChipResearch.MARK, () -> ModItems.MYSTERY_FLASH_MARK.get(), 24, 2,
            new Cost(() -> ModItems.MARK_PAINT.get(), 12), new Cost(() -> Items.SPECTRAL_ARROW, 24), plates(4), gold(1)),
    CHARGE(ChipResearch.CHARGE, () -> ModItems.MYSTERY_FLASH_CHARGE.get(), 10, 4,
            new Cost(() -> ModItems.CONDUCTIVE_WIRE.get(), 2), new Cost(() -> Items.REDSTONE_LAMP, 12),
            plates(4), gold(1), new Cost(() -> Items.COPPER_INGOT, 48)),
    ADVANCED(ChipResearch.ADVANCED, () -> ModItems.MYSTERY_FLASH_ADVANCED.get(), 2, 3,
            new Cost(() -> ModItems.STAR_COIN_BAG.get(), 16), gold(4), new Cost(() -> Items.NETHER_STAR, 1),
            new Cost(() -> Items.SCULK_CATALYST, 2));

    public record Cost(Supplier<? extends Item> item, int count) {
        public boolean matches(ItemStack stack) {
            return stack.is(item.get());
        }
    }

    public static final List<ResearchTopic> ALL = List.of(values());
    public final ChipResearch permission;
    public final Supplier<? extends Item> flash;
    public final List<Cost> costs;
    private final int[] goals;

    ResearchTopic(ChipResearch permission, Supplier<? extends Item> flash, int second, int third, Cost... costs) {
        this.permission = permission;
        this.flash = flash;
        this.costs = List.of(costs);
        this.goals = new int[]{costs[0].count(), second, third, 2};
    }

    private static Cost plates(int count) { return new Cost(() -> ModItems.STAR_PLATE.get(), count); }
    private static Cost gold(int count) { return new Cost(() -> ModItems.GOLDEN_STAR_PLATE.get(), count); }

    public int goal(int job) { return goals[job]; }
    public int jobs() { return this == ADVANCED ? 4 : 3; }
    public String id() { return permission.id(); }
    public int bit() { return 1 << ordinal(); }

    public static ResearchTopic flashOf(ItemStack stack) {
        if (!stack.isEmpty()) {
            for (ResearchTopic topic : ALL) if (stack.is(topic.flash.get())) return topic;
        }
        return null;
    }
}
