package com.merlinkitsune.astral_dice.client;

import io.redspace.ironsspellbooks.config.ClientConfigs;
import io.redspace.ironsspellbooks.gui.overlays.ManaBarOverlay;
import io.redspace.ironsspellbooks.gui.overlays.SpellBarOverlay;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import io.redspace.ironsspellbooks.player.ClientRenderCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;

import java.util.ArrayList;
import java.util.List;

/**
 * Optional client compatibility with Iron's Spells 'n Spellbooks HUD overlays (NeoForge 1.21.1).
 * Only class-loaded when {@code ModList.get().isLoaded("irons_spellbooks")}.
 *
 * <p>Computes the exact screen-space rectangles of the currently visible SpellBar and ManaBar
 * (matching {@code SpellBarOverlay.render} / {@code ManaBarOverlay.render} in 3.16.5) so Astral
 * Dice's ActionBar lifts cleanly above them instead of overlapping.
 */
final class IronSpellbooksHudCompat {
    private static final int SPELL_BOX_SIZE = 22;
    private static final int MANA_BAR_HEIGHT = 21;
    private static final int MANA_DEFAULT_WIDTH = 98;
    private static final int MANA_XP_WIDTH = 188;

    private IronSpellbooksHudCompat() {}

    static List<ActionBarAvoidance.Rect> collectObstacles(Minecraft mc, int guiWidth, int guiHeight,
                                                          int leftHeight, int rightHeight) {
        List<ActionBarAvoidance.Rect> out = new ArrayList<>();
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator() || mc.options.hideGui) {
            return out;
        }
        try {
            addSpellBarRects(guiWidth, guiHeight, out);
        } catch (Throwable ignored) {
            // Defend against internal signature shifts in future Iron's Spells builds.
        }
        try {
            addManaBarRect(player, guiWidth, guiHeight, leftHeight, rightHeight, out);
        } catch (Throwable ignored) {
            // Defend against internal signature shifts in future Iron's Spells builds.
        }
        return out;
    }

    private static void addSpellBarRects(int guiWidth, int guiHeight, List<ActionBarAvoidance.Rect> out) {
        ManaBarOverlay.Display display = ClientConfigs.SPELL_BAR_DISPLAY.get();
        if (display == ManaBarOverlay.Display.Never) return;
        if (display == ManaBarOverlay.Display.Contextual && SpellBarOverlay.fadeoutDelay <= 0) return;

        var manager = ClientMagicData.getSpellSelectionManager();
        if (manager == null || manager.getSpellCount() <= 0) return;

        List<Vec2> locations = ClientRenderCache.relativeSpellBarSlotLocations;
        if (locations == null || locations.isEmpty()) return;

        SpellBarOverlay.Anchor anchor = ClientConfigs.SPELL_BAR_ANCHOR.get();
        int xOffset = ClientConfigs.SPELL_BAR_X_OFFSET.get();
        int yOffset = ClientConfigs.SPELL_BAR_Y_OFFSET.get();

        int baseX;
        int baseY;
        switch (anchor) {
            case Hotbar -> {
                baseX = guiWidth / 2 - Math.max(110, guiWidth / 4);
                baseY = guiHeight - Math.max(55, guiHeight / 8);
            }
            case TopLeft -> {
                baseX = 0;
                baseY = 0;
            }
            case TopRight -> {
                baseX = guiWidth;
                baseY = 0;
            }
            case BottomLeft -> {
                baseX = 0;
                baseY = guiHeight;
            }
            case BottomRight -> {
                baseX = guiWidth;
                baseY = guiHeight;
            }
            default -> {
                return;
            }
        }
        baseX = baseX + xOffset - (locations.size() / 3) * 5;
        baseY = baseY + yOffset;

        for (Vec2 loc : locations) {
            if (loc == null) continue;
            int rx = baseX + (int) loc.x;
            int ry = baseY + (int) loc.y;
            out.add(new ActionBarAvoidance.Rect(rx, ry, rx + SPELL_BOX_SIZE, ry + SPELL_BOX_SIZE));
        }
    }

    private static void addManaBarRect(LocalPlayer player, int guiWidth, int guiHeight,
                                       int leftHeight, int rightHeight, List<ActionBarAvoidance.Rect> out) {
        if (!ManaBarOverlay.shouldShowManaBar(player)) return;
        ManaBarOverlay.Anchor anchor = ClientConfigs.MANA_BAR_ANCHOR.get();
        if (anchor == ManaBarOverlay.Anchor.XP && player.getJumpRidingScale() > 0.0F) return;

        int xOffset = ClientConfigs.MANA_BAR_X_OFFSET.get();
        int yOffset = ClientConfigs.MANA_BAR_Y_OFFSET.get();

        int x;
        int y;
        int width;
        switch (anchor) {
            case XP -> {
                x = guiWidth / 2 - 91 - 3;
                y = guiHeight - 32 + 3 - 7;
                width = MANA_XP_WIDTH;
            }
            case Hunger -> {
                // ActionBarOverlay runs after mana_overlay, so rightHeight already includes its +10 bump.
                int priorRight = Math.max(39, rightHeight - 10);
                x = guiWidth / 2 - 49 + 50;
                y = guiHeight - (priorRight - 2) - 10;
                width = MANA_DEFAULT_WIDTH;
            }
            case Center -> {
                x = guiWidth / 2 - 49;
                y = guiHeight - 25 - 27 - 10 - (Math.max(rightHeight, leftHeight) - 49);
                width = MANA_DEFAULT_WIDTH;
            }
            case TopLeft -> {
                x = 20;
                y = 20;
                width = MANA_DEFAULT_WIDTH;
            }
            case TopRight -> {
                x = guiWidth - 20 - MANA_DEFAULT_WIDTH;
                y = 20;
                width = MANA_DEFAULT_WIDTH;
            }
            case BottomLeft -> {
                x = 20;
                y = guiHeight - 20 - MANA_BAR_HEIGHT;
                width = MANA_DEFAULT_WIDTH;
            }
            case BottomRight -> {
                x = guiWidth - 20 - MANA_DEFAULT_WIDTH;
                y = guiHeight - 20 - MANA_BAR_HEIGHT;
                width = MANA_DEFAULT_WIDTH;
            }
            default -> {
                return;
            }
        }
        x += xOffset;
        y -= yOffset;
        out.add(new ActionBarAvoidance.Rect(x, y, x + width, y + MANA_BAR_HEIGHT));
    }
}
