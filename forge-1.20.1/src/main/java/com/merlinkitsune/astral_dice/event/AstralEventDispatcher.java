package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * 校验事件来源和阶段，并用各自的目标集合分发事件效果与立牌联动。
 * 调查击杀入队后推进标记施加者的阶段，动画和延迟回调保留本次使用的阶段。
 */
public final class AstralEventDispatcher {
    private static final Logger LOGGER = LoggerFactory.getLogger(AstralEventDispatcher.class);

    /** 历史遗留事件 id(不由注册表管理,只走附加效果层 —— 兼容入口用)。 */
    private static final Set<String> LEGACY_IDS = Set.of("investigation", "sign_effect");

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

    /**
     * 触发一条事件,并指定<b>阶级归属者</b>(默认 = 触发者)。
     *
     * <p>用途:秘密侦探的「调查阶段」事件由<b>击杀隐匿调查目标</b>触发,但阶级进度属于<b>施加者</b>
     * (佩戴秘密侦探立牌、施加了「隐匿调查」的那名玩家) —— 因此触发者与阶级归属者可能不同。
     * 作用域仍以<b>触发者</b>为中心(沿用既有口径)。
     */
    public static boolean trigger(Player triggerer, Player tierOwner, ResourceLocation eventId, AstralEventTrigger source) {
        if (!(triggerer.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        // ② 注册项
        Optional<AstralEvent> found = AstralEventRegistry.get(eventId);
        if (found.isEmpty()) {
            LOGGER.warn("AP_EVENT_UNKNOWN: {}:src={}", eventId, source);
            return false;
        }
        AstralEvent event = found.get();
        if (!event.allows(source)) {
            LOGGER.warn("AP_EVENT_SRC_DENIED: {}:src={}", eventId, source);
            return false;
        }
        // ③ 阶级(2026-10-10 用户裁决 R1:先按<b>当前</b>阶级触发,触发之后再升阶)+ 多侦探仲裁
        boolean investigationKill = event.secretOnly() && source == AstralEventTrigger.INVESTIGATION_KILL;
        int tier = 0;
        Player effectTriggerer = triggerer;
        Player involvedDetective = null;
        if (event.secretOnly()) {
            if (investigationKill) {
                if (tierOwner == null) return false;
                tier = ModAttachments.getInvestigationStage(tierOwner);
            } else {
                // 无击杀者的其它来源:取同队阶段最高者;并列则随机抽一个作为触发者(用户裁决 Q1/Q6)
                Optional<Player> picked = InvestigationArbitration.pickHighestTier(triggerer);
                if (picked.isEmpty()) {
                    LOGGER.warn("AP_EVENT_NO_DETECTIVE: {}:src={}", eventId, source);
                    return false;
                }
                involvedDetective = picked.get();
                tier = ModAttachments.getInvestigationStage(involvedDetective);
                effectTriggerer = involvedDetective;
            }
        }
        // ⑤ 全局硬间隔闸门(2026-10-21;2026-10-29 用户裁决 D1 收窄):**只有「事件卡」这一条入口**在这里拦一次
        //    (不在各效果里重复拦)。立牌主动技能(ACTIVE_SKILL)自 2026-10-29 起**不查询、也不占用**闸门 ——
        //    大侦探立牌的选择会话要求「选中即生效」,若在此被上一个事件的窗口拒掉,玩家会看到「界面已选、
        //    确认却毫无反应」;这类主动技能的节流改由技能自身的玩家级冷却承担(BaseSignItem#performSkill)。
        //    可接受副作用:立牌主动技能触发的事件**不占用**全服事件窗口,可能与一个计时中的事件重叠。
        //    击杀驱动的 INVESTIGATION_KILL 与外部 CUSTOM 同样既不占用闸门,也不被闸门拒绝。
        if (source == AstralEventTrigger.ITEM_USE
                && triggerer instanceof ServerPlayer gatePlayer
                && !GlobalEventGate.tryAcquire(gatePlayer, event.defaultDurationTicks())) {
            LOGGER.info("AP_EVENT_GATE_BLOCK: id={}:src={}", eventId, source);
            return false;
        }
        List<Player> eventAudience = PartyRelations.collectEventTargets(triggerer, event.radius());
        final List<Player> effectTargets;
        if (investigationKill && tier < 4) {
            effectTargets = twoPlayers(triggerer, tierOwner);
        } else if (event.secretOnly() && !investigationKill) {
            effectTargets = twoPlayers(triggerer, involvedDetective);
        } else {
            effectTargets = eventAudience;
        }

        List<UUID> rewardRecipients = eventAudience.stream().map(Player::getUUID).toList();
        final Player effectSource = effectTriggerer;
        final int eventTier = tier;
        EventCardService.showThenRun(serverLevel, effectTargets, event, eventTier, level -> {
            if (event.timed()) {
                for (Player target : effectTargets) {
                    EventTimerStore.start(target, event.id(), event.defaultDurationTicks());
                }
            }
            for (Player target : effectTargets) {
                event.effect().apply(level, effectSource, target, event, source, eventTier);
            }
            EventEffects.afterDispatch(effectSource, event, effectTargets);
            List<Player> rewardTargets = onlineRewardTargets(level, rewardRecipients);
            if (investigationKill) {
                AstralEventSystem.applyInvestigationKillBonus(rewardTargets);
            } else {
                AstralEventSystem.applyEventBonus(triggerer, event.id().toString(), rewardTargets);
            }
            EventCardService.playTriggerSounds(effectTargets, event);
            LOGGER.info("AP_EVENT_FIRE: id={}:src={}:tier={}:targetsFinal={}", event.id(), source,
                    eventTier, effectTargets.size());
        });
        if (investigationKill) {
            ModAttachments.setInvestigationStage(tierOwner, Math.min(eventTier + 1, 4));
        }
        return true;
    }
    /**
     * 便捷入口:按 id 常量触发(来源默认 {@link AstralEventTrigger#CUSTOM})。
     */
    public static boolean trigger(Player triggerer, ResourceLocation eventId) {
        return trigger(triggerer, eventId, AstralEventTrigger.CUSTOM);
    }

    private static List<Player> onlineRewardTargets(ServerLevel level, List<UUID> recipients) {
        List<Player> players = new ArrayList<>();
        for (UUID id : recipients) {
            Player player = level.getServer().getPlayerList().getPlayer(id);
            if (player == null) player = level.getPlayerByUUID(id);
            if (player != null) players.add(player);
        }
        return players;
    }

    /** 去重后取两名玩家(任一为 null 时只取另一名)。 */
    private static List<Player> twoPlayers(Player a, Player b) {
        java.util.LinkedHashSet<Player> set = new java.util.LinkedHashSet<>();
        if (a != null) set.add(a);
        if (b != null) set.add(b);
        return List.copyOf(set);
    }

    /** 该 id 是否属于历史遗留(不由注册表管理)。 */
    public static boolean isLegacy(String eventId) {
        return LEGACY_IDS.contains(eventId);
    }
}
