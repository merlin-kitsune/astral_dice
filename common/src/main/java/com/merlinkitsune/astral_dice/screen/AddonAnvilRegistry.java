package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.starengine.api.astral.anvil.AnvilJeiEntry;
import com.merlinkitsune.starengine.api.astral.anvil.AnvilUpgradeHandler;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;

/**
 * Thread-safe registry for addon {@link AnvilUpgradeHandler} implementations.
 *
 * <p>Built-in sign and dice upgrades always take precedence in {@link AstralAnvilUpgrade}.
 */
public final class AddonAnvilRegistry {

    private static final Map<String, AnvilUpgradeHandler> HANDLERS = new LinkedHashMap<>();
    private static volatile Map<String, AnvilUpgradeHandler> snapshot = Map.of();
    private static volatile boolean frozen;

    private AddonAnvilRegistry() {
    }

    /** Registers a custom Astral Anvil upgrade handler under a unique non-blank ID before freeze. */
    public static synchronized void register(String id, AnvilUpgradeHandler handler) {
        if (frozen) {
            throw new IllegalStateException("[Astral Dice] AddonAnvilRegistry is frozen: " + id);
        }
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("[Astral Dice] Addon anvil upgrade id must not be blank");
        }
        Objects.requireNonNull(handler, "handler");
        String key = id.trim();
        if (HANDLERS.containsKey(key)) {
            throw new IllegalStateException("[Astral Dice] Duplicate addon anvil upgrade id: " + key);
        }
        HANDLERS.put(key, handler);
        snapshot = Collections.unmodifiableMap(new LinkedHashMap<>(HANDLERS));
    }

    /** Returns an immutable, registration-ordered snapshot of registered handlers keyed by ID. */
    public static Map<String, AnvilUpgradeHandler> all() {
        return snapshot;
    }

    /** Returns {@code true} when at least one addon upgrade handler is registered. */
    public static boolean hasHandlers() {
        return !snapshot.isEmpty();
    }

    /** Returns the first registered handler matching {@code input}, or empty if none matches. */
    public static Optional<AnvilUpgradeHandler> findMatch(ItemStack input) {
        if (input == null || input.isEmpty()) {
            return Optional.empty();
        }
        for (AnvilUpgradeHandler handler : snapshot.values()) {
            if (handler.matchesInput(input)) {
                return Optional.of(handler);
            }
        }
        return Optional.empty();
    }

    /** Returns {@code true} when {@code stack} matches any material declared in addon JEI entries. */
    public static boolean isDeclaredMaterial(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        for (AnvilUpgradeHandler handler : snapshot.values()) {
            List<AnvilJeiEntry> entries = handler.jeiEntries();
            if (entries == null || entries.isEmpty()) {
                continue;
            }
            for (AnvilJeiEntry entry : entries) {
                if (entry == null) {
                    continue;
                }
                ItemStack first = entry.firstMaterial();
                if (!first.isEmpty() && first.is(stack.getItem())) {
                    return true;
                }
                ItemStack second = entry.secondMaterial();
                if (!second.isEmpty() && second.is(stack.getItem())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Freezes the registry against further registrations. */
    public static synchronized void freeze() {
        frozen = true;
    }

    /** Returns {@code true} after {@link #freeze()} has been called. */
    public static boolean isFrozen() {
        return frozen;
    }
}
