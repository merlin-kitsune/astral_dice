package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.MoneyBombEffect;
import com.merlinkitsune.astral_dice.effect.ProblemDeliveryEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.party.PartyApi;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Per-body effects. Shop promotion, clearance and the coin part of Gift from Sky settle once on the owner. */
final class CompanionEvents {
    private static final String HEAT = "astral_dice:heat_until";
    private static final String DELIVERY = "astral_dice:delivery_until";
    private static final String NEXT_HIT = "astral_dice:delivery_next";
    private static final String SOURCE = "astral_dice:delivery_source";
    private static final String SOURCE_OWNER = "astral_dice:delivery_source_owner";
    private static final Map<LivingEntity, Object> DELIVERY_TASKS = new WeakHashMap<>();
    private CompanionEvents() {}

    private static void remember(LivingEntity actor, String key, UUID id) {
        var data = actor.getPersistentData();
        if (id == null) {
            data.remove(key + "_hi");
            data.remove(key + "_lo");
        } else {
            data.putLong(key + "_hi", id.getMostSignificantBits());
            data.putLong(key + "_lo", id.getLeastSignificantBits());
        }
    }

    private static UUID readId(LivingEntity actor, String key) {
        long hi = ModAttachments.actorDeadline(actor, key + "_hi");
        long lo = ModAttachments.actorDeadline(actor, key + "_lo");
        return hi == 0 && lo == 0 ? null : new UUID(hi, lo);
    }

    private static GlobalEventService.Origin source(LivingEntity actor) {
        UUID owner = readId(actor, SOURCE_OWNER);
        return new GlobalEventService.Origin(readId(actor, SOURCE),
                owner == null ? null : new GlobalEventService.Anchor(owner, actor.level().dimension()));
    }

    static void apply(LivingEntity source, LivingEntity target, AstralEvent event) {
        if (!ActorAuthority.companion(target)) return;
        var level = (ServerLevel) target.level();
        var id = event.id();
        int ticks = event.defaultDurationTicks();
        if (AstralEventIds.RED_HEAT_WARNING.equals(id)) {
            target.getPersistentData().putLong(HEAT, level.getGameTime() + ticks);
            heat(target, ticks);
        } else if (AstralEventIds.SWIFT_STRIDE.equals(id)) {
            EventEffects.speed(target, ticks);
        } else if (AstralEventIds.STORM_APPROACHING.equals(id)) {
            EventEffects.storm(target, ticks);
            randomCard(target);
            EventEffects.spawnStormWave(level, target);
        } else if (AstralEventIds.HAND_ERASURE.equals(id)) {
            erase(target);
        } else if (AstralEventIds.WORLD_COLLAPSE.equals(id)) {
            EventEffects.hurtAsEventCardPenalty(level, source, target, 4.0F, "world_collapse");
        } else if (AstralEventIds.GIFT_FROM_SKY.equals(id)) {
            randomCard(target);
        } else if (AstralEventIds.ANGEL_DESCENT.equals(id)) {
            target.heal(4.0F);
        } else if (AstralEventIds.PROBLEM_DELIVERY.equals(id)) {
            var data = target.getPersistentData();
            data.putLong(DELIVERY, level.getGameTime() + ticks);
            data.putLong(NEXT_HIT, level.getGameTime());
            EventEffects.delivery(target, ticks);
            var origin = GlobalEventService.Origin.capture(source);
            remember(target, SOURCE, origin.id());
            remember(target, SOURCE_OWNER, origin.anchor() == null ? null : origin.anchor().owner());
            delivery(target);
        } else if (AstralEventIds.BATTLE_FRENZY.equals(id)) {
            giveCard(target, new ItemStack(ModItems.ATTACK_CARD_EPIC.get()));
        } else if (AstralEventIds.MONEY_BOMB.equals(id) && source == target) {
            MoneyBombEffect.arm(target);
        }
        // Group comparisons, teleportation and storm coverage use one combined audience in afterGlobal.
    }

    private static void randomCard(LivingEntity target) {
        giveCard(target, RandomCardHandler.randomCard(RandomCardHandler.CardCategory.ALL));
    }

    static void giveCard(LivingEntity target, ItemStack stack) {
        com.merlinkitsune.astral_dice.item.card.CardSettlement.giveOrDrop(target, stack);
    }

    private static void erase(LivingEntity actor) {
        DiceCardLoadout.eraseAll(TemporaryCardUtil.findEquippedDice(actor));
        var handler = PlayerLikeTargets.find(actor);
        if (handler == null) return;
        var cards = new ArrayList<ItemStack>();
        var seen = new IdentityHashMap<ItemStack, Boolean>();
        for (ItemStack stack : handler.inventory(actor)) {
            if (stack != null && !stack.isEmpty() && ModItems.isCardItem(stack)
                    && seen.put(stack, true) == null && handler.ownsStack(actor, stack)) cards.add(stack);
        }
        if (!cards.isEmpty()) {
            cards.get(actor.getRandom().nextInt(cards.size())).shrink(1);
            ActorAuthority.changed(handler, actor);
        }
    }

    static void resume(LivingEntity actor) {
        if (!(actor.level() instanceof ServerLevel level) || PartyApi.companionOwner(actor).isEmpty()) return;
        long heatEnd = ModAttachments.actorDeadline(actor, HEAT);
        long deliveryEnd = ModAttachments.actorDeadline(actor, DELIVERY);
        if (heatEnd <= 0 && deliveryEnd <= 0) return;
        // EntityJoinLevelEvent can run before insertion. Never hurt or spawn drops in that callback.
        var id = actor.getUUID();
        EventCardService.schedule(level, 1, world -> {
            if (!(world.getEntity(id) instanceof LivingEntity current) || !ActorAuthority.companion(current)) return;
            long now = world.getGameTime();
            if (heatEnd > 0 && ModAttachments.actorDeadline(current, HEAT) == heatEnd) {
                long ticks = heatEnd - now;
                if (ticks > 0) heat(current, (int) Math.min(Integer.MAX_VALUE, ticks));
                else clearHeat(current);
            }
            if (deliveryEnd > 0 && ModAttachments.actorDeadline(current, DELIVERY) == deliveryEnd) {
                if (deliveryEnd <= now) clearDelivery(current);
                else delivery(current);
            }
        });
    }

    private static void clearHeat(LivingEntity target) {
        target.getPersistentData().remove(HEAT);
        EventEffects.heat(target, 0);
    }

    private static void clearDelivery(LivingEntity target) {
        target.getPersistentData().remove(DELIVERY);
        target.getPersistentData().remove(NEXT_HIT);
        remember(target, SOURCE, null);
        remember(target, SOURCE_OWNER, null);
        DELIVERY_TASKS.remove(target);
        EventEffects.clearDeliveryIndicator(target);
    }

    private static void heat(LivingEntity actor, int ticks) {
        EventEffects.heat(actor, ticks);
        var id = actor.getUUID();
        long end = ModAttachments.actorDeadline(actor, HEAT);
        EventCardService.schedule((ServerLevel) actor.level(), ticks, level -> {
            if (level.getEntity(id) instanceof LivingEntity target && ModAttachments.actorDeadline(target, HEAT) == end)
                clearHeat(target);
        });
    }

    static boolean healBlocked(LivingEntity actor) {
        return ModAttachments.actorDeadline(actor, DELIVERY) > actor.level().getGameTime()
                && EventEffects.deliveryActive(actor);
    }

    private static void delivery(LivingEntity target) {
        if (!ActorAuthority.companion(target)) return;
        if (!healBlocked(target)) {
            clearDelivery(target);
            return;
        }
        var level = (ServerLevel) target.level();
        long now = level.getGameTime();
        long end = ModAttachments.actorDeadline(target, DELIVERY);
        long next = ModAttachments.actorDeadline(target, NEXT_HIT);
        if (next <= now) {
            next = now + ProblemDeliveryEffect.DAMAGE_INTERVAL_TICKS;
            target.getPersistentData().putLong(NEXT_HIT, next);
            EventEffects.hurtAsEventCardPenalty(level, source(target).find(level), target, 2.0F, "problem_delivery");
        }
        var id = target.getUUID();
        // A join callback can resume the same timer before its older queued callback fires.
        Object task = new Object();
        DELIVERY_TASKS.put(target, task);
        long expected = next;
        long delay = Math.min(end, next) - now;
        EventCardService.schedule(level, (int) Math.min(Integer.MAX_VALUE, delay), world -> {
            if (world.getEntity(id) instanceof LivingEntity current
                    && DELIVERY_TASKS.remove(current, task) && ModAttachments.actorDeadline(current, DELIVERY) == end
                    && ModAttachments.actorDeadline(current, NEXT_HIT) == expected) delivery(current);
        });
    }
}
