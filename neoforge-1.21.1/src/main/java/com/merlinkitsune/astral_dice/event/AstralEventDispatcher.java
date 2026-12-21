package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.apiimpl.PackService;
import com.merlinkitsune.starengine.api.astral.PackAccess.Kind;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.sign.CardGivenHooks;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/** 注册事件的服务端入口。隐匿调查单独处理施加者、阶段预约和双方队伍。 */
public final class AstralEventDispatcher {
    private static final Logger LOGGER = LoggerFactory.getLogger(AstralEventDispatcher.class);

    private AstralEventDispatcher() {
    }

    /**
     * 触发一条事件。
     *
     * @param triggerer 触发者
     * @param eventId   事件 id(必须已注册)
     * @param source    触发来源
     */
    public static boolean trigger(Player triggerer, ResourceLocation eventId, AstralEventTrigger source) {
        return trigger(triggerer, triggerer, eventId, source);
    }

    /** 击杀调查目标时，触发者可以来自另一队，进度始终属于施加者。 */
    public static boolean trigger(Player triggerer, Player tierOwner, ResourceLocation eventId, AstralEventTrigger source) {
        return trigger(triggerer, tierOwner, eventId, source, false);
    }

    public static boolean trigger(Player triggerer, Player tierOwner, ResourceLocation eventId, AstralEventTrigger source,
                                  boolean selectedAfterRefresh) {
        if (!(triggerer.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (!hasSkillSource(triggerer, tierOwner, source)) return false;
        Optional<AstralEvent> found = AstralEventRegistry.get(eventId);
        if (found.isEmpty()) {
            LOGGER.warn("AP_EVENT_UNKNOWN: {}:src={}", eventId, source);
            return false;
        }
        AstralEvent event = found.get();
        if (!AstralEventRegistry.enabled(event) || !event.allows(source)) {
            LOGGER.warn("AP_EVENT_SRC_DENIED: {}:src={}", eventId, source);
            return false;
        }
        if (AstralEventIds.INVESTIGATION_STAGE.equals(eventId)) {
            return InvestigationDispatch.start(serverLevel, triggerer, tierOwner, event, source, selectedAfterRefresh);
        }
        boolean globalEvent = AstralEventRegistry.isGlobalEvent(eventId);
        List<Player> eventAudience = globalEvent ? GlobalEventAudience.collect(serverLevel, triggerer)
                : PartyRelations.collectEventTargets(triggerer, event.radius());
        if (eventAudience.isEmpty()) return false;

        final InvestigationDispatch.LocalSource local;
        final Player effectTriggerer;
        if (event.secretOnly()) {
            if (source == AstralEventTrigger.INVESTIGATION_KILL) {
                return InvestigationDispatch.startLocalKill(serverLevel, triggerer, tierOwner, event,
                        eventAudience, selectedAfterRefresh);
            }
            if (!(triggerer instanceof ServerPlayer actor)
                    || !(InvestigationArbitration.pickHighestTier(actor).orElse(null) instanceof ServerPlayer detective)) {
                return false;
            }
            local = InvestigationDispatch.LocalSource.capture(actor, detective);
            effectTriggerer = detective;
        } else {
            local = null;
            effectTriggerer = triggerer;
        }
        if (source == AstralEventTrigger.ITEM_USE
                && triggerer instanceof ServerPlayer gatePlayer
                && !GlobalEventGate.tryAcquire(gatePlayer, event.defaultDurationTicks())) {
            LOGGER.info("AP_EVENT_GATE_BLOCK: id={}:src={}", eventId, source);
            return false;
        }
        final var actorId = triggerer.getUUID();
        final var effectId = effectTriggerer.getUUID();
        final var ownerId = tierOwner == null ? null : tierOwner.getUUID();
        final List<Player> targetsFinal = event.secretOnly() ? twoPlayers(triggerer, effectTriggerer) : eventAudience;
        final boolean fullAudience = !event.secretOnly();
        final int tierFinal = local == null ? 0 : local.tier();
        var rewards = new AstralEventSystem();
        var captured = globalEvent ? GlobalEventService.capture(serverLevel, triggerer)
                : java.util.Map.<java.util.UUID, GlobalEventService.Anchor>of();
        EventCardService.showThenRun(serverLevel, targetsFinal, event, tierFinal, lvl -> {
            ServerPlayer onlineTriggerer = globalEvent ? GlobalEventAudience.findLive(lvl, actorId)
                    : GlobalEventAudience.findEligible(lvl, actorId);
            ServerPlayer sourcePlayer = GlobalEventAudience.findEligible(lvl, effectId);
            // 退出选择界面会强制派发。全体事件继续结算，触发者专属效果不转给别人。
            if (!globalEvent && (onlineTriggerer == null || sourcePlayer == null)) return;
            if (local != null && !local.valid(sourcePlayer)) return;
            var owner = ownerId == null ? null : GlobalEventAudience.findEligible(lvl, ownerId);
            if (onlineTriggerer != null && !hasSkillSource(onlineTriggerer, owner, source)) return;
            List<Player> settledTargets = GlobalEventAudience.resolve(lvl, targetsFinal, globalEvent);
            var companions = GlobalEventService.resolve(lvl, captured);
            if (settledTargets.isEmpty() && companions.isEmpty()) return;

            if (globalEvent) {
                GlobalEventService.deliver(rewards, onlineTriggerer, event, source, settledTargets, companions);
            } else {
                if (event.timed()) for (Player target : settledTargets)
                    EventTimerStore.start(target, event.id(), event.defaultDurationTicks());
                CardGivenHooks.withEventAudience(fullAudience, null, () -> {
                    for (Player target : settledTargets)
                        event.effect().apply(lvl, sourcePlayer, target, event, source, tierFinal);
                    EventEffects.afterDispatch(sourcePlayer, event, settledTargets);
                });
                List<Player> bonusAudience = fullAudience ? settledTargets
                        : GlobalEventAudience.resolve(lvl, eventAudience, false);
                rewards.applyEventBonus(onlineTriggerer, bonusAudience, false);
            }
            if (globalEvent && ActorAuthority.live(onlineTriggerer)) {
                PackService.emit(Kind.GLOBAL_EVENT_TRIGGERED, onlineTriggerer, null, event.id().getPath(), settledTargets.size());
            }
            if (globalEvent && ActorAuthority.live(onlineTriggerer) && (source == AstralEventTrigger.ITEM_USE
                    || source == AstralEventTrigger.ACTIVE_SKILL)) Adv.award(onlineTriggerer, "n16");
            if (selectedAfterRefresh && ActorAuthority.live(onlineTriggerer)) Adv.award(onlineTriggerer, "h05");
            EventCardService.playTriggerSounds(globalEvent ? GlobalEventService.livePlayers(settledTargets) : settledTargets, event);
            LOGGER.info("AP_EVENT_FIRE: id={}:src={}:tier={}:targetsFinal={}:instance={}",
                    event.id(), source, tierFinal, settledTargets.size(), rewards.instanceId());
        });
        return true;
    }

    /**
     * 便捷入口:按 id 常量触发(来源默认 {@link AstralEventTrigger#CUSTOM})。
     */
    public static boolean trigger(Player triggerer, ResourceLocation eventId) {
        return trigger(triggerer, eventId, AstralEventTrigger.CUSTOM);
    }

    /** 去重后取两名玩家(任一为 null 时只取另一名)。 */
    private static List<Player> twoPlayers(Player a, Player b) {
        java.util.LinkedHashSet<Player> set = new java.util.LinkedHashSet<>();
        if (a != null) set.add(a);
        if (b != null) set.add(b);
        return List.copyOf(set);
    }

    private static boolean hasSkillSource(Player triggerer, Player tierOwner, AstralEventTrigger source) {
        if (source == AstralEventTrigger.ACTIVE_SKILL) return CurioSlotUtil.hasDiceEquipped(triggerer);
        if (source == AstralEventTrigger.INVESTIGATION_KILL) {
            return tierOwner != null && SignEquipCheck.isEquipped(tierOwner, ModItems.BONNIE_SIGN.get());
        }
        return true;
    }
}
