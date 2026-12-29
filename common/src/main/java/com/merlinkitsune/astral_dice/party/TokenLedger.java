package com.merlinkitsune.astral_dice.party;

import java.util.*;

/**
 * One ledger per overworld, only mutated on the server thread. Membership comes from
 * PartyBook. Ownership, spending permission and capacity are deliberately independent.
 */
public final class TokenLedger {
    public static final int CAPACITY = 30, EXCHANGE_RATE = 2, EXCHANGE_LIMIT = 3;
    public static final int ACTIVE_COST = 2, PASSIVE_COST = 1, RESERVE = 2;
    public static final int EXCHANGE_INTERVAL = 1200, PASSIVE_INTERVAL = 1200;

    public record Group(UUID id, List<UUID> members) {
        public Group { members = List.copyOf(members); }
        public static Group solo(UUID player) { return new Group(null, List.of(player)); }
    }

    public record Balance(int available, int frozen, int capacity, int own, int ownFrozen, int pooled,
                          long exchangeUntil, boolean active, boolean passive) {
        public int takeHome() { return Math.min(CAPACITY, own + ownFrozen); }
    }

    // A fund remembers who was already a member when the original contributor left.
    // Later arrivals can spend it for skills, but cannot cash it out by disbanding.
    static class Share {
        int free, frozen;
        // Reservations move with the share. Track which part would have been frozen or discarded if
        // credited immediately, so a later purchase cannot thaw or resurrect a pending refund.
        int held, heldFrozen, heldDiscarded;
        int occupied() { return Math.max(0, held - heldFrozen - heldDiscarded); }
        int total() { return free + frozen; }
        int move(int limit, boolean freeze) {
            int n = Math.min(limit, freeze ? free : frozen);
            free += freeze ? -n : n;
            frozen += freeze ? n : -n;
            int deferred = Math.min(limit - n, freeze ? occupied() : heldFrozen);
            heldFrozen += freeze ? deferred : -deferred;
            return limit - n - deferred;
        }
        int discard(int limit) {
            int n = Math.min(limit, free);
            free -= n;
            int deferred = Math.min(limit - n, occupied());
            heldDiscarded += deferred;
            return limit - n - deferred;
        }
    }
    static final class Fund extends Share {
        final Set<UUID> eligible;
        Distribution retired; // only assigned when disbanding with a pending reservation
        Fund(Collection<UUID> members) { eligible = new LinkedHashSet<>(members); }
    }
    // All shares with the same eligible roster must round together, including late refunds.
    private static final class Distribution {
        int pendingFunds, residue;
    }

    public record Dragon(int scales, String previous, String pending, boolean paidRound) {
        public static final Dragon EMPTY = new Dragon(0, "", "", false);
    }

    static final class Account extends Share {
        Dragon dragon = Dragon.EMPTY;
        boolean wearing;
        boolean active = true, passive = true;
        int equipment;
        int companionBudget;
        final Set<UUID> companions = new LinkedHashSet<>();
        boolean companionBusy; // one synchronous operation per owner, never persisted
        long joined, generation, exchange;
        final Map<String, Long> clocks = new HashMap<>();
        int personalCapacity() { return (wearing ? CAPACITY : 0) + companions.size() * CAPACITY; }
        boolean hasPresence() { return wearing || !companions.isEmpty(); }
    }

    final Map<UUID, Account> accounts = new LinkedHashMap<>();
    final Map<UUID, List<Fund>> pools = new LinkedHashMap<>();
    private Runnable dirty = () -> {};
    private long sequence;

    // Space occupied by an in-flight payment is not a real vacancy until that payment commits.
    // All uses are synchronous on the server thread. Preserve the original order of incoming rewards.
    private record Reward(UUID owner, boolean companion) {}
    private final Deque<Reward> pending = new ArrayDeque<>();
    private final Map<UUID, Group> changedGroups = new HashMap<>();
    private int reservations;

    /** A roster snapshot stops identifying a wallet when a synchronous event adds or removes a member. */
    private void changed(Group group) {
        if (reservations != 0) for (UUID member : group.members) changedGroups.put(member, group);
    }

    private int reserved(Group group) {
        if (reservations == 0) return 0;
        int count = 0;
        for (UUID user : group.members) {
            Account account = accounts.get(user);
            if (account != null) count += account.occupied();
        }
        for (Fund fund : funds(group)) count += fund.occupied();
        return count;
    }

    void attach(Runnable callback) {
        dirty = callback;
        sequence = accounts.values().stream().mapToLong(a -> a.joined).max().orElse(0);
    }

    private Account account(UUID user) { return accounts.computeIfAbsent(user, key -> new Account()); }
    private List<Fund> funds(Group group) { return pools.getOrDefault(group.id, List.of()); }

    public boolean wearing(UUID user) {
        Account a = accounts.get(user);
        return a != null && a.wearing;
    }

    public boolean visible(UUID user) {
        Account a = accounts.get(user);
        return a != null && a.hasPresence();
    }

    public int companionCount(UUID user) {
        Account a = accounts.get(user);
        return a == null ? 0 : a.companions.size();
    }

    public UUID companionOwnerOf(UUID companionId) {
        if (companionId == null) return null;
        for (var entry : accounts.entrySet()) {
            if (entry.getValue().companions.contains(companionId)) return entry.getKey();
        }
        return null;
    }

    public Dragon dragon(UUID user) {
        Account a = accounts.get(user);
        return a == null ? Dragon.EMPTY : a.dragon;
    }
    public void setDragon(UUID user, Dragon state) {
        if (!dragon(user).equals(state)) {
            account(user).dragon = state;
            dirty.run();
        }
    }

    public long generation(UUID user) { return account(user).generation; }

    public long clock(UUID user, String key) {
        Account a = accounts.get(user);
        return a == null ? 0L : a.clocks.getOrDefault(key, 0L);
    }

    public void setClock(UUID user, String key, long value) {
        if (clock(user, key) == value) return;
        if (value == 0) {
            Account a = accounts.get(user);
            if (a != null) a.clocks.remove(key);
        } else account(user).clocks.put(key, value);
        dirty.run();
    }

    public boolean markEquipment(UUID user, int flag) {
        if (flag == 0 || (account(user).equipment & flag) != 0) return false;
        account(user).equipment |= flag;
        dirty.run();
        return true;
    }

    public void configure(UUID user, boolean active, boolean passive) {
        Account a = account(user);
        if (a.active == active && a.passive == passive) return;
        a.active = active;
        a.passive = passive;
        dirty.run();
    }

    public Balance balance(Group group, UUID user) {
        int free = 0, frozen = 0, capacity = 0, pooled = 0;
        long exchange = 0;
        for (UUID member : group.members) {
            Account a = accounts.get(member);
            if (a == null) continue;
            free += a.free;
            frozen += a.frozen;
            capacity += a.personalCapacity();
            exchange = Math.max(exchange, a.exchange);
        }
        for (Fund f : funds(group)) {
            free += f.free;
            frozen += f.frozen;
            pooled += f.total();
        }
        Account self = account(user);
        return new Balance(free, frozen, capacity, self.free, self.frozen, pooled, exchange, self.active, self.passive);
    }

    public void equip(Group group, UUID user, boolean present) {
        if (wearing(user) == present) return;
        account(user).wearing = present;
        resize(group, present);
        if (!present) pending.removeIf(reward -> !reward.companion && user.equals(reward.owner));
        settle(group, false);
        dirty.run();
    }

    // Called on capacity changes, never on a purchase or an ordinary deposit.
    private void resize(Group group, boolean grew) {
        if (group.members.isEmpty()) return;
        Balance state = balance(group, group.members.get(0));
        int occupied = state.available + reserved(group);
        boolean freeze = occupied > state.capacity;
        if (!freeze && (!grew || state.frozen == 0 && reservations == 0)) return;
        int rest = Math.abs(occupied - state.capacity);
        var order = new ArrayList<Account>();
        for (UUID member : group.members) {
            Account a = accounts.get(member);
            if (a != null && (a.total() > 0 || a.held > 0)) order.add(a);
        }
        order.sort(Comparator.comparingLong(a -> a.joined));
        if (freeze) Collections.reverse(order);
        for (Account a : order) rest = a.move(rest, freeze);
        for (Fund f : funds(group)) rest = f.move(rest, freeze);
    }

    public boolean equipCompanion(Group group, UUID ownerId, UUID companionId) {
        Account a = account(ownerId);
        if (!a.companions.add(companionId)) return false;
        resize(group, true);
        settle(group, false);
        dirty.run();
        return true;
    }

    /** Reclaims the companion's +30 capacity and directly discards overflow without freezing. */
    public boolean unequipCompanion(Group group, UUID ownerId, UUID companionId) {
        Account a = accounts.get(ownerId);
        if (a == null || !a.companions.remove(companionId)) return false;
        Balance state = balance(group, ownerId);
        int occupied = state.available + reserved(group);
        int excess = occupied - state.capacity;
        if (excess > 0) {
            excess = a.discard(excess);
            if (excess > 0) {
                var others = new ArrayList<Account>();
                for (UUID member : group.members) {
                    if (member.equals(ownerId)) continue;
                    Account other = accounts.get(member);
                    if (other != null && (other.total() > 0 || other.held > 0)) others.add(other);
                }
                others.sort(Comparator.comparingLong((Account x) -> x.joined).reversed());
                for (Account other : others) excess = other.discard(excess);
            }
            if (excess > 0 && group.id != null) {
                var list = pools.get(group.id);
                if (list != null) {
                    for (var it = list.iterator(); it.hasNext() && excess > 0;) {
                        Fund f = it.next();
                        excess = f.discard(excess);
                        if (f.total() == 0 && f.held == 0) it.remove();
                    }
                    if (list.isEmpty()) pools.remove(group.id);
                }
            }
        }
        if (state.capacity == 0) pending.removeIf(r -> r.companion && ownerId.equals(r.owner));
        settle(group, false);
        dirty.run();
        return true;
    }

    /** The member list already includes the entrant. Their carried balance is admitted last. */
    public void join(Group group, UUID user) {
        changed(group);
        Account a = account(user);
        int incoming = a.total(), held = a.held, heldDiscarded = a.heldDiscarded;
        a.free = a.frozen = a.held = a.heldFrozen = a.heldDiscarded = 0;
        a.joined = ++sequence;
        a.generation++;
        if (a.hasPresence()) resize(group, true);
        Balance others = balance(group, user);
        int room = Math.max(0, others.capacity - others.available - reserved(group));
        a.held = held;
        a.heldDiscarded = heldDiscarded;
        a.heldFrozen = Math.max(0, held - heldDiscarded - room);
        a.free = Math.min(incoming, room - a.occupied());
        a.frozen = incoming - a.free;
        settle(group, false);
        // Carry a running cooldown into the new pool. It cannot disappear on leave.
        if (others.exchangeUntil > 0)
            for (UUID member : group.members) account(member).exchange = others.exchangeUntil;
        dirty.run();
    }

    private static int split(Account a) {
        // If a foreign callback changes parties, leave room for a pending refund on this exact share.
        int takeCap = Math.max(CAPACITY, a.personalCapacity());
        int take = Math.min(a.total(), Math.max(0, takeCap - a.held));
        int first = Math.min(a.frozen, take);
        a.frozen -= first;
        a.free -= take - first;
        a.generation++;
        a.joined = 0;
        return take;
    }

    private static void personal(Account a, int take) {
        int cap = a.personalCapacity();
        int freeCap = Math.max(0, cap - a.held + a.heldDiscarded);
        a.free = Math.min(take, freeCap);
        a.frozen = take - a.free;
        a.heldFrozen = Math.max(0, a.held - a.heldDiscarded - cap);
    }

    public void leave(Group after, UUID user) {
        changed(after);
        changed(Group.solo(user));
        pending.removeIf(r -> r.owner.equals(user));
        Account a = account(user);
        int take = split(a);
        for (Fund f : funds(after)) f.eligible.remove(user);
        if (a.total() > 0) {
            List<Fund> funds = pools.computeIfAbsent(after.id, key -> new ArrayList<>());
            Set<UUID> eligible = Set.copyOf(after.members);
            Fund lost = funds.stream().filter(f -> f.eligible.equals(eligible)).findFirst().orElse(null);
            if (lost == null) {
                lost = new Fund(after.members);
                funds.add(lost);
            }
            lost.free += a.free;
            lost.frozen += a.frozen;
        }
        personal(a, take);
        // Admit rewards into vacancies caused by leaving, then retire any that
        // no longer correspond to a reservation in this wallet.
        settle(after, true);
        dirty.run();
    }

    /** Returns any indivisible or capacity-limited residue, never payable to the leader alone. */
    public int disband(Group before) {
        if (reservations != 0) for (UUID member : before.members) changed(Group.solo(member));
        pending.removeIf(r -> before.members.contains(r.owner));
        Map<Set<UUID>, Integer> distribute = new LinkedHashMap<>();
        Map<Set<UUID>, Distribution> waiting = new HashMap<>();
        for (Fund f : funds(before)) {
            distribute.merge(f.eligible, f.total(), Integer::sum);
            if (f.held > 0) {
                f.retired = waiting.computeIfAbsent(f.eligible, ignored -> new Distribution());
                f.retired.pendingFunds++;
                f.free = f.frozen = 0;
            }
        }
        pools.remove(before.id);
        Set<UUID> roster = Set.copyOf(before.members);
        for (UUID member : before.members) {
            Account a = account(member);
            int take = split(a);
            distribute.merge(roster, a.total(), Integer::sum);
            personal(a, take);
        }
        int unallocated = 0;
        for (var entry : distribute.entrySet()) {
            Set<UUID> members = entry.getKey();
            int amount = entry.getValue();
            int slice = members.isEmpty() ? 0 : amount / members.size();
            Distribution deferred = waiting.get(members);
            if (deferred != null && !members.isEmpty()) {
                deferred.residue = amount % members.size();
                amount -= deferred.residue;
            }
            for (UUID member : members) {
                if (!roster.contains(member)) continue;
                Account a = account(member);
                int given = Math.min(slice, Math.max(0, CAPACITY - a.total() - a.held));
                personal(a, a.total() + given);
                amount -= given;
            }
            unallocated += amount;
        }
        dirty.run();
        return unallocated;
    }

    // A second payment can make space before the outer use finishes. Give that space to
    // earlier rewards first so a rollback cannot transfer their ownership to a later earner.
    private void admitPending(Group group) {
        if (pending.isEmpty() || group.members.isEmpty()) return;
        Balance b = balance(group, group.members.get(0));
        int space = b.capacity - b.available - reserved(group);
        for (var it = pending.iterator(); space > 0 && it.hasNext();) {
            Reward reward = it.next();
            if (!group.members.contains(reward.owner)) continue;
            it.remove();
            if (!reward.companion && !wearing(reward.owner)) continue;
            account(reward.owner).free++;
            space--;
        }
    }

    private void settle(Group group, boolean refund) {
        if (refund) resize(group, false);
        if (pending.isEmpty()) return;
        admitPending(group);
        int remaining = reserved(group);
        for (var it = pending.iterator(); it.hasNext();) {
            if (group.members.contains(it.next().owner) && remaining-- <= 0) it.remove();
        }
    }

    /** Returned pooled shares still belong to their original eligible members, even after disbanding. */
    private void settleRetired(Fund fund) {
        if (fund.held > 0 || fund.eligible.isEmpty()) return;
        Distribution deferred = fund.retired;
        deferred.residue += fund.total();
        fund.free = fund.frozen = 0;
        if (--deferred.pendingFunds != 0) return;
        int slice = deferred.residue / fund.eligible.size();
        for (UUID member : fund.eligible) {
            Account a = account(member);
            int given = Math.min(slice, Math.max(0, CAPACITY - a.total() - a.held));
            if (given == 0) continue;
            // Admit this late arrival last, just like join(). A full new team keeps all of its
            // existing free shares, even if the refund recipient joined before the other members.
            Group current = changedGroups.getOrDefault(member, Group.solo(member));
            int free = Math.min(given, creditRoom(current, balance(current, member)).immediate);
            a.free += free;
            a.frozen += given - free;
        }
    }

    public int credit(Group group, UUID user, int requested) {
        return credit(group, user, requested, false);
    }

    /** Only the actor must qualify for earning. The owner still contributes exactly their own capacity. */
    int companionCredit(Group group, UUID user, int requested) {
        return credit(group, user, requested, true);
    }

    private record Room(int immediate, int deferred) {}

    private Room creditRoom(Group group, Balance balance) {
        int vacant = Math.max(0, balance.capacity - balance.available);
        int immediate = Math.max(0, vacant - reserved(group));
        int deferred = vacant - immediate;
        for (Reward reward : pending) if (group.members.contains(reward.owner)) deferred--;
        return new Room(immediate, Math.max(0, deferred));
    }

    boolean canCredit(Group group, Balance balance) {
        Room room = creditRoom(group, balance);
        return room.immediate > 0 || room.deferred > 0;
    }

    private int credit(Group group, UUID user, int requested, boolean companion) {
        if (requested <= 0 || !group.members.contains(user) || !companion && !wearing(user)) return 0;
        Room room = creditRoom(group, balance(group, user));
        int granted = Math.min(requested, room.immediate);
        // Only real, unclaimed reservations can defer earnings until the synchronous callback returns.
        int wait = Math.min(requested - granted, room.deferred);
        for (int i = 0; i < wait; i++) pending.addLast(new Reward(user, companion));
        if (granted <= 0) return 0;
        account(user).free += granted;
        dirty.run();
        return granted;
    }

    public int exchange(Group group, UUID user, long now, int maxCoins) {
        Balance b = balance(group, user);
        int coins = Math.min(Math.min(EXCHANGE_LIMIT, maxCoins), b.own / EXCHANGE_RATE);
        if (coins <= 0 || now < b.exchangeUntil || !visible(user)) return 0;
        account(user).free -= coins * EXCHANGE_RATE;
        admitPending(group);
        for (UUID member : group.members) account(member).exchange = now + EXCHANGE_INTERVAL;
        dirty.run();
        return coins;
    }

    public boolean canPay(Group group, UUID user, boolean active, long now, int guaranteed) {
        if (!wearing(user)) return false;
        Balance b = balance(group, user);
        if (active) return b.active && b.available >= ACTIVE_COST;
        return b.passive && now >= clock(user, "enhance") && b.available >= PASSIVE_COST
                && Math.min(b.capacity, (long) b.available - PASSIVE_COST + Math.max(0, guaranteed)) >= RESERVE;
    }

    /** Call before crediting the guaranteed same-action income. Never borrows that income. */
    public boolean pay(Group group, UUID user, boolean active, long now, int guaranteed) {
        if (!canPay(group, user, active, now, guaranteed)) return false;
        debit(group, user, active ? ACTIVE_COST : PASSIVE_COST, null);
        admitPending(group);
        if (!active) account(user).clocks.put("enhance", now + PASSIVE_INTERVAL);
        dirty.run();
        return true;
    }

    /** A synchronous card can itself spend Tokens. Hold the exact payer shares until the use succeeds. */
    public final class Reservation implements AutoCloseable {
        private final Group group;
        private final Map<Share, Integer> amounts = new IdentityHashMap<>();
        private boolean closed;
        private Reservation(Group group) {
            this.group = group;
            reservations++;
        }

        public void commit() { finish(true); }
        @Override public void close() { finish(false); }

        private void finish(boolean commit) {
            if (closed) return;
            closed = true;
            amounts.forEach((share, amount) -> {
                // Split a partially frozen/discarded reservation by outcome, independently of close order.
                // A commit consumes spendable shares first, then discarded, then frozen.
                // A rollback discards heldDiscarded first, restores heldFrozen to frozen, then free.
                if (commit) {
                    int fromFree = Math.min(amount, share.occupied());
                    int rem = amount - fromFree;
                    int fromDiscarded = Math.min(rem, share.heldDiscarded);
                    int fromFrozen = Math.min(rem - fromDiscarded, share.heldFrozen);
                    share.held -= amount;
                    share.heldDiscarded -= fromDiscarded;
                    share.heldFrozen -= fromFrozen;
                } else {
                    int fromDiscarded = Math.min(amount, share.heldDiscarded);
                    int fromFrozen = Math.min(amount - fromDiscarded, share.heldFrozen);
                    share.held -= amount;
                    share.heldDiscarded -= fromDiscarded;
                    share.heldFrozen -= fromFrozen;
                    share.frozen += fromFrozen;
                    share.free += amount - fromDiscarded - fromFrozen;
                }
            });
            for (Share share : amounts.keySet()) {
                if (share instanceof Fund fund && fund.retired != null) settleRetired(fund);
            }
            if (changedGroups.isEmpty()) {
                settle(group, !commit);
            } else {
                // Several departures can replace every original member while a reservation
                // is open. The remaining wallet still owns its deferred rewards.
                var current = new LinkedHashSet<>(changedGroups.values());
                for (UUID member : group.members) current.add(changedGroups.getOrDefault(member, group));
                for (Group actual : current) settle(actual, true);
            }
            if (--reservations == 0) {
                changedGroups.clear();
                pending.clear();
            }
            var pool = pools.get(group.id);
            if (pool != null) {
                pool.removeIf(f -> f.total() == 0 && f.held == 0);
                if (pool.isEmpty()) pools.remove(group.id);
            }
            dirty.run();
        }
    }

    public Reservation reserveActive(Group group, UUID user, long now) {
        if (!canPay(group, user, true, now, 0)) return null;
        var hold = new Reservation(group);
        debit(group, user, ACTIVE_COST, hold);
        return hold;
    }

    int companionBudget(UUID user) { return account(user).companionBudget; }

    void companionBudget(UUID user, int remaining) {
        if (remaining < 0) throw new IllegalArgumentException("Negative Token budget");
        Account owner = account(user);
        if (owner.companionBusy) throw new IllegalStateException("An enhancement is already pending");
        if (remaining != owner.companionBudget) {
            owner.companionBudget = remaining;
            dirty.run();
        }
    }

    boolean canEnhanceCompanion(Group group, UUID user, boolean active, long now) {
        return canEnhanceCompanion(group, user, active, now, 0);
    }

    /** Companion enhancements follow the owner's active/passive switches and spending rules. */
    boolean canEnhanceCompanion(Group group, UUID user, boolean active, long now, int guaranteed) {
        if (!group.members.contains(user)) return false;
        Account owner = account(user);
        if (owner.companionBusy) return false;
        Balance b = balance(group, user);
        if (active) return b.active && b.available >= ACTIVE_COST;
        return b.passive && now >= clock(user, "enhance") && b.available >= PASSIVE_COST
                && Math.min(b.capacity, (long) b.available - PASSIVE_COST + Math.max(0, guaranteed)) >= RESERVE;
    }

    boolean enhanceCompanion(Group group, UUID user, boolean active, long now,
                             java.util.function.BooleanSupplier effect, java.util.function.Supplier<Group> current) {
        return enhanceCompanion(group, user, active, now, 0, effect, current);
    }

    /** Debits under the owner's normal spending rules (own pool first, then party funds/apportionment). */
    boolean enhanceCompanion(Group group, UUID user, boolean active, long now, int guaranteed,
                             java.util.function.BooleanSupplier effect, java.util.function.Supplier<Group> current) {
        if (!canEnhanceCompanion(group, user, active, now, guaranteed)) return false;
        Account owner = account(user);
        int cost = active ? ACTIVE_COST : PASSIVE_COST;
        owner.companionBusy = true;
        try (var hold = new Reservation(group)) {
            debit(group, user, cost, hold);
            // Effects can replace the actor (e.g. cross-dimension teleport). A successful callback
            // commits the original payer, even if the old entity can no longer be resolved.
            if (!effect.getAsBoolean()) return false;
            hold.commit();
            if (!active) setClock(user, "enhance", now + PASSIVE_INTERVAL);
            return true;
        } finally {
            owner.companionBusy = false;
            Group actual = current.get();
            if (!group.equals(actual)) resize(actual, false);
        }
    }

    private static void take(Share share, int amount, Reservation hold) {
        if (amount == 0) return;
        share.free -= amount;
        if (hold != null) {
            share.held += amount;
            hold.amounts.merge(share, amount, Integer::sum);
        }
    }

    private void debit(Group group, UUID user, int due, Reservation hold) {
        Account owner = account(user);
        int take = Math.min(due, owner.free);
        take(owner, take, hold);
        due -= take;
        if (due > 0 && pools.containsKey(group.id)) {
            var it = funds(group).iterator();
            while (it.hasNext() && due > 0) {
                Fund f = it.next();
                take = Math.min(due, f.free);
                take(f, take, hold);
                due -= take;
                if (f.total() == 0 && f.held == 0) it.remove();
            }
            if (funds(group).isEmpty()) pools.remove(group.id);
        }
        if (due > 0) apportion(group, user, due, hold);
    }

    private record Remainder(UUID id, long value) {}

    private void apportion(Group group, UUID user, int due, Reservation hold) {
        int total = balance(group, user).available;
        var fractions = new ArrayList<Remainder>();
        int left = due;
        for (UUID member : group.members) {
            Account a = accounts.get(member);
            if (member.equals(user) || a == null || a.free == 0) continue;
            long numerator = (long) due * a.free;
            int whole = (int) (numerator / total);
            take(a, whole, hold);
            left -= whole;
            fractions.add(new Remainder(member, numerator % total));
        }
        fractions.sort(Comparator.comparingLong(Remainder::value).reversed().thenComparing(Remainder::id));
        for (int i = 0; i < left; i++) take(account(fractions.get(i).id), 1, hold);
    }

    public static int crossedEights(int before, int roll) {
        return (Math.max(0, before) % 8 + Math.max(0, roll)) / 8;
    }
}
