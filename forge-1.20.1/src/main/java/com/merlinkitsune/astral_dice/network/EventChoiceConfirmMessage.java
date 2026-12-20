package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.event.EventChoicePage;
import com.merlinkitsune.astral_dice.event.EventChoiceManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 大侦探立牌主动技能：<b>确认所选事件或请求刷新</b>（C2S，1.20.1 线）。
 *
 * <p>与 1.21.1 的 {@code EventChoiceConfirmPayload} 同语义。服务端权威：token 与候选页状态必须和当前会话一致，
 * 且会话尚未进入结算（见 {@link EventChoiceManager#confirm}）；重复包被丢弃。
 */
public final class EventChoiceConfirmMessage {
    private final int token;
    private final int optionIndex;
    private final EventChoicePage page;

    public EventChoiceConfirmMessage(int token, int optionIndex, EventChoicePage page) {
        this.token = token;
        this.optionIndex = optionIndex;
        this.page = page;
    }

    public static void encode(EventChoiceConfirmMessage msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.token);
        buf.writeVarInt(msg.optionIndex);
        buf.writeEnum(msg.page);
    }

    public static EventChoiceConfirmMessage decode(FriendlyByteBuf buf) {
        return new EventChoiceConfirmMessage(buf.readVarInt(), buf.readVarInt(), buf.readEnum(EventChoicePage.class));
    }

    public static void handle(EventChoiceConfirmMessage msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                EventChoiceManager.confirm(player, msg.token, msg.optionIndex, msg.page);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
