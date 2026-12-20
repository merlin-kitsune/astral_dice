package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server-authoritative non-player candidates for an active selector. */
public record TargetSelectEligibilityPayload(int token, int[] entityIds) implements CustomPacketPayload {
    public static final Type<TargetSelectEligibilityPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "target_select_eligibility"));
    public static final StreamCodec<FriendlyByteBuf, TargetSelectEligibilityPayload> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeVarInt(payload.token());
                buffer.writeVarIntArray(payload.entityIds());
            },
            buffer -> new TargetSelectEligibilityPayload(buffer.readVarInt(), buffer.readVarIntArray())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
