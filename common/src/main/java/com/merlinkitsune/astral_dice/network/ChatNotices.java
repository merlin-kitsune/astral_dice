package com.merlinkitsune.astral_dice.network;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 服务端左下角聊天栏通知（带统一前缀并进入消息历史）。 */
public final class ChatNotices {
    private static final String PREFIX_KEY = "party.astral_dice.notify.prefix";

    private ChatNotices() {}

    public static Component prefixed(String key, Object... args) {
        return Component.translatable(PREFIX_KEY)
                .withStyle(ChatFormatting.GOLD)
                .append(Component.literal(" "))
                .append(Component.translatable(key, args).withStyle(ChatFormatting.RESET));
    }

    public static void send(Player player, String key, Object... args) {
        if (player instanceof ServerPlayer recipient && recipient.connection != null) {
            recipient.sendSystemMessage(prefixed(key, args));
        }
    }

    public static void sendToOther(LivingEntity actor, LivingEntity target, String key, Object... args) {
        if (target instanceof ServerPlayer recipient && recipient.connection != null && target != actor) {
            recipient.sendSystemMessage(prefixed(key, args));
        }
    }
}
