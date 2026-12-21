package com.merlinkitsune.astral_dice.item.card;

public final class CardSettlementTest {
    private CardSettlementTest() {}

    // Outcomes include success, explicit rejection and exceptions thrown by an addon.
    private static boolean attempt(int outcome) {
        if (outcome < 0) throw new IllegalStateException("simulated inventory exception");
        return outcome == 1;
    }

    public static void run() {
        for (int flags = 0; flags < 8; flags++) {
            boolean report = CardSettlement.reports((flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0);
            if (report != (flags == 2 || flags == 4 || flags == 6))
                throw new AssertionError("copy, other recipient or event " + flags);
        }
        System.out.println("PASS card delivery: 8 giver, copy and audience combinations");
        int cases = 0;
        for (int first = -1; first <= 1; first++) {
            for (int second = -1; second <= 1; second++) {
                int original = first, inventory = second;
                int[] calls = new int[4];
                CardSettlement.refund(() -> { calls[0]++; return attempt(original); },
                        () -> { calls[1]++; return attempt(inventory); }, () -> calls[2]++, fault -> calls[3]++);
                int expectedErrors = (first < 0 ? 1 : 0) + (first != 1 && second < 0 ? 1 : 0);
                if (calls[0] != 1 || calls[1] != (first == 1 ? 0 : 1)
                        || calls[2] != (first == 1 || second == 1 ? 0 : 1) || calls[3] != expectedErrors)
                    throw new AssertionError("refund " + first + "/" + second);
                cases++;
            }
        }
        for (int amount = 0; amount <= 64; amount++) for (int space = 0; space <= 64; space++) {
            int[] room = {space};
            int inserted = CardSettlement.creativeUnits(amount, () -> room[0]-- > 0);
            if (inserted != Math.min(amount, space)) throw new AssertionError("overflow");
            cases++;
        }
        if (CardSettlement.improves(2, 60, false, 1, 1200)
                || CardSettlement.improves(1, -1, true, 1, 1200)
                || CardSettlement.improves(1, 1200, false, 1, 1200)
                || !CardSettlement.improves(1, 1199, false, 1, 1200)
                || !CardSettlement.improves(0, 2400, false, 1, 1200))
            throw new AssertionError("hidden effect, duration or strength");
        System.out.println("PASS card settlement: " + cases + " refund and creative inventory cases, 5 effect checks");
    }
}
