package com.merlinkitsune.astral_dice.client.party;

/** W9: test the same hit boxes as the three loader-specific screen handlers. */
public final class WalletLayoutTest {
    public static void main(String[] args) {
        int cases = 0;
        if (96 + 4 + TokenPanel.WIDTH != 176 || TokenPanel.HEIGHT != 24) throw new AssertionError();
        for (int width : new int[] {320, 427, 640, 960, 1280}) {
            for (boolean creative : new boolean[]{false, true}) {
                int inventory = creative ? 195 : 176;
                int left = (width - inventory) / 2;
                int top = 58;
                var bar = new TokenPanel.Bar(left + 100, top - 25, null);
                if (!bar.hit(left + 100, top - 25) || !bar.hit(left + 175, top - 2)
                        || bar.hit(left + 176, top - 2) || bar.hit(left + 99, top - 10)) throw new AssertionError();
                for (boolean effects : new boolean[]{false, true}) {
                    var buttons = TokenPanel.entries(left, top, width, creative, effects);
                    if (!buttons.stacked() || buttons.y(1) - buttons.y(0) < 22) throw new AssertionError();
                    for (int i = 0; i < 2; i++) {
                        int x = buttons.x(i), y = buttons.y(i);
                        if (x < 0 || x + 22 > width || buttons.hit(x, y) != i || buttons.hit(x + 21, y + 21) != i
                                || buttons.hit(x + 22, y) != -1 || bar.hit(x, y)
                                || (effects ? x + 22 > left : x < left + inventory)) throw new AssertionError();
                    }
                    cases++;
                }
            }
        }
        System.out.println("Token W9: " + cases + " survival/creative, status and click layouts OK");
    }
}
