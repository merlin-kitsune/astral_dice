package com.merlinkitsune.astral_dice.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public final class RallyEffect extends MobEffect {
    public static final double ATTACK_BONUS = 2.0D;
    public static final UUID ATTACK_MODIFIER_ID = UUID.fromString("c73aa420-5274-44dc-8a5a-54618e233392");

    public RallyEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE53C34);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE,
                ATTACK_MODIFIER_ID.toString(),
                ATTACK_BONUS, AttributeModifier.Operation.ADDITION);
    }

    /** 固定 +2:不随 amplifier 放大(重复获得只刷时长,不叠层)。 */
    @Override
    public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
        return ATTACK_BONUS;
    }
}
