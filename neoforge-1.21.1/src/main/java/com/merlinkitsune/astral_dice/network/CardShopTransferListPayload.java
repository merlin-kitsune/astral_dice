package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.UUID;

/** 发送除本人之外的在线玩家名单，队友排在前面。 */
public record CardShopTransferListPayload(List<Entry> entries) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CardShopTransferListPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "card_shop_transfer_list"));

    public record Entry(UUID id, String name, long balance, boolean teammate) {

        public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC,
                Entry::id,
                ByteBufCodecs.STRING_UTF8,
                Entry::name,
                ByteBufCodecs.VAR_LONG,
                Entry::balance,
                ByteBufCodecs.BOOL,
                Entry::teammate,
                Entry::new
        );
    }

    public static final StreamCodec<ByteBuf, CardShopTransferListPayload> STREAM_CODEC = StreamCodec.composite(
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
            CardShopTransferListPayload::entries,
            CardShopTransferListPayload::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
