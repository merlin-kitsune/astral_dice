package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.starengine.api.astral.GlobalEventAccess.Offer;
import com.merlinkitsune.starengine.api.astral.GlobalEventAccess.Option;
import com.merlinkitsune.starengine.api.astral.event.AstralEventPolarity;
import java.util.ArrayList;
import java.util.List;

public final class EventOfferTest {
    public static void run() {
        var id = java.util.UUID.randomUUID();
        for (boolean online : new boolean[]{false, true}) {
            var event = new AstralEventSystem();
            int[] grants = {0, 0};
            event.rewardCompanion(id, online, () -> grants[0]++, () -> grants[1]++);
            event.rewardCompanion(id, !online, () -> grants[0]++, () -> grants[1]++);
            if (grants[0] != (online ? 1 : 0) || grants[1] != 1) throw new AssertionError("personal event reward");
        }
        System.out.println("PASS event rewards: live account, missing account, repeat and independent events");
        var option = new Option("test:event", "name", AstralEventPolarity.POSITIVE, 1200);
        var source = new ArrayList<>(List.of(option, option));
        var offer = new Offer(99, 300, source);
        source.clear();
        int cases = 0;
        for (int index = -1; index < 4; index++) {
            for (long token = 98; token <= 100; token++) {
                for (long time = 298; time <= 302; time++) {
                    boolean expected = token == 99 && (index == 0 || index == 1) && time < 300;
                    if (GlobalEventService.available(offer, time) != (time < 300))
                        throw new AssertionError("expired chooser must await the scheduled fallback");
                    if (GlobalEventService.selectable(offer, token, index, time) != expected)
                        throw new AssertionError("illegal or expired selection");
                    cases++;
                }
            }
        }
        System.out.println("PASS event offer: " + cases + " token, index and expiry combinations");
    }
}
