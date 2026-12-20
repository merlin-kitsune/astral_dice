package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.ElectricShockDamage.Result;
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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Queues chip lightning until vanilla's damage immunity window has passed. */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class RailgunStrikeScheduler {
    public enum StrikeKind {
        GLOVE, RAILGUN
    }

    @FunctionalInterface
    public interface StrikeAction {
        Result run(ServerLevel level, Vec3 center, ServerPlayer cause, Set<LivingEntity> attemptedVictims);
    }

    private record Pending(LivingEntity target, Vec3 fallbackCenter, long fireAt, StrikeAction action) {
    }

    private static final class PlayerStrikes {
        private final ServerLevel level;
        private final Map<LivingEntity, Pending> railgun = new LinkedHashMap<>();
        private final Set<LivingEntity> attemptedRailgunVictims = new HashSet<>();
        private Pending glove;
        private long gloveNotBefore;
        private long railgunNotBefore;

        private PlayerStrikes(ServerLevel level) {
            this.level = level;
        }

        private Pending next() {
            Pending railgunStrike = railgun.isEmpty() ? null : railgun.values().iterator().next();
            if (glove != null && (railgunStrike == null || readyAt(glove) <= readyAt(railgunStrike))) return glove;
            return railgunStrike;
        }

        private long readyAt(Pending pending) {
            return Math.max(pending.fireAt(), pending == glove ? gloveNotBefore : railgunNotBefore);
        }

        private boolean canStrike(ServerPlayer cause) {
            return cause.level() == level && cause.isAlive() && !cause.isRemoved();
        }

        private void process(ServerPlayer cause, long now) {
            while (canStrike(cause)) {
                Pending pending = next();
                if (pending == null || readyAt(pending) > now) return;

                boolean gloveStrike = pending == glove;
                if (gloveStrike) glove = null;
                else railgun.remove(pending.target());

                Result result = strike(cause, pending, gloveStrike);
                if (result.usesHurtWindow()) {
                    if (gloveStrike) railgunNotBefore = now + STRIKE_INTERVAL_TICKS;
                    else gloveNotBefore = now + STRIKE_INTERVAL_TICKS;
                }
                if (!gloveStrike && result.landed()) railgun.clear();
                if (railgun.isEmpty()) attemptedRailgunVictims.clear();
            }
        }

        private Result strike(ServerPlayer cause, Pending pending, boolean gloveStrike) {
            LivingEntity target = pending.target();
            Vec3 center = target.isAlive() && target.level() == level ? target.position() : pending.fallbackCenter();
            try {
                return pending.action().run(level, center, cause, gloveStrike ? new HashSet<>() : attemptedRailgunVictims);
            } catch (Exception ex) {
                LOGGER.warn("[Astral Dice] 延迟雷击结算失败", ex);
                return Result.MISSED;
            }
        }
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(RailgunStrikeScheduler.class);
    private static final int STRIKE_INTERVAL_TICKS = 20;
    private static final Map<ServerPlayer, PlayerStrikes> PENDING = new LinkedHashMap<>();

    private RailgunStrikeScheduler() {
    }

    public static boolean schedule(ServerLevel level, LivingEntity target, ServerPlayer cause,
                                   StrikeKind kind, StrikeAction action) {
        PlayerStrikes strikes = PENDING.compute(cause, (player, existing) ->
                existing != null && existing.level == level ? existing : new PlayerStrikes(level));
        if (kind == StrikeKind.GLOVE && strikes.glove != null) return false;
        Pending pending = new Pending(target, target.position(), level.getGameTime() + STRIKE_INTERVAL_TICKS, action);
        if (kind == StrikeKind.RAILGUN) return strikes.railgun.putIfAbsent(target, pending) == null;
        strikes.glove = pending;
        return true;
    }

    /** Earliest remaining lightning delay in this level, or -1 when nothing is queued. */
    public static long pendingRemainingTicks(ServerLevel level) {
        if (level == null) return -1L;
        long best = Long.MAX_VALUE;
        long now = level.getGameTime();
        for (PlayerStrikes strikes : PENDING.values()) {
            if (strikes.level != level) continue;
            Pending pending = strikes.next();
            if (pending != null) best = Math.min(best, strikes.readyAt(pending) - now);
        }
        return best == Long.MAX_VALUE ? -1L : best;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) process(event.getServer());
    }

    private static void process(MinecraftServer server) {
        if (PENDING.isEmpty()) return;
        // Damage callbacks may queue new work while the following strikes are settling.
        for (var entry : new ArrayList<>(PENDING.entrySet())) {
            ServerPlayer cause = entry.getKey();
            PlayerStrikes strikes = entry.getValue();
            if (strikes.level.getServer() != server || !strikes.canStrike(cause)) {
                PENDING.remove(cause, strikes);
                continue;
            }
            long now = strikes.level.getGameTime();
            strikes.process(cause, now);
            if (strikes.next() == null && Math.max(strikes.gloveNotBefore, strikes.railgunNotBefore) <= now) {
                PENDING.remove(cause, strikes);
            }
        }
    }
}
