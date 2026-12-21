package example.fieldnotes;

import com.merlinkitsune.starengine.api.astral.AstralDiceApi;
import com.merlinkitsune.starengine.api.astral.ResearchAccess;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Action;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Ingredient;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Request;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Project;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Reward;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Task;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Compile-only example. No dependency on host classes or registration in an actual game. */
public final class AddonResearchExample {
    private AddonResearchExample() {}
    private static final String PROJECT = "fieldnotes:observations";
    private static final String PERMISSION = "fieldnotes:journal";

    /** Called once from the addon's common setup, after items exist and before the host freezes content. */
    public static void register() {
        if (!AstralDiceApi.supportsCompanionsAndResearch())
            throw new IllegalStateException("Field Notes requires Astral Dice 2.0.0-pre.2");
        var paper = new Task("paper", "fieldnotes.paper", "fieldnotes.paper.description",
                3, Optional.of(Items.PAPER), List.of(), List.of());
        var survey = new Task("survey", "fieldnotes.survey", "fieldnotes.survey.description",
                2, Optional.empty(), List.of("paper"), List.of());
        var bind = new Task("bind", "fieldnotes.bind", "fieldnotes.bind.description",
                0, Optional.empty(), List.of("survey"), List.of(new Ingredient(Items.STRING, 2)));
        var reward = new Reward("book", "fieldnotes.reward",
                List.of(new ItemStack(Items.BOOK)), List.of(PERMISSION));
        AstralDiceApi.registerResearchProject(new Project(PROJECT, "fieldnotes.project", "fieldnotes.description",
                List.of(paper, survey, bind), List.of(reward)));
    }

    /** Report one verified survey from the addon's own server-side gameplay hook. */
    public static int surveyed(ServerPlayer player) {
        return AstralDiceApi.research().projects().advance(player, PROJECT, "survey", 1);
    }

    public static boolean mayRead(LivingEntity holder) {
        return AstralDiceApi.research().projects().permitted(holder, PERMISSION);
    }

    /** Optional custom controls. Keep the session per player and close it when controls are dismissed. */
    public static Optional<ResearchAccess.Session> open(ServerPlayer player, InteractionHand hand) {
        return AstralDiceApi.research().open(player, hand);
    }

    public static Result accept(ResearchAccess.Session session) {
        return session.perform(new Request(Action.ACCEPT, PROJECT));
    }

    /** Resolve by stable ID against the current server catalog. Never persist a numeric task index. */
    public static Result payForBinding(ResearchAccess.Session session) {
        var project = AstralDiceApi.research().projects().project(PROJECT).orElseThrow();
        for (int i = 0; i < project.tasks().size(); i++) {
            if (project.tasks().get(i).id().equals("bind"))
                return session.perform(new Request(Action.SUBMIT, PROJECT, i));
        }
        return Result.INVALID;
    }

    public static Result requestReward(ResearchAccess.Session session) {
        return session.perform(new Request(Action.REQUEST, PROJECT));
    }

    /** A separate confirmation from the same user in the same open session. */
    public static Result confirmReward(ResearchAccess.Session session) {
        return session.perform(new Request(Action.CONFIRM, PROJECT));
    }

    /** For refreshing addon UI only. The host already delivered all items and permissions. */
    public static Runnable listen(Consumer<ServerPlayer> refresh) {
        return AstralDiceApi.research().projects().onClaim(receipt -> {
            if (PROJECT.equals(receipt.project())) refresh.accept(receipt.player());
        });
    }
}
