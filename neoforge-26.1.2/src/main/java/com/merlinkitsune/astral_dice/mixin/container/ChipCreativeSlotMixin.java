package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ChipCreativeSlotMixin {
    @Shadow public ServerPlayer player;

    // After PacketUtils has moved the handler off the network thread.
    @Inject(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;hasInfiniteMaterials()Z"), cancellable = true)
    private void astralDice$checkCreativeChip(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        if (!ChipResearch.locked(player, packet.itemStack())) return;
        player.inventoryMenu.sendAllDataToRemote();
        ci.cancel();
    }

    @Inject(method = "tryPickItem", at = @At("HEAD"), cancellable = true)
    private void astralDice$checkPickedChip(ItemStack stack, CallbackInfo ci) {
        if (ChipResearch.locked(player, stack)) ci.cancel();
    }
}
