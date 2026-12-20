package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.SimpleContainerData;

/** A compact read-only view. Even on Forge all individual values fit in a signed short. */
public final class TerminalState extends SimpleContainerData {
    private static final int ACCEPTED = 0, AUTHORIZED = 1, SEEN = 2, RECORDING = 3;
    private static final int ORDER = 4, READ = 9, PROGRESS = 14, DETAIL = 18;
    private static final int INSTALLED = 40;

    private static final int FEEDBACK = INSTALLED + 1;
    public static final int MISSING_ITEMS = 3, FULL = 4;

    private static final int ARCHIVED = FEEDBACK + 1, PAUSED = ARCHIVED + 1;
    public TerminalState() { super(PAUSED + 1); }

    public int feedback() { return get(FEEDBACK); }

    public boolean notifyResult(int result) {
        set(FEEDBACK, ((feedback() + 8) & 0x7ff8) | result);
        return true;
    }

    public boolean accepted(ResearchTopic t) { return (get(ACCEPTED) & t.bit()) != 0; }
    public boolean unlocked(ResearchTopic t) { return (get(AUTHORIZED) & t.bit()) != 0; }
    public boolean seen(ResearchTopic t) { return (get(SEEN) & t.bit()) != 0; }
    public boolean archived(ResearchTopic t) { return (get(ARCHIVED) & t.bit()) != 0; }
    public boolean paused(ResearchTopic t) { return (get(PAUSED) & t.bit()) != 0; }
    public boolean hasArchive() { return get(AUTHORIZED) != 0 || get(ARCHIVED) != 0 || pending(); }
    public boolean pending() { return get(RECORDING) > 0; }
    public int line() { return get(RECORDING) - 1; }
    public int order(ResearchTopic t) { return get(ORDER + t.ordinal()); }
    public int read(ResearchTopic t) { return get(READ + t.ordinal()); }
    public int progress(int job) { return get(PROGRESS + job); }
    public int detail(int index) { return get(DETAIL + index); }

    public ResearchTopic installed() {
        int id = get(INSTALLED) - 1;
        return id < 0 ? null : ResearchTopic.ALL.get(id);
    }

    public int done(ResearchTopic t) {
        int order = order(t);
        int mask = 0;
        while (order > 0) {
            mask |= 1 << ((order & 15) - 1);
            order >>= 4;
        }
        return mask;
    }

    public boolean complete(ResearchTopic t) { return done(t) == (1 << t.jobs()) - 1; }

    public void refresh(ServerPlayer player, ResearchTopic installed) {
        ResearchJournal journal = ResearchJournal.of(player);
        int accepted = 0, unlocked = 0, seen = 0, archived = 0, paused = 0;
        for (ResearchTopic topic : ResearchTopic.ALL) {
            if (journal.archived(topic)) archived |= topic.bit();
            if (!PackResearch.terminalAllowed(topic)) paused |= topic.bit();
            if (topic.permission.unlocked(player)) unlocked |= topic.bit();
            Project p = journal.project(topic);
            if (p != null) accepted |= topic.bit();
            if (journal.seen(topic)) seen |= topic.bit();
            set(ORDER + topic.ordinal(), p == null ? 0 : p.order());
            set(READ + topic.ordinal(), p == null ? 0 : p.readMask());
        }
        set(ACCEPTED, accepted);
        set(AUTHORIZED, unlocked);
        set(ARCHIVED, archived);
        set(PAUSED, paused);
        set(SEEN, seen);
        set(RECORDING, PackResearch.terminalAllowed(ResearchTopic.ADVANCED) && journal.pending() ? journal.recording() + 1 : 0);
        for (int i = PROGRESS; i < INSTALLED; i++) set(i, 0);
        Project current = installed == null ? null : journal.project(installed);
        if (current != null) {
            for (int i = 0; i < installed.jobs(); i++) set(PROGRESS + i, current.progress(i));
            details(player, current);
        }
        set(INSTALLED, installed == null ? 0 : installed.ordinal() + 1);
    }

    private void details(ServerPlayer player, Project p) {
        switch (p.topic()) {
            case STARLIGHT -> {
                set(DETAIL, ResearchTrade.lastVendor(p, "sales"));
                set(DETAIL + 1, ResearchTrade.lastVendor(p, "buys"));
                set(DETAIL + 2, ResearchTrade.lastVendor(p, "in"));
                set(DETAIL + 3, ResearchTrade.lastVendor(p, "out"));
                set(DETAIL + 4, p.value("chestCount"));
                set(DETAIL + 5, ResearchTrade.pendingChestCount(p));
                set(DETAIL + 6, p.value("oreGold"));
                set(DETAIL + 7, p.value("oreDiamond"));
                set(DETAIL + 8, p.value("oreRedstone"));
            }
            case HEALING -> {
                for (int i = 0; i < 4; i++) set(DETAIL + i, p.value("crop" + i));
                set(DETAIL + 4, p.value("lastBirths"));
                set(DETAIL + 5, p.value("lastGeneration"));
            }
            case MARK -> {
                set(DETAIL, p.value("types"));
                set(DETAIL + 1, p.value("elites"));
                String dimension = ResearchPlatform.dimension((ServerLevel) player.level());
                if (p.tag().get("pursuits") instanceof CompoundTag all && all.get(dimension) instanceof CompoundTag world) {
                    if (world.get("types") instanceof CompoundTag types) set(DETAIL + 2, types.size());
                    if (world.get("elites") instanceof CompoundTag elites) set(DETAIL + 3, elites.size());
                }
                if (p.tag().contains("target")) {
                    long remaining = ResearchNbt.ticks(p.tag(), "deadline") - player.level().getGameTime();
                    set(DETAIL + 4, (int) Math.max(0, (remaining + 19) / 20));
                }
            }
            case CHARGE -> {
                if (ResearchPlatform.surge(player) != null) set(DETAIL, p.value("surge"));
            }
            case ADVANCED -> {
                if (ResearchPlatform.blessing(player) == null) return;
                set(DETAIL, p.value("actions"));
                set(DETAIL + 1, p.value("total"));
                set(DETAIL + 2, p.value("elite"));
                set(DETAIL + 3, p.value("dice"));
                set(DETAIL + 4, p.value("cards"));
                set(DETAIL + 5, p.value("spent"));
            }
        }
    }
}
