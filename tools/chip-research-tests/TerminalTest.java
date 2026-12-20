package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.compat.LootrCompat;
import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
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
            if (topic == ADVANCED) check(!p.finish(2) && !p.finish(3), "advanced prerequisites");
            for (int i = 1; i < topic.jobs(); i++) {
                check(p.finish(i) && !p.finish(i), "job counted twice");
                p.read(i);
            }
            check(!clone.confirm(topic), "missing bill");
            Map<ResearchTopic.Cost, Integer> held = new HashMap<>();
            for (var cost : topic.costs) held.put(cost, cost.count());
            check(!ResearchTasks.pay(p, held::get, held::remove), "picked-up materials passed");
            p.crafted(topic.goal(0) - 1);
            check(!ResearchTasks.pay(p, held::get, held::remove), "short craft");
            p.crafted(4);
            check(p.progress(0) == topic.goal(0) && !p.done(0), "personal craft cap");
            var last = topic.costs.get(topic.costs.size() - 1);
            held.put(last, last.count() - 1);
            check(!ResearchTasks.pay(p, held::get, held::remove) && held.size() == topic.costs.size(), "partial charge");
            held.put(last, last.count());
            check(ResearchTasks.pay(p, held::get, held::remove) && held.isEmpty(), "payment");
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
            for (int i = 0; i < 3; i++) {
                ResearchTrade.sale(p, id, "d", 0, 0, 5, 0);
                ResearchTrade.sale(p, id, "d", 0, 0, 0, 6);
            }
            ResearchTrade.sale(p, id, "d", 0, 0, 0, 1);
            check(p.progress(1) == trader, "six trades are insufficient");
            ResearchTrade.sale(p, id, "d", 0, 0, 1, 0);
            ResearchTrade.sale(p, id, "d", 0, 0, 20, 0);
            check(p.progress(1) == trader + 1, "five separate vendors");
        }
        check(p.done(1), "five separate vendors");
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
        for (int i = 0; i < 4; i++) {
            for (int n = 0; n < 31; n++) {
                ResearchFarm.harvest(p, i, "d/" + n);
                ResearchFarm.harvest(p, i, "d/" + n);
            }
            check(p.progress(1) == i, "plot counted twice");
            ResearchFarm.harvest(p, i, "n/1");
            String species = "type" + i;
            for (int n = 0; n < 4; n++) ResearchFarm.birth(p, species, "id" + n, false);
            ResearchFarm.birth(p, species, "id3", true);
            check(p.progress(2) == i, "generation required");
            ResearchFarm.birth(p, species, "id4", true);
        }
        check(p.done(1) && p.done(2), "rotation or two generations");
    }

    private static void markAndCharge() {
        Project mark = start(MARK);
        for (int i = 0; i < 24; i++) ResearchChallenges.clearMob(mark, "a", false);
        check(!mark.done(1), "missing elites and types");
        for (String kind : List.of("a", "a", "b", "c")) ResearchChallenges.clearMob(mark, kind, true);
        check(mark.done(1) && mark.progress(1) == 24, "top up after 24");
        for (String world : List.of("d", "n")) {
            ResearchChallenges.lock(mark, world, "t", 100);
            ResearchChallenges.pursue(mark, world, "t", "c", true, 700);
            for (String kind : List.of("a", "a", "b", "c", "d")) {
                ResearchChallenges.lock(mark, world, "t", 100);
                ResearchChallenges.pursue(mark, world, "other", kind, true, 101);
                ResearchChallenges.pursue(mark, world, "t", kind, kind.equals("a"), 699);
                ResearchChallenges.pursue(mark, world, "t", kind, true, 699);
            }
            check(mark.progress(2) == (world.equals("d") ? 0 : 1), "timeout, identity, duplicate elite");
            ResearchChallenges.lock(mark, world, "u", 100);
            ResearchChallenges.pursue(mark, world, "u", "e", true, 699);
        }
        check(mark.done(2), "pursuit");
        Project charge = start(CHARGE);
        for (int i = 0; i < 9; i++) {
            ResearchChallenges.absorbed(charge, "id" + i);
            ResearchChallenges.absorbed(charge, "id" + i);
        }
        check(!charge.done(1), "duplicate repulsion");
        ResearchChallenges.absorbed(charge, "last");
        ResearchChallenges.surgeKill(charge, 8, true);
        check(charge.done(1) && charge.progress(2) == 0, "no active");
        ResearchChallenges.surge(charge, true);
        ResearchChallenges.surgeKill(charge, 8, true);
        ResearchChallenges.surge(charge, false);
        ResearchChallenges.surge(charge, true);
        ResearchChallenges.surgeKill(charge, 7, true);
        ResearchChallenges.surgeKill(charge, 12, false);
        for (int i = 0; i < 3; i++) ResearchChallenges.surgeKill(charge, 8, true);
        check(charge.progress(2) == 3, "surge interrupted");
        ResearchChallenges.surgeKill(charge, 9, true);
        ResearchChallenges.surge(charge, false);
        check(charge.done(2), "kept valid surge");
    }

    private static void advanced() {
        Project p = start(ADVANCED);
        p.finish(1);
        ResearchChallenges.action(p, 1, 1);
        check(p.value("actions") == 0, "only one school");
        ResearchChallenges.action(p, 3, 1);
        ResearchChallenges.schoolChanged(p, 6);
        ResearchChallenges.action(p, 3, 2);
        ResearchChallenges.action(p, 3, 4);
        check(p.progress(2) == 0, "changed pair");
        for (int i = 0; i < 3; i++) {
            ResearchChallenges.startBlessing(p);
            for (int action : new int[]{4, 2, 2, 1, 1, 2, 4}) ResearchChallenges.action(p, i == 1 ? 10 : 6, action);
            check(p.progress(2) == i + 1, "one round per blessing");
        }
        check(!ResearchChallenges.battle(p, "d/fort/1", true, true, 1), "must start next blessing");
        for (int i = 1; i <= 2; i++) {
            String place = "d/fort/" + i;
            ResearchChallenges.startBlessing(p);
            check(!ResearchChallenges.battle(p, place, true, false, 19), "ordinary health threshold");
            check(ResearchChallenges.battle(p, place, true, true, 2), "low health elite");
            check(!ResearchChallenges.battle(p, "other", true, true, 20), "site locked");
            for (int count = 0; count < 6; count++) ResearchChallenges.battle(p, place, true, false, 20);
            check(p.progress(3) == i - 1, "card missing");
            ResearchChallenges.battle(p, place, false, false, 20);
            check(p.progress(3) == i, "one site");
            ResearchChallenges.startBlessing(p);
            check(!ResearchChallenges.battle(p, place, true, true, 1), "same site twice");
        }
        check(p.done(3) && !p.complete(), "bill still required");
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

    public static void run() {
        journal();
        packResearch();
        trade();
        farm();
        markAndCharge();
        advanced();
        layout();
        System.out.println("PASS terminal: 16 jobs, one starter, receipt replay, atomic bills, progress copy, layout");
    }
}
