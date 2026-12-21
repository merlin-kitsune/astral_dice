package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.starengine.api.party.PartyApi.Relation;

public final class CompanionRivalTest {
    private CompanionRivalTest() {}

    public static void run() {
        int cases = 0;
        for (Relation relation : Relation.values()) {
            for (int flags = 0; flags < 4; flags++) {
                boolean friendlyFire = (flags & 1) == 1;
                boolean allies = (flags & 2) != 0;
                boolean allowed = TeamTargets.permittedWithoutOwner(relation, friendlyFire, allies);
                if (allowed != (relation == Relation.DECLARED && flags != 2))
                    throw new AssertionError("Missing owner " + relation + "/" + flags);
                cases++;
            }
        }
        System.out.println("PASS absent companion owners: " + cases + " party relations and vanilla team protections");
    }
}
