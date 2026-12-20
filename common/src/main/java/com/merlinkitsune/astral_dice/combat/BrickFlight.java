package com.merlinkitsune.astral_dice.combat;

/** Distance from the release point. The server still checks the current head height every tick. */
public final class BrickFlight {
    public static final int HOVER = 3;
    public static final double DROP = 6.0;
    public static final double HALF_HEIGHT = 0.25;

    private BrickFlight() {}

    public static double step(int elapsed) {
        return elapsed < HOVER ? 0 : Math.min(2.4, 0.30 + 0.22 * (elapsed - HOVER));
    }

    public static double distance(float age) {
        int ticks = (int) age;
        double distance = step(ticks) * (age - ticks);
        for (int i = HOVER; i < ticks; i++) distance += step(i);
        return distance;
    }
}
