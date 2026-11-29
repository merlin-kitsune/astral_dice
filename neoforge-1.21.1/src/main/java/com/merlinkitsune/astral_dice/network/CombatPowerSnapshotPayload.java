package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.CombatPowerSnapshot;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 仅在客户端支持此通道时发送 HUD 数值。 */
public record CombatPowerSnapshotPayload(int attack, int defense) implements CustomPacketPayload {
    public static final Type<CombatPowerSnapshotPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "combat_power_snapshot"));

    public static final StreamCodec<ByteBuf, CombatPowerSnapshotPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CombatPowerSnapshotPayload::attack,
            ByteBufCodecs.VAR_INT, CombatPowerSnapshotPayload::defense,
            CombatPowerSnapshotPayload::new
    );

    @Override
    public Type<CombatPowerSnapshotPayload> type() {
        return TYPE;
    }

    public static void handle(CombatPowerSnapshotPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ModAttachments.setCombatPowerSnapshot(context.player(),
                new CombatPowerSnapshot(payload.attack(), payload.defense())));
    }
}
