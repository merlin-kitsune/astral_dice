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
        var frame = new TargetBoxGeometry(eye, view);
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
        double angle = Math.toRadians(pitch);
        double turn = Math.toRadians(yaw);
        var view = new Quaternionf().rotationYXZ((float) turn, (float) -angle, 0);
        Mesh frame = frame(eye, view, box, 1 / 16F);
        // Solid corners have twelve vertices. Project to 1920x1080 with a 70 degree vertical FOV.
        double focal = 540 / Math.tan(Math.toRadians(35));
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
        fields();
        System.out.println("OK: 3615 crystal samples, 56 camera pairs, 12 frame pairs, 180 visibility cases, 12 ring pairs");
    }
}
