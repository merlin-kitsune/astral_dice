package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 在对怪激光、对怪板砖、轨道炮和定向爆破的命中时刻结算效果牌魔法伤害。
 * 起手和命中各通知一次客户端，伤害、有效目标和命中时刻由服务端决定。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class DamageCardFxScheduler {

    public enum Kind {
        LASER(AttackFx.LASER), BRICK(AttackFx.BRICK), ORBITAL(AttackFx.CANNON), BLAST(AttackFx.BLAST);

        private final AttackFx effect;

        Kind(AttackFx effect) { this.effect = effect; }
    }

    public static final int LASER_DAMAGE = 4;
    public static final int BRICK_DAMAGE = 6;
    public static final int ORBITAL_DAMAGE = 8;
    public static final int BLAST_DAMAGE = 5;

    /** 激光 / 轨道炮 / 爆破的起手延迟（tick）= 0.5 秒。 */
    public static final int DELAY_TICKS = 10;
    /** 光束持续（tick）= 1 秒。 */
    public static final int BEAM_TICKS = 20;
    public static final double BLAST_RADIUS = 6.0D;
    private static final long MAX_AGE_TICKS = 400L;

    private static final Logger LOGGER = LoggerFactory.getLogger(DamageCardFxScheduler.class);

    private static final List<Pending> PENDING = new ArrayList<>();

    private static final class Pending {
        private final Kind kind;
        private final ServerLevel level;
        private final LivingEntity caster;
        private final LivingEntity target;
        private final DamageSource damageSource;
        private final int castBonus;
        private final long startTick;
        private final AttackFx.Cue cue;
        private double brickY;
        private int elapsed;

        private Pending(Kind kind, ServerLevel level, LivingEntity caster, LivingEntity target, ItemStack card) {
            this.kind = kind;
            this.level = level;
            this.caster = caster;
            this.target = target;
            this.damageSource = ModDamageTypes.cardSpell(level, caster, card, target);
            // Card-use rewards can change before impact. Keep hit-time modifiers separate.
            this.castBonus = SpellDamageRegistry.effectCardDamageBonus(caster, damageSource);
            this.startTick = level.getGameTime();
            Vec3 origin = target.position();
            if (kind == Kind.BRICK) {
                brickY = target.getBoundingBox().maxY + BrickFlight.DROP;
                origin = new Vec3(origin.x, brickY, origin.z);
            }
            cue = kind.effect.begin(caster, target, origin);
        }
    }

    private DamageCardFxScheduler() {
    }

    /**
     * 释放一张伤害效果牌：起手音效 + 登记本次 FX（伤害在命中时点才落地）。
     *
     * @param kind   牌种
     * @param level  施放维度（服务端）
     * @param caster 施放者
     * @param target 选中的目标
     * @return 是否成功登记
     */
    public static boolean launch(Kind kind, ServerLevel level, ServerPlayer caster, LivingEntity target, ItemStack card) {
        return launch(kind, level, (LivingEntity) caster, target, card);
    }

    public static boolean launch(Kind kind, ServerLevel level, LivingEntity caster, LivingEntity target, ItemStack card) {
        if (kind == null || level == null || caster == null || target == null) return false;
        if (!target.isAlive() || target.level() != level) return false;

        // 释放音效（四张牌共用；取自 sound/effect_card_use1.wav）
        SoundPlayback.playAt(level, caster.getX(), caster.getY(), caster.getZ(),
                ModSounds.DAMAGE_EFFECT_CARD_CAST.get());

        PENDING.add(new Pending(kind, level, caster, target, card));
        return true;
    }

    public static int pendingCount(ServerLevel level) {
        if (level == null) return 0;
        int count = 0;
        for (Pending p : PENDING) {
            if (p.level == level) count++;
        }
        return count;
    }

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
        for (Pending p : due) {
            try {
                advance(p);
            } catch (Exception ex) {
                LOGGER.warn("[Astral Dice] 伤害效果牌 FX 结算失败，已丢弃本次", ex);
            }
        }
    }

    private static void advance(Pending p) {
        if (p.level.getGameTime() - p.startTick > MAX_AGE_TICKS || !targetUsable(p)) return;
        if (p.kind == Kind.BRICK) {
            advanceBrick(p);
        } else if (p.elapsed++ < DELAY_TICKS) {
            PENDING.add(p);
        } else if (p.kind == Kind.BLAST) {
            resolveBlast(p);
        } else {
            resolveBeamHit(p);
        }
    }

    private static boolean targetUsable(Pending p) {
        return p.target != null && !p.target.isRemoved() && p.target.isAlive() && p.target.level() == p.level
                && (p.caster instanceof ServerPlayer
                || com.merlinkitsune.astral_dice.apiimpl.ActorTargets.delayedHit(p.caster, p.target));
    }

    private static void resolveBeamHit(Pending p) {
        Vec3 center = p.target.getBoundingBox().getCenter();
        boolean orbital = p.kind == Kind.ORBITAL;
        p.cue.impact(p.target, p.target.position());
        SoundPlayback.playAt(p.level, center.x, center.y, center.z,
                orbital ? ModSounds.ORBITAL_STRIKE_HIT.get() : ModSounds.MONSTER_LASER_HIT.get());
        applySpellDamage(p, orbital ? ORBITAL_DAMAGE : LASER_DAMAGE);
    }

    private static void resolveBlast(Pending p) {
        Vec3 center = p.target.getBoundingBox().getCenter();
        p.cue.impact(p.target, p.target.position());
        SoundPlayback.playAt(p.level, center.x, center.y, center.z, ModSounds.DIRECTIONAL_BLAST_HIT.get());

        int damage = BLAST_DAMAGE + p.castBonus;
        DiceCombatEvents.runAsCardSplashResolution(() -> {
            applySpellDamageAmount(p, damage);
            // ② 范围内其他可命中目标，排除中立玩家及其注册随从
            //    e != caster / e != target 显式排除（与改造前的口径逐字一致）
            List<LivingEntity> nearby = RadiusTargets.find(
                    p.level, LivingEntity.class, p.target.position(), BLAST_RADIUS,
                    e -> e != p.target && DiceCombatEvents.isSplashTarget(e, p.caster, null));
            if (nearby.isEmpty()) return;
            DamageSource source = p.damageSource;
            DiceCombatEvents.beginAoe();
            try {
                for (LivingEntity e : nearby) {
                    // 同一次爆破的每个波及目标只结算一次。
                    if (!DiceCombatEvents.markCardSplashHit(e)) continue;
                    DamageNumberAggregator.tag(e, source, DamageNumberAggregator.Group.SPELL);
                    e.hurt(source, (float) damage);
                }
            } finally {
                DiceCombatEvents.endAoe();
            }
        });
    }

    private static void advanceBrick(Pending p) {
        double headY = p.target.getBoundingBox().maxY;
        double restY = headY + BrickFlight.HALF_HEIGHT;
        // 保留原先贴住头顶的一帧。悬停期间即使目标向上移动，也不提前结算。
        if (p.elapsed < BrickFlight.HOVER || p.brickY > restY) {
            if (p.elapsed >= BrickFlight.HOVER) {
                p.brickY = Math.max(restY, p.brickY - BrickFlight.step(p.elapsed));
            }
            p.elapsed++;
            PENDING.add(p);
            return;
        }
        Vec3 head = new Vec3(p.target.getX(), headY, p.target.getZ());
        p.cue.impact(p.target, head);
        p.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BRICKS.defaultBlockState()),
                head.x, head.y + .18D, head.z, 9, .28D, .14D, .28D, .10D);
        SoundPlayback.playAt(p.level, head.x, head.y, head.z, ModSounds.MONSTER_BRICK_HIT.get());
        applySpellDamage(p, BRICK_DAMAGE);
    }

    private static void applySpellDamage(Pending pending, int base) {
        applySpellDamageAmount(pending, base + pending.castBonus);
    }

    private static void applySpellDamageAmount(Pending pending, int amount) {
        if (!targetUsable(pending)) return;
        LivingEntity target = pending.target;
        DamageSource source = pending.damageSource;
        DiceCombatEvents.beginAoe();
        try {
            DamageNumberAggregator.tag(target, source, DamageNumberAggregator.Group.SPELL);
            target.hurt(source, (float) Math.max(1, amount));
        } finally {
            DiceCombatEvents.endAoe();
        }
    }
}
