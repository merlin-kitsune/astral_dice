package com.merlinkitsune.astral_dice.client.party;

import java.util.*;

import static com.merlinkitsune.astral_dice.client.party.PartyDecor.*;
import static com.merlinkitsune.astral_dice.party.PartyProtocol.*;
import static com.merlinkitsune.starengine.api.party.PartyApi.*;

/** One layout for all loaders. Every rendered control registers its own exact hit box. */
public final class PartyPanel {
    public static final int WIDTH = 310, HEIGHT = 220, BOARD_WIDTH = 236, BOARD_HEIGHT = 182;
    private static final List<Tab> BOARD = List.of(Tab.MEMBERS, Tab.DIRECTORY);
    private static final List<Tab> TABS = List.of(Tab.TEAM, Tab.PLAYERS, Tab.INVITES, Tab.RIVALS);
    private static final List<Tab> LEADER_TABS = List.of(Tab.TEAM, Tab.PLAYERS, Tab.INVITES, Tab.RIVALS, Tab.IMPORT);

    public interface Pixels {
        void fill(int x, int y, int w, int h, int argb);
    }
    public interface Sprites {
        void blit(int x, int y, int w, int h, int u, int v, int sourceWidth, int sourceHeight);
    }
    public interface Surface extends Pixels, Sprites {
        void text(String text, int x, int y, int width, int color, boolean centered);
        String local(String key, Object... args);
        void send(Order order);
        void close();
        void field(int x, int y, int width, String prompt);
        String value();
        void value(String value);
        default void tip(String text) {}
    }
    private record Hit(int x, int y, int w, int h, Runnable click) {
        boolean contains(double mx, double my) { return mx >= x && mx < x+w && my >= y && my < y+h; }
    }

    private final Surface ui;
    private final List<Hit> hits = new ArrayList<>();
    private View view;
    private Page page;
    private Tab tab;
    private boolean quick;
    private int index, mouseX, mouseY, swatch;
    private String query = "";
    private Action confirm;
    private UUID target;
    private String targetName;
    private String notice = "";
    private int noticeColor, noticeTime, reload, waiting;

    public PartyPanel(Surface ui, View view, boolean quick) {
        this.ui = ui;
        this.view = view;
        this.quick = quick;
        this.tab = home();
        this.swatch = view.color();
    }

    private Tab home() {
        if (quick) return view.party() == null ? Tab.DIRECTORY : Tab.MEMBERS;
        return view.invites() > 0 && view.party() == null ? Tab.INVITES : Tab.TEAM;
    }

    public int width() { return quick ? BOARD_WIDTH : WIDTH; }
    public int height() { return quick ? BOARD_HEIGHT : HEIGHT; }
    public void open() { refresh(); }
    private void refresh() { send(Action.READ, null); }

    private void send(Action action, UUID ref) {
        if (waiting > 0 || quick && action != Action.READ) return;
        waiting = action == Action.READ ? 0 : 60;
        ui.send(new Order(action, view.party(), ref, swatch, tab, index, query));
        reload = 50;
    }

    private void select(Tab next) {
        tab = next;
        index = 0;
        page = null;
        noticeTime = 0;
        query = "";
        reset();
        refresh();
    }

    private void reset() {
        confirm = null;
        target = null;
        swatch = view.color();
        ui.value(query);
        hits.clear();
    }

    private void ask(Action action, UUID ref, String name) {
        confirm = action;
        target = ref;
        targetName = name;
        swatch = view.color();
        noticeTime = 0;
    }

    public boolean back() {
        if (confirm == null) return false;
        if (waiting == 0) reset();
        return true;
    }

    private void message(String key, int tint, Object... args) {
        notice = t(key, args);
        noticeColor = tint;
        noticeTime = 70;
    }

    public void update(View fresh, Page received) {
        if (fresh == null || !fresh.viewer().equals(view.viewer())) return;
        boolean switched = !Objects.equals(view.party(), fresh.party()) || view.leader() != fresh.leader();
        view = fresh;
        if (switched) {
            if (tab == Tab.IMPORT && !fresh.leader() || tab == Tab.MEMBERS && fresh.party() == null) {
                tab = home();
                query = "";
                index = 0;
            }
            reset();
            page = null;
            reload = 1;
        }
        if (received == null) return;
        if (received.action() == Action.READ) {
            if (waiting > 0 || received.tab() != tab || !received.filter().equals(query)) return;
        } else {
            // A delayed reply from a previous window must not turn a read-only board into a manager.
            if (waiting == 0 || quick) return;
            waiting = 0;
            query = received.filter();
            reset();
            if (received.result() == Result.OK) {
                if (received.affected() > 0) message("sent", GREEN, received.affected());
                else message("done." + key(received.action()), GREEN);
            } else {
                String reason = received.result() == Result.MISSING && received.action().importsRoster()
                        ? "no_import" : key(received.result());
                message("error." + reason, RED);
            }
        }
        page = received;
        index = received.index();
        tab = received.tab();
        hits.clear();
    }

    public void tick() {
        if (noticeTime > 0) noticeTime--;
        if (waiting > 0 && --waiting == 0) {
            message("error.timeout", RED);
            reset();
            refresh();
        }
        if (--reload <= 0 && waiting == 0 && confirm == null) refresh();
    }

    public boolean click(double x, double y) {
        if (waiting > 0) return true;
        for (Hit hit : hits) {
            if (hit.contains(x, y)) {
                hit.click.run();
                hits.clear();
                return true;
            }
        }
        return false;
    }

    public void enter() {
        if (waiting > 0 || confirm != null || tab == Tab.IMPORT || tab == Tab.TEAM && view.party() == null) return;
        query = ui.value().strip();
        index = 0;
        page = null;
        refresh();
    }

    private void shift(int step) {
        index += step;
        page = null;
        refresh();
    }

    private String t(String key, Object... args) { return ui.local(key, args); }
    private static String key(Enum<?> value) { return value.name().toLowerCase(Locale.ROOT); }
    private void label(String text, int x, int y, int w, int tint) { ui.text(text, x, y, w, tint, false); }
    private void center(String text, int x, int y, int w, int tint) { ui.text(text, x, y, w, tint, true); }

    private boolean hit(int x, int y, int w, int h, Runnable onClick) {
        if (onClick == null || waiting > 0) return false;
        Hit hit = new Hit(x, y, w, h, onClick);
        hits.add(hit);
        return hit.contains(mouseX, mouseY);
    }

    private void button(String text, int x, int y, int w, int h, int tint, Runnable onClick) {
        boolean hover = hit(x, y, w, h, onClick);
        raised(ui, x, y, w, h, hover ? HOVER : FACE);
        center(text, x + 2, y + (h - 10) / 2, w - 4, onClick == null ? MUTED : tint);
    }

    public void draw(int x, int y) {
        mouseX = confirm == null ? x : -1;
        mouseY = confirm == null ? y : -1;
        hits.clear();
        int w = width(), h = height();
        window(ui, 0, 0, w, h, true);
        String title = view.party() == null ? t("title") : t("title") + " · " + view.title();
        label(title, 29, 9, w - 74, TEXT);
        boolean hover = hit(w - 40, 5, 17, 17, () -> { quick = !quick; select(home()); });
        control(ui, w - 40, 5, hover, false, quick);
        if (hover) ui.tip(t(quick ? "manage" : "board"));
        hover = hit(w - 22, 5, 17, 17, ui::close);
        control(ui, w - 22, 5, hover, true, false);
        if (hover) ui.tip(t("close"));
        tabs();
        boolean welcome = tab == Tab.TEAM && view.party() == null;
        if (welcome) welcome();
        else if (tab == Tab.IMPORT) imports();
        else list();
        inset(ui, 5, h - 21, w - 10, 16, STATUS);
        String note = welcome ? "welcome_hint" : tab == Tab.PLAYERS && !view.leader() ? "members_only" : "hint." + key(tab);
        String status = t(note);
        if (quick && tab == Tab.MEMBERS && view.party() != null) status = t("online", view.online(), view.members());
        if (quick && tab == Tab.DIRECTORY && page != null) status = t("count", page.total());
        if (waiting > 0) status = t("waiting");
        else if (noticeTime > 0) status = notice;
        label(status, 10, h - 17, w - 20, noticeTime > 0 && waiting == 0 ? noticeColor : TEXT);
        if (confirm != null) {
            mouseX = x;
            mouseY = y;
            // Surface.text may have supplied a tooltip for a clipped name behind the modal.
            ui.tip(null);
            dialog();
        }
    }

    private void tabs() {
        List<Tab> tabs = quick ? BOARD : view.leader() ? LEADER_TABS : TABS;
        int span = width() - 12;
        for (int i = 0; i < tabs.size(); i++) {
            Tab next = tabs.get(i);
            int x = 6 + i * span / tabs.size();
            int w = 6 + (i + 1) * span / tabs.size() - x;
            boolean active = next == tab;
            boolean hover = hit(x, 26, w, 17, () -> select(next));
            tab(ui, x + 1, 26, w - 2, active, hover);
            String title = t("tab." + key(next));
            if (next == Tab.INVITES && view.invites() > 0) title += " " + view.invites();
            center(title, x + 1, 31, w - 2, INK);
        }
    }

    private void welcome() {
        stars(ui, 142, 59, 27, 21);
        center(t("welcome"), 12, 86, 286, ACCENT);
        center(t("welcome_note"), 12, 103, 286, TEXT);
        button(t("create"), 58, 126, 94, 22, ACCENT, () -> ask(Action.CREATE, null, ""));
        button(t("see_invites"), 157, 126, 94, 22, TEXT, () -> select(Tab.INVITES));
        center(t("import_note"), 12, 166, 286, MUTED);
    }

    private void imports() {
        if (!view.leader()) return;
        label(t("sources"), 14, 55, 282, ACCENT);
        ui.fill(12, 69, 286, 1, DIVIDER);
        int y = 71;
        for (Action source : IMPORT_SOURCES) {
            boolean enabled = page != null && page.available(source);
            String name = t("source." + key(source));
            if (source == Action.OPAC) ui.fill(12, y, 286, 33, STRIPE);
            listIcon(ui, 16, y + 9, enabled ? ACCENT : MUTED);
            label(name, 36, y + 5, 171, TEXT);
            label(t("scope." + key(source)), 36, y + 18, 171, MUTED);
            button(t(enabled ? "import_invite" : "unavailable"), 211, y + 6, 84, 20, ACCENT,
                    enabled ? () -> ask(source, null, name) : null);
            y += 33;
        }
        ui.fill(12, y, 286, 1, DIVIDER);
        label(t("consent"), 14, 180, 282, GREEN);
    }

    private void dialog() {
        hits.clear();
        ui.fill(2, 2, WIDTH - 5, HEIGHT - 5, 0x65000000);
        int x = 16, y = 53, w = WIDTH - 2 * x;
        window(ui, x, y, w, 114, false);
        label(t("confirm." + key(confirm)), x + 9, y + 10, w - 35, TEXT);
        int close = x + w - 22;
        control(ui, close, y + 5, hit(close, y + 5, 17, 17, this::reset), true, false);
        if (confirm == Action.CREATE || confirm == Action.COLOR) {
            for (int i = 0; i < 8; i++) {
                int at = i, sx = 52 + 26 * i;
                boolean over = hit(sx, y + 32, 23, 20, () -> swatch = at);
                if (i == swatch) inset(ui, sx, y + 32, 23, 20, color(i));
                else {
                    raised(ui, sx, y + 32, 23, 20, over ? HOVER : FACE);
                    ui.fill(sx + 3, y + 35, 16, 13, color(i));
                }
                if (i == swatch) {
                    ui.fill(sx + 6, y + 41, 2, 2, TEXT);
                    ui.fill(sx + 8, y + 43, 2, 2, TEXT);
                    for (int j = 0; j < 8; j++) ui.fill(sx + 10 + j, y + 43 - j, 2, 2, TEXT);
                }
            }
        } else {
            inset(ui, x + 13, y + 30, w - 26, 21, INPUT);
            center(targetName, x + 19, y + 37, w - 38, ACCENT);
        }
        center(t("detail." + key(confirm)), x + 8, y + 62, w - 16, TEXT);
        button(t("back"), 75, y + 82, 76, 21, TEXT, this::reset);
        button(t("yes"), 158, y + 82, 76, 21, ACCENT,
                confirm == Action.COLOR && swatch == view.color() ? null : () -> send(confirm, target));
    }

    private void list() {
        int w = width(), fieldWidth = w - 174;
        inset(ui, 10, 48, fieldWidth, 18, INPUT);
        String hint = switch (tab) {
            case TEAM, MEMBERS -> "search_member";
            case DIRECTORY, INVITES -> "search_party";
            default -> "search_hint";
        };
        if (confirm == null) ui.field(14, 53, fieldWidth - 8, t(hint));
        button(t("search"), 12 + fieldWidth, 48, 45, 18, TEXT, this::enter);
        int pages = page == null ? Math.max(index + 1, 1) : Math.max(1, (page.total() + PAGE_SIZE - 1) / PAGE_SIZE);
        button("<", w - 108, 48, 20, 18, TEXT, index > 0 ? () -> shift(-1) : null);
        center((index + 1) + " / " + pages, w - 87, 53, 56, TEXT);
        button(">", w - 30, 48, 20, 18, TEXT, index + 1 < pages ? () -> shift(1) : null);
        ui.fill(10, 69, w - 20, 14, COLUMNS);
        headings();
        if (page == null) center(t("loading"), 10, quick ? 113 : 124, w - 20, MUTED);
        else if (page.rows().isEmpty()) {
            center(t(query.isEmpty() ? "empty." + key(tab) : "no_match"), 10, quick ? 113 : 124, w - 20, MUTED);
        } else {
            int step = quick ? 14 : 18, i = 0;
            for (Row row : page.rows()) {
                int y = 83 + i * step;
                boolean hover = mouseX >= 10 && mouseX < w - 10 && mouseY >= y && mouseY < y + step;
                if (hover || i % 2 == 1) ui.fill(10, y, w - 20, step, hover ? 0xbb5d4965 : STRIPE);
                row(row, y, step);
                i++;
            }
        }
        if (quick) return;
        ui.fill(10, 174, w - 20, 1, DIVIDER);
        if (tab == Tab.TEAM) {
            if (view.leader()) {
                button(t("reroll"), 10, 177, 75, 17, ACCENT, () -> ask(Action.REROLL, null, view.title()));
                button(t("color"), 87, 177, 57, 17, TEXT, () -> ask(Action.COLOR, null, ""));
                button(t("disband"), 224, 177, 76, 17, RED, () -> ask(Action.DISBAND, null, view.title()));
            } else label(t("members_only"), 12, 182, 197, MUTED);
            button(t("leave"), view.leader() ? 160 : 238, 177, 62, 17, RED, () -> ask(Action.LEAVE, null, view.title()));
        } else label(t("note." + key(tab)), 12, 181, w - 24, MUTED);
    }

    private void headings() {
        switch (tab) {
            case TEAM, MEMBERS -> {
                label(t("head.player"), 19, 72, 100, TEXT);
                label(t("head.role"), 121, 72, 42, TEXT);
                label(t("head.presence"), 166, 72, 53, TEXT);
                if (!quick) center(t("online", view.online(), view.members()), 210, 72, 88, ACCENT);
            }
            case DIRECTORY -> {
                label(t("head.name"), 19, 72, 82, TEXT);
                label(t("leader"), 105, 72, 80, TEXT);
                center(t("head.size"), 184, 72, 41, TEXT);
            }
            case PLAYERS -> {
                label(t("head.player"), 19, 72, 80, TEXT);
                label(t("title"), 104, 72, 53, TEXT);
                center(t("head.actions"), 163, 72, 134, TEXT);
            }
            case INVITES -> {
                label(t("head.name"), 19, 72, 80, TEXT);
                label(t("leader"), 104, 72, 64, TEXT);
                center(t("head.time"), 172, 72, 41, TEXT);
                center(t("head.actions"), 215, 72, 82, TEXT);
            }
            case RIVALS -> {
                label(t("head.target"), 19, 72, 110, TEXT);
                label(t("head.relation"), 134, 72, 95, TEXT);
                if (view.leader()) center(t("head.actions"), 238, 72, 59, TEXT);
            }
            default -> throw new IllegalStateException("Not a roster tab");
        }
    }

    private static String clock(int seconds) { return (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + (seconds % 60); }

    private void row(Row row, int y, int h) {
        int status = row.has(ALLY) ? GREEN : row.has(HOSTILE) ? RED : TEXT;
        int baseline = y + (h - 8) / 2;
        if (row.party() != null) ui.fill(12, y + 3, 3, h - 6, color(row.color()));
        switch (row.kind()) {
            case DIRECTORY -> {
                label(row.name(), 19, baseline, 83, status);
                label(row.detail(), 105, baseline, 78, TEXT);
                center(Integer.toString(row.members()), 184, baseline, 41, ACCENT);
            }
            case MEMBER -> {
                label(row.name(), 19, baseline, 99, row.has(LEADER) ? ACCENT : TEXT);
                label(t(row.has(LEADER) ? "leader" : "member"), 121, baseline, 42, row.has(LEADER) ? ACCENT : MUTED);
                label(t(row.has(ONLINE) ? "here" : "away"), 166, baseline, 41, row.has(ONLINE) ? GREEN : MUTED);
                if (!quick && view.leader() && !row.has(LEADER)) {
                    button(t("promote"), 209, y + 1, 45, 16, ACCENT, () -> ask(Action.TRANSFER, row.key(), row.name()));
                    button(t("kick"), 256, y + 1, 42, 16, RED, () -> ask(Action.KICK, row.key(), row.name()));
                }
            }
            case PLAYER -> {
                label(row.name(), 19, baseline, 83, status);
                label(row.detail().isEmpty() ? t("solo") : row.detail(), 104, baseline, 55, MUTED);
                if (row.has(ALLY) || !view.leader()) {
                    String label = row.has(ALLY) ? "teammate" : row.has(FIXED) ? "fixed" : row.has(HOSTILE) ? "battle" : "neutral";
                    center(t(label), 163, baseline, 134, status);
                    return;
                }
                boolean canInvite = row.party() == null && !row.has(INVITED);
                button(t(row.has(INVITED) ? "pending" : "invite"), 161, y + 1, 43, 16, ACCENT,
                        canInvite ? () -> send(Action.INVITE, row.key()) : null);
                button(t(row.has(MARKED) ? "undo" : "enemy"), 206, y + 1, 45, 16, RED,
                        () -> ask(row.has(MARKED) ? Action.UNMARK_PLAYER : Action.MARK_PLAYER,
                                row.key(), row.party() == null ? row.name() : row.name() + " / " + row.detail()));
                button(t(row.has(TEAM_MARKED) ? "undo" : "team_enemy"), 253, y + 1, 45, 16, RED,
                        row.party() == null ? null : () -> ask(row.has(TEAM_MARKED) ? Action.UNMARK_TEAM : Action.MARK_TEAM,
                                row.party(), row.detail()));
            }
            case OFFER -> {
                label(row.name(), 19, baseline, 82, ACCENT);
                label(row.detail(), 104, baseline, 66, TEXT);
                center(clock(row.seconds()), 172, baseline, 41, MUTED);
                button(t("accept"), 215, y + 1, 41, 16, GREEN, () -> send(Action.ACCEPT, row.key()));
                button(t("decline"), 258, y + 1, 40, 16, RED, () -> send(Action.DECLINE, row.key()));
            }
            case PERSON, PARTY -> {
                label(row.name(), 19, baseline, 110, TEXT);
                boolean mine = row.has(MARKED) || row.has(TEAM_MARKED);
                String statusKey = row.has(ALLY) ? "paused" : mine
                        ? (row.kind() == Kind.PARTY ? "team_lock" : "player_lock")
                        : row.has(FIXED) ? "other_lock" : "battle";
                label(t(statusKey), 134, baseline, 100, row.has(ALLY) ? GREEN : RED);
                if (mine && view.leader()) button(t("undo"), 238, y + 1, 60, 16, TEXT,
                        () -> ask(row.kind() == Kind.PARTY ? Action.UNMARK_TEAM : Action.UNMARK_PLAYER, row.key(), row.name()));
            }
        }
    }
}
