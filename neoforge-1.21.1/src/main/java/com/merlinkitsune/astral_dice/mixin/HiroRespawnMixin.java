package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.item.sign.HiroSignItem;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class HiroRespawnMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handleClientCommand", at = @At("TAIL"))
    private void astralDice$settleHiroAfterRespawn(ServerboundClientCommandPacket packet, CallbackInfo ci) {
        if (packet.getAction() == ServerboundClientCommandPacket.Action.PERFORM_RESPAWN) {
            HiroSignItem.settleRespawn(player);
        }
    }
}
