package com.merlinkitsune.astral_dice.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** 骰子、立牌和筹码由模组自行提供说明，只屏蔽 Curios 生成的两组提示。 */
public interface AstralCurioItem extends ICurioItem {
    @Override
    default List<Component> getSlotsTooltip(List<Component> lines, Item.TooltipContext context, ItemStack stack) {
        return List.of();
    }

    @Override
    default List<Component> getAttributesTooltip(List<Component> lines, Item.TooltipContext context, ItemStack stack) {
        return List.of();
    }
}
