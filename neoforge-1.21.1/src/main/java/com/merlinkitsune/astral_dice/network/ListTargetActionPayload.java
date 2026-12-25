package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.target.ListTargetSelectionManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 列表目标选择器：刷新或取消会话（C2S）。
 */
public record ListTargetActionPayload(int token, int action) implements CustomPacketPayload {

    public static final int ACTION_REFRESH = 0;
    public static final int ACTION_CANCEL = 1;

    public static final CustomPacketPayload.Type<ListTargetActionPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "list_target_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ListTargetActionPayload> STREAM_CODEC =
            StreamCodec.of((buf, value) -> {
                buf.writeVarInt(value.token());
                buf.writeVarInt(value.action());
            }, buf -> new ListTargetActionPayload(buf.readVarInt(), buf.readVarInt()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ListTargetActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }
            if (payload.action() == ACTION_REFRESH) {
                ListTargetSelectionManager.refresh(serverPlayer, payload.token());
            } else if (payload.action() == ACTION_CANCEL) {
                ListTargetSelectionManager.cancel(serverPlayer, payload.token());
            }
        });
    }
}
