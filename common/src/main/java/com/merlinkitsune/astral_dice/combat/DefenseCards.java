package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;

/** 普通受击消耗常规防御牌的耐久。闪避只兑换一张闪避反击。 */
final class DefenseCards {
    private DefenseCards() {}

    static void wear(LivingEntity defender, ItemStack die) {
        if (die.isEmpty() || defender.level().isClientSide()) return;
        var loadout = DiceLoadoutAccess.enhancement(die);
        ArrayList<AppliedStone> remaining = null;
        int freed = 0;
        var cards = loadout.appliedStones();
        for (int i = cards.size() - 1; i >= 0; i--) {
            var card = cards.get(i);
            if (!CardRegistry.isDefense(card.type()) || card.uses() <= 0
                    || CardRegistry.DODGE_COUNTER_TYPE.equals(card.type())) continue;
            if (remaining == null) remaining = new ArrayList<>(cards);
            if (card.uses() == 1) {
                remaining.remove(i);
                freed += MisakiSignItem.effectiveCost(defender, card.type());
            } else {
                remaining.set(i, card.withUses(card.uses() - 1));
            }
        }
        if (remaining != null) update(die, loadout, remaining, freed);
    }

    static void redeem(LivingEntity defender, ItemStack die) {
        if (die.isEmpty() || defender.level().isClientSide() || !defender.isAlive()
                || !(defender instanceof Player) && !DiceCombatParticipants.isParticipant(defender)
                || CounterStateManager.charges(defender) == Integer.MAX_VALUE) return;
        var loadout = DiceLoadoutAccess.enhancement(die);
        var cards = loadout.appliedStones();
        for (int i = 0; i < cards.size(); i++) {
            var card = cards.get(i);
            if (!CardRegistry.DODGE_COUNTER_TYPE.equals(card.type()) || card.uses() <= 0) continue;
            var remaining = new ArrayList<>(cards);
            int freed = 0;
            if (card.uses() <= 1) {
                remaining.remove(i);
                freed = MisakiSignItem.effectiveCost(defender, card.type());
            } else {
                remaining.set(i, card.withUses(card.uses() - 1));
            }
            update(die, loadout, remaining, freed);
            CounterStateManager.grantEntity(defender, 1);
            if (defender instanceof Player player) Adv.award(player, "n26");
            return;
        }
    }

    private static void update(ItemStack die, WeaponEnhancement old, ArrayList<AppliedStone> cards, int freed) {
        DiceLoadoutAccess.setEnhancement(die, new WeaponEnhancement(old.usedCost(), old.maxCost(),
                Math.max(0, old.usedDefenseCost() - freed), old.maxDefenseCost(), old.starLevel(), cards));
    }
}
