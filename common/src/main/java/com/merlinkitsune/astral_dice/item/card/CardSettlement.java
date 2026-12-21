package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.sign.CardGivenHooks;
import com.merlinkitsune.astral_dice.item.sign.MamushiSignItem;
import com.merlinkitsune.astral_dice.item.sign.TeruSignItem;
import com.merlinkitsune.astral_dice.item.MaidHealing;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** An ancillary hook cannot undo a grant or a successful primary effect. */
public final class CardSettlement {
    private static final Logger LOGGER = LoggerFactory.getLogger(CardSettlement.class);
    private CardSettlement() {}

    public static void after(String step, Runnable hook) {
        try {
            hook.run();
        } catch (RuntimeException failure) {
            LOGGER.error("Card already applied, {} failed", step, failure);
        }
    }

    // A weaker but longer vanilla effect can be queued even when addEffect returns false.
    // Refuse it before mutation. Equal strength must actually extend the active duration.
    static boolean improves(net.minecraft.world.effect.MobEffectInstance current, int strength, int ticks) {
        return current == null || improves(current.getAmplifier(), current.getDuration(), current.isInfiniteDuration(),
                strength, ticks);
    }

    static boolean improves(int current, int remaining, boolean infinite, int strength, int ticks) {
        return strength > current || strength == current && !infinite && ticks > remaining;
    }

    // Creative Inventory.add silently deletes overflow. Only offer one verified unit at a time.
    static int creativeUnits(int amount, BooleanSupplier insertOne) {
        int inserted = 0;
        while (inserted < amount && insertOne.getAsBoolean()) inserted++;
        return inserted;
    }

    public static void giveOrDrop(LivingEntity target, ItemStack stack) {
        if (stack.isEmpty() || PlayerLikeTargets.giveCard(null, target, stack)) return;
        if (!stack.isEmpty()) {
            var drop = new ItemEntity(target.level(), target.getX(), target.getY(), target.getZ(), stack);
            drop.setDefaultPickUpDelay();
            target.level().addFreshEntity(drop);
        }
    }

    static boolean reports(boolean copied, boolean otherRecipient, boolean event) {
        return !copied && (otherRecipient || event);
    }

    public static void give(LivingEntity giver, Player receiver, ItemStack card, boolean copied) {
        if (receiver == null || receiver.level().isClientSide() || card == null || card.isEmpty()) return;
        boolean report = reports(copied, giver != null && giver != receiver, CardGivenHooks.isFullAudienceEvent());
        ItemStack delivered = report ? card.copy() : ItemStack.EMPTY;
        boolean attack = TeruSignItem.isAttackCard(card);
        int amount = card.getCount();
        int inserted;
        if (receiver.getAbilities().instabuild) {
            inserted = creativeUnits(amount, () -> {
                if (VitaminPillChipItem.wouldDiscardCreativeCard(receiver, card)) return false;
                ItemStack single = card.copyWithCount(1);
                receiver.getInventory().add(single);
                if (!single.isEmpty()) return false;
                card.shrink(1);
                return true;
            });
        } else {
            receiver.getInventory().add(card);
            inserted = amount - card.getCount();
        }
        if (!card.isEmpty()) receiver.drop(card, false);
        // The drop still counts as delivery to the caller. Only cards that entered the
        // inventory trigger giver passives, extra copies or acquisition effects.
        if (inserted <= 0) return;
        if (report) delivered.setCount(inserted);
        received(copied ? null : giver, receiver, delivered, inserted, attack);
    }

    /** Delivers a copied card to a non-player actor without re-firing delivery copy or giver hooks. */
    public static void giveCopiedToActor(LivingEntity receiver, ItemStack card) {
        if (receiver == null || receiver.level().isClientSide() || card == null || card.isEmpty()) return;
        if (receiver instanceof Player player) {
            give(null, player, card, true);
            return;
        }
        int inserted = card.getCount();
        boolean attack = TeruSignItem.isAttackCard(card);
        boolean huo = card.is(ModItems.HUO_CARD.get());
        var handler = PlayerLikeTargets.find(receiver);
        if (handler != null && handler.giveCard(null, receiver, card)) {
            if (huo) {
                HuoCardItem.trackEntity(receiver);
            }
            received(null, receiver, ItemStack.EMPTY, inserted, attack);
            return;
        }
        if (!card.isEmpty()) {
            var drop = new ItemEntity(receiver.level(), receiver.getX(), receiver.getY(), receiver.getZ(), card);
            drop.setDefaultPickUpDelay();
            receiver.level().addFreshEntity(drop);
        }
    }

    /** The handler has accepted the entire card. Never retry after calling a passive. */
    public static void receivedByActor(LivingEntity giver, LivingEntity receiver, ItemStack delivered) {
        if (receiver == null || receiver.level().isClientSide() || delivered == null || delivered.isEmpty()) return;
        if (!(receiver instanceof Player) && delivered.is(ModItems.HUO_CARD.get())) {
            HuoCardItem.trackEntity(receiver);
        }
        boolean report = reports(false, giver != null && giver != receiver, CardGivenHooks.isFullAudienceEvent());
        boolean attack = TeruSignItem.isAttackCard(delivered);
        received(giver, receiver, report ? delivered : ItemStack.EMPTY, delivered.getCount(), attack);
    }

    private static void received(LivingEntity giver, LivingEntity receiver, ItemStack delivered, int inserted, boolean attack) {
        if (!delivered.isEmpty())
            after("delivery copy", () -> CardGivenHooks.fireDelivered(giver, receiver, delivered));
        if (receiver instanceof Player player) {
            after("acquisition", () -> VitaminPillChipItem.onCardGained(player, inserted));
        } else {
            after("actor acquisition", () -> {
                BattleChipItem.onCardGained(receiver, inserted);
                if (BattleChipItem.equipped(receiver, ModItems.VITAMIN_PILL_CHIP))
                    MaidHealing.add(receiver, VitaminPillChipItem.HEALING_POINTS_PER_CARD * inserted);
            });
        }
        if (attack) after("attack card count", () -> TeruSignItem.onAttackCardCount(receiver, inserted));
        if (giver != null)
            after("card recipient", () -> MamushiSignItem.onCardGivenToOther(giver, receiver));
        if (giver != null && giver != receiver) after("delivery", () -> CardGivenHooks.fire(giver, receiver));
    }

    /** Refund exactly once. A rejected inventory operation is required to leave its input intact. */
    static void refund(BooleanSupplier original, BooleanSupplier inventory, Runnable drop,
                       Consumer<RuntimeException> report) {
        try {
            if (original.getAsBoolean()) return;
        } catch (RuntimeException failure) {
            report.accept(failure);
        }
        try {
            if (inventory.getAsBoolean()) return;
        } catch (RuntimeException failure) {
            report.accept(failure);
        }
        drop.run();
    }
}
