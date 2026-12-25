package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.target.ListTargetSelectionManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/**
 * 列表目标选择器：确认目标（C2S）。
 */
public record ListTargetConfirmPayload(int token, UUID targetId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ListTargetConfirmPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "list_target_confirm"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ListTargetConfirmPayload> STREAM_CODEC =
            StreamCodec.of((buf, value) -> {
                buf.writeVarInt(value.token());
                buf.writeUUID(value.targetId());
            }, buf -> new ListTargetConfirmPayload(buf.readVarInt(), buf.readUUID()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ListTargetConfirmPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                ListTargetSelectionManager.confirm(serverPlayer, payload.token(), payload.targetId());
            }
        });
    }
}
