package com.merlinkitsune.astral_dice.client;

import static com.merlinkitsune.astral_dice.client.AttackFxMesh.*;

/** One skill hit. Each peak of misaki_blade.ogg gets its own arc and short afterimage. */
final class SakuraSlashFx {
    private static final int PINK = 0xFF87B7;
    private static final int PEARL = 0xFFF7FF;

    // Peaks in the 800–1900 Hz band of the 48 kHz clip, in milliseconds at pitch 1.
    private static final Cut[] CUTS = {
            new Cut(63,   .52f,  1, 1.61f, -.05f),
            new Cut(207, -.56f, -1, 1.62f,  .05f),
            new Cut(335,  .15f,  1, 1.85f,  .24f),
            new Cut(457,  .86f, -1, 1.47f,  .03f),
            new Cut(573, -.14f,  1, 2.21f, -.10f)
    };

    private SakuraSlashFx() {}

    static void draw(AttackFxMesh mesh, float age, float height, boolean detailed) {
        for (int i = 0; i < CUTS.length; i++) {
            Cut cut = CUTS[i];
            float ms = age * 50 - cut.peak;
            if (ms < -63) break;
            boolean last = i == CUTS.length - 1;
            cut.arc(mesh, ms, height * .54f + cut.lift, last, detailed);
            if (ms > 0) cut.petals(mesh, ms, height * .54f + cut.lift, i, last, detailed);
        }
    }

    private record Cut(int peak, float dx, float dy, float direction, float radius, float lift) {
        Cut(int peak, float angle, float direction, float radius, float lift) {
            this(peak, cos(angle), sin(angle), direction, radius, lift);
        }

        void arc(AttackFxMesh mesh, float ms, float y, boolean last, boolean detailed) {
            float travel = last ? 126 : 96;
            float front = unit(.5f + ms / travel);
            float tail = unit(.5f + (ms - (last ? 128 : 84)) / travel);
            if (front <= tail) return;
            float opacity = unit(1.32f - tail * 1.4f);
            int slices = detailed ? 20 : 12;
            for (int i = 0; i < slices; i++) {
                float a = Math.max(tail, (float)i / slices);
                float b = Math.min(front, (i + 1f) / slices);
                if (a >= b) continue;
                float width = (.018f + (last ? .285f : .195f) * sin((a+b) * TAU/4)) * opacity;
                band(mesh, y, a, b, -width, -.56f*width, 0xF63E7B, (int)(200*opacity));
                band(mesh, y, a, b, -.56f*width, -.13f*width, PINK, (int)(244*opacity));
                band(mesh, y, a, b, -.13f*width, .47f*width, PEARL, (int)(255*opacity));
                if (detailed && i%4 != 0)
                    band(mesh, y, a, b, -1.62f*width, -1.39f*width, PINK, (int)(164*opacity));
            }
            float spark = unit(1 - Math.abs(ms-8) / (last ? 73 : 44));
            if (spark > 0) {
                float size = (last ? .51f : .31f) * spark;
                mesh.shard(0, y, 1.0f, .26f, .055f, size, PEARL, (int)(240*spark));
                mesh.shard(0, y, 1.0f, 1.83f, .04f, size*.72f, PINK, (int)(240*spark));
            }
        }

        private void band(AttackFxMesh mesh, float y, float a, float b, float low, float high, int rgb, int alpha) {
            edge(mesh, y, a, low, rgb, alpha);
            edge(mesh, y, b, low, rgb, alpha);
            edge(mesh, y, b, high, rgb, alpha);
            edge(mesh, y, a, high, rgb, alpha);
        }

        private void edge(AttackFxMesh mesh, float y, float t, float offset, int color, int alpha) {
            float theta = (t - .5f) * 3.30f;
            float across = direction * radius * sin(theta);
            float bend = .16f * cos(theta) + offset;
            mesh.point(dx * across - dy * bend, y + dy * across + dx * bend,
                    -.12f + cos(theta) * (1.08f + offset*.56f), color, alpha);
        }

        void petals(AttackFxMesh mesh, float ms, float y, int cut, boolean last, boolean detailed) {
            float t = ms / (last ? 681 : 390);
            if (t >= 1) return;
            int count = last ? (detailed ? 15 : 7) : (detailed ? 5 : 2);
            float fade = unit((1-t)*2.1f);
            for (int i = 0; i < count; i++) {
                float a = cut*3.94f + i*2.40f;
                float along = direction * (radius * cos(a) * (.23f + .88f*t) + .67f*t);
                float lift = .47f * t * sin(a*3) + (last ? 2.8f : 1.6f)*t*(1-t) - .78f*t*t;
                float size = (.049f + .022f*(i%3)) * fade;
                mesh.shard(dx*along, y + dy*along + lift, .60f + sin(a)*(.44f+t),
                        a+t*9, size*.63f, size, i%3 == 0 ? 0xFFE1EE : PINK, (int)(238*fade));
            }
        }
    }
}
