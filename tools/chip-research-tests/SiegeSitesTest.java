package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.SiegeSites.Contact;
import com.merlinkitsune.astral_dice.research.SiegeSites.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;

final class SiegeSitesTest {
    private SiegeSitesTest() {}

    private static void check(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    private static Contact at(int x, int y, int z) {
        return new Contact(new BlockPos(x, y, z), null);
    }

    static void run() {
        // Vanilla base_floor, tower_top and ship template sizes, placed in different chunks.
        var base = new BoundingBox(-10, 70, 0, -1, 73, 9);
        var tower = new BoundingBox(-9, 100, 0, -1, 104, 8);
        var ship = new BoundingBox(51, 90, 0, 63, 113, 28);
        String end = "minecraft:the_end";
        String cityId = end + "/minecraft:end_city/4294967295";
        var city = new Site(cityId, new BoundingBox(-10, 70, 0, 63, 113, 28), true,
                p -> base.isInside(p) || tower.isInside(p) || ship.isInside(p));
        var otherBase = new BoundingBox(80, 70, 0, 89, 73, 9);
        var other = new Site(end + "/minecraft:end_city/5", otherBase, true, otherBase::isInside);
        SiegeSites.Lookup lookup = (x, z, nearby) -> {
            if (nearby) return List.of(); // the origin is not loaded for this fixture
            if (x == -1 || (x == 3 && z == 0)) return List.of(city);
            if (x == 5) return List.of(other);
            return List.of();
        };

        Contact outside = at(71, 85, 3);
        Contact entrance = at(-7, 72, 9);
        Contact top = at(-5, 103, 4);
        Contact cabin = at(57, 94, 8);
        Contact bow = at(59, 96, 27); // no direct reference in the far chunk
        Contact shell = new Contact(new BlockPos(64, 104, 6), new BlockPos(63, 104, 6));
        Contact roof = new Contact(new BlockPos(57, 114, 7), new BlockPos(57, 113, 7));
        var p = new ResearchJournal.Project(ResearchTopic.ADVANCED, new CompoundTag());
        ResearchChallenges.startBlessing(p);
        int kills = 0;
        for (Contact hit : List.of(entrance, top, cabin, bow, shell, roof)) {
            check(SiegeSites.battle(p, end, hit, hit == top ? cabin : outside, lookup, hit == shell), "city kill " + hit);
            check(p.value("total") == ++kills && p.progress(3) == kills / 6, "one credit per kill");
            if (kills < 6) {
                check(p.tag().get("roundSites") instanceof CompoundTag round
                        && round.size() == 1 && round.contains(cityId), "one city across every part");
            }
        }
        check(p.value("siegeSpent") == 1 && p.value("elite") == 1, "city completed once");
        check(!p.tag().contains("roundSites"), "completion drops bounds");
        check(!SiegeSites.battle(p, end, at(83, 72, 9), outside, lookup, true), "one city per blessing");
        ResearchChallenges.startBlessing(p);
        check(!SiegeSites.battle(p, end, outside, cabin, lookup, true), "same ship next blessing");
        check(SiegeSites.battle(p, end, cabin, at(83, 72, 9), lookup, true), "completed and new city together");
        check(p.tag().get("roundSites") instanceof CompoundTag active && active.size() == 1
                && active.contains(other.key()), "completed city never reopens");
        for (int n = 1; n < 6; n++) {
            check(SiegeSites.battle(p, end, outside, at(83, 72, 9), lookup, false), "player in second city");
        }
        check(p.done(3), "two distinct cities required");

        var q = new ResearchJournal.Project(ResearchTopic.ADVANCED, new CompoundTag());
        check(!SiegeSites.battle(q, end, bow, outside, lookup, true), "no reference or prior match");
        check(SiegeSites.battle(q, end, entrance, outside, lookup, false), "independent player");
        check(!SiegeSites.battle(q, "other:the_end", bow, outside, lookup, true), "no cross-dimension fallback");
        check(!SiegeSites.battle(q, end, at(64, 104, 6), outside, lookup, true), "no blanket margin");
        Contact air = new Contact(new BlockPos(-3, 114, 3), new BlockPos(-3, 113, 3));
        check(!SiegeSites.battle(q, end, air, outside, lookup, false), "a gap is not a roof");
        check(!SiegeSites.battle(q, end, at(59, 69, 27), outside, lookup, false), "below the city");
        check(SiegeSites.battle(q, end, outside, bow, lookup, true), "player in a sparse chunk");
        check(q.value("total") == 2 && q.value("elite") == 1, "one extra qualifying kill");
        check(SiegeSites.battle(q, end, at(83, 72, 9), outside, lookup, false), "independent nearby start");
        check(q.value("total") == 2, "other city does not pool kills");
        Contact bowShell = new Contact(new BlockPos(64, 104, 27), new BlockPos(63, 104, 27));
        Contact aboveShip = at(57, 115, 7);
        check(SiegeSites.battle(q, end, bowShell, aboveShip, lookup, true),
                "player chunk confirms the target's attachment in a sparse chunk");
        check(SiegeSites.battle(q, end, aboveShip, bowShell, lookup, true) && q.value("total") == 4,
                "a start found from either endpoint can confirm the other one");
        ResearchChallenges.resetRound(q);
        check(!SiegeSites.battle(q, end, bow, outside, lookup, true), "interrupt drops bounds");

        // A legacy round has counters but no saved geometry. A confirmed hit can fill it in.
        check(ResearchChallenges.battle(q, cityId, false), "legacy kill");
        check(!SiegeSites.battle(q, end, bow, outside, lookup, true), "missing bounds cannot match");
        var keep = new Site(end + "/custom:keep/1", base, false, base::isInside);
        Contact singleRoof = new Contact(new BlockPos(-4, 74, 6), new BlockPos(-4, 73, 6));
        check(!SiegeSites.battle(q, end, singleRoof, outside, (x, z, near) -> List.of(keep), true),
                "single-piece boundary is unchanged");
        check(SiegeSites.battle(q, end, entrance, entrance, (x, z, near) -> List.of(keep, city, city), true), "overlap");
        check(q.tag().get("roundSites") instanceof CompoundTag round && round.size() == 2
                && round.get(keep.key()) instanceof CompoundTag single && !single.contains("bounds")
                && ResearchNbt.number(single, "total") == 1, "single-piece overlap stays independent");
        check(SiegeSites.battle(q, end, bow, outside, lookup, false) && q.value("total") == 3,
                "legacy count and cached hit, without duplicate credit");
        ResearchChallenges.startBlessing(q);
        check(!SiegeSites.battle(q, end, bow, outside, lookup, true), "next blessing drops incomplete bounds");
        var r = new ResearchJournal.Project(ResearchTopic.ADVANCED, new CompoundTag());
        SiegeSites.Lookup nearby = (x, z, near) -> near && x == 3 && z == 0
                ? List.of(city, city, other) : List.of();
        check(SiegeSites.battle(r, end, bow, outside, nearby, false), "first kill on unreferenced bow");
        check(SiegeSites.battle(r, end, bowShell, outside, nearby, true), "sparse outer wall via loaded neighbor");
        Contact bowRoof = new Contact(new BlockPos(57, 114, 27), new BlockPos(57, 113, 27));
        check(SiegeSites.battle(r, end, outside, bowRoof, nearby, false) && r.value("total") == 3,
                "player on a sparse roof");
        check(!SiegeSites.battle(r, end, at(64, 104, 27), outside, nearby, true), "no adjacency credit");
        check(!SiegeSites.battle(r, end, outside, outside, nearby, true), "nearby starts without contact");
        ResearchChallenges.resetRound(r);
        check(!SiegeSites.battle(r, end, at(46, 95, 20), outside, nearby, true), "neighbor envelope alone is insufficient");
        check(SiegeSites.battle(r, end, entrance, outside, lookup, false), "new round confirmed");
        CompoundTag entry = ResearchJournal.child(ResearchJournal.child(r.tag(), "roundSites"), cityId);
        entry.putIntArray("bounds", new int[]{0, 1});
        check(!SiegeSites.battle(r, end, bow, outside, lookup, false), "truncated bounds");
        entry.putInt("bounds", 1);
        check(!SiegeSites.battle(r, end, bow, outside, lookup, false), "wrong geometry type");
        var s = new ResearchJournal.Project(ResearchTopic.ADVANCED, new CompoundTag());
        s.remember("sites", other.key(), 2);
        SiegeSites.Lookup mixed = (x, z, near) -> near ? nearby.starts(x, z, true) : lookup.starts(x, z, false);
        check(SiegeSites.battle(s, end, bow, at(83, 72, 9), mixed, false),
                "completed city cannot hide a first sparse kill in another city");
        var replay = new ResearchJournal.Project(ResearchTopic.ADVANCED, new CompoundTag());
        replay.remember("sites", cityId, 2);
        boolean clean = !SiegeSites.battle(replay, end, bow, outside, nearby, true)
                && !replay.tag().contains("roundSites");
        var remote = new ResearchJournal.Project(ResearchTopic.ADVANCED, new CompoundTag());
        boolean both = SiegeSites.battle(remote, end, bowShell, at(83, 72, 9), mixed, true)
                && remote.tag().get("roundSites") instanceof CompoundTag pair
                && pair.contains(cityId) && pair.contains(other.key()) && pair.size() == 2;
        var attached = new ResearchJournal.Project(ResearchTopic.ADVANCED, new CompoundTag());
        // Body in chunk 4, attachment in 3, the only loaded reference in 2.
        boolean edge = SiegeSites.battle(attached, end, bowShell, outside,
                (x, z, near) -> near && x == 2 && z == 1 ? List.of(city) : List.of(), false);
        check(clean && both && edge, "sparse starts: clean replay=" + clean + ", active overlap=" + both
                + ", support neighbor=" + edge);
        System.out.println("PASS siege: End City towers, ship, sparse references, surfaces, legacy and distinct starts");
    }
}
