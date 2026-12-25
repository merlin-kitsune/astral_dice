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

/** 常规受击时消耗所有已装防御牌（含闪避反击）的耐久。闪避成功只发放 1 层反击，不额外消耗闪避反击耐久。 */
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
            if (!CardRegistry.isDefense(card.type()) || card.uses() <= 0) continue;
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
        for (var card : loadout.appliedStones()) {
            if (!CardRegistry.DODGE_COUNTER_TYPE.equals(card.type()) || card.uses() <= 0) continue;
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
