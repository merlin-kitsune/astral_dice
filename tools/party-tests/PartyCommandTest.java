package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.api.party.PartyApi;
import com.merlinkitsune.starengine.party.PartyBook;
import com.merlinkitsune.starengine.party.PartyOperations;
import com.merlinkitsune.starengine.party.PartyService;
import java.util.*;

import static com.merlinkitsune.starengine.api.party.PartyApi.*;
import static com.merlinkitsune.starengine.api.party.PartyApi.Result.*;

/** Same command dispatch for the network and addons, using controlled external rosters. */
public final class PartyCommandTest implements PartyOperations.Directory {
    private final UUID leader = id(1), member = id(2), guest = id(3), rival = id(4);
    private final PartyBook book = new PartyBook();
    private final PartyOperations commands = new PartyOperations(book);
    private int reads;
    private boolean enabled;
    private long now;

    private static UUID id(int n) { return new UUID(0, n); }
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public boolean online(UUID player) { return !player.equals(id(5)); }
    public boolean enabled(Action source) { return enabled; }
    public Set<UUID> members(Action source) {
        check(source.importsRoster());
        reads++;
        return Set.of(leader, member, guest, rival);
    }

    private Change check(UUID actor, Action action, UUID target, Result expected) {
        var command = new Command(action, book.id(actor), target, 5);
        var outcome = commands.apply(actor, command, now, this);
        check(outcome.reply().result() == expected);
        var change = outcome.change();
        if (expected == OK) {
            check(change != null && change.actor().equals(actor) && change.command().equals(command));
            check(change.recipients().size() == outcome.reply().invited());
        } else check(change == null && outcome.reply().invited() == 0);
        return change;
    }

    private void imports(Action source) {
        check(leader, Action.CREATE, null, OK);
        check(rival, Action.CREATE, null, OK);
        UUID party = book.id(leader);
        check(leader, Action.INVITE, member, OK);
        check(member, Action.ACCEPT, party, OK);
        check(leader, source, null, MISSING);
        enabled = true;
        check(member, source, null, NOT_LEADER);
        check(reads == 0);
        var invite = check(leader, source, null, OK);
        check(invite.recipients().equals(Set.of(guest)));
        check(book.of(guest) == null && reads == 1);
        check(leader, source, null, NO_CHANGE);
        check(reads == 1);
        now = 20;
        check(leader, source, null, MISSING);
        check(reads == 2 && book.invites(guest, now).size() == 1);
        check(guest, Action.DECLINE, party, OK);
        check(guest, Action.ACCEPT, party, EXPIRED);
        check(leader, Action.INVITE, guest, OK);
        var joined = check(guest, Action.ACCEPT, party, OK);
        check(joined.before().members().size() == 2 && joined.after().members().size() == 3);
        check(guest, Action.REROLL, null, NOT_LEADER);
        check(guest, Action.COLOR, null, NOT_LEADER);
        check(leader, Action.KICK, leader, INVALID);
        check(leader, Action.INVITE, null, INVALID);
        check(leader, Action.INVITE, id(5), MISSING);
        check(id(5), Action.CREATE, null, STALE);
        check(book.attacked(rival, guest) && book.relation(rival, guest) == Relation.TEMPORARY);
        check(leader, Action.MARK_PLAYER, rival, OK);
        check(book.relation(rival, guest) == Relation.DECLARED && book.relation(member, rival) == Relation.DECLARED);
        check(leader, Action.UNMARK_PLAYER, rival, OK);
        check(book.relation(member, rival) == Relation.NEUTRAL && book.relation(guest, rival) == Relation.TEMPORARY);
        check(leader, Action.TRANSFER, guest, OK);
        var reroll = check(guest, Action.REROLL, null, OK);
        check(!reroll.before().title().equals(reroll.after().title()));
        check(reroll.before().id().equals(reroll.after().id()) && reroll.before().members().equals(reroll.after().members()));
        try { joined.after().members().clear(); throw new AssertionError(); }
        catch (UnsupportedOperationException expected) { /* Read-only snapshot. */ }
        check(guest, Action.DISBAND, null, OK);
        check(leader, Action.CREATE, null, OK);
        var stale = commands.apply(leader, new Command(Action.DISBAND, party, null), now, this);
        check(stale.reply().result() == STALE && book.of(leader) != null);
    }

    private static void names() {
        PartyBook book = new PartyBook();
        Set<String> used = new HashSet<>();
        for (int i = 1; i <= 400; i++) {
            check(book.create(id(i), i % 8) == OK);
            String title = book.of(id(i)).title();
            check(PartyBook.validName(title) && used.add(title));
            if (i == 24) check(used.containsAll(List.of("三神教", "凰天会", "虹之镜")));
        }
        for (int i = 1; i <= 400; i++) {
            String old = book.of(id(i)).title();
            check(book.reroll(id(i), book.id(id(i))) == OK);
            check(used.add(book.of(id(i)).title()));
            check(used.remove(old));
        }
        check(PartyBook.load(book.snapshot()).teams().size() == 400);
    }

    public static void main(String[] args) {
        for (var field : Command.class.getRecordComponents()) check(field.getType() != String.class);
        check(!PartyApi.class.isAssignableFrom(PartyService.class));
        check(PartyApi.find(null).isEmpty());
        for (Action source : List.of(Action.FTB, Action.OPAC, Action.VANILLA))
            new PartyCommandTest().imports(source);
        names();
        System.out.println("PartyCommand OK: 3 sources, leader only, consent, stale requests, 400 parties + 400 rerolls");
    }
}
