package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.target.GroundTargetActions.MarkerTone;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

/** Run with the module's main classes and compile classpath. No game instance or graphics context. */
public final class TargetVisualsTest {
    private record V(float x, float y, float z, int rgb, float a) {}

    private static final class Mesh extends ArrayList<V> implements TargetVisuals.Vertex {
        public void put(float x, float y, float z, int rgb, float a) {
            check(Float.isFinite(x + y + z) && a >= 0 && a <= 1, "invalid vertex");
            add(new V(x, y, z, rgb, a));
        }
    }

    private static void check(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    private static void close(double actual, double expected) {
        check(Math.abs(actual - expected) < 0.00002, actual + " != " + expected);
    }

    private static void markers() {
        for (MarkerTone tone : MarkerTone.values()) {
            for (int distance : new int[]{1, 4, 8, 12, 16}) {
                var marker = new TargetMarkerGeometry(0, 0, -distance, tone);
                Mesh feet = new Mesh();
                marker.footprint(feet);
                check(feet.size() == (tone == MarkerTone.INVALID ? 48 : 32), "invalid/corner marks");
                for (V v : feet) {
                    close(v.y, 0.035);
                    check(Math.abs(v.x) < 0.5 && Math.abs(v.z + distance) < 0.5, "changed block");
                }
                for (int j = 0; j < feet.size(); j += tone == MarkerTone.INVALID ? 12 : 8) {
                    check(feet.get(j).equals(feet.get(j + 7)) && feet.get(j + 3).equals(feet.get(j + 4)),
                            "disconnected block corner");
                }
                float scale = distance == 1 ? 0.6F : Math.max(1, distance / 8F);
                for (int i = 0; i <= 240; i++) {
                    float t = i / 10F;
                    Mesh mesh = new Mesh();
                    marker.crystal(mesh, t);
                    check(mesh.size() == 32, "octahedron");
                    V tip = mesh.get(5);
                    close(tip.x, 0);
                    close(tip.z, -distance);
                    close(tip.y, 0.125 + 0.035 * Math.sin(t * Math.PI * 2 / 3));
                    close(mesh.get(1).y - tip.y, 0.45 * scale);
                    close(mesh.get(0).x, 0.125 * scale * Math.cos(t * Math.PI / 4));
                    close(mesh.get(0).z + distance, 0.125 * scale * Math.sin(t * Math.PI / 4));
                    // Every face must point outwards in the back-face culled solid pass.
                    float reach = 0;
                    for (int j = 0; j < mesh.size(); j += 4) {
                        V a = mesh.get(j), b = mesh.get(j + 1), c = mesh.get(j + 2);
                        reach = Math.max(reach, Math.abs(a.x));
                        check((b.y - a.y) * ((c.z - a.z) * a.x - (c.x - a.x) * (a.z + distance)) > 0,
                                "inverted crystal face");
                    }
                    if (distance >= 8) check(2 * reach / distance > 0.021, "distant crystal too thin");
                }
            }
        }
    }

    private static void frames() {
        for (int color : new int[]{0xFF55FF55, 0xFF5555, 0xFFFF55}) {
            for (int distance : new int[]{3, 8, 32, 128}) {
                var box = new AABB(-0.4, -1, -0.4, 0.4, 1, 0.4);
                var camera = new Vec3(0, 0, distance);
                var plain = new TargetBoxGeometry(camera, new Quaternionf());
                plain.add(box, null, 1 / 16F, color, true);
                Mesh mesh = new Mesh();
                plain.draw(mesh, 0, false);
                check(!mesh.isEmpty() && mesh.size() % 4 == 0, "missing corners");
                int corners = 0;
                for (int i = 0; i < mesh.size(); i += 4) {
                    V a = mesh.get(i), b = mesh.get(i + 1), c = mesh.get(i + 2);
                    check((b.x - a.x) * (c.y - a.y) > (b.y - a.y) * (c.x - a.x), "culled corner");
                    check(Math.abs(a.x) > 0.08 && Math.abs(a.y) > 0.5, "covered target");
                    corners |= 1 << ((a.x < 0 ? 1 : 0) + (a.y < 0 ? 2 : 0));
                }
                check(corners == 15, "incomplete frame");

                // Sable: the same box in a distant translated frame, rotated by 90° around Y.
                var rotated = new TargetBoxGeometry(new Vec3(25000000, 70, distance), new Quaternionf());
                rotated.add(box, new Matrix4d().translation(25000000, 70, 0).rotateY(Math.PI / 2),
                        1 / 16F, color, true);
                Mesh other = new Mesh();
                rotated.draw(other, 0, false);
                sameVertices(mesh, other);
            }
        }
    }

    private static void cameras() {
        for (int turn = 0; turn < 8; turn++) {
            for (int pitch = -3; pitch <= 3; pitch++) {
                float yaw = turn * (float) Math.PI / 4;
                float tilt = pitch * (float) Math.PI / 8;
                var forge = TargetBoxGeometry.forgeView(turn * 45, pitch * 22.5F);
                var neo = new Quaternionf().rotationYXZ((float) Math.PI - yaw, -tilt, 0);
                var eye = new Vec3(3 * Math.sin(yaw) * Math.cos(tilt), 3 * Math.sin(tilt),
                        -3 * Math.cos(yaw) * Math.cos(tilt));
                var box = new AABB(-0.4, -1, -0.4, 0.4, 1, 0.4);
                Mesh first = new Mesh();
                Mesh second = new Mesh();
                var a = new TargetBoxGeometry(eye, forge);
                var b = new TargetBoxGeometry(eye, neo);
                a.add(box, null, 1 / 16F, 0xFF5555, true);
                b.add(box, null, 1 / 16F, 0xFFFF5555, true);
                a.draw(first, 0, false);
                b.draw(second, 0, false);
                sameVertices(first, second);
            }
        }
    }

    private static void sameVertices(Mesh a, Mesh b) {
        // Equivalent orientations may order equal-angle corners differently.
        check(!a.isEmpty() && a.size() == b.size(), "different frame sizes");
        Mesh rest = new Mesh();
        rest.addAll(b);
        for (V v : a) {
            V match = rest.stream().filter(w -> Math.abs(v.x - w.x) < 0.00002
                    && Math.abs(v.y - w.y) < 0.00002 && Math.abs(v.z - w.z) < 0.00002
                    && v.rgb == w.rgb && v.a == w.a).findFirst().orElseThrow(
                    () -> new AssertionError("different frames at " + v));
            rest.remove(match);
        }
    }

    private static Mesh frame(Vec3 eye, Quaternionf view, AABB box, float width) {
        return frame(eye, view, box, width, 70);
    }

    private static Mesh frame(Vec3 eye, Quaternionf view, AABB box, float width, int fov) {
        var frame = new TargetBoxGeometry(eye, view);
        frame.fitView(new org.joml.Matrix4f().perspective((float) Math.toRadians(fov), 16 / 9F, 0.05F, 256));
        frame.add(box, null, width, 0xFF5555, width == 1 / 16F);
        Mesh mesh = new Mesh();
        frame.draw(mesh, 0, false);
        check(!mesh.isEmpty(), "lost entire frame");
        frame.draw(mesh, 0, true);
        boolean inside = eye.x >= box.minX && eye.x <= box.maxX && eye.y >= box.minY
                && eye.y <= box.maxY && eye.z >= box.minZ && eye.z <= box.maxZ;
        for (int i = 0; i < mesh.size() && !inside; i += 4) {
            // All four vertices must lie on one face that is visible from the eye.
            boolean left = eye.x < box.minX, right = eye.x > box.maxX;
            boolean below = eye.y < box.minY, above = eye.y > box.maxY;
            boolean back = eye.z < box.minZ, front = eye.z > box.maxZ;
            for (int j = i; j < i + 4; j++) {
                V v = mesh.get(j);
                left &= Math.abs(v.x + eye.x - box.minX) < 1e-5;
                right &= Math.abs(v.x + eye.x - box.maxX) < 1e-5;
                below &= Math.abs(v.y + eye.y - box.minY) < 1e-5;
                above &= Math.abs(v.y + eye.y - box.maxY) < 1e-5;
                back &= Math.abs(v.z + eye.z - box.minZ) < 1e-5;
                front &= Math.abs(v.z + eye.z - box.maxZ) < 1e-5;
            }
            check(left || right || below || above || front || back, "hidden bracket at " + eye);
        }
        for (V v : mesh) {
            double x = v.x + eye.x, y = v.y + eye.y, z = v.z + eye.z;
            check(x >= box.minX - 1e-5 && x <= box.maxX + 1e-5
                    && y >= box.minY - 1e-5 && y <= box.maxY + 1e-5
                    && z >= box.minZ - 1e-5 && z <= box.maxZ + 1e-5, "outside frame " + v);
        }
        return mesh;
    }

    private static void checkProjection(Vec3 eye, AABB box, double pitch, int minVisible) {
        checkProjection(eye, box, 0, pitch, minVisible);
    }

    private static void checkProjection(Vec3 eye, AABB box, double yaw, double pitch, int minVisible) {
        checkProjection(eye, box, yaw, pitch, minVisible, 70);
    }

    private static void checkProjection(Vec3 eye, AABB box, double yaw, double pitch, int minVisible, int fov) {
        double angle = Math.toRadians(pitch);
        double turn = Math.toRadians(yaw);
        var view = new Quaternionf().rotationYXZ((float) turn, (float) -angle, 0);
        Mesh frame = frame(eye, view, box, 1 / 16F, fov);
        // Solid corners have twelve vertices. Project to 1920x1080 at the requested vertical FOV.
        double focal = 540 / Math.tan(Math.toRadians(fov * 0.5));
        int visible = 0;
        for (int i = 0; i + 11 < frame.size() && frame.get(i).a == 1; i += 12) {
            double left = 960, right = -960, bottom = 540, top = -540;
            for (int j = i; j < i + 12; j++) {
                V v = frame.get(j);
                double sideways = v.x * Math.cos(turn) - v.z * Math.sin(turn);
                double forward = -v.x * Math.sin(turn) - v.z * Math.cos(turn);
                double depth = forward * Math.cos(angle) - v.y * Math.sin(angle);
                if (depth < 0.05) continue;
                double x = sideways * focal / depth;
                double y = (v.y * Math.cos(angle) + forward * Math.sin(angle)) * focal / depth;
                left = Math.min(left, x);
                right = Math.max(right, x);
                bottom = Math.min(bottom, y);
                top = Math.max(top, y);
            }
            if (Math.min(960, right) - Math.max(-960, left) > 3
                    && Math.min(540, top) - Math.max(-540, bottom) > 3) visible++;
        }
        check(visible >= minVisible, "only " + visible + " visible at " + pitch);
    }

    private static void checkOblique(Vec3 eye, AABB box, float yaw, float pitch, float width) {
        var view = new Quaternionf().rotationYXZ((float) Math.toRadians(yaw), (float) Math.toRadians(-pitch), 0);
        Mesh mesh = frame(eye, view, box, width, 30);
        int inset = 0;
        double focal = 540 / Math.tan(Math.toRadians(15));
        for (V v : mesh) {
            if (v.a != 1) continue;
            var q = view.transformInverse(new org.joml.Vector3f(v.x, v.y, v.z));
            if (q.z < -0.05 && Math.abs(q.x * focal / q.z) < 956 && Math.abs(q.y * focal / q.z) < 536) inset++;
        }
        check(inset >= 2, "only " + inset + " arm vertices four pixels inside at " + yaw);
    }

    // Sample the strokes themselves. The entire quad can cross the lower
    // right viewport corner without having a single vertex inside.
    private static void crossingArm(Vec3 eye) {
        var view = new Quaternionf().rotationYXZ((float) Math.toRadians(-26), (float) Math.toRadians(-46), 0);
        Mesh mesh = frame(eye, view, new AABB(0.05, 0.05, -1.27, 0.95, 1.52, -0.37), 1 / 16F, 30);
        double focal = 540 / Math.tan(Math.toRadians(15));
        for (int i = 0; i < mesh.size() && mesh.get(i).a == 1; i += 4) {
            for (int j = 0; j < 4; j++) {
                V a = mesh.get(i + j), b = mesh.get(i + (j + 1) % 4);
                for (int step = 0; step <= 128; step++) {
                    float t = step / 128F;
                    var q = view.transformInverse(new org.joml.Vector3f(a.x + t * (b.x - a.x),
                            a.y + t * (b.y - a.y), a.z + t * (b.z - a.z)));
                    if (q.z < -0.05 && Math.abs(q.x * focal / q.z) < 959 && Math.abs(q.y * focal / q.z) < 539) return;
                }
            }
        }
        throw new AssertionError("lost crossing arm");
    }

    // Independent raster samples at two-pixel spacing in the actual viewport.
    private static int coverage(Vec3 eye, AABB box, float yaw, float pitch, float bob, float fov, boolean lowerOnly) {
        var view = new Quaternionf().rotationYXZ((float) Math.toRadians(yaw), (float) Math.toRadians(-pitch), 0);
        var geometry = new TargetBoxGeometry(eye, view);
        geometry.fitView(new org.joml.Matrix4f().perspective((float) Math.toRadians(fov), 16 / 9F, 0.05F, 256)
                .translate(0, bob, 0));
        geometry.add(box, null, 1 / 16F, 0xFF5555, true);
        Mesh mesh = new Mesh();
        geometry.draw(mesh, 0, false);
        double focal = 540 / Math.tan(Math.toRadians(fov / 2));
        int count = 0;
        for (int i = 0; i < mesh.size(); i += 4) {
            double[] x = new double[4], y = new double[4];
            double left = 960, right = -960, bottom = 540, top = -540;
            for (int j = 0; j < 4; j++) {
                V v = mesh.get(i + j);
                var q = view.transformInverse(new org.joml.Vector3f(v.x, v.y, v.z));
                x[j] = q.x * focal / -q.z;
                y[j] = (q.y + bob) * focal / -q.z;
                left = Math.min(left, x[j]);
                right = Math.max(right, x[j]);
                bottom = Math.min(bottom, y[j]);
                top = Math.max(top, y[j]);
            }
            for (double u = Math.max(-960, 2 * Math.floor(left / 2)) + 0.5; u < Math.min(960, right); u += 2) {
                for (double v = Math.max(-540, 2 * Math.floor(bottom / 2)) + 0.5; v < Math.min(540, top); v += 2) {
                    boolean inside = true;
                    for (int j = 0; j < 4; j++) {
                        int k = (j + 1) % 4;
                        if ((x[k] - x[j]) * (v - y[j]) < (y[k] - y[j]) * (u - x[j])) inside = false;
                    }
                    if (inside && (!lowerOnly || v < 0)) count++;
                }
            }
        }
        return count;
    }

    private static double topTip(AABB box, float pitch) {
        var view = new Quaternionf().rotationX((float) Math.toRadians(-pitch));
        Mesh mesh = frame(Vec3.ZERO, view, box, 1 / 16F, 70);
        double focal = 540 / Math.tan(Math.toRadians(35));
        return mesh.stream().filter(v -> v.a == 1)
                .map(v -> view.transformInverse(new org.joml.Vector3f(v.x, v.y, v.z)))
                .mapToDouble(q -> q.y * focal / -q.z).max().orElseThrow();
    }

    private static double lowerTip(Vec3 eye, AABB box, int fov, float bob) {
        var geometry = new TargetBoxGeometry(eye, new Quaternionf());
        geometry.fitView(new org.joml.Matrix4f().perspective((float) Math.toRadians(fov), 16 / 9F, 0.05F, 256)
                .translate(0, bob, 0));
        geometry.add(box, null, 1 / 128F, 0xFF5555, false);
        Mesh mesh = new Mesh();
        geometry.draw(mesh, 0, false);
        double focal = 540 / Math.tan(Math.toRadians(fov * 0.5));
        return mesh.stream().filter(v -> v.x < 0.1).mapToDouble(v -> (v.y + bob) * focal / -v.z).min().orElseThrow();
    }

    private static void visibility() {
        var eye = new Vec3(0, 1.62, 0);
        var down = new Quaternionf().rotationX(-(float) Math.PI / 4);
        // Obstacle in front at z=-5, top of a tall near target behind the eye, camera inside.
        frame(eye, down, new AABB(-0.35, 0.051, -5.8, 0.35, 2, -5.1), 1 / 16F);
        frame(eye, down, new AABB(-0.35, 0.051, -1.35, 0.35, 2.95, -0.65), 1 / 16F);
        var box = new AABB(-0.35, 0.051, -0.35, 0.35, 2, 0.35);
        frame(eye, new Quaternionf(), box, 1 / 16F);
        frame(new Vec3(0, 4, 0), new Quaternionf().rotationYXZ(0.7854F, -1.5708F, 0), box, 1 / 16F);
        checkProjection(eye, new AABB(-0.35, 0.051, -1.15, 0.35, 2.95, -0.45), -22.5, 2);
        // Wide targets can fill both axes, even at level pitch without near-plane clipping.
        var wide = new AABB(-0.45, 0.051, -1.08, 0.45, 2.95, -0.18);
        checkProjection(eye, wide, -22.5, 4);
        checkProjection(eye, wide, 0, 4);
        checkProjection(eye, wide, 22.5, 4);
        for (int pitch = -75; pitch <= 75; pitch++) {
            checkProjection(eye, wide, pitch, 2);
        }
        // Looking up past an overhang must not slide a visible top corner behind the eye.
        checkProjection(eye, new AABB(-0.35, 0.051, 0.05, 0.35, 2.95, 0.75), -58.2, 2);
        checkProjection(eye, new AABB(-0.35, 0.051, -0.705, 0.35, 2.95, -0.005), -55, 2);
        checkProjection(eye, new AABB(-1.5, 0.051, 0.05, 1.5, 2.95, 0.75), -58.2, 2);
        checkProjection(eye, new AABB(-1.5, 0.051, -0.705, 1.5, 2.95, -0.005), -55, 2);
        checkProjection(eye, new AABB(-0.61, 0.051, -0.902, 0.29, 2.95, -0.002), 53, -73, 2);
        checkProjection(new Vec3(0, 2.12, 16), box, 4, 4);
        frame(new Vec3(2.588, 1.62, 9.659), new Quaternionf().rotationY(0.2618F), box, 1 / 16F);
        checkProjection(new Vec3(0, 2.62, 16), box, 6, 4);
        checkProjection(new Vec3(0, 1.62, 12), new AABB(-0.35, 0.051, -0.35, 0.35, 0.8, 0.35), 6, 4);
        for (int distance : new int[]{3, 16, 24, 128}) {
            float previous = 0;
            for (float width : new float[]{1 / 128F, 1 / 24F, 1 / 16F}) {
                Mesh mesh = frame(new Vec3(0, 1.62, distance), new Quaternionf(), box, width);
                V b = mesh.get(1), c = mesh.get(2);
                float tip = Math.abs(c.x - b.x) + Math.abs(c.y - b.y);
                check(tip > previous, "indistinguishable stroke widths");
                previous = tip;
            }
        }
    }

    private static void closeFrames() {
        Vec3 eye = new Vec3(0, 1.62, 0);
        for (int height : new int[]{240, 540, 1080}) {
            for (int width : new int[]{height, height * 16 / 9, height * 21 / 9}) {
                int[] quadrants = {0};
                TargetVisuals.interiorFocus((x, y, x2, y2, color) -> {
                    check(x >= 0 && y >= 0 && x < x2 && y < y2 && x2 <= width && y2 <= height, "offscreen cue");
                    check(Math.abs(x - width / 2) > 25 && Math.abs(y - height / 2) > 25, "covered crosshair");
                    quadrants[0] |= 1 << ((x < width / 2 ? 1 : 0) + (y < height / 2 ? 2 : 0));
                }, width, height, 0xFFFF5555, true);
                int[] rejected = {0, 0};
                TargetVisuals.interiorFocus((x, y, x2, y2, color) -> {
                    check((color & 0xFFFFFF) != TargetVisuals.GOLD, "rejected cue has lock gem");
                    rejected[0]++;
                    int cx = width / 2, cy = height / 2;
                    int dx = Math.min(width / 4, height / 2), dy = Math.min(height / 4, width / 5);
                    for (int i = 0; i < 4; i++) {
                        int px = cx + ((i & 1) == 0 ? dx : -dx);
                        int py = cy + ((i & 2) == 0 ? dy : -dy);
                        if (x <= px && px < x2 && y <= py && py < y2) rejected[1] |= 1 << i;
                    }
                }, width, height, 0xFFFFFF55, false);
                check(rejected[0] == 24, "rejected cue should only have tapered arms");
                check(rejected[1] == 15, "missing corner pixel in rejected cue");
                check(quadrants[0] == 15, "missing interior cue");
            }
        }
        // Check each vertex, since a bounding rectangle around the two
        // perpendicular arms can touch the viewport even when neither arm does.
        for (int fov : new int[]{30, 40}) {
            for (double d : new double[]{0.50, 0.60}) {
                AABB box = new AABB(-0.35, 0.05, -1.3, 0.35, 2, -d);
                Mesh mesh = frame(eye, new Quaternionf(), box, 1 / 16F, fov);
                for (V v : mesh) {
                    double extent = -v.z * Math.tan(Math.toRadians(fov * 0.5));
                    check(Math.abs(v.x) < extent * 16 / 9 && Math.abs(v.y) < extent, "offscreen arm");
                }
            }
        }
        // Low target at the bottom of the view: check actual vertices, not the gap between arms.
        float pitch = (float) Math.toRadians(33);
        Mesh low = frame(eye, new Quaternionf().rotationX(-pitch),
                new AABB(-0.33, 0.05, -1.36, 0.33, 1.52, -0.70), 1 / 16F, 30);
        int sides = 0;
        for (V v : low) {
            double forward = -v.z * Math.cos(pitch) - v.y * Math.sin(pitch);
            double up = v.y * Math.cos(pitch) - v.z * Math.sin(pitch);
            double limit = forward * Math.tan(Math.toRadians(15));
            if (v.a == 1 && Math.abs(v.x) < limit * 16 / 9 && Math.abs(up) < limit) {
                sides |= v.x < 0 ? 1 : 2;
            }
        }
        check(sides == 3, "lost narrow FOV brackets above a low target");
        // FOV modifiers can shrink a configured 70 degree view to 49 degrees.
        checkProjection(eye, new AABB(-0.35, 0.05, -1, 0.35, 2, -0.30), 0, 0, 4, 49);
        checkOblique(eye, new AABB(0.05, 0.05, -1.25, 0.95, 1.52, -0.35), -32, 42, 1 / 16F);
        checkOblique(eye, new AABB(-0.4, 0.05, -2.15, 0.5, 1.32, -1.25), -17, 29, 1 / 16F);
        checkOblique(eye, new AABB(-0.45, 0.05, -1.2, 0.45, 1.32, -0.3), -44, 28, 1 / 24F);
        crossingArm(eye);
        double beforeEdge = lowerTip(Vec3.ZERO, new AABB(0.01, -1, -2, 1.0263, 1, -1), 60, 0);
        double afterEdge = lowerTip(Vec3.ZERO, new AABB(0.01, -1, -2, 1.0265, 1, -1), 60, 0);
        check(Math.abs(beforeEdge - afterEdge) < 2, "edge moved opposite brackets");
        AABB level = new AABB(-0.35, 0.05, -1.2, 0.35, 1.67, -0.5);
        check(Math.abs(lowerTip(eye, level, 70, -0.049F) - lowerTip(eye, level, 70, -0.051F)) < 8,
                "camera bob changed crop axis");
        // Moving just the right side of the box past the viewport must not
        // thicken its still-visible left side, regardless of target status.
        for (float width : new float[]{1 / 16F, 1 / 24F, 1 / 128F}) {
            Mesh inside = frame(eye, new Quaternionf(), new AABB(1.16, 0.65, -2.2, 1.86, 2.60, -1.5), width);
            Mesh clipped = frame(eye, new Quaternionf(), new AABB(1.17, 0.65, -2.2, 1.87, 2.60, -1.5), width);
            double before = Math.hypot(inside.get(1).x - inside.get(2).x, inside.get(1).y - inside.get(2).y);
            double after = Math.hypot(clipped.get(1).x - clipped.get(2).x, clipped.get(1).y - clipped.get(2).y);
            check(before > 0 && Math.abs(before - after) < 1e-5, "stroke changed at edge " + width);
        }
        Mesh full = frame(Vec3.ZERO, new Quaternionf(), new AABB(-0.45, -0.25, -1.9, 0.45, 0.25, -1),
                1 / 16F, 30);
        check(full.stream().anyMatch(v -> v.a == 1 && Math.abs(v.x) > 0.449)
                && full.stream().anyMatch(v -> v.a == 1 && Math.abs(v.y) > 0.249), "cropped a fully visible box");
        AABB almostInside = new AABB(-1, -1, -1.8, 1, 1, -0.19);
        check(coverage(Vec3.ZERO, almostInside, 0, 0, -0.1F, 30, false) > 100, "bob before HUD transition");
        AABB edge = new AABB(0.2, -2.42, -1.82, 1.86, -0.16, -0.16);
        check(coverage(Vec3.ZERO, edge, -53, 45, 0, 70, false) > 4, "lost normal FOV edge");
        AABB lowTop = new AABB(-0.48, 0.05, -1.56, 0.48, 1.52, -0.6);
        int above = coverage(eye, lowTop, 0, 20, 0, 69.1F, true);
        int below = coverage(eye, lowTop, 0, 20, 0, 69, true);
        check(Math.min(above, below) > Math.max(above, below) * 0.90, "unstable FOV transition");
        AABB bob = new AABB(0.42, 0.05, -0.96, 1.38, 1.32, 0);
        check(coverage(eye, bob, -66, 49, -0.1F, 30, false) > 4, "walking hid the last bracket");
        // Looking up under a large target, trimming along different axes
        // at opposite ends must not fold the upper left corner to the right.
        var upward = new Quaternionf().rotationYXZ((float) Math.toRadians(-35), (float) Math.toRadians(45), 0);
        for (int fov : new int[]{70, 30}) {
            AABB overhead = fov == 70 ? new AABB(-0.2, 0.6, -1.8, 1.8, 2.6, 0.2)
                    : new AABB(-0.1, 1, -2.2, 1.9, 3, -0.19);
            Mesh mesh = frame(Vec3.ZERO, upward, overhead, 1 / 16F, fov);
            check(mesh.stream().filter(v -> v.a == 1)
                    .map(v -> upward.transformInverse(new org.joml.Vector3f(v.x, v.y, v.z)))
                    .anyMatch(q -> q.z < -0.05F && q.x < 0 && q.y > 0), "folded overhead edge at " + fov);
        }
        AABB shortBox = new AABB(-0.75, -1.57, -1.29, 0.75, -0.75, 0.21);
        check(coverage(Vec3.ZERO, shortBox, 69, 62.5F, 0, 30, false) > 100, "collapsed top face");
        AABB oblique = new AABB(0.47, -1.57, -1.14, 1.47, -0.30, -0.14);
        for (float fov : new float[]{30, 40}) {
            check(coverage(Vec3.ZERO, oblique, -51, 48, -0.1F, fov, false) > 100, "bob hid side at " + fov);
        }
        AABB lookingDown = new AABB(-0.35, -1.57, -0.89, 0.35, 0.38, -0.19);
        double topBefore = topTip(lookingDown, 19.80F);
        double topAfter = topTip(lookingDown, 19.81F);
        check(Math.abs(topBefore - topAfter) < 5, "jump crossing near plane");
        AABB belowEye = new AABB(-0.51, -1.57, -0.94, 0.99, -0.75, 0.56);
        int firstArea = coverage(Vec3.ZERO, belowEye, -49, 79, 0, 50, false);
        int nextArea = coverage(Vec3.ZERO, belowEye, -49, 79, 0, 50.05F, false);
        check(Math.min(firstArea, nextArea) > Math.max(firstArea, nextArea) * 0.9, "abrupt FOV change");
        double last = Double.NaN;
        for (int step = 180; step <= 999; step++) {
            double d = step * 0.001;
            var moving = new TargetBoxGeometry(Vec3.ZERO, new Quaternionf());
            moving.fitView(new org.joml.Matrix4f().perspective((float) Math.toRadians(70), 16 / 9F, 0.05F, 256)
                    .translate(0, -0.03F, 0));
            moving.add(new AABB(-0.35, -1.57, -d - 0.7, 0.35, 0.38, -d), null, 1 / 16F, 0xFF5555, true);
            Mesh mesh = new Mesh();
            moving.draw(mesh, 0, false);
            double top = mesh.stream().mapToDouble(q -> (q.y - 0.03) * 540 / Math.tan(Math.toRadians(35)) / -q.z)
                    .max().orElseThrow();
            check(Double.isNaN(last) || Math.abs(top - last) < 2, "walking moved brackets at " + d);
            last = top;
        }
        AABB turning = new AABB(0.32, 0.05, -1.41, 1.28, 1.52, -0.45);
        double beforeTurn = coverage(eye, turning, -45.18F, 22, 0, 30, false);
        double afterTurn = coverage(eye, turning, -45.19F, 22, 0, 30, false);
        check(Math.min(beforeTurn, afterTurn) > Math.max(beforeTurn, afterTurn) * 0.8, "unstable coverage " + beforeTurn + "/" + afterTurn);
        for (double d : new double[]{-0.73, 0.03, 0.05, 0.1, 0.17, 0.24}) {
            AABB box = new AABB(-1, 0.05, -2.73, 1, 2.35, -d);
            check(TargetBoxGeometry.needsFocus(eye, box, null) == (d < 0.18), "focus transition");
            var transform = new Matrix4d().translation(100, 0, 0).rotateY(Math.PI / 2);
            check(TargetBoxGeometry.needsFocus(new Vec3(100, 1.62, 0), box, transform) == (d < 0.18),
                    "transformed focus transition");
        }
        for (double d : new double[]{0.30, 0.65, 1.25}) {
            Mesh m = frame(eye, new Quaternionf(), new AABB(-0.35, 0.05, -d - 0.7, 0.35, 2, -d), 1 / 16F);
            V a = m.get(1), b = m.get(2);
            double tip = (Math.abs(a.x - b.x) + Math.abs(a.y - b.y)) / d;
            check(tip > 0.003 && tip < 0.0051, "near stroke lost or too thick");
        }
    }

    private static void rangePass() {
        var view = new TargetVisuals(new Vec3(0, 0, 0), new Quaternionf(), new Vec3(1, 0, -4), MarkerTone.RED);
        check(!view.hasRanges(), "unexpected range");
        view.range(new Vec3(1, 0, -4), 2.5, 0xFF5555);
        check(view.hasRanges(), "missing range");
        Mesh all = new Mesh(), split = new Mesh();
        view.accents(all);
        view.details(split);
        check(split.size() == 32, "range leaked into marker pass");
        view.ranges(split);
        check(all.equals(split) && split.size() > 32, "different combined and split geometry");
    }

    private static void fields() {
        for (double radius : List.of(2.5, 4.0, 6.0, 8.0, 12.0, 16.0)) {
            for (int color : new int[]{0x55FF55, 0xFF5555}) {
                Mesh ring = new Mesh();
                TargetRangeFieldGeometry.boundary(ring, radius, color, 0);
                check(!ring.isEmpty() && ring.size() % 4 == 0, "empty boundary");
                Mesh pulse = new Mesh();
                TargetRangeFieldGeometry.boundary(pulse, radius, color | 0xFF000000, 0.5F);
                check(ring.size() == pulse.size(), "unstable boundary");
                int rim = 0, diamonds = 0;
                double width = Math.max(0.035, Math.min(0.075, radius * 0.011));
                for (int i = 0; i < ring.size(); i++) {
                    V a = ring.get(i), b = pulse.get(i);
                    close(a.x, b.x);
                    close(a.y, b.y);
                    close(a.z, b.z);
                    check(a.rgb == b.rgb, "ARGB/RGB mismatch");
                    double r = Math.hypot(a.x, a.z);
                    check(r > radius * 0.8, "extra wave inside field");
                    if (a.rgb == TargetVisuals.LIGHT) diamonds++;
                    if (Math.abs(r - radius) < 0.00002 && Math.abs(a.y - 0.036F) > 1e-5) {
                        check(Math.min(Math.abs(a.x), Math.abs(a.z)) >= width * 1.59, "ring crosses gem");
                    }
                    if (Math.abs(r - radius) < 0.00002 && a.a == 1) rim++;
                }
                check(diamonds == (color == 0x55FF55 ? 8 : 4) * 4, "compass diamonds");
                check(rim > 200, "radius changed");
            }
        }
    }

    public static void main(String[] args) {
        markers();
        frames();
        cameras();
        visibility();
        closeFrames();
        rangePass();
        fields();
        System.out.println("OK: 3615 crystal samples, 56 camera pairs, 12 frame pairs, 180 visibility cases, 46 close frames, 820 walking steps, 12 focus transitions, split pass, 12 ring pairs");
    }
}
