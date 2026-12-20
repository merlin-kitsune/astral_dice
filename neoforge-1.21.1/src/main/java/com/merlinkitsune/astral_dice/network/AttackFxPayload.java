package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.client.AttackFxTimeline;
import com.merlinkitsune.astral_dice.combat.AttackFx;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public record AttackFxPayload(AttackFx.Cue cue) implements CustomPacketPayload {
    public static void send(LivingEntity target, AttackFx.Cue cue) {
        var packet = new AttackFxPayload(cue);
        PacketDistributor.sendToPlayersTrackingEntity(target, packet);
        if (target instanceof ServerPlayer player) PacketDistributor.sendToPlayer(player, packet);
    }

    public static final Type<AttackFxPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "attack_fx"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AttackFxPayload> STREAM_CODEC =
            StreamCodec.of((buf, packet) -> packet.cue.write(buf), buf -> new AttackFxPayload(AttackFx.Cue.read(buf)));

    public static void handle(AttackFxPayload message) {
        AttackFxTimeline.accept(message.cue);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
