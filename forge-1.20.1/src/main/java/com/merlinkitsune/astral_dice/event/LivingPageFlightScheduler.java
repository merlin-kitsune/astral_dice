package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.CardGoals;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.AttackFx;
import com.merlinkitsune.astral_dice.combat.LivingPageImpact;
import com.merlinkitsune.astral_dice.combat.SpellDamageRegistry;
import com.merlinkitsune.astral_dice.combat.LivingPageClearance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class LivingPageFlightScheduler {
    public static final double SPEED_BLOCKS_PER_TICK = 2.4D;

    private static final double SNAP_DISTANCE = 0.4D;

    private static final long MAX_AGE_TICKS = 400L;

    private static final double LAUNCH_FORWARD_OFFSET = 1.0D;

    public static final double EYE_CLEAR_RADIUS = LivingPageClearance.RADIUS;

    private static final Logger LOGGER = LoggerFactory.getLogger(LivingPageFlightScheduler.class);

    private static final List<Pending> PENDING = new ArrayList<>();

    private static final class Pending {
        private final ServerLevel level;
        private final Attempt page;
        private final LivingEntity caster;
        private final LivingEntity target;
        private final DamageSource damageSource;
        private final int castDamage;
        private final long startTick;

        private final AttackFx.Cue cue;
        private final int flightTicks;
        private Vec3 pos;
        private int elapsed;

        private Pending(ServerLevel level, LivingEntity caster, LivingEntity target, Vec3 pos, int flightTicks, ItemStack card) {
            this.level = level;
            this.page = caster instanceof ServerPlayer player ? CardGoals.page(player) : null;
            this.caster = caster;
            this.target = target;
            this.damageSource = ModDamageTypes.cardSpell(level, caster, card, target);
            this.castDamage = SpellDamageRegistry.livingPageImpactDamage(caster, damageSource);
            this.pos = pos;
            this.flightTicks = flightTicks;
            this.cue = AttackFx.launchPage(caster, target, pos, flightTicks);
            this.startTick = level.getGameTime();
        }
    }

    private LivingPageFlightScheduler() {
    }

    public static boolean launch(ServerLevel level, ServerPlayer caster, LivingEntity target, ItemStack card) {
        return launch(level, (LivingEntity) caster, target, card);
    }

    public static boolean launch(ServerLevel level, LivingEntity caster, LivingEntity target, ItemStack card) {
        if (level == null || caster == null || target == null) return false;
        Vec3 start = launchOrigin(caster, target);
        double distance = start.distanceTo(target.getBoundingBox().getCenter());
        int flightTicks = (int) Math.max(1L, (long) Math.ceil(distance / SPEED_BLOCKS_PER_TICK));
        PENDING.add(new Pending(level, caster, target, start, flightTicks, card));
        return true;
    }

    private static Vec3 launchOrigin(LivingEntity caster, LivingEntity target) {
        Vec3 eye = caster.getEyePosition();
        Vec3 delta = target.getBoundingBox().getCenter().subtract(eye);
        double distance = delta.length();
        if (distance <= 1.0E-4D) return eye;
        double offset = Math.min(LAUNCH_FORWARD_OFFSET, distance * 0.5D);
        return eye.add(delta.scale(offset / distance));
    }

    public static int pendingCount(ServerLevel level) {
        if (level == null) return 0;
        int count = 0;
        for (Pending p : PENDING) {
            if (p.level == level) count++;
        }
        return count;
    }

    public static long pendingRemainingTicks(ServerLevel level) {
        if (level == null) return -1L;
        long best = Long.MAX_VALUE;
        for (Pending p : PENDING) {
            if (p.level != level) continue;
            best = Math.min(best, Math.max(0L, (long) p.flightTicks - p.elapsed));
        }
        return best == Long.MAX_VALUE ? -1L : best;
    }

    public static double lastFlightMinEyeDistance() {
        return LivingPageClearance.lastDistance();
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
                LOGGER.warn("[Astral Dice] 活体书页飞行结算失败,已丢弃本次飞行", ex);
            }
        }
    }

    private static void advance(Pending p) {
        if (!stillValid(p)) return;
        if (p.level.getGameTime() - p.startTick > MAX_AGE_TICKS) return;
        Vec3 dest = p.target.getBoundingBox().getCenter();
        Vec3 delta = dest.subtract(p.pos);
        double remaining = delta.length();
        double step = Math.min(SPEED_BLOCKS_PER_TICK, remaining);
        if (remaining > 1.0E-4D) {
            p.pos = p.pos.add(delta.normalize().scale(step));
        }
        p.elapsed++;

        if (p.pos.distanceToSqr(dest) <= SNAP_DISTANCE * SNAP_DISTANCE || p.elapsed >= p.flightTicks) {
            p.pos = dest;
            impact(p, dest);
            return;
        }
        PENDING.add(p);
    }

    private static boolean stillValid(Pending p) {
        if (p.target == null || p.target.isRemoved() || !p.target.isAlive()) return false;
        if (p.target.level() != p.level) return false;
        if (p.caster == null || p.caster.isRemoved() || !p.caster.isAlive()) return false;
        return p.caster.level() == p.level && (p.caster instanceof ServerPlayer
                || com.merlinkitsune.astral_dice.apiimpl.ActorTargets.delayedHit(p.caster, p.target));
    }

    private static void impact(Pending p, Vec3 center) {
        p.cue.impact(p.target, center);
        LivingPageImpact.resolve(p.level, p.caster, p.target, p.damageSource, p.page, p.castDamage);
    }
}
