package com.merlinkitsune.astral_dice.client;

/** Small untextured faces in local space. Positive Z points towards the caster. */
final class AttackFxMesh {
    static final float TAU = (float) (Math.PI * 2);

    @FunctionalInterface
    interface Vertex {
        void put(float x, float y, float z, int rgb, int alpha);
    }

    private final Vertex out;
    private float cos, sin, rollCos, rollSin;

    AttackFxMesh(Vertex out, float yaw) {
        this.out = out;
        turn(yaw, 0);
    }

    void turn(float yaw, float roll) {
        cos = cos(yaw);
        sin = sin(yaw);
        rollCos = cos(roll);
        rollSin = sin(roll);
    }

    static float sin(float x) { return (float) Math.sin(x); }
    static float cos(float x) { return (float) Math.cos(x); }
    static float unit(float x) { return Math.min(1, Math.max(0, x)); }

    void point(float x, float y, float z, int color, int alpha) {
        float u = rollCos * x - rollSin * y;
        out.put(cos * u + sin * z, rollSin * x + rollCos * y, cos * z - sin * u, color, alpha);
    }

    private static int shade(int rgb, int factor) {
        return ((rgb & 0xFF00FF) * factor >>> 8 & 0xFF00FF) | ((rgb & 0xFF00) * factor >> 8 & 0xFF00);
    }

    void tile(float x, float y, float z, float w, float h, int color, int alpha) {
        float left = x - w / 2, right = x + w / 2, top = y + h / 2, bottom = y - h / 2;
        point(left, bottom, z, color, alpha);
        point(right, bottom, z, color, alpha);
        point(right, top, z, color, alpha);
        point(left, top, z, color, alpha);
    }

    void box(float x, float y, float z, float w, float h, float depth, int color, int alpha) {
        if (alpha <= 0 || w <= 0 || depth <= 0 || h <= 0) return;
        float l = x - w / 2, r = x + w / 2, t = y + h / 2, b = y - h / 2;
        float f = z + depth / 2, k = z - depth / 2;
        int side = shade(color, 207), dark = shade(color, 159);
        tile(x, y, f, w, h, color, alpha);
        tile(x, y, k, -w, h, color, alpha);
        point(l,b,k,side,alpha); point(l,b,f,side,alpha); point(l,t,f,side,alpha); point(l,t,k,side,alpha);
        point(r,b,f,side,alpha); point(r,b,k,side,alpha); point(r,t,k,side,alpha); point(r,t,f,side,alpha);
        point(l,t,f,color,alpha); point(r,t,f,color,alpha); point(r,t,k,color,alpha); point(l,t,k,color,alpha);
        point(l,b,k,dark,alpha); point(r,b,k,dark,alpha); point(r,b,f,dark,alpha); point(l,b,f,dark,alpha);
    }

    /** A horizontal band. Gaps and alternate colours stay aligned as the radius changes. */
    void ring(float radius, float y, float width, float rotation, int count, float fill, int color, int alpha) {
        if (alpha <= 0 || radius <= 0) return;
        float step = TAU / count, inner = Math.max(0, radius - width);
        for (int i = 0; i < count; i++) {
            float a = rotation + i * step, b = a + step * fill;
            float u = cos(a), v = sin(a), s = cos(b), t = sin(b);
            point(u * radius, y, v * radius, color, alpha);
            point(u * inner, y, v * inner, color, alpha);
            point(s * inner, y, t * inner, color, alpha);
            point(s * radius, y, t * radius, color, alpha);
        }
    }

    /** A spinning four-corner shard with a contrasting back edge. */
    void shard(float x, float y, float z, float angle, float w, float h, int color, int alpha) {
        float a = cos(angle), b = sin(angle), c = cos(angle * 1.7f);
        point(x - w*a, y - w*b, z, color, alpha);
        point(x + h*b, y - h*a, z + w*c, color, alpha);
        point(x + w*a, y + w*b, z, shade(color, 214), alpha);
        point(x - h*b, y + h*a, z - w*c, color, alpha);
    }
}
