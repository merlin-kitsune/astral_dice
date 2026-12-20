package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class EmaGiftEffect extends MobEffect {
    private static final String BATTLE_ATTACK_ID = "f74e1809-1e46-4e7e-9f1f-263d02d38544";
    private static final String GIFT_SPEED_ID = "a84710cd-51c1-4536-bf2b-05c3cae7ad5e";

    public EmaGiftEffect(boolean battle) {
        super(MobEffectCategory.BENEFICIAL, battle ? 0xAF538B : 0xE78DB1);
        if (battle) {
            addAttributeModifier(Attributes.ATTACK_DAMAGE, BATTLE_ATTACK_ID,
                    EmaSignItem.BATTLE_ATTACK_BONUS, AttributeModifier.Operation.ADDITION);
        } else {
            addAttributeModifier(Attributes.MOVEMENT_SPEED, GIFT_SPEED_ID,
                    EmaSignItem.GIFT_SPEED_BONUS, AttributeModifier.Operation.MULTIPLY_TOTAL);
        }
    }

    @Override
    public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
        return modifier.getAmount();
    }
}
