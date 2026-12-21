package com.merlinkitsune.astral_dice.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** Coordinates in the source artwork, before client GUI scaling. */
public final class TerminalLayout {
    public static final int WIDTH = 334, HEIGHT = 286, RIGHT = 50;
    public static final int BODY_WIDTH = 94, ROWS = 5;
    private static final int[] PORT_Y = {6, 47, 86, 126, 169};

    private TerminalLayout() {}

    public static int portY(int index) { return PORT_Y[index]; }
    public static int portWidth(int index) { return index == 4 ? 76 : 62; }
    public static int slotX(int slot) { return 87 + 18 * (slot % 9); }
    public static int slotY(int slot) { return slot < 9 ? 262 : 204 + 18 * (slot / 9 - 1); }

    public static int slotAt(int x, int y) {
        for (int slot = 0; slot < 36; slot++) {
            if (inside(x, y, slotX(slot) - 1, slotY(slot) - 1, 18, 18)) return slot;
        }
        return -1;
    }

    public static boolean inside(int x, int y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    public static float scale(int width, int height) {
        return Math.min(1F, Math.min((float) width / (WIDTH + RIGHT + 8), (float) height / (HEIGHT + 8)));
    }

    public static int originX(int width, float scale) {
        return Math.min(Math.round((width - WIDTH * scale) / 2), width - Math.round((WIDTH + RIGHT + 4) * scale));
    }

    public static int originY(int height, float scale) {
        return Math.round((height - HEIGHT * scale) / 2);
    }

    /** Wrap after resolving dynamic player and world names. Keep surrogate pairs together. */
    public static List<String> wrap(String text, ToIntFunction<String> width) {
        return wrap(text, width, BODY_WIDTH);
    }

    public static List<String> wrap(String text, ToIntFunction<String> width, int limit) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            int start = 0;
            while (start < paragraph.length()) {
                int end = start;
                int space = -1;
                while (end < paragraph.length()) {
                    int next = paragraph.offsetByCodePoints(end, 1);
                    if (end > start && width.applyAsInt(paragraph.substring(start, next)) > limit) break;
                    if (paragraph.charAt(end) == ' ') space = end;
                    end = next;
                }
                if (end < paragraph.length() && space > start && latin(paragraph.charAt(end))
                        && latin(paragraph.charAt(end - 1))) end = space;
                lines.add(paragraph.substring(start, end).stripTrailing());
                start = end;
                while (start < paragraph.length() && paragraph.charAt(start) == ' ') start++;
            }
            if (paragraph.isEmpty()) lines.add("");
        }
        return lines;
    }

    private static boolean latin(char c) { return c < 128 && Character.isLetterOrDigit(c); }
}
