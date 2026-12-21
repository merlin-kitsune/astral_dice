package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.starengine.api.astral.EntityActions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class ActorCardRoundTest {
    private ActorCardRoundTest() {}
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void run() {
        int cases = 0;
        for (int fixed = 0; fixed <= 12; fixed++) {
            for (int bonus = 0; bonus <= 12; bonus++) {
                for (int played = 0; played <= 9; played++) {
                    var live = ActorCardRound.view(played, 100, 99, fixed, bonus);
                    int max = Math.min(AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS, 1 + fixed + bonus);
                    check(live.maximum() == max && live.full() == (played >= max), "burst cap");
                    check(live.remainingTicks() == 1 && live.played() == played, "time and count");
                    var expired = ActorCardRound.view(played, 100, 100, fixed, bonus);
                    check(expired.played() == 0 && !expired.full() && expired.remainingTicks() == 0
                            && expired.maximum() == Math.min(9, 1 + fixed), "round boundary");
                    cases++;
                }
            }
        }
        check(ActorCardRound.keepsGrant(0, 50), "grant before first play");
        check(ActorCardRound.keepsGrant(51, 50), "grant during round");
        check(!ActorCardRound.keepsGrant(50, 50), "grant expires with round");
        check(!ActorCardRound.keepsGrant(49, 50), "expired grant");
        for (var reason : EntityActions.Reason.values()) {
            var result = new EntityActions.Result(reason, 0, 0);
            check(result.ready() == (reason == EntityActions.Reason.READY), "preview");
            check(result.committed() == (reason == EntityActions.Reason.APPLIED
                    || reason == EntityActions.Reason.SCHEDULED), "committed");
        }
        var pos = new BlockPos.MutableBlockPos(2, 3, 4);
        var target = EntityActions.Target.at(pos, Direction.UP);
        pos.set(8, 9, 10);
        check(target.block().equals(new BlockPos(2, 3, 4)), "mutable block copied");
        try {
            EntityActions.Target.at(pos, null);
            throw new AssertionError("missing face");
        } catch (NullPointerException expected) {
            // A block without its clicked face cannot be authorized.
        }
        System.out.println("PASS actor card API: " + cases + " round boundaries, explicit target and outcome invariants");
    }
}
