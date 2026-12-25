package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.screen.ListTargetSelectScreen;
import com.merlinkitsune.astral_dice.target.ListTargetEntry;
import net.minecraft.client.Minecraft;

import java.util.List;

/**
 * 列表目标选择器客户端入口（隔离双端网络消息类与客户端 Screen 类型）。
 */
public final class ListTargetClientHandler {

    private ListTargetClientHandler() {
    }

    public static void openOrUpdate(int token, String actionId, boolean teammatesOnly,
                                    boolean refresh, List<ListTargetEntry> entries) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ListTargetSelectScreen screen && screen.token() == token) {
            screen.updateCandidates(entries);
        } else if (!refresh) {
            mc.setScreen(new ListTargetSelectScreen(token, actionId, teammatesOnly, entries));
        }
    }

    public static void closeIfToken(int token) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ListTargetSelectScreen screen && screen.token() == token) {
            screen.markClosedByServer();
            mc.setScreen(null);
        }
    }
}
