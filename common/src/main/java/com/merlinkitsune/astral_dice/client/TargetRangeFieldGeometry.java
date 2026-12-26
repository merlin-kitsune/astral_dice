package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.client.TargetVisuals.Tint;
import com.merlinkitsune.astral_dice.client.TargetVisuals.Vertex;

/** Local ground geometry. The bright edge stays at the supplied radius throughout the pulse. */
final class TargetRangeFieldGeometry {
    private static final int SEGMENTS = 128;
    private static final float Y = 0.03F;
    private record Ray(float x, float z) {
        Ray turn(float cos, float sin) {
            return new Ray(x * cos - z * sin, z * cos + x * sin);
        }

        void put(Vertex out, float radius, float y, int rgb, float alpha) {
            out.put(x * radius, y, z * radius, rgb, alpha);
        }

        void mark(Vertex out, float radial, float tangent, int rgb) {
            out.put(x * radial - z * tangent, Y + 0.006F, z * radial + x * tangent, rgb, 1);
        }
    }

    private static final Ray[] RAYS = new Ray[SEGMENTS + 1];

    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = i * (2 * Math.PI / SEGMENTS);
            RAYS[i] = new Ray((float) Math.cos(a), (float) Math.sin(a));
        }
    }

    private TargetRangeFieldGeometry() {}

    static void boundary(Vertex out, double radius, int rgb, float seconds) {
        if (!(radius > 0.01)) return;
        float r = (float) radius;
        Tint tint = Tint.of(rgb);
        boolean ally = tint == Tint.MINT;
        float w = Math.min(r * 0.06F, Math.max(0.035F, Math.min(0.075F, r * 0.011F)));
        float pulse = 0.87F + 0.09F * (float) Math.sin(seconds * Math.PI);
        // Leave the compass diamonds clear even when the renderer sorts translucent
        // quads back to front. Cut the arcs along the circle, never change its radius.
        float gapSin = Math.min(0.04F, 1.6F * w / r);
        float gapCos = (float) Math.sqrt(1 - gapSin * gapSin);
        for (int i = 0; i < SEGMENTS; i++) {
            // Short breaks on the support ring distinguish the two radii even without colour.
            if (ally && (i + 1) % 16 < 2) continue;
            Ray from = RAYS[i], to = RAYS[i + 1];
            if (i % 32 == 0) from = from.turn(gapCos, gapSin);
            if ((i + 1) % 32 == 0) to = to.turn(gapCos, -gapSin);
            band(out, from, to, r - 7 * w, Y, tint.base, 0, r - w, Y, tint.base, 0.24F);
            band(out, from, to, r - w, Y, tint.base, pulse, r, Y, tint.highlight, 1);
            // Narrow luminous lip for a grazing view. No full-height curtain or moving wavefront.
            band(out, from, to, r, Y, tint.highlight, pulse, r, Y + w * 1.2F, tint.base, 0);
        }
        for (int i = 0; i < SEGMENTS; i += 4) {
            if (i % (ally ? 16 : 32) == 0) {
                float size = w * (ally ? 3 : 4);
                diamond(out, RAYS[i], r, size, w * 1.6F, tint.base);
            } else if (!ally || i % 8 == 0) {
                float start = r - w * (ally ? 1 : 2.1F);
                float end = start - w * (ally ? 1 : i % 8 == 0 ? 2.7F : 1.6F);
                float half = w * 0.32F;
                RAYS[i].mark(out, start, -half, TargetVisuals.GOLD);
                RAYS[i].mark(out, end, -half, TargetVisuals.GOLD);
                RAYS[i].mark(out, end, half, TargetVisuals.GOLD);
                RAYS[i].mark(out, start, half, TargetVisuals.GOLD);
            }
        }
    }

    private static void band(Vertex out, Ray from, Ray to, float a, float ay, int ca, float aa,
                             float b, float by, int cb, float ab) {
        from.put(out, a, ay, ca, aa);
        to.put(out, a, ay, ca, aa);
        to.put(out, b, by, cb, ab);
        from.put(out, b, by, cb, ab);
    }

    private static void diamond(Vertex out, Ray ray, float r, float length, float half, int rgb) {
        // A rim and an inset centre, with shared edges and no overlapping layers.
        float x = length, z = 0;
        for (int i = 0; i < 4; i++) {
            float nx = i == 1 ? -length : i == 3 ? length : 0;
            float nz = i == 0 ? -half : i == 2 ? half : 0;
            ray.mark(out, r + x, z, rgb);
            ray.mark(out, r + nx, nz, rgb);
            ray.mark(out, r + nx * 0.62F, nz * 0.62F, rgb);
            ray.mark(out, r + x * 0.62F, z * 0.62F, rgb);
            x = nx;
            z = nz;
        }
        ray.mark(out, r + length * 0.62F, 0, TargetVisuals.LIGHT);
        ray.mark(out, r, -half * 0.62F, TargetVisuals.LIGHT);
        ray.mark(out, r - length * 0.62F, 0, TargetVisuals.LIGHT);
        ray.mark(out, r, half * 0.62F, TargetVisuals.LIGHT);
    }
}
