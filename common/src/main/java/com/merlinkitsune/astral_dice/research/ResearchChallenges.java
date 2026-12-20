package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.nbt.CompoundTag;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchNbt.text;

/** Server-side counters, separated from loader events so the transition rules can be exercised offline. */
final class ResearchChallenges {
    static final int SIGN = 1;
    static final int CARD = 2;
    static final int KILL = 4;

    private ResearchChallenges() {}

    static void clearMob(Project p, String type, boolean elite) {
        if (p.done(1)) return;
        p.progress(1, p.progress(1) + 1);
        p.set("types", p.remember("enemies", type, 3));
        if (elite) p.set("elites", Math.min(3, p.value("elites") + 1));
        if (p.progress(1) == 24 && p.value("elites") == 3 && p.value("types") == 3) p.finish(1);
    }

    static void lock(Project p, String dimension, String id, long now) {
        p.tag().putString("target", id);
        p.tag().putString("world", dimension);
        p.tag().putLong("deadline", now + 600L);
    }

    static void pursue(Project p, String dimension, String id, String type, boolean elite, long now) {
        if (p.done(2) || !id.equals(text(p.tag(), "target")) || !dimension.equals(text(p.tag(), "world"))) return;
        p.tag().remove("target");
        if (now >= ResearchNbt.ticks(p.tag(), "deadline")) return;
        CompoundTag world = child(child(p.tag(), "pursuits"), dimension);
        if (world.contains("passed")) return;
        CompoundTag types = child(world, "types");
        CompoundTag elites = child(world, "elites");
        if (types.size() < 4) types.putBoolean(type, true);
        if (elite && elites.size() < 2) elites.putBoolean(type, true);
        if (types.size() == 4 && elites.size() == 2) {
            world.putBoolean("passed", true);
            p.increment(2);
        }
    }

    static void absorbed(Project p, String id) {
        if (p.done(1)) return;
        int count = p.remember("absorbed", id, 10);
        p.progress(1, count);
        if (count == 10) p.finish(1);
    }

    static void surgeKill(Project p, int charges, boolean tracked) {
        if (p.value("surge") == 1 && charges >= 8 && tracked) p.increment(2);
    }

    static void surge(Project p, boolean starting) {
        if (p.done(2)) return;
        p.set("surge", starting ? 1 : 0);
        p.progress(2, 0);
    }

    static void startBlessing(Project p) {
        p.set("spent", 0);
        resetRound(p);
    }

    static void resetRound(Project p) {
        p.set("pair", 0);
        p.set("actions", 0);
        p.tag().remove("site");
        p.set("total", 0);
        p.set("elite", 0);
        p.set("dice", 0);
        p.set("cards", 0);
    }

    static void schoolChanged(Project p, int pair) {
        if (p.value("pair") != 0 && p.value("pair") != pair) {
            resetRound(p);
            p.set("spent", 1);
        }
    }

    static void action(Project p, int pair, int action) {
        if (p.done(2) || !p.done(1) || p.value("spent") != 0) return;
        schoolChanged(p, pair);
        if (p.value("spent") != 0 || Integer.bitCount(pair) != 2) return;
        p.set("pair", pair);
        int actions = p.value("actions") | action;
        p.set("actions", actions);
        if (actions == (SIGN | CARD | KILL)) {
            p.increment(2);
            p.set("spent", 1);
        }
    }

    static boolean eligibleSite(Project p, String site) {
        if (!p.done(2) || p.done(3) || p.value("spent") != 0) return false;
        if (p.tag().contains("site")) return text(p.tag(), "site").equals(site);
        return !(p.tag().get("sites") instanceof CompoundTag passed && passed.contains(site));
    }

    static boolean battle(Project p, String site, boolean dice, boolean elite, float health) {
        if ((!elite && health < 20) || !eligibleSite(p, site)) return false;
        p.tag().putString("site", site);
        p.set("total", Math.min(6, p.value("total") + 1));
        if (dice) p.set("dice", Math.min(2, p.value("dice") + 1));
        else p.set("cards", 1);
        if (elite) p.set("elite", 1);
        if (p.value("total") >= 6 && p.value("elite") == 1 && p.value("dice") >= 2 && p.value("cards") >= 1) {
            p.remember("sites", site, 2);
            p.increment(3);
            p.set("spent", 1);
        }
        return true;
    }
}
