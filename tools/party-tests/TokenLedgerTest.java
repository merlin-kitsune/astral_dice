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

    public static void main(String[] args) {
        fullReservations();
        reservations();
        roundTrip();
        transfers();
        payments();
        System.out.println("Token: legacy save, NBT and wire, membership, funds, settings, W1-W8, 441 payment splits OK");
    }
}
