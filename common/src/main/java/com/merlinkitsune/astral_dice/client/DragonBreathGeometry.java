package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.item.sign.DragonSkill;
import java.util.Random;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

/** Full-bright translucent geometry keeps the bone shading visible under shader packs with bloom. */
final class DragonBreathGeometry {
    static final String TEXTURE = "textures/special/dragon_breath.png";
    static final float TEXEL = 1F / 128;
    private static final int WHITE = 0xFFFFFF;
    private static final int LILAC = 0xDFD5FF;
    private static final int VIOLET = 0xBD7CE5;
    private static final int PINK = 0xFFABEE;
    private static final int SMOKE = 16;
    private static final int SPARK = 8;
    private static final int FLECK = 2;
    private static final float TAU = (float) (Math.PI * 2);

    /** UVs are in atlas pixels. The loader adapter converts them to normalized UVs. */
    interface Vertex {
        void put(float x, float y, float z, float u, float v, int rgb, int alpha);
    }

    // Fixed initial conditions keep trajectories independent of frame rate and particle settings.
    private record Seed(float delay, float angle, float radial, float speed, float size) {}
    private static final Seed[] SEEDS = seeds();

    private static Seed[] seeds() {
        Random rng = new Random(0xB0AE5EAL);
        Seed[] seeds = new Seed[160];
        for (int i = 0; i < seeds.length; i++) {
            seeds[i] = new Seed(rng.nextFloat(), rng.nextFloat() * TAU,
                    rng.nextFloat(), rng.nextFloat(), rng.nextFloat());
        }
        return seeds;
    }

    private final Vertex sink;
    private final Vector3f right;
    private final Vector3f up;
    private final float age;
    private final int radius;

    private DragonBreathGeometry(DragonBreathPreview.Frame frame, Quaternionfc camera, Vertex sink) {
        this.sink = sink;
        this.right = new Vector3f(1, 0, 0).rotate(camera);
        this.up = new Vector3f(0, 1, 0).rotate(camera);
        this.age = frame.age();
        this.radius = frame.radius();
    }

    static void draw(DragonBreathPreview.Frame frame, Quaternionfc camera, Vertex vertices) {
        DragonBreathGeometry fx = new DragonBreathGeometry(frame, camera, vertices);
        if (fx.age < 29) fx.seal(frame.center(), frame.surface());
        if (fx.age >= 9 && fx.age < 29) fx.breathe(DragonBreathHead.draw(frame, vertices));
        if (fx.age >= DragonBreathPreview.IMPACT) fx.burst(fx.age - DragonBreathPreview.IMPACT);
    }

    static float clamp(float f) {
        return Math.max(0, Math.min(1, f));
    }

    static float smooth(float f) {
        float v = clamp(f);
        return v * v * (3 - 2 * v);
    }

    private void seal(Vec3 center, DragonSealSurface surface) {
        float opacity = (0.25F + 0.75F * clamp(age / 5)) * clamp((29 - age) / 7);
        int alpha = Math.round((198 + 57 * smooth((age - 12) / 7)) * opacity);
        float scale = 73F / (2 * radius);
        boolean projected = false;
        for (DragonSealSurface.Top top : surface.tops()) {
            float x0 = Math.max(-radius, (float) (top.x0() - center.x));
            float z0 = Math.max(-radius, (float) (top.z0() - center.z));
            float x1 = Math.min(radius, (float) (top.x1() - center.x));
            float z1 = Math.min(radius, (float) (top.z1() - center.z));
            if (x0 >= x1 || z0 >= z1) continue;
            float farX = Math.max(Math.abs(x0), Math.abs(x1));
            float farZ = Math.max(Math.abs(z0), Math.abs(z1));
            float nearX = Math.max(0, Math.max(x0, -x1));
            float nearZ = Math.max(0, Math.max(z0, -z1));
            if (farX * farX + farZ * farZ < radius * radius * 0.4F
                    || nearX * nearX + nearZ * nearZ > radius * radius) continue;
            projected = true;
            float y = (float) (top.y() - center.y) + 0.018F;
            float u0 = (x0 + radius) * scale;
            float v0 = (z0 + radius) * scale;
            float u1 = (x1 + radius) * scale;
            float v1 = (z1 + radius) * scale;
            sink.put(x0, y, z0, u0, v0, WHITE, alpha);
            sink.put(x0, y, z1, u0, v1, WHITE, alpha);
            sink.put(x1, y, z1, u1, v1, WHITE, alpha);
            sink.put(x1, y, z0, u1, v0, WHITE, alpha);
        }
        // The center of the texture is transparent. A narrow pillar can support the target
        // without supporting any part of the ring, just like an airborne target.
        if (!projected) {
            sink.put(-radius, 0.018F, -radius, 0, 0, WHITE, alpha);
            sink.put(-radius, 0.018F, radius, 0, 73, WHITE, alpha);
            sink.put(radius, 0.018F, radius, 73, 73, WHITE, alpha);
            sink.put(radius, 0.018F, -radius, 73, 0, WHITE, alpha);
        }
        for (int i = 0; i < 48; i++) {
            Seed s = SEEDS[i];
            float p = (age - 18 * s.delay) / (8 + 9 * s.speed);
            if (p < 0 || p >= 1) continue;
            float r = radius * (0.8F + 0.18F * s.radial) - 0.16F * p;
            spark(s.angle, r, 0.06F + p * (0.55F + s.size * 0.7F), p, i, LILAC,
                    clamp((23 - age) / 4) * (float) Math.sin(Math.PI * p));
        }
    }

    private void breathe(Vector3f mouth) {
        // Gather around the jaws. The first descending plume coincides with the single impact.
        for (int i = 0; i < 46; i++) {
            Seed s = SEEDS[159 - i];
            float p = (age - 9 - 8 * s.delay) / 8.5F;
            if (p < 0 || p >= 1) continue;
            float a = s.angle + p * 0.76F;
            float r = 1.27F * (1 - p) + 0.06F;
            sprite(mouth.x + r * (float) Math.cos(a), mouth.y + (s.radial - 0.5F) * 0.7F,
                    mouth.z + r * (float) Math.sin(a), i % 3 == 0 ? 0.29F : 0.06F,
                    i % 3 == 0 ? SPARK : FLECK, p, LILAC, (float) Math.sin(p * Math.PI));
        }
        // Unfurl over the final three wind-up ticks. Never move a whole cloud to the
        // ground at the impact boundary, even when the game renders between ticks.
        float travel = 0.18F + 0.82F * smooth(1 + (age - DragonBreathPreview.IMPACT) / DragonSkill.EXHALE_LEAD_TICKS);
        for (int i = 0; i < 142; i++) {
            Seed s = SEEDS[i];
            float p = (age - 14 - 8 * s.delay) / (6 + 1.5F * s.speed);
            if (p < 0 || p >= 1) continue;
            float d = p * (0.78F + 0.22F * p) * travel;
            float r = (0.10F + d * 0.71F) * (float) Math.sqrt(s.radial);
            float a = s.angle + 1.6F * p;
            float x = mouth.x * (1 - d) + r * (float) Math.cos(a);
            float y = mouth.y * (1 - d) + 0.52F * d;
            float z = mouth.z * (1 - d) + r * (float) Math.sin(a);
            float size = (0.42F + 0.52F * s.size + 0.36F * d) * (radius == 6 ? 1.12F : 1);
            // Thin the cloud where the target's face would be.
            float alpha = (0.68F - 0.18F * d) * (0.55F + 0.45F * smooth((y - 1.6F) / 0.75F));
            if (i % 4 == 0) {
                sprite(x, y, z, 0.06F + 0.06F * s.size, FLECK, p, LILAC, 0.82F);
            } else {
                sprite(x, y, z, size, SMOKE, 0.11F + 0.64F * p,
                        r < 0.22F ? WHITE : (i % 3 == 0 ? PINK : VIOLET), alpha);
            }
        }
    }

    private void burst(float elapsed) {
        for (int i = 0; i < 112; i++) {
            Seed s = SEEDS[i];
            float p = (elapsed - 1.25F * s.delay) / (9 + 7 * s.speed);
            if (p < 0 || p >= 1) continue;
            float r = radius * (0.37F + 0.61F * s.radial) * (1 - (1 - p) * (1 - p) * (1 - p));
            float y = 0.13F + (float) Math.sin(Math.PI * p) * (0.13F + 0.5F * s.speed);
            sprite(r * (float) Math.cos(s.angle), y, r * (float) Math.sin(s.angle),
                    (0.46F + 0.96F * s.size) * (radius == 6 ? 1.2F : 1),
                    SMOKE, 0.08F + 0.86F * p, i % 3 == 0 ? VIOLET : LILAC, 0.65F * clamp((1 - p) * 1.5F));
        }
        for (int i = 0; i < 120; i++) {
            Seed s = SEEDS[159 - i];
            float p = (elapsed - 2 * s.delay) / (10 + 12 * s.speed);
            if (p < 0 || p >= 1) continue;
            float r = radius * (0.33F + 0.64F * s.radial) * p * (2 - p);
            float y = 0.1F + (0.7F + s.size * 1.2F) * 4 * p * (1 - p);
            spark(s.angle, r, y, p, i, i % 3 == 0 ? PINK : LILAC, clamp((1 - p) * 1.75F));
        }
    }

    private void spark(float angle, float r, float y, float p, int i, int rgb, float opacity) {
        boolean star = i % 6 == 0;
        sprite(r * (float) Math.cos(angle), y, r * (float) Math.sin(angle), star ? 0.31F : 0.055F + 0.06F * SEEDS[i].size,
                star ? SPARK : FLECK, p, rgb, opacity);
    }

    private void sprite(float x, float y, float z, float size, int type, float life, int rgb, float opacity) {
        if (opacity < 0.04F) return;
        int a = Math.round(255 * opacity);
        float half = size * 0.5F;
        float ax = (right.x + up.x) * half, ay = (right.y + up.y) * half, az = (right.z + up.z) * half;
        float bx = (right.x - up.x) * half, by = (right.y - up.y) * half, bz = (right.z - up.z) * half;
        int frame = Math.min(7, (int) (life * 8));
        int u = type == FLECK ? 101 : frame * type;
        int v = type == FLECK ? 1 : type == SPARK ? 100 : 80;
        sink.put(x - bx, y - by, z - bz, u, v, rgb, a);
        sink.put(x - ax, y - ay, z - az, u, v + type, rgb, a);
        sink.put(x + bx, y + by, z + bz, u + type, v + type, rgb, a);
        sink.put(x + ax, y + ay, z + az, u + type, v, rgb, a);
    }
}
