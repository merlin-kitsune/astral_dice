package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.shop.CardShopMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.UUID;

/** C2S: Confirm the displayed companion Starlight exchange quote inside the Card Shop screen. */
public record CardShopCompanionConfirmPayload(
        int containerId,
        long quoteId,
        List<UUID> selectedCompanionIds
) implements CustomPacketPayload {

    public static final int MAX_SELECTED_COMPANIONS = 256;

    public static final CustomPacketPayload.Type<CardShopCompanionConfirmPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    AstralDiceMod.MODID, "card_shop_companion_confirm"));

    public static final StreamCodec<ByteBuf, CardShopCompanionConfirmPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            CardShopCompanionConfirmPayload::containerId,
            ByteBufCodecs.VAR_LONG,
            CardShopCompanionConfirmPayload::quoteId,
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SELECTED_COMPANIONS)),
            CardShopCompanionConfirmPayload::selectedCompanionIds,
            CardShopCompanionConfirmPayload::new
    );

    public CardShopCompanionConfirmPayload {
        selectedCompanionIds = List.copyOf(selectedCompanionIds);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CardShopCompanionConfirmPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof CardShopMenu menu
                    && menu.containerId == payload.containerId()) {
                menu.handleConfirmCompanionExchange(serverPlayer, payload.quoteId(), payload.selectedCompanionIds());
            }
        });
    }
}
