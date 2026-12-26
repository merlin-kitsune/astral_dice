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
    private record Point(float x, float y, float z, float u, float v, float depth) {
        // Signed distance from the camera to this face. The opposite point is
        // along the inward normal, also for a translated or rotated Sable box.
        float facing(Point opposite) {
            float dx = opposite.x - x, dy = opposite.y - y, dz = opposite.z - z;
            float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            return length > 0 ? (x * dx + y * dy + z * dz) / length : 0;
        }

        // Conservative guard around the normal 70-degree view, only used at the near plane.
        boolean inView() {
            return depth > 0.05F && Math.abs(u) < 1.25F * depth && Math.abs(v) < 0.75F * depth;
        }

        // Crop a face filling the view along its real edges, in camera-relative space.
        Point trim(Point other) {
            // Only a span straddling the axis can be clipped about it.
            // Perspective may give a vertical edge a large apparent width.
            boolean across = u * other.u < 0, upright = v * other.v < 0;
            if (!across && !upright) return this;
            boolean horizontal = across && (!upright || Math.abs(u - other.u) > Math.abs(v - other.v));
            float limit = horizontal ? 0.85F : 0.55F;
            float start = horizontal ? u : v, end = horizontal ? other.u : other.v;
            float excess = Math.abs(start) - limit * depth;
            float reach = Math.abs(end) + limit * other.depth;
            if (excess <= 0 || reach <= 0) return this;
            float t = excess / (excess + reach);
            float clippedDepth = depth + t * (other.depth - depth);
            if (clippedDepth <= 0.05F) {
                // A cut near the eye cannot use perspective. If the span is
                // already in view, keep it. Otherwise contract to a positive
                // width for the second axis to clip, never reverse its ends.
                if (inView() || other.inView()) return this;
                float half = limit * 0.05F;
                if (Math.abs(start) <= half) return this;
                t = (Math.abs(start) - half) / (Math.abs(start) + Math.abs(end));
                clippedDepth = depth + t * (other.depth - depth);
            }
            return new Point(x + t * (other.x - x), y + t * (other.y - y), z + t * (other.z - z),
                    u + t * (other.u - u), v + t * (other.v - v), clippedDepth);
        }
    }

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

        float dot(Edge other) {
            return u * other.u + v * other.v;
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
        for (int i = 0; i < 8; i++) {
            p.set((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY,
                    (i & 4) == 0 ? box.minZ : box.maxZ);
            if (frameToWorld != null) frameToWorld.transformPosition(p);
            float x = (float) (p.x - eye.x), y = (float) (p.y - eye.y), z = (float) (p.z - eye.z);
            float depth = -(x * back.x + y * back.y + z * back.z);
            points[i] = new Point(x, y, z, x * right.x + y * right.y + z * right.z,
                    x * up.x + y * up.y + z * up.z, depth);
        }

        // A face can support a bracket only on the camera side of the box.
        // Ignore nearly edge-on faces. Their short projected edges would
        // collapse the entire bracket, even for a distant full-size target.
        float[] facing = new float[6];
        float largest = 0;
        for (int axis = 0; axis < 3; axis++) {
            Point low = points[0], high = points[1 << axis];
            facing[2 * axis] = low.facing(high);
            facing[2 * axis + 1] = high.facing(low);
            largest = Math.max(largest, Math.max(facing[2 * axis], facing[2 * axis + 1]));
        }
        float threshold = largest * 0.2F;
        int faces = 0;
        for (float d : facing) if (d > threshold) faces++;
        // Trimming along an axis must never move a corner away from an
        // exposed face. Work on the vertical span first, then the width.
        trimEdges(points, facing, 1);
        trimEdges(points, facing, 0);
        trimEdges(points, facing, 2);
        // A width crop can bring a previously hidden upright edge into view.
        trimEdges(points, facing, 1);

        int first = corners.size();
        for (int i = 0; i < 8; i++) {
            Point origin = points[i];
            if (origin.depth <= 0.05F) continue;
            boolean side = facing[i & 1] > threshold;
            boolean end = facing[2 + ((i >> 1) & 1)] > threshold;
            boolean front = facing[4 + (i >> 2)] > threshold;
            int count = (side ? 1 : 0) + (end ? 1 : 0) + (front ? 1 : 0);
            // Use the outer outline of the exposed faces, omitting shared seams.
            // Inside the box (no exposed face), retain the faces ahead of the eye.
            if (faces > 0 && (count == 0 || count == faces && faces > 1)) continue;

            Edge x = Edge.from(origin, points[i ^ 1]);
            Edge y = Edge.from(origin, points[i ^ 2]);
            Edge z = Edge.from(origin, points[i ^ 4]);
            float xy = front || faces == 0 ? x.extent(y) : 0;
            float yz = side || faces == 0 ? y.extent(z) : 0;
            float zx = end || faces == 0 ? z.extent(x) : 0;
            float best = Math.max(xy, Math.max(yz, zx));
            // Reject degenerate projected faces by extent. A shallow angle
            // alone can still cover many pixels when the camera is close.
            if (best < 1e-6F) continue;
            // Break symmetric ties consistently across camera implementations.
            Edge a = x, b = y;
            if (xy < best * 0.9999F) {
                if (yz >= best * 0.9999F) {
                    a = y;
                    b = z;
                } else {
                    a = z;
                    b = x;
                }
            }
            // For a six-corner silhouette rank by its turn, but draw both
            // strokes on a single exposed face. The rear face is never eligible.
            float score = faces == 3 ? Math.min(x.dot(y), Math.min(y.dot(z), z.dot(x)))
                    : -(origin.u * origin.u + origin.v * origin.v) / (origin.depth * origin.depth);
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
            while (at > first && corners.get(at - 1).score < score - 1e-5F) at--;
            corners.add(at, c);
            if (corners.size() > first + 4) corners.remove(first + 4);
        }
    }

    private static void trimEdges(Point[] points, float[] facing, int axis) {
        if (facing[2 * axis] > 0 || facing[2 * axis + 1] > 0) return;
        int bit = 1 << axis;
        for (int i = 0; i < 8; i++) {
            if ((i & bit) != 0) continue;
            Point low = points[i], high = points[i | bit];
            points[i] = low.trim(high);
            points[i | bit] = high.trim(low);
        }
    }

    void draw(Vertex out, float seconds, boolean glow) {
        float pulse = 0.23F + 0.05F * (float) Math.sin(seconds * Math.PI);
        for (Corner c : corners) {
            if (!glow || c.locked) c.draw(out, glow, pulse);
        }
    }
}
