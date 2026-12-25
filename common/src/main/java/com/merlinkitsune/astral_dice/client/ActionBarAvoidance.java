package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.starengine.component.GameplayConstants;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Shared ActionBar placement avoidance helper (Java 17 compatible).
 *
 * <p>Tracks the last Astral Dice ActionBar message shown (so callers can query its exact pixel width
 * without modifying StarEngine) and computes a vertical lift offset to keep the centered ActionBar
 * clear of third-party HUD rectangles such as Iron's Spells 'n Spellbooks' SpellBar and ManaBar.
 */
public final class ActionBarAvoidance {
    /** Extra breathing room (in GUI pixels) around each HUD obstacle. */
    public static final int PADDING = 2;

    /** Screen-space rectangle [x1, x2) x [y1, y2) in GUI coordinates. */
    public record Rect(int x1, int y1, int x2, int y2) {}

    private static Component lastMessage;
    private static long lastEndTick;

    private ActionBarAvoidance() {}

    /** Mirror ActionBarManager.show duration capping so we know the rendered text width. */
    public static void recordShow(Component message, int ticks, long currentTick) {
        lastMessage = message;
        int capped = Math.max(1, Math.min(ticks, GameplayConstants.ACTIONBAR_DURATION_TICKS));
        lastEndTick = currentTick + capped;
    }

    /** Returns the last recorded message if still active at currentTick, else null. */
    public static Component currentMessage(long currentTick) {
        if (lastMessage == null) return null;
        if (currentTick >= lastEndTick) {
            lastMessage = null;
            return null;
        }
        return lastMessage;
    }

    /**
     * Computes a non-positive vertical translation (offsetY <= 0) so centered ActionBar text
     * drawn at [baseY, baseY + lineHeight) clears every overlapping obstacle rectangle.
     *
     * <p>Never lifts above {@code max(8, guiHeight / 2 + 28)} so crosshair and target-select HUD
     * (at {@code guiHeight / 2 + 14}) stay unobstructed.
     */
    public static int computeOffsetY(int guiWidth, int guiHeight, int textWidth, int lineHeight,
                                     int baseY, List<Rect> obstacles) {
        if (obstacles == null || obstacles.isEmpty() || textWidth <= 0 || lineHeight <= 0) {
            return 0;
        }
        int textLeft = guiWidth / 2 - textWidth / 2;
        int textRight = textLeft + textWidth;
        int minY = Math.max(8, guiHeight / 2 + 28);
        int y = baseY;

        for (int pass = 0; pass < 8; pass++) {
            boolean moved = false;
            for (Rect r : obstacles) {
                if (r == null) continue;
                boolean overlapX = textRight + PADDING > r.x1() && textLeft - PADDING < r.x2();
                boolean overlapY = y + lineHeight + PADDING > r.y1() && y - PADDING < r.y2();
                if (overlapX && overlapY) {
                    int candidate = r.y1() - lineHeight - PADDING - 1;
                    if (candidate < y) {
                        y = candidate;
                        moved = true;
                    }
                }
            }
            if (!moved) break;
        }

        if (y < minY) {
            y = minY;
        }
        return Math.min(0, y - baseY);
    }
}
