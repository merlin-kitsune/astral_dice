package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.item.sign.SignCounterTransfer;
import com.merlinkitsune.astral_dice.item.sign.SignReequipCooldown;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(AbstractContainerMenu.class)
public abstract class SignCounterClickMixin {
    @Unique
    private Player astralDice$clickingPlayer;
    @Unique
    private SignReequipCooldown.Slot astralDice$stand;

    @ModifyVariable(method = "doClick", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Player astralDice$capturePlayer(Player player) {
        if (astralDice$clickingPlayer == null) astralDice$stand = SignReequipCooldown.capture(player);
        astralDice$clickingPlayer = player;
        return player;
    }

    @Inject(method = "clicked", at = @At("RETURN"))
    private void astralDice$releasePlayer(CallbackInfo ci) {
        if (astralDice$stand != null) astralDice$stand.finish(astralDice$clickingPlayer);
        astralDice$stand = null;
        astralDice$clickingPlayer = null;
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;tryRemove(IILnet/minecraft/world/entity/player/Player;)Ljava/util/Optional;"))
    private Optional<ItemStack> astralDice$takeSign(Slot slot, int amount, int limit, Player player) {
        SignCounterTransfer.EquippedSign equipped = SignCounterTransfer.resolveEquippedSign(player, slot.getItem());
        Optional<ItemStack> removed = slot.tryRemove(amount, limit, player);
        if (equipped != null && removed.isPresent() && !removed.get().isEmpty()) {
            SignCounterTransfer.untrack(removed.get());
            equipped.clearDataOnly(removed.get());
        }
        return removed;
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;safeTake(IILnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack astralDice$throwSign(Slot slot, int amount, int limit, Player player) {
        SignCounterTransfer.EquippedSign equipped = SignCounterTransfer.resolveEquippedSign(player, slot.getItem());
        ItemStack removed = slot.safeTake(amount, limit, player);
        if (equipped != null && !removed.isEmpty()) {
            SignCounterTransfer.untrack(removed);
            equipped.clearDataOnly(removed);
        }
        return removed;
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;setByPlayer(Lnet/minecraft/world/item/ItemStack;)V"))
    private void astralDice$swapSign(Slot slot, ItemStack replacement) {
        ItemStack removed = slot.getItem();
        Player player = astralDice$clickingPlayer;
        SignCounterTransfer.EquippedSign equipped = SignCounterTransfer.resolveEquippedSign(player, removed);
        slot.setByPlayer(replacement);
        if (equipped != null && slot.getItem() != removed) {
            SignCounterTransfer.untrack(removed);
            equipped.clearDataOnly(removed);
        }
    }

    @Redirect(method = "doClick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;quickMoveStack(Lnet/minecraft/world/entity/player/Player;I)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack astralDice$quickMoveSign(AbstractContainerMenu menu, Player player, int slotIndex) {
        return SignCounterTransfer.quickMove(menu, player, slotIndex);
    }
}
