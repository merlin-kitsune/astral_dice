package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.combat.AttackFx;
import com.merlinkitsune.astral_dice.combat.BrickFlight;
import com.merlinkitsune.astral_dice.combat.DamageCardFxScheduler;

import static com.merlinkitsune.astral_dice.client.AttackFxMesh.*;

/** The blade, projectiles and shock waves share the same clock on all loaders. */
final class AttackFxGeometry {
    static final String TEXTURE = "textures/special/blank.png";
    private static final int WHITE = 0xFFFDEA;
    private static final int LASER = 0xFF2847;
    private static final int GOLD = 0xFFB01F;
    private static final int EMBER = 0xFF651B;
    private static final int MINT = 0x63FFB4;

    private final AttackFxMesh mesh;
    private final float age, progress, height, yaw;
    private final boolean detailed;

    private AttackFxGeometry(AttackFxTimeline.Frame frame, Vertex out) {
        age = frame.age();
        progress = unit(age / frame.cue().duration());
        yaw = frame.cue().yaw();
        mesh = new AttackFxMesh(out, yaw);
        height = frame.height();
        detailed = frame.detailed();
    }

    static boolean hasBody(AttackFxTimeline.Frame frame) {
        return switch (frame.cue().kind()) {
            case BRICK, SWORD, PAGE -> true;
            case BOMB -> !frame.cue().hit();
            default -> false;
        };
    }

    static void draw(AttackFxTimeline.Frame frame, boolean body, Vertex out) {
        if (frame.cue().kind() == AttackFx.PAGE) {
            LivingPageFx.render(frame, body, out);
            return;
        }
        if (frame.cue().kind() == AttackFx.PURPLE_STAR || frame.cue().kind() == AttackFx.GOLDEN_STAR) {
            if (!body) ShootingStarFx.draw(frame, out);
            return;
        }
        var effect = new AttackFxGeometry(frame, out);
        boolean hit = frame.cue().hit();
        if (body) {
            switch (frame.cue().kind()) {
                case BRICK -> {
                    if (hit) effect.brickBreak();
                    else effect.brick();
                }
                case BOMB -> effect.meteor();
                case SWORD -> effect.sword(hit);
            }
            return;
        }
        switch (frame.cue().kind()) {
            case LASER, CANNON -> {
                boolean cannon = frame.cue().kind() == AttackFx.CANNON;
                if (hit) effect.beam(cannon);
                else effect.focus(cannon);
            }
            case BLAST -> {
                if (hit) effect.explosion(true);
                else effect.fuse();
            }
            case BRICK -> {
                if (hit) effect.sparks(.05f, effect.progress, 1.3f, 0xFFBD66);
                else effect.brickStreaks();
            }
            case BOMB -> {
                if (hit) effect.explosion(false);
                else effect.trail();
            }
            case SWORD -> effect.swordGlow(hit);
            case SAKURA -> SakuraSlashFx.draw(effect.mesh, effect.age, effect.height, effect.detailed);
        }
    }

    private void focus(boolean cannon) {
        float radius = (cannon ? .98f : .54f) + (1 - progress) * .9f;
        int tint = cannon ? GOLD : LASER;
        int alpha = 100 + (int) (progress * 150);
        mesh.ring(radius, .06f, .09f, progress * 1.57f, cannon ? 8 : 4, .78f, tint, alpha);
        if (cannon) {
            mesh.ring(radius * .74f, height + .5f, .11f, -2 * progress, 8, .62f, WHITE, alpha);
            mesh.ring(radius, height + .64f, .08f, progress, 16, .83f, GOLD, alpha);
        }
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4;
            float x = cos(a) * radius, z = sin(a) * radius;
            mesh.box(x, .22f, z, .1f, .36f, .1f, WHITE, alpha);
            if (!cannon) {
                float y = height * (.25f + .72f * progress);
                mesh.box(x, y, z, .075f, .24f, .075f, tint, alpha);
                mesh.box(x * .88f, y, z * .88f, i % 2 == 0 ? .22f : .05f, .056f,
                        i % 2 == 0 ? .05f : .22f, tint, alpha);
            }
        }
        float line = cannon ? .04f : .018f;
        mesh.box(0, height + 6, 0, line, 12, line, tint, alpha);
    }

    private void beam(boolean cannon) {
        float scale = unit((1 - progress) * 4f) * (1 + .07f * sin(age * 2.3f));
        float radius = scale * (cannon ? .34f : .088f);
        int tint = cannon ? GOLD : LASER;
        float y = height * .55f;
        mesh.box(0, 48 + y, 0, radius * 3.5f, 96, radius * 3.5f, tint, cannon ? 28 : 42);
        mesh.box(0, 48 + y, 0, radius * 1.97f, 96, radius * 1.97f, tint, 95);
        mesh.box(0, 48 + y, 0, radius, 96, radius, WHITE, 255);
        if (detailed) {
            int lanes = cannon ? 8 : 4;
            for (int i = 0; i < lanes; ++i) {
                float a = i * TAU / lanes + age * (cannon ? .066f : .19f);
                float r = radius * 1.65f + (cannon ? .25f : .055f);
                float h = (18 + i * 4.7f - age * 1.12f % 16) % 8;
                float w = cannon ? .085f : .032f;
                mesh.box(cos(a)*r, h + y + .92f, sin(a)*r, w, 1.8f, w, i % 2 == 0 ? tint : WHITE, 225);
            }
        }
        if (cannon) {
            float phase = age % 6 / 6;
            for (int i = 0; i < 2; ++i) {
                float f = (phase + i * .5f) % 1;
                mesh.ring(radius * 1.3f + .62f * f, y + (1-f) * 5, .12f, -age * .09f, 8, .9f, WHITE, 210);
            }
            mesh.ring(1.54f * scale, .065f, .18f, age * .07f, 12, .76f, GOLD, 210);
        }
        float impact = unit(age / (cannon ? 12 : 7));
        mesh.ring(.3f + impact * (cannon ? 2 : .8f), .085f, .12f,
                -.2f, 16, .91f, tint, (int) (245 * (1 - impact)));
        sparks(y, impact, cannon ? 1.82f : .95f, tint);
    }

    private void sparks(float y, float t, float radius, int tint) {
        if (t >= 1) return;
        int count = detailed ? 16 : 6;
        for (int i = 0; i < count; i++) {
            float a = 2.4f * i, speed = .66f + .32f * sin(31.3f * i);
            float r = .2f + (2 - t) * t * radius * speed;
            float dy = t * (1.6f + 1.52f * cos(i * 8.5f) - 1.65f*t);
            mesh.shard(cos(a) * r, y + dy, sin(a) * r, -a + 1.56f, .048f,
                    .19f * (1 - t) + .055f, i % 3 == 0 ? WHITE : tint, (int) (255 * unit((1-t) * 2)));
        }
    }

    private void fuse() {
        int tint = age % 3 < 1 ? WHITE : EMBER;
        float r = 1.4f - progress;
        mesh.ring(r, .07f, .14f, age * .12f, 8, .79f, tint, 236);
        mesh.ring((float) DamageCardFxScheduler.BLAST_RADIUS, .055f, .09f, 0, 32, .55f, EMBER, 150);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6;
            mesh.box(r*cos(a), .28f, r*sin(a), .13f, .44f, .13f, tint, 224);
        }
    }

    private void explosion(boolean blast) {
        float reach = blast ? (float) DamageCardFxScheduler.BLAST_RADIUS : 1.86f;
        float t = progress, front = 1 - (1-t)*(1-t)*(1-t);
        float radius = front * reach;
        int alpha = (int) (255 * unit((1-t)*1.6f));
        mesh.ring(radius, .085f, .23f * (1-t), t, 32, .95f, WHITE, alpha);
        mesh.ring(radius * .9f, .15f, .18f, -t, 24, .68f, EMBER, alpha);
        int count = detailed ? 14 : 6;
        for (int i = 0; i < count; ++i) {
            float a = 2.4f * i, u = cos(a), v = sin(a);
            float dist = (.41f + front * (.93f + .31f * sin(i*15))) * (blast ? 1.52f : 1);
            float rise = (.91f + .51f * unit(sin(i*7.1f))) * t;
            float size = (.41f + .17f*cos(i*4.12f)) * (1-t);
            float lift = .38f + .25f * sin(i * 4.8f) + rise * (4.07f - t * 3.2f);
            mesh.box(dist*u, lift, dist*v, size, size, size, i%3 == 0 ? GOLD : EMBER, alpha);
            if (detailed && i%2 == 0) {
                float w = .18f + .28f*t;
                mesh.box(dist*u, lift + rise + .19f, dist*v, w, w, w, 0x54444A, (int) (85*(1-t)));
            }
        }
        if (t < .66f) {
            float flash = 1 - t / .66f;
            for (int i = 0; i < (detailed ? 16 : 6); i++) {
                float a = i * 2.4f;
                float length = (.72f + .45f * cos(8.1f*i)) * flash;
                float u = cos(a), v = sin(a), r = .64f + t * 2.1f;
                mesh.shard(u*r, .55f + t*(2 + cos(i*7)), v*r, -u*.92f, .085f, length,
                        i%3 == 0 ? WHITE : GOLD, alpha);
            }
        }
        sparks(.69f, t, blast ? 3 : 1.7f, GOLD);
    }

    private void brick() {
        float fall = Math.max(0, age - BrickFlight.HOVER);
        float turn = unit(fall / 6.8f);
        mesh.turn(yaw + .45f + .32f * age, .14f * sin(age * 1.2f) + turn * TAU);
        mesh.box(0, 0, 0, 1.14f, .44f, .57f, 0x913F30, 255);
        mesh.box(0, .033f, 0, 1.18f, .36f, .6f, 0xD66A48, 255);
        mesh.box(0, .209f, 0, 1.13f, .075f, .55f, 0xFFA270, 255);
        for (int i = -1; i <= 1; i++) {
            mesh.box(i*.35f, .244f, 0, .2f, .019f, .24f, 0x703526, 255);
            mesh.box(i*.35f, -.224f, 0, .2f, .02f, .24f, 0x642E25, 255);
        }
    }

    private void brickStreaks() {
        if (!detailed) return;
        float turn = unit((age - BrickFlight.HOVER) / 6.8f);
        for (int i = 0; i < 6; ++i) {
            float a = TAU*i/6;
            float length = .14f + turn * (1.35f + .49f * sin(5.3f*i));
            mesh.box(.53f*cos(a), .41f + length * .5f, .53f*sin(a), .045f, length, .045f,
                    i%2 == 0 ? 0xFFAD62 : WHITE, 172);
        }
    }

    private void brickBreak() {
        float t = progress;
        mesh.ring(.35f + t, .06f, .14f*(1-t), .15f, 12, .77f, WHITE, (int) (230*(1-t)));
        for (int i = 0; i < (detailed ? 14 : 6); i++) {
            float a = i * 2.4f, r = .24f + t*(.8f + .46f*cos(i*5.5f));
            float size = (.16f + .05f*cos(i*8.2f)) * (1-t);
            float y = t*(2.84f + 1.18f*cos(i*4.8f) - t*5.6f);
            if (y < -height) continue;
            mesh.box(cos(a)*r, y, sin(a)*r, size*1.6f, size, size, i%2 == 0 ? 0xC45A36 : 0xF39463, 248);
        }
    }

    private void meteor() {
        float spin = age * .42f;
        mesh.turn(yaw + spin, .22f * sin(spin));
        mesh.box(0, .53f, 0, .84f, .74f, .84f, 0x702B24, 255);
        mesh.box(0, .23f, 0, .73f, .46f, .73f, 0xFFDE68, 255);
        mesh.box(0, .46f, 0, .92f, .3f, .92f, EMBER, 243);
        mesh.box(0, .8f, 0, .62f, .5f, .62f, 0xFF9A1D, 243);
        mesh.box(0, .36f, 0, 1.03f, .14f, 1.03f, WHITE, 210);
    }

    private void trail() {
        float spin = age * .42f;
        mesh.turn(yaw + spin, .22f * sin(spin));
        mesh.box(0, .29f, 0, .95f, .09f, .95f, GOLD, 215);
        mesh.turn(yaw, 0);
        for (int i = 0; i < 8; ++i) {
            float a = TAU*i/8 + spin;
            float length = .68f + (1.12f + .69f*cos(i*9.3f + age)) * unit(age/2);
            float r = .34f + .08f*sin(a);
            mesh.box(cos(a)*r, .7f + length/2, sin(a)*r, .18f, length, .18f,
                    i%2 == 0 ? EMBER : GOLD, 146);
        }
        if (!detailed) return;
        for (int i = 0; i < 14; ++i) {
            float a = 2.4f*i, f = (age * .126f + .39f*i) % 1;
            float w = .29f*(1-f);
            mesh.box(cos(a)*f, 1.17f + f*3.4f, sin(a)*f, w, w, w,
                    i%2 == 0 ? 0x533639 : EMBER, (int) (188*(1-f)));
        }
    }

    private void sword(boolean hit) {
        float t = progress;
        float fade = hit ? unit(1.27f - t*1.54f) : unit(.42f + age*.49f);
        int alpha = (int) (255*fade);
        float tip = hit ? -.75f * unit(age/2) : 0;
        mesh.turn(yaw + (hit ? 0 : -.55f*(1-t)), 0);
        // Stepped point, polished edge and an inset fuller on both sides of the blade.
        for (int i = 0; i < 3; i++) {
            float w = .13f * (i+1);
            mesh.box(0, tip + .075f + i*.15f, 0, w, .15f, .13f, i==0 ? WHITE : MINT, alpha);
        }
        mesh.box(0, tip + 1.36f, 0, .46f, 1.82f, .14f, 0x188969, alpha);
        mesh.box(0, tip + 1.36f, 0, .34f, 1.82f, .16f, MINT, alpha);
        mesh.box(-.086f, tip + 1.34f, 0, .13f, 1.78f, .18f, WHITE, alpha);
        mesh.box(.03f, tip + 1.56f, 0, .074f, 1.32f, .19f, 0x37B494, alpha);
        mesh.box(0, tip + 2.71f, 0, .19f, .84f, .19f, 0x75492F, alpha);
        mesh.box(0, tip + 3.1f, 0, .34f, .24f, .31f, GOLD, alpha);
        mesh.box(0, tip + 2.3f, 0, 1.52f, .22f, .27f, GOLD, alpha);
        mesh.box(0, tip + 2.39f, 0, 1.28f, .08f, .3f, 0xFFF298, alpha);
        for (int side = -1; side <= 1; side += 2) {
            mesh.box(.72f*side, tip + 2.18f, 0, .22f, .24f, .27f, 0xEC8713, alpha);
        }
        mesh.box(0, tip + 2.3f, 0, .53f, .48f, .32f, 0xFFE05F, alpha);
        mesh.box(0, tip + 2.3f, 0, .28f, .29f, .35f, 0x12AD7C, alpha);
    }

    private void swordGlow(boolean hit) {
        float t = progress;
        int alpha = (int) (220 * (hit ? unit(1.27f - t*1.54f) : unit(.42f + age*.49f)));
        mesh.turn(yaw + (hit ? 0 : -.55f*(1-t)), 0);
        float tip = hit ? -.75f * unit(age/2) : 0;
        mesh.box(0, tip + 2.30f, 0, .135f, .14f, .372f, MINT, alpha);
        mesh.box(-.09f, tip + 1.35f, 0, .058f, 1.78f, .2f, MINT, alpha / 2);
        if (hit) {
            mesh.ring(.38f + 1.17f*t, .04f, .13f, t, 14, .78f, MINT, alpha);
            sparks(.06f, t, 1.66f, GOLD);
        } else {
            mesh.ring(.86f - t*.2f, .39f, .085f, t*2, 8, .77f, 0xFFE35C, 233);
            if (detailed) {
                for (int i = 0; i < 7; i++) {
                    float a = i * 2.4f + age*.16f;
                    mesh.box(.58f*cos(a), .8f+i*.39f, .58f*sin(a), .052f, .18f + t*t*1.48f,
                            .052f, i%2 == 0 ? MINT : GOLD, 198);
                }
            }
        }
    }
}
