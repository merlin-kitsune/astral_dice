package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.event.EventAnimationLock;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.network.ListTargetClosePayload;
import com.merlinkitsune.astral_dice.network.ListTargetOpenPayload;
import com.merlinkitsune.starengine.target.SignSelectionGate;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;

/**
 * 列表目标选择器服务端管理器（权威，独立于 3D/射线目标选择器）。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class ListTargetSelectionManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(ListTargetSelectionManager.class);

    private static final class Session {
        final int token;
        final ListTargetRequest request;
        final ListTargetRoster roster = new ListTargetRoster();

        Session(int token, ListTargetRequest request) {
            this.token = token;
            this.request = request;
        }
    }

    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();

    private ListTargetSelectionManager() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof LivingEntity entity)
            ListTargetRoster.joined(level, entity);
    }

    public static boolean isSelecting(Player player) {
        return player != null && SESSIONS.containsKey(player.getUUID());
    }

    public static int sessionTokenForTests(Player player) {
        Session session = player == null ? null : SESSIONS.get(player.getUUID());
        return session == null ? -1 : session.token;
    }

    public static boolean open(ServerPlayer selector, String actionId, ListTargetScope scope,
                               BiConsumer<ServerPlayer, ServerPlayer> onConfirm) {
        return open(selector, ListTargetRequest.of(actionId, scope, onConfirm));
    }

    public static boolean openForAction(ServerPlayer selector, String actionId, ListTargetScope scope,
                                        boolean includeSelf, boolean requiresDice) {
        if (selector == null) {
            return false;
        }
        TargetSelectionAction action = TargetSelectionRegistry.get(actionId);
        if (action == null) {
            ActionBars.deny(selector, "msg.astral_dice.target_select.no_valid_action");
            return false;
        }
        ListTargetRequest request = ListTargetRequest.builder(actionId, scope, (sel, target) -> {
            ActionBars.send(sel, Component.translatable("msg.astral_dice.target_select.applied",
                    target.getDisplayName()).withStyle(ChatFormatting.YELLOW));
            action.apply(sel, target);
            BaseSignItem.resumeGatedActiveSkill(sel, actionId);
        }).includeSelf(includeSelf).requiresDice(requiresDice).gateActiveSkill(true).build();
        return open(selector, request);
    }

    public static boolean open(ServerPlayer selector, ListTargetRequest request) {
        if (selector == null || request == null || selector.level().isClientSide()) {
            return false;
        }
        if (!selector.isAlive() || selector.isSpectator()) {
            return false;
        }
        if (request.requiresDice() && !CurioSlotUtil.hasDiceEquipped(selector)) {
            return false;
        }
        if (EventAnimationLock.isAnimating(selector)) {
            EventAnimationLock.notifyBlocked(selector, "list_target_select_start");
            return false;
        }
        Session previous = SESSIONS.remove(selector.getUUID());
        if (previous != null && previous.request.gateActiveSkill()) {
            SignSelectionGate.clear(selector);
        }
        int token = ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
        Session session = new Session(token, request);
        SESSIONS.put(selector.getUUID(), session);
        List<ListTargetEntry> entries = session.roster.collect(selector, request);
        PacketDistributor.sendToPlayer(selector, new ListTargetOpenPayload(
                token, request.actionId(), request.scope() == ListTargetScope.TEAMMATES_ONLY, false, entries));
        LOGGER.debug("[Astral Dice][ListTargetSelection] open player={} action={} scope={} token={} candidates={}",
                selector.getName().getString(), request.actionId(), request.scope(), token, entries.size());
        return true;
    }

    public static void refresh(ServerPlayer selector, int token) {
        if (selector == null || selector.level().isClientSide()) {
            return;
        }
        Session session = SESSIONS.get(selector.getUUID());
        if (session == null || session.token != token) {
            return;
        }
        session.roster.queueRefresh();
    }

    private static void resend(ServerPlayer selector, Session session) {
        int token = session.token;
        List<ListTargetEntry> entries = session.roster.collect(selector, session.request);
        PacketDistributor.sendToPlayer(selector, new ListTargetOpenPayload(
                token, session.request.actionId(),
                session.request.scope() == ListTargetScope.TEAMMATES_ONLY, true, entries));
    }

    public static void confirm(ServerPlayer selector, int token, UUID targetId) {
        if (selector == null || targetId == null || selector.level().isClientSide()) {
            return;
        }
        Session session = SESSIONS.get(selector.getUUID());
        if (session == null || session.token != token) {
            return;
        }
        if (!selector.isAlive() || selector.isSpectator()) {
            forceClose(selector, "invalid_selector");
            return;
        }
        if (session.request.requiresDice() && !CurioSlotUtil.hasDiceEquipped(selector)) {
            forceClose(selector, "no_dice");
            return;
        }
        LivingEntity target = session.roster.resolve(selector, targetId, session.request);
        if (target == null) {
            ActionBars.deny(selector, "msg.astral_dice.list_target.target_lost");
            session.roster.queueRefresh();
            return;
        }
        SESSIONS.remove(selector.getUUID(), session);
        PacketDistributor.sendToPlayer(selector, new ListTargetClosePayload(token));
        LOGGER.debug("[Astral Dice][ListTargetSelection] confirm player={} action={} token={} target={}",
                selector.getName().getString(), session.request.actionId(), token, target.getName().getString());
        session.request.confirm(selector, target);
    }

    public static void cancel(ServerPlayer selector, int token) {
        if (selector == null || selector.level().isClientSide()) {
            return;
        }
        Session session = SESSIONS.get(selector.getUUID());
        if (session == null || session.token != token) {
            return;
        }
        SESSIONS.remove(selector.getUUID(), session);
        if (session.request.gateActiveSkill()) {
            SignSelectionGate.clear(selector);
        }
        if (session.request.onCancel() != null) {
            session.request.onCancel().accept(selector);
        }
        LOGGER.debug("[Astral Dice][ListTargetSelection] cancel player={} action={} token={}",
                selector.getName().getString(), session.request.actionId(), token);
    }

    public static void forceClose(ServerPlayer selector, String reason) {
        if (selector == null || selector.level().isClientSide()) {
            return;
        }
        Session session = SESSIONS.remove(selector.getUUID());
        if (session == null) {
            return;
        }
        if (session.request.gateActiveSkill()) {
            SignSelectionGate.clear(selector);
        }
        PacketDistributor.sendToPlayer(selector, new ListTargetClosePayload(session.token));
        if (session.request.onCancel() != null) {
            session.request.onCancel().accept(selector);
        }
        LOGGER.debug("[Astral Dice][ListTargetSelection] forceClose player={} action={} token={} reason={}",
                selector.getName().getString(), session.request.actionId(), session.token, reason);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        Session session = SESSIONS.get(serverPlayer.getUUID());
        if (session == null) {
            return;
        }
        if (serverPlayer.isSpectator() || !serverPlayer.isAlive()) {
            forceClose(serverPlayer, "invalid_state");
        } else if (session.request.requiresDice() && !CurioSlotUtil.hasDiceEquipped(serverPlayer)) {
            forceClose(serverPlayer, "no_dice");
        } else if (session.roster.refreshDue(serverPlayer)) {
            resend(serverPlayer, session);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide()) {
            return;
        }
        Session session = SESSIONS.remove(player.getUUID());
        if (session != null && session.request.gateActiveSkill()) {
            SignSelectionGate.clear(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer) || serverPlayer.level().isClientSide()) {
            return;
        }
        forceClose(serverPlayer, "death");
    }
}
