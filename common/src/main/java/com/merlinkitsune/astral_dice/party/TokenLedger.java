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
        int free, frozen, held; // held is scoped to a synchronous card use, never persisted
        int total() { return free + frozen; }
        int move(int limit, boolean freeze) {
            int n = Math.min(limit, freeze ? free : frozen);
            free += freeze ? -n : n;
            frozen += freeze ? n : -n;
            return limit - n;
        }
    }
    static final class Fund extends Share {
        final Set<UUID> eligible;
        Fund(Collection<UUID> members) { eligible = new LinkedHashSet<>(members); }
    }
    public record Dragon(int scales, String previous, String pending, boolean paidRound) {
        public static final Dragon EMPTY = new Dragon(0, "", "", false);
    }

    static final class Account extends Share {
        Dragon dragon = Dragon.EMPTY;
        boolean wearing;
        boolean active = true, passive = true;
        int equipment;
        long joined, generation, exchange;
        final Map<String, Long> clocks = new HashMap<>();
    }

    final Map<UUID, Account> accounts = new LinkedHashMap<>();
    final Map<UUID, List<Fund>> pools = new LinkedHashMap<>();
    private Runnable dirty = () -> {};
    private long sequence;

    // Space occupied by an in-flight payment is not a real vacancy until that payment commits.
    // All uses are synchronous on the server thread. Preserve the original order of incoming rewards.
    private static final class Pending {
        int held;
        final Deque<UUID> rewards = new ArrayDeque<>();
    }
    private final Map<Group, Pending> pending = new HashMap<>();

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

    public long clock(UUID user, String key) { return account(user).clocks.getOrDefault(key, 0L); }

    public void setClock(UUID user, String key, long value) {
        if (clock(user, key) == value) return;
        if (value == 0) account(user).clocks.remove(key);
        else account(user).clocks.put(key, value);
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
            if (a.wearing) capacity += CAPACITY;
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
        if (present) admitPending(group);
        else if (!pending.isEmpty()) {
            Pending action = pending.get(group);
            if (action != null) action.rewards.removeIf(user::equals);
        }
        dirty.run();
    }

    // Called on capacity changes, never on a purchase or an ordinary deposit.
    private void resize(Group group, boolean grew) {
        if (group.members.isEmpty()) return;
        Balance state = balance(group, group.members.get(0));
        boolean freeze = state.available > state.capacity;
        if (!freeze && (!grew || state.frozen == 0)) return;
        int rest = Math.abs(state.available - state.capacity);
        var order = new ArrayList<Account>();
        for (UUID member : group.members) {
            Account a = accounts.get(member);
            if (a != null && a.total() > 0) order.add(a);
        }
        order.sort(Comparator.comparingLong(a -> a.joined));
        if (freeze) Collections.reverse(order);
        for (Account a : order) rest = a.move(rest, freeze);
        for (Fund f : funds(group)) rest = f.move(rest, freeze);
    }

    /** The member list already includes the entrant. Their carried balance is admitted last. */
    public void join(Group group, UUID user) {
        Account a = account(user);
        int incoming = a.total();
        a.free = a.frozen = 0;
        a.joined = ++sequence;
        a.generation++;
        if (a.wearing) resize(group, true);
        Balance others = balance(group, user);
        a.free = Math.min(incoming, Math.max(0, others.capacity - others.available));
        a.frozen = incoming - a.free;
        // Carry a running cooldown into the new pool. It cannot disappear on leave.
        if (others.exchangeUntil > 0)
            for (UUID member : group.members) account(member).exchange = others.exchangeUntil;
        dirty.run();
    }

    private static int split(Account a) {
        int take = Math.min(a.total(), CAPACITY);
        int first = Math.min(a.frozen, take);
        a.frozen -= first;
        a.free -= take - first;
        a.generation++;
        a.joined = 0;
        return take;
    }

    private static void personal(Account a, int take) {
        a.free = a.wearing ? take : 0;
        a.frozen = a.wearing ? 0 : take;
    }

    public void leave(Group after, UUID user) {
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
        resize(after, false);
        dirty.run();
    }

    /** Returns any indivisible or capacity-limited residue, never payable to the leader alone. */
    public int disband(Group before) {
        Map<Set<UUID>, Integer> distribute = new LinkedHashMap<>();
        for (Fund f : funds(before)) distribute.merge(f.eligible, f.total(), Integer::sum);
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
            for (UUID member : members) {
                if (!roster.contains(member)) continue;
                Account a = account(member);
                int given = Math.min(slice, CAPACITY - a.total());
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
        if (pending.isEmpty()) return;
        Pending action = pending.get(group);
        if (action == null || action.rewards.isEmpty()) return;
        Balance b = balance(group, action.rewards.getFirst());
        int space = b.capacity - b.available - action.held;
        while (space > 0 && !action.rewards.isEmpty()) {
            UUID user = action.rewards.removeFirst();
            if (!wearing(user)) continue;
            account(user).free++;
            space--;
        }
    }

    public int credit(Group group, UUID user, int requested) {
        if (requested <= 0 || !wearing(user)) return 0;
        Balance b = balance(group, user);
        Pending action = pending.isEmpty() ? null : pending.get(group);
        int space = b.capacity - b.available - (action == null ? 0 : action.held);
        int granted = Math.min(requested, Math.max(0, space));
        if (action != null) {
            int wait = Math.min(requested - granted, action.held - action.rewards.size());
            for (int i = 0; i < wait; i++) action.rewards.addLast(user);
        }
        if (granted <= 0) return 0;
        account(user).free += granted;
        dirty.run();
        return granted;
    }

    public int exchange(Group group, UUID user, long now, int maxCoins) {
        Balance b = balance(group, user);
        int coins = Math.min(Math.min(EXCHANGE_LIMIT, maxCoins), b.own / EXCHANGE_RATE);
        if (coins <= 0 || now < b.exchangeUntil || !wearing(user)) return 0;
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
        private Reservation(Group group) { this.group = group; }

        public void commit() { finish(true); }
        @Override public void close() { finish(false); }

        private void finish(boolean commit) {
            if (closed) return;
            closed = true;
            amounts.forEach((share, amount) -> {
                share.held -= amount;
                if (!commit) share.free += amount;
            });
            Pending action = pending.get(group);
            action.held -= ACTIVE_COST;
            if (!commit) resize(group, false);
            admitPending(group);
            while (action.rewards.size() > action.held) action.rewards.removeLast();
            if (action.held == 0) pending.remove(group);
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
        pending.computeIfAbsent(group, ignored -> new Pending()).held += ACTIVE_COST;
        return hold;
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
