package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.party.PartyBook;
import com.merlinkitsune.starengine.party.PartyPersistence;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import java.util.*;

import static com.merlinkitsune.astral_dice.party.TokenLedger.*;

/** Runs against the real ledger, codecs and wire on each loader's own classpath. */
public final class TokenLedgerTest {
    static UUID id(long x) { return new UUID(0, x); }
    static final UUID A = id(1), B = id(2), C = id(3), D = id(4), TEAM = id(5);
    static final Group ABC = new Group(TEAM, List.of(A, B, C));
    static final Group BC = new Group(TEAM, List.of(B, C));
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    static void eq(Object want, Object got) {
        if (!Objects.equals(want, got)) throw new AssertionError(want + " != " + got);
    }
    static TokenLedger team() {
        TokenLedger t = new TokenLedger();
        for (UUID u : ABC.members()) {
            t.equip(Group.solo(u), u, true);
            t.join(ABC, u);
        }
        return t;
    }

    static void roundTrip() {
        PartyBook parties = new PartyBook();
        parties.create(B, 1);
        var old = PartyPersistence.CODEC.fieldOf("parties").codec().encodeStart(NbtOps.INSTANCE, parties).result().orElseThrow();
        PartySave restored = PartySave.CODEC.parse(NbtOps.INSTANCE, old).result().orElseThrow();
        eq(parties.id(B), restored.book().id(B));
        check(restored.credit().pending.isEmpty());
        restored.credit().sent(A, parties.id(B), B);
        restored.credit().pending.add(C);
        var snapshot = PartySave.CODEC.encodeStart(NbtOps.INSTANCE, restored).result().orElseThrow();
        var credit = PartySave.CODEC.parse(NbtOps.INSTANCE, snapshot).result().orElseThrow().credit();
        eq(B, credit.joined(A, parties.id(B)));
        check(credit.joined(A, parties.id(B)) == null && credit.pending.remove(C));
        credit.sent(A, parties.id(B), B);
        credit.prune(parties, 1);
        check(credit.senders.isEmpty());
        eq(0, restored.ledger().balance(BC, B).available());
        TokenLedger t = team();
        t.credit(ABC, A, 85);
        t.leave(BC, A);
        t.configure(B, true, false);
        t.equip(BC, C, false);
        t.setClock(B, "gift", 2048);
        Dragon history = new Dragon(3, "donut", "monster_laser", false);
        t.setDragon(B, history);
        check(t.markEquipment(B, 1 << 4));
        for (int i = 0; i < 4; i++) {
            var tag = PartySave.CODEC.encodeStart(NbtOps.INSTANCE, new PartySave(parties, t)).result().orElseThrow();
            t = PartySave.CODEC.parse(NbtOps.INSTANCE, tag).result().orElseThrow().ledger();
            check(!t.markEquipment(B, 1 << 4));
            eq(2048L, t.clock(B, "gift"));
            eq(history, t.dragon(B));
            var b = t.balance(BC, B);
            eq(30, b.available());
            eq(25, b.frozen());
            eq(55, b.pooled());
            check(!b.passive() && b.active());
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            try {
                var view = new TokenProtocol.View(B, t.generation(B), true, b);
                var req = new TokenProtocol.Request(TokenProtocol.Action.EXCHANGE, t.generation(B));
                view.write(buf);
                req.write(buf);
                eq(view, TokenProtocol.View.read(buf));
                eq(req, TokenProtocol.Request.read(buf));
                var permit = new AiSignals.Allowance(B, 2, 1210);
                var breath = new AiSignals.Breath(45, new net.minecraft.world.phys.Vec3(12.5, -7, 0),
                        new net.minecraft.world.phys.Vec3(4, 4.5, 5), 6, 12345);
                permit.write(buf);
                breath.write(buf);
                eq(permit, AiSignals.Allowance.read(buf));
                eq(breath, AiSignals.Breath.read(buf));
                eq(0, buf.readableBytes());
            } finally { buf.release(); }
        }
        t.equip(BC, C, true);
        check(t.pay(BC, B, true, 1, 0));
        eq(53, t.balance(BC, B).pooled());
    }

    static void transfers() {
        TokenLedger t = team();
        eq(85, t.credit(ABC, A, 85));
        eq(30, t.balance(ABC, A).takeHome());
        t.equip(ABC, C, false);
        eq(25, t.balance(ABC, A).frozen());
        check(t.pay(ABC, A, true, 1, 0));
        eq(58, t.balance(ABC, A).available());
        eq(2, t.credit(ABC, A, 3));
        eq(25, t.balance(ABC, A).frozen());
        t.equip(ABC, C, true);
        eq(85, t.balance(ABC, A).available());
        t.leave(BC, A);
        eq(55, t.balance(BC, B).pooled());
        eq(30, t.balance(Group.solo(A), A).own());
        t.join(ABC, A);
        eq(30, t.balance(ABC, A).own());
        eq(85, t.balance(ABC, A).available());
        eq(1, t.disband(ABC));
        eq(27, t.balance(Group.solo(B), B).own());
        eq(27, t.balance(Group.solo(C), C).own());
        eq(30, t.balance(Group.solo(A), A).own());

        t = team();
        t.credit(ABC, A, 90);
        t.equip(Group.solo(D), D, true);
        t.credit(Group.solo(D), D, 20);
        t.equip(Group.solo(D), D, false);
        Group four = new Group(TEAM, List.of(A, B, C, D));
        t.join(four, D);
        eq(20, t.balance(four, D).ownFrozen());
        eq(90, t.balance(four, A).available());
        t.leave(ABC, D);
        eq(20, t.balance(Group.solo(D), D).ownFrozen());
        t.equip(Group.solo(D), D, true);
        eq(20, t.balance(Group.solo(D), D).available());

        t = team();
        t.credit(ABC, A, 10);
        t.credit(ABC, B, 80);
        t.leave(BC, A);
        eq(60, t.balance(BC, B).available());
        eq(20, t.balance(BC, B).frozen());

        t = team();
        t.credit(ABC, A, 42);
        t.credit(ABC, B, 15);
        t.credit(ABC, C, 20);
        t.leave(BC, A);
        t.equip(Group.solo(D), D, true);
        t.credit(Group.solo(D), D, 10);
        Group bcd = new Group(TEAM, List.of(B, C, D));
        t.join(bcd, D);
        eq(0, t.disband(bcd));
        eq(21, t.balance(Group.solo(B), B).own());
        eq(26, t.balance(Group.solo(C), C).own());
        eq(10, t.balance(Group.solo(D), D).own());
    }

    static void payments() {
        TokenLedger t = team();
        t.credit(ABC, A, 7);
        t.credit(ABC, B, 30);
        eq(3, t.exchange(ABC, A, 1, 5));
        eq(1, t.balance(ABC, A).own());
        eq(30, t.balance(ABC, B).own());
        eq(0, t.exchange(ABC, B, 1200, 3));
        eq(3, t.exchange(ABC, B, 1201, 3));
        t.leave(BC, A);
        t.credit(Group.solo(A), A, 2);
        eq(0, t.exchange(Group.solo(A), A, 1202, 3));
        t = team();
        check(!t.pay(ABC, A, false, 0, 3));
        t.credit(ABC, A, 2);
        check(!t.pay(ABC, A, false, 0, 0));
        check(t.pay(ABC, A, false, 0, 1));
        t.credit(ABC, A, 1);
        check(!t.pay(ABC, A, false, 1199, 1));
        check(t.pay(ABC, A, false, 1200, 1));
        check(!t.pay(ABC, A, true, 1200, 2));
        eq(1, t.balance(ABC, A).own());
        for (int b = 0; b <= 20; b++) {
            for (int c = 0; c <= 20; c++) {
                t = team();
                t.credit(ABC, B, b);
                t.credit(ABC, C, c);
                boolean paid = t.pay(ABC, A, true, 0, 0);
                check(paid == (b + c >= 2));
                eq(b + c - (paid ? 2 : 0), t.balance(ABC, A).available());
                int fromB = b - t.balance(ABC, B).own();
                int fromC = c - t.balance(ABC, C).own();
                check(fromB >= 0 && fromB <= b && fromC >= 0 && fromC <= c);
                if (paid) eq((int) Math.round(2.0 * b / (b + c)), fromB);
            }
        }
        t = team();
        t.credit(ABC, B, 10);
        t.credit(ABC, C, 10);
        t.credit(ABC, A, 1);
        check(t.pay(ABC, A, true, 0, 0));
        eq(0, t.balance(ABC, A).own());
        eq(9, t.balance(ABC, B).own());
        eq(10, t.balance(ABC, C).own());
        eq(1, crossedEights(7, 2));
        eq(0, crossedEights(9, 3));
        eq(2, crossedEights(15, 10));
    }

    static void reservations() {
        TokenLedger t = team();
        t.credit(ABC, B, 1);
        t.credit(ABC, C, 1);
        // The only two Tokens are held before an extra effect card can cause nested damage.
        try (var h = t.reserveActive(ABC, A, 0)) {
            check(h != null);
            eq(0, t.balance(ABC, A).available());
            check(!t.pay(ABC, B, false, 0, 2));
            check(t.reserveActive(ABC, C, 0) == null);
        }
        eq(1, t.balance(ABC, B).own());
        eq(1, t.balance(ABC, C).own());
        try (var h = t.reserveActive(ABC, A, 0)) {
            check(h != null);
            h.commit();
        }
        eq(0, t.balance(ABC, A).available());
        t.credit(ABC, A, 31);
        t.leave(BC, A);
        t.credit(BC, B, 1);
        try (var h = t.reserveActive(BC, B, 1)) {
            check(h != null);
            eq(0, t.balance(BC, B).pooled());
        }
        eq(1, t.balance(BC, B).own());
        eq(1, t.balance(BC, B).pooled());
    }

    static void fullReservations() {
        TokenLedger t = team();
        eq(90, t.credit(ABC, A, 95));
        try (var h = t.reserveActive(ABC, A, 0)) {
            check(h != null);
            t.credit(ABC, B, 3);
            t.credit(ABC, C, 3);
        }
        eq(90, t.balance(ABC, A).available());
        eq(90, t.balance(ABC, A).own());
        eq(0, t.balance(ABC, B).own());
        eq(0, t.balance(ABC, C).own());
        eq(0, t.balance(ABC, A).frozen());
        try (var h = t.reserveActive(ABC, A, 0)) {
            check(h != null);
            t.credit(ABC, B, 1);
            t.credit(ABC, C, 2);
            h.commit();
        }
        eq(90, t.balance(ABC, A).available());
        eq(88, t.balance(ABC, A).own());
        eq(1, t.balance(ABC, B).own());
        eq(1, t.balance(ABC, C).own());

        // A genuinely vacant slot can accept a reward even if a concurrent use fails.
        t.pay(ABC, A, true, 1, 0);
        try (var h = t.reserveActive(ABC, A, 1)) {
            check(h != null);
            t.credit(ABC, B, 4);
        }
        eq(90, t.balance(ABC, A).available());
        eq(3, t.balance(ABC, B).own());
        try (var first = t.reserveActive(ABC, A, 2); var next = t.reserveActive(ABC, B, 2)) {
            check(first != null && next != null);
            t.credit(ABC, C, 6);
            next.commit();
        }
        eq(90, t.balance(ABC, A).available());
        eq(3, t.balance(ABC, C).own());

        t = team();
        t.credit(ABC, A, 90);
        try (var h = t.reserveActive(ABC, A, 3)) {
            check(h != null);
            t.credit(ABC, B, 2);
            check(t.pay(ABC, A, true, 3, 0));
            t.credit(ABC, C, 2);
        }
        eq(90, t.balance(ABC, A).available());
        eq(2, t.balance(ABC, B).own());
        eq(0, t.balance(ABC, C).own());
        try (var h = t.reserveActive(ABC, A, 4)) {
            check(h != null);
            t.credit(ABC, C, 2);
            eq(1, t.exchange(ABC, A, 4, 1));
        }
        eq(2, t.balance(ABC, C).own());
        eq(90, t.balance(ABC, A).available());

        // A delayed grant must still be eligible when the payment releases its slots.
        t = team();
        t.equip(ABC, C, false);
        t.credit(ABC, A, 60);
        try (var h = t.reserveActive(ABC, A, 5)) {
            check(h != null);
            t.credit(ABC, B, 1);
            t.credit(ABC, A, 1);
            t.equip(ABC, B, false);
            t.equip(ABC, C, true);
            h.commit();
        }
        eq(0, t.balance(ABC, B).own());
        eq(59, t.balance(ABC, A).available());
        eq(0, t.balance(ABC, A).frozen());
    }

    static void companions() {
        UUID maid1 = id(101), maid2 = id(102);
        TokenLedger t = team();
        t.equip(ABC, A, false);
        eq(0, t.credit(ABC, A, 2)); // the normal player still needs a sign
        eq(3, t.companionCredit(ABC, A, 3));
        eq(60, t.balance(ABC, A).capacity());
        eq(3, t.balance(ABC, A).own());
        eq(0, t.companionCredit(ABC, D, 3)); // invalid member
        // Follows owner active/passive switches instead of companionBudget.
        eq(0, t.companionBudget(A));
        check(t.canEnhanceCompanion(ABC, A, true, 10));
        t.configure(A, false, true);
        check(!t.canEnhanceCompanion(ABC, A, true, 10));
        check(!t.enhanceCompanion(ABC, A, true, 10, () -> true, () -> ABC));
        t.configure(A, true, false);
        check(!t.canEnhanceCompanion(ABC, A, false, 10));
        t.configure(A, true, true);
        eq(20, t.credit(ABC, B, 20));
        check(!t.enhanceCompanion(ABC, A, true, 10, () -> false, () -> ABC));
        eq(3, t.balance(ABC, A).own());
        try {
            t.enhanceCompanion(ABC, A, true, 10, () -> { throw new IllegalStateException(); }, () -> ABC);
            throw new AssertionError("unexpected callback success");
        } catch (IllegalStateException expected) {
            eq(3, t.balance(ABC, A).own());
        }
        check(t.enhanceCompanion(ABC, A, true, 10, () -> {
            check(!t.canEnhanceCompanion(ABC, A, true, 10));
            eq(1, t.balance(ABC, A).own());
            return true;
        }, () -> ABC));
        eq(1, t.balance(ABC, A).own());
        eq(20, t.balance(ABC, B).own());
        // Active enhancement can draw from teammate pool under owner rules.
        check(t.canEnhanceCompanion(ABC, A, true, 10));
        check(t.enhanceCompanion(ABC, A, false, 11, () -> true, () -> ABC));
        eq(0, t.balance(ABC, A).own());
        eq(20, t.balance(ABC, B).own());
        check(!t.canEnhanceCompanion(ABC, A, false, 12)); // shared enhance cooldown
        check(!t.canPay(ABC, A, false, 12, 0));
        check(t.canEnhanceCompanion(ABC, A, false, 11 + PASSIVE_INTERVAL));
        eq(40, t.companionCredit(ABC, A, Integer.MAX_VALUE));
        eq(0, t.companionCredit(ABC, A, 1));
        check(t.enhanceCompanion(ABC, A, true, 20, () -> {
            eq(0, t.companionCredit(ABC, A, 2));
            return true;
        }, () -> ABC));
        eq(40, t.balance(ABC, A).own()); // earned during a reservation at capacity

        // Solo owner not wearing AI sign: each companion contributes +30 capacity and makes wallet visible.
        TokenLedger solo = new TokenLedger();
        Group gs = Group.solo(A);
        check(!solo.visible(A));
        check(solo.equipCompanion(gs, A, maid1));
        check(!solo.equipCompanion(gs, A, maid1));
        check(solo.visible(A));
        eq(30, solo.balance(gs, A).capacity());
        eq(30, solo.companionCredit(gs, A, 35));
        check(solo.equipCompanion(gs, A, maid2));
        eq(60, solo.balance(gs, A).capacity());
        eq(20, solo.companionCredit(gs, A, 20));
        eq(50, solo.balance(gs, A).own());
        eq(2, solo.companionCount(A));
        eq(A, solo.companionOwnerOf(maid1));

        // NBT round-trip preserves companion capacity registrations.
        var tag = PartySave.TOKENS.encodeStart(NbtOps.INSTANCE, solo).result().orElseThrow();
        var restored = PartySave.TOKENS.parse(NbtOps.INSTANCE, tag).result().orElseThrow();
        eq(60, restored.balance(gs, A).capacity());
        eq(50, restored.balance(gs, A).own());
        check(restored.visible(A));
        eq(2, restored.companionCount(A));
        eq(3, restored.exchange(gs, A, 100, 3));
        eq(44, restored.balance(gs, A).own());

        // Unequipping one companion drops capacity 60 -> 30 and discards overflow directly (zero frozen).
        check(restored.unequipCompanion(gs, A, maid1));
        eq(30, restored.balance(gs, A).capacity());
        eq(30, restored.balance(gs, A).own());
        eq(0, restored.balance(gs, A).frozen());
        check(restored.visible(A));
        // Unequipping last companion drops capacity 30 -> 0 and clears remaining balance directly.
        check(restored.unequipCompanion(gs, A, maid2));
        eq(0, restored.balance(gs, A).capacity());
        eq(0, restored.balance(gs, A).own());
        eq(0, restored.balance(gs, A).frozen());
        check(!restored.visible(A));

        // Unequipping companion during an open reservation must discard without resurrecting on rollback or commit.
        for (boolean commit : new boolean[]{false, true}) {
            TokenLedger held = new TokenLedger();
            held.equipCompanion(gs, A, maid1);
            eq(30, held.companionCredit(gs, A, 30));
            check(commit == held.enhanceCompanion(gs, A, true, 0, () -> {
                check(held.unequipCompanion(gs, A, maid1));
                return commit;
            }, () -> gs));
            eq(0, held.balance(gs, A).capacity());
            eq(0, held.balance(gs, A).available());
            eq(0, held.balance(gs, A).frozen());
        }

        // Companion unequip inside a team discards excess from owner's share first without freezing teammates.
        TokenLedger teamComp = team();
        teamComp.equip(ABC, A, false);
        teamComp.equipCompanion(ABC, A, maid1); // A:+30, B:+30, C:+30 => 90
        eq(20, teamComp.companionCredit(ABC, A, 20));
        eq(30, teamComp.credit(ABC, B, 30));
        eq(30, teamComp.credit(ABC, C, 30));
        check(teamComp.unequipCompanion(ABC, A, maid1)); // cap 90 -> 60, occupied 80, excess 20
        eq(60, teamComp.balance(ABC, A).capacity());
        eq(0, teamComp.balance(ABC, A).own());
        eq(0, teamComp.balance(ABC, A).frozen());
        eq(30, teamComp.balance(ABC, B).own());
        eq(30, teamComp.balance(ABC, C).own());

        // Even a foreign callback that forces departure cannot carry a refund over the solo cap.
        for (boolean disband : new boolean[]{false, true}) {
            TokenLedger departing = team();
            departing.equip(ABC, A, false);
            eq(60, departing.companionCredit(ABC, A, 60));
            check(!departing.enhanceCompanion(ABC, A, true, 0, () -> {
                if (disband) departing.disband(ABC);
                else departing.leave(BC, A);
                return false;
            }, () -> Group.solo(A)));
            eq(0, departing.balance(Group.solo(A), A).own());
            eq(CAPACITY, departing.balance(Group.solo(A), A).ownFrozen());
            if (!disband) eq(30, departing.balance(BC, B).pooled());
        }
        // Changing the payer's gear during a committed effect cannot buy the effect for free.
        var used = team();
        eq(3, used.companionCredit(ABC, A, 3));
        check(used.enhanceCompanion(ABC, A, true, 0, () -> {
            used.equip(ABC, A, false);
            return true;
        }, () -> ABC));
        eq(1, used.balance(ABC, A).own());
        // Passive guaranteed income check matches player rules.
        TokenLedger guar = new TokenLedger();
        guar.equipCompanion(gs, A, maid1);
        eq(1, guar.companionCredit(gs, A, 1));
        check(!guar.canEnhanceCompanion(gs, A, false, 0, 0));
        check(guar.canEnhanceCompanion(gs, A, false, 0, 2));
        check(guar.enhanceCompanion(gs, A, false, 0, 2, () -> true, () -> gs));
        eq(0, guar.balance(gs, A).own());
        System.out.println("PASS companion Token: owner switches, +30 cap, direct discard, visibility, NBT, holds, rollback");
    }

    static void canEarn() {
        var t = new TokenLedger();
        var solo = Group.solo(A);
        check(!t.canCredit(solo, t.balance(solo, A)));
        t.equip(solo, A, true);
        eq(30, t.companionCredit(solo, A, 30));
        check(!t.canCredit(solo, t.balance(solo, A)));
        t.configure(A, true, true);
        check(t.enhanceCompanion(solo, A, true, 0, () -> {
            check(t.canCredit(solo, t.balance(solo, A)));
            eq(0, t.companionCredit(solo, A, 1));
            check(t.canCredit(solo, t.balance(solo, A)));
            eq(0, t.companionCredit(solo, A, 1));
            check(!t.canCredit(solo, t.balance(solo, A)));
            eq(0, t.companionCredit(solo, A, 1));
            return true;
        }, () -> solo));
        check(!t.canCredit(solo, t.balance(solo, A)));
        eq(30, t.balance(solo, A).own());
        System.out.println("PASS Token canEarn: no sign, full, occupied, queued and settled");
    }

    static void frozenHolds() {
        for (boolean innerPays : new boolean[]{false, true}) {
            var t = team();
            t.leave(BC, A);
            eq(28, t.credit(BC, B, 28));
            eq(30, t.credit(BC, C, 30));
            try (var outer = t.reserveActive(BC, C, 0); var inner = t.reserveActive(BC, C, 0)) {
                check(outer != null && inner != null);
                t.equip(BC, C, false);
                if (innerPays) inner.commit();
                else outer.commit();
                eq(2, t.credit(BC, B, 2));
            }
            eq(30, t.balance(BC, B).own());
            eq(28, t.balance(BC, C).ownFrozen());
            eq(0, t.balance(BC, C).own());

            var stripped = team();
            eq(88, stripped.credit(ABC, B, 88));
            eq(2, stripped.credit(ABC, C, 2));
            try (var h = stripped.reserveActive(ABC, C, 0)) {
                check(h != null);
                eq(0, stripped.credit(ABC, B, 2));
                stripped.equip(ABC, C, false);
                eq(1, stripped.exchange(ABC, B, 0, 1));
                if (innerPays) h.commit();
            }
            eq(58, stripped.balance(ABC, B).own());
            eq(innerPays ? 28 : 30, stripped.balance(ABC, B).frozen());

            var joined = team();
            eq(90, joined.credit(ABC, B, 90));
            joined.leave(BC, A);
            eq(30, joined.credit(Group.solo(A), A, 30));
            try (var h = joined.reserveActive(Group.solo(A), A, 0)) {
                check(h != null);
                eq(0, joined.credit(Group.solo(A), A, 2));
                joined.join(ABC, A);
                check(joined.pay(ABC, B, true, 0, 0));
                if (innerPays) h.commit();
            }
            eq(88, joined.balance(ABC, B).own());
            eq(0, joined.balance(ABC, A).own());
            eq(innerPays ? 28 : 30, joined.balance(ABC, A).ownFrozen());
        }
        System.out.println("PASS Token holds: partial freeze, nested payments in both orders, shrink and join");
    }

    static void pendingRewards() {
        for (boolean commit : new boolean[]{false, true}) {
            var first = team();
            first.equip(ABC, A, false);
            eq(2, first.companionCredit(ABC, A, 2));
            eq(56, first.credit(ABC, B, 56));
            first.companionBudget(A, 2);
            check(commit == first.enhanceCompanion(ABC, A, true, 0, () -> {
                eq(2, first.credit(ABC, B, 4));
                first.leave(BC, A);
                // B's earlier reward has priority over C, including during the callback.
                eq(0, first.credit(BC, C, 2));
                return commit;
            }, () -> Group.solo(A)));
            eq(60, first.balance(BC, B).own());
            eq(commit ? 0 : 2, first.balance(Group.solo(A), A).ownFrozen());

            var chain = team();
            chain.leave(BC, A);
            chain.equip(BC, B, false);
            eq(2, chain.companionCredit(BC, B, 2));
            eq(28, chain.credit(BC, C, 28));
            chain.companionBudget(B, 2);
            var abcd = new Group(TEAM, List.of(A, B, C, D));
            var acd = new Group(TEAM, List.of(A, C, D));
            var ad = new Group(TEAM, List.of(A, D));
            check(commit == chain.enhanceCompanion(BC, B, true, 0, () -> {
                chain.join(ABC, A);
                chain.equip(Group.solo(D), D, true);
                chain.join(abcd, D);
                eq(2, chain.credit(abcd, C, 2));
                eq(30, chain.credit(abcd, A, 30));
                eq(28, chain.credit(abcd, D, 30));
                chain.leave(acd, B);
                chain.leave(ad, C);
                return commit;
            }, () -> Group.solo(B)));
            eq(30, chain.balance(ad, D).own());
            eq(60, chain.balance(ad, A).available());

            var smaller = team();
            eq(2, smaller.credit(ABC, A, 2));
            eq(88, smaller.credit(ABC, B, 88));
            try (var hold = smaller.reserveActive(ABC, A, 0)) {
                check(hold != null);
                eq(0, smaller.credit(ABC, B, 2));
                smaller.leave(BC, A);
                eq(1, smaller.exchange(BC, B, 0, 1));
                eq(58, smaller.balance(BC, B).own());
                if (commit) hold.commit();
            }
            eq(58, smaller.balance(BC, B).own());
            eq(28, smaller.balance(BC, B).ownFrozen());

            var newcomer = team();
            newcomer.equip(ABC, A, false);
            eq(2, newcomer.companionCredit(ABC, A, 2));
            newcomer.companionBudget(A, 2);
            var e = id(6);
            var de = new Group(id(7), List.of(D, e));
            var ade = new Group(id(7), List.of(D, e, A));
            for (var member : de.members()) {
                newcomer.equip(Group.solo(member), member, true);
                newcomer.join(de, member);
            }
            eq(60, newcomer.credit(de, D, 60));
            check(commit == newcomer.enhanceCompanion(ABC, A, true, 0, () -> {
                newcomer.leave(BC, A);
                newcomer.join(ade, A);
                eq(60, newcomer.balance(ade, D).own());
                check(newcomer.pay(ade, D, true, 0, 0));
                return commit;
            }, () -> ade));
            eq(58, newcomer.balance(ade, D).available());
            eq(commit ? 0 : 2, newcomer.balance(ade, A).ownFrozen());
            eq(0, newcomer.balance(ade, A).own());

            var none = new TokenLedger();
            var solo = Group.solo(A);
            none.equip(solo, A, true);
            eq(2, none.credit(solo, A, 2));
            try (var hold = none.reserveActive(solo, A, 0)) {
                check(hold != null);
                none.equip(solo, A, false);
                eq(0, none.companionCredit(solo, A, 2));
                none.equip(solo, A, true);
                if (commit) hold.commit();
            }
            eq(commit ? 0 : 2, none.balance(solo, A).own());
        }
        System.out.println("PASS Token pending: FIFO after leave, replacement roster, frozen entrant, shrink, zero capacity, commit and rollback");
    }

    // A late public refund is a new contribution to the recipient's current team.
    // It may not freeze somebody else's paid-in balance to make room.
    static void lateRefund() {
        for (boolean wearing : new boolean[]{false, true}) {
            for (int room : new int[]{0, 1, 3}) {
                for (boolean paid : new boolean[]{false, true}) {
                    TokenLedger t = team();
                    eq(32, t.credit(ABC, A, 32));
                    t.leave(BC, A);
                    var bd = new Group(id(7), List.of(B, D));
                    int occupied = (wearing ? 60 : 30) - room;
                    try (var hold = t.reserveActive(BC, B, 0)) {
                        check(hold != null);
                        eq(0, t.disband(BC));
                        t.equip(Group.solo(B), B, wearing);
                        t.join(new Group(id(7), List.of(B)), B);
                        t.equip(Group.solo(D), D, true);
                        t.join(bd, D);
                        eq(occupied, t.credit(bd, D, occupied));
                        if (paid) hold.commit();
                    }
                    eq(occupied, t.balance(bd, D).own());
                    eq(0, t.balance(bd, D).ownFrozen());
                    eq(!paid && room > 0 ? 1 : 0, t.balance(bd, B).own());
                    eq(!paid && room == 0 ? 1 : 0, t.balance(bd, B).ownFrozen());
                    eq(paid ? 0 : 1, t.balance(Group.solo(C), C).own());
                }
            }
        }
        System.out.println("PASS Token late refund: 12 transfers, payer gear, target room, commit or refund");
    }

    static void changedMembership() {
        // An unrelated event listener can move a payer even if the enhancement itself follows the contract.
        TokenLedger t = team();
        eq(10, t.companionCredit(ABC, A, 10));
        eq(40, t.credit(ABC, B, 40));
        eq(40, t.credit(ABC, C, 40));
        check(!t.enhanceCompanion(ABC, A, true, 0, () -> {
            t.leave(BC, A);
            t.equip(Group.solo(A), A, false);
            return false;
        }, () -> Group.solo(A)));
        eq(60, t.balance(BC, B).available());
        eq(20, t.balance(BC, C).frozen());
        eq(0, t.balance(Group.solo(A), A).available());
        eq(10, t.balance(Group.solo(A), A).ownFrozen());

        TokenLedger payer = team();
        eq(5, payer.credit(ABC, A, 5));
        try (var h = payer.reserveActive(ABC, A, 0)) {
            check(h != null);
            payer.leave(BC, A);
            payer.equip(Group.solo(A), A, false);
        }
        eq(0, payer.balance(Group.solo(A), A).available());
        eq(5, payer.balance(Group.solo(A), A).ownFrozen());

        TokenLedger full = team();
        eq(60, full.credit(ABC, B, 60));
        full.companionBudget(B, 2);
        check(!full.enhanceCompanion(ABC, B, true, 0, () -> {
            full.leave(BC, A);
            eq(0, full.companionCredit(BC, C, 2)); // the reservation still occupies both slots
            return false;
        }, () -> BC));
        eq(60, full.balance(BC, B).available());
        eq(0, full.balance(BC, B).frozen());
        eq(0, full.balance(BC, C).own());

        TokenLedger fund = team();
        eq(32, fund.credit(ABC, A, 32));
        fund.leave(BC, A);
        try (var h = fund.reserveActive(BC, B, 0)) {
            check(h != null);
            eq(0, fund.disband(BC));
        }
        eq(1, fund.balance(Group.solo(B), B).own());
        eq(1, fund.balance(Group.solo(C), C).own());
        // One personal and one public Token are held. The single public Token left over must
        // share a rounding pass with the refund, not be discarded as two separate odd amounts.
        for (boolean commit : new boolean[]{false, true}) {
            TokenLedger mixed = team();
            eq(32, mixed.credit(ABC, A, 32));
            mixed.leave(BC, A);
            eq(1, mixed.credit(BC, B, 1));
            try (var h = mixed.reserveActive(BC, B, 0)) {
                check(h != null);
                eq(1, mixed.balance(BC, B).pooled());
                eq(0, mixed.disband(BC));
                if (commit) h.commit();
            }
            eq(commit ? 0 : 2, mixed.balance(Group.solo(B), B).own());
            eq(commit ? 0 : 1, mixed.balance(Group.solo(C), C).own());
        }

        TokenLedger growing = team();
        growing.leave(BC, A);
        eq(60, growing.credit(BC, B, 60));
        try (var h = growing.reserveActive(BC, B, 0)) {
            check(h != null);
            eq(0, growing.credit(BC, C, 2));
            growing.join(ABC, A);
            eq(2, growing.balance(ABC, C).own());
            eq(28, growing.credit(ABC, A, 30));
        }
        eq(90, growing.balance(ABC, B).available());
        eq(60, growing.balance(ABC, B).own());
        eq(2, growing.balance(ABC, C).own());
        TokenLedger entrant = team();
        eq(2, entrant.credit(ABC, A, 2));
        entrant.leave(BC, A);
        entrant.equip(Group.solo(A), A, false);
        eq(30, entrant.credit(BC, B, 30));
        eq(30, entrant.credit(BC, C, 30));
        try (var h = entrant.reserveActive(BC, B, 0)) {
            check(h != null);
            eq(0, entrant.credit(BC, C, 2));
            entrant.join(ABC, A);
            eq(0, entrant.balance(ABC, A).own());
            eq(2, entrant.balance(ABC, A).ownFrozen());
            h.commit();
        }
        eq(32, entrant.balance(ABC, C).own());
        eq(60, entrant.balance(ABC, A).available());
        eq(2, entrant.balance(ABC, A).frozen());

        TokenLedger resizing = team();
        eq(30, resizing.credit(ABC, B, 30));
        eq(32, resizing.credit(ABC, C, 32));
        resizing.leave(BC, A);
        try (var h = resizing.reserveActive(BC, B, 0)) {
            check(h != null);
            resizing.equip(BC, C, false);
            eq(28, resizing.balance(BC, B).available());
            eq(32, resizing.balance(BC, B).frozen());
            resizing.equip(BC, C, true);
            eq(58, resizing.balance(BC, B).available());
            eq(2, resizing.balance(BC, B).frozen());
        }
        eq(60, resizing.balance(BC, B).available());
        eq(2, resizing.balance(BC, B).frozen());
        System.out.println("PASS Token rollback: current team, solo freeze, reserved capacity, joining and disbanded fund");
    }

    public static void main(String[] args) {
        canEarn();
        frozenHolds();
        pendingRewards();
        lateRefund();
        changedMembership();
        companions();
        fullReservations();
        reservations();
        roundTrip();
        transfers();
        payments();
        System.out.println("Token: legacy save, NBT and wire, membership, funds, settings, W1-W8, 441 payment splits OK");
    }
}
