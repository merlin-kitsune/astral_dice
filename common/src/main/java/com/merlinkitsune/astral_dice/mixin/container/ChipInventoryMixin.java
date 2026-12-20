package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class ChipInventoryMixin implements Container {
    @Shadow @Final public Player player;

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !ChipResearch.locked(player, stack);
    }

    @Inject(method = "add(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void astralDice$checkIncomingChip(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ChipResearch.locked(player, stack)) cir.setReturnValue(false);
    }

    // Vanilla splits the stack before calling add. Rejecting only add would destroy the split portion.
    @Inject(method = "placeItemBackInInventory(Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At("HEAD"), cancellable = true)
    private void astralDice$preserveRejectedChip(ItemStack stack, boolean sync, CallbackInfo ci) {
        if (!ChipResearch.locked(player, stack)) return;
        if (player instanceof ServerPlayer serverPlayer) {
            var inventory = player.getInventory();
            int slot = inventory.getFreeSlot();
            if (player.containerMenu.getCarried() == stack && slot >= 0) inventory.setItem(slot, stack);
            else serverPlayer.drop(stack, false);
        }
        ci.cancel();
    }
}
