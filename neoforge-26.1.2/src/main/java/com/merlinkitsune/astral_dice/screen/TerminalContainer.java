package com.merlinkitsune.astral_dice.screen;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

abstract class TerminalContainer extends AbstractContainerMenu {
    TerminalContainer(int id) {
        super(ModMenuTypes.PARTY_TERMINAL.get(), id);
    }

    @Override
    public final void clicked(int index, int button, ContainerInput input, Player player) {
        // Slots mirror the inventory. Only validated terminal actions may change it.
    }

    @Override
    public final ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
