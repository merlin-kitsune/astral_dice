package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.starengine.api.astral.CompanionResources.Quote;
import com.merlinkitsune.starengine.api.astral.CompanionResources.Source;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.*;

import static com.merlinkitsune.astral_dice.resource.ResourceConversion.STARLIGHT_PER_COIN;

/** Caller order is part of the quote. A partial last coin stays on the original holder. */
public final class StarlightExchange {
    private StarlightExchange() {}

    // A deadline returning to zero is not a cycle identifier. Bind quotes to one live shelf.
    private static final java.util.concurrent.atomic.AtomicLong CYCLES = new java.util.concurrent.atomic.AtomicLong();
    private static final Set<ServerPlayer> ACTIVE = java.util.concurrent.ConcurrentHashMap.newKeySet();

    static long nextCycle() { return CYCLES.incrementAndGet(); }

    static boolean settle(ServerPlayer owner, java.util.function.BooleanSupplier action) {
        if (!ActorAuthority.live(owner) || !ACTIVE.add(owner)) return false;
        try {
            return action.getAsBoolean();
        } finally {
            ACTIVE.remove(owner);
        }
    }

    static Optional<Quote> plan(Map<UUID, Integer> balances, long cycle) {
        long total = 0;
        for (int amount : balances.values()) {
            if (amount < 0) return Optional.empty();
            total += amount;
        }
        if (total < STARLIGHT_PER_COIN || total > Integer.MAX_VALUE) return Optional.empty();
        int coins = (int) total / STARLIGHT_PER_COIN;
        int remaining = coins * STARLIGHT_PER_COIN;
        List<Source> sources = new ArrayList<>();
        for (var entry : balances.entrySet()) {
            int debit = Math.min(remaining, entry.getValue());
            sources.add(new Source(entry.getKey(), entry.getValue(), debit));
            remaining -= debit;
        }
        return Optional.of(new Quote(sources, coins, cycle));
    }

    public static Optional<Quote> quote(ServerPlayer owner, List<? extends LivingEntity> selected) {
        if (!ActorAuthority.live(owner) || selected == null) return Optional.empty();
        if (!(owner.containerMenu instanceof CardShopMenu menu) || !menu.stillValid(owner)
                || ModAttachments.getShopTransferCooldownEnd(owner) > owner.level().getGameTime()) return Optional.empty();
        long cycle = menu.exchangeCycle();
        Map<UUID, Integer> balances = new LinkedHashMap<>();
        balances.put(owner.getUUID(), StarLightManager.get(owner));
        for (var actor : selected) {
            if (ActorAuthority.owner(actor) != owner || balances.putIfAbsent(actor.getUUID(), StarLightManager.get(actor)) != null)
                return Optional.empty();
        }
        return plan(balances, cycle);
    }

    /** Scan loaded levels (never force-loading chunks) for live owned companions holding Starlight. */
    public static List<LivingEntity> loadedCompanionsWithStarlight(ServerPlayer owner) {
        if (!ActorAuthority.live(owner)) return List.of();
        ServerLevel ownerLevel = (ServerLevel) owner.level();
        Map<UUID, LivingEntity> found = new LinkedHashMap<>();
        for (ServerLevel level : ownerLevel.getServer().getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof LivingEntity living && !(living instanceof Player)
                        && ActorAuthority.owner(living) == owner
                        && StarLightManager.get(living) > 0) {
                    found.putIfAbsent(living.getUUID(), living);
                }
            }
        }
        List<LivingEntity> ordered = new ArrayList<>(found.values());
        ordered.sort(Comparator
                .comparing((LivingEntity e) -> e.level() != ownerLevel)
                .thenComparingDouble(e -> e.level() == ownerLevel ? owner.distanceToSqr(e) : Double.MAX_VALUE)
                .thenComparing(LivingEntity::getUUID));
        return List.copyOf(ordered);
    }

    /** Returns {clampedTotalStarlight, clampedCompanionCount} suitable for DataSlot short sync. */
    public static int[] companionStarlightSummary(ServerPlayer owner) {
        long total = 0L;
        int count = 0;
        for (LivingEntity companion : loadedCompanionsWithStarlight(owner)) {
            total += StarLightManager.get(companion);
            count++;
        }
        return new int[]{
                (int) Math.min(Short.MAX_VALUE, Math.max(0L, total)),
                Math.min(Short.MAX_VALUE, count)
        };
    }

    /** Resolve an exact companion list without loading chunks; returns null if any entry is missing or changed owner. */
    public static List<LivingEntity> resolveLiveOwnedCompanions(ServerPlayer owner, List<UUID> companionIds) {
        if (!ActorAuthority.live(owner) || companionIds == null) return null;
        var server = ((ServerLevel) owner.level()).getServer();
        List<LivingEntity> resolved = new ArrayList<>(companionIds.size());
        Set<UUID> seen = new HashSet<>();
        for (UUID id : companionIds) {
            if (id == null || !seen.add(id)) return null;
            LivingEntity match = null;
            for (ServerLevel level : server.getAllLevels()) {
                Entity entity = level.getEntity(id);
                if (entity instanceof LivingEntity living && !(living instanceof Player)
                        && ActorAuthority.owner(living) == owner) {
                    match = living;
                    break;
                }
            }
            if (match == null) return null;
            resolved.add(match);
        }
        return List.copyOf(resolved);
    }

    static int redeem(ServerPlayer owner, List<? extends LivingEntity> selected, Quote expected) {
        if (selected == null || expected == null) return 0;
        List<LivingEntity> actors = new ArrayList<>(selected);
        if (!expected.equals(quote(owner, actors).orElse(null))) return 0;
        if (actors.isEmpty()) return ResourceConversion.starlightToStarCoins(owner, -1);
        actors.add(0, owner);
        int[] refills = new int[actors.size()];
        try {
            for (int i = 0; i < actors.size(); i++) {
                if (expected.sources().get(i).debit() > 0)
                    refills[i] = StarLightManager.exchangeRefill(actors.get(i));
            }
        } catch (RuntimeException failure) {
            org.slf4j.LoggerFactory.getLogger(StarlightExchange.class).error("Cannot verify starlight accessories", failure);
            return 0;
        }
        // An addon callback may have changed the menu, ownership or a balance during preflight.
        if (!expected.equals(quote(owner, actors.subList(1, actors.size())).orElse(null))) return 0;
        // No more accessory callbacks until all sources have been debited and paid.
        for (int i = 0; i < actors.size(); i++) {
            int debit = expected.sources().get(i).debit();
            if (debit == 0) continue;
            if (StarLightManager.spend(actors.get(i), debit) != debit) {
                for (int j = 0; j <= i; j++) StarLightManager.set(actors.get(j), expected.sources().get(j).balance());
                return 0;
            }
        }
        for (int i = 0; i < actors.size(); i++) {
            if (refills[i] > 0) {
                var actor = actors.get(i);
                StarLightManager.set(actor, StarLightManager.get(actor) + refills[i]);
            }
        }
        ResourceConversion.giveStarCoins(owner, expected.coins());
        return expected.coins();
    }
}
