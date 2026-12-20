package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.starengine.combat.EliteTargets;
import com.merlinkitsune.starengine.item.CuriosCompat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.starengine.combat.PartyRelations;

/**
 * 紫色飞星和金色飞星的目标选择、动画与命中结算。两枚筹码共用冷却。
 * 同一轮双飞星按紫、金的顺序落下。飞星抵达目标头顶时结算技能伤害并将击杀归属给持有者。
 * 金色飞星命中精英怪或首领时，以持有者的星光层数增加伤害。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class ShootingStarManager {

    /** 共享触发冷却：10 秒（两枚筹码共用，用户裁决）。 */
    public static final int COOLDOWN_TICKS = 200;

    /** 路过判定半径（格，用户裁决）。 */
    public static final double RADIUS = 3.0D;


    /**
     * 飞星下落耗时（tick）—— **0.5 秒**。
     *
     * <p>推导：高度 ×3（{@link #FALL_DISTANCE_MULTIPLIER} 由 1.2 → 3.6）+ **速度 ×6**
     * ⇒ 时长 = 行程 ×3 ÷ 速度 ×6 = 原时长的 **1/2**（20 → 10 tick）。
     */
    public static final int FALL_TICKS = 10;

    /** 两枚同时装备时，第一束命中后到第二束开始下落的间隔 —— 0.5 秒（用户 2026-09-24 裁决「间隔加快到 2 倍」）。 */
    public static final int VOLLEY_GAP_TICKS = 10;

    /** 旧口径的落体参考高（格）：起点 = 目标脚底上方 3.0 格、终点 = 碰撞箱中心。 */
    private static final double LEGACY_FALL_REFERENCE = 3.0D;

    /**
     * 下落**行程**相对旧口径（{@link #LEGACY_FALL_REFERENCE} − 碰撞箱高 / 2）的倍数
     * = 历史提速 1.2 倍× 本次抬高 3 倍（2026-09-24 用户裁决「高度提升 3 倍」）= **3.6**。
     */
    private static final double FALL_DISTANCE_MULTIPLIER = 3.6D;

    /** 落体行程下界（格）：极端体型（碰撞箱高 ≥ 6 格）下旧行程 ≤ 0，兜底保证仍有可见下落。 */
    private static final double MIN_FALL_DISTANCE = 0.6D;

    /** 安全上界：单束飞星最长存活（tick），超过即丢弃。 */
    private static final long MAX_AGE_TICKS = 200L;

    private static final Logger LOGGER = LoggerFactory.getLogger(ShootingStarManager.class);

    private static final List<Pending> PENDING = new ArrayList<>();

    public enum Kind {
        PURPLE(1.0F, AttackFx.PURPLE_STAR),
        GOLDEN(2.0F, AttackFx.GOLDEN_STAR);

        private final float baseDamage;
        private final AttackFx effect;

        Kind(float baseDamage, AttackFx effect) {
            this.baseDamage = baseDamage;
            this.effect = effect;
        }

        public float baseDamage() {
            return baseDamage;
        }
    }

    private static final class Pending {
        private final ServerLevel level;
        private final ServerPlayer caster;
        private final LivingEntity target;
        private final Kind kind;
        private final long launchTick;

        private AttackFx.Cue cue;
        private int elapsed;

        private Pending(ServerLevel level, ServerPlayer caster, LivingEntity target, Kind kind, long launchTick) {
            this.level = level;
            this.caster = caster;
            this.target = target;
            this.kind = kind;
            this.launchTick = launchTick;
        }
    }

    private ShootingStarManager() {
    }

    // 落体几何（起点 / 终点 / 行程）—— 公开给冒烟探针核对「1.2 倍速 + 头顶命中」口径

    /**
     * 本口径的落体行程（格）= **旧行程 × {@link #FALL_DISTANCE_MULTIPLIER}**（= 1.2 × 3.0 = 3.6）。
     *
     * <p>旧行程 = {@link #LEGACY_FALL_REFERENCE} − 碰撞箱高 / 2（脚底上方 3.0 格 → 碰撞箱中心）；
     * 本次（2026-09-24 用户裁决「高度提升 3 倍、下落速度加快到 6 倍」）行程再 ×3、时长减半
     * （{@link #FALL_TICKS} 20 → 10）⇒ **每 tick 下落速度 = 原口径的 6 倍**、起点相应抬高 3 倍。
     */
    public static double fallDistance(LivingEntity target) {
        double legacy = LEGACY_FALL_REFERENCE - target.getBbHeight() * 0.5D;
        return Math.max(MIN_FALL_DISTANCE, legacy * FALL_DISTANCE_MULTIPLIER);
    }

    /** 落体起点 = 目标**头顶**（碰撞箱上沿）正上方 {@link #fallDistance} 格，水平取目标所在列。 */
    public static Vec3 launchOrigin(LivingEntity target) {
        Vec3 feet = target.position();
        return new Vec3(feet.x, feet.y + target.getBbHeight() + fallDistance(target), feet.z);
    }

    /** 落体终点 = 目标**头顶**（碰撞箱上沿）正中 —— 「落到目标头顶即视为命中」。 */
    public static Vec3 impactPoint(LivingEntity target) {
        AABB bb = target.getBoundingBox();
        return new Vec3((bb.minX + bb.maxX) * 0.5D, bb.maxY, (bb.minZ + bb.maxZ) * 0.5D);
    }

    // 触发检测（由两枚筹码的 curioTick 调用；共享冷却 + 幂等，重复调用安全）

    /**
     * 每 tick 的触发检测。两枚筹码同时装备时会各调用一次 —— 第一次触发即写入共享冷却，
     * 第二次因此在冷却早退，故**天然幂等**。
     */
    public static void tick(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) return;
        long now = player.level().getGameTime();
        if (now < ModAttachments.getShootingStarCooldownEnd(player)) return;

        boolean purple = isEquipped(player, ModItems.PURPLE_SHOOTING_STAR_CHIP.get());
        boolean golden = isEquipped(player, ModItems.GOLDEN_SHOOTING_STAR_CHIP.get());
        if (!purple && !golden) return;

        LivingEntity target = findPassingTarget(player);
        if (target == null) return;

        ModAttachments.setShootingStarCooldownEnd(player, now + COOLDOWN_TICKS);
        launchVolley(player, target, purple, golden, now);
    }

    private static boolean isEquipped(ServerPlayer player, Item item) {
        // ⚠️ 平台差异：1.20.1 的 CuriosApi.getCuriosInventory 返回 LazyOptional，
        //    本仓统一经库 shim CuriosCompat（返回 Optional）访问，写法与 1.21.1 侧一致。
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isEmpty()) return false;
        return curios.get().findFirstCurio(s -> s.is(item)).isPresent();
    }

    /** Returns the nearest hostile target within the passing radius. */
    private static LivingEntity findPassingTarget(ServerPlayer player) {
        LivingEntity best = null;
        double bestDistSqr = Double.MAX_VALUE;
        for (LivingEntity candidate : RadiusTargets.find(player.level(), LivingEntity.class, player.position(), RADIUS,
                e -> e != player && e.isAlive() && isStarTarget(player, e))) {
            double distSqr = player.distanceToSqr(candidate);
            if (distSqr < bestDistSqr) {
                bestDistSqr = distSqr;
                best = candidate;
            }
        }
        return best;
    }

    /**
     * 飞星的「敌对目标」档位 = 全局唯一入口 {@link HostileTargets#isHostile(net.minecraft.world.entity.Entity, net.minecraft.world.entity.Entity)}
     * **再减去「未被激怒的中立生物」**（用户 2026-09-24 裁决「飞星应当只对敌对目标生效」）。
     *
     * <p>⚠️ 这是对全局口径的**有意收窄**，不是漏用入口：全局口径自 2026-09-24 重写起把「中立生物」
     * **一律**计入（不再要求 {@code isAngry()}），那套宽口径是为**主动技能的释放目标判定**
     * （秘密侦探 / 枪匠）定的；而飞星是**被动自动触发**（路过即落星）—— 不该凭空砸到未激怒的
     * 狼 / 铁傀儡 / 北极熊 / 蜜蜂。故此处回到重写**之前**的判据（中立生物须已被激怒）。
     *
     * <p>三步顺序与库的旧实现保持一致：① 敌对生物一律计入（末影人 / 僵尸猪灵**同时**实现
     * {@link Enemy} 与 {@link NeutralMob}，若先判中立会把「平静的末影人」错杀）；
     * ② 中立生物看 {@link NeutralMob#isAngry()}；③ 其余（含消费方 seam 声明的试验假人、
     * 以及「曾攻击过观察者的非同队玩家」）**完全走入口**，不在玩法代码里自建判定。
     */
    private static boolean isStarTarget(ServerPlayer player, LivingEntity candidate) {
        if (candidate instanceof Enemy) return true;
        if (candidate instanceof NeutralMob neutral) return neutral.isAngry();
        return PartyRelations.isHostileTo(player, candidate);
    }


    /** 编排一次「齐射」：先紫色飞星，命中后间隔 0.5 秒再落金色；只装备一枚时直接落该枚。 */
    private static void launchVolley(ServerPlayer player, LivingEntity target, boolean purple, boolean golden, long now) {
        ServerLevel level = (ServerLevel) player.level();
        if (purple) {
            PENDING.add(new Pending(level, player, target, Kind.PURPLE, now));
            if (golden) {
                // 紫：t=0 开始 → t=10 命中；金：t=10+10=20 开始 → t=30 命中（各 0.5 秒落地、间隔 0.5 秒）
                PENDING.add(new Pending(level, player, target, Kind.GOLDEN, now + FALL_TICKS + VOLLEY_GAP_TICKS));
            }
        } else if (golden) {
            PENDING.add(new Pending(level, player, target, Kind.GOLDEN, now));
        }
    }

    // 飞星下落

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (PENDING.isEmpty()) return;
        process(event.getServer());
    }

    private static void process(MinecraftServer server) {
        if (server == null || PENDING.isEmpty()) return;
        List<Pending> due = new ArrayList<>();
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            due.add(it.next());
            it.remove();
        }
        for (Pending pending : due) {
            try {
                advance(pending);
            } catch (Exception ex) {
                LOGGER.warn("[Astral Dice] 飞星结算失败，已丢弃本次下落", ex);
            }
        }
    }

    private static void advance(Pending pending) {
        long now = pending.level.getGameTime();
        // 尚未到该束的开始时刻（齐射的第二发在等待）：保留在队列里
        if (now < pending.launchTick) {
            PENDING.add(pending);
            return;
        }
        if (!stillValid(pending)) return;   // 目标/施法者已失效 ⇒ 直接丢弃（不结算）

        if (now - pending.launchTick > MAX_AGE_TICKS) return;
        if (pending.cue == null) {
            pending.cue = pending.kind.effect.begin(pending.caster, pending.target, launchOrigin(pending.target));
        }
        if (++pending.elapsed >= FALL_TICKS) {
            impact(pending, impactPoint(pending.target));
        } else {
            PENDING.add(pending);
        }
    }

    private static boolean stillValid(Pending pending) {
        if (pending.target == null || pending.target.isRemoved() || !pending.target.isAlive()) return false;
        if (pending.target.level() != pending.level) return false;
        if (pending.caster == null || pending.caster.isRemoved() || !pending.caster.isAlive()) return false;
        return pending.caster.level() == pending.level;
    }

    private static void impact(Pending pending, Vec3 center) {
        pending.cue.impact(pending.target, center);

        float damage = pending.kind.baseDamage();
        if (pending.kind == Kind.GOLDEN && EliteTargets.isEliteOrBoss(pending.target)) {
            // 额外伤害 = 玩家**当前**星光层数（在本层星光入账之前读取）
            damage += StarLightManager.get(pending.caster);
        }
        if (damage > 0.0F) {
            DiceCombatEvents.beginAoe();
            try {
                pending.target.hurt(ModDamageTypes.skillDamage(pending.level, pending.caster), damage);
            } finally {
                DiceCombatEvents.endAoe();
            }
        }
        // 飞星落地给予星光，伤害单独按目标的受击规则结算。
        StarLightManager.add(pending.caster, 1);
    }
}
