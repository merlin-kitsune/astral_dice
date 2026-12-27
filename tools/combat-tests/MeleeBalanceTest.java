package com.merlinkitsune.astral_dice.combat;

import static com.merlinkitsune.astral_dice.combat.MeleeCombatRules.WeaponPenalty.*;

/** Compile with MeleeCombatRules and AttributeAdjustment. No Minecraft runtime required. */
public final class MeleeBalanceTest {
    private static int checks;

    private static void check(double expected, double actual) {
        if (Math.abs(expected - actual) > 1E-8 || !Double.isFinite(actual)) {
            throw new AssertionError(expected + " != " + actual);
        }
        checks++;
    }

    public static void main(String[] args) {
        check(1, SWORD_OR_AXE.apply(6, 0)); // diamond sword
        check(3, SWORD_OR_AXE.apply(8, 0)); // diamond axe
        check(5, OTHER.apply(8, 0)); // trident
        check(4, LOW_TIER.apply(12, 4)); // equipment and other bonuses survive
        check(4, SWORD_OR_AXE.apply(6, 4));
        check(2, OTHER.apply(2, 4)); // keep penalties
        check(12, NONE.apply(12, 4));
        check(0, LOW_TIER.remainingBonus(12, 5));
        check(4, OTHER.remainingBonus(5, 2));
        check(5, OTHER.remainingBonus(5, 3));
        check(-2, SWORD_OR_AXE.remainingBonus(-2, 3));
        check(1, MeleeCombatRules.playerMeleeDamage(0, 8, LOW_TIER));
        check(0, MeleeCombatRules.playerMeleeDamage(0, 8, NONE));
        check(2, MeleeCombatRules.playerMeleeDamage(10, 8, OTHER));
        check(1, MeleeCombatRules.diceBattleDamage(0, 8));
        var table = new AttributeAdjustment();
        table.added = 2;
        table.multipliedBase = .5;
        table.multipliedTotal = 2;
        double unarmed = table.value(1);
        table.added += 3;
        check(9, LOW_TIER.apply(table.value(1), unarmed));
        check(13, SWORD_OR_AXE.apply(table.value(1), unarmed));
        System.out.println(checks + " melee checks passed");
    }
}
