package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.item.chip.BaseChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** 为筹码和骰子保留 Curios 的栏位行。饰品属性由星骰自己的说明展示。 */
public interface AstralCurioItem extends ICurioItem {
    @Override
    default List<Component> getSlotsTooltip(List<Component> lines, Item.TooltipContext context, ItemStack stack) {
        return (this instanceof BaseChipItem || this instanceof DiceCurioItem) ? lines : List.of();
    }

    @Override
    default List<Component> getAttributesTooltip(List<Component> lines, Item.TooltipContext context, ItemStack stack) {
        return List.of();
    }
}
