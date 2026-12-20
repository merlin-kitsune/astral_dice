package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.party.PartyWire;
import com.merlinkitsune.astral_dice.party.TokenProtocol;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import static com.merlinkitsune.astral_dice.client.party.TokenPanel.*;

final class TokenScreen extends TokenScreenBase {
    TokenScreen(Screen previous) { super(previous); }

    @Override protected void send(TokenProtocol.Request request) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new PartyWire.TokenIntent(request));
    }

    @Override public void render(GuiGraphics gfx, int mx, int my, float dt) {
        super.render(gfx, mx, my, dt);
        var view = update();
        if (view == null) return;
        var b = view.balance();
        PartyDecor.window((px, py, w, h, u, v, sw, sh) ->
                PartyScreen.drawRegion(gfx, px, py, w, h, u, v, sw, sh), x, y, PANEL, 180, false);
        gfx.drawString(font, title.getString(), x + 12, y + 10, PartyDecor.TEXT, false);
        String amount = b.available() + " / " + b.capacity();
        gfx.drawString(font, amount, x + PANEL - 12 - font.width(amount), y + 10, PartyDecor.ACCENT, false);
        line(gfx, label("own", b.own() + b.ownFrozen(), b.takeHome()), 37, PartyDecor.TEXT);
        line(gfx, label("frozen", b.frozen(), b.pooled()), 52, PartyDecor.MUTED);
        line(gfx, label("settings"), 74, PartyDecor.GREEN);
        line(gfx, label("rate"), 117, PartyDecor.TEXT);
        line(gfx, label("limit"), 131, PartyDecor.MUTED);
        for (Button button : new Button[]{active, passive, exchange, back}) button.render(gfx, mx, my, dt);
    }

    private void line(GuiGraphics gfx, String text, int dy, int color) {
        gfx.drawString(font, font.plainSubstrByWidth(text, PANEL - 20), x + 11, y + dy, color, false);
    }
}
