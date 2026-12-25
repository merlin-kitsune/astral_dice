package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;
import static com.merlinkitsune.astral_dice.research.ResearchNbt.text;

/** Server-side counters, separated from loader events so the transition rules can be exercised offline. */
final class ResearchChallenges {
    static final int SIGN = 1;
    static final int CARD = 2;
    static final int KILL = 4;
    static final int PURSUIT_DIM_ELITES = 2;
    static final int PURSUIT_MIN_DIMS = 2;
    static final int PURSUIT_TOTAL_ELITES = 8;
    private static final int MAX_DETAIL_ENTRIES = 32;

    private ResearchChallenges() {}

    static boolean clearMob(Project p, String type, boolean elite) {
        if (p.done(1)) return false;
        int prevProgress = p.progress(1);
        int prevTypes = p.value("types");
        int prevElites = p.value("elites");
        p.progress(1, prevProgress + 1);
        p.set("types", p.remember("enemies", type, 3));
        if (elite) p.set("elites", Math.min(3, prevElites + 1));
        if (p.progress(1) == 24 && p.value("elites") == 3 && p.value("types") == 3) p.finish(1);
        return p.progress(1) != prevProgress || p.value("types") != prevTypes || p.value("elites") != prevElites;
    }

    private static CompoundTag syncGlobalElites(Project p) {
        CompoundTag all = child(p.tag(), "pursuits");
        CompoundTag globalElites = child(p.tag(), "pursuitElites");
        if (globalElites.size() == 0) {
            int order = 0;
            for (String dimKey : ResearchNbt.keys(all)) {
                if (all.get(dimKey) instanceof CompoundTag w && w.get("elites") instanceof CompoundTag we) {
                    for (String ek : ResearchNbt.keys(we)) {
                        if (!globalElites.contains(ek)) globalElites.putInt(ek, ++order);
                    }
                }
            }
        }
        return globalElites;
    }

    static boolean pursue(Project p, String dimension, String type, boolean elite) {
        if (p.done(2) || !elite || dimension == null || dimension.isEmpty() || type == null || type.isEmpty()) return false;
        CompoundTag all = child(p.tag(), "pursuits");
        CompoundTag globalElites = syncGlobalElites(p);
        if (globalElites.contains(type)) return false;
        CompoundTag world = child(all, dimension);
        CompoundTag elites = child(world, "elites");
        int nextOrder = 0;
        for (String key : ResearchNbt.keys(globalElites)) {
            nextOrder = Math.max(nextOrder, ResearchNbt.number(globalElites, key));
        }
        elites.putBoolean(type, true);
        globalElites.putInt(type, nextOrder + 1);
        if (elites.size() >= PURSUIT_DIM_ELITES) {
            world.putBoolean("passed", true);
        }
        int total = globalElites.size();
        int qualifiedDims = pursuitQualifiedDimensions(p);
        p.progress(2, Math.min(PURSUIT_TOTAL_ELITES, total));
        if (total >= PURSUIT_TOTAL_ELITES && qualifiedDims >= PURSUIT_MIN_DIMS) {
            p.finish(2);
            p.tag().remove("pursuits");
            p.tag().remove("pursuitElites");
        }
        return true;
    }

    static int pursuitDimensionElites(Project p, String dimension) {
        if (p.done(2)) return PURSUIT_DIM_ELITES;
        if (dimension == null || !(p.tag().get("pursuits") instanceof CompoundTag all)
                || !(all.get(dimension) instanceof CompoundTag world)) return 0;
        return world.get("elites") instanceof CompoundTag elites ? elites.size() : 0;
    }

    static int pursuitQualifiedDimensions(Project p) {
        if (p.done(2)) return PURSUIT_MIN_DIMS;
        if (!(p.tag().get("pursuits") instanceof CompoundTag all)) return 0;
        int qualified = 0;
        for (String dimKey : ResearchNbt.keys(all)) {
            if (!(all.get(dimKey) instanceof CompoundTag world)) continue;
            int count = world.get("elites") instanceof CompoundTag elites ? elites.size() : 0;
            if (world.contains("passed") || count >= PURSUIT_DIM_ELITES) qualified++;
        }
        return Math.min(PURSUIT_MIN_DIMS, qualified);
    }

    static int pursuitTotalElites(Project p) {
        if (p.done(2)) return PURSUIT_TOTAL_ELITES;
        if (p.tag().get("pursuitElites") instanceof CompoundTag global && global.size() > 0) {
            return Math.min(PURSUIT_TOTAL_ELITES, global.size());
        }
        Set<String> distinct = new HashSet<>();
        if (p.tag().get("pursuits") instanceof CompoundTag all) {
            for (String dimKey : ResearchNbt.keys(all)) {
                if (all.get(dimKey) instanceof CompoundTag w && w.get("elites") instanceof CompoundTag we) {
                    distinct.addAll(ResearchNbt.keys(we));
                }
            }
        }
        return Math.min(PURSUIT_TOTAL_ELITES, distinct.size());
    }

    private record OrderedElite(int order, String id) {}

    static List<ProjectProtocol.DetailEntry> pursuitEliteEntries(Project p) {
        if (p == null || p.done(2)) return List.of();
        List<OrderedElite> ordered = new ArrayList<>();
        if (p.tag().get("pursuitElites") instanceof CompoundTag global && global.size() > 0) {
            for (String key : ResearchNbt.keys(global)) {
                ordered.add(new OrderedElite(ResearchNbt.number(global, key), key));
            }
        } else if (p.tag().get("pursuits") instanceof CompoundTag all) {
            Set<String> seen = new HashSet<>();
            int idx = 0;
            for (String dimKey : ResearchNbt.keys(all)) {
                if (all.get(dimKey) instanceof CompoundTag w && w.get("elites") instanceof CompoundTag we) {
                    for (String ek : ResearchNbt.keys(we)) {
                        if (seen.add(ek)) ordered.add(new OrderedElite(++idx, ek));
                    }
                }
            }
        }
        ordered.sort(Comparator.comparingInt(OrderedElite::order).thenComparing(OrderedElite::id));
        List<ProjectProtocol.DetailEntry> result = new ArrayList<>(Math.min(MAX_DETAIL_ENTRIES, ordered.size()));
        for (OrderedElite item : ordered) {
            if (result.size() >= MAX_DETAIL_ENTRIES) break;
            result.add(new ProjectProtocol.DetailEntry(ResearchPlatform.entityNameKey(item.id()), 1, 1, true));
        }
        return result;
    }

    static void absorbed(Project p, String id) {
        if (p.done(1)) return;
        int count = p.remember("absorbed", id, 10);
        p.progress(1, count);
        if (count == 10) p.finish(1);
    }

    static boolean surgeKill(Project p, int charges, boolean tracked) {
        if (p.done(2) || p.value("surge") != 1 || charges < 8 || !tracked) return false;
        int before = p.progress(2);
        p.increment(2);
        return p.progress(2) != before || p.done(2);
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
