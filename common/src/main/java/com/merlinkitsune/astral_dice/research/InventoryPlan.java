package com.merlinkitsune.astral_dice.research;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

/** One indivisible terminal bill or reward. The caller supplies the platform's item/component comparison. */
final class InventoryPlan<T> {
    record Slot<T>(T sample, int count, boolean reserved) {}
    private final List<Slot<T>> initial;
    private final List<Slot<T>> result;
    private final BiPredicate<T, T> same;
    private boolean closed;

    InventoryPlan(List<Slot<T>> contents, BiPredicate<T, T> same) {
        initial = List.copyOf(contents);
        result = new ArrayList<>(initial);
        this.same = same;
    }

    boolean take(T item, int amount) {
        if (closed || amount <= 0) return fail();
        for (int i = 0; i < result.size() && amount > 0; i++) {
            Slot<T> slot = result.get(i);
            if (slot.reserved || slot.count <= 0 || !same.test(slot.sample, item)) continue;
            int taken = Math.min(amount, slot.count);
            result.set(i, new Slot<>(slot.sample, slot.count - taken, false));
            amount -= taken;
        }
        return amount == 0 || fail();
    }

    /** Merge first, then fill empty slots. Later rewards see everything reserved by earlier ones. */
    boolean give(T item, int amount, int limit) {
        if (closed || amount <= 0 || limit <= 0) return fail();
        for (int pass = 0; pass < 2 && amount > 0; pass++) {
            for (int i = 0; i < result.size() && amount > 0; i++) {
                Slot<T> slot = result.get(i);
                if (slot.reserved || (slot.count == 0) != (pass == 1)) continue;
                if (pass == 0 && !same.test(slot.sample, item)) continue;
                int accepted = Math.min(amount, Math.max(0, limit - slot.count));
                if (accepted == 0) continue;
                result.set(i, new Slot<>(pass == 0 ? slot.sample : item, slot.count + accepted, false));
                amount -= accepted;
            }
        }
        return amount == 0 || fail();
    }

    private boolean fail() {
        closed = true;
        return false;
    }

    boolean commit(BiPredicate<Integer, Slot<T>> unchanged, BiConsumer<Integer, Slot<T>> write) {
        if (closed) return false;
        closed = true;
        for (int i = 0; i < result.size(); i++) {
            Slot<T> before = initial.get(i);
            if ((before.reserved || before != result.get(i)) && !unchanged.test(i, before)) return false;
        }
        for (int i = 0; i < result.size(); i++) {
            if (initial.get(i) != result.get(i)) write.accept(i, result.get(i));
        }
        return true;
    }
}
