package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.target.ListTargetEntry;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** One layout for the three GUI backends. Coordinates (including scissor rectangles) are absolute GUI pixels. */
final class ListTargetPanel {
    static final int WIDTH = 160, ROW = 24, TOP = 43, FOOTER = 31, BUTTON = 72;
    static final int HANDLE = 17, SEARCH_WIDTH = WIDTH - 53;
    private static final int GOLD = 0xFFFAC327, WHITE = 0xFFFFFFFF, BLACK = 0xFF090706;
    private static final String PREFIX = "gui.astral_dice.list_target.";

    enum Sprite {
        BACKGROUND("shop_transfer_bg", 107, 183),
        GLASS("shop_transfer_search", 99, 14),
        REFRESH("chipshop_refresh", 24, 24),
        REFRESH_OVER("chipshop_refresh_push", 24, 24),
        RAIL("shop_transfer_slide_rail", 6, 154),
        HANDLE("shop_transfer_slide_button", 12, 17),
        SELECT("target_list_select", 10, 8),
        HEART("target_stat_health", 7, 7),
        BACK("shop_transfer_button_back", 16, 16),
        CHECK("target_button", 32, 22),
        // The 16px Wine Fox icon is supplied by TLM. No copied asset or class dependency.
        MAID("touhou_little_maid", "tlm_custom_pack/touhou_little_maid-1.0.0/assets/geckolib/textures/maid_icon.png", 16, 16);

        final String namespace, path;
        final int w, h;

        Sprite(String name, int w, int h) {
            this("astral_dice", "textures/gui/shop/" + name + ".png", w, h);
        }

        Sprite(String namespace, String path, int w, int h) {
            this.namespace = namespace;
            this.path = path;
            this.w = w;
            this.h = h;
        }
    }

    interface Canvas {
        void fill(int x, int y, int w, int h, int color);
        void blit(Sprite sprite, int x, int y, int w, int h, int u, int v, int sw, int sh);
        void face(UUID player, int x, int y);
        int width(String text);
        void text(String text, int x, int y, int color);
        void clip(int x, int y, int w, int h);
        void unclip();

        default void icon(Sprite sprite, int x, int y) {
            blit(sprite, x, y, sprite.w, sprite.h, 0, 0, sprite.w, sprite.h);
        }

        default void frame(int x, int y, int w, int h, int color) {
            fill(x, y, w, 1, color);
            fill(x, y + h - 1, w, 1, color);
            fill(x, y + 1, 1, h - 2, color);
            fill(x + w - 1, y + 1, 1, h - 2, color);
        }
    }

    enum Click { NONE, BACK, CONFIRM, REFRESH, SEARCH }
    private record Row(ListTargetEntry entry, String label) {}
    private final boolean teamOnly;
    private final List<Row> rows = new ArrayList<>();
    private final List<Row> filtered = new ArrayList<>();
    private String query = "";
    private int x, y, visible, scroll, ticks;
    private double grab = -1;
    private UUID selected, lastClick;
    private long lastMillis;

    ListTargetPanel(boolean teamOnly) {
        this.teamOnly = teamOnly;
    }

    void update(List<ListTargetEntry> entries, int width, int height) {
        rows.clear();
        var counts = new HashMap<String, Integer>();
        var names = new HashMap<List<String>, Integer>();
        for (var e : entries) if (e.maid()) {
            counts.merge(e.name(), 1, Integer::sum);
            names.merge(List.of(e.name(), e.detail()), 1, Integer::sum);
        }
        for (var e : entries) {
            String name = e.name();
            if (e.maid()) {
                name = Component.translatable(PREFIX + "maid", name).getString();
                if (counts.get(e.name()) > 1) {
                    // Stable even if another maid is unloaded or filtered out.
                    if (e.detail().isBlank() || names.get(List.of(e.name(), e.detail())) > 1)
                        name += " #" + e.id().toString().substring(0, 6);
                    else name += " · " + e.detail();
                }
            }
            rows.add(new Row(e, name));
        }
        int fit = Math.max(1, (height - TOP - FOOTER - 6) / ROW);
        visible = Math.min(Math.min(8, fit), Math.max(3, entries.size()));
        x = (width - WIDTH) / 2;
        y = (height - TOP - FOOTER - visible * ROW) / 2;
        filter(query);
    }

    void filter(String value) {
        String next = value.trim().toLowerCase(Locale.ROOT);
        if (!query.equals(next)) scroll = 0;
        query = next;
        filtered.clear();
        for (Row row : rows)
            if (row.label.toLowerCase(Locale.ROOT).contains(query)
                    || row.entry.detail().toLowerCase(Locale.ROOT).contains(query)) filtered.add(row);
        grab = -1;
        scrollTo(scroll);
    }

    int searchX() { return x + 23; }
    int searchY() { return y + 28; }
    UUID selected() { return selected; }
    void tick() { ticks++; }
    private int bottom() { return y + TOP + visible * ROW; }
    private int railX() { return x + WIDTH - 17; }
    private int railY() { return y + TOP + 1; }
    private int travel() { return visible * ROW - 2 - HANDLE; }
    private int limit() { return Math.max(0, filtered.size() - visible); }
    private int thumbY() { return railY() + Math.round((float) scroll * travel() / Math.max(1, limit())); }
    private int rowWidth() { return WIDTH - (limit() > 0 ? 24 : 10); }

    private void scrollTo(int pos) {
        scroll = Math.max(0, Math.min(limit(), pos));
        ticks = 0;
        lastClick = null;
        for (int i = scroll; i < Math.min(filtered.size(), scroll + visible); i++)
            if (filtered.get(i).entry.id().equals(selected)) return;
        selected = null;
    }

    void wheel(double amount) {
        if (amount != 0) scrollTo(scroll + (amount > 0 ? -1 : 1));
    }

    boolean drag(double mouseY) {
        if (grab < 0) return false;
        scrollTo((int) Math.round((mouseY - grab - railY()) * limit() / travel()));
        return true;
    }

    boolean release() {
        boolean dragging = grab >= 0;
        grab = -1;
        return dragging;
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private Click control(double mx, double my) {
        if (hit(mx, my, x + 6, bottom() + 5, BUTTON, 21)) return Click.BACK;
        if (hit(mx, my, x + WIDTH - 6 - BUTTON, bottom() + 5, BUTTON, 21)) return Click.CONFIRM;
        if (hit(mx, my, x + WIDTH - 25, y + 22, 19, 19)) return Click.REFRESH;
        if (hit(mx, my, x + 6, y + 22, WIDTH - 34, 19)) return Click.SEARCH;
        return Click.NONE;
    }

    Click click(double mx, double my, long now) {
        grab = -1;
        if (hit(mx, my, x + 5, y + TOP, rowWidth(), ROW * visible)) {
            int i = scroll + (int) ((my - y - TOP) / ROW);
            if (i < filtered.size()) {
                selected = filtered.get(i).entry.id();
                boolean twice = selected.equals(lastClick) && now - lastMillis <= 500L;
                lastClick = twice ? null : selected;
                lastMillis = now;
                return twice ? Click.CONFIRM : Click.NONE;
            }
        }
        lastClick = null;
        if (limit() > 0 && hit(mx, my, railX(), railY(), 12, travel() + HANDLE)) {
            double offset = my - thumbY();
            if (offset >= 0 && offset < HANDLE) grab = offset;
            else scrollTo(scroll + (offset < 0 ? -visible : visible));
        }
        return control(mx, my);
    }

    private static String label(String key) {
        return Component.translatable(PREFIX + key).getString();
    }

    Component draw(Canvas g, int mx, int my, boolean hint, boolean pending, UUID self) {
        int h = TOP + ROW * visible + FOOTER;
        g.fill(x, y, WIDTH, h, BLACK);
        g.frame(x + 1, y + 1, WIDTH - 2, h - 2, GOLD);
        g.fill(x + 3, y + 3, WIDTH - 6, 16, 0xFF19191A);
        String title = label("title");
        g.text(title, x + (WIDTH - g.width(title)) / 2, y + 7, WHITE);
        g.fill(x + 3, y + 19, WIDTH - 6, 1, GOLD);
        int body = bottom() - y - 21;
        g.blit(Sprite.BACKGROUND, x + 3, y + 21, WIDTH - 6, body, 4, 4, 99, body * 99 / (WIDTH - 6));
        Click hover = control(mx, my);
        g.fill(x + 6, y + 22, WIDTH - 34, 19, 0xFF101010);
        g.frame(x + 7, y + 23, WIDTH - 36, 17, hover == Click.SEARCH ? WHITE : 0xFF686868);
        g.blit(Sprite.GLASS, x + 11, y + 27, 10, 10, 87, 2, 10, 10);
        if (hint) g.text(label("search_hint"), searchX(), searchY(), 0xFFB8B8B8);
        g.blit(hover == Click.REFRESH ? Sprite.REFRESH_OVER : Sprite.REFRESH,
                x + WIDTH - 25, y + 22, 19, 19, 0, 0, 24, 24);

        if (filtered.isEmpty()) {
            String empty = label(!rows.isEmpty() ? "no_match" : teamOnly ? "empty_teammate" : "empty");
            g.text(empty, x + (WIDTH - g.width(empty)) / 2, y + TOP + (visible * ROW - 8) / 2, 0xFFBBBBBB);
        }
        Component tooltip = null;
        for (int i = 0; i < visible && i + scroll < filtered.size(); i++) {
            int top = y + TOP + i * ROW;
            boolean over = hit(mx, my, x + 5, top, rowWidth(), ROW);
            Row row = filtered.get(i + scroll);
            boolean clipped = drawRow(g, row, top, over, self);
            if (over && row.entry.maid() && !row.entry.detail().isBlank()) {
                String detail = row.entry.detail();
                tooltip = Component.literal(row.label.contains(" · " + detail) ? row.label : row.label + " · " + detail);
            } else if (over && clipped) {
                tooltip = Component.literal(row.label);
            }
        }
        if (limit() > 0) {
            g.blit(Sprite.RAIL, railX() + 3, railY(), 6, travel() + HANDLE, 0, 0, 6, 154);
            g.icon(Sprite.HANDLE, railX(), thumbY());
        }
        g.fill(x + 3, bottom() + 1, WIDTH - 6, 1, GOLD);
        button(g, x + 6, false, hover == Click.BACK);
        button(g, x + WIDTH - 6 - BUTTON, true, hover == Click.CONFIRM);
        if (pending) g.fill(x + WIDTH - 6 - BUTTON, bottom() + 5, BUTTON, 21, 0x88000000);
        if (hover == Click.REFRESH) return Component.translatable(PREFIX + "refresh");
        if (hover == Click.CONFIRM && selected == null) return Component.translatable(PREFIX + "select_hint");
        return tooltip;
    }

    private boolean drawRow(Canvas g, Row row, int top, boolean over, UUID self) {
        ListTargetEntry e = row.entry;
        boolean active = e.id().equals(selected);
        int right = x + 5 + rowWidth();
        if (active || over) g.fill(x + 5, top, rowWidth(), ROW, active ? 0x55AB285B : 0x33FFFFFF);
        if (active) {
            g.frame(x + 5, top, rowWidth(), ROW, 0xFFFF759D);
            g.icon(Sprite.SELECT, right - 14, top + 8);
        }
        int left = x + (e.maid() ? 16 : 10);
        g.fill(left - 1, top + 3, 18, 18, BLACK);
        if (e.maid()) g.icon(Sprite.MAID, left, top + 4);
        else g.face(e.id(), left, top + 4);
        int start = left + 21;
        int color = e.id().equals(self) ? 0xFFFF75C8 : e.teammate() ? 0xFFFFFF55 : WHITE;
        int width = right - start - (active ? 17 : 4);
        int overflow = g.width(row.label) - width;
        if (overflow > 0) g.clip(start, top, width, 12);
        g.text(row.label, start - offset(overflow), top + 3, color);
        if (overflow > 0) g.unclip();
        g.icon(Sprite.HEART, start, top + 14);
        String health = e.health() + "/" + e.maxHealth();
        int space = width - 10;
        int extra = g.width(health) - space;
        if (extra > 0) g.clip(start + 10, top + 12, space, 12);
        g.text(health, start + 10 - offset(extra), top + 13, WHITE);
        if (extra > 0) g.unclip();
        return overflow > 0;
    }

    private int offset(int overflow) {
        if (overflow <= 0) return 0;
        int step = (ticks / 2) % (2 * overflow + 20);
        return Math.min(overflow, Math.max(0, Math.min(step - 10, 2 * overflow + 20 - step)));
    }

    private void button(Canvas g, int left, boolean confirm, boolean over) {
        int top = bottom() + 5;
        g.fill(left, top, BUTTON, 21, BLACK);
        g.frame(left, top, BUTTON, 21, over ? WHITE : GOLD);
        g.fill(left + 2, top + 2, BUTTON - 4, 17, confirm ? 0xFFFF1796 : 0xFF101010);
        g.fill(left + 2, top + 2, BUTTON - 4, 1, confirm ? 0xFFFF76C6 : 0xFF606060);
        g.fill(left + 2, top + 18, BUTTON - 4, 1, confirm ? 0xFF94087B : 0xFF252525);
        String title = label(confirm ? "ok" : "return");
        int icon = left + (BUTTON - g.width(title) - 20) / 2;
        if (confirm) g.blit(Sprite.CHECK, icon, top + 4, 16, 12, 8, 4, 16, 12);
        else {
            g.blit(Sprite.BACK, icon + 2, top + 5, 12, 11, 2, 3, 12, 11);
            g.fill(left + 2, top + 3, BUTTON - 4, 15, 0x2CFFFFFF);
        }
        g.text(title, icon + 20, top + 6, WHITE);
        if (over) g.fill(left + 2, top + 2, BUTTON - 4, 17, 0x28FFFFFF);
    }
}
