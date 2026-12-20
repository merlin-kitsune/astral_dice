package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.combat.AttackFx;
import com.merlinkitsune.astral_dice.combat.BrickFlight;
import com.merlinkitsune.astral_dice.combat.OrbitalImpact;
import com.merlinkitsune.astral_dice.combat.SwordInStoneRainManager;
import com.merlinkitsune.astral_dice.combat.LivingPageClearance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/** Accessed on the client thread. Only immutable frames cross into the renderer. */
public final class AttackFxTimeline {
    private static final int LIMIT = 96;
    private static final LinkedHashMap<Integer, Active> ACTIVE = new LinkedHashMap<>();
    private static ClientLevel world;

    private AttackFxTimeline() {}

    // Misaki's clip plays at a fixed pitch, even when game ticks arrive late.
    private static long pauseStart;
    private static long paused;

    private static long audioClock() {
        long now = System.nanoTime();
        if (Minecraft.getInstance().isPaused()) {
            if (pauseStart == 0) pauseStart = now;
            return pauseStart - paused;
        }
        if (pauseStart != 0) {
            paused += now - pauseStart;
            pauseStart = 0;
        }
        return now - paused;
    }

    private record Active(AttackFx.Cue cue, long start, long soundStart) {
        float age(long tick, float partial, long nanos) {
            return cue.kind() == AttackFx.SAKURA ? (nanos - soundStart) / 50_000_000f : tick - start + partial;
        }
    }

    record Frame(AttackFx.Cue cue, Vec3 position, Vec3 offset, float age, float height, boolean detailed) {}

    private static void switchLevel(ClientLevel level) {
        if (world != level) {
            ACTIVE.clear();
            pauseStart = paused = 0;
            world = level;
        }
    }

    public static void accept(AttackFx.Cue cue) {
        switchLevel(Minecraft.getInstance().level);
        if (world == null) return;
        if (cue.kind() == AttackFx.PAGE && !cue.hit()) LivingPageClearance.begin(cue.id());
        ACTIVE.remove(cue.id());
        if (ACTIVE.size() >= LIMIT) ACTIVE.remove(ACTIVE.keySet().iterator().next());
        ACTIVE.put(cue.id(), new Active(cue, world.getGameTime(), audioClock()));
    }

    static void tick() {
        switchLevel(Minecraft.getInstance().level);
        if (ACTIVE.isEmpty()) return;
        long now = world.getGameTime();
        long nanos = audioClock();
        ACTIVE.values().removeIf(entry -> {
            float age = entry.age(now, 0, nanos);
            if (age < 0 || age >= entry.cue.duration()) return true;
            if (entry.cue.hit() || age < 2) return false;
            var target = world.getEntity(entry.cue.targetId());
            return target == null || !target.isAlive();
        });
    }

    static List<Frame> frames(ClientLevel level, Vec3 camera, float partial) {
        if (world != level || level == null || ACTIVE.isEmpty()) return null;
        long now = level.getGameTime();
        long nanos = audioClock();
        var frames = new ArrayList<Frame>(ACTIVE.size());
        for (Active entry : ACTIVE.values()) {
            var cue = entry.cue;
            float age = entry.age(now, partial, nanos);
            if (age < 0 || age >= cue.duration()) continue;
            Vec3 pos = cue.origin();
            float height = cue.height();
            boolean beam = cue.kind() == AttackFx.LASER || cue.kind() == AttackFx.CANNON;
            if (!cue.hit() || beam) {
                var entity = level.getEntity(cue.targetId());
                if (entity instanceof LivingEntity target && target.isAlive()) {
                    height = target.getBbHeight();
                    Vec3 feet = target.getPosition(partial);
                    if (cue.kind() == AttackFx.BOMB) feet = OrbitalImpact.surface(level, feet);
                    pos = cue.hit() ? feet : position(cue, feet, height, age);
                } else if (!cue.hit() || age > 4) {
                    continue;
                }
            }
            double distance = pos.distanceToSqr(camera);
            if (distance > 96 * 96) continue;
            if (cue.kind() == AttackFx.PAGE && distance < LivingPageClearance.RADIUS
                    * LivingPageClearance.RADIUS) continue;
            frames.add(new Frame(cue, pos, pos.subtract(camera), age, height, distance < 36 * 36 && ACTIVE.size() <= 16));
        }
        return frames.isEmpty() ? null : frames;
    }

    private static Vec3 position(AttackFx.Cue cue, Vec3 feet, float height, float age) {
        return switch (cue.kind()) {
            case PAGE -> LivingPageFx.position(cue, feet, height, age);
            case BRICK -> new Vec3(feet.x,
                    Math.max(feet.y + height + BrickFlight.HALF_HEIGHT, cue.origin().y - BrickFlight.distance(age)),
                    feet.z);
            case SWORD -> cue.origin().lerp(feet.add(0, height, 0),
                    Math.max(0, Math.min(1, (age - SwordInStoneRainManager.CHARGE_TICKS + 1) / SwordInStoneRainManager.FALL_TICKS)));
            // The first fall step and the launch cue share a server tick.
            case PURPLE_STAR, GOLDEN_STAR -> cue.origin().lerp(feet.add(0, height, 0),
                    Math.min(1, (age + 1) / cue.duration()));
            case BOMB -> cue.origin().lerp(feet, Math.min(1, (age + 1) / cue.duration()));
            default -> feet;
        };
    }
}
