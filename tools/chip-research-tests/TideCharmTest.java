package com.merlinkitsune.astral_dice.item.chip;

import java.util.Arrays;

public final class TideCharmTest {
    public static Object[] checkedValues() {
        for (float health : new float[]{1, Math.nextDown(5F), 5}) {
            if (BattleChipItem.TideCharm.canTrigger(health))
                throw new AssertionError("Raging Wave Charm triggered at " + health);
        }
        for (float health : new float[]{Math.nextUp(5F), 6, 20}) {
            if (!BattleChipItem.TideCharm.canTrigger(health))
                throw new AssertionError("Raging Wave Charm missed at " + health);
        }
        float health = 7;
        int charges = 0;
        for (int card = 0; card < 2; card++) {
            if (BattleChipItem.TideCharm.canTrigger(health)) {
                charges += BattleChipItem.CHARM_CHARGES;
                health -= BattleChipItem.CHARM_COST;
            }
        }
        if (health != 5 || charges != 1) throw new AssertionError("second card at 5 HP");
        Object[] values = BattleChipItem.TideCharm.tooltipValues();
        if (!Arrays.equals(values, new Object[]{5, 2, 1, 2}))
            throw new AssertionError("threshold, damage, counter, heal " + Arrays.toString(values));
        return values;
    }
}
