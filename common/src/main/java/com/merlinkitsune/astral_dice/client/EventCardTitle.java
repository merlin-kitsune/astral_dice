package com.merlinkitsune.astral_dice.client;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/** 事件弹卡和大侦探选项共用。手册的 16 像素 Unifont 在这里每个全角字占 8 个 GUI 像素。 */
final class EventCardTitle {
    static final int WIDTH = 40;
    static final int CELL = 8;

    private final Component name;
    private final Style uniform;
    private String translation;
    private Component[] cells;

    EventCardTitle(Component name, Style uniform) {
        this.name = name;
        this.uniform = uniform;
    }

    Component name() {
        return name;
    }

    // 只缓存当前卡的字形。资源重载后重新检查译名及实际字宽。
    Component[] fixedCells(Font font) {
        String text = name.getString();
        if (!text.equals(translation)) {
            translation = text;
            cells = split(text);
        }
        if (cells == null) return null;
        for (Component glyph : cells) {
            // Unihex 的 advance 比墨迹宽 1，宽于标准字格的资源包走滚动路径。
            if (font.width(glyph) > CELL + 1) return null;
        }
        return cells;
    }

    private Component[] split(String text) {
        String compact = compactName(text);
        if (compact == null) return null;
        Component[] glyphs = new Component[compact.length()];
        for (int i = 0; i < glyphs.length; i++) {
            glyphs[i] = Component.literal(compact.substring(i, i + 1)).setStyle(uniform);
        }
        return glyphs;
    }

    static String compactName(String text) {
        if (text.isEmpty() || text.length() > 8) return null;
        // 中日文的「调查阶段 III」等只在卡面排作一个罗马数字，保留翻译原文。
        if (text.length() > 5 && text.charAt(4) == ' ') {
            String numeral = switch (text.substring(5)) {
                case "I" -> "Ⅰ";
                case "II" -> "Ⅱ";
                case "III" -> "Ⅲ";
                default -> null;
            };
            if (numeral != null && fullWidth(text, 4)) return text.substring(0, 4) + numeral;
        }
        return text.length() <= WIDTH / CELL && fullWidth(text, text.length()) ? text : null;
    }

    private static boolean fullWidth(String text, int count) {
        for (int i = 0; i < count; i++) {
            switch (Character.UnicodeScript.of(text.charAt(i))) {
                case HAN, HIRAGANA, KATAKANA -> {}
                default -> { if (text.charAt(i) != 'ー') return false; }
            }
        }
        return true;
    }

    /** 短弹卡和临近超时的刷新选项在可见时间内滚到末尾。时间充足时在两端稍停后往返。 */
    static int offset(int overflow, long ageMs, long windowMs) {
        if (overflow <= 0 || ageMs <= 0) return 0;
        long travel = Math.max(600L, overflow * 35L);
        long half = 500L + travel;
        if (windowMs <= half) {
            long pause = windowMs / 8;
            long duration = Math.max(1L, windowMs - 2 * pause);
            return Math.round(overflow * (Math.max(0L, Math.min(ageMs - pause, duration)) / (float) duration));
        }
        long phase = ageMs % (2 * half);
        long distance = Math.min(phase, 2 * half - phase);
        return Math.round(overflow * (Math.max(0L, Math.min(distance - 250L, travel)) / (float) travel));
    }
}
