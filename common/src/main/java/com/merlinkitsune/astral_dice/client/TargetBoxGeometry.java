package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.client.TargetVisuals.Tint;
import com.merlinkitsune.astral_dice.client.TargetVisuals.Vertex;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Matrix4fc;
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

        // Keep trimming if walking moves a near endpoint past the crosshair.
        // Ease out as the opposite end approaches the same viewport edge.
        private float trimFraction(float start, float end, float otherDepth, float limit) {
            float excess = Math.abs(start) - limit * depth;
            float reach = limit * otherDepth - Math.signum(start) * end;
            if (excess <= 0 || reach <= 0) return 0;
            return excess / (excess + reach) * Math.min(1, reach / (limit * otherDepth));
        }

        float crop(Point other, float limitX, float limitY) {
            return Math.max(trimFraction(u, other.u, other.depth, limitX),
                    trimFraction(v, other.v, other.depth, limitY));
        }

        Point towards(Point other, float t) {
            if (t <= 0) return this;
            return new Point(x + t * (other.x - x), y + t * (other.y - y), z + t * (other.z - z),
                    u + t * (other.u - u), v + t * (other.v - v), depth + t * (other.depth - depth));
        }

        Point trim(Point other, float limitX, float limitY) {
            // When an endpoint crosses the near plane, guard each axis independently.
            // Perspective may give a vertical edge a large apparent width.
            boolean across = u * other.u < 0, upright = v * other.v < 0;
            if (!across && !upright) return this;
            boolean horizontal = across && (!upright || Math.abs(u - other.u) > Math.abs(v - other.v));
            float limit = horizontal ? limitX : limitY;
            float start = horizontal ? u : v, end = horizontal ? other.u : other.v;
            float excess = Math.abs(start) - limit * depth;
            float reach = Math.abs(end) + limit * other.depth;
            if (excess <= 0 || reach <= 0) return this;
            float t = excess / (excess + reach);
            float clippedDepth = depth + t * (other.depth - depth);
            if (clippedDepth <= 0.05F) {
                // Protect this axis independently: an edge outside the other
                // axis can still become visible after the perpendicular crop.
                float guard = horizontal ? 1.25F : 0.75F;
                if (Math.abs(start) <= guard * depth || Math.abs(end) <= guard * other.depth) return this;
                // A cut near the eye cannot use perspective. Contract to a
                // positive width for the next axis without reversing the ends.
                float half = limit * 0.05F;
                if (Math.abs(start) <= half) return this;
                t = (Math.abs(start) - half) / (Math.abs(start) + Math.abs(end));
            }
            return towards(other, t);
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
    private Matrix4fc projection;
    private float viewX = 1.25F, viewY = 0.70F;

    // Read the world projection, including potion or item FOV modifiers.
    void fitView(Matrix4fc projection) {
        float x = Math.abs(projection.m00()), y = Math.abs(projection.m11());
        if (x > 0 && y > 0 && Float.isFinite(x + y)) {
            this.projection = projection;
            viewX = 1 / x;
            viewY = 1 / y;
        }
    }

    private final Vector3f clipPoint = new Vector3f();

    private boolean project(float u, float v, float d, Vector3f out) {
        Matrix4fc m = projection;
        out.set(m.m00() * u + m.m10() * v + m.m20() * d + m.m30(),
                m.m01() * u + m.m11() * v + m.m21() * d + m.m31(),
                m.m03() * u + m.m13() * v + m.m23() * d + m.m33());
        return out.z >= 0.05F && Math.abs(out.x) <= out.z && Math.abs(out.y) <= out.z;
    }

    // An arm may cross a screen corner with every vertex outside. Clip
    // each solid quad before comparing its projected area. One scratch
    // pair per view, reused for every candidate. Each of the five
    // planes adds at most one vertex to a convex quad.
    private ViewProbe probe;

    private final class ViewProbe implements Vertex {
        private Vector3f[] input = new Vector3f[9], output = new Vector3f[9];
        private int count;
        private double area, total;

        ViewProbe() {
            for (int i = 0; i < input.length; i++) {
                input[i] = new Vector3f();
                output[i] = new Vector3f();
            }
        }

        @Override
        public void put(float x, float y, float z, int color, float alpha) {
            // Keep camera bob and hurt transforms, including translation.
            float u = right.dot(x, y, z), v = up.dot(x, y, z), d = back.dot(x, y, z);
            project(u, v, d, input[count++]);
            if (count != 4) return;
            clip(0);
            total += polygonArea();
            for (int plane = 1; plane < 5 && count >= 3; plane++) clip(plane);
            area += polygonArea();
            count = 0;
        }

        private double polygonArea() {
            double twiceArea = 0;
            for (int i = 0; count >= 3 && i < count; i++) {
                Vector3f p = input[i], q = input[(i + 1) % count];
                twiceArea += ((double) p.x * q.y - (double) p.y * q.x) / ((double) p.z * q.z);
            }
            return Math.abs(twiceArea) * 0.5;
        }

        private float distance(Vector3f p, int plane) {
            return switch (plane) {
                case 0 -> p.z - 0.05F;
                case 1 -> p.z - p.x;
                case 2 -> p.z + p.x;
                case 3 -> p.z - p.y;
                default -> p.z + p.y;
            };
        }

        private void clip(int plane) {
            int n = 0;
            Vector3f a = input[count - 1];
            float da = distance(a, plane);
            for (int i = 0; i < count; i++) {
                Vector3f b = input[i];
                float db = distance(b, plane);
                if ((da < 0 && db > 0) || (da > 0 && db < 0)) {
                    output[n++].set(a).lerp(b, da / (da - db));
                }
                if (db >= 0) output[n++].set(b);
                a = b;
                da = db;
            }
            Vector3f[] swap = input;
            input = output;
            output = swap;
            count = n;
        }
    }

    // The render-only transition includes the near clip plane, plus room
    // for the vanilla view bob. Never inflate the box used by the selector.
    static boolean needsFocus(Vec3 camera, AABB box, Matrix4d frameToWorld) {
        Vector3d eye = new Vector3d(camera.x, camera.y, camera.z);
        if (frameToWorld != null) frameToWorld.invertAffine(new Matrix4d()).transformPosition(eye);
        return box.inflate(0.18D).contains(eye.x, eye.y, eye.z);
    }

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
        float overflow = 0;
        for (int i = 0; i < 8; i++) {
            p.set((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY,
                    (i & 4) == 0 ? box.minZ : box.maxZ);
            if (frameToWorld != null) frameToWorld.transformPosition(p);
            float x = (float) (p.x - eye.x), y = (float) (p.y - eye.y), z = (float) (p.z - eye.z);
            float u = right.dot(x, y, z), v = up.dot(x, y, z), d = back.dot(x, y, z);
            if (projection == null) {
                points[i] = new Point(x, y, z, u, v, -d);
                continue;
            }
            // Trim in the same projected space used to measure the quads.
            // The camera's bob translation can exceed half a close face.
            if (!project(u, v, d, clipPoint)) {
                float edge = Math.max(Math.abs(clipPoint.x), Math.abs(clipPoint.y));
                overflow = clipPoint.z <= 0.05F ? 1 : Math.max(overflow, edge / clipPoint.z - 1);
            }
            points[i] = new Point(x, y, z, clipPoint.x * viewX, clipPoint.y * viewY, clipPoint.z);
        }

        // Keep a fully visible silhouette intact. Ease the crop in over the
        // first 20% of overshoot, independently of the configured FOV.
        if (projection == null || overflow <= 0) {
            build(points, width, rgb, locked, viewX, viewY, 1, true);
            return;
        }
        float crop = Math.min(1, overflow * 5);
        float limitX = viewX + crop * (Math.min(0.85F, viewX * 0.70F) - viewX);
        float limitY = viewY + crop * (Math.min(0.55F, viewY * 0.80F) - viewY);
        int first = corners.size();
        build(points.clone(), width, rgb, locked, limitX, limitY, 1, true);
        double area = visibleArea(first);
        // A fully readable frame must follow the actual view. Equivalent
        // areas alone cannot break ties: bob translates the alternatives.
        // Restore the fallback gradually as coverage is lost. A collapsed
        // subpixel frame has little coverage even when entirely on screen.
        double missing = 1 - area / Math.max(0.0001, probe.total);
        if (missing <= 0) return;

        // Compare both reaches at exactly the same capped width. Only once
        // the choice is made, ease the cap for an almost completely clipped
        // fragment. A small but fully readable frame must not grow at the edge.
        double total = probe.total;
        int split = corners.size();
        // Rank the alternate corners in the unmodified camera basis.
        // Otherwise bob can discard the same visible arms in both builds.
        // Measure both with the actual world projection, including bob.
        Point[] originalPoints = new Point[points.length];
        for (int i = 0; i < points.length; i++) {
            Point q = points[i];
            originalPoints[i] = new Point(q.x, q.y, q.z, right.dot(q.x, q.y, q.z),
                    up.dot(q.x, q.y, q.z), -back.dot(q.x, q.y, q.z));
        }
        build(originalPoints.clone(), width, rgb, locked, 0.85F, 0.55F, 1, false);
        double originalArea = visibleArea(split);
        // Ease in the alternative as the box leaves the viewport. Use
        // the same area comparison throughout, with no visibility cutoff.
        boolean original = originalArea * crop * missing > area || area == 0;
        if (original) {
            corners.subList(first, split).clear();
            area = originalArea;
            total = probe.total;
        } else {
            corners.subList(split, corners.size()).clear();
        }
        double fragment = Math.min(0.004, total * 0.20);
        if (area < fragment) {
            corners.subList(first, corners.size()).clear();
            build(original ? originalPoints : points, width, rgb, locked,
                    original ? 0.85F : limitX, original ? 0.55F : limitY,
                    (float) (area / fragment), !original);
        }
    }

    private double visibleArea(int first) {
        if (probe == null) probe = new ViewProbe();
        probe.area = probe.total = 0;
        for (int i = first; i < corners.size(); i++) {
            corners.get(i).draw(probe, false, 0);
        }
        return probe.area;
    }

    private void build(Point[] points, float width, int rgb, boolean locked,
                       float limitX, float limitY, float capStrength, boolean cropGrazing) {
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
        // Only faces supporting a bracket need their normal held fixed.
        // A nearly edge-on top can otherwise keep all four
        // corners outside the image while the width crop shortens the arms.
        float hold = cropGrazing ? threshold : 0;
        boolean adaptive = cropGrazing && largest > 0.05F;
        if (!cropGrazing || limitX < viewX || limitY < viewY) {
            trimEdges(points, facing, limitX, limitY, hold, adaptive, 1);
            trimEdges(points, facing, limitX, limitY, hold, adaptive, 0);
            trimEdges(points, facing, limitX, limitY, hold, adaptive, 2);
            // A width crop can bring a previously hidden upright edge into view.
            trimEdges(points, facing, limitX, limitY, hold, adaptive, 1);
        }

        float thicknessLimit = Math.max(0, Math.min(1, (largest - 0.10F) / 0.08F));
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
            // Cap apparent thickness independently from the arms. The arms
            // must still reach into narrow fields of view. Preserve the sliver
            // that survives clipping when a face crosses the near plane.
            float angularCap = locked ? 0.009F : rejected ? 0.006F : 0.003F;
            stroke -= capStrength * thicknessLimit * Math.max(0, stroke - origin.depth * angularCap);
            Corner c = new Corner(origin, a, b, score, stroke, arm, Tint.of(rgb), locked);
            int at = corners.size();
            while (at > first && corners.get(at - 1).score < score - 1e-5F) at--;
            corners.add(at, c);
            if (corners.size() > first + 4) corners.remove(first + 4);
        }
    }

    private static void trimEdges(Point[] points, float[] facing, float limitX, float limitY,
                                  float hold, boolean adaptive, int axis) {
        if (facing[2 * axis] > hold || facing[2 * axis + 1] > hold) return;
        int bit = 1 << axis;
        for (int i = 0; i < 8; i++) {
            if ((i & bit) != 0) continue;
            Point low = points[i], high = points[i | bit];
            if (adaptive && low.depth > 0.05F && high.depth > 0.05F) {
                // Both ends can be outside on different axes. Share a single
                // budget so they never trade places or collapse into one point.
                float a = low.crop(high, limitX, limitY);
                float b = high.crop(low, limitX, limitY);
                // Fade trimming out from 98% to 108% combined demand.
                float scale = Math.max(0, Math.min(1, (1.08F - a - b) * 10));
                Point start = low.towards(high, a * scale);
                Point end = high.towards(low, b * scale);
                // Blend both endpoints together as either nears the clip plane.
                float blend = (Math.min(low.depth, high.depth) - 0.05F) / 0.10F;
                if (blend < 1) {
                    start = low.trim(high, limitX, limitY).towards(start, blend);
                    end = high.trim(low, limitX, limitY).towards(end, blend);
                }
                points[i] = start;
                points[i | bit] = end;
            } else {
                points[i] = low.trim(high, limitX, limitY);
                points[i | bit] = high.trim(low, limitX, limitY);
            }
        }
    }

    void draw(Vertex out, float seconds, boolean glow) {
        float pulse = 0.23F + 0.05F * (float) Math.sin(seconds * Math.PI);
        for (Corner c : corners) {
            if (!glow || c.locked) c.draw(out, glow, pulse);
        }
    }
}
