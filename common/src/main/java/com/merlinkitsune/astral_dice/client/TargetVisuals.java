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

    void accents(Vertex out) {
        boxes.draw(out, seconds, true);
        for (Ring ring : rings) {
            TargetRangeFieldGeometry.boundary(out.offset(ring.x, ring.y, ring.z), ring.radius, ring.rgb, seconds);
        }
        if (marker != null) marker.footprint(out);
    }
}
