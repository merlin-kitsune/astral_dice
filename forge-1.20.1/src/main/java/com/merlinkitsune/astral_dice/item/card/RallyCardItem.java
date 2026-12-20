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
        rally(target);
        for (LivingEntity ally : RadiusTargets.find(level, LivingEntity.class, target.position(), ALLY_RADIUS,
                entity -> entity != target && entity.isAlive() && !entity.isSpectator()
                        && TeamTargets.isFriendly(user, entity))) {
            rally(ally);
        }
        return true;
    }

    private static void rally(LivingEntity target) {
        PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.RALLY.get(), DURATION_TICKS));
    }
}
