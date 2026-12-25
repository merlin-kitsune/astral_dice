package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.item.sign.SignCounterTransfer;
import com.merlinkitsune.astral_dice.item.sign.SignReequipCooldown;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class SignCounterClickMixin {
    @Unique
    private Player astralDice$clickingPlayer;
    @Unique
    private Player astralDice$prevClickingPlayer;
    @Unique
    private SignReequipCooldown.Slot astralDice$stand;

    @ModifyVariable(method = "doClick", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Player astralDice$capturePlayer(Player player) {
        if (astralDice$clickingPlayer == null) {
            astralDice$stand = SignReequipCooldown.capture(player);
            astralDice$prevClickingPlayer = SignCounterTransfer.pushClickingPlayer(player);
            astralDice$clickingPlayer = player;
        }
        return player;
    }

    @Inject(method = "clicked", at = @At("RETURN"))
    private void astralDice$releasePlayer(CallbackInfo ci) {
        if (astralDice$stand != null) astralDice$stand.finish(astralDice$clickingPlayer);
        if (astralDice$clickingPlayer != null) {
            SignCounterTransfer.popClickingPlayer(astralDice$prevClickingPlayer);
        }
        astralDice$stand = null;
        astralDice$clickingPlayer = null;
        astralDice$prevClickingPlayer = null;
    }

    @Inject(method = "clicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/CrashReport;forThrowable(Ljava/lang/Throwable;Ljava/lang/String;)Lnet/minecraft/CrashReport;"))
    private void astralDice$abortClick(CallbackInfo ci) {
        if (astralDice$clickingPlayer != null) {
            SignCounterTransfer.popClickingPlayer(astralDice$prevClickingPlayer);
        }
        astralDice$stand = null;
        astralDice$clickingPlayer = null;
        astralDice$prevClickingPlayer = null;
    }
}
