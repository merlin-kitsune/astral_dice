package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.apiimpl.PackService;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.starengine.api.astral.PackAccess.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Original licence bits and terminal receipts are independent. Modes never rewrite either on reload. */
public final class PackResearch {
    private static volatile Map<ResearchTopic, Mode> modes = Map.of();
    private PackResearch() {}

    private static ResearchTopic topic(String id) {
        for (var t : ResearchTopic.ALL) if (t.id().equals(id)) return t;
        throw new IllegalArgumentException("Unknown research topic: " + id);
    }

    public static void set(String id, Mode mode) {
        var next = new EnumMap<ResearchTopic, Mode>(ResearchTopic.class);
        next.putAll(modes);
        if (mode == Mode.DEFAULT) next.remove(topic(id));
        else next.put(topic(id), Objects.requireNonNull(mode));
        modes = Map.copyOf(next);
    }

    public static void clear() { modes = Map.of(); }

    public static boolean terminalAllowed(ResearchTopic topic) {
        Mode mode = modes.getOrDefault(topic, Mode.DEFAULT);
        return mode == Mode.DEFAULT || mode == Mode.MIXED;
    }

    static boolean allowed(Mode mode, boolean grant, boolean completed) {
        return switch (mode) {
            case DEFAULT, SCRIPT -> grant;
            case MIXED -> grant && completed;
            case DISABLED -> false;
            case UNLOCKED -> true;
        };
    }

    public static int effective(Player player) {
        int raw = ModAttachments.chipResearch(player);
        if (!(player instanceof ServerPlayer server)) {
            int mirror = ModAttachments.packResearch(player);
            return mirror == 0 ? raw : mirror & 31;
        }
        var current = modes;
        if (current.isEmpty()) return raw;
        int result = raw;
        for (var entry : current.entrySet()) {
            var topic = entry.getKey();
            var mode = entry.getValue();
            int bit = topic.bit();
            boolean completed = mode == Mode.MIXED && ResearchJournal.of(server).archived(topic);
            result = allowed(mode, (raw & bit) != 0, completed) ? result | bit : result & ~bit;
        }
        return result;
    }

    static int redeem(ResearchJournal journal, int raw) {
        int deferred = journal.deferred();
        if (deferred == 0) return raw;
        for (var topic : ResearchTopic.ALL) {
            if ((deferred & topic.bit()) != 0 && !modes.containsKey(topic)) {
                journal.clearDeferred(topic.bit());
                raw |= topic.bit();
            }
        }
        return raw;
    }

    public static void sync(ServerPlayer player) {
        var journal = ResearchJournal.of(player);
        int before = ModAttachments.chipResearch(player);
        int converted = redeem(journal, before);
        if (converted != before) {
            ModAttachments.setChipResearch(player, converted);
            int gained = before ^ converted;
            for (var topic : ResearchTopic.ALL) {
                if ((gained & topic.bit()) != 0) unlocked(player, topic.permission);
            }
        }
        // Bit 5 distinguishes an all-locked override from the unmodified default.
        com.merlinkitsune.astral_dice.apiimpl.PackParameters.sync(player);
        int mirror = modes.isEmpty() ? 0 : 32 | effective(player);
        if (ModAttachments.packResearch(player) != mirror) ModAttachments.setPackResearch(player, mirror);
    }

    public static Progress progress(ServerPlayer player, String id) {
        var t = topic(id);
        var journal = ResearchJournal.of(player);
        var p = journal.project(t);
        var counts = new ArrayList<Integer>();
        var goals = new ArrayList<Integer>();
        for (int i = 0; i < t.jobs(); i++) {
            counts.add(p == null ? 0 : p.progress(i));
            goals.add(t.goal(i));
        }
        return new Progress(modes.getOrDefault(t, Mode.DEFAULT),
                (ModAttachments.chipResearch(player) & t.bit()) != 0, t.permission.unlocked(player),
                p != null, journal.archived(t), t == ResearchTopic.ADVANCED && journal.pending(),
                p == null ? 0 : p.doneMask(), counts, goals);
    }

    public static boolean change(ServerPlayer player, String id, Action action) {
        var t = topic(id);
        var permit = t.permission;
        return switch (action) {
            case GRANT -> permit.grant(player);
            case REVOKE -> permit.revoke(player);
            case COMPLETE -> {
                boolean was = permit.unlocked(player);
                if (!ResearchJournal.of(player).completeFromScript(t)) yield false;
                completed(player, t, was);
                yield true;
            }
            case RESET -> {
                boolean cleared = ResearchJournal.of(player).reset(t);
                boolean revoked = permit.revoke(player);
                if (cleared && !revoked) ChipResearch.refresh(player);
                yield cleared || revoked;
            }
        };
    }

    public static void completed(ServerPlayer player, ResearchTopic t, boolean wasUnlocked) {
        var mode = modes.getOrDefault(t, Mode.DEFAULT);
        if (mode != Mode.DEFAULT && (ModAttachments.chipResearch(player) & t.bit()) == 0) {
            ResearchJournal.of(player).defer(t);
        }
        if (mode != Mode.DEFAULT || !t.permission.grant(player)) {
            ChipResearch.refresh(player);
            if (!wasUnlocked && t.permission.unlocked(player)) unlocked(player, t.permission);
        }
        PackService.emit(Kind.RESEARCH_COMPLETED, player, null, t.id(), 1);
        Adv.research(player);
    }

    public static void unlocked(ServerPlayer player, ChipResearch topic) {
        PackService.emit(Kind.RESEARCH_UNLOCKED, player, null, topic.id(), 1);
        Adv.research(player);
    }
}
