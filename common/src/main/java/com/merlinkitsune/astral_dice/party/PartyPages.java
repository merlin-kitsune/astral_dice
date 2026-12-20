package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.party.PartyBook;
import static com.merlinkitsune.starengine.api.party.PartyApi.*;

import java.util.*;
import static com.merlinkitsune.astral_dice.party.PartyProtocol.*;

/** Only the server enumerates and pages rosters. Entries always carry stable UUIDs. */
final class PartyPages {
    private PartyPages() {}

    static Page page(PartyBook book, Set<UUID> online, UUID actor, Order order,
                     Result result, int affected, long now, int availableSources) {
        List<Row> rows = new ArrayList<>();
        Tab tab = order.tab();
        Team mine = book.of(actor);
        String filter = order.filter().strip();
        if (result == Result.OK && switch (order.action()) {
            case CREATE, COLOR, REROLL, ACCEPT, DISBAND, LEAVE -> true;
            default -> false;
        }) {
            tab = Tab.TEAM;
            filter = "";
        }
        if (tab == Tab.IMPORT) {
            filter = "";
            if (mine == null || !actor.equals(mine.leader())) tab = Tab.TEAM;
        }
        switch (tab) {
            case IMPORT -> { /* The source flags alone are enough. No external roster is downloaded. */ }
            case DIRECTORY -> {
                // Include every saved party, even if the entire roster is offline.
                for (Team team : book.teams()) {
                    int flags = team.id().equals(book.id(actor)) ? ALLY : book.fixed(actor, team.leader()) ? HOSTILE : 0;
                    rows.add(new Row(Kind.DIRECTORY, team.id(), team.title(), team.id(), book.name(team.leader()),
                            team.color(), flags, 0, team.members().size()));
                }
                rows.sort(Comparator.<Row>comparingInt(row -> row.has(ALLY) ? 0 : 1)
                        .thenComparing(Row::name, String.CASE_INSENSITIVE_ORDER));
            }
            case TEAM, MEMBERS -> {
                if (mine != null) {
                    for (UUID member : mine.members()) {
                        int flags = ALLY;
                        if (member.equals(mine.leader())) flags |= LEADER;
                        if (online.contains(member)) flags |= ONLINE;
                        rows.add(new Row(Kind.MEMBER, member, book.name(member), mine.id(), "", mine.color(), flags, 0));
                    }
                    rows.sort(Comparator.<Row>comparingInt(r -> r.has(LEADER) ? 0 : r.has(ONLINE) ? 1 : 2)
                            .thenComparing(Row::name, String.CASE_INSENSITIVE_ORDER));
                }
            }
            case PLAYERS -> {
                Set<Mark> marks = book.marks();
                for (UUID id : online) {
                    if (actor.equals(id)) continue;
                    Team team = book.of(id);
                    int flags = ONLINE;
                    if (book.same(actor, id)) flags |= ALLY;
                    if (book.hostile(actor, id)) flags |= HOSTILE;
                    if (book.fixed(actor, id)) flags |= FIXED;
                    if (mine != null && book.invited(mine.id(), id, now)) flags |= INVITED;
                    if (marks.contains(new Mark(book.id(actor), id, false))) flags |= MARKED;
                    if (team != null && marks.contains(new Mark(book.id(actor), team.id(), true))) flags |= TEAM_MARKED;
                    rows.add(new Row(Kind.PLAYER, id, book.name(id), book.id(id), team == null ? "" : team.title(),
                            team == null ? 0 : team.color(), flags, 0));
                }
                rows.sort(Comparator.<Row>comparingInt(r -> r.has(ALLY) ? 2 : r.party() != null ? 1 : 0)
                        .thenComparing(Row::name, String.CASE_INSENSITIVE_ORDER));
            }
            case INVITES -> {
                for (var invitation : book.invites(actor, now)) {
                    Team team = book.team(invitation.party());
                    rows.add(new Row(Kind.OFFER, team.id(), team.title(), team.id(), book.name(team.leader()),
                            team.color(), 0, seconds(invitation.expires(), now)));
                }
            }
            case RIVALS -> {
                Set<UUID> incoming = new LinkedHashSet<>();
                for (Mark mark : book.marks()) {
                    UUID target = mark.target();
                    if (!mark.source().equals(book.id(actor))) {
                        if (mark.party() ? target.equals(book.id(actor)) : book.same(actor, target))
                            incoming.add(mark.source());
                        continue;
                    }
                    if (mark.party()) {
                        Team team = book.team(target);
                        rows.add(new Row(Kind.PARTY, target, team.title(), target,
                                book.name(team.leader()), team.color(), FIXED | TEAM_MARKED, 0));
                    } else {
                        Team current = book.of(target);
                        rows.add(new Row(Kind.PERSON, target, book.name(target), book.id(target),
                                current == null ? "" : current.title(), current == null ? 0 : current.color(),
                                FIXED | MARKED | (book.same(actor, target) ? ALLY : 0), 0));
                    }
                }
                for (UUID id : incoming) {
                    Team team = book.team(id);
                    rows.add(new Row(Kind.PARTY, id, team.title(), id,
                            book.name(team.leader()), team.color(), FIXED, 0));
                }
                for (UUID target : book.fighting(actor)) {
                    if (!book.same(actor, target) && !book.fixed(actor, target))
                        rows.add(new Row(Kind.PERSON, target, book.name(target), null, "", 0, HOSTILE, 0));
                }
            }
        }
        if (!filter.isEmpty()) {
            String query = filter.toLowerCase(Locale.ROOT);
            rows.removeIf(row -> !row.name().toLowerCase(Locale.ROOT).contains(query)
                    && !row.detail().toLowerCase(Locale.ROOT).contains(query));
        }
        int index = Math.max(0, Math.min(order.page(), (rows.size() - 1) / PAGE_SIZE));
        int start = index * PAGE_SIZE;
        return new Page(tab, filter, index, rows.size(),
                List.copyOf(rows.subList(start, Math.min(start + PAGE_SIZE, rows.size()))),
                order.action(), result, affected, tab == Tab.IMPORT ? availableSources : 0);
    }

    private static int seconds(long until, long now) {
        return (int) Math.max(0L, (until - now + 19L) / 20L);
    }
}
