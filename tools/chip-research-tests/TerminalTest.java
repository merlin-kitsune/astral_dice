package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.event.MonsterRank;
import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import com.merlinkitsune.astral_dice.research.TerminalState.DrillStatus;
import com.merlinkitsune.astral_dice.screen.TerminalLayout;
import com.merlinkitsune.starengine.api.astral.PackAccess.Mode;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.merlinkitsune.astral_dice.research.ResearchTopic.*;

public final class TerminalTest {
    private static void check(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    private static Project start(ResearchTopic topic) {
        ResearchJournal journal = new ResearchJournal(new CompoundTag());
        check(journal.accept(topic), "accept " + topic);
        return journal.project(topic);
    }

    private static void journal() {
        CompoundTag save = new CompoundTag();
        ResearchJournal player = new ResearchJournal(save);
        check(player.firstJoin() && !player.firstJoin(), "one starter");
        for (var topic : ALL) {
            check(!player.confirm(topic), "no progress");
            player.markSeen(topic);
            check(player.accept(topic) && !player.accept(topic), "independent acceptance");
        }
        ResearchJournal clone = new ResearchJournal(save.copy());
        check(!clone.firstJoin(), "starter repeated after clone");
        check(!new ResearchJournal(new CompoundTag()).accepted(STARLIGHT), "other player inherited progress");
        for (var topic : ALL) {
            check(clone.seen(topic) && clone.accepted(topic), "archive state after copy");
            Project p = clone.project(topic);
            p.read(0);
            check(p.readMask() == 0, "unearned mail");
            if (topic == ADVANCED) {
                Project outOfOrder = start(ADVANCED);
                check(outOfOrder.finish(3) && !outOfOrder.done(1) && !outOfOrder.done(2), "advanced job 3 out of order");
                check(outOfOrder.finish(2) && !outOfOrder.done(1), "advanced job 2 out of order");
            }
            for (int i = 1; i < topic.jobs(); i++) {
                check(p.finish(i) && !p.finish(i), "job counted twice");
                p.read(i);
            }
            check(!clone.confirm(topic), "missing bill");
            Map<ResearchTopic.Cost, Integer> held = new HashMap<>();
            for (var cost : topic.costs) held.put(cost, cost.count());
            var last = topic.costs.get(topic.costs.size() - 1);
            held.put(last, last.count() - 1);
            check(!ResearchTasks.pay(p, held::get, held::remove) && held.size() == topic.costs.size(), "partial charge");
            held.put(last, last.count());
            check(ResearchTasks.pay(p, held::get, held::remove) && held.isEmpty() && p.done(0), "direct payment without crafting");
            check(!ResearchTasks.pay(p, held::get, held::remove), "payment replay");
            check(p.order() == (topic == ADVANCED ? 0x1432 : 0x132), "chronological replies");
            check(clone.confirm(topic) && !clone.confirm(topic), "one confirmation");
            if (topic != ADVANCED) check(clone.archived(topic) && !clone.pending(), "ordinary timing");
        }
        check(!player.archived(HEALING), "mutable copy");
        check(clone.pending() && !clone.archived(ADVANCED), "unearned neon");
        check(!clone.advanceRecording(2) && clone.advanceRecording(0) && !clone.advanceRecording(0), "recording position");
        check(clone.advanceRecording(1) && clone.advanceRecording(2) && !clone.advanceRecording(3), "recording end");
        check(clone.receiveRecording() && !clone.receiveRecording() && clone.archived(ADVANCED), "double grant");
        player.project(ADVANCED).finish(0);
        for (int i = 1; i < 4; i++) player.project(ADVANCED).finish(i);
        check(player.confirm(ADVANCED), "advanced paid first");
        ResearchJournal resume = new ResearchJournal(save.copy());
        check(resume.pending() && resume.receiveRecording() && !resume.pending(), "resume and skip");
        check(!resume.confirm(ADVANCED), "used drive on replay");
    }

    private static void trade() {
        Project p = start(STARLIGHT);
        for (int trader = 0; trader < 5; trader++) {
            String id = "vendor" + trader;
            for (int i = 0; i < 4; i++) {
                check(ResearchTrade.sale(p, id, "d", 0, 0), "trade " + i);
            }
            check(p.progress(1) == trader && ResearchTrade.lastVendorTrades(p) == 4, "four trades are insufficient");
            check(ResearchTrade.sale(p, id, "d", 0, 0), "fifth trade completes vendor");
            check(p.progress(1) == trader + 1, "five separate vendors");
            check(!ResearchTrade.sale(p, id, "d", 0, 0), "completed vendor does not double-count");
        }
        check(p.done(1), "five separate vendors");
        // Legacy vendor migration: sales + buys summed into trades.
        Project legacyVendor = start(STARLIGHT);
        CompoundTag vendors = new CompoundTag();
        CompoundTag vA = new CompoundTag();
        vA.putInt("sales", 3);
        vA.putInt("buys", 2);
        vendors.put("legacyA", vA);
        CompoundTag vB = new CompoundTag();
        vB.putInt("sales", 2);
        vB.putInt("buys", 1);
        vendors.put("legacyB", vB);
        legacyVendor.tag().put("vendors", vendors);
        ResearchTrade.reconcileLegacy(legacyVendor);
        check(legacyVendor.progress(1) == 1 && !legacyVendor.done(1), "legacy vendor A auto-passed at 5 combined trades");
        check(ResearchTrade.sale(legacyVendor, "legacyB", "d", 0, 0) && ResearchTrade.lastVendorTrades(legacyVendor) == 4, "legacy vendor B at 4");
        check(ResearchTrade.sale(legacyVendor, "legacyB", "d", 0, 0) && legacyVendor.progress(1) == 2, "legacy vendor B completed at 5");
        check(!ResearchTrade.lootChestCollected(p, "c1"), "cannot collect unknown chest");
        check(ResearchTrade.lootChestFound(p, "c1"), "pending chest 1");
        check(ResearchTrade.pendingChestCount(p) == 1 && p.value("chestCount") == 0, "pending not counted yet");
        check(ResearchTrade.lootChestCollected(p, "c1") && !ResearchTrade.lootChestCollected(p, "c1"), "collected once");
        check(!ResearchTrade.lootChestFound(p, "c1"), "already collected chest ignored");
        check(ResearchTrade.lootChestFound(p, "c2") && ResearchTrade.lootChestCollected(p, "c2"), "chest 2");
        check(p.value("chestCount") == 2 && p.progress(2) == 0, "two chests insufficient");
        check(ResearchTrade.lootChestFound(p, "c3") && ResearchTrade.lootChestCollected(p, "c3"), "chest 3");
        check(p.value("chestCount") == 3 && ResearchTrade.pendingChestCount(p) == 0 && p.progress(2) == 1 && !p.done(2), "chest goal complete");
        for (int i = 0; i < 127; i++) ResearchTrade.mine(p, 0);
        check(p.progress(2) == 1 && !p.done(2), "127 ores insufficient");
        ResearchTrade.mine(p, 0);
        check(p.done(2) && p.progress(2) == 2, "128 ores of any allowed mix complete");
        // Verify ore goal can also finish before chest goal, and stale progress is overwritten cleanly.
        Project p2 = start(STARLIGHT);
        p2.progress(2, 2);
        for (int i = 0; i < 100; i++) ResearchTrade.mine(p2, 2);
        for (int i = 0; i < 27; i++) ResearchTrade.mine(p2, 1);
        check(p2.progress(2) == 0 && !p2.done(2), "stale progress overwritten when mining");
        ResearchTrade.mine(p2, 0);
        check(p2.progress(2) == 1 && !p2.done(2), "mixed 128 ores finished before chests");
        for (String key : List.of("a", "b", "c")) {
            ResearchTrade.lootChestFound(p2, key);
            ResearchTrade.lootChestCollected(p2, key);
        }
        check(p2.done(2) && p2.progress(2) == 2, "chests finished after ores");
        BlockPos pos = new BlockPos(12, 64, -34);
        UUID cartId = UUID.fromString("12345678-1234-1234-1234-123456789abc");
        check(("minecraft:overworld/" + pos.asLong()).equals(ResearchTrade.targetKey("minecraft:overworld", new LootrCompat.Target(pos, null))), "lootr block key");
        check(("minecraft:overworld/" + cartId).equals(ResearchTrade.targetKey("minecraft:overworld", new LootrCompat.Target(null, cartId))), "lootr entity key");
        check(ResearchTrade.targetKey("minecraft:overworld", new LootrCompat.Target(null, null)) == null, "lootr null target");
    }

    private static void farm() {
        Project p = start(HEALING);
        String[] crops = {
                "minecraft:wheat", "farmersdelight:cabbages",
                "minecraft:sweet_berry_bush", "minecraft:pumpkin"
        };
        // Harvesting before planting does not count.
        ResearchFarm.harvest(p, crops[0]);
        check(p.progress(1) == 0 && ResearchFarm.cropEntries(p).isEmpty(), "unplanted harvest ignored");

        for (int i = 0; i < crops.length; i++) {
            ResearchFarm.registerCrop(p, crops[i]);
            check(ResearchFarm.cropCount(p, crops[i]) == 0, "registered crop starts at 0");
            for (int n = 0; n < 15; n++) {
                ResearchFarm.harvest(p, crops[i]);
            }
            check(p.progress(1) == i, "15 harvests insufficient for " + crops[i]);
            int[] top = ResearchFarm.topCropCounts(p);
            check(top[0] == (i > 0 ? 16 : 15), "top crop count before finish");
            ResearchFarm.harvest(p, crops[i]);
            check(p.progress(1) == i + 1, "crop completed " + crops[i]);
        }
        check(p.done(1), "four registered crops complete job 1 at 16 each");

        // Order preserved & extra 5th planted crop supported.
        Project ordered = start(HEALING);
        ResearchFarm.registerCrop(ordered, "minecraft:wheat");
        ResearchFarm.registerCrop(ordered, "minecraft:potatoes");
        ResearchFarm.registerCrop(ordered, "minecraft:beetroots");
        ResearchFarm.registerCrop(ordered, "minecraft:carrots");
        ResearchFarm.registerCrop(ordered, "minecraft:nether_wart");
        var entries = ResearchFarm.cropEntries(ordered);
        check(entries.size() == 5, "five registered crops listed");
        check(entries.get(0).key().contains("wheat") && entries.get(1).key().contains("potato")
                && entries.get(2).key().contains("beetroot") && entries.get(3).key().contains("carrot")
                && entries.get(4).key().contains("nether_wart"), "crop entry order preserved: " + entries);

        String[] species = {"minecraft:cow", "minecraft:pig", "minecraft:sheep"};
        ResearchFarm.birth(p, species[0], "id0");
        ResearchFarm.birth(p, species[0], "id0");
        ResearchFarm.birth(p, species[0], "id1");
        check(p.progress(2) == 1 && !p.done(2), "duplicate or extra young of same species must not double-count");
        var spEntries = ResearchFarm.speciesEntries(p);
        check(spEntries.size() == 1 && spEntries.get(0).key().contains("cow"), "species entry tracked in order");
        ResearchFarm.birth(p, species[1], "id2");
        check(p.progress(2) == 2 && !p.done(2), "two species insufficient");
        spEntries = ResearchFarm.speciesEntries(p);
        check(spEntries.size() == 2 && spEntries.get(1).key().contains("pig"), "second species order preserved");
        ResearchFarm.birth(p, species[2], "id3");
        check(p.done(2), "three distinct species complete job 2");

        // Legacy crop + breeding NBT migration (crop0=32 -> passed, crop1=18 -> auto-passed at 16, crop2=10 -> 10/16).
        Project legacy = start(HEALING);
        legacy.set("crop0", 32);
        legacy.set("crop1", 18);
        legacy.set("crop2", 10);
        CompoundTag oldPlots = new CompoundTag();
        for (int n = 0; n < 10; n++) oldPlots.putBoolean("d/" + n, true);
        legacy.tag().put("plots2", oldPlots);
        legacy.progress(1, 1);
        CompoundTag oldSpecies = new CompoundTag();
        CompoundTag cow = new CompoundTag(), cowYoung = new CompoundTag();
        cowYoung.putBoolean("c1", true);
        cowYoung.putBoolean("c2", true);
        cow.put("young", cowYoung);
        oldSpecies.put("minecraft:cow", cow);
        CompoundTag pig = new CompoundTag(), pigYoung = new CompoundTag();
        pigYoung.putBoolean("p1", true);
        pig.put("young", pigYoung);
        oldSpecies.put("minecraft:pig", pig);
        CompoundTag sheep = new CompoundTag(), sheepYoung = new CompoundTag();
        sheepYoung.putBoolean("s1", true);
        sheep.put("young", sheepYoung);
        oldSpecies.put("minecraft:sheep", sheep);
        legacy.tag().put("species", oldSpecies);

        ResearchFarm.reconcileLegacy(legacy);
        int[] migrated = ResearchFarm.topCropCounts(legacy);
        check(migrated[0] == 16 && migrated[1] == 16 && migrated[2] == 10 && migrated[3] == 0,
                "legacy crop counts migrated to cap 16: " + java.util.Arrays.toString(migrated));
        check(legacy.progress(1) == 2 && !legacy.done(1), "legacy crop1>=16 auto-passed");
        check(!legacy.tag().contains("crop0") && !legacy.tag().contains("plots2"), "legacy crop tags cleaned");
        check(legacy.done(2), "legacy species reconciled to done");

        // Legacy progress(2) == 3 without done(2).
        Project legacyDone = start(HEALING);
        legacyDone.progress(2, 3);
        ResearchFarm.reconcileLegacy(legacyDone);
        check(legacyDone.done(2), "legacy progress(2)==3 completes job 2");
    }

    private static void markAndCharge() {
        Project mixed = start(MARK);
        ResearchChallenges.markKill(mixed, MonsterRank.NORMAL, "minecraft:zombie", "d", true, false);
        var enhanced = ResearchChallenges.markKill(mixed, MonsterRank.ENHANCED, "minecraft:zombie", "d", true, false);
        ResearchChallenges.markKill(mixed, MonsterRank.ENHANCED, "minecraft:skeleton", "d", true, false);
        check(enhanced.clearChanged() && !enhanced.pursuitChanged() && mixed.progress(1) == 3
                        && mixed.value("types") == 2 && mixed.value("elites") == 0,
                "enhanced kills count under their original type without elite credit");
        var ignored = ResearchChallenges.markKill(mixed, MonsterRank.ENHANCED, "minecraft:zombie", "n", false, true);
        check(!ignored.clearChanged() && !ignored.pursuitChanged() && mixed.progress(1) == 3
                        && mixed.progress(2) == 0 && ResearchChallenges.pursuitTotalElites(mixed) == 0,
                "enhanced dice kills do not count for either task");
        ResearchChallenges.markKill(mixed, MonsterRank.ELITE, "minecraft:witch", "d", true, false);
        check(mixed.progress(1) == 4 && mixed.value("types") == 3 && mixed.value("elites") == 1,
                "listed elite still counts for clear");
        ResearchChallenges.markKill(mixed, MonsterRank.ELITE, "minecraft:witch", "d", false, true);
        ResearchChallenges.markKill(mixed, MonsterRank.BOSS, "minecraft:wither", "d", false, true);
        check(mixed.progress(1) == 4 && mixed.progress(2) == 2 && ResearchChallenges.pursuitQualifiedDimensions(mixed) == 1,
                "elite and boss dice kills count for pursuit only");

        Project mark = start(MARK);
        for (int i = 0; i < 24; i++) ResearchChallenges.clearMob(mark, "a", false);
        check(!mark.done(1), "missing elites and types");
        for (String kind : List.of("a", "a", "b", "c")) ResearchChallenges.clearMob(mark, kind, true);
        check(mark.done(1) && mark.progress(1) == 24, "top up after 24");
        ResearchChallenges.pursue(mark, "d", "a", false);
        check(mark.progress(2) == 0 && ResearchChallenges.pursuitTotalElites(mark) == 0, "non-elite ignored");
        // 6 distinct elites in first dim: qualified dims = 1, still not done (needs 8 total & >=2 dims).
        for (String kind : List.of("a", "a", "b", "c", "d", "e", "f")) {
            ResearchChallenges.pursue(mark, "d", kind, true);
        }
        check(!mark.done(2) && mark.progress(2) == 6
                && ResearchChallenges.pursuitDimensionElites(mark, "d") == 6
                && ResearchChallenges.pursuitQualifiedDimensions(mark) == 1
                && ResearchChallenges.pursuitTotalElites(mark) == 6, "six elites in one dim tracked without cap");
        // Cross-dimension duplicates ignored.
        for (String kind : List.of("a", "b", "c", "d", "e", "f")) {
            ResearchChallenges.pursue(mark, "n", kind, true);
        }
        check(!mark.done(2) && ResearchChallenges.pursuitDimensionElites(mark, "n") == 0
                && ResearchChallenges.pursuitTotalElites(mark) == 6, "cross-dimension duplicate elites ignored");
        var eliteEntries = ResearchChallenges.pursuitEliteEntries(mark);
        check(eliteEntries.size() == 6 && eliteEntries.get(0).key().endsWith(".a")
                && eliteEntries.get(5).key().endsWith(".f"), "pursuit entries preserved in order: " + eliteEntries);
        // 1 new elite in second dim: 7 total, 1 qualified dim.
        ResearchChallenges.pursue(mark, "n", "g", true);
        check(!mark.done(2) && mark.progress(2) == 7
                && ResearchChallenges.pursuitDimensionElites(mark, "n") == 1
                && ResearchChallenges.pursuitQualifiedDimensions(mark) == 1, "seven elites insufficient");
        // 2nd new elite in second dim: 8 total & 2 qualified dims -> complete!
        ResearchChallenges.pursue(mark, "n", "h", true);
        check(mark.done(2) && mark.progress(2) == 8 && ResearchChallenges.pursuitTotalElites(mark) == 8
                && ResearchChallenges.pursuitQualifiedDimensions(mark) == 2, "6+2 pursuit completes");

        // 8 elites in a single dim must NOT soft-lock; killing 2 new elites in second dim completes.
        Project oneDim = start(MARK);
        for (String kind : List.of("e1", "e2", "e3", "e4", "e5", "e6", "e7", "e8")) {
            ResearchChallenges.pursue(oneDim, "d", kind, true);
        }
        check(!oneDim.done(2) && oneDim.progress(2) == 8
                && ResearchChallenges.pursuitQualifiedDimensions(oneDim) == 1, "8 in one dim waits for 2nd dim");
        ResearchChallenges.pursue(oneDim, "n", "e9", true);
        check(!oneDim.done(2) && ResearchChallenges.pursuitDimensionElites(oneDim, "n") == 1, "9th elite, 1 in 2nd dim");
        ResearchChallenges.pursue(oneDim, "n", "e10", true);
        check(oneDim.done(2) && oneDim.progress(2) == 8, "10th elite (2nd in 2nd dim) finishes without soft-lock");
        Project charge = start(CHARGE);
        for (int i = 0; i < 9; i++) {
            ResearchChallenges.absorbed(charge, "id" + i);
            ResearchChallenges.absorbed(charge, "id" + i);
        }
        check(!charge.done(1), "duplicate repulsion");
        ResearchChallenges.absorbed(charge, "last");
        ResearchChallenges.surgeKill(charge, true);
        check(charge.done(1) && charge.progress(2) == 0, "no active");
        ResearchChallenges.surge(charge, true);
        ResearchChallenges.surgeKill(charge, true);
        ResearchChallenges.surge(charge, false);
        check(charge.progress(2) == 0, "surge reset");
        ResearchChallenges.surge(charge, true);
        ResearchChallenges.surgeKill(charge, false);
        check(charge.progress(2) == 0, "untracked kill ignored");
        for (int i = 0; i < 3; i++) ResearchChallenges.surgeKill(charge, true);
        check(charge.progress(2) == 3 && !charge.done(2), "three tracked kills");
        ResearchChallenges.surgeKill(charge, true);
        ResearchChallenges.surge(charge, false);
        check(charge.done(2), "kept valid surge");
    }

    private static void advanced() {
        var view = new TerminalState();
        view.set(TerminalState.DRILL_STATUS, DrillStatus.READY.ordinal());
        check(view.drillStatus() == DrillStatus.NO_BLESSING, "ignore a stale round without a flash");
        view.set(TerminalState.INSTALLED, ADVANCED.ordinal() + 1);
        check(view.drillStatus() == DrillStatus.READY, "advanced flash status");
        view.set(TerminalState.DRILL_STATUS, -1);
        check(view.drillStatus() == DrillStatus.NO_BLESSING, "negative status");
        view.set(TerminalState.DRILL_STATUS, 128);
        check(view.drillStatus() == DrillStatus.NO_BLESSING, "oversized status");
        check(DrillStatus.of(false, 3, 1) == DrillStatus.NO_BLESSING, "ended blessing hides previous attempt");
        check(DrillStatus.of(true, 0, 0) == DrillStatus.NEED_PAIR, "no chips");
        check(DrillStatus.of(true, 4, 0) == DrillStatus.NEED_PAIR, "one school");
        check(DrillStatus.of(true, 7, 0) == DrillStatus.NEED_PAIR, "too many schools");
        check(DrillStatus.of(true, 9, 0) == DrillStatus.READY, "two schools ready");
        check(DrillStatus.of(true, 9, 1) == DrillStatus.PAIR_CHANGED, "switched back still invalid");
        for (int first : List.of(1, 2, 4)) {
            for (int second : List.of(1, 2, 4)) {
                if (first == second) continue;
                Project trial = start(ADVANCED);
                ResearchChallenges.startBlessing(trial);
                check(ResearchChallenges.action(trial, 9, first), "first action");
                check(!ResearchChallenges.action(trial, 9, first), "no duplicated action");
                ResearchChallenges.startBlessing(trial);
                check(ResearchChallenges.action(trial, 9, second), "fresh round");
                check(ResearchChallenges.action(trial, 9, 7 ^ first ^ second) && !trial.done(2), "no carry-over");
                check(ResearchChallenges.action(trial, 9, first) && trial.done(2), "all six permutations");
                check(!ResearchChallenges.action(trial, 9, first) && trial.progress(2) == 1, "single completion");
            }
        }

        // Task 2: Dual Drills does NOT require Task 1; 1 blessing, 2 schools, any order of KILL/CARD/SIGN.
        Project p = start(ADVANCED);
        check(!ResearchChallenges.action(p, 1, ResearchChallenges.SIGN) && p.value("actions") == 0, "only one school");
        check(ResearchChallenges.action(p, 3, ResearchChallenges.SIGN), "first action recorded");
        // Seed Task 3 progress in the same blessing, then switch chip pair -> only Task 2 is invalidated.
        check(ResearchChallenges.battle(p, "cataclysm:overworld/cataclysm:ruined_citadel/2", false), "site kill before pair change");
        ResearchChallenges.schoolChanged(p, 6);
        check(!ResearchChallenges.action(p, 3, ResearchChallenges.CARD), "locked after pair change");
        check(!ResearchChallenges.action(p, 3, ResearchChallenges.KILL), "kill blocked after pair change");
        check(p.progress(2) == 0 && !p.done(2), "changed pair invalidates task 2");
        check(p.value("total") == 1 && p.value("siegeSpent") == 0, "pair change must not wipe task 3 progress");

        // Next blessing: complete Task 2 in 1 blessing in KILL -> CARD -> SIGN order without Task 1.
        ResearchChallenges.startBlessing(p);
        check(ResearchChallenges.action(p, 6, ResearchChallenges.KILL), "boss kill first");
        check(!ResearchChallenges.action(p, 6, ResearchChallenges.KILL), "duplicate kill action ignored");
        check(ResearchChallenges.action(p, 6, ResearchChallenges.CARD), "card second");
        check(ResearchChallenges.action(p, 6, ResearchChallenges.SIGN), "sign third completes task 2");
        check(p.done(2) && p.progress(2) == 1 && p.value("actionSpent") == 1, "one blessing completes task 2");
        check(!p.done(1), "task 2 finished independently of task 1");

        // Task 3: Stronghold Showdown works independently (no Task 2 prerequisite, no HP or combat-type limit).
        Project s = start(ADVANCED);
        ResearchChallenges.startBlessing(s);
        // Overlapping vanilla + modded structure: kills inside both increment both independently.
        String mineshaft = "minecraft:overworld/minecraft:mineshaft/1";
        String citadel = "cataclysm:overworld/cataclysm:ruined_citadel/2";
        check(ResearchChallenges.battle(s, List.of(mineshaft, citadel), false), "overlapping low-hp kill");
        // Separate non-overlapping structure does NOT pool kills with citadel or mineshaft.
        String datapack = "minecraft:overworld/terralith:fortified_keep/9";
        check(ResearchChallenges.battle(s, datapack, true), "separate site elite kill");
        check(s.value("total") == 1 && s.progress(3) == 0, "separate sites must not pool kills");
        // 5 more kills solely inside citadel (including 1 elite) completes citadel (6 total, 1 elite).
        for (int n = 0; n < 4; n++) check(ResearchChallenges.battle(s, citadel, false), "citadel kill " + n);
        check(s.progress(3) == 0 && s.value("total") == 5 && s.value("elite") == 0, "citadel needs elite");
        check(ResearchChallenges.battle(s, citadel, true), "citadel elite completes site 1");
        check(s.progress(3) == 1 && !s.done(3) && s.value("siegeSpent") == 1, "first site finished");
        // Cannot count a second site during the same blessing.
        check(!ResearchChallenges.battle(s, datapack, false), "one site per blessing");
        // Next blessing: same site cannot be repeated.
        ResearchChallenges.startBlessing(s);
        check(!ResearchChallenges.battle(s, citadel, true), "same site twice blocked");
        // Finish 2nd distinct site (datapack structure) with 1 elite + 5 low-HP kills.
        check(ResearchChallenges.battle(s, datapack, true), "datapack elite");
        for (int n = 0; n < 5; n++) check(ResearchChallenges.battle(s, datapack, false), "datapack kill " + n);
        check(s.done(3) && s.progress(3) == 2 && !s.complete(), "two sites complete task 3, bill still required");
    }

    private static void layout() {
        for (int i = 0; i < 36; i++) {
            int x = TerminalLayout.slotX(i), y = TerminalLayout.slotY(i);
            check(TerminalLayout.slotAt(x + 7, y + 7) == i && y + 16 < 286, "inventory slot " + i);
        }
        for (int[] size : new int[][]{{320, 240}, {427, 240}, {640, 360}, {960, 540}}) {
            float scale = TerminalLayout.scale(size[0], size[1]);
            int x = TerminalLayout.originX(size[0], scale), y = TerminalLayout.originY(size[1], scale);
            check(x >= 0 && x + 384 * scale <= size[0] && y >= 0 && y + 286 * scale <= size[1], "bounds");
        }
        String name = "邦妮的清单" + "🙂".repeat(50) + "玩家".repeat(70);
        List<String> wrap = TerminalLayout.wrap(name, s -> 9 * s.codePointCount(0, s.length()));
        check(wrap.size() > 5 && String.join("", wrap).equals(name), "long dialogue");
        for (String line : wrap) {
            check(line.codePointCount(0, line.length()) <= 10 && !Character.isLowSurrogate(line.charAt(0)), "split glyph");
        }
    }

    private static void packResearch() {
        for (boolean grant : List.of(false, true)) {
            for (boolean completed : List.of(false, true)) {
                check(PackResearch.allowed(Mode.DEFAULT, grant, completed) == grant, "default permission");
                check(PackResearch.allowed(Mode.SCRIPT, grant, completed) == grant, "script permission");
                check(PackResearch.allowed(Mode.MIXED, grant, completed) == (grant && completed), "mixed permission");
                check(PackResearch.allowed(Mode.UNLOCKED, grant, completed), "forced unlock");
                check(!PackResearch.allowed(Mode.DISABLED, grant, completed), "forced lock");
            }
        }

        CompoundTag save = new CompoundTag();
        ResearchJournal journal = new ResearchJournal(save);
        try {
            for (var topic : ALL) {
                PackResearch.set(topic.id(), Mode.MIXED);
                check(journal.completeFromScript(topic), "first completion " + topic);
                check(!journal.completeFromScript(topic), "repeated completion " + topic);
                check(journal.archived(topic) && journal.project(topic).complete(), "missing receipt " + topic);
                check(!journal.pending(), "script completion left a recording");
                journal.defer(topic);
            }
            check(PackResearch.redeem(journal, 0) == 0, "mixed mode must still require a grant");
            check(journal.clearDeferred(MARK.bit()), "explicit revoke");
            check(journal.reset(HEALING) && !journal.reset(HEALING), "independent reset");
        } finally {
            PackResearch.clear();
        }

        var restored = new ResearchJournal(save.copy());
        int expected = STARLIGHT.bit() | CHARGE.bit() | ADVANCED.bit();
        check(PackResearch.redeem(restored, 0) == expected, "default did not redeem eligible receipts");
        check(PackResearch.redeem(restored, expected) == expected, "sync changed existing permissions");
        check(PackResearch.redeem(restored, 0) == 0, "duplicate redemption after revoke");
        check(restored.archived(MARK) && !restored.accepted(HEALING), "revoke and reset differ");
    }

    private static void contracts() {
        for (String invalid : new String[]{null, "", ".name", "short", "topic.task.0.title"}) {
            try {
                new com.merlinkitsune.starengine.api.astral.ResearchAccess.Task("task", invalid, 1, -1, Map.of());
                throw new AssertionError("invalid title " + invalid);
            } catch (IllegalArgumentException expected) {
                // Built-in title, kind and reply keys must refer to the same family.
            }
        }
        int count = 0;
        for (var topic : ALL) {
            check(ResearchService.find(topic.id()) == topic, "topic lookup");
            var tasks = ResearchService.tasks(topic);
            check(tasks.size() == topic.jobs(), "task count");
            for (int index = 0; index < tasks.size(); index++) {
                var task = tasks.get(index);
                check(task.goal() == topic.goal(index), "goal");
                String key = "terminal.astral_dice." + topic.id() + ".task." + index + ".";
                check(task.titleKey().equals(key + "name") && task.kindKey().equals(key + "kind")
                        && task.replyKey().equals(key + "reply"), "localization");
                if (index == 0) check(task.requirements().isEmpty(), "bill is listed separately");
                if (topic == STARLIGHT && index == 1)
                    check(task.goal() == 5 && task.requirements().equals(Map.of("trades", 5)), "trade");
                if (topic == STARLIGHT && index == 2)
                    check(task.requirements().get("chests") == 3 && task.requirements().get("ores") == 128, "treasure");
                if (topic == HEALING && index == 1)
                    check(task.requirements().equals(Map.of("plots", 16)), "healing crops");
                if (topic == HEALING && index == 2)
                    check(task.goal() == 3 && task.requirements().equals(Map.of("births", 1)), "healing breeding");
                if (topic == MARK && index == 1)
                    check(task.goal() == 24 && task.requirements().equals(Map.of("types", 3, "elites", 3)), "hunt");
                if (topic == MARK && index == 2)
                    check(task.goal() == 8 && task.requirements().equals(Map.of("dimensionElites", 2, "minDimensions", 2, "totalElites", 8)), "pursuit");
                if (topic == CHARGE && index == 1)
                    check(task.goal() == 10 && task.requirements().isEmpty(), "charge absorb");
                if (topic == CHARGE && index == 2)
                    check(task.goal() == 4 && task.requirements().equals(Map.of("surge", 1)), "charge surge");
                if (topic == ADVANCED && index == 2)
                    check(task.goal() == 1 && task.requirements().equals(Map.of("actions", 7, "schools", 2)), "dual drills");
                if (topic == ADVANCED && index == 3)
                    check(task.goal() == 2 && task.requirements().equals(Map.of("total", 6, "elite", 1)), "siege");
                check(task.prerequisite() == -1, "prerequisite");
                count++;
            }
            var project = start(topic);
            for (int i = 1; i < topic.jobs(); i++) project.finish(i);
            project.finish(0);
            var order = ResearchService.order(project.order());
            check(order.equals(topic == ADVANCED ? List.of(1, 2, 3, 0) : List.of(1, 2, 0)), "reply order");
            for (var action : com.merlinkitsune.starengine.api.astral.ResearchAccess.Action.values()) {
                for (int n = -2; n <= 37; n++) {
                    var req = new com.merlinkitsune.starengine.api.astral.ResearchAccess.Request(action, topic.id(), n);
                    boolean valid = switch (action) {
                        case READ -> n >= 0 && n < topic.jobs();
                        case INSTALL -> n >= 0 && n < 36;
                        case RECORD -> topic == ADVANCED && n >= 0 && n < 3;
                        case SKIP, RECEIVE -> n == -1 && topic == ADVANCED;
                        case LOCK_TARGET -> n == -1 && topic == MARK;
                        default -> n == -1;
                    };
                    check(TerminalSession.validIndex(req, topic) == valid, "terminal bounds " + req);
                }
            }
        }
        check(count == 16 && ResearchService.find("absent") == null, "catalog");
        System.out.println("PASS research API: topics, goals, dependencies, reply order, action bounds");
    }

    private static void lootMenus() {
        var open = new ResearchTrade.OpenLoot<Object, Object>();
        var player = java.util.UUID.randomUUID();
        var other = java.util.UUID.randomUUID();
        var candidates = new ResearchTrade.Candidates();
        var a = new ResearchTrade.Candidate("left", new java.lang.ref.WeakReference<>(null));
        var b = new ResearchTrade.Candidate("right", null);
        var click = new ResearchTrade.Candidate("left", null);
        candidates.offer(player, 500, click);
        candidates.offer(player, 500, a);
        candidates.offer(player, 500, b);
        candidates.offer(player, 500, click);
        candidates.offer(other, 500, b);
        check(java.util.List.copyOf(candidates.take(player, 500)).equals(java.util.List.of(a, b)),
                "two distinct halves, exact source beats fallback key");
        check(candidates.take(player, 500).isEmpty(), "candidate can bind only once");
        check(candidates.take(other, 501).isEmpty(), "failed click expires");
        candidates.offer(player, 502, a);
        candidates.offer(player, 503, b);
        check(java.util.List.copyOf(candidates.take(player, 503)).equals(java.util.List.of(b)),
                "new tick replaces stale sources");
        candidates.offer(player, 503, click);
        candidates.clear(player);
        check(candidates.take(player, 503).isEmpty(), "pending candidates cleared on logout");
        Object first = new Object(), next = new Object(), left = new Object(), right = new Object();
        open.bind(player, first, "old", left);
        open.bind(player, next, "a", left);
        open.bind(player, next, "b", right);
        open.bind(player, next, "a", right);
        open.bind(other, next, "a", right);
        check(open.close(player, first).isEmpty(), "late close must not steal another menu");
        check(open.close(player, next).equals(Map.of("a", left, "b", right)), "each original inventory exactly once");
        check(open.close(player, next).isEmpty(), "duplicate close");
        check(open.close(other, next).equals(Map.of("a", right)), "independent player");
        open.bind(player, first, "a", right);
        open.clear(player);
        check(open.close(player, first).isEmpty(), "logout drops live references");
        System.out.println("PASS terminal loot: both halves, stale click, multiple inventories, late close, duplicate key, separate players and logout");
    }

    public static void run() {
        lootMenus();
        ResearchProjectsTest.run();
        contracts();
        journal();
        packResearch();
        trade();
        farm();
        markAndCharge();
        advanced();
        SiegeSitesTest.run();
        layout();
        System.out.println("PASS terminal: 16 jobs, one starter, receipt replay, atomic bills, progress copy, layout");
    }
}
