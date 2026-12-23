package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.party.PartyMirror;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/** 本地 Tab 列表着色：同队队员显示为黄色（不修改原版计分板）。 */
@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayNameMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void astralDice$highlightTeammateTabName(PlayerInfo playerInfo, CallbackInfoReturnable<Component> cir) {
        if (playerInfo == null || playerInfo.getProfile() == null) return;
        UUID id = playerInfo.getProfile().getId();
        if (PartyMirror.isTeammate(id)) {
            cir.setReturnValue(PartyMirror.highlightTeammateName(id, cir.getReturnValue()));
        }
    }
}
