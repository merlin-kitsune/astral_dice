package com.merlinkitsune.astral_dice.mixin.container;

import com.merlinkitsune.astral_dice.screen.CardInventoryMenu;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class CardInventoryClickMixin {
    @Shadow public ServerPlayer player;

    // 到达这里时原版已切到服务端线程，并校验了容器 ID、槽位和菜单有效性。
    @Inject(method = "handleContainerClick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;suppressRemoteUpdates()V"),
            cancellable = true)
    private void astralDice$checkCardMenuState(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (player.containerMenu instanceof CardInventoryMenu menu && !menu.acceptClick(packet.getStateId())) {
            ci.cancel();
        }
    }
}
