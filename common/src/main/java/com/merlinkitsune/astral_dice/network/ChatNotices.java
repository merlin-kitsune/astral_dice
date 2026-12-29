package com.merlinkitsune.astral_dice.network;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

/** 服务端左下角聊天栏通知（带统一前缀并进入消息历史）。 */
public final class ChatNotices {
    private static final String PREFIX_KEY = "party.astral_dice.notify.prefix";
    private static final Set<String> SKILL_OR_CARD_NOTICE_KEYS = Set.of(
            "msg.astral_dice.effect_card_received",
            "msg.astral_dice.you_have_i_have_received",
            "msg.astral_dice.al_received",
            "msg.astral_dice.dorothy_socialite_received",
            "msg.astral_dice.dorothy_teleport_received",
            "msg.astral_dice.ema_battle_gift_received",
            "msg.astral_dice.ema_swift_gift_received",
            "msg.astral_dice.jill_received_swift",
            "msg.astral_dice.jill_received_coins",
            "msg.astral_dice.kangel_ally_received",
            "msg.astral_dice.lulu_healing_slime_received",
            "msg.astral_dice.mamushi_cards_received",
            "msg.astral_dice.deepseek_order_received",
            "msg.astral_dice.deepseek_meal_received",
            "msg.astral_dice.claude_permit_received",
            "msg.astral_dice.ren_privilege_received",
            "msg.astral_dice.teru_descent_received",
            "msg.astral_dice.zhao_blessing_received"
    );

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
        if (actor != null && target != null && target != actor && key != null
                && SKILL_OR_CARD_NOTICE_KEYS.contains(key)) {
            com.merlinkitsune.astral_dice.item.sign.AllyActionBus.fire(actor, target);
        }
        if (target instanceof ServerPlayer recipient && recipient.connection != null && target != actor) {
            recipient.sendSystemMessage(prefixed(key, args));
        }
    }
}
