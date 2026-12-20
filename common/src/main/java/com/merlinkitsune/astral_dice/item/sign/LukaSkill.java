package com.merlinkitsune.astral_dice.item.sign;

/** Luka's public balance values. Speeds are in blocks per second and durations in seconds. */
public final class LukaSkill {
    public static final String SIGN_ID = "astral_dice:luka_sign";
    public static final int MIN_SECONDS = 10;
    public static final int SECONDS_PER_COST = 1;
    public static final int SPEED = 14;
    public static final int CLIMB_SPEED = 12;
    public static final float ATTACK_MULTIPLIER = 1.2F;
    // Impact velocities in blocks per tick before knockback resistance.
    public static final double IMPACT_KNOCKBACK = 1.6D;
    public static final double IMPACT_LIFT = 0.8D;
    public static final int REDUCTION_PERCENT = 10;

    private LukaSkill() {}

    public static int durationTicks(int minimumSeconds, int attackCost, int defenseCost) {
        int cost = Math.max(0, attackCost) + Math.max(0, defenseCost);
        return (minimumSeconds + cost * SECONDS_PER_COST) * 20;
    }

    public static float impactDamage(int attack, int bonus) {
        return Math.max(0, attack) * ATTACK_MULTIPLIER + bonus;
    }

    /** Minimum travel time for server-observed movement, including steps and falls. */
    public static double travelTicks(double horizontal, double rise) {
        double climbingTicks = Math.ceil(Math.max(0, rise - 1.0E-5));
        double distanceTicks = (horizontal * 20 + climbingTicks * (SPEED - CLIMB_SPEED)) / SPEED;
        return Math.max(distanceTicks, Math.max(climbingTicks, -rise / 3.0));
    }

    public static long cooldownTicks(long original, int hostileCount) {
        int percent = Math.max(0, 100 - Math.max(0, hostileCount) * REDUCTION_PERCENT);
        return Math.round(original * percent / 100.0);
    }
}
