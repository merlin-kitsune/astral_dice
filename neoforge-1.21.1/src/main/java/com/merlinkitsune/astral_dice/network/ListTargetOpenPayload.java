package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.target.ListTargetEntry;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 列表目标选择器：打开或刷新候选名单（S2C）。
 */
public record ListTargetOpenPayload(int token, String actionId, boolean teammatesOnly, boolean refresh,
                                    List<ListTargetEntry> entries) implements CustomPacketPayload {

    private static final int MAX_ENTRIES = ListTargetEntry.LIMIT;

    public static final CustomPacketPayload.Type<ListTargetOpenPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "list_target_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ListTargetOpenPayload> STREAM_CODEC =
            StreamCodec.of((buf, value) -> {
                buf.writeVarInt(value.token());
                buf.writeUtf(value.actionId());
                buf.writeBoolean(value.teammatesOnly());
                buf.writeBoolean(value.refresh());
                buf.writeVarInt(value.entries().size());
                for (ListTargetEntry entry : value.entries()) {
                    buf.writeUUID(entry.id());
                    buf.writeUtf(entry.wireName());
                    buf.writeVarInt(entry.health());
                    buf.writeVarInt(entry.maxHealth());
                    buf.writeBoolean(entry.teammate());
                }
            }, buf -> {
                int token = buf.readVarInt();
                String actionId = buf.readUtf();
                boolean teammatesOnly = buf.readBoolean();
                boolean refresh = buf.readBoolean();
                int count = buf.readVarInt();
                if (count < 0 || count > MAX_ENTRIES) {
                    throw new DecoderException("list_target_open: invalid entry count " + count);
                }
                List<ListTargetEntry> entries = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    entries.add(ListTargetEntry.decode(buf.readUUID(), buf.readUtf(),
                            buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));
                }
                return new ListTargetOpenPayload(token, actionId, teammatesOnly, refresh, List.copyOf(entries));
            });

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ListTargetOpenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                com.merlinkitsune.astral_dice.client.ListTargetClientHandler.openOrUpdate(
                        payload.token(), payload.actionId(), payload.teammatesOnly(),
                        payload.refresh(), payload.entries());
            }
        });
    }
}
