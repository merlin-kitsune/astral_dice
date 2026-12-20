package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.api.party.PartyApi.Team;

import java.util.*;

/**
 * Tracks per-party Secret Detective investigation stages separately from each player's personal stage.
 * A party's effective stage is the highest stage among its registered Secret Detectives.
 * Leaving a party or unequipping resets personal progress to 1; removing the last detective resets the party to 1.
 */
final class InvestigationProgress {
    static final int MIN_STAGE = 1;
    static final int MAX_STAGE = 4;

    record RemovalResult(List<UUID> removedMembers, Set<UUID> emptiedParties) {}

    final Map<UUID, Map<UUID, Integer>> detectives = new HashMap<>();
    final Set<UUID> pendingResets = new HashSet<>();
    private Runnable dirty = () -> {};

    void attach(Runnable dirty) {
        this.dirty = dirty == null ? () -> {} : dirty;
    }

    static int clampStage(int stage) {
        return Math.max(MIN_STAGE, Math.min(MAX_STAGE, stage));
    }

    int teamStage(UUID partyId) {
        if (partyId == null) return MIN_STAGE;
        Map<UUID, Integer> stages = detectives.get(partyId);
        if (stages == null || stages.isEmpty()) return MIN_STAGE;
        int max = MIN_STAGE;
        for (int stage : stages.values()) {
            max = Math.max(max, clampStage(stage));
        }
        return max;
    }

    boolean hasDetective(UUID partyId) {
        if (partyId == null) return false;
        Map<UUID, Integer> stages = detectives.get(partyId);
        return stages != null && !stages.isEmpty();
    }

    boolean syncDetective(UUID partyId, UUID playerId, int personalStage) {
        if (partyId == null || playerId == null) return false;
        int clamped = clampStage(personalStage);
        Map<UUID, Integer> stages = detectives.computeIfAbsent(partyId, unused -> new HashMap<>());
        Integer prev = stages.put(playerId, clamped);
        if (prev != null && prev == clamped) return false;
        dirty.run();
        return true;
    }

    /**
     * Removes a single detective from a party.
     *
     * @return true when this removal emptied the party's detective roster (party stage reset to 1)
     */
    boolean removeDetective(UUID partyId, UUID playerId) {
        if (partyId == null || playerId == null) return false;
        Map<UUID, Integer> stages = detectives.get(partyId);
        if (stages == null) return false;
        if (stages.remove(playerId) == null) return false;
        boolean emptied = stages.isEmpty();
        if (emptied) {
            detectives.remove(partyId);
        }
        dirty.run();
        return emptied;
    }

    /**
     * Processes a party roster mutation (leave, kick, or disband).
     * Every member no longer in {@code after} is returned for personal reset to 1 and removed from {@code detectives}.
     */
    RemovalResult onRosterChange(Team before, Team after) {
        if (before == null) return new RemovalResult(List.of(), Set.of());
        List<UUID> removed = new ArrayList<>();
        Set<UUID> emptied = new HashSet<>();
        boolean mutated = false;
        Map<UUID, Integer> stages = detectives.get(before.id());
        boolean hadDetectives = stages != null && !stages.isEmpty();
        for (UUID member : before.members()) {
            if (after == null || !after.members().contains(member)) {
                removed.add(member);
                if (stages != null && stages.remove(member) != null) {
                    mutated = true;
                }
            }
        }
        if (hadDetectives && stages.isEmpty()) {
            detectives.remove(before.id());
            emptied.add(before.id());
            mutated = true;
        }
        if (mutated) dirty.run();
        return new RemovalResult(removed, emptied);
    }

    void deferReset(UUID playerId) {
        if (playerId == null) return;
        if (pendingResets.add(playerId)) dirty.run();
    }

    boolean consumePendingReset(UUID playerId) {
        if (playerId == null) return false;
        if (!pendingResets.remove(playerId)) return false;
        dirty.run();
        return true;
    }
}
