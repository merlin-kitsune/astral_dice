package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.party.TokenLedger;
import com.merlinkitsune.astral_dice.party.TokenProtocol;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Shared pixel geometry and content for the survival and creative inventories. */
final class TokenPanel {
    static final int WIDTH = 76, HEIGHT = 24, PANEL = 256;
    private TokenPanel() {}

    record Bar(int x, int y, TokenProtocol.View view) {
        boolean hit(double mx, double my) {
            return mx >= x && mx < x + WIDTH && my >= y && my < y + HEIGHT;
        }

        List<String> lines() {
            TokenLedger.Balance b = view.balance();
            return List.of(label("total", b.available(), b.capacity()), label("frozen", b.frozen(), b.pooled()),
                    label("own", b.own() + b.ownFrozen(), b.takeHome()), label("click"));
        }
    }

    static PartyDecor.Entries entries(int left, int top, int screenWidth, boolean creative, boolean effects) {
        int right = left + (creative ? 195 : 176) + 2;
        int x = effects || right + 22 > screenWidth ? left - 24 : right;
        return new PartyDecor.Entries(Math.max(1, x), Math.max(1, top), true);
    }

    static String label(String key, Object... params) {
        return Component.translatable("token.astral_dice." + key, params).getString();
    }

    static Component switchLabel(boolean active, boolean on) {
        return Component.literal(label(active ? "active" : "passive", label(on ? "on" : "off")));
    }

    static int coins(TokenLedger.Balance balance) {
        return Math.min(TokenLedger.EXCHANGE_LIMIT, balance.own() / TokenLedger.EXCHANGE_RATE);
    }
}
