package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.party.PartyMirror;
import com.merlinkitsune.astral_dice.party.TokenProtocol;
import com.merlinkitsune.astral_dice.client.gui.StarCoinWalletButtons;
import com.merlinkitsune.astral_dice.economy.StarCoinCurrency;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class PartyTab {
    private PartyTab() {}

    private static PartyDecor.Entries bounds(Screen screen) {
        if (!(screen instanceof InventoryScreen) && !(screen instanceof CreativeModeInventoryScreen)) return null;
        var container = (AbstractContainerScreen<?>) screen;
        var client = Minecraft.getInstance();
        var view = PartyMirror.view();
        if (client.player == null || view == null || !view.viewer().equals(client.player.getUUID())) return null;
        int left = container.getLeftPos();
        int top = container.getTopPos();
        boolean creative = screen instanceof CreativeModeInventoryScreen;
        if (bar(screen) != null && StarCoinCurrency.isWalletEnabled()) {
            return TokenPanel.entries(left, top, screen.width, creative,
                    client.player.getActiveEffects().stream().anyMatch(effect -> effect.showIcon()));
        }
        return PartyDecor.entries(left, top, creative);
    }

    @SubscribeEvent
    public static void draw(ScreenEvent.Render.Foreground event) {
        PartyDecor.Entries b = bounds(event.getScreen());
        if (b == null) return;
        var view = PartyMirror.view();
        GuiGraphicsExtractor gfx = event.getGuiGraphics();
        var tokens = bar(event.getScreen());
        if (tokens != null) drawBar(gfx, tokens, event.getMouseX(), event.getMouseY(), event.getScreen());
        int hover = b.hit(event.getMouseX(), event.getMouseY());
        b.draw((x, y, w, h, color) -> gfx.fill(x, y, x + w, y + h, color),
                (x, y, w, h, u, v, sw, sh) -> PartyScreen.drawRegion(gfx, x, y, w, h, u, v, sw, sh),
                hover, PartyDecor.color(view.color()), view.invites() > 0);
        if (hover >= 0) {
            int x = b.x(hover), y = b.y(hover);
            var font = Minecraft.getInstance().font;
            String label = Component.translatable(hover == 0 ? "party.astral_dice.title" : "party.astral_dice.board").getString();
            if (view.party() != null) label += " · " + view.title() + "  " + view.online() + "/" + view.members();
            if (hover == 0 && view.invites() > 0) label += "  +" + view.invites();
            label = font.plainSubstrByWidth(label, Math.max(1, event.getScreen().width - 10));
            int w = font.width(label);
            int px = Math.max(4, Math.min(event.getScreen().width - w - 5, x + 11 - w / 2));
            int py = y >= 18 ? y - 14 : y + 26;
            gfx.fill(px - 4, py - 4, px + w + 4, py + 12, PartyDecor.INK);
            gfx.fill(px - 3, py - 3, px + w + 3, py + 11, PartyDecor.STATUS);
            gfx.fill(px - 3, py + 10, px + w + 3, py + 11, PartyDecor.PINK);
            gfx.text(font, label, px, py, PartyDecor.TEXT, false);
        }
    }

    @SubscribeEvent
    public static void click(ScreenEvent.MouseButtonPressed.Pre event) {
        PartyDecor.Entries b = bounds(event.getScreen());
        if (b == null || event.getButton() != 0) return;
        var tokens = bar(event.getScreen());
        if (tokens != null && tokens.hit(event.getMouseX(), event.getMouseY())) {
            event.setCanceled(true);
            if (((AbstractContainerScreen<?>) event.getScreen()).getMenu().getCarried().isEmpty())
                Minecraft.getInstance().setScreen(new TokenScreen(event.getScreen()));
            return;
        }
        int entry = b.hit(event.getMouseX(), event.getMouseY());
        if (entry < 0) return;
        event.setCanceled(true);
        if (!((AbstractContainerScreen<?>) event.getScreen()).getMenu().getCarried().isEmpty()) return;
        Minecraft.getInstance().setScreen(new PartyScreen(event.getScreen(), PartyMirror.view(), entry == 1));
    }

    @SubscribeEvent public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        TokenProtocol.receive(null);
        com.merlinkitsune.astral_dice.party.AiSignals.reset();
        PartyMirror.receive(null);
    }

    private static final Identifier BAR = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/star_coin_wallet_bar.png");
    private static final Identifier ICON = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/token.png");

    private static TokenPanel.Bar bar(Screen screen) {
        var player = Minecraft.getInstance().player;
        if (player == null || !(screen instanceof AbstractContainerScreen<?> container)) return null;
        var view = TokenProtocol.visible(player.getUUID());
        if (view == null || screen instanceof CreativeModeInventoryScreen tab && !tab.isInventoryOpen()) return null;
        int left = container.getLeftPos() + StarCoinWalletButtons.walletOffsetX();
        int top = container.getTopPos() + StarCoinWalletButtons.walletOffsetY();
        int x = left + (StarCoinCurrency.isWalletEnabled() ? 100 : 0);
        int y = top - (screen instanceof CreativeModeInventoryScreen ? 76 : 26);
        return new TokenPanel.Bar(Math.max(0, Math.min(x, screen.width - 76)), Math.max(0, y), view);
    }

    private static void drawBar(GuiGraphicsExtractor gfx, TokenPanel.Bar bar, int mx, int my, Screen screen) {
        int x = bar.x(), y = bar.y();
        var font = Minecraft.getInstance().font;
        String amount = Integer.toString(bar.view().balance().available());
        gfx.blit(RenderPipelines.GUI_TEXTURED, BAR, x, y, 0f, 0f, 38, 24, 96, 24);
        gfx.blit(RenderPipelines.GUI_TEXTURED, BAR, x + 38, y, 58f, 0f, 38, 24, 96, 24);
        gfx.blit(RenderPipelines.GUI_TEXTURED, ICON, x + 3, y + 3, 0f, 0f, 18, 18, 64, 64, 64, 64);
        gfx.text(font, amount, x + 70 - font.width(amount), y + 8, PartyDecor.TEXT, false);
        if (!bar.hit(mx, my)) return;
        var lines = bar.lines();
        int w = lines.stream().mapToInt(font::width).max().orElse(80);
        int px = Math.max(4, Math.min(x, screen.width - w - 6));
        int py = y >= 58 ? y - 53 : y + 30;
        gfx.fill(px - 4, py - 4, px + w + 4, py + 48, PartyDecor.INK);
        gfx.fill(px - 3, py - 3, px + w + 3, py + 47, PartyDecor.STATUS);
        for (int i = 0; i < lines.size(); i++)
            gfx.text(font, lines.get(i), px, py + i * 12, i == 0 ? PartyDecor.ACCENT :
                    i == 3 ? PartyDecor.GREEN : PartyDecor.TEXT, false);
    }
}
