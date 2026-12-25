package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.item.sign.SignCounterTransfer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Slot.class)
public abstract class SignCounterSlotMixin {
    @Unique
    private SignCounterTransfer.EquippedSign astralDice$removingSign;
    @Unique
    private SignCounterTransfer.EquippedSign astralDice$swappingSign;
    @Unique
    private ItemStack astralDice$swappingStack;

    @Inject(method = "tryRemove", at = @At("HEAD"))
    private void astralDice$beforeTryRemove(int amount, int limit, Player player,
                                            CallbackInfoReturnable<Optional<ItemStack>> cir) {
        astralDice$removingSign = SignCounterTransfer.resolveEquippedSign(
                player, ((Slot) (Object) this).getItem());
    }

    @Inject(method = "tryRemove", at = @At("RETURN"))
    private void astralDice$afterTryRemove(int amount, int limit, Player player,
                                           CallbackInfoReturnable<Optional<ItemStack>> cir) {
        SignCounterTransfer.EquippedSign equipped = astralDice$removingSign;
        astralDice$removingSign = null;
        Optional<ItemStack> removed = cir.getReturnValue();
        if (equipped != null && removed != null && removed.isPresent() && !removed.get().isEmpty()) {
            SignCounterTransfer.untrack(removed.get());
            equipped.clearDataOnly(removed.get());
        }
    }

    @Inject(method = "setByPlayer(Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void astralDice$beforeSetByPlayer(ItemStack replacement, CallbackInfo ci) {
        ItemStack removed = ((Slot) (Object) this).getItem();
        SignCounterTransfer.EquippedSign equipped = SignCounterTransfer.resolveEquippedSign(
                SignCounterTransfer.currentClickingPlayer(), removed);
        if (equipped != null) {
            astralDice$swappingSign = equipped;
            astralDice$swappingStack = removed;
        } else {
            astralDice$swappingSign = null;
            astralDice$swappingStack = null;
        }
    }

    @Inject(method = "setByPlayer(Lnet/minecraft/world/item/ItemStack;)V", at = @At("RETURN"))
    private void astralDice$afterSetByPlayer(ItemStack replacement, CallbackInfo ci) {
        SignCounterTransfer.EquippedSign equipped = astralDice$swappingSign;
        ItemStack removed = astralDice$swappingStack;
        astralDice$swappingSign = null;
        astralDice$swappingStack = null;
        if (equipped != null && removed != null && ((Slot) (Object) this).getItem() != removed) {
            SignCounterTransfer.untrack(removed);
            equipped.clearDataOnly(removed);
        }
    }
}
