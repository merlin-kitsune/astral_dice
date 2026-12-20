package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class PartyWire {
    private PartyWire() {}

    public record Intent(PartyProtocol.Order order) implements CustomPacketPayload {
        static final Type<Intent> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "party_intent_v2"));
        static final StreamCodec<FriendlyByteBuf, Intent> CODEC = StreamCodec.of(
                (buf, packet) -> packet.order().write(buf), buf -> new Intent(PartyProtocol.Order.read(buf)));
        @Override public Type<Intent> type() { return TYPE; }
    }

    private record Update(PartyProtocol.View view) implements CustomPacketPayload {
        static final Type<Update> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "party_view_v2"));
        static final StreamCodec<FriendlyByteBuf, Update> CODEC = StreamCodec.of(
                (buf, packet) -> packet.view().write(buf), buf -> new Update(PartyProtocol.View.read(buf)));
        @Override public Type<Update> type() { return TYPE; }
    }

    public static void register(PayloadRegistrar registrar) {
        registerTokens(registrar);
        registrar.optional().playToServer(Intent.TYPE, Intent.CODEC, (packet, context) ->
                context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) PartyManager.handle(player, packet.order());
                }));
        registrar.optional().playToClient(Update.TYPE, Update.CODEC, (packet, context) ->
                context.enqueueWork(() -> PartyMirror.receive(packet.view())));
    }

    static boolean available(ServerPlayer player) {
        return player.connection != null && (player.connection.getConnection().isMemoryConnection()
                || player.connection.hasChannel(Update.TYPE) && player.connection.hasChannel(Intent.TYPE));
    }
    static void send(ServerPlayer player, PartyProtocol.View view) {
        PacketDistributor.sendToPlayer(player, new Update(view));
    }

    public record TokenIntent(TokenProtocol.Request order) implements CustomPacketPayload {
        static final Type<TokenIntent> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "token_intent"));
        static final StreamCodec<FriendlyByteBuf, TokenIntent> CODEC = StreamCodec.of(
                (buf, packet) -> packet.order().write(buf), buf -> new TokenIntent(TokenProtocol.Request.read(buf)));
        @Override public Type<TokenIntent> type() { return TYPE; }
    }

    private record TokenUpdate(TokenProtocol.View view) implements CustomPacketPayload {
        static final Type<TokenUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "token_view"));
        static final StreamCodec<FriendlyByteBuf, TokenUpdate> CODEC = StreamCodec.of(
                (buf, packet) -> packet.view().write(buf), buf -> new TokenUpdate(TokenProtocol.View.read(buf)));
        @Override public Type<TokenUpdate> type() { return TYPE; }
    }

    private record AllowanceUpdate(AiSignals.Allowance view) implements CustomPacketPayload {
        static final Type<AllowanceUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "sign_allowance"));
        static final StreamCodec<FriendlyByteBuf, AllowanceUpdate> CODEC = StreamCodec.of(
                (buf, packet) -> packet.view().write(buf), buf -> new AllowanceUpdate(AiSignals.Allowance.read(buf)));
        @Override public Type<AllowanceUpdate> type() { return TYPE; }
    }

    private record BreathUpdate(AiSignals.Breath view) implements CustomPacketPayload {
        static final Type<BreathUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "sign_breath"));
        static final StreamCodec<FriendlyByteBuf, BreathUpdate> CODEC = StreamCodec.of(
                (buf, packet) -> packet.view().write(buf), buf -> new BreathUpdate(AiSignals.Breath.read(buf)));
        @Override public Type<BreathUpdate> type() { return TYPE; }
    }

    public static void registerTokens(PayloadRegistrar registrar) {
        registrar.optional().playToServer(TokenIntent.TYPE, TokenIntent.CODEC, (packet, context) ->
                context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) TokenWallet.handle(player, packet.order());
                }));
        registrar.optional().playToClient(AllowanceUpdate.TYPE, AllowanceUpdate.CODEC, (packet, context) ->
                context.enqueueWork(() -> AiSignals.receive(packet.view())));
        registrar.optional().playToClient(BreathUpdate.TYPE, BreathUpdate.CODEC, (packet, context) ->
                context.enqueueWork(() -> AiSignals.receive(packet.view())));
        registrar.optional().playToClient(TokenUpdate.TYPE, TokenUpdate.CODEC, (packet, context) ->
                context.enqueueWork(() -> TokenProtocol.receive(packet.view())));
    }

    static boolean tokensAvailable(ServerPlayer player) {
        return player.connection != null && (player.connection.getConnection().isMemoryConnection()
                || player.connection.hasChannel(TokenUpdate.TYPE) && player.connection.hasChannel(TokenIntent.TYPE));
    }
    static void sendToken(ServerPlayer player, TokenProtocol.View view) {
        PacketDistributor.sendToPlayer(player, new TokenUpdate(view));
    }

    static void sendAllowance(ServerPlayer player, AiSignals.Allowance message) {
        if (player.connection != null && (player.connection.getConnection().isMemoryConnection()
                || player.connection.hasChannel(AllowanceUpdate.TYPE)))
            PacketDistributor.sendToPlayer(player, new AllowanceUpdate(message));
    }

    static void sendBreath(ServerPlayer player, AiSignals.Breath message) {
        if (player.connection != null && (player.connection.getConnection().isMemoryConnection()
                || player.connection.hasChannel(BreathUpdate.TYPE)))
            PacketDistributor.sendToPlayer(player, new BreathUpdate(message));
    }
}
