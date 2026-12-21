package example.companions;

import com.merlinkitsune.starengine.api.astral.AstralDiceApi;
import com.merlinkitsune.starengine.api.astral.CompanionResources;
import com.merlinkitsune.starengine.api.astral.EntityActions;
import com.merlinkitsune.starengine.api.astral.playerlike.PlayerLikeHandler;
import com.merlinkitsune.starengine.api.party.PartyApi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** Compile-only addon. All calls involving live entities belong on the server thread. */
public final class CompanionExample {
    private CompanionExample() {}

    // The handler supplies the live accessible inventory, capability flags and delivery operations.
    public static <T extends LivingEntity> void register(EntityType<T> type, Function<T, UUID> owner,
                                                         PlayerLikeHandler handler) {
        if (!AstralDiceApi.supportsCompanionsAndResearch())
            throw new IllegalStateException("Companions require Astral Dice 2.0.0-pre.2");
        PartyApi.registerCompanion(type, owner, true);
        AstralDiceApi.registerPlayerLike("example:companion", handler);
        AstralDiceApi.registerDiceCombatParticipant("example:companion", handler::matches);
    }

    /** One command selects one candidate. Validate the sender again on the server. */
    public static Optional<EntityActions.Result> request(ServerPlayer sender, LivingEntity actor,
            ItemStack actualSlot, boolean sign, EntityActions.Target target) {
        if (sender.isSpectator() || !sender.isAlive() || sender.level() != actor.level()
                || PartyApi.companionOwner(actor).filter(sender.getUUID()::equals).isEmpty())
            return Optional.empty();
        var actions = AstralDiceApi.entityActions();
        var check = sign ? actions.previewSign(actor, actualSlot, target)
                         : actions.previewCard(actor, actualSlot, target);
        if (!check.ready()) return Optional.of(check);
        // A SCHEDULED result already paid. Never remove a second card or retry a delayed hit.
        return Optional.of(sign ? actions.activateSign(actor, actualSlot, target)
                                : actions.useCard(actor, actualSlot, target));
    }

    /** A Brain target can be passed directly without altering Mob#getTarget or its memories. */
    public static boolean canAim(LivingEntity actor, ItemStack liveSign, LivingEntity target) {
        return AstralDiceApi.entityActions().previewSign(actor, liveSign, EntityActions.Target.at(target)).ready();
    }

    public static boolean licenceAllows(LivingEntity actor, ItemStack chip) {
        return AstralDiceApi.research().eligibility(actor, chip).allowed();
    }

    /** Show the quote while the owner is in the card shop. Keep the selection and quote server-side. */
    public static Optional<CompanionResources.Quote> quote(ServerPlayer owner, List<LivingEntity> selected) {
        return AstralDiceApi.companionResources().quote(owner, selected);
    }

    /** Only call for a fresh confirmation from the same owner. A stale quote needs a new preview. */
    public static boolean confirm(ServerPlayer owner, List<LivingEntity> selected, CompanionResources.Quote quote) {
        return AstralDiceApi.companionResources().exchange(owner, selected, quote);
    }

    public static boolean tryEvent(LivingEntity actor, ItemStack actualSlot) {
        var events = AstralDiceApi.globalEvents();
        return events.canDraw(actor, actualSlot) && events.draw(actor, actualSlot);
    }
}
