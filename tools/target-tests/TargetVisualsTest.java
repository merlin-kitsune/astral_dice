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
                check(mesh.equals(other), "frame transform or float precision");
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
                check(!first.isEmpty() && first.size() == second.size(), "camera mismatch");
                for (int i = 0; i < first.size(); i++) {
                    close(first.get(i).x, second.get(i).x);
                    close(first.get(i).y, second.get(i).y);
                    close(first.get(i).z, second.get(i).z);
                }
            }
        }
    }

    private static void fields() {
        for (double radius : List.of(2.5, 4.0, 8.0, 12.0)) {
            for (int color : new int[]{0x55FF55, 0xFF5555}) {
                Mesh ring = new Mesh();
                TargetRangeFieldGeometry.boundary(ring, radius, color, 0);
                check(!ring.isEmpty() && ring.size() % 4 == 0, "empty boundary");
                Mesh pulse = new Mesh();
                TargetRangeFieldGeometry.boundary(pulse, radius, color | 0xFF000000, 0.5F);
                check(ring.size() == pulse.size(), "unstable boundary");
                int rim = 0;
                for (int i = 0; i < ring.size(); i++) {
                    V a = ring.get(i), b = pulse.get(i);
                    close(a.x, b.x);
                    close(a.y, b.y);
                    close(a.z, b.z);
                    check(a.rgb == b.rgb, "ARGB/RGB mismatch");
                    double r = Math.hypot(a.x, a.z);
                    check(r > radius * 0.8, "extra wave inside field");
                    if (Math.abs(r - radius) < 0.00002 && a.a == 1) rim++;
                }
                check(rim > 200, "radius changed");
            }
        }
    }

    public static void main(String[] args) {
        markers();
        frames();
        cameras();
        fields();
        System.out.println("OK: 3615 crystal samples, 56 camera pairs, 12 frame pairs, 8 ring pairs");
    }
}
