package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ProjectWire {
    private ProjectWire() {}

    public record Intent(ProjectProtocol.Order order) implements CustomPacketPayload {
        static final Type<Intent> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "terminal_project_action"));
        static final StreamCodec<FriendlyByteBuf, Intent> CODEC = StreamCodec.of(
                (buf, packet) -> packet.order().write(buf), buf -> new Intent(ProjectProtocol.Order.read(buf)));
        @Override public Type<Intent> type() { return TYPE; }
    }

    private record Update(ProjectProtocol.View view) implements CustomPacketPayload {
        static final Type<Update> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "terminal_project_page"));
        static final StreamCodec<FriendlyByteBuf, Update> CODEC = StreamCodec.of(
                (buf, packet) -> packet.view().write(buf), buf -> new Update(ProjectProtocol.View.read(buf)));
        @Override public Type<Update> type() { return TYPE; }
    }

    private record DetailsUpdate(ProjectProtocol.Details details) implements CustomPacketPayload {
        static final Type<DetailsUpdate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "terminal_details"));
        static final StreamCodec<FriendlyByteBuf, DetailsUpdate> CODEC = StreamCodec.of(
                (buf, packet) -> packet.details().write(buf), buf -> new DetailsUpdate(ProjectProtocol.Details.read(buf)));
        @Override public Type<DetailsUpdate> type() { return TYPE; }
    }

    public static void register(PayloadRegistrar registrar) {
        registrar.optional().playToServer(Intent.TYPE, Intent.CODEC, (packet, context) ->
                context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) packet.order().handle(player);
                }));
        registrar.optional().playToClient(Update.TYPE, Update.CODEC, (packet, context) ->
                context.enqueueWork(() -> ProjectProtocol.receive(packet.view())));
        registrar.optional().playToClient(DetailsUpdate.TYPE, DetailsUpdate.CODEC, (packet, context) ->
                context.enqueueWork(() -> ProjectProtocol.receive(packet.details())));
    }

    static boolean available(ServerPlayer player) {
        return player.connection != null && (player.connection.getConnection().isMemoryConnection()
                || player.connection.hasChannel(Update.TYPE) && player.connection.hasChannel(Intent.TYPE));
    }
    public static boolean availableDetails(ServerPlayer player) {
        return player.connection != null && (player.connection.getConnection().isMemoryConnection()
                || player.connection.hasChannel(DetailsUpdate.TYPE));
    }
    static void send(ServerPlayer player, ProjectProtocol.View view) {
        PacketDistributor.sendToPlayer(player, new Update(view));
    }
    public static void sendDetails(ServerPlayer player, ProjectProtocol.Details details) {
        PacketDistributor.sendToPlayer(player, new DetailsUpdate(details));
    }
}
