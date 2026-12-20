package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.sign.CardGivenHooks;
import com.merlinkitsune.astral_dice.party.InvestigationQueue;
import com.merlinkitsune.astral_dice.party.PartyManager;
import com.merlinkitsune.astral_dice.party.InvestigationQueue.Membership;
import com.merlinkitsune.astral_dice.party.InvestigationQueue.Provider;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** 隐匿调查在弹卡时固定阶段和受众。延迟期间只保留身份，结算时重新解析在线实体。 */
final class InvestigationDispatch {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvestigationDispatch.class);

    private InvestigationDispatch() {}

    static boolean start(ServerLevel level, Player triggerer, Player owner, AstralEvent event,
                         AstralEventTrigger source, boolean refreshed) {
        if (!(triggerer instanceof ServerPlayer actor)
                || GlobalEventAudience.findEligible(level, actor.getUUID()) != actor) return false;
        List<Player> detectives;
        List<Provider> providers;
        InvestigationQueue.Ticket ticket = null;
        int tier;
        if (source == AstralEventTrigger.INVESTIGATION_KILL) {
            if (!(owner instanceof ServerPlayer applier)
                    || GlobalEventAudience.findEligible(level, applier.getUUID()) != applier
                    || !InvestigationArbitration.holdsDetectiveSign(applier)) return false;
            detectives = List.of(applier);
            var team = InvestigationArbitration.teamDetectives(applier);
            int shared = highest(team);
            providers = providers(team, shared);
            ticket = PartyManager.reserveInvestigation(applier, shared);
            tier = ticket.tier();
        } else {
            detectives = InvestigationArbitration.teamDetectives(actor);
            if (detectives.isEmpty()) return false;
            if (source == AstralEventTrigger.ITEM_USE
                    && !GlobalEventGate.tryAcquire(actor, event.defaultDurationTicks())) return false;
            tier = highest(detectives);
            providers = providers(detectives, tier);
        }

        try {
            var recipients = new LinkedHashMap<UUID, Player>();
            if (tier == 4) {
                if (ticket != null) addTeam(recipients, owner);
                addTeam(recipients, actor);
            } else {
                for (Player detective : detectives) recipients.put(detective.getUUID(), detective);
                recipients.put(actor.getUUID(), actor);
            }
            var card = new Card(actor.getUUID(), ticket == null ? PartyManager.investigationMembership(actor) : null,
                    ticket == null ? null : owner.getUUID(), providers,
                    List.copyOf(recipients.keySet()), tier, ticket, new AstralEventSystem());
            EventCardService.showThenRun(level, List.copyOf(recipients.values()), event, tier,
                    world -> card.settle(world, event, source, refreshed, null));
            return true;
        } catch (RuntimeException ex) {
            if (ticket != null) ticket.close();
            throw ex;
        }
    }

    private static int highest(List<Player> detectives) {
        return detectives.stream().mapToInt(ModAttachments::getInvestigationStage).max().orElse(1);
    }

    private static List<Provider> providers(List<Player> detectives, int tier) {
        return detectives.stream().filter(p -> ModAttachments.getInvestigationStage(p) == tier)
                .map(p -> PartyManager.investigationMembership((ServerPlayer) p).provider()).toList();
    }

    private static void addTeam(LinkedHashMap<UUID, Player> recipients, Player member) {
        for (Player player : InvestigationArbitration.investigationTeam(member)) {
            if (!player.isSpectator()) recipients.putIfAbsent(player.getUUID(), player);
        }
    }

    /** 附属非击杀事件只挑一名侦探，结算时必须仍是原队籍和原装备。 */
    record LocalSource(Membership actor, Provider detective, int tier) {
        static LocalSource capture(ServerPlayer actor, ServerPlayer detective) {
            return new LocalSource(PartyManager.investigationMembership(actor),
                    PartyManager.investigationMembership(detective).provider(),
                    ModAttachments.getInvestigationStage(detective));
        }

        boolean valid(ServerPlayer source) {
            return actor.valid() && detective.valid() && source != null
                    && detective.player().equals(source.getUUID())
                    && InvestigationArbitration.holdsDetectiveSign(source)
                    && ModAttachments.getInvestigationStage(source) >= tier;
        }
    }

    /** 附属专属击杀事件沿用自己的半径和个人阶段，与内置调查共享同一推进顺序。 */
    static boolean startLocalKill(ServerLevel level, Player actor, Player owner, AstralEvent event,
                                  List<Player> audience, boolean refreshed) {
        if (!(owner instanceof ServerPlayer applier)
                || GlobalEventAudience.findEligible(level, applier.getUUID()) != applier) return false;
        var ticket = PartyManager.reserveInvestigation(applier, 1);
        try {
            int tier = ticket.personal();
            var targets = tier == 4 ? audience : actor == owner ? List.of(actor) : List.of(actor, owner);
            var card = new Card(actor.getUUID(), null, owner.getUUID(), List.of(),
                    targets.stream().map(Player::getUUID).toList(),
                    tier, ticket, new AstralEventSystem());
            EventCardService.showThenRun(level, targets, event, tier,
                    world -> card.settle(world, event, AstralEventTrigger.INVESTIGATION_KILL, refreshed, audience));
            return true;
        } catch (RuntimeException ex) {
            ticket.close();
            throw ex;
        }
    }

    private record Card(UUID triggerer, Membership actorMembership, UUID ownerId,
                        List<Provider> providers, List<UUID> audience, int tier,
                        InvestigationQueue.Ticket ticket, AstralEventSystem rewards) {
        void settle(ServerLevel level, AstralEvent event, AstralEventTrigger source, boolean refreshed,
                    List<Player> localAudience) {
            boolean investigation = localAudience == null;
            try (var reservation = ticket) {
                ServerPlayer actor = GlobalEventAudience.findEligible(level, triggerer);
                ServerPlayer owner = ownerId == null ? null : GlobalEventAudience.findEligible(level, ownerId);
                if (reservation != null) {
                    if (!validOwner(owner)) return;
                    if (tier > reservation.personal() && !hasProvider(level)) return;
                } else {
                    if (actor == null || !actorMembership.valid() || !hasProvider(level)) return;
                    if (source == AstralEventTrigger.ACTIVE_SKILL
                            && !CurioSlotUtil.hasDiceEquipped(actor)) return;
                }
                List<Player> targets = audience.stream().<Player>map(id -> GlobalEventAudience.findEligible(level, id))
                        .filter(Objects::nonNull).filter(p -> investigation || p.level() == level).toList();
                if (targets.isEmpty()) return;
                Player sourcePlayer = actor != null ? actor : owner;
                CardGivenHooks.withEventAudience(investigation || tier == 4, () -> {
                    for (Player target : targets) {
                        if (event.timed()) EventTimerStore.start(target, event.id(), event.defaultDurationTicks());
                        event.effect().apply((ServerLevel) target.level(), sourcePlayer, target, event, source, tier);
                        if (investigation && reservation != null && target != owner) {
                            Attempt.begin(target, "investigation").forTicks(event.defaultDurationTicks()).source = owner.getUUID();
                        }
                    }
                    EventEffects.afterDispatch(sourcePlayer, event, targets);
                });
                List<Player> bonusTargets = investigation ? targets : GlobalEventAudience.resolve(level, localAudience, false);
                rewards.applyEventBonus(sourcePlayer, bonusTargets, investigation);
                if (refreshed && actor != null) Adv.award(actor, "h05");
                if (reservation != null && validOwner(owner)) {
                    int next = reservation.nextPersonal();
                    ModAttachments.setInvestigationStage(owner, next);
                    PartyManager.onDetectiveStageChanged(owner, next);
                    reservation.complete();
                }
                EventCardService.playTriggerSounds(targets, event);
                LOGGER.info("AP_EVENT_FIRE: id={}:src={}:tier={}:targetsFinal={}:instance={}",
                        event.id(), source, tier, targets.size(), rewards.instanceId());
            }
        }

        private boolean hasProvider(ServerLevel level) {
            for (Provider original : providers) {
                if (!original.valid()) continue;
                var detective = GlobalEventAudience.findEligible(level, original.player());
                if (detective != null && InvestigationArbitration.holdsDetectiveSign(detective)
                        && ModAttachments.getInvestigationStage(detective) >= tier) return true;
            }
            return false;
        }

        private boolean validOwner(ServerPlayer owner) {
            return owner != null && ticket.ready(ModAttachments.getInvestigationStage(owner))
                    && InvestigationArbitration.holdsDetectiveSign(owner);
        }
    }
}
