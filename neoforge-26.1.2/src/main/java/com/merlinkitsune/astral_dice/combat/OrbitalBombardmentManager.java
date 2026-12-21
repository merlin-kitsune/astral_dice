package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.combat.EliteTargets;

import com.merlinkitsune.starengine.combat.PartyRelations;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.PrecisionStrikeEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 机械师的轨道轰炸。首发锁定主目标，后续按威胁权重选取附近敌人。
 * 每轮独立追踪目标并按脚下地面确定落点。单次和本轮总上限只限基础伤害。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class OrbitalBombardmentManager {

    /** 轰炸范围半径（格，以指定目标为中心）。 */
    public static final double RADIUS = 12.0D;

    /** 单次轰炸基础伤害。 */
    public static final float BASE_DAMAGE = 2.0F;

    /** 轰炸次数上限。 */
    public static final int MAX_STRIKES = 10;

    /**
     * 相邻两次轰炸的**发射**间隔（tick）＝ 0.5 秒。
     *
     * <p>原 1 秒「间隔太长」⇒ 缩短到 0.5 秒。计时口径为
     * **本轮开始下落 → 下一轮开始下落**（{@link Job#strikeStartAt} + 本值），
     * 而不是「落地 → 下一轮开始」，否则一轮周期会被下落耗时额外拉长。
     */
    public static final int STRIKE_INTERVAL_TICKS = 10;

    /** 每次落体从发射到命中的时长。 */
    public static final int FALL_TICKS = 8;

    /** 触发「精准打击」所需的最小消耗卡牌数。 */
    public static final int PRECISION_THRESHOLD = 6;

    /**
     * 每消耗 1 张战斗牌，该次轰炸额外加的伤害倍数（费用 × 该倍数）。
     *
     * <p>2026-09-27 用户平衡性调整：**2 → 1**（1 费 = 1 伤害）。
     * ⚠️ 旧注释误写为「触发精准打击时」—— 本加成与精准打击无关，一直是**按消耗的战斗牌费用**结算。
     */
    public static final int COST_DAMAGE_MULTIPLIER = 1;

    /**
     * **单次轰炸伤害上限**（2026-09-27 用户平衡性调整）。
     *
     * <p>本值只对**基础部分**封顶（{@link #BASE_DAMAGE} + 战斗牌费用总和 ×
     * {@link #COST_DAMAGE_MULTIPLIER}）；「精准打击」加伤**独立计算**、不占本额度
     * （2026-09-28 用户平衡性调整）。
     */
    public static final float MAX_SINGLE_STRIKE_DAMAGE = 80.0F;

    /**
     * **单轮（一次释放）总输出上限**（2026-09-27 用户平衡性调整）。
     *
     * <p>一次释放的全部轰炸**累计基础伤害**不超过本值；额度用尽后剩余轰炸不再产生**基础**
     * 伤害，但带「精准打击」的目标仍会照常收到该加伤（2026-09-28：精准加伤独立于本上限）。
     * 额度只按基础部分记账，见 {@link Job#dealtTotal}。
     * ⚠️ 与 {@code MAX_STRIKES(10) × MAX_SINGLE_STRIKE_DAMAGE(80) = 800} 同口径，两条上限自洽。
     */
    public static final float MAX_TOTAL_DAMAGE_PER_CAST = 800.0F;

    private static final double FALL_HEIGHT = 12.0D;

    /** 安全上界：单次下落最长存活（tick），超时丢弃（防目标瞬移导致永久滞留）。 */
    private static final long MAX_AGE_TICKS = 200L;

    private static final Logger LOGGER = LoggerFactory.getLogger(OrbitalBombardmentManager.class);

    /** 进行中的轰炸编排队列。 */
    private static final List<Job> JOBS = new ArrayList<>();

    private OrbitalBombardmentManager() {
    }

    /**
     * 编排一场完整的轨道轰炸。
     *
     * @param caster        施法玩家
     * @param primaryTarget 指定目标（首次轰炸必命中它）
     * @param totalStrikes  轰炸总次数（已按「每 2 张卡 +1 次」算好，上限 10）
     * @param perStrikeDamage 每次轰炸的伤害（= 基础 2 + 战斗牌费用总和 ×2）
     * @param precision      是否触发「精准打击」（消耗 ≥6 张卡）
     */
    public static void schedule(ServerPlayer caster, LivingEntity primaryTarget,
                                int totalStrikes, float perStrikeDamage, boolean precision) {
        schedule((LivingEntity) caster, primaryTarget, totalStrikes, perStrikeDamage, precision);
    }

    public static void schedule(LivingEntity caster, LivingEntity primaryTarget,
                                int totalStrikes, float perStrikeDamage, boolean precision) {
        if (caster == null || primaryTarget == null || !(caster.level() instanceof ServerLevel serverLevel)) return;
        if (primaryTarget.isRemoved() || !primaryTarget.isAlive()) return;
        if (totalStrikes <= 0) return;
        JOBS.add(new Job(serverLevel, caster, primaryTarget,
                totalStrikes, perStrikeDamage, precision));
    }

    // 每 tick 调度

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (JOBS.isEmpty()) return;
        process(event.getServer());
    }

    private static void process(MinecraftServer server) {
        if (server == null || JOBS.isEmpty()) return;
        List<Job> due = new ArrayList<>();
        Iterator<Job> it = JOBS.iterator();
        while (it.hasNext()) {
            due.add(it.next());
            it.remove();
        }
        for (Job job : due) {
            try {
                advance(job);
            } catch (Exception ex) {
                LOGGER.warn("[Astral Dice] 轨道轰炸结算失败，已丢弃本场轰炸", ex);
            }
        }
    }

    private static void advance(Job job) {
        if (!CurioSlotUtil.hasDiceEquipped(job.caster)) return;
        long now = job.level.getGameTime();
        // 施法者失效 ⇒ 丢弃整场轰炸
        if (job.caster == null || job.caster.isRemoved() || !job.caster.isAlive()) return;
        if (job.caster.level() != job.level) return;

        // 已完成全部轰炸 ⇒ 结束
        if (job.completed >= job.totalStrikes) return;

        if (job.falling == null) {
            // 尚未到下一轮的开始时刻（间隔 0.5 秒）
            if (now < job.nextStrikeAt) {
                JOBS.add(job);
                return;
            }
            // 选择本轮目标（首轮必命中指定目标，之后随机）
            LivingEntity target = job.completed == 0 ? job.primary : pickTarget(job);
            if (target == null || !target.isAlive() || target.isRemoved()) {
                // 范围内无存活目标 ⇒ 丢弃剩余轰炸次数
                return;
            }
            job.strikeStartAt = now;
            job.falling = new FallState(target,
                    AttackFx.BOMB.begin(job.caster, target, launchOrigin(target)));
        }

        FallState fall = job.falling;
        // 下落目标失效 ⇒ 丢弃本轮（不再结算），进入下一轮
        if (!stillValid(fall.target, job.level)) {
            job.falling = null;
            job.completed++;
            job.nextStrikeAt = job.strikeStartAt + STRIKE_INTERVAL_TICKS;
            JOBS.add(job);
            return;
        }

        // 追踪目标实时位置，下落
        fall.elapsed++;
        if (fall.elapsed > MAX_AGE_TICKS) {
            job.falling = null;
            job.completed++;
            job.nextStrikeAt = job.strikeStartAt + STRIKE_INTERVAL_TICKS;
            JOBS.add(job);
            return;
        }

        if (fall.elapsed >= FALL_TICKS) {
            impact(job, fall.target, OrbitalImpact.surface(job.level, fall.target.position()));
            job.falling = null;
            job.completed++;
            job.nextStrikeAt = job.strikeStartAt + STRIKE_INTERVAL_TICKS;
        }
        JOBS.add(job);
    }

    // 目标选择（高威胁偏好加权随机）

    /**
     * 从指定目标周围 {@value #RADIUS} 格内选 1 个存活敌对目标，高威胁偏好加权（精英/Boss + 血量降序），
     * 但保留低概率命中低威胁。
     */
    private static LivingEntity pickTarget(Job job) {
        List<LivingEntity> candidates = RadiusTargets.find(job.level, LivingEntity.class, job.primary.position(),
                RADIUS, e -> e != job.caster && e.isAlive() && !e.isRemoved() && PartyRelations.isHostileTo(job.caster, e)
                        && (job.caster instanceof net.minecraft.world.entity.player.Player
                                || com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(job.caster, e)));
        if (candidates.isEmpty()) return null;

        // 高威胁偏好：精英/Boss 与高血量获得更高权重，但低威胁仍保留 1 的基准权重（低概率被选中）
        candidates.sort(Comparator.comparingDouble((LivingEntity e) -> e.getMaxHealth()).reversed());
        long totalWeight = 0L;
        long[] weights = new long[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            long w = 1L; // 基准权重，保证低威胁也有概率被选中
            LivingEntity e = candidates.get(i);
            if (EliteTargets.isEliteOrBoss(e)) w += 8L;
            w += (long) Math.max(0, e.getMaxHealth() / 10.0D); // 每 10 点血量 +1 权重
            weights[i] = w;
            totalWeight += w;
        }
        long roll = ThreadLocalRandom.current().nextLong(totalWeight);
        long acc = 0L;
        for (int i = 0; i < candidates.size(); i++) {
            acc += weights[i];
            if (roll < acc) return candidates.get(i);
        }
        return candidates.get(candidates.size() - 1);
    }

    // 落点与命中结算

    /** 落体起点 = 目标头顶正上方 {@value #FALL_HEIGHT} 格。 */
    private static Vec3 launchOrigin(LivingEntity target) {
        Vec3 feet = target.position();
        return new Vec3(feet.x, feet.y + target.getBbHeight() + FALL_HEIGHT, feet.z);
    }

    private static boolean stillValid(LivingEntity target, ServerLevel level) {
        return target != null && !target.isRemoved() && target.isAlive() && target.level() == level;
    }

    private static void impact(Job job, LivingEntity target, Vec3 center) {
        if (!(job.caster instanceof net.minecraft.world.entity.player.Player)
                && !com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(job.caster, target)) {
            return;
        }
        job.falling.cue.impact(target, center);
        SoundPlayback.playAt(job.level, center.x, center.y, center.z,
                ModSounds.MEGAS_BLAST.get());
        job.level.playSound(null, center.x, center.y, center.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4.0F,
                (1.0F + (job.level.getRandom().nextFloat() - job.level.getRandom().nextFloat()) * 0.2F) * 0.7F);

        // 伤害 = 基础部分（基础 2 + 战斗牌费用总和，受「单次 80 → 单轮剩余额度 800」两级封顶）
        //      + 「精准打击」加伤（**独立计算**：不占单次 80，也不占单轮 800）
        // （2026-09-27 用户平衡性调整：单次 ≤ MAX_SINGLE_STRIKE_DAMAGE、单轮累计 ≤ MAX_TOTAL_DAMAGE_PER_CAST；
        //   2026-09-28 用户平衡性调整：精准打击加伤不受上述两条上限约束 ⇒ 与基础部分分开累加、分开记账）
        float base = Math.min(job.perStrikeDamage, MAX_SINGLE_STRIKE_DAMAGE);
        base = Math.max(0.0F, Math.min(base, MAX_TOTAL_DAMAGE_PER_CAST - job.dealtTotal));
        // 可叠层的目标本击计入新层，成功受击后再写入。
        int stacks = PrecisionStrikeEffect.getStacks(target);
        MobEffectInstance precisionStack = job.precision ? PrecisionStrikeEffect.prepareStack(target, stacks) : null;
        float damage = base + stacks + (precisionStack != null ? 1 : 0);
        if (damage > 0.0F) {
            DamageSource source = ModDamageTypes.skillDamage(job.level, job.caster);
            DiceCombatEvents.beginAoe();
            try {
                // 全局伤害显示规定（AGENTS 第 386 条③）：技能伤害**必须**弹跳字，
                // 与「怪力侦探投掷」「活体书页」同口径（绿字 = DamageNumberAggregator.Group.SPELL；
                // 一实体一数字取最新值）。
                // ⚠️ 不能指望骰战路径代发：本伤害以 aoeDepth 包裹 ⇒ 骰战结算被早退，
                //    故在此**显式登记组别**，由 combat/DamageNumberAggregator 在 LivingDamageEvent.Post 上
                //    取「实际扣血量（伤害管线终值）」后统一发包（2026-09-27 用户报障「该技能伤害完全不显示伤害数字」）。
                DamageNumberAggregator.tag(target, source, DamageNumberAggregator.Group.SPELL);
                if (!target.hurtOrSimulate(source, damage)) return;
            } finally {
                DiceCombatEvents.endAoe();
            }
            // ⚠️ 额度**只按基础部分记账** ⇒ 精准打击的加伤不会把单轮 800 的额度提前吃光。
            //    副作用（有意）：基础额度用尽后，剩余轰炸仍会以「纯精准加伤」造成伤害（层数只有个位数，量级很小）。
            job.dealtTotal += base;
            if (precisionStack != null && target.isAlive()) {
                PrecisionStrikeEffect.applyPreparedStack(target, precisionStack);
                if (PrecisionStrikeEffect.getStacks(target) > stacks) {
                    if (target.getUUID().equals(job.lastTarget) && job.lastIncrease + 1 == job.completed)
                        Adv.award(job.caster, "h49");
                    job.lastIncrease = job.completed;
                    job.lastTarget = target.getUUID();
                }
            }
        }
    }

    // 内部类型

    private static final class Job {
        final ServerLevel level;
        final LivingEntity caster;
        final LivingEntity primary;
        final int totalStrikes;
        final float perStrikeDamage;
        final boolean precision;

        java.util.UUID lastTarget;
        int lastIncrease = -2;
        int completed = 0;
        /** 本轮已结算的累计伤害（受 {@link #MAX_TOTAL_DAMAGE_PER_CAST} 约束，见 {@code impact}）。 */
        float dealtTotal = 0.0F;
        long nextStrikeAt = 0L;
        /** 本轮开始下落的 tick（间隔按「发射 → 发射」计：{@code strikeStartAt + STRIKE_INTERVAL_TICKS}）。 */
        long strikeStartAt = 0L;
        FallState falling = null;

        Job(ServerLevel level, LivingEntity caster, LivingEntity primary,
            int totalStrikes, float perStrikeDamage, boolean precision) {
            this.level = level;
            this.caster = caster;
            this.primary = primary;
            this.totalStrikes = totalStrikes;
            this.perStrikeDamage = perStrikeDamage;
            this.precision = precision;
            this.nextStrikeAt = level.getGameTime();
        }
    }

    private static final class FallState {
        final LivingEntity target;
        final AttackFx.Cue cue;
        int elapsed;

        FallState(LivingEntity target, AttackFx.Cue cue) {
            this.target = target;
            this.cue = cue;
        }
    }
}
