package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.combat.AttackFx;
import com.merlinkitsune.astral_dice.combat.LivingPageClearance;
import net.minecraft.world.phys.Vec3;

import static com.merlinkitsune.astral_dice.client.AttackFxMesh.*;

/** The paper bends along its rows, so the printed seal follows the fold from both sides. */
final class LivingPageFx {
    private static final int EDGE = 0x604B56;
    private static final int PAPER = 0xFFF5DC;
    private static final int FOLD = 0xC0ABAD;
    private static final int INK = 0xC82036;
    private static final int GLOW = 0xFF1835;

    private static final String[] SHEET = {
            "###########",
            "#.........#",
            "#...rrr...#",
            "#....r....#",
            "#.r.....r.#",
            "#.rr.r.rr.#",
            "#.r.....r.#",
            "#....r....#",
            "#...rrr...#",
            "#.........#",
            "#......sss#",
            "#......ss# ",
            "#sssssss#  ",
            "########   "
    };

    private LivingPageFx() {}

    static Vec3 position(AttackFx.Cue cue, Vec3 feet, float height, float age) {
        float progress = unit((age + .5f) / cue.duration());
        float lift = sin(progress * TAU / 2);
        float sway = lift * (.68f + .15f * cos(age * 1.1f));
        return cue.origin().lerp(feet.add(0, height * .5, 0), progress)
                .add(cos(cue.yaw()) * sway, lift * (.42f + .15f * sin(age * 1.3f)), -sin(cue.yaw()) * sway);
    }

    static void render(AttackFxTimeline.Frame frame, boolean body, Vertex out) {
        var view = new View(frame.offset(), out);
        draw(new AttackFxMesh(view, frame.cue().yaw()), frame, body);
        if (Double.isFinite(view.nearest)) {
            LivingPageClearance.record(frame.cue().id(), view.nearest);
        }
    }

    /** Test complete faces after yaw, roll, paper flex and shard movement, before submitting any vertex. */
    private static final class View implements Vertex {
        private final Vec3 offset;
        private final Vertex out;
        private final float[] quad;
        private final int[] colors;
        private int count;
        private double nearest = Double.POSITIVE_INFINITY;

        View(Vec3 offset, Vertex out) {
            this.offset = offset;
            this.out = out;
            // Even at maximum spread the paper and scraps stay within 2.5 blocks of the center.
            boolean nearby = offset.lengthSqr() < 16;
            quad = nearby ? new float[12] : null;
            colors = nearby ? new int[4] : null;
        }

        @Override
        public void put(float x, float y, float z, int rgb, int alpha) {
            if (quad == null) {
                emit(x, y, z, rgb, alpha);
                return;
            }
            int j = count * 3;
            quad[j] = x;
            quad[j + 1] = y;
            quad[j + 2] = z;
            colors[count++] = rgb | (alpha << 24);
            if (count < 4) return;
            count = 0;
            double distance = gapSquared(0, offset.x) + gapSquared(1, offset.y) + gapSquared(2, offset.z);
            if (distance < LivingPageClearance.RADIUS * LivingPageClearance.RADIUS) return;
            for (int k = 0; k < 4; k++) {
                int i = 3 * k;
                emit(quad[i], quad[i + 1], quad[i + 2], colors[k] & 0xFFFFFF, colors[k] >>> 24);
            }
        }

        // Distance from the camera to the face bounding box also protects the space between vertices.
        private double gapSquared(int axis, double delta) {
            float a = quad[axis], b = quad[axis + 3], c = quad[axis + 6], d = quad[axis + 9];
            double lo = delta + Math.min(Math.min(a, b), Math.min(c, d));
            double hi = delta + Math.max(Math.max(a, b), Math.max(c, d));
            return lo > 0 ? lo * lo : hi < 0 ? hi * hi : 0;
        }

        private void emit(float x, float y, float z, int rgb, int alpha) {
            double dx = offset.x + x, dy = offset.y + y, dz = offset.z + z;
            if (alpha > 0) nearest = Math.min(nearest, dx * dx + dy * dy + dz * dz);
            out.put(x, y, z, rgb, alpha);
        }
    }

    private static void draw(AttackFxMesh mesh, AttackFxTimeline.Frame frame, boolean body) {
        float t = frame.age(), yaw = frame.cue().yaw();
        if (frame.cue().hit()) {
            impact(mesh, frame, body);
            return;
        }
        float roll = .42f * cos(t * .8f) - .16f;
        mesh.turn(yaw + .7f * sin(t * .84f), roll);
        if (body) {
            paper(mesh, t, frame.detailed());
        } else {
            mesh.turn(yaw, roll);
            int count = frame.detailed() ? 8 : 3;
            for (int i = 0; i < count; i++) {
                float p = (t * .28f + (float) i / count) % 1;
                float a = i * 2.4f + t * .28f;
                float r = .23f + p * .2f;
                float size = .048f * (1 - p);
                mesh.shard(cos(a) * r, sin(a) * r - p * .28f, .06f + .95f * p, a,
                        size, size * 2.2f, (i & 1) == 0 ? GLOW : PAPER, (int) (200 * (1 - p)));
            }
        }
    }

    private static void paper(AttackFxMesh mesh, float age, boolean detailed) {
        float pixel = .055f * (.48f + .52f * unit(age * .62f));
        float top = pixel * SHEET.length / 2;
        float bend = detailed ? sin(age * 1.3f) * .1f : 0;
        for (int row = 0; row < SHEET.length; row++) {
            String line = SHEET[row];
            float y = top - row * pixel;
            float next = detailed ? sin(age * 1.3f - (row + 1) * .37f) * .1f : 0;
            for (int i = 0; i < line.length();) {
                char dye = line.charAt(i);
                if (dye == ' ') break;
                int j = i + 1;
                while (j < line.length() && line.charAt(j) == dye) j++;
                int color = switch (dye) {
                    case '#' -> EDGE;
                    case 'r' -> INK;
                    case 's' -> FOLD;
                    default -> PAPER;
                };
                float x = (i - 5.5f) * pixel, right = (j - 5.5f) * pixel;
                mesh.point(x, y - pixel, next, color, 255);
                mesh.point(right, y - pixel, next, color, 255);
                mesh.point(right, y, bend, color, 255);
                mesh.point(x, y, bend, color, 255);
                i = j;
            }
            bend = next;
        }
    }

    private static void impact(AttackFxMesh mesh, AttackFxTimeline.Frame frame, boolean body) {
        float p = unit(frame.age() / frame.cue().duration());
        float yaw = frame.cue().yaw();
        float open = 1 - (1 - p) * (1 - p);
        float depth = Math.min(.85f, .24f + frame.height() * .24f);
        if (body) {
            int count = frame.detailed() ? 12 : 5;
            for (int i = 0; i < count; i++) {
                float a = TAU * i / count + .23f;
                float spread = .15f + (.72f + (i % 3) * .27f) * open;
                float x = cos(a) * spread, y = sin(a) * spread + p * (.86f - 1.62f * p);
                float size = (.047f + .018f * (i % 3)) * (1 - p * p);
                float z = .24f + sin(i * 4.1f) * open * .77f;
                mesh.shard(x, y, z, a + (i % 2 == 0 ? 6 : -8) * p, size, size * 1.62f,
                        i % 3 == 1 ? INK : PAPER, (int) (255 * unit((1 - p) * 3)));
            }
        }

        // Four red T shapes from the card icon strike together, then separate as the scraps fall.
        float fade = unit((.82f - p) * 3);
        if (fade == 0) return;
        int alpha = (int) (240 * fade);
        float pixel = .055f + .053f * unit(7 * p);
        float radius = pixel * 2.9f + .52f * p * p;
        if (!body) mesh.tile(0, 0, depth, pixel, pixel, GLOW, alpha);
        for (int i = 0; i < 4; i++) {
            mesh.turn(yaw, i * TAU / 4);
            if (body) {
                // A light paper edge keeps the ink legible against the red hurt tint.
                float edge = pixel * .25f;
                float step = pixel * .5f + edge * .5f;
                mesh.tile(0, radius + step, depth, pixel * 3 + edge * 2, edge, PAPER, alpha);
                mesh.tile(0, radius - pixel - step, depth, pixel + edge * 2, edge, PAPER, alpha);
                for (int side = -1; side <= 1; side += 2) {
                    mesh.tile(side * (pixel + step), radius, depth, edge, pixel, PAPER, alpha);
                    mesh.tile(side * (pixel + edge * .5f), radius - step, depth, pixel + edge, edge, PAPER, alpha);
                    mesh.tile(side * step, radius - pixel, depth, edge, pixel, PAPER, alpha);
                }
                continue;
            }
            mesh.tile(0, radius, depth, pixel * 3, pixel, GLOW, alpha);
            mesh.tile(0, radius - pixel, depth, pixel, pixel, GLOW, alpha);
            float spark = pixel * (1.8f - 2 * p);
            mesh.tile(0, radius + .12f + open * .42f, depth, pixel * .5f, spark, PAPER, alpha);
        }
    }
}
