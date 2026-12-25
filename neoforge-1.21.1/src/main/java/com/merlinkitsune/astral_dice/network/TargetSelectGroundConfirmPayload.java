package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.target.TargetSelectionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 客户端 → 服务端：确认地面 3D 定位标选点（R2）。 */
public record TargetSelectGroundConfirmPayload(int token, double x, double y, double z,
                                               int blockX, int blockY, int blockZ, int faceOrdinal)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TargetSelectGroundConfirmPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "target_select_ground_confirm"));

    public static final StreamCodec<FriendlyByteBuf, TargetSelectGroundConfirmPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.token());
                buf.writeDouble(payload.x());
                buf.writeDouble(payload.y());
                buf.writeDouble(payload.z());
                buf.writeVarInt(payload.blockX());
                buf.writeVarInt(payload.blockY());
                buf.writeVarInt(payload.blockZ());
                buf.writeByte(payload.faceOrdinal());
            },
            buf -> new TargetSelectGroundConfirmPayload(
                    buf.readVarInt(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readByte())
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TargetSelectGroundConfirmPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                TargetSelectionManager.confirmGround(
                        player,
                        payload.token(),
                        new Vec3(payload.x(), payload.y(), payload.z()),
                        new BlockPos(payload.blockX(), payload.blockY(), payload.blockZ()),
                        Direction.from3DDataValue(payload.faceOrdinal()));
            }
        });
    }
}
