package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ClaudeMovePacketMixin {
    @Shadow public ServerPlayer player;
    @Shadow private boolean clientIsFloating;

    // Vanilla accepts packet coordinates directly after collision resolution. Keep
    // rotations, interaction and attack packets live, but do not accept displacement.
    @ModifyVariable(method = "handleMovePlayer", at = @At("HEAD"), argsOnly = true)
    private ServerboundMovePlayerPacket astralDice$banPosition(ServerboundMovePlayerPacket packet) {
        if (!packet.hasPosition() || !((ServerLevel) player.level()).getServer().isSameThread()
                || !ClaudeBanEffect.banned(player)) return packet;
        return new ServerboundMovePlayerPacket.Rot(packet.getYRot(player.getYRot()),
                packet.getXRot(player.getXRot()), player.onGround(), packet.horizontalCollision());
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void astralDice$stationaryInAir(CallbackInfo ci) {
        if (clientIsFloating && ClaudeBanEffect.banned(player)) clientIsFloating = false;
    }
}
