package com.merlinkitsune.astral_dice.party;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-thread reservations for investigation cards. Only settled stages belong in the save. */
public final class InvestigationQueue {
    private final Map<UUID, ArrayDeque<Ticket>> pending = new HashMap<>();

    private final Map<UUID, Membership> memberships = new HashMap<>();

    /** A player who leaves and rejoins the same party must not validate an earlier card. */
    public static final class Membership {
        private final UUID player;
        private boolean valid = true;
        private int unequips;

        private Membership(UUID player) { this.player = player; }
        public UUID player() { return player; }
        public boolean valid() { return valid; }
        public Provider provider() { return new Provider(this, unequips); }
    }

    public record Provider(Membership membership, int unequips) {
        public boolean valid() { return membership.valid && membership.unequips == unequips; }
        public UUID player() { return membership.player; }
    }

    Membership membership(UUID player) {
        return memberships.computeIfAbsent(player, Membership::new);
    }

    public final class Ticket implements AutoCloseable {
        private final UUID owner;
        private final int personal;
        private final int tier;
        private boolean completed;

        private Ticket(UUID owner, int personal, int shared) {
            this.owner = owner;
            this.personal = personal;
            this.tier = Math.max(personal, InvestigationProgress.clampStage(shared));
        }

        public int personal() { return personal; }

        public int tier() { return tier; }

        public int nextPersonal() { return InvestigationProgress.clampStage(personal + 1); }

        public boolean ready(int current) {
            var queue = pending.get(owner);
            return queue != null && queue.peekFirst() == this && current == personal;
        }

        public void complete() {
            var queue = pending.get(owner);
            if (queue != null && queue.peekFirst() == this) {
                queue.removeFirst();
                completed = true;
                if (queue.isEmpty()) pending.remove(owner);
            }
        }

        /** If an earlier settlement fails, later cards calculated from it cannot be used. */
        @Override public void close() {
            if (completed) return;
            var queue = pending.get(owner);
            if (queue == null || !queue.contains(this)) return;
            while (queue.removeLast() != this) { /* discard dependent cards */ }
            if (queue.isEmpty()) pending.remove(owner);
        }
    }

    public Ticket reserve(UUID owner, int current, int shared) {
        var queue = pending.computeIfAbsent(owner, ignored -> new ArrayDeque<>());
        int personal = queue.isEmpty() ? InvestigationProgress.clampStage(current) : queue.getLast().nextPersonal();
        var ticket = new Ticket(owner, personal, shared);
        queue.addLast(ticket);
        return ticket;
    }

    void unequip(UUID owner) {
        pending.remove(owner);
        var membership = memberships.get(owner);
        if (membership != null) membership.unequips++;
    }

    void cancel(UUID owner) {
        pending.remove(owner);
        Membership membership = memberships.remove(owner);
        if (membership != null) membership.valid = false;
    }
}
