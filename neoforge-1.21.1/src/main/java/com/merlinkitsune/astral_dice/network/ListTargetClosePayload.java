package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 列表目标选择器：服务端权威关闭界面（S2C）。
 */
public record ListTargetClosePayload(int token) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ListTargetClosePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "list_target_close"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ListTargetClosePayload> STREAM_CODEC =
            StreamCodec.of((buf, value) -> buf.writeVarInt(value.token()),
                    buf -> new ListTargetClosePayload(buf.readVarInt()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ListTargetClosePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                com.merlinkitsune.astral_dice.client.ListTargetClientHandler.closeIfToken(payload.token());
            }
        });
    }
}
