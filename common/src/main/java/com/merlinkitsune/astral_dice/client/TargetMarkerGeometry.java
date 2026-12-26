package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.client.TargetVisuals.Tint;
import com.merlinkitsune.astral_dice.client.TargetVisuals.Vertex;
import com.merlinkitsune.astral_dice.target.GroundTargetActions.MarkerTone;

/** A single eight-face crystal. Only the floating part scales with distance. */
final class TargetMarkerGeometry {
    private final double x, y, z;
    private final Tint tint;
    private final float scale;

    TargetMarkerGeometry(double x, double y, double z, MarkerTone tone) {
        this.x = x;
        this.y = y;
        this.z = z;
        tint = switch (tone) {
            case GREEN -> Tint.MINT;
            case RED -> Tint.CORAL;
            case INVALID -> Tint.INVALID;
        };
        float distance = (float) Math.sqrt(x * x + y * y + z * z);
        // Shrink at arm's length. Past 8 blocks keep an angular size of ~3.2° high.
        scale = distance < 2.5F ? Math.max(0.60F, distance / 2.5F)
                : Math.min(2.5F, Math.max(1, distance / 8));
    }

    void crystal(Vertex sink, float seconds) {
        float bob = 0.035F * (float) Math.sin(seconds * Math.PI * 2 / 3);
        float radius = 0.125F * scale;
        float half = 0.225F * scale;
        Vertex out = sink.offset(x, y + 0.125F + bob + half, z);
        double angle = seconds * Math.PI / 4;
        float ax = radius * (float) Math.cos(angle);
        float az = radius * (float) Math.sin(angle);
        for (int i = 0; i < 4; i++) {
            float bx = -az, bz = ax;
            // Two outward triangles per edge in the existing QUADS buffer.
            int upper = switch (i) {
                case 0 -> tint.highlight;
                case 2 -> tint.shade;
                default -> tint.base;
            };
            int lower = i == 0 ? tint.base : i == 2 ? tint.dark : tint.shade;
            out.put(ax, 0, az, upper, 1);
            out.put(0, half, 0, tint.highlight, 1);
            out.put(bx, 0, bz, upper, 1);
            out.put(bx, 0, bz, upper, 1);

            out.put(bx, 0, bz, lower, 1);
            out.put(0, -half, 0, tint.dark, 1);
            out.put(ax, 0, az, lower, 1);
            out.put(ax, 0, az, lower, 1);
            ax = bx;
            az = bz;
        }
    }

    void footprint(Vertex sink) {
        Vertex out = sink.offset(x, y + 0.035, z);
        // A broken square, inset from block edges. Never round a free aim point to a block centre.
        for (int i = 0; i < 4; i++) {
            float dx = i == 0 ? 1 : i == 2 ? -1 : 0;
            float dz = i == 1 ? 1 : i == 3 ? -1 : 0;
            float cx = (dx - dz) * 0.39F;
            float cz = (dx + dz) * 0.39F;
            strip(out, cx, cz, -dx, -dz, 0.21F, -1);
            strip(out, cx, cz, dz, -dx, 0.21F, 1);
            if (tint == Tint.INVALID) {
                strip(out, 0, 0, (dx - dz) * 0.7071F, (dx + dz) * 0.7071F, 0.29F, 0);
            }
        }
    }

    private void strip(Vertex out, float x, float z, float dx, float dz, float length, int miter) {
        float u = -dz * 0.019F, v = dx * 0.019F;
        float ex = x + dx * length, ez = z + dz * length;
        // Opposite mitres share a diagonal at the elbow. The invalid cross starts at its centre.
        float sx = u - miter * dx * 0.019F, sz = v - miter * dz * 0.019F;
        out.put(x + sx, 0, z + sz, tint.highlight, 1);
        out.put(ex + u, 0, ez + v, tint.base, 0.9F);
        out.put(ex - u, 0, ez - v, tint.base, 0.9F);
        out.put(x - sx, 0, z - sz, tint.highlight, 1);
    }
}
