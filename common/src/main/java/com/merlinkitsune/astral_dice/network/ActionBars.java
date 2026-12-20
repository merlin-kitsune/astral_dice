package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.starengine.component.GameplayConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.function.ObjIntConsumer;

/** 服务端向指定玩家发包。客户端预检和界面提示只在本机显示。 */
public final class ActionBars {
    private static volatile ObjIntConsumer<Component> localDisplay;

    private ActionBars() {}

    public static void send(Player player, Component message) {
        if (player instanceof ServerPlayer recipient && recipient.connection != null) {
            ActionBarTransport.send(recipient, message, GameplayConstants.ACTIONBAR_DURATION_TICKS);
        }
    }

    public static void notice(Player player, String key, Object... args) {
        send(player, Component.translatable(key, args).withStyle(ChatFormatting.YELLOW));
    }

    public static void deny(Player player, String key, Object... args) {
        send(player, Component.translatable(key, args).withStyle(ChatFormatting.RED));
    }

    /** 由客户端注册 HUD 时注入，避免双端加载的物品类引用客户端渲染类。 */
    public static void bindClient(ObjIntConsumer<Component> display) {
        localDisplay = display;
    }

    public static void localNotice(String key, Object... args) {
        local(Component.translatable(key, args).withStyle(ChatFormatting.YELLOW));
    }

    public static void localDeny(String key, Object... args) {
        local(Component.translatable(key, args).withStyle(ChatFormatting.RED));
    }

    private static void local(Component message) {
        ObjIntConsumer<Component> display = localDisplay;
        if (display != null) display.accept(message, GameplayConstants.ACTIONBAR_DURATION_TICKS);
    }
}
