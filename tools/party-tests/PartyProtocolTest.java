package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.astral_dice.client.party.PartyPanel;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.NbtOps;
import java.util.*;

import com.merlinkitsune.astral_dice.client.party.PartyDecor;
import com.merlinkitsune.starengine.party.PartyBook;
import com.merlinkitsune.starengine.party.PartyPersistence;
import static com.merlinkitsune.starengine.api.party.PartyApi.*;
import static com.merlinkitsune.starengine.api.party.PartyApi.Result.*;
import static com.merlinkitsune.astral_dice.party.PartyProtocol.*;

/** Exercises the same input rectangles, paged server views, buffers and NBT codec as the game. */
public final class PartyProtocolTest implements PartyPanel.Surface {
    private static UUID id(long n) { return new UUID(0L, n); }
    private static final UUID owner = id(1), friend = id(2), foe = id(3), guest = id(4);
    private final PartyBook book = new PartyBook();
    private final Set<UUID> online = new LinkedHashSet<>();
    private String input = "";
    private boolean closed;
    private PartyPanel panel;
    private Order sent;
    private int draws, activeTabs, idleTabs;
    private int sources = 7;
    private String tooltip;

    public static void main(String[] args) {
        new PartyProtocolTest().test();
    }

    private static void check(boolean value) {
        if (!value) throw new AssertionError();
    }

    private static Order roundTrip(Order order) {
        FriendlyByteBuf bytes = new FriendlyByteBuf(Unpooled.buffer());
        try {
            order.write(bytes);
            Order back = Order.read(bytes);
            check(!bytes.isReadable() && order.equals(back));
            return back;
        } finally {
            bytes.release();
        }
    }

    private static View roundTrip(View view) {
        FriendlyByteBuf bytes = new FriendlyByteBuf(Unpooled.buffer());
        try {
            view.write(bytes);
            View back = View.read(bytes);
            check(!bytes.isReadable() && view.equals(back));
            return back;
        } finally {
            bytes.release();
        }
    }

    private View view(UUID actor, Page page) {
        var t = book.of(actor);
        var audience = book.new Audience(online::contains);
        return roundTrip(new View(actor, book.id(actor), t == null ? "" : t.title(), t == null ? 0 : t.color(),
                t != null && t.leader().equals(actor), t == null ? 0 : t.members().size(),
                audience.onlineCount(actor), book.invites(actor, 2).size(), audience.allies(actor),
                audience.declared(actor), audience.temporary(actor), page));
    }

    private Page reply(UUID actor, Action action) {
        check(sent != null && sent.action() == action);
        var page = PartyPages.page(book, online, actor, sent, OK, action.importsRoster() ? 1 : 0, 2, sources);
        View fresh = view(actor, page);
        panel.update(fresh, fresh.page());
        sent = null;
        return page;
    }

    private void click(int x, int y) {
        panel.draw(x, y);
        check(panel.click(x, y));
    }

    private void test() {
        for (long i = 1; i <= 16; i++) {
            online.add(id(i));
            book.remember(id(i), String.format(Locale.ROOT, "Player%02d", i));
        }
        panel = new PartyPanel(this, view(owner, null), false);
        panel.open();
        reply(owner, Action.READ);
        entryPoints();
        check(panel.width() == 310 && panel.height() == 220);
        click(100, 132);
        click(55 + 26 * 5, 91);
        click(189, 144);
        check(sent.color() == 5);
        check(book.create(owner, sent.color()) == OK);
        var team = book.id(owner);
        check(reply(owner, Action.CREATE).rows().size() == 1);
        panel.draw(260, 106);
        check(!panel.click(260, 106)); // No inline import button on the manager.
        String oldName = book.team(team).title();
        click(42, 184);
        click(182, 141);
        check(sent.party().equals(team) && book.reroll(owner, sent.party()) == OK);
        reply(owner, Action.REROLL);
        check(!book.team(team).title().equals(oldName));
        click(103, 185);
        click(55 + 26 * 4, 91);
        click(189, 144);
        check(sent.color() == 4 && book.color(owner, team, sent.color()) == OK);
        reply(owner, Action.COLOR);
        imports();
        click(105, 37);
        Page first = reply(owner, Action.READ);
        check(first.total() == 15 && first.rows().size() == PAGE_SIZE);
        click(290, 63);
        check(reply(owner, Action.READ).index() == 1);
        input = "pLayer02";
        panel.enter();
        check(reply(owner, Action.READ).total() == 1);
        click(174, 89);
        check(sent.target().equals(friend) && book.invite(owner, sent.party(), sent.target(), 1) == OK);
        check(reply(owner, Action.INVITE).rows().get(0).has(INVITED));
        panel = new PartyPanel(this, view(friend, null), false);
        panel.open();
        check(reply(friend, Action.READ).tab() == Tab.INVITES);
        click(230, 89);
        check(sent.target().equals(team) && book.respond(friend, sent.target(), true, 2) == OK);
        check(reply(friend, Action.ACCEPT).rows().size() == 2);
        click(109, 40);
        reply(friend, Action.READ);
        panel.draw(220, 89);
        check(!panel.click(220, 89) && sent == null); // Non-leaders cannot set rivals.
        var denied = PartyPages.page(book, online, friend,
                new Order(Action.READ, team, null, 0, Tab.IMPORT, 0, ""), OK, 0, 2, 7);
        check(denied.tab() == Tab.TEAM && denied.availableSources() == 0);
        check(book.create(foe, 3) == OK);
        check(book.attacked(friend, guest));
        panel = new PartyPanel(this, view(owner, null), false);
        panel.open();
        reply(owner, Action.READ);
        click(104, 40);
        reply(owner, Action.READ);
        input = book.of(foe).title();
        panel.enter();
        check(reply(owner, Action.READ).total() == 1);
        click(277, 89);
        check(sent == null);
        tooltip = "WWWWWWWWWWWWWWWW";
        panel.draw(36, 90);
        check(tooltip == null && !panel.click(36, 90));
        panel.draw(277, 34);
        check(!panel.click(277, 34)); // Dialog also owns input while the tabs are dimmed.
        click(172, 145);
        check(sent.target().equals(book.id(foe)));
        check(book.mark(owner, team, sent.target(), true, true) == OK);
        check(reply(owner, Action.MARK_TEAM).rows().get(0).has(HOSTILE));
        check(view(foe, null).declared().equals(Set.of(owner, friend)));
        online.remove(owner);
        var withOfflineOwner = view(friend, null);
        check(withOfflineOwner.online() == 1 && withOfflineOwner.allies().contains(owner));
        check(view(foe, null).declared().contains(owner));
        PartyMirror.receive(withOfflineOwner);
        check(PartyMirror.id(owner).equals(team));
        PartyMirror.receive(view(foe, null));
        check(PartyMirror.hostile(foe, owner, false));
        online.add(owner);
        check(view(friend, null).temporary().equals(Set.of(guest)));
        PartyMirror.receive(view(friend, null));
        check(PartyMirror.hostile(friend, foe, false) && PartyMirror.hostile(guest, friend, true));
        check(!PartyMirror.hostile(friend, guest, false) && !PartyMirror.hostile(owner, guest, true));
        PartyMirror.receive(null);
        check(!PartyMirror.hostile(friend, foe, true));
        click(208, 38);
        check(reply(owner, Action.READ).rows().get(0).has(TEAM_MARKED));
        click(266, 84);
        check(sent == null && panel.back());
        click(37, 37);
        reply(owner, Action.READ);
        click(229, 106);
        click(201, 144);
        check(sent.target().equals(friend) && book.transfer(owner, team, sent.target()) == OK);
        reply(owner, Action.TRANSFER);
        click(295, 12);
        check(closed);
        check(book.invite(friend, team, guest, 2) == OK);
        var tag = PartyPersistence.CODEC.encodeStart(NbtOps.INSTANCE, book).result().orElseThrow();
        var loaded = PartyPersistence.CODEC.parse(NbtOps.INSTANCE, tag).result().orElseThrow();
        check(loaded.team(team).leader().equals(friend));
        check(loaded.hostile(foe, owner) && loaded.hostile(foe, friend) && !loaded.hostile(guest, friend));
        check(loaded.invited(team, guest, 20) && !loaded.invited(team, guest, PartyBook.INVITE_TICKS + 2));
        check(loaded.mark(owner, team, loaded.id(foe), true, false) == NOT_LEADER);
        check(loaded.mark(friend, team, loaded.id(foe), true, false) == OK);
        check(!loaded.hostile(owner, foe));
        for (var action : Action.values())
            roundTrip(new Order(action, team, guest, 7, Tab.TEAM, Integer.MAX_VALUE, "abc"));
        board();
        check(draws > 0 && activeTabs == draws && idleTabs > draws);
        System.out.println("PartyProtocol OK: NBT, all actions, two entries, 7 tabs, imports, paging, clicks, search, transfer. Frames " + draws);
    }

    private static void entryPoints() {
        for (int left : new int[]{72, 156, 392}) {
            for (boolean creative : List.of(false, true)) {
                var layout = PartyDecor.entries(left, 37, creative);
                for (int i = 0; i < 2; i++) {
                    check(layout.hit(layout.x(i), layout.y(i)) == i);
                    check(layout.hit(layout.x(i) + 21.99, layout.y(i) + 21.99) == i);
                    check(layout.hit(layout.x(i) + 22, layout.y(i) + 22) == -1);
                    if (creative) check(layout.x(i) + 22 <= left);
                    else check(layout.y(i) + 22 < 37 && layout.x(i) > left + 96 && layout.x(i) + 22 <= left + 176);
                }
                check(layout.x(0) == (creative ? left - 23 : left + 131));
                check(layout.y(0) == (creative ? 37 : 14));
                int[] logos = {0};
                layout.draw((x, y, w, h, tint) -> {
                    int slot = layout.hit(x, y);
                    check(slot >= 0 && layout.hit(x + w - 1, y + h - 1) == slot);
                }, (x, y, w, h, u, v, sw, sh) -> {
                    check(layout.hit(x, y) == 0 && layout.hit(x + w - 1, y + h - 1) == 0);
                    check(u == 4 && v == 193 && sw == 27 && sh == 21);
                    logos[0]++;
                }, 0, PartyDecor.color(0), true);
                check(logos[0] == 1);
            }
        }
    }

    private void imports() {
        sources = 5;
        click(257, 35);
        Page page = reply(owner, Action.READ);
        check(page.tab() == Tab.IMPORT && !page.available(Action.OPAC) && page.available(Action.VANILLA));
        panel.draw(224, 120);
        check(!panel.click(224, 120) && sent == null);
        sources = 7;
        click(257, 35);
        page = reply(owner, Action.READ);
        for (int i = 0; i < IMPORT_SOURCES.size(); i++) {
            Action source = IMPORT_SOURCES.get(i);
            check(page.available(source));
            click(229, 88 + i * 33);
            check(sent == null);
            click(175, 144);
            check(sent.action() == source && sent.target() == null && sent.party().equals(book.id(owner)));
            page = reply(owner, source);
        }
    }

    private void board() {
        for (int i = 5; i <= 10; i++) check(book.create(id(i), 3) == OK);
        online.remove(id(10)); // The directory includes parties without a single online player.
        panel = new PartyPanel(this, view(friend, null), true);
        panel.open();
        check(reply(friend, Action.READ).tab() == Tab.MEMBERS);
        check(panel.width() == PartyPanel.BOARD_WIDTH);
        panel.draw(220, 106);
        check(!panel.click(220, 106) && sent == null);
        click(173, 36);
        var page = reply(friend, Action.READ);
        check(page.tab() == Tab.DIRECTORY && page.total() == 8 && page.rows().size() == 5);
        check(page.rows().get(0).has(ALLY) && page.rows().get(0).members() == 2);
        click(218, 56);
        check(reply(friend, Action.READ).index() == 1);
        input = "Player10";
        panel.enter();
        var all = reply(friend, Action.READ);
        check(all.total() == 1 && all.rows().get(0).key().equals(book.id(id(10))));
        click(200, 12);
        check(reply(friend, Action.READ).tab() == Tab.TEAM && panel.width() == PartyPanel.WIDTH);
        click(279, 12);
        check(reply(friend, Action.READ).tab() == Tab.MEMBERS);
        panel = new PartyPanel(this, view(guest, null), true);
        check(panel.width() == 236 && panel.height() == 182);
        panel.open();
        check(reply(guest, Action.READ).tab() == Tab.DIRECTORY);
        click(48, 36);
        check(reply(guest, Action.READ).total() == 0);
        panel.draw(-1, -1);
    }

    @Override public void fill(int x, int y, int w, int h, int color) {
        check(w > 0 && h > 0 && x >= 0 && y >= 0 && x+w <= panel.width() && y+h <= panel.height());
    }
    @Override public void blit(int x, int y, int w, int h, int u, int v, int sw, int sh) {
        check(x >= 0 && y >= 0 && w > 0 && h > 0 && x + w <= panel.width() && y + h <= panel.height());
        check(u >= 0 && v >= 0 && sw > 0 && sh > 0);
        check(u + sw <= PartyDecor.SHEET_WIDTH && v + sh <= PartyDecor.SHEET_HEIGHT);
        // The baked sample tabs must never leak into the dynamic 2/4/5-tab layouts.
        check(v + sh <= 33 || v >= 51 || u + sw <= 5 || u >= 279);
        if (x == 0 && y == 0) draws++;
        if (u == 5 && v == 220) activeTabs++;
        if (u == 78 && v == 220) idleTabs++;
    }
    @Override public void text(String s, int x, int y, int w, int color, boolean centered) {
        check(s != null && x >= 0 && y >= 0 && x + w <= panel.width() && y + 8 <= panel.height());
    }
    @Override public String local(String key, Object... args) { return key; }
    @Override public void send(Order order) { sent = roundTrip(order); }
    @Override public void close() { closed = true; }
    @Override public void tip(String text) { tooltip = text; }
    @Override public void field(int x, int y, int width, String prompt) { check(x + width <= panel.width()); }
    @Override public String value() { return input; }
    @Override public void value(String s) { input = s; }
}
