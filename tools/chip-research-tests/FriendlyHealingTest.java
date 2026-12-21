package com.merlinkitsune.astral_dice.item;

public final class FriendlyHealingTest {
    private FriendlyHealingTest() {}

    public static void run() {
        int cases = 0;
        for (int amount : new int[]{-1, 0, 1, 3}) {
            for (int restored : new int[]{-1, 0, 1}) {
                for (int health : new int[]{1, 19, 20}) {
                    boolean expected = amount > 0 && (health == 20 || restored == 1);
                    if (expected != FriendlyHealing.accepted(amount, restored, health, 20))
                        throw new AssertionError("Incorrect badge eligibility " + amount + "/" + restored + "/" + health);
                    if (FriendlyHealing.played(amount, restored, health, 20, false) != expected
                            || FriendlyHealing.played(amount, restored, health, 20, true) != (amount > 0))
                        throw new AssertionError("Problem Delivery must block healing only, not card use");
                    cases++;
                }
            }
        }
        System.out.println("PASS friendship badge: " + cases + " full, restored, cancelled and nonpositive heals with and without Problem Delivery");
    }
}
