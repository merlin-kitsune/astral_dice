package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.advancement.CardGoals;

import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.merlinkitsune.astral_dice.network.ChatNotices;

public final class DonutCardItem extends BaseEffectCardItem {
    public static final String TYPE_ID = "donut";
    public static final double LOCK_RANGE = 16.0D;
    public static final float HEAL_AMOUNT = 6.0F;
    public static final float LOW_HEALTH_FRACTION = 0.5F;
    public static final float LOW_HEALTH_HEAL_AMOUNT = 10.0F;

    static {
        registerSelectorAction(TYPE_ID, TargetType.NON_HOSTILE, true, LOCK_RANGE, TeamTargets::isFriendly);
    }

    public DonutCardItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String cardTypeId() {
        return TYPE_ID;
    }

    @Override
    public String selectorActionId() {
        return TYPE_ID;
    }

    @Override
    protected boolean isHealingCard() {
        return true;
    }

    static float amount(LivingEntity target) {
        return target.getHealth() <= target.getMaxHealth() * LOW_HEALTH_FRACTION
                ? com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("card", "effect_card_donut", "lowHeal", (int) LOW_HEALTH_HEAL_AMOUNT)
                : com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("card", "effect_card_donut", "heal", (int) HEAL_AMOUNT);
    }

    @Override
    protected boolean tryApplyEffect(Level level, Player user, LivingEntity target, ItemStack stack) {
        if (!target.isAlive() || !TeamTargets.isFriendly(user, target)) return false;
        float amount = amount(target);
        float before = target.getHealth();
        var issuer = com.merlinkitsune.astral_dice.item.sign.Permissions.healWithCredit(user, target, amount + EmaSignItem.cardHealingBonus(user, target));
        CardGoals.donut(user, target, before, issuer);
        ChatNotices.sendToOther(user, target, "msg.astral_dice.effect_card_received", user.getDisplayName(), stack.getHoverName());
        return true;
    }
}
