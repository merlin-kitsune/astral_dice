package com.merlinkitsune.astral_dice.loot;

import java.util.Set;
import java.util.function.IntUnaryOperator;

/**
 * 统一的怪物击杀掉落判定规则（三线共享，纯 Java 17）。
 *
 * <p>档位严格互斥，优先级自上而下：{@link MobTier#BOSS} &gt; {@link MobTier#ELITE}
 * &gt; {@link MobTier#NORMAL_HOSTILE} &gt; {@link MobTier#NON_HOSTILE}。
 *
 * <ul>
 *   <li><b>星币</b>（仅玩家击杀，不要求佩戴骰子）：Boss 必掉 15–30 个；精英怪必掉 1–3 个；
 *       普通与未登记敌对怪物按 {@code normalChance}（基础 15%，叠加满级 LOOT 立牌加成）掉落 1 个。</li>
 *   <li><b>黄金星盘</b>（沿用 T2+ 骰子门槛）：Boss 必掉 1 个；精英怪 3% 掉落 1 个。</li>
 *   <li><b>星盘</b>（不要求玩家击杀与佩戴骰子）：保留全部原版特化档位；其余 Boss 必掉 1 个，
 *       其余敌对怪（含第三方）0.3% 掉落 1 个。</li>
 * </ul>
 */
public final class MobKillDropRules {

    public static final float NORMAL_HOSTILE_STAR_COIN_CHANCE = 0.15F;
    public static final int ELITE_STAR_COIN_MIN = 1;
    public static final int ELITE_STAR_COIN_MAX = 3;
    public static final int BOSS_STAR_COIN_MIN = 15;
    public static final int BOSS_STAR_COIN_MAX = 30;
    public static final int GOLDEN_STAR_PLATE_ELITE_DROP_PERCENT = 3;

    private static final float STAR_PLATE_WITHER_SKELETON_OR_GUARDIAN_CHANCE = 0.05F;
    private static final float STAR_PLATE_LEGACY_COMMON_CHANCE = 0.01F;
    private static final float STAR_PLATE_MONSTER_FALLBACK_CHANCE = 0.003F;

    private static final Set<String> LEGACY_ONE_PERCENT_STAR_PLATE_ENTITIES = Set.of(
            "minecraft:zombie",
            "minecraft:skeleton",
            "minecraft:creeper",
            "minecraft:spider",
            "minecraft:enderman",
            "minecraft:witch",
            "minecraft:ravager",
            "minecraft:evoker",
            "minecraft:vindicator",
            "minecraft:drowned"
    );

    private MobKillDropRules() {
    }

    /** 怪物掉落分级（互斥）。 */
    public enum MobTier {
        NON_HOSTILE,
        NORMAL_HOSTILE,
        ELITE,
        BOSS
    }

    /** Java 17 标准库没有 FloatSupplier，供各平台传入 {@code RandomSource#nextFloat}。 */
    @FunctionalInterface
    public interface FloatSupplier {
        float getAsFloat();
    }

    /** 按 Boss &gt; 精英 &gt; 普通敌对怪 &gt; 非敌对生物 严格互斥分级。 */
    public static MobTier classify(boolean boss, boolean elite, boolean hostile) {
        if (boss) return MobTier.BOSS;
        if (elite) return MobTier.ELITE;
        if (hostile) return MobTier.NORMAL_HOSTILE;
        return MobTier.NON_HOSTILE;
    }

    /** 计算本次击杀应掉落的星币数量。 */
    public static int rollStarCoinCount(
            MobTier tier,
            boolean playerKill,
            float normalChance,
            IntUnaryOperator nextInt,
            FloatSupplier nextFloat
    ) {
        if (!playerKill || tier == null || tier == MobTier.NON_HOSTILE) {
            return 0;
        }
        return switch (tier) {
            case BOSS -> BOSS_STAR_COIN_MIN + nextInt.applyAsInt(BOSS_STAR_COIN_MAX - BOSS_STAR_COIN_MIN + 1);
            case ELITE -> ELITE_STAR_COIN_MIN + nextInt.applyAsInt(ELITE_STAR_COIN_MAX - ELITE_STAR_COIN_MIN + 1);
            case NORMAL_HOSTILE -> nextFloat.getAsFloat() < normalChance ? 1 : 0;
            case NON_HOSTILE -> 0;
        };
    }

    /** 计算本次击杀应掉落的黄金星盘数量（保持 T2+ 骰子门槛）。 */
    public static int rollGoldenStarPlateCount(MobTier tier, int diceTier, IntUnaryOperator nextInt) {
        if (diceTier < 2 || tier == null) {
            return 0;
        }
        return switch (tier) {
            case BOSS -> 1;
            case ELITE -> nextInt.applyAsInt(100) < GOLDEN_STAR_PLATE_ELITE_DROP_PERCENT ? 1 : 0;
            case NORMAL_HOSTILE, NON_HOSTILE -> 0;
        };
    }

    /** 计算本次死亡应掉落的普通星盘数量（不要求玩家击杀或佩戴骰子）。 */
    public static int rollStarPlateCount(
            String entityId,
            MobTier tier,
            IntUnaryOperator nextInt,
            FloatSupplier nextFloat
    ) {
        if (entityId != null) {
            switch (entityId) {
                case "minecraft:ender_dragon":
                case "minecraft:ghast":
                    return 1;
                case "minecraft:wither":
                    return 5;
                case "minecraft:warden":
                    return 3 + nextInt.applyAsInt(3);
                case "minecraft:elder_guardian":
                    return 1 + nextInt.applyAsInt(3);
                case "minecraft:wither_skeleton":
                case "minecraft:guardian":
                    return nextFloat.getAsFloat() < STAR_PLATE_WITHER_SKELETON_OR_GUARDIAN_CHANCE ? 1 : 0;
                default:
                    if (LEGACY_ONE_PERCENT_STAR_PLATE_ENTITIES.contains(entityId)) {
                        return nextFloat.getAsFloat() < STAR_PLATE_LEGACY_COMMON_CHANCE ? 1 : 0;
                    }
                    break;
            }
        }
        if (tier == MobTier.BOSS) {
            return 1;
        }
        if (tier == MobTier.ELITE || tier == MobTier.NORMAL_HOSTILE) {
            return nextFloat.getAsFloat() < STAR_PLATE_MONSTER_FALLBACK_CHANCE ? 1 : 0;
        }
        return 0;
    }
}
