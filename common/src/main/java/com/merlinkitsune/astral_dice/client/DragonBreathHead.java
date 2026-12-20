package com.merlinkitsune.astral_dice.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Block dragon in cast-local space. The breath nozzle and jaw share the skull transform. */
final class DragonBreathHead {
    private static final int BONE = 0xEBE0F6;
    private static final int LILAC = 0xB69BD5;
    private static final int FANG = 0xFFF1DE;
    private final DragonBreathGeometry.Vertex sink;
    private final Vector3f[] corners = new Vector3f[8];
    private final Matrix4f pose;
    private final int alpha;

    private DragonBreathHead(DragonBreathGeometry.Vertex sink, Matrix4f pose, int alpha) {
        this.sink = sink;
        this.pose = pose;
        this.alpha = alpha;
        for (int i = 0; i < corners.length; i++) corners[i] = new Vector3f();
    }

    static Vector3f draw(DragonBreathPreview.Frame frame, DragonBreathGeometry.Vertex sink) {
        float t = frame.age();
        boolean large = frame.radius() == 6;
        float appear = DragonBreathGeometry.clamp((t - 9) / 6) * DragonBreathGeometry.clamp((27 - t) / 4);
        float size = (0.87F + 0.13F * appear) * (large ? 1.13F : 1);
        float height = (large ? 4.72F : 3.55F) + Math.max(0, frame.height() - 2)
                - 0.054F * (float) Math.sin((t - 13) * 0.49);
        float tilt = 0.40F + 0.13F * DragonBreathGeometry.smooth((t - 13) / 6);
        Matrix4f skull = new Matrix4f().rotationY(frame.yaw())
                .translate(large ? 2.26F : 1.96F, height, -0.86F)
                .rotateY(-1.12F).rotateX(tilt).scale(size);
        Vector3f mouth = skull.transformPosition(new Vector3f(0, -0.43F, 0.98F));
        if (appear > 0) {
            DragonBreathHead head = new DragonBreathHead(sink, skull, Math.round(238 * appear));
            head.skull();
            float open = DragonBreathGeometry.smooth((t - 12) / 6) * DragonBreathGeometry.smooth((27 - t) / 4);
            skull.translate(0, -0.32F, 0.16F).rotateX(0.13F + 0.34F * open);
            head.jaw();
        }
        return mouth;
    }

    private void skull() {
        box(0, 0, -0.2F, 1.05F, 0.81F, 0.98F, 0xC5B2DF);
        box(0, 0.27F, -0.17F, 0.95F, 0.36F, 0.92F, BONE);
        box(0, 0.11F, 0.34F, 0.75F, 0.42F, 0.76F, 0xE4D5EE);
        box(0, 0.035F, 0.82F, 0.74F, 0.34F, 0.4F, BONE);
        box(0, -0.135F, 0.76F, 0.68F, 0.13F, 0.45F, 0x784A95);
        box(0, -0.34F, -0.04F, 0.87F, 0.25F, 0.62F, 0x9882B5);
        box(0, 0.45F, -0.17F, 0.25F, 0.18F, 0.55F, LILAC);
        box(0, 0.51F, -0.43F, 0.2F, 0.26F, 0.16F, 0x8564A9);
        for (int side = -1; side <= 1; side += 2) {
            // Backward-curving horns, cheek plates and recessed eyes.
            box(side * 0.37F, 0.43F, -0.47F, 0.27F, 0.35F, 0.36F, LILAC);
            box(side * 0.40F, 0.58F, -0.70F, 0.22F, 0.26F, 0.36F, 0xD5BEEE);
            box(side * 0.43F, 0.72F, -0.94F, 0.16F, 0.20F, 0.25F, FANG);
            box(side * 0.55F, -0.01F, -0.49F, 0.22F, 0.42F, 0.41F, LILAC);
            box(side * 0.68F, -0.06F, -0.71F, 0.16F, 0.25F, 0.37F, 0xD2BDEA);
            box(side * 0.478F, 0.10F, 0.115F, 0.18F, 0.22F, 0.4F, 0x442961);
            box(side * 0.493F, 0.093F, 0.174F, 0.175F, 0.106F, 0.28F, 0xFF97FF);
            box(side * 0.49F, 0.256F, 0.09F, 0.27F, 0.15F, 0.57F, BONE);
            box(side * 0.23F, 0.145F, 1.003F, 0.113F, 0.10F, 0.066F, 0x653E85);
            box(side * 0.28F, -0.197F, 0.885F, 0.119F, 0.23F, 0.114F, FANG);
            box(side * 0.29F, -0.148F, 0.59F, 0.094F, 0.154F, 0.114F, FANG);
        }
    }

    private void jaw() {
        box(0, 0, 0.417F, 0.62F, 0.136F, 0.85F, 0xC5B0DD);
        box(0, 0.085F, 0.42F, 0.48F, 0.09F, 0.67F, 0x8945AE);
        box(-0.245F, 0.114F, 0.706F, 0.09F, 0.15F, 0.102F, FANG);
        box(0.245F, 0.114F, 0.706F, 0.09F, 0.15F, 0.102F, FANG);
    }

    private void box(float x, float y, float z, float width, float height, float length, int color) {
        for (int i = 0; i < corners.length; i++) {
            pose.transformPosition(corners[i].set(x + ((i & 1) == 0 ? -0.5F : 0.5F) * width,
                    y + ((i & 2) == 0 ? -0.5F : 0.5F) * height,
                    z + ((i & 4) == 0 ? -0.5F : 0.5F) * length));
        }
        face(2, 6, 7, 3, color);
        face(4, 0, 1, 5, shade(color, 0.63F));
        face(6, 4, 5, 7, shade(color, 0.96F));
        face(3, 1, 0, 2, shade(color, 0.72F));
        face(7, 5, 1, 3, shade(color, 0.79F));
        face(2, 0, 4, 6, shade(color, 0.85F));
    }

    private static int shade(int color, float value) {
        return (int) ((color >> 16) * value) << 16
                | (int) (((color >> 8) & 255) * value) << 8 | (int) ((color & 255) * value);
    }

    private void face(int a, int b, int c, int d, int color) {
        vertex(corners[a], 80, 0, color);
        vertex(corners[b], 80, 16, color);
        vertex(corners[c], 96, 16, color);
        vertex(corners[d], 96, 0, color);
    }

    private void vertex(Vector3f p, int u, int v, int color) {
        sink.put(p.x, p.y, p.z, u, v, color, alpha);
    }
}
