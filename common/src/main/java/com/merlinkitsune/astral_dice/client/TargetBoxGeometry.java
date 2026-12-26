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

/** Open corners on the actual selection box. Projection chooses the edges, never the hit test. */
final class TargetBoxGeometry {
    private record Point(float x, float y, float z, float u, float v, float depth) {}

    /** A real edge, with its direction in the image plane at the origin of the bracket. */
    private record Edge(float x, float y, float z, float u, float v, float length) {
        static Edge from(Point p, Point q) {
            // Perspective derivative: only divide by the visible endpoint's depth.
            // The other end can be behind the camera at melee distance.
            float u = q.u - p.u * (q.depth / p.depth);
            float v = q.v - p.v * (q.depth / p.depth);
            float len = (float) Math.sqrt(u * u + v * v);
            float inv = len > 1e-6F ? 1 / len : 0;
            return new Edge((q.x - p.x) * inv, (q.y - p.y) * inv, (q.z - p.z) * inv,
                    u * inv, v * inv, len);
        }

        float cross(Edge other) {
            return u * other.v - v * other.u;
        }

        float extent(Edge other) {
            return Math.min(length, other.length) * Math.abs(cross(other));
        }
    }

    private record Corner(Point p, Edge a, Edge b, float score, float stroke, float arm,
                          Tint tint, boolean locked) {
        void vertex(Vertex out, float s, float t, int color, float alpha) {
            out.put(p.x + a.x * s + b.x * t, p.y + a.y * s + b.y * t,
                    p.z + a.z * s + b.z * t, color, alpha);
        }

        void draw(Vertex out, boolean glow, float pulse) {
            float w = stroke;
            float m = locked ? w * 1.55F : w;
            if (glow) {
                // Only the inside fringe is translucent. Its edge meets the solid
                // stroke without drawing translucent quads on top of the gem.
                vertex(out, 2 * m, m, tint.base, pulse);
                vertex(out, arm, w * 0.55F, tint.base, pulse);
                vertex(out, arm, w * 2, tint.base, 0);
                vertex(out, 2 * m, 2 * m, tint.base, 0);
                vertex(out, m, 2 * m, tint.base, pulse);
                vertex(out, 2 * m, 2 * m, tint.base, 0);
                vertex(out, w * 2, arm, tint.base, 0);
                vertex(out, w * 0.55F, arm, tint.base, pulse);
                return;
            }

            int core = locked ? tint.highlight : tint.base;
            // Both tapered strokes meet the diamond exactly. Avoid coplanar overlapping quads.
            float start = locked ? m : 0;
            float inner = locked ? 2 * m : w;
            vertex(out, start, 0, core, 1);
            vertex(out, arm, 0, tint.base, 1);
            vertex(out, arm, w * 0.55F, tint.base, 1);
            vertex(out, inner, m, core, 1);
            vertex(out, 0, start, core, 1);
            vertex(out, m, inner, core, 1);
            vertex(out, w * 0.55F, arm, tint.base, 1);
            vertex(out, 0, arm, tint.base, 1);
            if (locked) {
                vertex(out, 0, m, TargetVisuals.GOLD, 1);
                vertex(out, m, 0, tint.base, 1);
                vertex(out, m * 2, m, TargetVisuals.LIGHT, 1);
                vertex(out, m, m * 2, TargetVisuals.GOLD, 1);
            }
        }
    }

    private final List<Corner> corners = new ArrayList<>();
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
        return corners.isEmpty();
    }

    void add(AABB box, Matrix4d frameToWorld, float width, int rgb, boolean locked) {
        Point[] points = new Point[8];
        Vector3d p = new Vector3d();
        boolean crossing = false;
        for (int i = 0; i < 8; i++) {
            p.set((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY,
                    (i & 4) == 0 ? box.minZ : box.maxZ);
            if (frameToWorld != null) frameToWorld.transformPosition(p);
            float x = (float) (p.x - eye.x), y = (float) (p.y - eye.y), z = (float) (p.z - eye.z);
            float depth = -(x * back.x + y * back.y + z * back.z);
            if (depth <= 0.05F) crossing = true;
            points[i] = new Point(x, y, z, x * right.x + y * right.y + z * right.z,
                    x * up.x + y * up.y + z * up.z, depth);
        }

        int first = corners.size();
        for (int i = 0; i < 8; i++) {
            Point origin = points[i];
            if (origin.depth <= 0.05F) continue;
            Edge x = Edge.from(origin, points[i ^ 1]);
            Edge y = Edge.from(origin, points[i ^ 2]);
            Edge z = Edge.from(origin, points[i ^ 4]);
            // Two rays at a silhouette corner enclose the third. At the near
            // plane there may be no silhouette, so rank visible points by
            // proximity to the view axis instead of dropping the whole box.
            Edge a = x, b = y;
            if (!encloses(x, y, z)) {
                if (encloses(y, z, x)) {
                    a = y;
                    b = z;
                } else if (encloses(z, x, y)) {
                    a = z;
                    b = x;
                } else if (!crossing) continue;
            }
            float score = crossing ? -(origin.u * origin.u + origin.v * origin.v) / (origin.depth * origin.depth)
                    : a.u * b.u + a.v * b.v;

            // An edge pointing almost at the eye can project to a fraction of a
            // pixel. Keep the same anchor but use its better exposed face.
            float xy = x.extent(y), yz = y.extent(z), zx = z.extent(x);
            float best = Math.max(xy, Math.max(yz, zx));
            if (crossing || a.extent(b) < best * 0.5F) {
                a = best == xy ? x : best == yz ? y : z;
                b = best == xy ? y : best == yz ? z : x;
            }
            if (Math.abs(a.cross(b)) < 0.01F) continue;
            if (a.cross(b) < 0) {
                Edge swap = a;
                a = b;
                b = swap;
            }
            float span = Math.min(a.length, b.length);
            // Also keep the three widths distinct when the angular minimum or size cap kicks in.
            boolean rejected = width >= 1 / 24F;
            float minimum = locked ? 0.0032F : rejected ? 0.0021F : 0.0011F;
            float cap = locked ? 0.078F : rejected ? 0.064F : 0.044F;
            float stroke = Math.min(span * cap, Math.max(width * 0.46F, origin.depth * minimum));
            float arm = Math.min(span * 0.34F, Math.max(stroke * 4, span * (locked ? 0.27F : 0.18F)));
            Corner c = new Corner(origin, a, b, score, stroke, arm, Tint.of(rgb), locked);
            int at = corners.size();
            while (at > first && corners.get(at - 1).score < score) at--;
            corners.add(at, c);
            if (corners.size() > first + 4) corners.remove(first + 4);
        }
    }

    private static boolean encloses(Edge a, Edge b, Edge c) {
        float turn = a.cross(b);
        return Math.abs(turn) > 0.01F && a.cross(c) * turn >= 0 && c.cross(b) * turn >= 0;
    }

    void draw(Vertex out, float seconds, boolean glow) {
        float pulse = 0.23F + 0.05F * (float) Math.sin(seconds * Math.PI);
        for (Corner c : corners) {
            if (!glow || c.locked) c.draw(out, glow, pulse);
        }
    }
}
