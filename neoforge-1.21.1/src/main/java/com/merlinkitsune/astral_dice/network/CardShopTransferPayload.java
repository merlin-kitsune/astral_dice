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

import java.util.UUID;

/** 将指定在线玩家的 UUID 和金额提交给当前卡牌商店菜单。 */
public record CardShopTransferPayload(int containerId, UUID targetId, int amount) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CardShopTransferPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "card_shop_transfer"));

    public static final StreamCodec<ByteBuf, CardShopTransferPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            CardShopTransferPayload::containerId,
            UUIDUtil.STREAM_CODEC,
            CardShopTransferPayload::targetId,
            ByteBufCodecs.VAR_INT,
            CardShopTransferPayload::amount,
            CardShopTransferPayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CardShopTransferPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof CardShopMenu menu
                    && menu.containerId == payload.containerId()) {
                menu.handleTransfer(serverPlayer, payload.targetId(), payload.amount());
            }
        });
    }
}
