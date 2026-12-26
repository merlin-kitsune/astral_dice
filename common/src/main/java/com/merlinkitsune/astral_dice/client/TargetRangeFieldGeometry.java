package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.client.TargetVisuals.Tint;
import com.merlinkitsune.astral_dice.client.TargetVisuals.Vertex;

/** Local ground geometry. The bright edge stays at the supplied radius throughout the pulse. */
final class TargetRangeFieldGeometry {
    private static final int SEGMENTS = 128;
    private static final float Y = 0.03F;
    private static final float[] COS = new float[SEGMENTS + 1];
    private static final float[] SIN = new float[SEGMENTS + 1];

    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            double a = i * (2 * Math.PI / SEGMENTS);
            COS[i] = (float) Math.cos(a);
            SIN[i] = (float) Math.sin(a);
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
        for (int i = 0; i < SEGMENTS; i++) {
            // Short breaks on the support ring distinguish the two radii even without colour.
            if (ally && (i + 1) % 16 < 2) continue;
            band(out, i, r - 7 * w, Y, tint.base, 0, r - w, Y, tint.base, 0.24F);
            band(out, i, r - w, Y, tint.base, pulse, r, Y, tint.highlight, 1);
            // Narrow luminous lip for a grazing view. No full-height curtain or moving wavefront.
            band(out, i, r, Y, tint.highlight, pulse, r, Y + w * 1.2F, tint.base, 0);
        }
        for (int i = 0; i < SEGMENTS; i += 4) {
            if (i % (ally ? 16 : 32) == 0) {
                float size = w * (ally ? 3 : 4);
                diamond(out, i, r, size, w * 1.6F, tint.base);
                diamond(out, i, r, size * 0.62F, w, TargetVisuals.LIGHT);
            } else if (!ally || i % 8 == 0) {
                float start = r - w * (ally ? 1 : 2.1F);
                float end = start - w * (ally ? 1 : i % 8 == 0 ? 2.7F : 1.6F);
                float half = w * 0.32F;
                mark(out, i, start, -half, TargetVisuals.GOLD);
                mark(out, i, end, -half, TargetVisuals.GOLD);
                mark(out, i, end, half, TargetVisuals.GOLD);
                mark(out, i, start, half, TargetVisuals.GOLD);
            }
        }
    }

    private static void band(Vertex out, int i, float a, float ay, int ca, float aa,
                             float b, float by, int cb, float ab) {
        out.put(COS[i] * a, ay, SIN[i] * a, ca, aa);
        out.put(COS[i + 1] * a, ay, SIN[i + 1] * a, ca, aa);
        out.put(COS[i + 1] * b, by, SIN[i + 1] * b, cb, ab);
        out.put(COS[i] * b, by, SIN[i] * b, cb, ab);
    }

    private static void diamond(Vertex out, int i, float r, float length, float half, int rgb) {
        mark(out, i, r + length, 0, rgb);
        mark(out, i, r, -half, rgb);
        mark(out, i, r - length, 0, rgb);
        mark(out, i, r, half, rgb);
    }

    private static void mark(Vertex out, int i, float radial, float tangent, int rgb) {
        float lift = rgb == TargetVisuals.LIGHT ? 0.012F : 0.006F;
        out.put(COS[i] * radial - SIN[i] * tangent, Y + lift, SIN[i] * radial + COS[i] * tangent, rgb, 1);
    }
}
