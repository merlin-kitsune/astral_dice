package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.combat.OrbitalBombardmentManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.ActorCards;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.EntityActions.MaterialLine;
import com.merlinkitsune.starengine.api.astral.EntityActions.MaterialSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/** The same ordered prefix drives both the estimate and the actual consumption. */
record PackCast(List<Card> sources, List<MaterialLine> lines, int taken, int strikes,
                float damage, boolean precision, List<ItemStack> pool) {
    record Card(ItemStack stack, MaterialSource source, int index) {}

    static int handCount(LivingEntity actor, boolean usableOnly) {
        int total = 0;
        for (var card : cards(actor, false, usableOnly)) total += card.stack().getCount();
        return total;
    }

    private static List<Card> cards(LivingEntity actor, boolean recycle, boolean usableOnly) {
        List<Card> cards = new ArrayList<>();
        cards.add(new Card(actor.getMainHandItem(), MaterialSource.MAIN_HAND, 0));
        cards.add(new Card(actor.getOffhandItem(), MaterialSource.OFF_HAND, 0));
        var handler = PlayerLikeTargets.find(actor);
        int i = 0;
        if (handler != null) {
            for (var stack : handler.inventory(actor)) cards.add(new Card(stack, MaterialSource.INVENTORY, i++));
        }
        Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        cards.removeIf(card -> {
            var s = card.stack();
            return s == null || s.isEmpty() || !seen.add(s)
                    || !(ModItems.isCardItem(s) || recycle && CardRegistry.itemToType(s) != null)
                    || usableOnly && (ActorCards.isExclusiveToOther(actor, s) || TemporaryCardUtil.isTemporary(s)
                    || handler != null && !handler.ownsStack(actor, s));
        });
        return cards;
    }

    static PackCast plan(LivingEntity actor, boolean recycle) {
        var sources = cards(actor, recycle, true);
        List<MaterialLine> lines = new ArrayList<>();
        int taken = 0;
        int cost = 0;
        for (var source : sources) {
            var stack = source.stack();
            int unit = MegasSignItem.cardCost(stack, actor);
            int count = 0;
            while (count < stack.getCount()) {
                count++;
                taken++;
                cost += unit;
                if (!recycle && capped(taken, cost)) break;
            }
            lines.add(new MaterialLine(source.source(), source.index(),
                    BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), stack.getHoverName().getString(), count, unit));
            if (!recycle && capped(taken, cost)) break;
        }
        if (recycle) {
            var pool = RandomCardHandler.getCardPool(RandomCardHandler.CardCategory.ALL);
            return pool.isEmpty() ? null : new PackCast(sources, lines, taken, 0, 0, false, pool);
        }
        if (taken < MegasSignItem.MIN_CARDS_TO_ACTIVATE) return null;
        int strikes = Math.min(taken / 2, OrbitalBombardmentManager.MAX_STRIKES);
        float damage = OrbitalBombardmentManager.BASE_DAMAGE + (float) cost * OrbitalBombardmentManager.COST_DAMAGE_MULTIPLIER;
        boolean precision = taken >= SignSkillUpgrade.MEGAS_PRECISION_CARDS.value(actor, OrbitalBombardmentManager.PRECISION_THRESHOLD);
        return new PackCast(List.copyOf(sources.subList(0, lines.size())), lines, taken, strikes, damage, precision, List.of());
    }

    private static boolean capped(int taken, int cost) {
        return MegasSignItem.estimateDamage(taken, cost) >= OrbitalBombardmentManager.MAX_TOTAL_DAMAGE_PER_CAST;
    }

    static boolean recycle(LivingEntity actor) {
        var plan = plan(actor, true);
        return plan != null && plan.execute(actor, null);
    }

    static boolean bombard(LivingEntity actor, LivingEntity target) {
        var plan = plan(actor, false);
        return plan != null && plan.execute(actor, target);
    }

    boolean execute(LivingEntity actor, LivingEntity target) {
        var handler = PlayerLikeTargets.find(actor);
        for (int i = 0; i < lines.size(); i++) {
            Card source = sources.get(i);
            source.stack().shrink(lines.get(i).count());
            if (source.stack().isEmpty()) {
                if (source.source() == MaterialSource.MAIN_HAND) actor.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                if (source.source() == MaterialSource.OFF_HAND) actor.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            }
        }
        if (taken > 0) ActorAuthority.changed(handler, actor);
        if (strikes == 0) return MimiSignItem.returnCards(actor, taken, pool);
        OrbitalBombardmentManager.schedule(actor, target, strikes, damage, precision);
        return true;
    }
}
