package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.KingPowerEffect;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 王之力每级追加 5 点骰战伤害，成功出牌时承受 4 点自伤。 */
public class EffectCardItem extends StackingEffectCardItem {
    public EffectCardItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String cardTypeId() {
        return "king_power";
    }

    @Override
    protected Holder<MobEffect> getEffect() {
        return ModEffects.KING_POWER;
    }

    @Override
    protected int getEffectDuration() {
        return KingPowerEffect.DURATION_TICKS;
    }

    @Override
    boolean applyStack(Level level, LivingEntity user, LivingEntity applyTo, ItemStack stack) {
        if (!super.applyStack(level, user, applyTo, stack)) return false;
        CardSettlement.after("king power self-damage", () -> user.hurt(ModDamageTypes.selfDamage(level, user), 4.0F));
        return true;
    }
}
