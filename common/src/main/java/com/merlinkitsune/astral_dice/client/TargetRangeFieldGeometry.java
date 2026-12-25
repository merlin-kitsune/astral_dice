package com.merlinkitsune.astral_dice.client;

/**
 * 动态涌动半透明圆形范围场几何生成器（R3 / R4，三线共享纯数学实现）。
 *
 * <p>包含四层视觉结构：
 * <ol>
 *   <li>径向渐变底盘（内侧 alpha {@code 0.06} → 外沿 alpha {@code 0.20}）；</li>
 *   <li>两道错峰向外涌动的脉冲光波（周期 {@code 1.4s}，相位差 {@code 0.5}）；</li>
 *   <li>外沿锐利发光边界环（亮度向白色混入 45%，呼吸 alpha {@code 0.78..0.92}）；</li>
 *   <li>可选的 {@code 0.32} 格垂直渐隐光幕（底部 {@code 0.48} → 顶部 {@code 0.0}，光波抵达外沿时微微增强）。</li>
 * </ol>
 */
public final class TargetRangeFieldGeometry {
    private static final int SEGMENTS = 64;
    private static final float FLOOR_Y = 0.03F;
    private static final float DIVIDER_Y = 0.036F;
    private static final float CURTAIN_HEIGHT = 0.32F;
    private static final float PULSE_PERIOD_SEC = 1.4F;
    private static final float TWO_PI = (float) (Math.PI * 2.0D);

    private static final float[] COS = new float[SEGMENTS + 1];
    private static final float[] SIN = new float[SEGMENTS + 1];

    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            float angle = (i / (float) SEGMENTS) * TWO_PI;
            COS[i] = (float) Math.cos(angle);
            SIN[i] = (float) Math.sin(angle);
        }
    }

    /** 顶点输出回调（与三线不同的 VertexConsumer API 解耦）。 */
    @FunctionalInterface
    public interface Vertex {
        void put(float x, float y, float z, float r, float g, float b, float a);
    }

    private TargetRangeFieldGeometry() {}

    /**
     * 绘制带动态向外涌动光波的圆盘或圆环范围场（局部坐标系，原点为圆心脚底平面）。
     */
    public static void emitPulsingField(Vertex sink, double rInner, double rOuter,
                                        int rgb, float timeSec, boolean emitCurtain) {
        if (rOuter <= rInner || rOuter <= 0.01D) return;

        float rBase = ((rgb >> 16) & 0xFF) / 255.0F;
        float gBase = ((rgb >> 8) & 0xFF) / 255.0F;
        float bBase = (rgb & 0xFF) / 255.0F;

        float rWave = lerp(rBase, 1.0F, 0.35F);
        float gWave = lerp(gBase, 1.0F, 0.35F);
        float bWave = lerp(bBase, 1.0F, 0.35F);

        float rEdge = lerp(rBase, 1.0F, 0.45F);
        float gEdge = lerp(gBase, 1.0F, 0.45F);
        float bEdge = lerp(bBase, 1.0F, 0.45F);

        float ri = (float) Math.max(0.0D, rInner);
        float ro = (float) rOuter;
        float span = ro - ri;

        // 1. 径向渐变底盘（alpha 0.06 -> 0.20）
        emitRingQuadStrip(sink, ri, ro, FLOOR_Y,
                rBase, gBase, bBase, 0.06F,
                rBase, gBase, bBase, 0.20F);

        // 2. 两道错峰向外涌动的脉冲光波（周期 1.4s）
        float basePhase = frac(timeSec / PULSE_PERIOD_SEC);
        float waveHalfWidth = clamp(span * 0.11F, 0.22F, 0.90F);
        float edgePulseBoost = 0.0F;
        for (int w = 0; w < 2; w++) {
            float p = frac(basePhase + w * 0.5F);
            float waveCenter = ri + span * p;
            float wInner = Math.max(ri, waveCenter - waveHalfWidth);
            float wMid = clamp(waveCenter, ri, ro);
            float wOuter = Math.min(ro, waveCenter + waveHalfWidth * 0.45F);
            float peakAlpha = 0.42F * (float) Math.sin(Math.PI * p);

            if (p > 0.72F) {
                edgePulseBoost = Math.max(edgePulseBoost, (float) Math.sin(Math.PI * (p - 0.72F) / 0.28F));
            }
            if (peakAlpha > 0.01F) {
                if (wMid > wInner + 0.005F) {
                    emitRingQuadStrip(sink, wInner, wMid, FLOOR_Y + 0.002F,
                            rWave, gWave, bWave, 0.0F,
                            rWave, gWave, bWave, peakAlpha);
                }
                if (wOuter > wMid + 0.005F) {
                    emitRingQuadStrip(sink, wMid, wOuter, FLOOR_Y + 0.002F,
                            rWave, gWave, bWave, peakAlpha,
                            rWave, gWave, bWave, 0.0F);
                }
            }
        }

        // 3. 外沿锐利发光边界环
        float borderWidth = clamp(ro * 0.035F, 0.08F, 0.22F);
        float bInner = Math.max(ri, ro - borderWidth);
        float borderAlpha = 0.78F + 0.14F * (0.5F + 0.5F * (float) Math.sin(timeSec * 4.5F))
                + 0.08F * edgePulseBoost;
        emitRingQuadStrip(sink, bInner, ro, FLOOR_Y + 0.004F,
                rEdge, gEdge, bEdge, borderAlpha * 0.55F,
                rEdge, gEdge, bEdge, Math.min(1.0F, borderAlpha));

        // 4. 外沿垂直渐隐光幕
        if (emitCurtain) {
            float curtainBottomAlpha = Math.min(0.75F, 0.48F + 0.18F * edgePulseBoost);
            for (int i = 0; i < SEGMENTS; i++) {
                float x0 = COS[i] * ro, z0 = SIN[i] * ro;
                float x1 = COS[i + 1] * ro, z1 = SIN[i + 1] * ro;
                sink.put(x0, FLOOR_Y, z0, rEdge, gEdge, bEdge, curtainBottomAlpha);
                sink.put(x1, FLOOR_Y, z1, rEdge, gEdge, bEdge, curtainBottomAlpha);
                sink.put(x1, FLOOR_Y + CURTAIN_HEIGHT, z1, rBase, gBase, bBase, 0.0F);
                sink.put(x0, FLOOR_Y + CURTAIN_HEIGHT, z0, rBase, gBase, bBase, 0.0F);
            }
        }
    }

    /** 绘制单色分割环（用于小克 4 格敌方圈与 8 格友方环之间的白色分隔线）。 */
    public static void emitDividerRing(Vertex sink, double rInner, double rOuter, int rgb, float alpha) {
        if (rOuter <= rInner) return;
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        emitRingQuadStrip(sink, (float) rInner, (float) rOuter, DIVIDER_Y,
                r, g, b, alpha, r, g, b, alpha);
    }

    private static void emitRingQuadStrip(Vertex sink, float r0, float r1, float y,
                                          float cr0, float cg0, float cb0, float ca0,
                                          float cr1, float cg1, float cb1, float ca1) {
        for (int i = 0; i < SEGMENTS; i++) {
            float c0 = COS[i], s0 = SIN[i];
            float c1 = COS[i + 1], s1 = SIN[i + 1];
            sink.put(c0 * r0, y, s0 * r0, cr0, cg0, cb0, ca0);
            sink.put(c0 * r1, y, s0 * r1, cr1, cg1, cb1, ca1);
            sink.put(c1 * r1, y, s1 * r1, cr1, cg1, cb1, ca1);
            sink.put(c1 * r0, y, s1 * r0, cr0, cg0, cb0, ca0);
        }
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float frac(float v) {
        return v - (float) Math.floor(v);
    }
}
