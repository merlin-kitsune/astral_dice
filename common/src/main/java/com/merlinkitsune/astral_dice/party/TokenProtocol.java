package com.merlinkitsune.astral_dice.party;

import net.minecraft.network.FriendlyByteBuf;
import java.util.UUID;

/** The client can request a preference change or an exchange, never send amounts or a payer. */
public final class TokenProtocol {
    private TokenProtocol() {}

    public enum Action { ACTIVE_ON, ACTIVE_OFF, PASSIVE_ON, PASSIVE_OFF, EXCHANGE }

    public record Request(Action action, long generation) {
        public void write(FriendlyByteBuf buf) {
            buf.writeEnum(action);
            buf.writeVarLong(generation);
        }
        public static Request read(FriendlyByteBuf buf) {
            return new Request(buf.readEnum(Action.class), buf.readVarLong());
        }
    }

    public record View(UUID player, long generation, boolean visible, TokenLedger.Balance balance) {
        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(player);
            buf.writeVarLong(generation);
            buf.writeBoolean(visible);
            buf.writeVarInt(balance.available());
            buf.writeVarInt(balance.frozen());
            buf.writeVarInt(balance.capacity());
            buf.writeVarInt(balance.own());
            buf.writeVarInt(balance.ownFrozen());
            buf.writeVarInt(balance.pooled());
            buf.writeVarLong(balance.exchangeUntil());
            buf.writeBoolean(balance.active());
            buf.writeBoolean(balance.passive());
        }
        public static View read(FriendlyByteBuf buf) {
            return new View(buf.readUUID(), buf.readVarLong(), buf.readBoolean(),
                    new TokenLedger.Balance(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                            buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarLong(),
                            buf.readBoolean(), buf.readBoolean()));
        }
    }

    private static volatile View client;
    public static void receive(View view) { client = view; }
    public static View visible(UUID viewer) {
        View view = client;
        return view != null && view.visible && view.player.equals(viewer) ? view : null;
    }
}
