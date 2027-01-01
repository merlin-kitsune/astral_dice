package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 赐福结束时为每个敌对目标排下一把石中剑，按 {@link #MAX_STAGGER_TICKS} 错峰。
 * 剑尖抵达目标头顶时结算一次技能伤害，期间目标死亡或离开本维度则取消。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class SwordInStoneRainManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(SwordInStoneRainManager.class);

    /** 剑尖起点 = 目标碰撞箱上沿再往上这么多格。 */
    private static final double DROP_HEIGHT = 8.0D;

    /** 头顶蓄势 tick 数（给玩家看清「有东西要砸下来」的余量）。 */
    public static final int CHARGE_TICKS = 4;

    /** 下落 tick 数；8 格 / 3 tick ≈ 2.67 格/tick，快于活体书页飞行的 2.4 格/tick。 */
    public static final int FALL_TICKS = 3;
    private static final int MAX_AGE_TICKS = 100;
    private static final long MAX_STAGGER_TICKS = 10L;

    private static final List<Pending> PENDING = new ArrayList<>();

    private SwordInStoneRainManager() {
    }

    /**
     * 为 {@code radius} 格内所有敌对目标安排一次落剑。
     *
     * @param level  服务端世界
     * @param caster 触发赐福的玩家（伤害归属）
     * @param radius 目标筛选半径，通常传 {@code SwordInStoneLegendaryChipItem.RADIUS}
     * @param damage 每个目标命中后的技能伤害
     */
    public static void launch(ServerLevel level, Player caster, double radius, int damage) {
        if (level == null || level.isClientSide() || caster == null || damage <= 0) return;
        double safeRadius = Math.max(0.0D, radius);
        List<LivingEntity> targets = RadiusTargets.find(level, LivingEntity.class, caster.position(), safeRadius,
                entity -> entity != caster && entity.isAlive() && TeamTargets.isHostileTo(caster, entity));
        if (targets.isEmpty()) return;

        SwordRainSounds sounds = new SwordRainSounds();
        long now = level.getGameTime();
        for (int i = 0; i < targets.size(); i++) {
            // 超出错峰窗口后回绕（i=11 → +0），避免第 11 个起的目标全挤在同一 tick。
            long stagger = (long) i % (MAX_STAGGER_TICKS + 1L);
            PENDING.add(new Pending(level, caster, targets.get(i), damage, now + stagger, sounds));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (PENDING.isEmpty()) return;
        process(event.getServer());
    }

    private static void process(MinecraftServer server) {
        if (server == null || PENDING.isEmpty()) return;
        List<Pending> due = new ArrayList<>(PENDING);
        PENDING.clear();
        for (Pending pending : due) {
            if (pending.level.getServer() != server) continue;
            try {
                if (advance(pending)) PENDING.add(pending);
            } catch (Exception ex) {
                LOGGER.warn("[Astral Dice] 石中剑落击结算失败，已丢弃本次下落", ex);
            }
        }
    }

    /** @return {@code true} 表示本次下落仍在进行，需要放回队列。 */
    private static boolean advance(Pending pending) {
        long now = pending.level.getGameTime();
        if (now < pending.launchTick) return true;
        if (!stillValid(pending)) return false;
        if (now - pending.launchTick > MAX_AGE_TICKS) return false;

        if (pending.elapsed == 0) {
            pending.cue = AttackFx.SWORD.begin(pending.caster, pending.target, launchOrigin(pending.target));
        }
        // 与 AttackFxTimeline 的首个下落帧对齐，音源放在剑尖飞向的目标头顶。
        if (pending.elapsed == CHARGE_TICKS - 1) {
            pending.sounds.fall(pending.level, impactPoint(pending.target), now);
        }
        if (++pending.elapsed < CHARGE_TICKS + FALL_TICKS) return true;
        Vec3 center = impactPoint(pending.target);
        pending.sounds.impact(pending.level, center, now);
        impact(pending, center);
        return false;
    }

    private static boolean stillValid(Pending pending) {
        if (pending.target == null || pending.target.isRemoved() || !pending.target.isAlive()) return false;
        if (pending.level == null) return false;
        return pending.target.level() == pending.level;
    }

    private static Vec3 launchOrigin(LivingEntity target) {
        AABB box = target.getBoundingBox();
        return new Vec3((box.minX + box.maxX) * 0.5D, box.maxY + DROP_HEIGHT, (box.minZ + box.maxZ) * 0.5D);
    }

    private static Vec3 impactPoint(LivingEntity target) {
        AABB box = target.getBoundingBox();
        return new Vec3((box.minX + box.maxX) * 0.5D, box.maxY, (box.minZ + box.maxZ) * 0.5D);
    }

    private static void impact(Pending pending, Vec3 center) {
        pending.cue.impact(pending.target, center);
        DamageSource source = ModDamageTypes.skillDamage(pending.level, pending.caster);
        DiceCombatEvents.beginAoe();
        try {
            pending.target.hurt(source, pending.damage);
        } finally {
            DiceCombatEvents.endAoe();
        }
    }

    private static final class Pending {
        private final ServerLevel level;
        private final Player caster;
        private final LivingEntity target;
        private final int damage;
        private final long launchTick;
        private final SwordRainSounds sounds;
        private int elapsed;
        private AttackFx.Cue cue;

        private Pending(ServerLevel level, Player caster, LivingEntity target, int damage, long launchTick,
                        SwordRainSounds sounds) {
            this.level = level;
            this.caster = caster;
            this.target = target;
            this.damage = damage;
            this.launchTick = launchTick;
            this.sounds = sounds;
        }
    }
}
