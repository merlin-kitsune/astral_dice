package com.merlinkitsune.astral_dice.advancement;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.DonutCardItem;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.sign.Permissions;
import com.merlinkitsune.astral_dice.target.SelectorRangeModifiers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class CardGoals {
    private CardGoals() {}

    public static void reset(Player p) {
        Attempt.take(p, "round");
        Attempt.take(p, "page");
        Attempt.take(p, "copies");
        Attempt.take(p, "charm");
    }

    public static int allowance(Player p) {
        return EffectCardPeriod.uncappedPlays(p) + (p instanceof ServerPlayer sp ? Permissions.plays(sp) : 0);
    }

    public static void played(Player p, String card, int number, int max, int growth, boolean qualified,
                              boolean temporary) {
        if (!(p instanceof ServerPlayer)) return;
        if (temporary) CombatGoals.temporary(p, true);
        var round = Attempt.current(p, "round");
        if (qualified && round.card == null) round.card = card;
        if (growth > 0 && number > max - growth && round.card != null && !round.card.equals(card))
            Adv.award(p, "h30");
        if (!"chocolate_cake".equals(card) && round.count >= 2 && number >= max - round.count + 2)
            Adv.award(p, "h67");
        Attempt.take(p, "copies");
        if (EffectCardPeriod.getBonusPlays(p) > 0 && number > max - EffectCardPeriod.getBonusPlays(p))
            Attempt.begin(p, "copies").forTicks(1);
    }

    public static void donut(Player user, LivingEntity target, float before, ServerPlayer issuer) {
        if (!(user instanceof ServerPlayer) || target.getHealth() <= before) return;
        if (issuer != null && target instanceof Player && before <= target.getMaxHealth() * 0.5f
                && target.getHealth() - before > 10) Adv.pair(user, issuer, "h08");
        if (EffectCardPeriod.getPlayCount(user) == 0 || !Adv.teammates(user, target)
                || !BattleChipItem.equipped(user, ModItems.ANCIENT_STAFF_CHIP)) return;
        double range = SelectorRangeModifiers.apply(user, DonutCardItem.TYPE_ID, DonutCardItem.LOCK_RANGE);
        double distance = target.distanceToSqr(user);
        double normal = range - BattleChipItem.STAFF_RANGE;
        if (distance > normal * normal && distance <= range * range) Adv.award(user, "h64");
    }

    public static Attempt page(Player caster) {
        var page = Attempt.find(caster, "page");
        return page != null && EffectCardPeriod.getPlayCount(caster) + 1 > allowance(caster) - page.count ? page : null;
    }
}
