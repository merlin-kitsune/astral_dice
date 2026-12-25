package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.merlinkitsune.astral_dice.network.ChatNotices;

public final class RallyCardItem extends BaseEffectCardItem {
    public static final String TYPE_ID = "rally";
    public static final double LOCK_RANGE = 24.0D;
    public static final double ALLY_RADIUS = 5.0D;
    public static final int DURATION_TICKS = 120 * 20;

    static {
        registerSelectorAction(TYPE_ID, TargetType.NON_HOSTILE, true, LOCK_RANGE, TeamTargets::isFriendly);
    }

    public RallyCardItem(Properties properties) {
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
    protected boolean tryApplyEffect(Level level, Player user, LivingEntity target, ItemStack stack) {
        if (!target.isAlive() || !TeamTargets.isFriendly(user, target)) return false;
        rallyAll(level, user, target);
        return true;
    }

    static boolean rallyAll(Level level, LivingEntity user, LivingEntity target) {
        return rallyAll(level, user, target, true);
    }

    static boolean rallyAll(Level level, LivingEntity user, LivingEntity target, boolean commit) {
        var allies = RadiusTargets.find(level, LivingEntity.class, target.position(), ALLY_RADIUS,
                entity -> entity != target && entity.isAlive() && !entity.isSpectator()
                        && com.merlinkitsune.starengine.combat.PartyRelations.isSameTeam(user, entity));
        boolean player = user instanceof Player;
        boolean applied = (player || eligible(target)) && (!commit || rally(target));
        if (commit && applied) {
            ChatNotices.sendToOther(user, target, "msg.astral_dice.effect_card_received",
                    user.getDisplayName(), com.merlinkitsune.astral_dice.item.ModItems.EFFECT_CARD_RALLY.get().getName(com.merlinkitsune.astral_dice.item.ModItems.EFFECT_CARD_RALLY.get().getDefaultInstance()));
        }
        for (LivingEntity ally : allies) {
            if (applied && !commit) break;
            if (applied) {
                CardSettlement.after("additional rally target", () -> {
                    if ((player || eligible(ally)) && rally(ally)) {
                        ChatNotices.sendToOther(user, ally, "msg.astral_dice.effect_card_received",
                                user.getDisplayName(), com.merlinkitsune.astral_dice.item.ModItems.EFFECT_CARD_RALLY.get().getName(com.merlinkitsune.astral_dice.item.ModItems.EFFECT_CARD_RALLY.get().getDefaultInstance()));
                    }
                });
            } else {
                boolean allyApplied = (player || eligible(ally)) && (!commit || rally(ally));
                if (commit && allyApplied) {
                    ChatNotices.sendToOther(user, ally, "msg.astral_dice.effect_card_received",
                            user.getDisplayName(), com.merlinkitsune.astral_dice.item.ModItems.EFFECT_CARD_RALLY.get().getName(com.merlinkitsune.astral_dice.item.ModItems.EFFECT_CARD_RALLY.get().getDefaultInstance()));
                }
                applied = allyApplied;
            }
        }
        return applied;
    }

    private static boolean eligible(LivingEntity target) {
        return CardSettlement.improves(target.getEffect(ModEffects.RALLY), 0, DURATION_TICKS);
    }

    private static boolean rally(LivingEntity target) {
        return PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.RALLY, DURATION_TICKS));
    }
}
