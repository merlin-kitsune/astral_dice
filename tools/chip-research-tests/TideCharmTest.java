package com.merlinkitsune.astral_dice.item.chip;

import java.util.Arrays;

public final class TideCharmTest {
    public static Object[] checkedValues() {
        for (float health : new float[]{1, Math.nextDown(5F), 5, Math.nextUp(5F), 6, 20}) {
            int expected = health <= 5 ? 0 : 2;
            if (BattleChipItem.TideCharm.selfDamage(health) != expected)
                throw new AssertionError("Raging Wave Charm at " + health);
        }
        float health = 7;
        health -= BattleChipItem.TideCharm.selfDamage(health);
        if (health != 5 || BattleChipItem.TideCharm.selfDamage(health) != 0)
            throw new AssertionError("second card at 5 HP");
        Object[] values = BattleChipItem.TideCharm.tooltipValues();
        if (!Arrays.equals(values, new Object[]{1, 5, 2, 2}))
            throw new AssertionError("counter, threshold, damage, heal " + Arrays.toString(values));
        return values;
    }
}
