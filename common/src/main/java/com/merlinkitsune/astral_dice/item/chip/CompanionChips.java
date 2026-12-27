package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.WeakHashMap;

/** Equipment identity is transient. It never grants a licence or keeps an unloaded entity alive. */
public final class CompanionChips {
    private CompanionChips() {}

    static final class Slots<T> {
        private final Map<Integer, WeakReference<T>> retained = new HashMap<>();
        private int previous = Integer.MIN_VALUE;

        void remember(int slot, T stack) {
            if (stack == null) retained.remove(slot);
            else if (!same(slot, stack)) retained.put(slot, new WeakReference<>(stack));
        }

        boolean same(int slot, T stack) {
            var saved = retained.get(slot);
            return stack != null && saved != null && saved.get() == stack;
        }

        boolean changed(OptionalInt mask, boolean enabled) {
            int next = enabled ? mask.orElse(-1) : -2;
            if (previous == next) return false;
            previous = next;
            return true;
        }
    }

    // Server thread only. Pre-existing items are recorded on joining a level, before normal slot writes.
    private static final Map<LivingEntity, Slots<ItemStack>> KNOWN = new WeakHashMap<>();

    public static boolean tracked(LivingEntity holder) {
        return !(holder instanceof Player) && !holder.level().isClientSide()
                && (KNOWN.containsKey(holder) || PartyRelations.companionOwner(holder) != null
                || PlayerLikeTargets.isPlayerLike(holder));
    }

    public static void remember(LivingEntity holder, int index, ItemStack stack) {
        if (holder instanceof Player || holder.level().isClientSide()) return;
        KNOWN.computeIfAbsent(holder, ignored -> new Slots<>()).remember(index,
                stack.isEmpty() || !(stack.getItem() instanceof BaseChipItem) ? null : stack);
    }

    public static boolean retained(LivingEntity holder, int index, ItemStack stack) {
        if (holder instanceof Player || holder.level().isClientSide()) return false;
        var slots = KNOWN.get(holder);
        return slots != null && slots.same(index, stack);
    }

    private static boolean enabled(LivingEntity holder) {
        return PlayerLikeTargets.supports(holder, PlayerLikeTargets.Capability.CHIPS);
    }

    /** A permission transition changes attributes even if Curios sees no item change. */
    public static boolean changed(LivingEntity holder) {
        if (holder instanceof Player || holder.level().isClientSide() || !tracked(holder)) return false;
        return KNOWN.computeIfAbsent(holder, ignored -> new Slots<>())
                .changed(ChipResearch.loadoutPermissions(holder), enabled(holder));
    }

    /** For effect lookups only. Never hide a suspended item from removal, death drops or the inventory UI. */
    public static boolean usable(LivingEntity holder, ItemStack stack) {
        if (!(stack.getItem() instanceof BaseChipItem)) return true;
        return enabled(holder) && !ChipResearch.locked(holder, stack)
                && (!com.merlinkitsune.astral_dice.item.CompanionEquipment.merged(holder)
                || com.merlinkitsune.astral_dice.item.CompanionEquipment.INSTANCE.loadout(holder).active(stack));
    }

    public static boolean equipped(LivingEntity holder, Item item) {
        return holder != null && CurioSlotUtil.hasDiceEquipped(holder)
                && ChipEquip.active(holder, item);
    }
}
