package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/** Independent optional channel keeps the original network discriminators stable. */
public final class PartyWire {
    private static final String VERSION = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AstralDiceMod.MODID, "party_v2"), () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION::equals), NetworkRegistry.acceptMissingOr(VERSION::equals));

    private static final SimpleChannel TOKENS = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AstralDiceMod.MODID, "token"), () -> "1",
            NetworkRegistry.acceptMissingOr("1"::equals), NetworkRegistry.acceptMissingOr("1"::equals));

    private PartyWire() {}

    public static void register() {
        TOKENS.registerMessage(0, TokenProtocol.Request.class, TokenProtocol.Request::write, TokenProtocol.Request::read,
                (order, context) -> {
                    ServerPlayer sender = context.get().getSender();
                    if (sender != null) context.get().enqueueWork(() -> TokenWallet.handle(sender, order));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        TOKENS.registerMessage(1, TokenProtocol.View.class, TokenProtocol.View::write, TokenProtocol.View::read,
                (view, context) -> {
                    context.get().enqueueWork(() -> TokenProtocol.receive(view));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        TOKENS.registerMessage(2, AiSignals.Allowance.class, AiSignals.Allowance::write, AiSignals.Allowance::read,
                (message, context) -> {
                    context.get().enqueueWork(() -> AiSignals.receive(message));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        TOKENS.registerMessage(3, AiSignals.Breath.class, AiSignals.Breath::write, AiSignals.Breath::read,
                (message, context) -> {
                    context.get().enqueueWork(() -> AiSignals.receive(message));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(0, PartyProtocol.Order.class, PartyProtocol.Order::write, PartyProtocol.Order::read,
                (order, context) -> {
                    ServerPlayer sender = context.get().getSender();
                    if (sender != null) context.get().enqueueWork(() -> PartyManager.handle(sender, order));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, PartyProtocol.View.class, PartyProtocol.View::write, PartyProtocol.View::read,
                (view, context) -> {
                    context.get().enqueueWork(() -> PartyMirror.receive(view));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static boolean available(ServerPlayer player) {
        return player.connection != null && (player.connection.connection.isMemoryConnection()
                || CHANNEL.isRemotePresent(player.connection.connection));
    }
    static void send(ServerPlayer player, PartyProtocol.View view) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), view);
    }
    public static void request(PartyProtocol.Order order) { CHANNEL.sendToServer(order); }

    static boolean tokensAvailable(ServerPlayer player) {
        return player.connection != null && (player.connection.connection.isMemoryConnection()
                || TOKENS.isRemotePresent(player.connection.connection));
    }
    static void sendToken(ServerPlayer player, TokenProtocol.View view) {
        TOKENS.send(PacketDistributor.PLAYER.with(() -> player), view);
    }
    public static void requestToken(TokenProtocol.Request order) { TOKENS.sendToServer(order); }

    static void sendAllowance(ServerPlayer player, AiSignals.Allowance message) {
        if (tokensAvailable(player)) TOKENS.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    static void sendBreath(ServerPlayer player, AiSignals.Breath message) {
        if (tokensAvailable(player)) TOKENS.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
