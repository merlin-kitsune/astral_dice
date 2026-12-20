package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.astral_dice.item.sign.AiRules;
import static com.merlinkitsune.astral_dice.party.TokenLedgerTest.*;

/** Deterministic combat and spell arithmetic, exercised with every platform's Java toolchain. */
public final class AiSignRulesTest {
    private static void dice() {
        int[] outcomes = {0, 6, 5, 4, 4, 5, 6};
        for (int r = 1; r <= 6; r++) {
            eq(outcomes[r], AiRules.bright(r));
            var first = AiRules.pair(r, r, r, r, true, true, false, true);
            eq(7 - r + 3, first.attack(true));
            check(!first.natural() && !first.relay());
            eq(outcomes[r] + 3, AiRules.pair(r, r, 0, 0, true, true, true, true).attack(true));
            for (int s = 0; s <= 6; s++) {
                boolean match = s == r || s == 7 - r;
                var regular = AiRules.pair(r, r, s, s, false, false, false, false);
                eq(match, regular.natural());
                eq(match ? 6 : 0, regular.attack(true));
                var linked = AiRules.pair(r, r, s, s, false, false, false, true);
                eq(!match, linked.relay());
                eq(match ? 6 : 3, linked.attack(true));
                var upgraded = AiRules.pair(r, r, s, s, true, false, true, true);
                eq(outcomes[s] + (match ? 6 : 3), upgraded.attack(true));
                eq(match, upgraded.natural());
                eq(match ? 3 : 0, AiRules.pair(r, 0, s, s, false, false, false, false).attack(true));
                check(!AiRules.pair(r, r, s, 0, true, false, true, true).natural());
            }
        }
        check(AiRules.pair(6, 6, 1, 1, false, false, false, false).natural());
        eq(3, AiRules.pair(6, 4, 1, 1, false, false, false, true).attack(true));
        eq(3, AiRules.pair(1, 1, 6, 4, false, false, false, true).attack(true));
        eq(0, AiRules.pair(0, 0, 6, 6, true, true, true, true).attack(true));
    }

    private static void dragon() {
        for (int n = 0; n <= 4; n++) {
            eq(8 + 6 * n, AiRules.breath(n, true, false));
            eq(8 + 3 * n, AiRules.breath(n, false, false));
            if (n >= 3) for (var main : new boolean[]{true, false})
                eq(n == 3 ? 32 : 38, AiRules.breath(n, main, true));
            eq(0, AiRules.retain(n, false, true));
            eq(Math.min(n, 1), AiRules.retain(n, true, false));
            eq(Math.min(n, 2), AiRules.retain(n, true, true));
        }
        for (int cap : new int[]{3,4}) for (int n = 0; n <= cap; n++) {
            for (boolean different : new boolean[]{true, false}) for (boolean damage : new boolean[]{true, false}) {
                var step = AiRules.learn(n, cap, different, damage);
                eq(Math.min(cap, n + (different ? 2 : 1)), step.after());
                eq(different && step.after() < cap, step.canAddScale());
                eq(damage && n < cap && step.after() == cap, step.canAddDamage());
                check(!(step.canAddScale() && step.canAddDamage()));
            }
        }
    }

    public static void main(String[] args) {
        dice();
        dragon();
        System.out.println("AI signs: appeal, origin, forced match, relays, LV5, learning, delayed breath and retention OK");
    }
}
