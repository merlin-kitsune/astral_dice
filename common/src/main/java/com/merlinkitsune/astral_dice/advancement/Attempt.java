package com.merlinkitsune.astral_dice.advancement;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** Short-lived evidence is bound to one life. Entries never hold entities, worlds or item stacks. */
public final class Attempt {
    private static final Map<ServerPlayer, Map<String, Attempt>> RUNS = new WeakHashMap<>();
    public final Set<UUID> targets = new HashSet<>();
    public UUID source, partner, target;
    public int count, face;
    public long start, until = Long.MAX_VALUE;
    public boolean ready;
    public String card;

    private Attempt(long now) {
        start = now;
    }

    public static void reset(ServerPlayer player) {
        RUNS.remove(player);
    }

    public static Attempt begin(Entity p, String key) {
        Attempt attempt = new Attempt(p.level().getGameTime());
        if (p instanceof ServerPlayer s) RUNS.computeIfAbsent(s, unused -> new HashMap<>()).put(key, attempt);
        return attempt;
    }

    public static Attempt find(Entity p, String key) {
        if (!(p instanceof ServerPlayer s)) return null;
        Map<String, Attempt> map = RUNS.get(s);
        if (map == null) return null;
        Attempt a = map.get(key);
        if (a != null && p.level().getGameTime() >= a.until) {
            map.remove(key);
            return null;
        }
        return a;
    }

    public static Attempt current(Entity p, String key) {
        Attempt a = find(p, key);
        return a == null ? begin(p, key) : a;
    }

    public static Attempt take(Entity p, String key) {
        Attempt a = find(p, key);
        if (a != null) RUNS.get(p).remove(key);
        return a;
    }

    public Attempt forTicks(long ticks) {
        until = start + ticks;
        return this;
    }

    public boolean matches(Entity who) {
        return who != null && who.getUUID().equals(target);
    }
}
