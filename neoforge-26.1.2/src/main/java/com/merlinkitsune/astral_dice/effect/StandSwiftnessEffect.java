package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.item.sign.JillSignItem;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** One movement modifier shared by stand-granted Swiftness effects. */
public final class StandSwiftnessEffect extends MobEffect {
    private static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "stand_swiftness");
    private static final AttributeModifier SPEED = new AttributeModifier(SPEED_ID, 0.2D,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    public StandSwiftnessEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x7CAFC6);
    }

    @Override
    public String getDescriptionId() {
        return "effect.minecraft.speed";
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity holder, int amplifier) {
        refreshSpeed(holder);
        return true;
    }

    public static void refreshSpeed(LivingEntity holder) {
        if (holder.level().isClientSide()) return;
        var speed = holder.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;

        boolean hasBonus = speed.getModifier(SPEED_ID) != null;
        boolean fen = holder.hasEffect(ModEffects.FEN_SWIFTNESS) && CurioSlotUtil.hasDiceEquipped(holder);
        boolean jill = holder instanceof Player player && JillSignItem.isSwiftnessEnabled(player);
        boolean canGrant = (fen || jill) && !holder.hasEffect(MobEffects.SPEED);
        if (canGrant && !hasBonus) {
            speed.addTransientModifier(SPEED);
        } else if (!canGrant && hasBonus) {
            speed.removeModifier(SPEED_ID);
        }
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributes) {
        super.removeAttributeModifiers(attributes);
        var speed = attributes.getInstance(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED_ID);
    }
}
