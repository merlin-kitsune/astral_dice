package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.starengine.api.astral.ResearchAccess.Action;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Request;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Project;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Reward;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Task;
import net.minecraft.nbt.CompoundTag;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public final class ResearchProjectsTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void reject(Runnable action) {
        try {
            action.run();
            throw new AssertionError("invalid definition accepted");
        } catch (IllegalArgumentException expected) {
            // rejected before publication
        }
    }

    private static void protocol() {
        var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try {
            var p = new ProjectProtocol.Page(0, 4, "demo.title", "demo.desc", true, false, false, 0,
                    0, 1, "demo.task", "demo.detail", 45000, Integer.MAX_VALUE, true, false, List.of(),
                    List.of(new ProjectProtocol.Cost("item.test", 2, 7)), List.of("demo.reward"));
            for (Result status : Result.values()) {
                var view = new ProjectProtocol.View(11, Long.MAX_VALUE, p, true, status);
                view.write(buf);
                check(view.equals(ProjectProtocol.View.read(buf)) && !buf.isReadable(), "project page codec");
                for (var action : ProjectProtocol.Action.values()) {
                    var order = view.request(action);
                    order.write(buf);
                    check(order.equals(ProjectProtocol.Order.read(buf)) && !buf.isReadable(), "project order codec");
                }
            }
            reject(() -> new ProjectProtocol.Page(0, 0, "t", "d", true, false, false, 0, 0, 1, "a", "b",
                    0, 1, true, false, List.of(), List.of(), List.of("reward")));
        } finally {
            buf.release();
        }
    }

    public static void run() {
        protocol();
        InventoryPlanTest.run();
        var one = new Task("one", "task.one", "desc.one", 3);
        var two = new Task("two", "task.two", "desc.two", 1, Optional.empty(), List.of("one"), List.of());
        var reward = new Reward("licence", "reward.test", List.of(), List.of("example:camp"));
        var project = new Project("example:camp", "camp.title", "camp.desc", List.of(one, two), List.of(reward));
        var other = new Project("other:camp", "camp.title", "camp.desc", List.of(one, two), List.of(reward));
        var registry = new AddonResearch();
        registry.register(other);
        var captured = registry.projects();
        registry.register(project);
        check(captured.size() == 1 && registry.projects().get(0) == project, "stable catalog snapshot");
        reject(() -> registry.register(project));
        reject(() -> new Project("camp", "a", "b", List.of(one), List.of(reward)));
        reject(() -> new Project("astral_dice:mark", "a", "b", List.of(one), List.of(reward)));
        reject(() -> new Project("demo:o", "a", "b", List.of(two, one), List.of(reward)));
        reject(() -> new Project("demo:o", "a", "b", List.of(one, one), List.of(reward)));
        reject(() -> new Project("demo:o", "a", "b", List.of(one), List.of(reward, reward)));
        reject(() -> new Task("x", "a", "b", 0));
        reject(() -> new Reward("a", "a", List.of(), List.of()));
        registry.freeze();
        try {
            registry.register(project);
            throw new AssertionError("late registration");
        } catch (IllegalStateException expected) {
            check(registry.projects().size() == 2, "frozen registry");
        }

        var save = new CompoundTag();
        var journal = new ResearchJournal(save).addons();
        check(journal.advance(project, one, 4) == 0 && save.isEmpty(), "read does not accept");
        check(journal.accept(project) == Result.OK && journal.accept(project) == Result.ALREADY_DONE, "accept once");
        check(journal.advance(project, two, 1) == 0, "locked prerequisite");
        var ref = journal.entry(project);
        check(journal.claim(project, ref, () -> { throw new AssertionError(); }) == Result.INCOMPLETE, "early claim");
        check(journal.advance(project, one, -1) == 0 && journal.advance(project, one, 1) == 1, "positive only");
        var reduced = new Project(project.id(), "a", "b", List.of(new Task("one", "a", "b", 1), two), List.of(reward));
        check(journal.state(reduced).tasks().get(0).complete() && journal.state(reduced).tasks().get(1).available(),
                "lower goal must open its dependant");
        check(!journal.state(project).tasks().get(0).complete(), "snapshot did not modify the save");
        check(journal.advance(project, one, Integer.MAX_VALUE) == 2, "saturating progress");
        check(journal.advance(project, one, 1) == 0, "cannot double-finish");
        check(!journal.state(other).accepted(), "namespace isolation");
        var copied = new ResearchJournal(save.copy()).addons();
        check(copied.state(project).tasks().get(1).available(), "unlock survives player clone");
        check(copied.advance(project, two, 1) == 1 && copied.state(project).ready(), "ready after clone");
        check(copied.claim(project, ref, () -> Result.OK) == Result.CONFIRMATION_REQUIRED, "old receipt after clone");
        var active = copied.entry(project);
        check(copied.claim(project, active, () -> Result.LOCKED_REWARD) == Result.LOCKED_REWARD, "locked chip");
        check(copied.state(project).ready() && !copied.permitted(project, "example:camp"), "no licence on locked reward");
        check(copied.claim(project, active, () -> Result.INVENTORY_FULL) == Result.INVENTORY_FULL, "space preflight");
        check(copied.state(project).ready() && !copied.permitted(project, "example:camp"), "no partial reward");
        var calls = new AtomicInteger();
        check(copied.claim(project, active, () -> { calls.incrementAndGet(); return Result.OK; }) == Result.OK, "claim");
        check(copied.claim(project, active, () -> { calls.incrementAndGet(); return Result.OK; }) == Result.ALREADY_DONE, "replay");
        check(calls.get() == 1 && copied.permitted(project, "example:camp"), "exactly one reward");
        check(!journal.permitted(project, "example:camp"), "no shared NBT");
        for (Action action : Action.values()) for (int i = -2; i <= 34; i++) {
            boolean valid = action == Action.SUBMIT ? i >= 0 && i < project.tasks().size()
                    : i == -1 && (action == Action.ACCEPT || action == Action.REQUEST || action == Action.CONFIRM);
            check(AddonResearch.validIndex(project, new Request(action, project.id(), i)) == valid, "action bounds");
        }
        System.out.println("PASS addon research: registration, freeze, dependencies, player copy, confirmation, full, receipt, permissions");
    }
}
