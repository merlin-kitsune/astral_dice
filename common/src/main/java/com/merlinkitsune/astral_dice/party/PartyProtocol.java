package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.party.PartyBook;
import static com.merlinkitsune.starengine.api.party.PartyApi.*;

import net.minecraft.network.FriendlyByteBuf;

import java.util.*;

/** The server infers the sender and all permissions. Client UUIDs are requests, never grants. */
public final class PartyProtocol {
    private PartyProtocol() {}

    public static final int PAGE_SIZE = 5;
    private static final int MAX_PROFILE = 64;
    public enum Tab { TEAM, PLAYERS, INVITES, RIVALS, IMPORT, MEMBERS, DIRECTORY }
    public enum Kind { MEMBER, PLAYER, OFFER, PERSON, PARTY, DIRECTORY }
    public static final List<Action> IMPORT_SOURCES = List.of(Action.FTB, Action.OPAC, Action.VANILLA);
    public static int sourceFlag(Action source) {
        return switch (source) {
            case FTB -> 1;
            case OPAC -> 2;
            case VANILLA -> 4;
            default -> 0;
        };
    }
    public static final int ONLINE = 1, LEADER = 2, ALLY = 4, HOSTILE = 8, INVITED = 16,
            MARKED = 32, TEAM_MARKED = 64, FIXED = 128;
    public record Order(Action action, UUID party, UUID target, int color, Tab tab, int page, String filter) {
        public void write(FriendlyByteBuf out) {
            out.writeEnum(action);
            id(out, party);
            id(out, target);
            out.writeVarInt(color);
            out.writeEnum(tab);
            out.writeVarInt(page);
            out.writeUtf(filter, PartyBook.NAME_LENGTH);
        }
        public static Order read(FriendlyByteBuf in) {
            return new Order(in.readEnum(Action.class), id(in), id(in),
                    in.readVarInt(), in.readEnum(Tab.class), in.readVarInt(), in.readUtf(PartyBook.NAME_LENGTH));
        }
    }

    /** Only details that the requesting player may see. No other team's private marks or invitations. */
    public record Row(Kind kind, UUID key, String name, UUID party, String detail, int color, int flags, int seconds,
                      int members) {
        Row(Kind kind, UUID key, String name, UUID party, String detail, int color, int flags, int seconds) {
            this(kind, key, name, party, detail, color, flags, seconds, 0);
        }
        public boolean has(int flag) { return (flags & flag) != 0; }

        void write(FriendlyByteBuf out) {
            out.writeEnum(kind);
            out.writeUUID(key);
            out.writeUtf(name, MAX_PROFILE);
            id(out, party);
            out.writeUtf(detail, MAX_PROFILE);
            out.writeVarInt(color);
            out.writeVarInt(flags);
            out.writeVarInt(seconds);
            out.writeVarInt(members);
        }
        static Row read(FriendlyByteBuf in) {
            return new Row(in.readEnum(Kind.class), in.readUUID(), in.readUtf(MAX_PROFILE), id(in),
                    in.readUtf(MAX_PROFILE), in.readVarInt(), in.readVarInt(), in.readVarInt(), in.readVarInt());
        }
    }

    public record Page(Tab tab, String filter, int index, int total, List<Row> rows,
                       Action action, Result result, int affected, int availableSources) {
        public boolean available(Action source) {
            return tab == Tab.IMPORT && (availableSources & sourceFlag(source)) != 0;
        }

        private void write(FriendlyByteBuf out) {
            out.writeEnum(tab);
            out.writeUtf(filter, PartyBook.NAME_LENGTH);
            out.writeVarInt(index);
            out.writeVarInt(total);
            out.writeVarInt(rows.size());
            for (Row row : rows) row.write(out);
            out.writeEnum(action);
            out.writeEnum(result);
            out.writeVarInt(affected);
            out.writeVarInt(availableSources);
        }
        static Page read(FriendlyByteBuf in) {
            Tab tab = in.readEnum(Tab.class);
            String filter = in.readUtf(PartyBook.NAME_LENGTH);
            int index = in.readVarInt(), total = in.readVarInt(), count = size(in, PAGE_SIZE);
            List<Row> rows = new ArrayList<>();
            for (int i = 0; i < count; i++) rows.add(Row.read(in));
            return new Page(tab, filter, index, total, List.copyOf(rows), in.readEnum(Action.class),
                    in.readEnum(Result.class), in.readVarInt(), in.readVarInt());
        }
    }

    /** Read-only replica for one viewer. Roster pages are requested, relationship changes are pushed. */
    public record View(UUID viewer, UUID party, String title, int color, boolean leader, int members,
                       int online, int invites, Set<UUID> allies, Set<UUID> declared, Set<UUID> temporary, Page page) {
        View withPage(Page page) {
            return new View(viewer, party, title, color, leader, members, online, invites, allies, declared, temporary, page);
        }

        public void write(FriendlyByteBuf out) {
            out.writeUUID(viewer);
            id(out, party);
            out.writeUtf(title, PartyBook.NAME_LENGTH);
            out.writeVarInt(color);
            out.writeBoolean(leader);
            out.writeVarInt(members);
            out.writeVarInt(online);
            out.writeVarInt(invites);
            writeIds(out, allies);
            writeIds(out, declared);
            writeIds(out, temporary);
            out.writeBoolean(page != null);
            if (page != null) page.write(out);
        }
        public static View read(FriendlyByteBuf in) {
            return new View(in.readUUID(), id(in), in.readUtf(PartyBook.NAME_LENGTH), in.readVarInt(),
                    in.readBoolean(), in.readVarInt(), in.readVarInt(), in.readVarInt(), ids(in), ids(in), ids(in),
                    in.readBoolean() ? Page.read(in) : null);
        }
    }

    private static void id(FriendlyByteBuf out, UUID uuid) {
        out.writeBoolean(uuid != null);
        if (uuid != null) out.writeUUID(uuid);
    }
    private static UUID id(FriendlyByteBuf in) { return in.readBoolean() ? in.readUUID() : null; }
    private static int size(FriendlyByteBuf in, int maximum) {
        int length = in.readVarInt();
        if (length < 0 || length > maximum) throw new IllegalArgumentException("Illegal party list length");
        return length;
    }
    private static void writeIds(FriendlyByteBuf out, Set<UUID> ids) {
        out.writeVarInt(ids.size());
        for (UUID uuid : ids) out.writeUUID(uuid);
    }
    private static Set<UUID> ids(FriendlyByteBuf in) {
        int count = size(in, 65536);
        Set<UUID> result = new HashSet<>();
        for (int i = 0; i < count; i++) result.add(in.readUUID());
        return Set.copyOf(result);
    }
}
