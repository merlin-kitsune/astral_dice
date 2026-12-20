package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.regex.Pattern;

final class SignedAttributeTooltip {
    private static final Pattern VALUE = Pattern.compile("(?<![0-9])[+−-][0-9]+(?:[.,][0-9]+)?[%％]?");

    private SignedAttributeTooltip() {}

    static void color(ItemStack stack, List<Component> lines) {
        if (stack.isEmpty() || !AstralDiceMod.MODID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())) return;
        for (int i = 1; i < lines.size(); i++) {
            Component line = lines.get(i);
            if (!(line.getContents() instanceof TranslatableContents translation)) continue;
            String key = translation.getKey();
            if (!key.startsWith("attribute.modifier.") && !key.startsWith("neoforge.modifier.")
                    && !key.startsWith("attributeslib.modifier.") && !key.startsWith("apothic_attributes.modifier.")) continue;

            lines.set(i, colorValues(line));
        }
    }

    static Component colorValues(Component line) {
        // Curios can split the sign, value and percent symbol across nested translations.
        String fullText = line.getString();
        var value = VALUE.matcher(fullText);
        if (!value.find()) return line;
        // Inverted attributes can already be marked as beneficial by the loader.
        var tint = line.getStyle().getColor();
        ChatFormatting sentiment = null;
        if (tint != null) {
            if (tint.getValue() == ChatFormatting.BLUE.getColor() || tint.getValue() == ChatFormatting.GREEN.getColor()) {
                sentiment = ChatFormatting.GREEN;
            } else if (tint.getValue() == ChatFormatting.RED.getColor()) {
                sentiment = ChatFormatting.RED;
            }
        }
        boolean matched = true;
        var result = Component.empty().setStyle(line.getStyle());
        int offset = 0;
        for (Component part : line.toFlatList()) {
            String text = part.getString();
            int end = offset + text.length();
            if (!matched || value.start() >= end) {
                result.append(part);
            } else {
                var style = part.getStyle();
                int cursor = 0;
                while (matched && value.start() < end) {
                    int from = Math.max(0, value.start() - offset);
                    int to = Math.min(text.length(), value.end() - offset);
                    if (cursor < from) result.append(Component.literal(text.substring(cursor, from)).setStyle(style));
                    var color = sentiment != null ? sentiment
                            : fullText.charAt(value.start()) == '+' ? ChatFormatting.GREEN : ChatFormatting.RED;
                    result.append(Component.literal(text.substring(from, to)).setStyle(style.withColor(color)));
                    cursor = to;
                    if (value.end() > end) break;
                    matched = value.find();
                }
                if (cursor < text.length()) result.append(Component.literal(text.substring(cursor)).setStyle(style));
            }
            offset = end;
        }
        return result;
    }
}
