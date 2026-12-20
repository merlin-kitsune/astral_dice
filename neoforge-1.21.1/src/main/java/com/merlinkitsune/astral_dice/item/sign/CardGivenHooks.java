package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 「给牌」事件的中立钩子。
 *
 * <p>上游把「让对方获得卡牌」的唯一漏斗收敛在 {@code VitaminPillChipItem#giveCard}，
 * 被动效果（例：少主立牌「双赢」）订阅本钩子即可同时覆盖主动发卡与「你有我有」。
 *
 * <p>2026-11-09（C）：发牌方放宽到 {@link LivingEntity}，非玩家发牌（注册生物 / 未知来源）
 * 也会进入钩子并打 {@code AP_CARD_GIVEN} 锚点；是否结算由订阅者按自身语义决定。
 */
public final class CardGivenHooks {

    private static final Logger LOGGER = LoggerFactory.getLogger(CardGivenHooks.class);

    /** 订阅者实现本接口并注册。 */
    public interface Listener {
        void onCardGiven(LivingEntity giver, LivingEntity receiver);
    }

    private static final java.util.List<Listener> LISTENERS = new java.util.ArrayList<>();

    private record DeliveredCards(LivingEntity giver, LivingEntity receiver, ItemStack cards,
                                  java.util.Set<Player> globalEventRecipients) {}

    private record EventAudience(boolean fullAudience, java.util.Set<Player> globalEventRecipients,
                                 java.util.List<DeliveredCards> pendingCopies) {}

    private static final ThreadLocal<EventAudience> EVENT_AUDIENCE = new ThreadLocal<>();

    public static boolean isFullAudienceEvent() {
        EventAudience audience = EVENT_AUDIENCE.get();
        return audience != null && audience.fullAudience();
    }

    public static void withEventAudience(boolean fullAudience, Runnable action) {
        withEventAudience(fullAudience, null, action);
    }

    public static void withEventAudience(boolean fullAudience, java.util.List<Player> globalEventRecipients,
                                         Runnable action) {
        EventAudience previous = EVENT_AUDIENCE.get();
        var pending = previous == null ? new java.util.ArrayList<DeliveredCards>() : previous.pendingCopies();
        var recipients = globalEventRecipients == null ? null : java.util.Set.copyOf(globalEventRecipients);
        EVENT_AUDIENCE.set(new EventAudience(fullAudience, recipients, pending));
        try {
            action.run();
        } finally {
            if (previous == null) {
                EVENT_AUDIENCE.remove();
                // Original event rewards get first use of every recipient's inventory space.
                for (DeliveredCards delivery : pending) fireCopies(delivery, true);
            } else {
                EVENT_AUDIENCE.set(previous);
            }
        }
    }

    /** Copies the delivered stack after the original recipients have received their cards. */
    public static void fireDelivered(LivingEntity giver, LivingEntity receiver, ItemStack card) {
        EventAudience audience = EVENT_AUDIENCE.get();
        var delivery = new DeliveredCards(giver, receiver, card,
                audience == null ? null : audience.globalEventRecipients());
        if (audience != null && audience.fullAudience()) {
            audience.pendingCopies().add(delivery);
        } else {
            fireCopies(delivery, false);
        }
    }

    private static void fireCopies(DeliveredCards delivery, boolean fullAudience) {
        try {
            EmaSignItem.copyDeliveredCards(delivery.giver(), delivery.receiver(), delivery.cards(), fullAudience,
                    delivery.globalEventRecipients());
        } catch (RuntimeException exception) {
            LOGGER.warn("[Astral Dice][CardGiven] failed to copy delivered cards", exception);
        }
    }

    private CardGivenHooks() {
    }

    public static void subscribe(Listener listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    /** 中立发牌入口：giver 可为 null（未知发牌方）。 */
    public static void fire(LivingEntity giver, LivingEntity receiver) {
        if (receiver == null) return;
        if (receiver.level() == null || receiver.level().isClientSide()) return;
        if (giver != null && giver == receiver) return;
        LOGGER.info("AP_CARD_GIVEN: giver={}:receiver={}",
                giver == null ? "none" : giver.getName().getString(), receiver.getName().getString());
        for (Listener listener : LISTENERS) {
            try {
                listener.onCardGiven(giver, receiver);
            } catch (RuntimeException e) {
                LOGGER.warn("[Astral Dice][CardGiven] listener failed", e);
            }
        }
    }
}
