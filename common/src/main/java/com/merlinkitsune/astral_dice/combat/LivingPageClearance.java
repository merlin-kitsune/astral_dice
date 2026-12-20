package com.merlinkitsune.astral_dice.combat;

/** Local camera diagnostics. A dedicated server has no rendered samples. */
public final class LivingPageClearance {
    public static final double RADIUS = 1.25D;
    private static int latestId;
    private static double minimumSquared = Double.POSITIVE_INFINITY;

    private LivingPageClearance() {}

    public static synchronized void begin(int id) {
        latestId = id;
        minimumSquared = Double.POSITIVE_INFINITY;
    }

    public static synchronized void record(int id, double squared) {
        if (id == latestId) minimumSquared = Math.min(minimumSquared, squared);
    }

    public static synchronized double lastDistance() {
        return Double.isFinite(minimumSquared) ? Math.sqrt(minimumSquared) : -1.0D;
    }
}
