package com.merlinkitsune.astral_dice.event;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.regex.Pattern;

/** A tooltip row can reach the font without wrapping. Give each line its own component. */
public final class TooltipLines {
    private static final Pattern BREAK = Pattern.compile("\\R");

    private TooltipLines() {}

    static String[] split(String text) {
        return BREAK.split(text);
    }

    public static void append(List<Component> rows, String text, ChatFormatting color) {
        for (String line : split(text)) {
            rows.add(line.isEmpty() ? Component.empty() : Component.literal(line).withStyle(color));
        }
    }
}
