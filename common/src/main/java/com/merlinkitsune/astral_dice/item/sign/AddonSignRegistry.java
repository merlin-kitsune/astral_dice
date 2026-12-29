package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.chip.ExtraBatteryChipItem;
import com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Thread-safe registry for addon sign specs registered via StarEngine API.
 *
 * <p>Suppliers are never resolved eagerly during {@link #register(AddonSignSpec)}.
 * Once {@link #freeze()} is called after item registration completes, item lookups use an immutable
 * identity index for fast O(1) resolution across all three loader lines.
 */
public final class AddonSignRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger(AddonSignRegistry.class);
    private static final Object LOCK = new Object();

    private static final Map<String, AddonSignSpec> BY_ID = new LinkedHashMap<>();
    private static volatile List<AddonSignSpec> snapshot = List.of();
    private static volatile Map<Item, AddonSignSpec> byItemIndex = Map.of();
    private static volatile boolean frozen;

    private AddonSignRegistry() {
    }

    public static void register(AddonSignSpec spec) {
        Objects.requireNonNull(spec, "spec");
        synchronized (LOCK) {
            if (frozen) {
                throw new IllegalStateException("AddonSignRegistry is frozen");
            }
            if (BY_ID.containsKey(spec.itemId())) {
                throw new IllegalArgumentException("Duplicate addon sign itemId: " + spec.itemId());
            }
            BY_ID.put(spec.itemId(), spec);
            snapshot = List.copyOf(BY_ID.values());
        }
    }

    public static List<AddonSignSpec> all() {
        return snapshot;
    }

    public static AddonSignSpec find(ItemStack stack) {
        return stack == null || stack.isEmpty() ? null : findByItem(stack.getItem());
    }

    public static AddonSignSpec findByItem(Item item) {
        if (item == null || snapshot.isEmpty()) {
            return null;
        }
        if (frozen) {
            return byItemIndex.get(item);
        }
        for (AddonSignSpec spec : snapshot) {
            if (safeItem(spec.item()) == item) {
                return spec;
            }
        }
        return null;
    }

    public static AddonSignSpec findById(String itemId) {
        if (itemId == null || itemId.isEmpty() || snapshot.isEmpty()) {
            return null;
        }
        synchronized (LOCK) {
            return BY_ID.get(itemId);
        }
    }

    public static boolean isAddonSign(ItemStack stack) {
        return find(stack) != null;
    }

    public static String cooldownKey(AddonSignSpec spec) {
        return "astral_dice:addon_sign_cd/" + spec.itemId();
    }

    /** Remaining non-player active cooldown in ticks for this addon sign. */
    public static long cooldownRemaining(LivingEntity actor, AddonSignSpec spec) {
        if (actor == null || spec == null || spec.activeCooldownTicks() <= 0) {
            return 0L;
        }
        long end = ModAttachments.actorDeadline(actor, cooldownKey(spec));
        return Math.max(0L, end - actor.level().getGameTime());
    }

    /** Starts a non-player active cooldown for this addon sign, honoring extra battery reductions. */
    public static long startCooldown(LivingEntity actor, AddonSignSpec spec) {
        if (actor == null || spec == null) {
            return 0L;
        }
        long cooldown = ExtraBatteryChipItem.applySignActiveCooldownReduction(actor, spec.activeCooldownTicks());
        if (cooldown > 0L) {
            actor.getPersistentData().putLong(cooldownKey(spec), actor.level().getGameTime() + cooldown);
            actor.getPersistentData().putLong(cooldownKey(spec) + "/maximum", cooldown);
        }
        return cooldown;
    }

    /** Reduces a non-player addon sign cooldown by a fraction of its max cooldown. */
    public static boolean reduceCooldownByMaxFraction(LivingEntity actor, AddonSignSpec spec, double fraction) {
        if (actor == null || spec == null || !Double.isFinite(fraction) || fraction <= 0.0D) {
            return false;
        }
        String key = cooldownKey(spec);
        long now = actor.level().getGameTime();
        long end = ModAttachments.actorDeadline(actor, key);
        if (end <= now) {
            return false;
        }
        long maximum = ModAttachments.actorDeadline(actor, key + "/maximum");
        if (maximum <= 0L) maximum = spec.activeCooldownTicks();
        if (maximum <= 0L) return false;
        long reduction = Math.max(1L, Math.round(maximum * Math.min(1.0D, fraction)));
        long next = Math.max(now, end - reduction);
        if (next != end) {
            actor.getPersistentData().putLong(key, next);
            return true;
        }
        return false;
    }

    public static void freeze() {
        synchronized (LOCK) {
            if (frozen) {
                return;
            }
            Map<Item, AddonSignSpec> index = new IdentityHashMap<>();
            for (AddonSignSpec spec : snapshot) {
                Item resolved = safeItem(spec.item());
                if (resolved == null) {
                    LOGGER.warn("Addon sign supplier resolved to null during freeze: itemId={}", spec.itemId());
                    continue;
                }
                AddonSignSpec previous = index.putIfAbsent(resolved, spec);
                if (previous != null) {
                    LOGGER.warn("Duplicate item resolved for addon signs: item={}, kept={}, skipped={}",
                            resolved, previous.itemId(), spec.itemId());
                }
            }
            byItemIndex = Map.copyOf(index);
            frozen = true;
        }
    }

    public static boolean isFrozen() {
        return frozen;
    }

    private static Item safeItem(Supplier<Item> supplier) {
        return supplier == null ? null : supplier.get();
    }
}
