package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.function.BooleanSupplier;

/** The manual effect-card boundary. Selection, a rejected cast and an automatic copy never advance it. */
public final class AiCardActions {
    private AiCardActions() {}

    public static boolean play(Player user, String card, int played, int ordinary, boolean regular,
                               boolean damaging, BooleanSupplier apply) {
        if (!(user instanceof ServerPlayer p)) return apply.getAsBoolean();
        var play = DragonSkill.begin(p, card, regular, damaging);
        boolean playedCard = false;
        try {
            playedCard = Permissions.tryPlay(p, played, ordinary, apply);
            if (!playedCard) return false;
        } finally {
            DragonSkill.end(p, play, playedCard);
        }
        boolean doubleCharge = BattleChipItem.onPlayWithCredit(p, card);
        Adv.award(p, "n07");
        Outsourcing.usedCard(p);
        switch (card) {
            case "hamburger", "chocolate_cake", "donut", "luxury_feast" -> {
                Outsourcing.meal(p);
                if (PandamanSignItem.isEquipped(p) && CounterStateManager.grantAndCheck(p, PandamanSkill.COUNTER_PER_MEAL)) {
                    Attempt.begin(p, "meal");
                    if (doubleCharge) Adv.award(p, "h71");
                }
            }
        }
        return true;
    }
}
