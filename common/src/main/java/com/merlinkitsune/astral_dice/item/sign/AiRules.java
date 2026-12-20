package com.merlinkitsune.astral_dice.item.sign;

/** Side-effect-free rules shared by the server and the loader-independent regression suite. */
public final class AiRules {
    public static final int PAIR = 3, MATCH_BOOST = 3, SCALE_DAMAGE = 1, FILL_BONUS = 2;
    public static final int BREATH = 8, DIRECT = 6, SPLASH = 3, OVERDRIVE = 6;
    private AiRules() {}

    public static int bright(int die) { return Math.max(die, 7 - die); }
    public static boolean matches(int roll, int shadow) {
        return roll > 0 && shadow > 0 && (roll == shadow || roll + shadow == 7);
    }

    public record Pairing(int shadowBonus, boolean pair, boolean natural, boolean relay) {
        public int attack(boolean boosted) {
            return shadowBonus + (pair ? PAIR : 0) + (natural && boosted ? MATCH_BOOST : 0);
        }
    }

    /** A forced result has origin 0. A purchased six has origin 4. */
    public static Pairing pair(int roll, int origin, int shadow, int shadowOrigin, boolean twins, boolean first,
                               boolean upgraded, boolean hasRelay) {
        if (roll <= 0) return new Pairing(0, false, false, false);
        boolean guaranteed = twins && first;
        int face = guaranteed ? 7 - roll : shadow;
        boolean match = matches(roll, face);
        boolean natural = !guaranteed && match && matches(origin, shadowOrigin);
        boolean use = !match && hasRelay;
        int bonus = !twins || face <= 0 ? 0 : upgraded ? bright(face) : face;
        return new Pairing(bonus, match || use, natural, use);
    }

    public static int breath(int spent, boolean primary, boolean boosted) {
        return BREATH + spent * (primary || boosted ? DIRECT : SPLASH) + (boosted ? OVERDRIVE : 0);
    }

    public static int retain(int spent, boolean linked, boolean rewarded) {
        return linked ? Math.min(spent, rewarded ? 2 : 1) : 0;
    }

    public record Learning(int after, boolean canAddScale, boolean canAddDamage) {}
    public static Learning learn(int before, int max, boolean different, boolean damaging) {
        int after = Math.min(max, before + (different ? 2 : 1));
        return new Learning(after, different && after < max, damaging && before < max && after == max);
    }
}
