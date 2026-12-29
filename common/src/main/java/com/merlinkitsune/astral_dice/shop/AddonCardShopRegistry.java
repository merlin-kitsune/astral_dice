package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.starengine.api.astral.shop.AddonCardShopSpec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe registry for addon card offers added to the Astral Dice Card Shop.
 */
public final class AddonCardShopRegistry {

    private static final Map<String, AddonCardShopSpec> BY_ID = new LinkedHashMap<>();
    private static final AtomicInteger VERSION = new AtomicInteger();

    private static volatile List<AddonCardShopSpec> snapshot = List.of();
    private static volatile Map<String, AddonCardShopSpec> idSnapshot = Map.of();
    private static boolean frozen;

    private AddonCardShopRegistry() {
    }

    /** Registers an addon card shop offer before the registry is frozen. */
    public static synchronized void register(AddonCardShopSpec spec) {
        Objects.requireNonNull(spec, "spec");
        if (frozen) {
            throw new IllegalStateException("Addon card shop registry is frozen");
        }
        String id = spec.itemId();
        if (BY_ID.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate addon card shop offer: " + id);
        }
        BY_ID.put(id, spec);
        snapshot = List.copyOf(BY_ID.values());
        idSnapshot = Map.copyOf(BY_ID);
        VERSION.incrementAndGet();
    }

    /** Monotonic change counter used by platform catalogs to merge lazily without init-order coupling. */
    public static int version() {
        return VERSION.get();
    }

    /** Immutable snapshot of all registered addon card shop offers in registration order. */
    public static List<AddonCardShopSpec> all() {
        return snapshot;
    }

    /** Finds a registered addon card shop offer by namespaced item ID. */
    public static Optional<AddonCardShopSpec> findById(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(idSnapshot.get(itemId));
    }

    /** Freezes the registry against further registrations. */
    public static synchronized void freeze() {
        frozen = true;
    }

    public static synchronized boolean isFrozen() {
        return frozen;
    }
}
