package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.item.sign.SignCounterTransfer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(AbstractContainerMenu.class)
public abstract class SignCounterQuickMoveMixin {
    @Unique
    private final List<SignCounterTransfer.QuickMove> astralDice$quickMoves = new ArrayList<>();

    @Inject(method = "doClick", at = @At("HEAD"))
    private void astralDice$beginQuickMove(int slotId, int button, ContainerInput clickType,
                                           Player player, CallbackInfo ci) {
        if (clickType == ContainerInput.QUICK_MOVE) {
            astralDice$quickMoves.add(SignCounterTransfer.beginQuickMove(
                    (AbstractContainerMenu) (Object) this, player, slotId));
        }
    }

    @Inject(method = "doClick", at = @At("RETURN"))
    private void astralDice$endQuickMove(int slotId, int button, ContainerInput clickType,
                                         Player player, CallbackInfo ci) {
        if (clickType == ContainerInput.QUICK_MOVE && !astralDice$quickMoves.isEmpty()) {
            SignCounterTransfer.QuickMove move = astralDice$quickMoves.remove(astralDice$quickMoves.size() - 1);
            SignCounterTransfer.endQuickMove(move, true);
        }
    }

    @Inject(method = "clicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/CrashReport;forThrowable(Ljava/lang/Throwable;Ljava/lang/String;)Lnet/minecraft/CrashReport;"))
    private void astralDice$abortQuickMoves(CallbackInfo ci) {
        for (int i = astralDice$quickMoves.size() - 1; i >= 0; i--) {
            SignCounterTransfer.endQuickMove(astralDice$quickMoves.get(i), false);
        }
        astralDice$quickMoves.clear();
    }
}
