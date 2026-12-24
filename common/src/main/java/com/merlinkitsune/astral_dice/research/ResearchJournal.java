package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.network.ActionBars;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;

import static com.merlinkitsune.astral_dice.research.ResearchNbt.number;

/** The terminal stores one physical flash. All progress, including receipts, belongs to the player. */
public final class ResearchJournal {
    private static final String KEY = "astral_dice:community_terminal";
    private final CompoundTag data;
    private final ServerPlayer owner;

    ResearchJournal(CompoundTag data) {
        this(data, null);
    }

    private ResearchJournal(CompoundTag data, ServerPlayer owner) {
        this.data = data;
        this.owner = owner;
    }

    public static ResearchJournal of(ServerPlayer player) {
        return new ResearchJournal(child(player.getPersistentData(), KEY), player);
    }

    public static void copy(Player from, Player to) {
        if (from.getPersistentData().get(KEY) instanceof CompoundTag tag) {
            to.getPersistentData().put(KEY, tag.copy());
        }
    }

    static CompoundTag child(CompoundTag parent, String key) {
        if (parent.get(key) instanceof CompoundTag tag) return tag;
        CompoundTag value = new CompoundTag();
        parent.put(key, value);
        return value;
    }

    ProjectJournal addons() { return new ProjectJournal(data); }

    boolean firstJoin() {
        if (data.contains("joined")) return false;
        data.putBoolean("joined", true);
        return true;
    }

    public boolean accepted(ResearchTopic topic) { return data.contains(topic.id()); }
    public boolean seen(ResearchTopic topic) { return (number(data, "seen") & topic.bit()) != 0; }
    public void markSeen(ResearchTopic topic) { data.putInt("seen", number(data, "seen") | topic.bit()); }
    public boolean archived(ResearchTopic topic) { return (number(data, "archive") & topic.bit()) != 0; }
    public boolean pending() { return data.contains("recording"); }
    public int recording() { return number(data, "recording"); }

    public boolean accept(ResearchTopic topic) {
        if (accepted(topic) || archived(topic)) return false;
        child(data, topic.id());
        return true;
    }

    public Project project(ResearchTopic topic) {
        return data.get(topic.id()) instanceof CompoundTag tag ? new Project(topic, tag, owner) : null;
    }

    /** Called after the server has checked the installed flash. A confirmation cannot be replayed. */
    public boolean confirm(ResearchTopic topic) {
        Project p = project(topic);
        if (p == null || !p.complete() || archived(topic) || topic == ResearchTopic.ADVANCED && pending()) return false;
        if (topic == ResearchTopic.ADVANCED) data.putInt("recording", 0);
        else archive(topic);
        return true;
    }

    public boolean advanceRecording(int line) {
        if (!pending() || line != recording() || line >= 3) return false;
        data.putInt("recording", line + 1);
        return true;
    }

    public boolean receiveRecording() {
        if (!pending() || archived(ResearchTopic.ADVANCED)) return false;
        Project p = project(ResearchTopic.ADVANCED);
        if (p == null || !p.complete()) return false;
        data.remove("recording");
        archive(ResearchTopic.ADVANCED);
        return true;
    }

    private void archive(ResearchTopic topic) {
        data.putInt("archive", number(data, "archive") | topic.bit());
    }

    public static final class Project {
        private final ResearchTopic topic;
        private final CompoundTag tag;
        private final ServerPlayer owner;

        public Project(ResearchTopic topic, CompoundTag tag) {
            this(topic, tag, null);
        }

        private Project(ResearchTopic topic, CompoundTag tag, ServerPlayer owner) {
            this.topic = topic;
            this.tag = tag;
            this.owner = owner;
        }

        public ResearchTopic topic() { return topic; }
        public CompoundTag tag() { return tag; }

        public int value(String key) { return number(tag, key); }
        public void set(String key, int value) { tag.putInt(key, value); }
        public int progress(int job) { return value("progress" + job); }
        public void progress(int job, int n) {
            if (!done(job)) set("progress" + job, Math.max(0, Math.min(n, topic.goal(job))));
        }
        public int doneMask() { return value("done"); }
        public int readMask() { return value("read"); }
        public int order() { return value("order"); }
        public boolean done(int job) { return (doneMask() & (1 << job)) != 0; }
        public boolean complete() { return doneMask() == (1 << topic.jobs()) - 1; }

        public boolean finish(int job) {
            return finishInternal(job, true);
        }

        private boolean finishInternal(int job, boolean notify) {
            if (job < 0 || job >= topic.jobs() || done(job)) return false;
            if (topic == ResearchTopic.ADVANCED && job >= 2 && !done(job - 1)) return false;
            progress(job, topic.goal(job));
            set("order", order() | ((job + 1) << (Integer.bitCount(doneMask()) * 4)));
            set("done", doneMask() | (1 << job));
            if (notify && owner != null) {
                ActionBars.notice(owner, "terminal.astral_dice.task_completed",
                        Component.translatable("terminal.astral_dice." + topic.id() + ".flash"),
                        Component.translatable("terminal.astral_dice." + topic.id() + ".task." + job + ".name"));
            }
            return true;
        }

        public void read(int job) {
            if (job >= 0 && job < topic.jobs() && done(job)) set("read", readMask() | (1 << job));
        }

        void crafted(int count) {
            if (count > 0 && !done(0)) progress(0, progress(0) + Math.min(count, topic.goal(0)));
        }

        boolean increment(int job) {
            if (done(job)) return false;
            progress(job, progress(job) + 1);
            return progress(job) == topic.goal(job) && finish(job);
        }

        /** Store at most the number of distinct entries required for this objective. */
        int remember(String key, String entry, int limit) {
            CompoundTag entries = child(tag, key);
            if (entries.size() < limit) entries.putBoolean(entry, true);
            return entries.size();
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Project other && topic == other.topic && Objects.equals(tag, other.tag);
        }

        @Override
        public int hashCode() {
            return Objects.hash(topic, tag);
        }

        @Override
        public String toString() {
            return "Project[topic=" + topic + ", tag=" + tag + "]";
        }
    }

    // A receipt earned without a permission in a pack counts if the normal terminal returns.
    int deferred() { return number(data, "deferred"); }

    public boolean clearDeferred(int mask) {
        int old = deferred();
        if ((old & mask) == 0) return false;
        data.putInt("deferred", old & ~mask);
        return true;
    }

    void defer(ResearchTopic topic) {
        data.putInt("deferred", deferred() | topic.bit());
    }

    boolean reset(ResearchTopic topic) {
        boolean changed = accepted(topic) || seen(topic) || archived(topic) || topic == ResearchTopic.ADVANCED && pending();
        if (!changed) return false;
        clearDeferred(topic.bit());
        data.remove(topic.id());
        if (topic == ResearchTopic.ADVANCED) data.remove("recording");
        for (String key : new String[]{"archive", "seen"}) data.putInt(key, number(data, key) & ~topic.bit());
        return true;
    }

    boolean completeFromScript(ResearchTopic topic) {
        if (archived(topic)) return false;
        accept(topic);
        Project p = project(topic);
        for (int i = 0; i < topic.jobs(); i++) {
            p.finishInternal(i, false);
            p.read(i);
        }
        if (!p.complete()) return false;
        markSeen(topic);
        if (topic == ResearchTopic.ADVANCED) data.remove("recording");
        archive(topic);
        return true;
    }
}
