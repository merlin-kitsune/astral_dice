package com.merlinkitsune.astral_dice.item.sign;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Shared state-transition helpers for Tier 1 sign mechanics and offline contract tests. */
public final class Tier1SignLogic {
    private Tier1SignLogic() {}

    public record PadmanRoll(int roll, boolean forced, boolean guided, boolean clearForceSix, boolean armForceSix) {}

    public record PadmanSessionResult(boolean resetRequired, long nextGen, String nextSession) {}

    public enum UnequipAction {
        KEEP,
        SUSPEND_ONLY,
        CLEAR_SIGN_DATA
    }

    public static PadmanRoll resolvePadmanRoll(boolean hasPadman, boolean forced, boolean guided, IntSupplier baseRoll) {
        if (forced || guided) {
            return new PadmanRoll(6, forced, guided, forced, false);
        }
        int roll = baseRoll.getAsInt();
        return new PadmanRoll(roll, false, false, false, hasPadman && roll == 1);
    }

    public static String padmanSessionToken(UUID holderId, long gen) {
        return holderId + ":" + gen;
    }

    /**
     * Reconciles a persisted Padman session token ({@code <uuid>:<gen>}) against the current wearer.
     *
     * <p>Matching active session preserves state across relog, non-death player clone, chunk reload and
     * delayed Curios {@code onEquip} after immediate activation. Any mismatch (fresh item, copied or
     * deserialized transfer from another wearer, re-equip after unequip/slot-removal/death, or same-item
     * swap of another Padman stack) increments the wearer's generation and mandates a full stack reset.
     */
    public static PadmanSessionResult reconcilePadmanSession(UUID holderId, long currentGen, String stackSession) {
        if (holderId == null) {
            return new PadmanSessionResult(true, Math.max(1L, currentGen + 1L), "");
        }
        if (currentGen > 0L && padmanSessionToken(holderId, currentGen).equals(stackSession)) {
            return new PadmanSessionResult(false, currentGen, stackSession);
        }
        long nextGen = currentGen <= 0L ? 1L : currentGen + 1L;
        return new PadmanSessionResult(true, nextGen, padmanSessionToken(holderId, nextGen));
    }

    public static long invalidatePadmanSession(long currentGen) {
        return currentGen <= 0L ? 1L : currentGen + 1L;
    }

    public static long copyPadmanSessionOnClone(long oldGen, boolean wasDeath) {
        if (oldGen <= 0L) return 0L;
        return wasDeath ? invalidatePadmanSession(oldGen) : oldGen;
    }

    /**
     * Decides how to reconcile an active non-player sign when {@code isEquipped} becomes false:
     * if the physical sign is still in the stand slot (only dice or SIGNS capability was lost),
     * suspend active effects/modifiers without wiping cumulative counters; if the sign left the slot,
     * clear that sign's own data.
     */
    public static UnequipAction reconcileSignAbsence(boolean activeEquipped, boolean physicalSignPresent) {
        if (activeEquipped) return UnequipAction.KEEP;
        return physicalSignPresent ? UnequipAction.SUSPEND_ONLY : UnequipAction.CLEAR_SIGN_DATA;
    }

    public static boolean canUseHannaFloat(boolean hasFloatEffect, boolean hasDice, boolean isPlayer,
                                           boolean supportsSigns, boolean hasHannaSign) {
        return hasFloatEffect && hasDice && (isPlayer || (supportsSigns && hasHannaSign));
    }

    public static boolean shouldInitializeAmeOnEquip(boolean sameItem, int currentLove) {
        return !sameItem && currentLove <= 0;
    }

    public static boolean shouldApplyAmeFirstEquipInit(boolean alreadyInitialized, int currentLove) {
        return !alreadyInitialized && currentLove <= 0;
    }

    public static boolean isSameItemRefresh(boolean sameItem) {
        return sameItem;
    }

    public static boolean tryActivateAme(int love, float healPerLove,
                                         BooleanSupplier applyOverdose,
                                         IntConsumer recordLoveAtCast,
                                         DoubleConsumer healActor) {
        if (!applyOverdose.getAsBoolean()) {
            return false;
        }
        recordLoveAtCast.accept(love);
        float heal = love * healPerLove;
        if (heal > 0.0F) {
            healActor.accept(heal);
        }
        return true;
    }

    public static int computeKomachiActorLockTicks(boolean active, boolean played, int graceTicks,
                                                   long deadline, long now) {
        if (!active) return 0;
        if (played) {
            return deadline > now ? (int) Math.min(Integer.MAX_VALUE, deadline - now) : 0;
        }
        if (deadline > 0 && now >= deadline) {
            return 0;
        }
        if (graceTicks <= 0) {
            return 0;
        }
        long remaining = graceTicks;
        if (deadline > now) {
            remaining = Math.min(remaining, deadline - now);
        }
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, remaining));
    }

    /**
     * Returns ally wallet UUIDs eligible for a secondary coin grant after deduplicating against
     * the caster's own wallet principal (e.g. a companion sharing its owner's StarCoin wallet).
     */
    public static java.util.List<UUID> selectUniqueAllyWallets(UUID casterWallet, java.util.List<UUID> candidateWallets) {
        java.util.Set<UUID> seen = new java.util.HashSet<>();
        if (casterWallet != null) {
            seen.add(casterWallet);
        }
        java.util.List<UUID> result = new java.util.ArrayList<>();
        if (candidateWallets == null) {
            return result;
        }
        for (UUID wallet : candidateWallets) {
            if (wallet != null && seen.add(wallet)) {
                result.add(wallet);
            }
        }
        return result;
    }

    public static final class BiteTracker<V, S> {
        public record Entry<S>(S source, float damage, long tick) {}

        private final Map<V, Entry<S>> pending = new WeakHashMap<>();

        public void record(V victim, S source, float damage, long tick) {
            if (victim == null || source == null) return;
            pending.put(victim, new Entry<>(source, damage, tick));
        }

        public Entry<S> consume(V victim, S source, long tick) {
            if (victim == null || source == null) return null;
            Entry<S> entry = pending.remove(victim);
            if (entry != null && entry.source() == source && entry.tick() == tick) {
                return entry;
            }
            return null;
        }

        public void purgeTickEnd() {
            pending.clear();
        }

        public void clear() {
            pending.clear();
        }

        public int size() {
            return pending.size();
        }
    }
}
