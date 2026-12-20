package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.api.party.PartyApi.Team;

import java.util.*;

/** Unit checks for separate personal vs party investigation stage tracking. */
public final class InvestigationProgressTest {
    private static final UUID P1 = new UUID(0, 100);
    private static final UUID A = new UUID(0, 1);
    private static final UUID B = new UUID(0, 2);
    private static final UUID C = new UUID(0, 3);

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static void eq(Object actual, Object expected, String msg) {
        if (!Objects.equals(actual, expected)) {
            throw new AssertionError(msg + ": got " + actual + ", wanted " + expected);
        }
    }

    public static void main(String[] ignored) {
        checkReservations();
        int[] dirties = {0};
        InvestigationProgress ip = new InvestigationProgress();
        ip.attach(() -> dirties[0]++);

        // Empty party defaults to 1
        eq(ip.teamStage(P1), 1, "empty team stage");
        check(!ip.hasDetective(P1), "empty party has no detective");

        // Two detectives with separate personal stages share the highest team stage
        check(ip.syncDetective(P1, A, 3), "sync A=3 marks dirty");
        check(!ip.syncDetective(P1, A, 3), "duplicate sync A=3 no dirty");
        check(ip.syncDetective(P1, B, 1), "sync B=1 marks dirty");
        eq(ip.teamStage(P1), 3, "team stage equals max(3, 1)");
        check(ip.hasDetective(P1), "party has detectives");

        // Updating B to 2 keeps team stage at 3; updating B to 4 raises team stage to 4
        check(ip.syncDetective(P1, B, 2), "sync B=2");
        eq(ip.teamStage(P1), 3, "team stays 3 when B rises to 2");
        check(ip.syncDetective(P1, B, 4), "sync B=4");
        eq(ip.teamStage(P1), 4, "team rises to 4 when B hits 4");

        // Clamping out-of-range values
        ip.syncDetective(P1, B, 99);
        eq(ip.teamStage(P1), 4, "stage clamped to max 4");
        ip.syncDetective(P1, B, -5);
        eq(ip.teamStage(P1), 3, "B clamped to 1, team falls back to A=3");

        // Non-detective C leaving returns C in removedMembers without emptying party
        Team beforeABC = new Team(P1, "Alpha", 0, A, List.of(A, B, C));
        Team afterAB = new Team(P1, "Alpha", 0, A, List.of(A, B));
        var leaveC = ip.onRosterChange(beforeABC, afterAB);
        eq(leaveC.removedMembers(), List.of(C), "C returned for personal reset");
        eq(leaveC.emptiedParties(), Set.of(), "party still has detectives");
        eq(ip.teamStage(P1), 3, "team remains 3 after C leaves");

        // Detective A leaving drops team stage to remaining detective B (clamped 1)
        Team afterB = new Team(P1, "Alpha", 0, B, List.of(B));
        var leaveA = ip.onRosterChange(afterAB, afterB);
        eq(leaveA.removedMembers(), List.of(A), "A returned for personal reset");
        eq(leaveA.emptiedParties(), Set.of(), "B still registered");
        eq(ip.teamStage(P1), 1, "team stage equals B=1");

        // Raise B to 2, then unequip last detective B -> empties party & resets team to 1
        ip.syncDetective(P1, B, 2);
        eq(ip.teamStage(P1), 2, "B raised to 2");
        check(ip.removeDetective(P1, B), "removing last detective returns true");
        eq(ip.teamStage(P1), 1, "team stage resets to 1");
        check(!ip.hasDetective(P1), "party entry removed");

        // Disband clears last detective and marks party emptied
        ip.syncDetective(P1, A, 4);
        var disband = ip.onRosterChange(new Team(P1, "Alpha", 0, A, List.of(A)), null);
        eq(disband.removedMembers(), List.of(A), "disband returns all members");
        eq(disband.emptiedParties(), Set.of(P1), "disband marks party emptied");
        eq(ip.teamStage(P1), 1, "disbanded team resets to 1");

        // Offline reset queue
        ip.deferReset(B);
        check(ip.consumePendingReset(B), "pending reset consumed once");
        check(!ip.consumePendingReset(B), "pending reset idempotent");
        check(dirties[0] >= 8, "dirty callback fired across mutations");

        System.out.println("INVESTIGATION_PROGRESS_TEST: PASS dirties=" + dirties[0]);
    }

    private static void checkReservations() {
        var q = new InvestigationQueue();
        var original = q.membership(A);
        var peer = q.membership(B);
        check(original == q.membership(A), "stable participant identity");
        var provider = original.provider();
        q.unequip(A);
        check(!provider.valid() && original.valid(), "unequipping does not leave the party");
        check(original.provider().valid(), "new equipment can provide a new stage");
        q.cancel(A);
        check(!original.valid() && peer.valid(), "only the departing player is invalidated");
        check(q.membership(A).valid() && original != q.membership(A), "rejoining cannot revive old cards");
        var burst = new ArrayList<InvestigationQueue.Ticket>();
        for (int i = 1; i <= 5; ++i) {
            var hit = q.reserve(A, 1, 1);
            burst.add(hit);
            eq(hit.tier(), Math.min(4, i), "consecutive kills");
            eq(hit.ready(1), i == 1, "only the first reservation can commit");
        }
        int personal = 1;
        for (var hit : burst) {
            try (hit) {
                check(hit.ready(personal), "settle in order");
                personal = hit.nextPersonal();
                hit.complete();
                check(!hit.ready(personal), "cannot commit the same hit twice");
            }
        }
        eq(personal, 4, "stage cap");

        var shared = q.reserve(A, 1, 4);
        eq(shared.tier(), 4, "shared stage displayed");
        eq(shared.nextPersonal(), 2, "personal advances independently");
        var dependent = q.reserve(A, 1, 4);
        var other = q.reserve(B, 2, 2);
        shared.close();
        check(!dependent.ready(2), "failed predecessor invalidates the burst");
        check(other.ready(2), "failures are owner-local");
        check(!other.ready(1), "unexpected personal reset blocks settlement");
        q.cancel(B);
        var fresh = q.reserve(B, 1, 1);
        other.close();
        check(!other.ready(2) && fresh.ready(1), "old callback cannot cancel new cards");
        q.cancel(B);
        q.cancel(A);
    }
}
