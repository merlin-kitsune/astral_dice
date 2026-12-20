package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.network.ActionBars;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** 立牌的普通提示为黄色，拒绝提示为红色，显示时长由 ActionBars 统一读取。 */
public final class SignActionBar {
    private SignActionBar() {
    }

    /** 默认色(常规/成功类提示):黄 */
    public static final ChatFormatting DEFAULT_COLOR = ChatFormatting.YELLOW;

    /** 拒绝/阻止类提示色:红 */
    public static final ChatFormatting DENY_COLOR = ChatFormatting.RED;

    /** 立牌主动技能反馈统一发送入口(黄色;供立牌类注册的 SignActiveTriggeredEvent 处理器与 handleUse 调用) */
    public static void sendSignActionBar(Player player, String langKey, Object... args) {
        ActionBars.notice(player, langKey, args);
    }

    /**
     * 发一条 actionbar 提示（**显式颜色**）。
     *
     * <p>**拒绝 / 阻止类**提示必须为**红色**。若文案自带 {@code §e…§7}，收尾的
     * {@code §7} 会把后半句重置成灰色 ⇒ 出现「前半黄、后半灰」的**断层**（实测：机械师立牌「手牌不足」提示）。
     * ⇒ 带色版本 + 文案**不带任何 {@code §} 码**，整条由外层颜色统一控制。
     */
    public static void sendSignActionBarColored(Player player, ChatFormatting color, String langKey, Object... args) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        Component msg = Component.translatable(langKey, args).withStyle(color);
        ActionBars.send(serverPlayer, msg);
    }

    /**
     * 服务端发送立牌技能反馈(actionbar 提示,带立牌名称前缀;统一由服务端判定成功/拒绝,避免客户端推测混淆)。
     */
    public static void notifyActionBar(Player player, String langKey, Component signName, ChatFormatting color) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        Component msg = Component.translatable(langKey, signName).withStyle(color);
        ActionBars.send(serverPlayer, msg);
    }
}
