package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 立牌卸下时需要归零的物品计数及其派生状态。 */
public interface SignStackCounters {
    void clearSignData(Player wearer, ItemStack stack);

    default void clearEntitySignData(LivingEntity wearer, ItemStack stack) {
        if (wearer instanceof Player player) {
            clearSignData(player, stack);
        }
    }
}
