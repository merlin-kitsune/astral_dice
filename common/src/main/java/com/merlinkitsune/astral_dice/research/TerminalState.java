package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.SimpleContainerData;

/** A compact read-only view. Even on Forge all individual values fit in a signed short. */
public final class TerminalState extends SimpleContainerData {
    private static final int ACCEPTED = 0, AUTHORIZED = 1, SEEN = 2, RECORDING = 3;
    private static final int ORDER = 4, READ = 9, PROGRESS = 14, DETAIL = 18;
    static final int DRILL_STATUS = DETAIL + 6;
    static final int INSTALLED = 40;

    private static final int FEEDBACK = INSTALLED + 1;
    public static final int MISSING_ITEMS = 3, FULL = 4;

    private static final int ARCHIVED = FEEDBACK + 1, PAUSED = ARCHIVED + 1;
    public TerminalState() { super(PAUSED + 1); }

    /** Keep the status separate from every topic's counters. Zero is also the idle state. */
    public enum DrillStatus {
        NO_BLESSING("dual_blessing"), NEED_PAIR("dual_pair"), PAIR_CHANGED("dual_changed"), READY("actions");

        public final String key;

        DrillStatus(String key) { this.key = key; }

        static DrillStatus of(boolean blessed, int pair, int spent) {
            if (!blessed) return NO_BLESSING;
            if (spent != 0) return PAIR_CHANGED;
            return Integer.bitCount(pair) == 2 ? READY : NEED_PAIR;
        }
    }

    public DrillStatus drillStatus() {
        int id = get(DRILL_STATUS);
        DrillStatus[] statuses = DrillStatus.values();
        return get(INSTALLED) == ResearchTopic.ADVANCED.ordinal() + 1 && id >= 0 && id < statuses.length
                ? statuses[id] : DrillStatus.NO_BLESSING;
    }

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
            set(PROGRESS, current.done(0) ? installed.goal(0) : ResearchTasks.satisfiedCosts(player.getInventory(), installed));
            for (int i = 1; i < installed.jobs(); i++) set(PROGRESS + i, current.progress(i));
            details(player, current);
        }
        set(INSTALLED, installed == null ? 0 : installed.ordinal() + 1);
    }

    void details(ServerPlayer player, Project p) {
        switch (p.topic()) {
            case STARLIGHT -> {
                set(DETAIL, ResearchTrade.lastVendorTrades(p));
                set(DETAIL + 1, p.value("chestCount"));
                set(DETAIL + 2, ResearchTrade.pendingChestCount(p));
                set(DETAIL + 3, p.value("oreGold"));
                set(DETAIL + 4, p.value("oreDiamond"));
                set(DETAIL + 5, p.value("oreRedstone"));
            }
            case HEALING -> {
                int[] crops = ResearchFarm.topCropCounts(p);
                for (int i = 0; i < 4; i++) set(DETAIL + i, crops[i]);
                set(DETAIL + 4, p.progress(2));
            }
            case MARK -> {
                set(DETAIL, p.value("types"));
                set(DETAIL + 1, p.value("elites"));
                String dimension = ResearchPlatform.dimension((ServerLevel) player.level());
                set(DETAIL + 2, ResearchChallenges.pursuitDimensionElites(p, dimension));
                set(DETAIL + 3, ResearchChallenges.pursuitTotalElites(p));
                set(DETAIL + 4, ResearchChallenges.pursuitQualifiedDimensions(p));
            }
            case CHARGE -> {
                if (ResearchPlatform.surge(player) != null) set(DETAIL, p.value("surge"));
            }
            case ADVANCED -> {
                if (ResearchPlatform.blessing(player) == null) return;
                set(DETAIL, p.value("actions"));
                set(DETAIL + 1, p.value("total"));
                set(DETAIL + 2, p.value("elite"));
                set(DETAIL + 3, p.value("actionSpent"));
                set(DETAIL + 4, p.value("siegeSpent"));
                if (!p.done(2)) {
                    int pair = p.value("actionSpent") == 0 ? ResearchCombat.pair(player) : 0;
                    set(DRILL_STATUS, DrillStatus.of(true, pair, p.value("actionSpent")).ordinal());
                }
            }
        }
    }
}
