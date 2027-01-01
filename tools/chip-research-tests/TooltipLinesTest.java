package com.merlinkitsune.astral_dice.event;

import com.google.gson.JsonParser;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TooltipLinesTest {
    public static void run(Path lang) throws IOException {
        int checked = 0;
        for (String locale : List.of("zh_cn", "zh_tw", "en_us", "ja_jp")) {
            var translations = JsonParser.parseString(Files.readString(lang.resolve(locale + ".json"))).getAsJsonObject();
            for (var entry : translations.entrySet()) {
                String key = entry.getKey();
                if (!key.startsWith("tooltip.") && !key.endsWith(".description")) continue;
                String text = entry.getValue().getAsString();
                if (!text.matches("(?s).*\\R.*")) continue;
                verifyRows(key, text);
                checked++;
            }
            String charm = translations.get("tooltip.astral_dice.chip.surging_tide_charm").getAsString();
            var rows = verifyRows("Raging Wave Charm", String.format(Locale.ROOT, charm,
                    com.merlinkitsune.astral_dice.item.chip.TideCharmTest.checkedValues()));
            if (rows.size() != 2 || !rows.get(0).getString().contains("§e1§7")
                    || !rows.get(0).getString().contains("§e5§7") || !rows.get(0).getString().contains("§c2§7")
                    || !rows.get(1).getString().contains("§a2§7")) throw new AssertionError(rows);
            String hammer = translations.get("tooltip.astral_dice.chip.star_coin_hammer").getAsString();
            var bonus = verifyRows("Star Coin Hammer", String.format(Locale.ROOT, hammer));
            if (bonus.size() != 2 || !bonus.get(0).getString().contains("§a+5§7")
                    || !bonus.get(1).getString().contains("§e30%§7")) throw new AssertionError(bonus);
            String page = translations.get("tooltip.astral_dice.card.living_page").getAsString();
            for (String damage : List.of("17", "?")) {
                var card = verifyRows("Living Page", String.format(Locale.ROOT, page, damage, 24));
                if (card.size() != 2 || !card.get(0).getString().contains(damage)
                        || !card.get(1).getString().contains("24")) throw new AssertionError(card);
            }
            String effect = translations.get("effect.astral_dice.concealment.description").getAsString();
            if (verifyRows("Concealment", effect).size() != 2) throw new AssertionError(locale);
        }
        verifyRows("Mixed endings", "a\r\n\r\nb\rc\nd\u2028e\u2029f\u0085g\013h\fi");
        verifyRows("Trailing separators", "a\nb\r\n\n");
        verifyRows("Sign indentation", "Heading\n  child\n  §e1§7\n\nBody\n");
        verifyRows("Single line", "§e30%§7");
        System.out.println("Tooltip line checks passed: " + checked + " multiline translations across 4 languages");
    }

    private static List<Component> verifyRows(String key, String text) {
        var lines = new ArrayList<Component>();
        TooltipLines.append(lines, text, ChatFormatting.GRAY);
        String[] expected = text.replace("\r\n", "\n").replace('\r', '\n')
                .replaceAll("[\u2028\u2029\u0085\013\f]", "\n").split("\n");
        if (lines.size() != expected.length) throw new AssertionError(key + " row count " + lines);
        for (int i = 0; i < expected.length; i++) {
            var row = lines.get(i);
            if (!row.getString().equals(expected[i])) throw new AssertionError(key + " row " + i);
            if (!expected[i].isEmpty() && !row.getStyle().equals(Component.literal("").withStyle(ChatFormatting.GRAY).getStyle())) {
                throw new AssertionError(key + " lost text color");
            }
        }
        return lines;
    }
}
