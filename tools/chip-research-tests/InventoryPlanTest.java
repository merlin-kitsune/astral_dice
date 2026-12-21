package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.InventoryPlan.Slot;

import java.util.ArrayList;
import java.util.List;

final class InventoryPlanTest {
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("terminal inventory plan");
    }

    private static Slot<String> slot(String value, int count) { return new Slot<>(value, count, false); }

    static void run() {
        // Treat component-bearing stacks as distinct keys, as ResearchPlatform.same does.
        var terminal = new Slot<>("iron", 1, true);
        var original = List.of(terminal, slot("iron:named", 12), slot("empty", 0), slot("iron", 59), slot("iron", 61));
        var result = new ArrayList<>(original);
        var merge = new InventoryPlan<>(original, String::equals);
        check(merge.give("iron", 6, 64));
        check(merge.give("iron", 4, 64));
        check(merge.commit((i, old) -> old == original.get(i), result::set));
        check(result.get(0) == terminal && result.get(1) == original.get(1));
        check(result.get(2).equals(slot("iron", 2)) && result.get(3).count() == 64 && result.get(4).count() == 64);
        check(!merge.commit((i, old) -> true, (i, s) -> { throw new AssertionError("double commit"); }));

        var stale = new InventoryPlan<>(original, String::equals);
        check(stale.take("iron", 70));
        check(!stale.commit((i, old) -> i != 4, (i, s) -> { throw new AssertionError("stale slot wrote a prefix"); }));
        var moved = new InventoryPlan<>(original, String::equals);
        check(moved.give("torch", 1, 64));
        check(!moved.commit((i, old) -> !old.reserved(), (i, s) -> { throw new AssertionError("moved terminal"); }));

        var full = new InventoryPlan<>(original, String::equals);
        check(full.give("book", 1, 1));
        check(!full.give("other", 1, 16));
        check(!full.commit((i, old) -> true, (i, s) -> { throw new AssertionError("partial reward"); }));
        var bill = new InventoryPlan<>(original, String::equals);
        check(bill.take("iron", 120));
        check(!bill.take("iron", 1));
        check(!bill.commit((i, old) -> true, (i, s) -> { throw new AssertionError("partial bill"); }));
        int cases = 0;
        for (int limit : new int[]{1, 16, 64}) for (int free = 0; free <= 35; free++) {
            for (int qty = 1; qty <= 36; qty++) {
                int amount = qty * limit;
                var inventory = new ArrayList<Slot<String>>();
                inventory.add(terminal);
                for (int i = 1; i <= 35; i++) inventory.add(i <= free ? slot("empty", 0) : slot("iron", limit));
                var plan = new InventoryPlan<>(inventory, String::equals);
                check(plan.give("iron", amount, limit) == (qty <= free));
                boolean submitted = plan.commit((i, old) -> old == inventory.get(i), inventory::set);
                check(submitted == (qty <= free));
                check(inventory.get(0) == terminal);
                check(inventory.stream().skip(1).mapToInt(Slot::count).sum()
                        == (35 - free) * limit + (submitted ? amount : 0));
                var pay = new InventoryPlan<>(inventory, String::equals);
                int balance = (35 - free) * limit + (submitted ? amount : 0);
                check(pay.take("iron", amount) == (amount <= balance));
                check(pay.commit((i, old) -> true, inventory::set) == (amount <= balance));
                check(inventory.get(0) == terminal);
                check(inventory.stream().skip(1).mapToInt(Slot::count).sum() == balance - (amount <= balance ? amount : 0));
                cases++;
            }
        }
        System.out.println("PASS terminal inventory: " + cases + " give/pay pairs, components, split, capacity, stale and replay");
    }
}
