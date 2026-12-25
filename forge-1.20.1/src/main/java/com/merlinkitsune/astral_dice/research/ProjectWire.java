package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ProjectWire {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AstralDiceMod.MODID, "terminal_projects"), () -> "1",
            NetworkRegistry.acceptMissingOr("1"::equals), NetworkRegistry.acceptMissingOr("1"::equals));

    private ProjectWire() {}

    public static void register() {
        CHANNEL.registerMessage(0, ProjectProtocol.Order.class, ProjectProtocol.Order::write, ProjectProtocol.Order::read,
                (order, context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) context.get().enqueueWork(() -> order.handle(player));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, ProjectProtocol.View.class, ProjectProtocol.View::write, ProjectProtocol.View::read,
                (view, context) -> {
                    context.get().enqueueWork(() -> ProjectProtocol.receive(view));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(2, ProjectProtocol.Details.class, ProjectProtocol.Details::write, ProjectProtocol.Details::read,
                (details, context) -> {
                    context.get().enqueueWork(() -> ProjectProtocol.receive(details));
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static boolean available(ServerPlayer player) {
        return player.connection != null && (player.connection.connection.isMemoryConnection()
                || CHANNEL.isRemotePresent(player.connection.connection));
    }
    public static boolean availableDetails(ServerPlayer player) {
        return available(player);
    }
    static void send(ServerPlayer player, ProjectProtocol.View view) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), view);
    }
    public static void sendDetails(ServerPlayer player, ProjectProtocol.Details details) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), details);
    }
    public static void request(ProjectProtocol.Order order) { CHANNEL.sendToServer(order); }
}
