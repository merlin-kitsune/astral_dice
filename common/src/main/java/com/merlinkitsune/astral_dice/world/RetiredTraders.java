package com.merlinkitsune.astral_dice.world;

/** Identifies saved occupations that no longer have a registry entry. */
public final class RetiredTraders {
    private RetiredTraders() {
    }

    public static boolean isRetiredProfession(String id) {
        return "astral_dice:card_trader".equals(id) || "astral_dice:chip_trader".equals(id);
    }
}
