package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.combat.AttackFx;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AttackFxPayload(AttackFx.Cue cue) {
    public static void send(LivingEntity target, AttackFx.Cue cue) {
        var packet = new AttackFxPayload(cue);
        ModNetwork.sendToPlayersTrackingEntity(target, packet);
        if (target instanceof ServerPlayer player) ModNetwork.sendToPlayer(player, packet);
    }

    public static void encode(AttackFxPayload message, FriendlyByteBuf buf) {
        message.cue.write(buf);
    }

    public static AttackFxPayload decode(FriendlyByteBuf buf) {
        return new AttackFxPayload(AttackFx.Cue.read(buf));
    }

    public static void handle(AttackFxPayload message, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
            context.enqueueWork(() -> com.merlinkitsune.astral_dice.client.AttackFxTimeline.accept(message.cue));
        }
        context.setPacketHandled(true);
    }
}
