package com.merlinkitsune.astral_dice.item.chip;

import java.util.OptionalInt;

/** Equality is insufficient for a live Curios slot. Check replacements, removal, reconnect and revocation. */
public final class CompanionChipTest {
    public static void run() {
        var slots = new CompanionChips.Slots<String>();
        String original = new String("chip");
        String copy = new String("chip");
        if (slots.same(0, original)) throw new AssertionError("unverified stack");
        slots.remember(0, original);
        if (!slots.same(0, original) || slots.same(0, copy) || slots.same(1, original))
            throw new AssertionError("offline replacement");
        for (int mask = 0; mask < 32; mask++) {
            var online = OptionalInt.of(mask);
            if (!slots.changed(online, true) || slots.changed(online, true)
                    || !slots.changed(OptionalInt.empty(), true) || slots.changed(OptionalInt.empty(), true)
                    || !slots.changed(online, true) || !slots.changed(online, false)
                    || slots.changed(online, false) || !slots.same(0, original))
                throw new AssertionError("permission transition " + mask);
        }
        slots.remember(0, copy);
        if (!slots.same(0, copy) || slots.same(0, original)) throw new AssertionError("replaced");
        slots.remember(0, null);
        if (slots.same(0, copy)) throw new AssertionError("reinserted");
        System.out.println("PASS companion chips: live slot identity and 32 permission masks on disconnect and return");
    }
}
