package com.merlinkitsune.astral_dice.client;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import com.merlinkitsune.astral_dice.combat.DamageNumberColors;

/** 每个受击者按颜色分槽，命中时冻结坐标，目标消失后仍可显示。 */
public final class DamageNumberStore {

    /** 单条数字的存活 tick 数(与改造前一致)。 */
    public static final int DURATION = 40;
    /** 「移出扩散」的扩散角上限(度):每条数字的方向在 ±该值内随机。 */
    public static final float MAX_SPREAD_DEGREES = 30.0f;

    private static final Map<Long, Entry> ACTIVE = new HashMap<>();

    private DamageNumberStore() {
    }

    /**
     * 收到一条服务端跳数字。
     *
     * @param entityId 受击者实体 id，用于分槽和识别本地玩家
     * @param damage   该组别本 tick 的总值
     * @param color    低 24 位为组别颜色，高位标记本次是否只有一个可见组
     * @param x        命中那一刻冻结的世界坐标
     */
    public static void add(int entityId, int damage, int color, double x, double y, double z) {
        if (damage <= 0) return;
        if ((color & DamageNumberColors.SINGLE) != 0) {
            color &= 0xFFFFFF;
            ACTIVE.remove(key(entityId, DamageNumberColors.opposite(color)));
        }
        ACTIVE.put(key(entityId, color),
                new Entry(entityId, damage, color, x, y, z, randomSpreadRadians(), DURATION));
    }

    /** 当前在显的数字(渲染顺序不重要,每条自带扩散角与冻结坐标)。 */
    public static Collection<Entry> active() {
        return ACTIVE.values();
    }

    public static boolean isEmpty() {
        return ACTIVE.isEmpty();
    }

    /** 每客户端 tick 推进一次(在 {@code ClientTickHandler} 里调用)。 */
    public static void tick() {
        Iterator<Map.Entry<Long, Entry>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Entry entry = it.next().getValue();
            entry.remaining--;
            if (entry.remaining <= 0) {
                it.remove();
            }
        }
    }

    public static void clear() {
        ACTIVE.clear();
    }

    /** ±{@link #MAX_SPREAD_DEGREES} 度内的随机扩散角(弧度)。 */
    private static float randomSpreadRadians() {
        double degrees = (ThreadLocalRandom.current().nextDouble() * 2.0 - 1.0) * MAX_SPREAD_DEGREES;
        return (float) Math.toRadians(degrees);
    }

    private static long key(int entityId, int color) {
        return ((long) entityId << 32) | (color & 0xFFFFFFFFL);
    }

    /** 一条正在漂浮的伤害数字。字段全部 final(除剩余 tick)⇒ 坐标与扩散角在生成后不再变化。 */
    public static final class Entry {
        public final int entityId;
        public final int damage;
        public final int color;
        /** 冻结的世界坐标(命中那一刻的目标眼部下移 0.5 格)。 */
        public final double x;
        public final double y;
        public final double z;
        /** 该条数字自己的扩散角(弧度,±30°)。 */
        public final float spreadRadians;
        public int remaining;

        Entry(int entityId, int damage, int color, double x, double y, double z, float spreadRadians, int remaining) {
            this.entityId = entityId;
            this.damage = damage;
            this.color = color;
            this.x = x;
            this.y = y;
            this.z = z;
            this.spreadRadians = spreadRadians;
            this.remaining = remaining;
        }
    }
}
