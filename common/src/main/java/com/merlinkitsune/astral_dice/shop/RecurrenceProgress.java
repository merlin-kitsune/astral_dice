package com.merlinkitsune.astral_dice.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

/** Saved by the chip shop with the voucher balance so redemption is a single state change. */
public record RecurrenceProgress(Optional<UUID> serial, boolean refreshGranted, boolean redeemed,
                                 long readyAt, int pausedTicks, int slot, Optional<UUID> shopDrop) {
    public static final RecurrenceProgress EMPTY = new RecurrenceProgress(Optional.empty(), false, false, 0L, 0, -1, Optional.empty());

    public static final Codec<RecurrenceProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.optionalFieldOf("serial").forGetter(RecurrenceProgress::serial),
            Codec.BOOL.optionalFieldOf("refresh_granted", false).forGetter(RecurrenceProgress::refreshGranted),
            Codec.BOOL.optionalFieldOf("redeemed", false).forGetter(RecurrenceProgress::redeemed),
            Codec.LONG.optionalFieldOf("ready_at", 0L).forGetter(RecurrenceProgress::readyAt),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("paused_ticks", 0)
                    .forGetter(RecurrenceProgress::pausedTicks),
            Codec.INT.optionalFieldOf("slot", -1).forGetter(RecurrenceProgress::slot),
            UUIDUtil.CODEC.optionalFieldOf("shop_drop").forGetter(RecurrenceProgress::shopDrop)
    ).apply(instance, RecurrenceProgress::new));

    public boolean authorizes(UUID candidate) {
        return !redeemed && serial.isPresent() && serial.get().equals(candidate);
    }

    public RecurrenceProgress issue(UUID newSerial) {
        if (redeemed || serial.isPresent()) return this;
        return new RecurrenceProgress(Optional.of(newSerial), refreshGranted, false, 0L, 0, -1, Optional.empty());
    }

    public RecurrenceProgress start(int slotIndex, long deadline) {
        return new RecurrenceProgress(serial, true, false, deadline, 0, slotIndex, Optional.empty());
    }

    public int remaining(long now) {
        return readyAt == 0 ? pausedTicks : (int) Math.max(0L, Math.min(Integer.MAX_VALUE, readyAt - now));
    }

    public RecurrenceProgress pause(long now) {
        return new RecurrenceProgress(serial, refreshGranted, redeemed, 0L, Math.max(1, remaining(now)), slot, shopDrop);
    }

    public RecurrenceProgress withShopDrop(UUID entityId) {
        return new RecurrenceProgress(serial, refreshGranted, redeemed, readyAt, pausedTicks, slot,
                Optional.of(entityId));
    }

    public RecurrenceProgress reset() {
        return new RecurrenceProgress(serial, refreshGranted, redeemed, 0L, 0, -1, Optional.empty());
    }

    public RecurrenceProgress redeem() {
        return new RecurrenceProgress(Optional.empty(), true, true, 0L, 0, -1, Optional.empty());
    }
}
