package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.starengine.api.astral.chip.AddonChipSpec;
import com.merlinkitsune.starengine.api.astral.chip.ChipEquipScope;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe registry for addon chips registered via StarEngine's {@link AddonChipSpec}.
 *
 * <p>Uses namespaced string IDs ({@code "ns:path"}) and lazy {@link Item} suppliers so shared
 * sources stay compatible across Forge 1.20.1, NeoForge 1.21.1 and NeoForge 26.1.2.
 */
public final class AddonChipRegistry {

    private static final String DEFAULT_NAMESPACE_PREFIX = "astral_dice:";
    private static final Map<String, AddonChipSpec> BY_ID = new LinkedHashMap<>();
    private static final AtomicInteger VERSION = new AtomicInteger();

    private static volatile List<AddonChipSpec> snapshot = List.of();
    private static volatile Map<String, AddonChipSpec> idSnapshot = Map.of();
    private static volatile Map<Item, AddonChipSpec> frozenItemIndex;
    private static boolean frozen;

    private AddonChipRegistry() {
    }

    /** Registers an addon chip specification before the registry is frozen. */
    public static synchronized void register(AddonChipSpec spec) {
        Objects.requireNonNull(spec, "spec");
        if (frozen) {
            throw new IllegalStateException("Addon chip registry is frozen");
        }
        String id = spec.itemId();
        if (BY_ID.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate addon chip: " + id);
        }
        BY_ID.put(id, spec);
        snapshot = List.copyOf(BY_ID.values());
        idSnapshot = Map.copyOf(BY_ID);
        frozenItemIndex = null;
        VERSION.incrementAndGet();
    }

    /** Monotonic change counter used by platform catalogs to merge lazily without init-order coupling. */
    public static int version() {
        return VERSION.get();
    }

    /** Immutable snapshot of all registered addon chips in registration order. */
    public static List<AddonChipSpec> all() {
        return snapshot;
    }

    /** Finds a registered addon chip by namespaced ID (or legacy bare ID under {@code astral_dice:}). */
    public static Optional<AddonChipSpec> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        Map<String, AddonChipSpec> map = idSnapshot;
        AddonChipSpec direct = map.get(id);
        if (direct != null) {
            return Optional.of(direct);
        }
        if (id.indexOf(':') < 0) {
            return Optional.ofNullable(map.get(DEFAULT_NAMESPACE_PREFIX + id));
        }
        return Optional.empty();
    }

    /** Finds a registered addon chip matching the given item (resolving lazy suppliers safely). */
    public static Optional<AddonChipSpec> find(Item item) {
        if (item == null || item == Items.AIR) {
            return Optional.empty();
        }
        List<AddonChipSpec> list = snapshot;
        if (list.isEmpty()) {
            return Optional.empty();
        }
        if (frozen) {
            Map<Item, AddonChipSpec> index = frozenItemIndex;
            if (index == null) {
                index = buildItemIndex(list);
                frozenItemIndex = index;
            }
            return Optional.ofNullable(index.get(item));
        }
        for (AddonChipSpec spec : list) {
            Item candidate = spec.item().get();
            if (candidate != null && candidate != Items.AIR && candidate == item) {
                return Optional.of(spec);
            }
        }
        return Optional.empty();
    }

    /** Finds a registered addon chip matching the given item stack. */
    public static Optional<AddonChipSpec> find(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return find(stack.getItem());
    }

    /** Returns the equip scope for {@code stack}, defaulting to {@link ChipEquipScope#BOTH}. */
    public static ChipEquipScope equipScope(ItemStack stack) {
        return find(stack).map(AddonChipSpec::equipScope).orElse(ChipEquipScope.BOTH);
    }

    /**
     * Checks whether {@code holder} may equip {@code stack} under its registered {@link AddonChipSpec}.
     *
     * <p>Unregistered (built-in) items return {@code true}. Companion holders are identified via
     * {@link PartyRelations#companionOwner(LivingEntity)} or {@code !(holder instanceof Player)}.
     */
    public static boolean canEquip(LivingEntity holder, ItemStack stack) {
        if (holder == null || stack == null || stack.isEmpty()) {
            return false;
        }
        AddonChipSpec spec = find(stack).orElse(null);
        if (spec == null) {
            return true;
        }
        boolean companion = PartyRelations.companionOwner(holder) != null || !(holder instanceof Player);
        boolean allowedByScope = companion ? spec.equipScope().allowsMaid() : spec.equipScope().allowsOwner();
        if (!allowedByScope) {
            return false;
        }
        return spec.equipPredicate() == null || spec.equipPredicate().test(holder);
    }

    /** Returns {@code true} if {@code item} is an addon chip declared with {@code advanced=true}. */
    public static boolean isAdvanced(Item item) {
        return find(item).map(AddonChipSpec::advanced).orElse(false);
    }

    /** Returns {@code true} if {@code stack} is an addon chip declared with {@code advanced=true}. */
    public static boolean isAdvanced(ItemStack stack) {
        return find(stack).map(AddonChipSpec::advanced).orElse(false);
    }

    /** Returns {@code true} if {@code item} is an {@code advanced=true} addon chip locked under {@code permissions}. */
    public static boolean isAdvancedLocked(int permissions, Item item) {
        return isAdvanced(item) && !ChipResearch.ADVANCED.unlocked(permissions);
    }

    /** Returns {@code true} if {@code item} is an {@code advanced=true} addon chip locked for {@code holder}. */
    public static boolean isAdvancedLocked(LivingEntity holder, Item item) {
        return isAdvanced(item) && !ChipResearch.ADVANCED.unlocked(holder);
    }

    /** Returns {@code true} if {@code stack} is an {@code advanced=true} addon chip locked for {@code holder}. */
    public static boolean isAdvancedLocked(LivingEntity holder, ItemStack stack) {
        return isAdvanced(stack) && !ChipResearch.ADVANCED.unlocked(holder);
    }

    /** Freezes the registry against further registrations. */
    public static synchronized void freeze() {
        frozen = true;
    }

    public static synchronized boolean isFrozen() {
        return frozen;
    }

    private static Map<Item, AddonChipSpec> buildItemIndex(List<AddonChipSpec> list) {
        Map<Item, AddonChipSpec> map = new IdentityHashMap<>(list.size());
        for (AddonChipSpec spec : list) {
            Item item = spec.item().get();
            if (item != null && item != Items.AIR) {
                map.putIfAbsent(item, spec);
            }
        }
        return Map.copyOf(map);
    }
}
