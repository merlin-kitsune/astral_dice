package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.client.party.PartyPanel.Pixels;
import com.merlinkitsune.astral_dice.client.party.PartyPanel.Sprites;
import com.merlinkitsune.astral_dice.client.party.PartyPanel.Surface;

/** Coordinates are in the original team_bg.png, including its transparent margins. */
public final class PartyDecor {
    static final String TEXTURE = "textures/gui/team_bg.png";
    public static final int SHEET_WIDTH = 307, SHEET_HEIGHT = 257;
    static final int TEXT = 0xfffaf6fc, ACCENT = 0xff84ddff, MUTED = 0xffbcb1c3;
    static final int GREEN = 0xffaeff77, RED = 0xffff929b, PINK = 0xffff1796;
    static final int INK = 0xff101010, FACE = 0xff463f49, HOVER = 0xff605168;
    static final int INPUT = 0xff201c24, DIVIDER = 0xff615461, STRIPE = 0x79463f49;
    static final int STATUS = 0xff332d35, COLUMNS = 0xff47394c;
    private static final int[] COLORS = {
            0xffecab2d, 0xfff27c35, 0xffda4c63, 0xffac59cf,
            0xff625bdb, 0xff3185df, 0xff199d9b, 0xff35943f
    };

    private PartyDecor() {}

    public static int color(int index) {
        return COLORS[index >= 0 && index < COLORS.length ? index : 0];
    }

    /** The 96px wallet occupies the upper left in survival. Creative has tabs across the top. */
    public record Entries(int x, int y, boolean stacked) {
        public int x(int i) { return x + (stacked ? 0 : i * 23); }
        public int y(int i) { return y + (stacked ? i * 23 : 0); }

        public int hit(double mx, double my) {
            for (int i = 0; i < 2; i++) {
                if (mx >= x(i) && mx < x(i) + 22 && my >= y(i) && my < y(i) + 22) return i;
            }
            return -1;
        }

        public void draw(Pixels p, Sprites art, int hover, int color, boolean invited) {
            for (int i = 0; i < 2; i++) {
                raised(p, x(i), y(i), 22, 22, i == hover ? HOVER : FACE);
            }
            stars(art, x + 1, y + 3, 20, 16);
            listIcon(p, x(1) + 4, y(1) + 4, color);
            if (invited) {
                p.fill(x + 15, y, 7, 7, INK);
                p.fill(x + 16, y + 1, 5, 5, 0xffee293d);
                p.fill(x + 17, y + 2, 2, 1, TEXT);
            }
        }
    }

    public static Entries entries(int left, int top, boolean creative) {
        return creative || top < 24
                ? new Entries(Math.max(1, left - 23), Math.max(1, top), true)
                : new Entries(left + 176 - 45, top - 23, false);
    }

    static void raised(Pixels p, int x, int y, int w, int h, int face) {
        p.fill(x, y, w, h, INK);
        p.fill(x + 1, y + 1, w - 2, h - 2, 0xff1b161d);
        p.fill(x + 1, y + 1, w - 2, h - 4, face == HOVER ? PINK : 0xff716478);
        p.fill(x + 2, y + 2, w - 4, h - 6, face);
    }

    static void inset(Pixels p, int x, int y, int w, int h, int face) {
        p.fill(x, y, w, h, DIVIDER);
        p.fill(x, y, w - 1, h - 1, INK);
        p.fill(x + 1, y + 1, w - 2, h - 2, face);
    }

    /** Keep the 3px frame and repeat the check pattern at its native 102px period.
     *  The four baked-in sample tabs never enter the resizable part of the window. */
    static void window(Sprites art, int x, int y, int w, int h, boolean titled) {
        int header = 25;
        int left = titled ? 86 : 3;
        art.blit(x, y, left, header, 2, 2, titled ? 106 : 3, 29);
        art.blit(x + left, y, w - left - 3, header, 112, 2, 1, 29);
        art.blit(x + w - 3, y, 3, header, 279, 2, 3, 29);
        int body = h - header - 3;
        art.blit(x, y + header, 3, body, 2, 60, 3, 1);
        art.blit(x + w - 3, y + header, 3, body, 279, 60, 3, 1);
        for (int dy = 0; dy < body; dy += 102) {
            for (int dx = 0; dx < w - 6; dx += 204) {
                int tw = Math.min(204, w - 6 - dx), th = Math.min(102, body - dy);
                art.blit(x + 3 + dx, y + header + dy, tw, th, 5, 51, tw, th);
            }
        }
        art.blit(x, y + h - 3, 3, 3, 2, 182, 3, 3);
        art.blit(x + 3, y + h - 3, w - 6, 3, 5, 182, 1, 3);
        art.blit(x + w - 3, y + h - 3, 3, 3, 279, 182, 3, 3);
    }

    static void tab(Surface p, int x, int y, int w, boolean active, boolean hover) {
        int u = active ? 5 : 78;
        // Keep both 3px end caps, including on the two much wider board tabs.
        p.blit(x, y, 3, 18, u, 220, 3, 18);
        p.blit(x + 3, y, w - 6, 18, u + 3, 220, 60, 18);
        p.blit(x + w - 3, y, 3, 18, u + 63, 220, 3, 18);
        if (hover) p.fill(x + 3, y + 3, w - 6, 11, 0x40ffffff);
    }

    static void stars(Sprites art, int x, int y, int w, int h) {
        art.blit(x, y, w, h, 4, 193, 27, 21);
    }

    static void listIcon(Pixels p, int x, int y, int tint) {
        p.fill(x + 1, y, 12, 13, INK);
        p.fill(x + 2, y + 1, 10, 11, TEXT);
        p.fill(x + 2, y + 1, 10, 2, tint);
        for (int i = 4; i <= 10; i += 3) {
            p.fill(x + 3, y + i, 2, 1, tint);
            p.fill(x + 6, y + i, 5, 1, INPUT);
        }
    }

    static void control(Surface p, int x, int y, boolean hover, boolean close, boolean restore) {
        if (close) {
            p.blit(x, y, 17, 17, 42, 193, 23, 21);
            if (hover) p.fill(x + 1, y + 1, 15, 13, 0x44ff5959);
            return;
        }
        raised(p, x, y, 17, 17, hover ? HOVER : FACE);
        if (restore) {
            p.fill(x + 4, y + 3, 9, 9, TEXT);
            p.fill(x + 5, y + 5, 7, 6, hover ? HOVER : FACE);
        } else {
            p.fill(x + 4, y + 10, 9, 2, TEXT);
        }
    }
}
