package com.merlinkitsune.astral_dice.screen;

/** Pixel bounds in the supplied switch texture and the existing anvil panel. */
public final class AstralAnvilControls {
    public static final int TITLE_Y = 12;
    public static final int SWITCH_X = 56;
    public static final int SWITCH_Y = 67;
    public static final int SWITCH_WIDTH = 64;
    public static final int SWITCH_HEIGHT = 15;
    public static final int RESULT_X = 134;
    public static final int RESULT_Y = 38;
    public static final int HINT_LEFT = SWITCH_X + SWITCH_WIDTH + 4;
    public static final int HINT_RIGHT = 166;
    public static final int HINT_Y = 70;

    private static final long DOUBLE_CLICK_NANOS = 250_000_000L;
    private int armedButton = -1;
    private long firstClick;

    public static int buttonAt(double x, double y) {
        if (y < SWITCH_Y + 1 || y >= SWITCH_Y + 12 || x < SWITCH_X + 3 || x >= SWITCH_X + SWITCH_WIDTH - 3) {
            return 0;
        }
        return x < SWITCH_X + SWITCH_WIDTH / 2 ? AstralAnvilUpgrade.SIGN : AstralAnvilUpgrade.DICE;
    }

    public static boolean isOverResult(double x, double y) {
        return x >= RESULT_X - 1 && x < RESULT_X + 17 && y >= RESULT_Y - 1 && y < RESULT_Y + 17;
    }

    public static boolean isOverHint(double x, double y) {
        return x >= HINT_LEFT && x < HINT_RIGHT && y >= SWITCH_Y && y < SWITCH_Y + SWITCH_HEIGHT;
    }

    public void armResult(int button) {
        this.armedButton = button;
        this.firstClick = System.nanoTime();
    }

    public boolean takeDoubleClick(int button) {
        boolean matched = this.armedButton == button && System.nanoTime() - this.firstClick < DOUBLE_CLICK_NANOS;
        this.reset();
        return matched;
    }

    public void reset() {
        this.armedButton = -1;
    }
}
