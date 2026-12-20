package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.client.HiddenSignEffect;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.sign.JillSignItem;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

import java.util.UUID;
import java.util.function.Consumer;

/** One movement modifier shared by stand-granted Swiftness effects. */
public final class StandSwiftnessEffect extends MobEffect {
    private static final UUID SPEED_ID = UUID.fromString("4daf2010-a2ad-4a4b-a6ed-433ced6c280e");
    private static final AttributeModifier SPEED = new AttributeModifier(SPEED_ID, "astral_dice:stand_swiftness", 0.2D,
            AttributeModifier.Operation.MULTIPLY_TOTAL);

    public StandSwiftnessEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x7CAFC6);
    }

    @Override
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        consumer.accept(HiddenSignEffect.INSTANCE);
    }

    @Override
    public String getDescriptionId() {
        return "effect.minecraft.speed";
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity holder, int amplifier) {
        refreshSpeed(holder);
    }

    public static void refreshSpeed(LivingEntity holder) {
        if (holder.level().isClientSide()) return;
        var speed = holder.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;

        boolean hasBonus = speed.getModifier(SPEED_ID) != null;
        boolean fen = holder.hasEffect(ModEffects.FEN_SWIFTNESS.get()) && CurioSlotUtil.hasDiceEquipped(holder);
        boolean jill = holder instanceof Player player && JillSignItem.isSwiftnessEnabled(player);
        boolean canGrant = (fen || jill) && !holder.hasEffect(MobEffects.MOVEMENT_SPEED);
        if (canGrant && !hasBonus) {
            speed.addTransientModifier(SPEED);
        } else if (!canGrant && hasBonus) {
            speed.removeModifier(SPEED_ID);
        }
    }

    @Override
    public void removeAttributeModifiers(LivingEntity holder, AttributeMap attributes, int amplifier) {
        super.removeAttributeModifiers(holder, attributes, amplifier);
        var speed = attributes.getInstance(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED_ID);
    }
}
