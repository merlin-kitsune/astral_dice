package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.starengine.api.astral.EntityActions;
import com.merlinkitsune.starengine.api.astral.card.AddonCombatCardSpec;
import com.merlinkitsune.starengine.api.astral.card.AddonEffectCardSpec;
import com.merlinkitsune.starengine.api.target.TargetType;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Thread-safe registry for addon combat cards and effect cards registered via StarEngine API.
 *
 * <p>Suppliers are never resolved eagerly during {@link #registerCombat} or {@link #registerEffect}.
 * Once {@link #freeze()} is called after item registration completes, item lookups use an immutable
 * identity index for fast O(1) resolution across all three loader lines.
 */
public final class AddonCardRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger(AddonCardRegistry.class);
    private static final Object LOCK = new Object();
    private static final double DEFAULT_ENTITY_CARD_RANGE = 16.0D;
    private static final double DEFAULT_BLOCK_CARD_RANGE = 8.0D;

    private static final Map<String, AddonCombatCardSpec> COMBAT_BY_TYPE = new LinkedHashMap<>();
    private static final Map<String, AddonCombatCardSpec> COMBAT_BY_ITEM_ID = new LinkedHashMap<>();
    private static final Map<String, AddonEffectCardSpec> EFFECT_BY_ITEM_ID = new LinkedHashMap<>();

    private static volatile List<AddonCombatCardSpec> combatSnapshot = List.of();
    private static volatile List<AddonEffectCardSpec> effectSnapshot = List.of();
    private static volatile Map<Item, AddonCombatCardSpec> combatByItemIndex = Map.of();
    private static volatile Map<Item, AddonEffectCardSpec> effectByItemIndex = Map.of();
    private static volatile boolean frozen;

    private AddonCardRegistry() {
    }

    public static void registerCombat(AddonCombatCardSpec spec) {
        Objects.requireNonNull(spec, "spec");
        synchronized (LOCK) {
            if (frozen) {
                throw new IllegalStateException("AddonCardRegistry is frozen");
            }
            if (COMBAT_BY_TYPE.containsKey(spec.typeId())) {
                throw new IllegalArgumentException("Duplicate addon combat card typeId: " + spec.typeId());
            }
            if (COMBAT_BY_ITEM_ID.containsKey(spec.itemId())) {
                throw new IllegalArgumentException("Duplicate addon combat card itemId: " + spec.itemId());
            }
            COMBAT_BY_TYPE.put(spec.typeId(), spec);
            COMBAT_BY_ITEM_ID.put(spec.itemId(), spec);
            combatSnapshot = List.copyOf(COMBAT_BY_TYPE.values());
        }
    }

    public static void registerEffect(AddonEffectCardSpec spec) {
        Objects.requireNonNull(spec, "spec");
        synchronized (LOCK) {
            if (frozen) {
                throw new IllegalStateException("AddonCardRegistry is frozen");
            }
            if (EFFECT_BY_ITEM_ID.containsKey(spec.itemId())) {
                throw new IllegalArgumentException("Duplicate addon effect card itemId: " + spec.itemId());
            }
            EFFECT_BY_ITEM_ID.put(spec.itemId(), spec);
            effectSnapshot = List.copyOf(EFFECT_BY_ITEM_ID.values());
        }
    }

    public static List<AddonCombatCardSpec> combatCards() {
        return combatSnapshot;
    }

    public static List<AddonEffectCardSpec> effectCards() {
        return effectSnapshot;
    }

    public static AddonCombatCardSpec findCombatByType(String typeId) {
        if (typeId == null || typeId.isEmpty() || combatSnapshot.isEmpty()) {
            return null;
        }
        synchronized (LOCK) {
            return COMBAT_BY_TYPE.get(typeId);
        }
    }

    public static AddonCombatCardSpec findCombat(ItemStack stack) {
        return stack == null || stack.isEmpty() ? null : findCombatByItem(stack.getItem());
    }

    public static AddonCombatCardSpec findCombatByItem(Item item) {
        if (item == null || combatSnapshot.isEmpty()) {
            return null;
        }
        if (frozen) {
            return combatByItemIndex.get(item);
        }
        for (AddonCombatCardSpec spec : combatSnapshot) {
            if (safeItem(spec.item()) == item) {
                return spec;
            }
        }
        return null;
    }

    public static AddonEffectCardSpec findEffect(ItemStack stack) {
        if (stack == null || stack.isEmpty() || effectSnapshot.isEmpty()) {
            return null;
        }
        Item item = stack.getItem();
        if (frozen) {
            return effectByItemIndex.get(item);
        }
        for (AddonEffectCardSpec spec : effectSnapshot) {
            if (safeItem(spec.item()) == item) {
                return spec;
            }
        }
        return null;
    }

    public static AddonEffectCardSpec findEffectById(String itemId) {
        if (itemId == null || itemId.isEmpty() || effectSnapshot.isEmpty()) {
            return null;
        }
        synchronized (LOCK) {
            return EFFECT_BY_ITEM_ID.get(itemId);
        }
    }

    /** Derives a conservative entity-action descriptor matching the card's declared aim mode. */
    public static EntityActions.Ability abilityOf(AddonEffectCardSpec spec) {
        Objects.requireNonNull(spec, "spec");
        return switch (spec.aim()) {
            case SELF -> new EntityActions.Ability(EntityActions.Aim.SELF, Optional.empty(), true, 0.0D);
            case ENTITY -> new EntityActions.Ability(EntityActions.Aim.ENTITY, Optional.of(TargetType.LIVING),
                    true, DEFAULT_ENTITY_CARD_RANGE);
            case BLOCK -> new EntityActions.Ability(EntityActions.Aim.BLOCK, Optional.empty(),
                    false, DEFAULT_BLOCK_CARD_RANGE);
        };
    }

    public static String effectCooldownKey(AddonEffectCardSpec spec) {
        return "astral_dice:addon_effect_cd/" + spec.itemId();
    }

    public static long effectCooldownRemaining(LivingEntity actor, AddonEffectCardSpec spec) {
        if (actor == null || spec == null || spec.cooldownTicks() <= 0) {
            return 0L;
        }
        long end = ModAttachments.actorDeadline(actor, effectCooldownKey(spec));
        return Math.max(0L, end - actor.level().getGameTime());
    }

    public static long startEffectCooldown(LivingEntity actor, AddonEffectCardSpec spec) {
        if (actor == null || spec == null || spec.cooldownTicks() <= 0) {
            return 0L;
        }
        long cooldown = spec.cooldownTicks();
        actor.getPersistentData().putLong(effectCooldownKey(spec), actor.level().getGameTime() + cooldown);
        return cooldown;
    }

    public static void freeze() {
        synchronized (LOCK) {
            if (frozen) {
                return;
            }
            Map<Item, AddonCombatCardSpec> combatIndex = new IdentityHashMap<>();
            for (AddonCombatCardSpec spec : combatSnapshot) {
                Item resolved = safeItem(spec.item());
                if (resolved == null) {
                    LOGGER.warn("Addon combat card supplier resolved to null during freeze: typeId={}, itemId={}",
                            spec.typeId(), spec.itemId());
                    continue;
                }
                AddonCombatCardSpec previous = combatIndex.putIfAbsent(resolved, spec);
                if (previous != null) {
                    LOGGER.warn("Duplicate item resolved for addon combat cards: item={}, kept={}, skipped={}",
                            resolved, previous.typeId(), spec.typeId());
                }
            }
            Map<Item, AddonEffectCardSpec> effectIndex = new IdentityHashMap<>();
            for (AddonEffectCardSpec spec : effectSnapshot) {
                Item resolved = safeItem(spec.item());
                if (resolved == null) {
                    LOGGER.warn("Addon effect card supplier resolved to null during freeze: itemId={}",
                            spec.itemId());
                    continue;
                }
                AddonEffectCardSpec previous = effectIndex.putIfAbsent(resolved, spec);
                if (previous != null) {
                    LOGGER.warn("Duplicate item resolved for addon effect cards: item={}, kept={}, skipped={}",
                            resolved, previous.itemId(), spec.itemId());
                }
            }
            combatByItemIndex = Map.copyOf(combatIndex);
            effectByItemIndex = Map.copyOf(effectIndex);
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
