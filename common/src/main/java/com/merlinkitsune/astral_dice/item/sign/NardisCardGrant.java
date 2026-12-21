package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Inventory requirements shared by the active cast and its tooltip. */
record NardisCardGrant(int cardCount, int freeSlotsRequired, boolean atLimit, boolean hasSpace) {
    static NardisCardGrant check(LivingEntity actor, ItemStack stack) {
        int remaining = TemporaryCardUtil.MAX_TEMPORARY_CARDS - TemporaryCardUtil.countTemporaryTotal(actor);
        if (remaining <= 0) {
            return new NardisCardGrant(0, 0, true, false);
        }
        int minimum = TemporaryCardUtil.MIN_FREE_SLOTS_TO_CAST;
        int cardCount = SignSkillUpgrade.NARDIS_TEMPORARY_CARDS.value(stack, minimum);
        int required = Math.max(minimum, Math.min(remaining, cardCount));
        return new NardisCardGrant(cardCount, required, false,
                TemporaryCardUtil.countFreeSlots(actor) >= required);
    }
}
