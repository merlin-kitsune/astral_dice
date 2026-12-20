package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.party.TokenProtocol;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.merlinkitsune.astral_dice.party.TokenProtocol.Action.*;
import static com.merlinkitsune.astral_dice.client.party.TokenPanel.*;

/** Server snapshots are authoritative. Clicking a switch never modifies another member's preference. */
abstract class TokenScreenBase extends Screen {
    private final Screen previous;
    protected int x, y;
    protected Button active, passive, exchange, back;

    TokenScreenBase(Screen previous) {
        super(Component.translatable("token.astral_dice.title"));
        this.previous = previous;
    }

    protected abstract void send(TokenProtocol.Request request);

    private void action(TokenProtocol.Action on, TokenProtocol.Action off) {
        var view = current();
        if (view == null) return;
        var b = view.balance();
        boolean enabled = on == ACTIVE_ON ? b.active() : b.passive();
        send(new TokenProtocol.Request(enabled ? off : on, view.generation()));
    }

    private TokenProtocol.View current() {
        return minecraft.player == null ? null : TokenProtocol.visible(minecraft.player.getUUID());
    }

    @Override protected void init() {
        x = (width - PANEL) / 2;
        y = (height - 180) / 2;
        active = addWidget(Button.builder(Component.empty(), b -> action(ACTIVE_ON, ACTIVE_OFF))
                .bounds(x + 10, y + 89, 116, 20).build());
        passive = addWidget(Button.builder(Component.empty(), b -> action(PASSIVE_ON, PASSIVE_OFF))
                .bounds(x + 130, y + 89, 116, 20).build());
        exchange = addWidget(Button.builder(Component.empty(), b -> action(EXCHANGE, EXCHANGE))
                .bounds(x + 10, y + 147, 153, 20).build());
        back = addWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x + 167, y + 147, 79, 20).build());
        update();
    }

    protected TokenProtocol.View update() {
        var view = current();
        if (view == null) return null;
        var b = view.balance();
        active.setMessage(switchLabel(true, b.active()));
        passive.setMessage(switchLabel(false, b.passive()));
        long seconds = Math.max(0, b.exchangeUntil() - minecraft.player.level().getGameTime() + 19) / 20;
        int amount = coins(b);
        exchange.active = seconds == 0 && amount > 0;
        exchange.setMessage(Component.literal(seconds > 0 ? label("cooldown", seconds) :
                amount > 0 ? label("exchange", amount * 2, amount) : label("insufficient")));
        return view;
    }

    @Override public void tick() { if (current() == null) onClose(); }
    @Override public void onClose() { minecraft.setScreen(previous); }
    @Override public boolean isPauseScreen() { return false; }
}
