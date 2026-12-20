package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.combat.AttackFx;
import net.minecraft.world.phys.Vec3;

import static com.merlinkitsune.astral_dice.client.AttackFxMesh.*;

/** Emissive pixel stars. The trail follows the launch point even when the target moves. */
final class ShootingStarFx {
    private static final int CORE = 0xFFFDF2;
    private final AttackFxMesh mesh;
    private final boolean gold;
    private final boolean detailed;
    private final int rim, light;

    private ShootingStarFx(AttackFxTimeline.Frame frame, Vertex out) {
        mesh = new AttackFxMesh(out, frame.cue().yaw());
        gold = frame.cue().kind() == AttackFx.GOLDEN_STAR;
        detailed = frame.detailed();
        rim = gold ? 0xFF961E : 0x9239FF;
        light = gold ? 0xFFE459 : 0xED9CFF;
    }

    static void draw(AttackFxTimeline.Frame frame, Vertex out) {
        var fx = new ShootingStarFx(frame, out);
        var cue = frame.cue();
        if (cue.hit()) fx.burst(unit(frame.age() / cue.duration()));
        else fx.fall(cue.origin().subtract(frame.position()), frame.age(), cue.yaw());
    }

    private void star(float size, int alpha) {
        float step = size * .14f;
        mesh.box(0, 0, 0, size, step, step, light, alpha);
        mesh.box(0, 0, 0, step, size * 1.24f, step, light, alpha);
        mesh.box(0, 0, 0, step, step, size, light, alpha);
        mesh.box(0, 0, 0, step * 2.2f, step * 2.2f, step * 2.2f, CORE, alpha);
        mesh.box(0, 0, 0, step * 3.2f, step * 3.2f, step * 3.2f, rim, alpha / 4);
    }

    private void fall(Vec3 back, float age, float yaw) {
        float spin = yaw + age * (gold ? .19f : -.33f);
        mesh.turn(spin, 0);
        star((gold ? .81f : .68f) + .04f * sin(age * 1.7f), 255);
        float length = Math.min((float) back.length(), gold ? 2.6f : 2.1f);
        if (length < .01f) return;
        // Rotate local +Y onto the line from the moving star back to its origin.
        float horizontal = (float) Math.hypot(back.x, back.z);
        if (horizontal > .001f || back.y < 0) {
            mesh.turn((float) Math.atan2(-back.z, back.x), -(float) Math.atan2(horizontal, back.y));
        }
        mesh.box(0, length * .5f, 0, .09f, length, .09f, rim, 145);
        mesh.box(0, length * .27f, 0, .048f, length * .54f, .048f, CORE, 235);
        if (!detailed) return;
        if (gold) {
            for (int i = 0; i < 6; i++) {
                float a = i * TAU / 6;
                float h = length * (i % 2 == 0 ? .72f : .43f);
                float x = .2f * cos(a), z = .2f * sin(a);
                mesh.box(x, h * .65f, z, .05f, h * .68f, .05f, light, 208);
                mesh.box(x, h * 1.13f, z, .074f, .1f, .074f, rim, 178);
            }
        } else {
            for (int i = 1; i <= 9; i++) {
                float t = i / 10f, a = t * TAU;
                float x = .22f * cos(a), z = .22f * sin(a), size = .15f - .09f * t;
                int alpha = 246 - i * 18;
                mesh.box(x, t * length, z, size, size, size, light, alpha);
                mesh.box(-x, t * length, -z, size, size, size, rim, alpha);
            }
        }
    }

    private void burst(float t) {
        float fade = 1 - t, spread = 1 - fade * fade;
        int alpha = (int) (255 * fade);
        if (t < .5f) star((gold ? 1.35f : 1.08f) * (1 - t * 2), alpha);
        float radius = .18f + spread * (gold ? 1.04f : .86f);
        mesh.ring(radius, .02f, .115f * fade, gold ? 0 : t, gold ? 8 : 12, gold ? .68f : .92f, rim, alpha);
        if (detailed && !gold) mesh.ring(radius * .77f, .15f * spread, .07f * fade, -t, 6, .72f, light, alpha);
        int count = detailed ? (gold ? 12 : 8) : 4;
        for (int i = 0; i < count; i++) {
            float a = i * TAU / count + (gold ? 0 : spread * .85f);
            float d = radius * (i % 2 == 0 ? 1 : .7f);
            float y = (i % 2 == 0 ? .64f : .27f) * spread - .83f * t * t;
            mesh.turn(a, 0);
            float w = fade * (gold ? .064f : .114f);
            mesh.box(d, y, 0, gold ? .46f * fade : w, w, w, i % 2 == 0 ? light : rim, alpha);
            if (detailed && i % 2 == 0) mesh.box(d, y, 0, w * .67f, w * 2.3f, w * .67f, CORE, alpha);
        }
    }
}
