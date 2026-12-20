package com.merlinkitsune.astral_dice.party;

import java.util.*;
import com.merlinkitsune.starengine.api.party.PartyApi.Invitation;
import com.merlinkitsune.starengine.party.PartyBook;
import static com.merlinkitsune.starengine.api.party.PartyApi.Result.*;

/** Pure party state and randomized membership and hostility transitions. */
public final class PartyBookTest {
    private static final UUID a = player(1), b = player(2), c = player(3), d = player(4);
    private static UUID player(long i) { return new UUID(0, i); }
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }
    private static void eq(Object actual, Object expected) {
        if (!Objects.equals(actual, expected)) throw new AssertionError("Got " + actual + ", wanted " + expected);
    }

    public static void main(String[] ignored) {
        PartyBook p = new PartyBook();
        check(!p.same(a, b) && !p.hostile(a, b));
        check(!PartyBook.validName("§kspam") && !PartyBook.validName(" \n "));
        eq(p.create(a, PartyBook.PALETTE_SIZE), INVALID);
        eq(p.create(a, 1), OK);
        UUID x = p.id(a);
        eq(p.create(a, 2), ALREADY);
        eq(p.create(c, 4), OK);
        UUID y = p.id(c);
        check(!p.team(x).title().equals(p.team(y).title()));
        eq(p.color(b, x, 3), NOT_LEADER);
        eq(p.color(a, x, -1), INVALID);
        eq(p.color(a, x, 1), NO_CHANGE);
        eq(p.respond(b, x, true, 0), EXPIRED);
        eq(p.invite(c, x, b, 0), NOT_LEADER);
        eq(p.invite(a, x, b, 0), OK);
        eq(p.invite(a, x, b, 1), DUPLICATE);
        eq(p.respond(b, x, false, 2), OK);
        eq(p.invite(a, x, b, 3), OK);
        eq(p.respond(b, x, true, 3 + PartyBook.INVITE_TICKS), EXPIRED);
        check(p.expire(4 + PartyBook.INVITE_TICKS));
        long t = 20_000;
        eq(p.invite(a, x, b, t), OK);
        eq(p.invite(c, y, b, t), OK);
        p.remember(b, "Bee");
        check(p.attacked(a, b));
        check(p.hostile(b, a) && p.hostile(a, b));
        check(!p.attacked(b, a) && !p.attacked(a, b));
        check(!p.fixed(a, b));
        eq(p.mark(a, p.id(a), b, false, true), OK);
        eq(p.mark(b, p.id(b), x, true, true), NOT_LEADER);
        eq(p.respond(b, x, true, t + 1), OK);
        eq(p.respond(b, y, true, t + 1), ALREADY);
        check(p.same(a, b) && !p.hostile(a, b) && !p.attacked(b, a));
        check(p.invites(b, t + 2).isEmpty() && p.marks().size() == 1);
        eq(p.mark(a, x, b, false, false), OK);
        check(p.leave(b, x, b) == OK && p.hostile(a, b) && !p.fixed(a, b));
        eq(p.invite(a, x, b, t + 2), OK);
        eq(p.respond(b, x, true, t + 3), OK);
        check(!p.hostile(a, b) && p.new Audience(u -> true).temporary(a).isEmpty());
        eq(p.endCombat(b), Set.of(a));
        check(!p.hostile(a, b));
        eq(p.mark(a, p.id(a), x, true, true), INVALID);
        eq(p.mark(b, p.id(b), a, false, true), NOT_LEADER);
        eq(p.transfer(b, x, a), NOT_LEADER);
        eq(p.leave(c, x, a), NOT_LEADER);
        eq(p.transfer(a, x, b), OK);
        eq(p.color(b, x, 0), OK);
        eq(p.reroll(b, x), OK);
        eq(p.id(b), x);
        eq(p.disband(a, x), NOT_LEADER);
        check(p.attacked(a, c));
        check(!p.attacked(c, a));
        p.expire(t + 10_000_000);
        check(p.hostile(c, a) && !p.hostile(c, b));
        check(p.attacked(d, c));
        check(p.attacked(b, d));
        eq(p.endCombat(c), Set.of(a, d));
        check(!p.hostile(c, a) && !p.hostile(d, c) && p.hostile(d, b));
        eq(p.mark(a, x, c, false, true), NOT_LEADER);
        eq(p.mark(c, y, x, true, true), OK);
        check(p.fixed(a, c) && p.fixed(c, b) && !p.fixed(c, d));
        eq(p.invite(c, y, d, t), OK);
        p = PartyBook.load(p.snapshot());
        eq(p.name(b), "Bee");
        eq(p.team(x).leader(), b);
        check(!p.hostile(b, d) && p.invited(y, d, t + 5));
        eq(p.respond(d, y, true, t + 5), OK);
        check(p.hostile(d, a) && p.hostile(b, d));
        eq(p.mark(b, x, d, false, true), OK);
        eq(p.mark(c, y, x, true, false), OK);
        check(p.hostile(a, c) && p.hostile(d, b));
        eq(p.leave(c, y, d), OK);
        check(p.hostile(b, d) && !p.hostile(a, c));
        eq(p.transfer(b, x, a), OK);
        eq(p.mark(b, x, d, false, false), NOT_LEADER);
        eq(p.leave(a, x, a), OK);
        eq(p.team(x).leader(), b);
        check(!p.fixed(a, d) && p.fixed(b, d));
        eq(p.mark(c, y, x, true, true), OK);
        eq(p.disband(b, x), OK);
        check(!p.fixed(c, b) && !p.fixed(b, d) && p.marks().isEmpty());
        eq(p.create(a, 1), OK);
        check(!x.equals(p.id(a)));
        eq(p.disband(a, x), NOT_LEADER);
        check(!p.fixed(c, a));
        eq(p.mark(c, y, d, false, true), OK);
        check(p.attacked(c, d));
        eq(p.endCombat(d), Set.of(c));
        check(p.hostile(d, c));
        eq(p.mark(c, y, d, false, false), OK);
        check(!p.hostile(c, d));
        randomized();
        System.out.println("PartyBook OK: authorisation / duplicate and expired invitations / transfer / combat / persistence / random operations");
    }

    private static void randomized() {
        Random r = new Random(186);
        PartyBook p = new PartyBook();
        for (int i = 0; i < 20_000; i++) {
            UUID one = player(r.nextInt(24)), two = player(r.nextInt(24));
            UUID id = p.id(one);
            long now = i * 30L;
            switch (r.nextInt(12)) {
                case 11 -> p.endCombat(one);
                case 0 -> p.create(one, i % 8);
                case 1 -> p.leave(one, id, one);
                case 2 -> p.invite(one, id, two, now);
                case 3 -> p.respond(two, id, true, now);
                case 4 -> p.transfer(one, id, two);
                case 5 -> p.disband(one, id);
                case 6 -> p.mark(one, p.id(one), two, false, r.nextBoolean());
                case 7 -> p.attacked(one, two);
                case 8 -> p.leave(one, id, two);
                case 9 -> { if (id != null) p.mark(two, p.id(two), id, true, r.nextBoolean()); }
                case 10 -> {
                    List<Invitation> pending = p.invites(one, now);
                    if (!pending.isEmpty()) p.respond(one, pending.get(0).party(), true, now);
                }
            }
            p.expire(now);
            if (i % 53 == 0) p = PartyBook.load(p.snapshot());
            Set<UUID> used = new HashSet<>();
            for (var team : p.teams()) {
                check(team.members().contains(team.leader()));
                for (UUID member : team.members()) {
                    check(used.add(member));
                    eq(p.id(member), team.id());
                    check(p.invites(member, now).isEmpty());
                }
            }
            PartyBook.Audience audience = p.new Audience(u -> u.getLeastSignificantBits() % 3 != 0);
            Set<UUID> foes = new HashSet<>(audience.declared(one)), friends = audience.allies(one);
            foes.addAll(audience.temporary(one));
            eq(audience.onlineCount(one), (int) friends.stream()
                    .filter(memberId -> memberId.getLeastSignificantBits() % 3 != 0).count());
            for (int k = 0; k < 24; k++) {
                UUID u = player(k);
                eq(p.of(u) != null, used.contains(u));
                if (p.same(u, one)) check(!p.hostile(u, one));
                eq(p.hostile(one, u), p.hostile(u, one));
                eq(foes.contains(u), p.fixed(one, u) || (k % 3 != 0 && p.hostile(u, one)));
                eq(friends.contains(u), p.same(u, one) && p.id(u) != null);
                boolean declared = false;
                for (var mark : p.marks()) {
                    if (mark.source().equals(p.id(one)) && (mark.party() ? mark.target().equals(p.id(u)) : p.same(mark.target(), u))
                            || mark.source().equals(p.id(u)) && (mark.party() ? mark.target().equals(p.id(one)) : p.same(mark.target(), one))) {
                        declared = true;
                        break;
                    }
                }
                eq(declared && !p.same(u, one), p.fixed(one, u));
            }
        }
    }
}
