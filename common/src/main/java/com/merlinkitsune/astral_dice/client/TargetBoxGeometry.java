package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.client.TargetVisuals.Tint;
import com.merlinkitsune.astral_dice.client.TargetVisuals.Vertex;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Project the existing selection frame, without feeding display padding back into picking. */
final class TargetBoxGeometry {
    private record Frame(float left, float right, float bottom, float top, float depth,
                         float stroke, float arm, Tint tint, boolean locked) {}

    private final List<Frame> frames = new ArrayList<>();
    private final Vec3 eye;
    private final Vector3f right, up, back;

    TargetBoxGeometry(Vec3 eye, Quaternionfc camera) {
        this.eye = eye;
        right = new Vector3f(1, 0, 0).rotate(camera);
        up = new Vector3f(0, 1, 0).rotate(camera);
        back = new Vector3f(0, 0, 1).rotate(camera);
    }

    /** Camera-to-world: inverse of Forge 1.20.1 GameRenderer's X(pitch) then Y(yaw+180) view. */
    static Quaternionf forgeView(float yaw, float pitch) {
        float radians = (float) Math.PI / 180;
        return new Quaternionf().rotationYXZ(-(yaw + 180) * radians, -pitch * radians, 0);
    }

    boolean isEmpty() {
        return frames.isEmpty();
    }

    void add(AABB box, Matrix4d frameToWorld, float width, int rgb, boolean locked) {
        // Enclose all eight projected corners, including pitched views and rotated Sable frames.
        // Work in slopes (screen coordinates before FOV scaling); rebase before casting to float.
        double left = Double.POSITIVE_INFINITY, bottom = left, near = left;
        double rightmost = -left, top = -left;
        Vector3d p = new Vector3d();
        for (int i = 0; i < 8; i++) {
            p.set((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY,
                    (i & 4) == 0 ? box.minZ : box.maxZ);
            if (frameToWorld != null) frameToWorld.transformPosition(p);
            double x = p.x - eye.x, y = p.y - eye.y, z = p.z - eye.z;
            double depth = -(x * back.x + y * back.y + z * back.z);
            // A frame straddling the eye has no finite enclosing projection.
            if (depth <= 0.05) return;
            double u = (x * right.x + y * right.y + z * right.z) / depth;
            double v = (x * up.x + y * up.y + z * up.z) / depth;
            left = Math.min(left, u);
            rightmost = Math.max(rightmost, u);
            bottom = Math.min(bottom, v);
            top = Math.max(top, v);
            near = Math.min(near, depth);
        }

        float span = (float) (Math.min(rightmost - left, top - bottom) * near);
        if (!(span > 0)) return;
        float depth = (float) near;
        float stroke = Math.max(Math.min(width * 0.38F, span * 0.04F), depth * (locked ? 0.0027F : 0.001F));
        float pad = stroke * (locked ? 1.6F : 0.75F);
        float arm = Math.min((span + 2 * pad) * 0.32F, Math.max(stroke * 3, span * (locked ? 0.25F : 0.16F)));
        frames.add(new Frame((float) (left * near) - pad, (float) (rightmost * near) + pad,
                (float) (bottom * near) - pad, (float) (top * near) + pad,
                depth, stroke, arm, Tint.of(rgb), locked));
    }

    void draw(Vertex out, float seconds, boolean glow) {
        float pulse = 0.23F + 0.05F * (float) Math.sin(seconds * Math.PI);
        for (Frame f : frames) {
            if (glow && !f.locked) continue;
            // The front plane shares the frame's perspective and uses normal world depth testing.
            Vertex plane = (x, y, z, color, alpha) -> out.put(
                    x * right.x + y * up.x - f.depth * back.x,
                    x * right.y + y * up.y - f.depth * back.y,
                    x * right.z + y * up.z - f.depth * back.z, color, alpha);
            for (int corner = 0; corner < 4; corner++) {
                float x = corner < 2 ? f.left : f.right;
                float y = (corner & 1) == 0 ? f.bottom : f.top;
                float sx = corner < 2 ? 1 : -1;
                float sy = (corner & 1) == 0 ? 1 : -1;
                float w = f.stroke * (glow ? 1.7F : 0.5F);
                float alpha = glow ? pulse : 1;
                int core = !glow && f.locked ? f.tint.highlight : f.tint.base;
                bar(plane, x, y, sx * f.arm, 0, w, core, f.tint.base, alpha);
                bar(plane, x, y, 0, sy * f.arm, w, core, f.tint.base, alpha);
                if (!f.locked) continue;
                float radius = Math.min(f.stroke * 2.25F, f.arm * 0.42F);
                float cx = x + sx * radius * 0.48F, cy = y + sy * radius * 0.48F;
                if (glow) {
                    gem(plane, cx, cy, radius * 1.55F, f.tint.base, pulse);
                } else {
                    gem(plane, cx, cy, radius, f.tint.base, 1);
                    gem(plane, cx, cy, radius * 0.72F, TargetVisuals.GOLD, 1);
                    gem(plane, cx, cy, radius * 0.36F, TargetVisuals.LIGHT, 1);
                }
            }
        }
    }

    private static void bar(Vertex out, float x, float y, float dx, float dy, float w,
                            int inner, int tip, float alpha) {
        float u = Math.signum(-dy) * w, v = Math.signum(dx) * w;
        out.put(x - u, y - v, 0, inner, alpha);
        out.put(x + dx - u * 0.48F, y + dy - v * 0.48F, 0, tip, alpha);
        out.put(x + dx + u * 0.48F, y + dy + v * 0.48F, 0, tip, alpha);
        out.put(x + u, y + v, 0, inner, alpha);
    }

    private static void gem(Vertex out, float x, float y, float r, int rgb, float alpha) {
        out.put(x - r, y, 0, rgb, alpha);
        out.put(x, y - r, 0, rgb, alpha);
        out.put(x + r, y, 0, rgb, alpha);
        out.put(x, y + r, 0, rgb, alpha);
    }
}
