package com.merlinkitsune.astral_dice.item;

import com.google.gson.JsonObject;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.data.AnvilUpgradeData;

import java.util.List;

public final class DiceUpgradeTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void run() {
        var cards = List.of(new AppliedStone("large", 7, true, "6a2bc50a-32d6-494b-a2fe-b4d663a60291"),
                new AppliedStone("defense_large", 142, false, ""));
        var empty = new WeaponEnhancement(0, 3, 0, 3, 0, List.of());
        int[] costs = {15, 20, 25, -1};
        for (int star = 0; star <= 3; star++) {
            var source = new WeaponEnhancement(2, 3 + star, 2, 3 + star, star, cards);
            for (int from = -1; from <= 4; from++) {
                for (int to = -1; to <= 4; to++) {
                    boolean reset = from >= 0 && to > from;
                    var result = DiceStarUpgrade.craftedData(source, from, to);
                    check(result.equals(reset ? empty : source), "craft " + from + " -> " + to + " at star " + star);
                }
            }
            check(source.appliedStones().size() == 2, "craft preview changed input");
            check(DiceStarUpgrade.starCoinCost(star) == costs[star], "star coin price " + star);
            if (star < 3) {
                check(DiceStarUpgrade.nextStar(source).equals(
                        new WeaponEnhancement(2, 4 + star, 2, 4 + star, star + 1, cards)), "anvil " + star);
            }
        }
        var grid = List.of("", "", "bucket", "", "", "", "", "", "");
        var full = List.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l");
        var drops = DiceStarUpgrade.mergeRemainders(grid, full, String::isEmpty);
        check(drops.size() == 13 && drops.get(2).equals("bucket"), "preserve other crafting remainders");
        check(drops.stream().filter(x -> !x.equals("bucket")).toList().equals(full), "12 cards in 9 slots");
        check(DiceStarUpgrade.mergeRemainders(grid, List.of(), String::isEmpty).equals(grid), "no second refund");
        check(DiceStarUpgrade.xpCost() == 10, "default anvil XP");
        var settings = new JsonObject();
        settings.addProperty("xp_cost_normal", 17);
        check(AnvilUpgradeData.parse(settings).xpCostNormal() == 17, "data pack anvil XP");
        System.out.println("Dice upgrades: 144 craft cases, anvil stars and costs passed");
    }
}
