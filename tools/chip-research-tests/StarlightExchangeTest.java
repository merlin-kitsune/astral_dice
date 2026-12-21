package com.merlinkitsune.astral_dice.shop;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static com.merlinkitsune.astral_dice.resource.ResourceConversion.STARLIGHT_PER_COIN;

final class StarlightExchangeTest {
    private StarlightExchangeTest() {}
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("starlight allocation");
    }

    static void run() {
        var owner = UUID.randomUUID();
        var a = UUID.randomUUID();
        var b = UUID.randomUUID();
        var balances = new LinkedHashMap<UUID, Integer>();
        int cases = 0;
        for (int own = 0; own <= 20; own++) {
            for (int first = 0; first <= 20; first++) {
                for (int second = 0; second <= 20; second++) {
                    ++cases;
                    balances.put(owner, own);
                    balances.put(a, first);
                    balances.put(b, second);
                    int total = own + first + second;
                    var plan = StarlightExchange.plan(balances, 99);
                    check(plan.isEmpty() == (total < STARLIGHT_PER_COIN));
                    if (plan.isEmpty()) continue;
                    var quote = plan.get();
                    check(quote.cycle() == 99 && quote.coins() == total / STARLIGHT_PER_COIN);
                    int remaining = quote.coins() * STARLIGHT_PER_COIN;
                    int index = 0;
                    for (var entry : balances.entrySet()) {
                        var source = quote.sources().get(index++);
                        check(source.holder().equals(entry.getKey()) && source.balance() == entry.getValue());
                        check(source.debit() == Math.min(remaining, entry.getValue()));
                        remaining -= source.debit();
                    }
                    check(remaining == 0 && !quote.equals(StarlightExchange.plan(balances, 100).orElseThrow()));
                }
            }
        }
        check(StarlightExchange.plan(Map.of(owner, -1, a, 8), 0).isEmpty());
        check(StarlightExchange.plan(Map.of(owner, Integer.MAX_VALUE, b, 1), 0).isEmpty());
        System.out.println("PASS starlight exchange: " + cases + " selections, owner first, remainder, stale cycle and overflow");
    }
}
