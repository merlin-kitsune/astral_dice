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

/** S2C: Card Shop companion Starlight exchange quote snapshot (quoteId <= 0 clears/closes the confirmation modal). */
public record CardShopCompanionQuotePayload(
        int containerId,
        long quoteId,
        int baseCoins,
        int bonusCoins,
        List<Entry> entries
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CardShopCompanionQuotePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    AstralDiceMod.MODID, "card_shop_companion_quote"));

    public record Entry(UUID id, String name, boolean owner, int balance, int debit, int remaining) {
        public static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC,
                Entry::id,
                ByteBufCodecs.STRING_UTF8,
                Entry::name,
                ByteBufCodecs.BOOL,
                Entry::owner,
                ByteBufCodecs.VAR_INT,
                Entry::balance,
                ByteBufCodecs.VAR_INT,
                Entry::debit,
                ByteBufCodecs.VAR_INT,
                Entry::remaining,
                Entry::new
        );
    }

    public static final StreamCodec<ByteBuf, CardShopCompanionQuotePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            CardShopCompanionQuotePayload::containerId,
            ByteBufCodecs.VAR_LONG,
            CardShopCompanionQuotePayload::quoteId,
            ByteBufCodecs.VAR_INT,
            CardShopCompanionQuotePayload::baseCoins,
            ByteBufCodecs.VAR_INT,
            CardShopCompanionQuotePayload::bonusCoins,
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
            CardShopCompanionQuotePayload::entries,
            CardShopCompanionQuotePayload::new
    );

    public CardShopCompanionQuotePayload {
        entries = List.copyOf(entries);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
