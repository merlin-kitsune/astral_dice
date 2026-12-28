package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.starengine.api.astral.EntityActions.SignChoiceOffer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * Server-owned temporary sign choice sessions (e.g. Ema's 3-card gift offer).
 * Stores canonical option items (never mutable ItemStacks) so caller mutations cannot corrupt state.
 */
public final class SignChoiceSessions {
    public static final long TIMEOUT_TICKS = 600L;

    private static final Store<Item> ACTIVE = new Store<>();

    private SignChoiceSessions() {}

    public record Entry<O>(long token, String signId, UUID targetId, long expiresAt, List<O> options) {
        public Entry {
            Objects.requireNonNull(signId, "signId");
            Objects.requireNonNull(targetId, "targetId");
            Objects.requireNonNull(options, "options");
            options = List.copyOf(options);
        }
    }

    /** Pure, server-thread session store shared between runtime and unit tests. */
    public static final class Store<O> {
        private final AtomicLong tokens = new AtomicLong(1L);
        private final Map<UUID, Entry<O>> sessions = new HashMap<>();

        public Optional<Entry<O>> offer(UUID actorId, String signId, UUID targetId, long now,
                                        int expectedCount, Supplier<List<O>> roller) {
            if (actorId == null || signId == null || targetId == null || expectedCount < 1 || roller == null) {
                return Optional.empty();
            }
            if (sessions.size() > 64) {
                sessions.values().removeIf(e -> now >= e.expiresAt());
            }
            Entry<O> existing = sessions.get(actorId);
            if (existing != null) {
                if (now < existing.expiresAt()) {
                    if (existing.signId().equals(signId) && existing.targetId().equals(targetId)) {
                        return Optional.of(existing);
                    }
                    // Reject switching sign or target while an unexpired session is still open (anti-reroll).
                    return Optional.empty();
                }
                sessions.remove(actorId);
            }
            List<O> rolled = roller.get();
            if (rolled == null || rolled.size() != expectedCount) {
                return Optional.empty();
            }
            for (O option : rolled) {
                if (option == null) return Optional.empty();
            }
            Entry<O> created = new Entry<>(tokens.getAndIncrement(), signId, targetId, now + TIMEOUT_TICKS, rolled);
            sessions.put(actorId, created);
            return Optional.of(created);
        }

        public Optional<Entry<O>> peekValid(UUID actorId, long token, long now) {
            if (actorId == null || token <= 0L) return Optional.empty();
            Entry<O> existing = sessions.get(actorId);
            if (existing == null) return Optional.empty();
            if (now >= existing.expiresAt()) {
                sessions.remove(actorId);
                return Optional.empty();
            }
            if (existing.token() != token) {
                return Optional.empty();
            }
            return Optional.of(existing);
        }

        public Optional<Entry<O>> removeIfToken(UUID actorId, long token) {
            if (actorId == null || token <= 0L) return Optional.empty();
            Entry<O> existing = sessions.get(actorId);
            if (existing == null || existing.token() != token) return Optional.empty();
            sessions.remove(actorId);
            return Optional.of(existing);
        }

        public boolean cancel(UUID actorId, long token, long now) {
            if (actorId == null || token <= 0L) return false;
            Entry<O> existing = sessions.get(actorId);
            if (existing == null) return false;
            if (now >= existing.expiresAt()) {
                sessions.remove(actorId);
                return false;
            }
            if (existing.token() != token) return false;
            sessions.remove(actorId);
            return true;
        }

        public boolean hasConflictingOffer(UUID actorId, String signId, UUID targetId, long now) {
            if (actorId == null || signId == null || targetId == null) return false;
            Entry<O> existing = sessions.get(actorId);
            if (existing == null || now >= existing.expiresAt()) return false;
            return !existing.signId().equals(signId) || !existing.targetId().equals(targetId);
        }

        public void clear(UUID actorId) {
            if (actorId != null) sessions.remove(actorId);
        }

        public void clearAll() {
            sessions.clear();
        }
    }

    public static Optional<Entry<Item>> offer(UUID actorId, String signId, UUID targetId, long now,
                                              int expectedCount, Supplier<List<Item>> roller) {
        return ACTIVE.offer(actorId, signId, targetId, now, expectedCount, roller);
    }

    public static boolean hasConflictingOffer(UUID actorId, String signId, UUID targetId, long now) {
        return ACTIVE.hasConflictingOffer(actorId, signId, targetId, now);
    }

    public static SignChoiceOffer toOffer(Entry<Item> entry) {
        List<ItemStack> stacks = new ArrayList<>(entry.options().size());
        for (Item item : entry.options()) {
            stacks.add(new ItemStack(item));
        }
        return new SignChoiceOffer(entry.token(), entry.expiresAt(), stacks);
    }

    public static Optional<Entry<Item>> peekValid(UUID actorId, long token, long now) {
        return ACTIVE.peekValid(actorId, token, now);
    }

    public static Optional<Entry<Item>> removeIfToken(UUID actorId, long token) {
        return ACTIVE.removeIfToken(actorId, token);
    }

    public static boolean cancel(UUID actorId, long token, long now) {
        return ACTIVE.cancel(actorId, token, now);
    }

    public static void clear(UUID actorId) {
        ACTIVE.clear(actorId);
        SignPlans.clear(actorId);
    }

    public static void clearAll() {
        ACTIVE.clearAll();
        SignPlans.clearAll();
    }
}
