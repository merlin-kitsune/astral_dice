package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.target.GroundTargetActions.MarkerTone;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;

import java.util.ArrayList;
import java.util.List;

/** One camera-relative snapshot for the solid and translucent passes, including deferred submission. */
final class TargetVisuals {
    @FunctionalInterface
    interface Vertex {
        void put(float x, float y, float z, int rgb, float alpha);

        default Vertex offset(double dx, double dy, double dz) {
            return (x, y, z, rgb, a) -> put((float) (dx + x), (float) (dy + y), (float) (dz + z), rgb, a);
        }
    }

    static final int GOLD = 0xFFDA88;
    static final int LIGHT = 0xFFF5CC;

    enum Tint {
        MINT(0x42FFAC, 0xBAFFDC, 0x0A805E, 0x074438),
        CORAL(0xFF5047, 0xFFB68D, 0xCA242E, 0x731932),
        AMBER(0xFFCA40, 0xFFFFA0, 0xCA7922, 0x723A25),
        INVALID(0xAEB4C4, 0xE8EBF2, 0x71788B, 0x363848);

        final int base, highlight, shade, dark;

        Tint(int base, int highlight, int shade, int dark) {
            this.base = base;
            this.highlight = highlight;
            this.shade = shade;
            this.dark = dark;
        }

        // Only the world effects use this palette. The HUD may supply RGB or ARGB.
        static Tint of(int rgb) {
            return switch (rgb & 0xFFFFFF) {
                case 0x55FF55 -> MINT;
                case 0xFF5555 -> CORAL;
                default -> AMBER;
            };
        }
    }

    @FunctionalInterface
    interface Fill {
        void rect(int left, int top, int right, int bottom, int argb);
    }

    // When a model encloses the camera there is no visible exterior face.
    // Keep a focus cue in GUI coordinates, independent of view bob and FOV.
    static void interiorFocus(Fill out, int width, int height, int rgb, boolean locked) {
        Tint tint = Tint.of(rgb);
        int unit = Math.max(1, Math.round(Math.min(height, width) / 270F));
        int halfWidth = Math.min(width / 4, height / 2);
        int halfHeight = Math.min(height / 4, width / 5);
        int arm = Math.min(halfWidth, halfHeight) / (locked ? 3 : 4);
        for (int i = 0; i < 4; i++) {
            int sx = (i & 1) == 0 ? 1 : -1;
            int sy = (i & 2) == 0 ? 1 : -1;
            int x = width / 2 - sx * halfWidth;
            int y = height / 2 - sy * halfHeight;
            for (int j = 0; j < 3; j++) {
                int start = j * arm / 3;
                int end = (j + 1) * arm / 3;
                int a = j == 0 ? unit : j == 1 ? (unit + 1) / 2 : 0;
                if (!locked) a /= 2;
                int color = j == 0 ? 0xFF000000 | tint.highlight : j == 1 ? 0xFF000000 | tint.base : 0xC0000000 | tint.base;
                // fill excludes the high endpoint. Mirror around the center pixel.
                int left = x + (sx > 0 ? start : 1 - end);
                int top = y + (sy > 0 ? start : 1 - end);
                out.rect(left, y - a, left + end - start, y + a + 1, color);
                out.rect(x - a, top, x + a + 1, top + end - start, color);
            }
            if (!locked) continue;
            for (int dy = -2 * unit; dy <= 2 * unit; dy++) {
                int dx = 2 * unit - Math.abs(dy);
                out.rect(x - dx, y + dy, x + dx + 1, y + dy + 1, 0xFF000000 | GOLD);
            }
            out.rect(x - unit, y - unit, x + unit + 1, y + unit + 1, 0xFF000000 | LIGHT);
        }
    }

    final TargetBoxGeometry boxes;
    private final TargetMarkerGeometry marker;
    private record Ring(double x, double y, double z, double radius, int rgb) {}
    private final List<Ring> rings = new ArrayList<>(2);
    private final Vec3 eye;
    private final float seconds;

    TargetVisuals(Vec3 camera, Quaternionfc orientation, Vec3 point, MarkerTone tone) {
        // Both the eight-second turn and three-second bob repeat cleanly across the wrap.
        seconds = (System.nanoTime() % 24_000_000_000L) * 1.0e-9F;
        eye = camera;
        boxes = new TargetBoxGeometry(camera, orientation);
        marker = point == null ? null : new TargetMarkerGeometry(point.x - camera.x,
                point.y - camera.y, point.z - camera.z, tone);
    }

    void range(Vec3 center, double radius, int rgb) {
        rings.add(new Ring(center.x - eye.x, center.y - eye.y, center.z - eye.z, radius, rgb));
    }

    boolean hasSolid() {
        return marker != null || !boxes.isEmpty();
    }

    void solid(Vertex out) {
        boxes.draw(out, seconds, false);
        if (marker != null) marker.crystal(out, seconds);
    }

    // 26.1.2 submits both through a single deferred emissive buffer.
    void accents(Vertex out) {
        details(out);
        ranges(out);
    }

    void details(Vertex out) {
        boxes.draw(out, seconds, true);
        if (marker != null) marker.footprint(out);
    }

    boolean hasRanges() {
        return !rings.isEmpty();
    }

    void ranges(Vertex out) {
        for (Ring ring : rings) {
            TargetRangeFieldGeometry.boundary(out.offset(ring.x, ring.y, ring.z), ring.radius, ring.rgb, seconds);
        }
    }
}
