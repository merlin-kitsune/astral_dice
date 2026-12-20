package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 按服务端时间刷新到期货架，与商店界面是否打开无关。
 * 货架周期结束后清除转账额度标记。已打开的商店同步新货架内容。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class CardShopCycleTicker {

    private static final Logger LOGGER = LoggerFactory.getLogger(CardShopCycleTicker.class);

    /**
     * 界面开着时复检「牌缺口」的节流间隔（tick）：10 tick = 0.5 秒。
     * <p>选 0.5 秒而不是每 tick：补差要对每个持菜单的玩家查一次 Curios（团队立牌）—— 0.5 秒足够「立即」，
     * 又不会每 tick 空转。真实换牌的时机与这个节流无关（换牌只在「沙漏归 0」那一刻，见 {@link #refreshIfDue}）。
     */
    public static final int TOPUP_CHECK_INTERVAL_TICKS = 10;

    private CardShopCycleTicker() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        // 平台差异：1.20.1 的 ServerTickEvent 分 START/END 两相，只在 END 相处理（对应 1.21.1 的 ServerTickEvent.Post）
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server == null) {
            return;
        }
        // 界面**开着**时也立即补差额牌 —— 与开店 / 大酬宾共用 CardShopMenu#topUpIfNeeded
        // （内部只有一种「缺口」判定，幂等）。队友在别处装备 / 卸下经商立牌、大酬宾窗口到来，
        // 界面开着时都能在 ≤0.5 秒内补上；卸下立牌 / 窗口过期不缩架（无缺口 ⇒ 不落盘、不动视图）。
        boolean checkTopUp = server.getTickCount() % TOPUP_CHECK_INTERVAL_TICKS == 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            refreshIfDue(player);
            if (checkTopUp && player.containerMenu instanceof CardShopMenu menu) {
                menu.topUpIfNeeded("tick");
            }
        }
    }

    /**
     * 若该玩家的本轮 60 秒周期已到点（附件终点 &gt; 0 且 gameTime 已越过），则**重抽货架 + 落盘 + 把
     * 周期归 0**（转账/兑换解锁、沙漏回到就绪态）；若此刻正开着商店界面，同步把菜单视图切到新货架。
     *
     * @return 本次是否发生了「到点换牌」
     */
    public static boolean refreshIfDue(ServerPlayer player) {
        long now = player.level().getGameTime();
        long end = ModAttachments.getShopTransferCooldownEnd(player);
        if (end <= 0L || now < end) {
            return false;
        }
        CardShopShelf shelf = CardShopShelf.roll(player);
        CardShopShelf.store(player, shelf);
        ModAttachments.setShopTransferCooldownEnd(player, 0L);
        ModAttachments.setShopTransferUsed(player, false);
        boolean menuOpen = false;
        if (player.containerMenu instanceof CardShopMenu menu) {
            menuOpen = true;
            menu.reloadShelf();
        }
        // 机器可读的实机证据（服务端日志与客户端同一份 logs/latest.log）：到点换牌的精确时刻与新货架。
        // menu=1/0 = 到点那一刻该玩家是否正开着商店界面 —— §1.3 要证「玩家不在店内时到点也刷」⇒ 必须能读到 menu=0。
        LOGGER.info("[astral_dice] CARD_SHOP_CYCLE: reroll player={} tick={} end={} menu={} shelf={} prices={}",
                player.getName().getString(), now, end, menuOpen ? 1 : 0, shelf.items(), shelf.prices());
        return true;
    }
}
