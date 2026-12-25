package com.merlinkitsune.astral_dice.client;

import net.minecraft.world.phys.AABB;

/**
 * 升级版双层发光全息棱柱目标框几何生成器（R13，三线共享纯数学实现）。
 *
 * <p>分为两个通道绘制：
 * <ul>
 *   <li>实心内核层（{@link #emitSolidCore}）：亮度向白色混入 50%，带轻微呼吸，保持锋利轮廓；</li>
 *   <li>半透明外晕层（{@link #emitGlowHalo}）：更宽的半透明棱柱光晕 + 命中目标专属的 8 个亮角与 6 面微弱全息玻璃光泽。</li>
 * </ul>
 */
public final class TargetBoxGeometry {
    /** 带朝外法线信息的四边形顶点输出回调。 */
    @FunctionalInterface
    public interface QuadVertex {
        void put(float x, float y, float z, float r, float g, float b, float a);
    }

    private enum Axis { X, Y, Z }

    private TargetBoxGeometry() {}

    /** 绘制锋利的浅亮实心内芯边框。 */
    public static void emitSolidCore(QuadVertex sink, AABB box, float lineWidth, int rgb, float timeSec, boolean hovered) {
        float breath = hovered ? (0.92F + 0.08F * (0.5F + 0.5F * (float) Math.sin(timeSec * 4.2F))) : 1.0F;
        float r = lerp(((rgb >> 16) & 0xFF) / 255.0F, 1.0F, hovered ? 0.50F : 0.30F) * breath;
        float g = lerp(((rgb >> 8) & 0xFF) / 255.0F, 1.0F, hovered ? 0.50F : 0.30F) * breath;
        float b = lerp((rgb & 0xFF) / 255.0F, 1.0F, hovered ? 0.50F : 0.30F) * breath;
        emitPrismEdges(sink, box, lineWidth, r, g, b, 1.0F);
    }

    /** 绘制半透明外层辉光、亮角与全息面光泽。 */
    public static void emitGlowHalo(QuadVertex sink, AABB box, float coreWidth, int rgb, float timeSec, boolean hovered) {
        float rBase = ((rgb >> 16) & 0xFF) / 255.0F;
        float gBase = ((rgb >> 8) & 0xFF) / 255.0F;
        float bBase = (rgb & 0xFF) / 255.0F;

        float haloWidth = coreWidth * (hovered ? 2.15F : 1.85F);
        float haloAlpha = hovered
                ? (0.26F + 0.12F * (0.5F + 0.5F * (float) Math.sin(timeSec * 4.2F)))
                : 0.20F;
        emitPrismEdges(sink, box, haloWidth, rBase, gBase, bBase, haloAlpha);

        if (!hovered) return;

        // 8 个角点高亮立方体（向白混入 70%，增强科技锁定感）
        float rc = lerp(rBase, 1.0F, 0.70F);
        float gc = lerp(gBase, 1.0F, 0.70F);
        float bc = lerp(bBase, 1.0F, 0.70F);
        double ch = coreWidth * 0.95D;
        double[] xs = {box.minX, box.maxX};
        double[] ys = {box.minY, box.maxY};
        double[] zs = {box.minZ, box.maxZ};
        for (double x : xs) {
            for (double y : ys) {
                for (double z : zs) {
                    emitFullBox(sink, x - ch, x + ch, y - ch, y + ch, z - ch, z + ch, rc, gc, bc, 0.68F);
                }
            }
        }

        // 6 面微弱全息光泽（使用 NO_CULL 半透明通道）
        float x0 = (float) box.minX, x1 = (float) box.maxX;
        float y0 = (float) box.minY, y1 = (float) box.maxY;
        float z0 = (float) box.minZ, z1 = (float) box.maxZ;
        float fa = 0.065F;
        // ±X
        quad(sink, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, rBase, gBase, bBase, fa);
        quad(sink, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1, rBase, gBase, bBase, fa);
        // ±Y
        quad(sink, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, rBase, gBase, bBase, fa * 1.15F);
        quad(sink, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, rBase, gBase, bBase, fa);
        // ±Z
        quad(sink, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, rBase, gBase, bBase, fa);
        quad(sink, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, rBase, gBase, bBase, fa);
    }

    private static void emitPrismEdges(QuadVertex sink, AABB box, float lineWidth,
                                       float r, float g, float b, float a) {
        double h = lineWidth / 2.0D;
        double minX = box.minX, minY = box.minY, minZ = box.minZ;
        double maxX = box.maxX, maxY = box.maxY, maxZ = box.maxZ;
        for (double y : new double[]{minY, maxY}) {
            for (double z : new double[]{minZ, maxZ}) {
                emitBoxSides(sink, minX - h, maxX + h, y - h, y + h, z - h, z + h, Axis.X, r, g, b, a);
            }
        }
        for (double x : new double[]{minX, maxX}) {
            for (double z : new double[]{minZ, maxZ}) {
                emitBoxSides(sink, x - h, x + h, minY - h, maxY + h, z - h, z + h, Axis.Y, r, g, b, a);
            }
        }
        for (double x : new double[]{minX, maxX}) {
            for (double y : new double[]{minY, maxY}) {
                emitBoxSides(sink, x - h, x + h, y - h, y + h, minZ - h, maxZ + h, Axis.Z, r, g, b, a);
            }
        }
    }

    private static void emitFullBox(QuadVertex sink,
                                    double x0, double x1, double y0, double y1, double z0, double z1,
                                    float r, float g, float b, float a) {
        float fx0 = (float) x0, fx1 = (float) x1;
        float fy0 = (float) y0, fy1 = (float) y1;
        float fz0 = (float) z0, fz1 = (float) z1;
        emitOrientedQuad(sink, fx1, fy0, fz0, fx1, fy0, fz1, fx1, fy1, fz1, fx1, fy1, fz0, 1, 0, 0, r, g, b, a);
        emitOrientedQuad(sink, fx0, fy0, fz0, fx0, fy0, fz1, fx0, fy1, fz1, fx0, fy1, fz0, -1, 0, 0, r, g, b, a);
        emitOrientedQuad(sink, fx0, fy1, fz0, fx1, fy1, fz0, fx1, fy1, fz1, fx0, fy1, fz1, 0, 1, 0, r, g, b, a);
        emitOrientedQuad(sink, fx0, fy0, fz0, fx1, fy0, fz0, fx1, fy0, fz1, fx0, fy0, fz1, 0, -1, 0, r, g, b, a);
        emitOrientedQuad(sink, fx0, fy0, fz1, fx1, fy0, fz1, fx1, fy1, fz1, fx0, fy1, fz1, 0, 0, 1, r, g, b, a);
        emitOrientedQuad(sink, fx0, fy0, fz0, fx1, fy0, fz0, fx1, fy1, fz0, fx0, fy1, fz0, 0, 0, -1, r, g, b, a);
    }

    private static void emitBoxSides(QuadVertex sink,
                                     double x0, double x1, double y0, double y1, double z0, double z1,
                                     Axis axis, float r, float g, float b, float a) {
        float fx0 = (float) x0, fx1 = (float) x1;
        float fy0 = (float) y0, fy1 = (float) y1;
        float fz0 = (float) z0, fz1 = (float) z1;
        if (axis != Axis.X) {
            emitOrientedQuad(sink, fx1, fy0, fz0, fx1, fy0, fz1, fx1, fy1, fz1, fx1, fy1, fz0, 1, 0, 0, r, g, b, a);
            emitOrientedQuad(sink, fx0, fy0, fz0, fx0, fy0, fz1, fx0, fy1, fz1, fx0, fy1, fz0, -1, 0, 0, r, g, b, a);
        }
        if (axis != Axis.Y) {
            emitOrientedQuad(sink, fx0, fy1, fz0, fx1, fy1, fz0, fx1, fy1, fz1, fx0, fy1, fz1, 0, 1, 0, r, g, b, a);
            emitOrientedQuad(sink, fx0, fy0, fz0, fx1, fy0, fz0, fx1, fy0, fz1, fx0, fy0, fz1, 0, -1, 0, r, g, b, a);
        }
        if (axis != Axis.Z) {
            emitOrientedQuad(sink, fx0, fy0, fz1, fx1, fy0, fz1, fx1, fy1, fz1, fx0, fy1, fz1, 0, 0, 1, r, g, b, a);
            emitOrientedQuad(sink, fx0, fy0, fz0, fx1, fy0, fz0, fx1, fy1, fz0, fx0, fy1, fz0, 0, 0, -1, r, g, b, a);
        }
    }

    private static void emitOrientedQuad(QuadVertex sink,
                                         float ax, float ay, float az,
                                         float bx, float by, float bz,
                                         float cx, float cy, float cz,
                                         float dx, float dy, float dz,
                                         float ox, float oy, float oz,
                                         float r, float g, float b, float a) {
        float e1x = bx - ax, e1y = by - ay, e1z = bz - az;
        float e2x = cx - ax, e2y = cy - ay, e2z = cz - az;
        float nx = e1y * e2z - e1z * e2y;
        float ny = e1z * e2x - e1x * e2z;
        float nz = e1x * e2y - e1y * e2x;
        if (nx * ox + ny * oy + nz * oz < 0.0F) {
            quad(sink, ax, ay, az, dx, dy, dz, cx, cy, cz, bx, by, bz, r, g, b, a);
        } else {
            quad(sink, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, r, g, b, a);
        }
    }

    private static void quad(QuadVertex sink,
                             float ax, float ay, float az,
                             float bx, float by, float bz,
                             float cx, float cy, float cz,
                             float dx, float dy, float dz,
                             float r, float g, float b, float a) {
        sink.put(ax, ay, az, r, g, b, a);
        sink.put(bx, by, bz, r, g, b, a);
        sink.put(cx, cy, cz, r, g, b, a);
        sink.put(dx, dy, dz, r, g, b, a);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
