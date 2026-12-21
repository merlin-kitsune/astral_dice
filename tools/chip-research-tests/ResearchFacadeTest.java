package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.starengine.api.astral.AstralDiceApi;
import com.merlinkitsune.astral_dice.apiimpl.AstralDiceServiceImpl;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.*;
import java.util.List;

/** Run last in an isolated test JVM. Only the host bootstrap uses implementation classes. */
public final class ResearchFacadeTest {
    private ResearchFacadeTest() {}

    public static void run() {
        if (AstralDiceApi.supportsCompanionsAndResearch()) throw new AssertionError("premature support");
        AstralDiceApi.install(new AstralDiceServiceImpl(), stack -> null);
        if (!AstralDiceApi.supportsCompanionsAndResearch()) throw new AssertionError("missing pre.2 service");
        var projects = AstralDiceApi.research().projects();
        var project = new Project("fieldnotes:journal", "test.title", "test.description",
                List.of(new Task("scan", "test.scan", "test.details", 5)),
                List.of(new Reward("access", "test.access", List.of(), List.of("fieldnotes:reader"))));
        var first = projects.projects();
        AstralDiceApi.registerResearchProject(project);
        if (!first.isEmpty() || projects.project(project.id()).orElseThrow() != project
                || !projects.projects().equals(List.of(project))) throw new AssertionError("publication");
        try {
            AstralDiceApi.registerResearchProject(project);
            throw new AssertionError("duplicate accepted");
        } catch (IllegalArgumentException expected) {
            if (projects.projects().size() != 1) throw new AssertionError("catalog changed after rejection");
        }
        List<Runnable> removals = List.of(
                projects.observe(change -> { throw new AssertionError(); }),
                projects.onClaim(receipt -> { throw new AssertionError(); }),
                AstralDiceApi.research().observe(change -> { throw new AssertionError(); }),
                AstralDiceApi.entityActions().observe(commit -> { throw new AssertionError(); }),
                AstralDiceApi.globalEvents().observe(event -> { throw new AssertionError(); }),
                AstralDiceApi.globalEvents().audience(server -> List.of()));
        removals.forEach(Runnable::run);
        removals.forEach(Runnable::run);
        if (AstralDiceApi.companionResources() == null || AstralDiceApi.pack() == null
                || AstralDiceApi.entityActions().cardCycle(null).isPresent()
                || AstralDiceApi.globalEvents().canOffer(null) || projects.permitted(null, "fieldnotes:reader"))
            throw new AssertionError("missing endpoint or fabricated owner");
        if (AstralDiceApi.isContentFrozen()) throw new AssertionError("premature freeze");
        AstralDiceApi.freezeContent();
        AstralDiceApi.freezeContent();
        if (!AstralDiceApi.isContentFrozen()) throw new AssertionError("partial freeze");
        var late = new Project("fieldnotes:late", "test.title", "test.description", project.tasks(), project.rewards());
        try {
            AstralDiceApi.registerResearchProject(late);
            throw new AssertionError("frozen registry accepted late additions");
        } catch (IllegalStateException expected) {
            if (projects.project(late.id()).isPresent() || !projects.projects().equals(List.of(project))
                    || projects.project(project.id()).orElseThrow() != project)
                throw new AssertionError("frozen catalog changed");
        }
        System.out.println("PASS pre.2 host + SPI, public registration, snapshot, duplicate, 6 listeners x2, actor guards, freeze");
    }
}
