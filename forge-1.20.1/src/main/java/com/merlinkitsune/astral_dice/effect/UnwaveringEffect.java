package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.starengine.combat.CombatFormula;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

/** 岿然不动每级提供 6 点防御力，并通过原版护甲属性作用于原版伤害。 */
public class UnwaveringEffect extends MobEffect {
    public static final int DURATION_TICKS = 20 * 120;
    public static final int DEFENSE_PER_LEVEL = 6;
    public static final UUID ARMOR_MODIFIER_ID = UUID.fromString("a941d5ed-605a-55c2-834c-4cf3ba28dab0");

    public UnwaveringEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x4A90D9);
        this.addAttributeModifier(Attributes.ARMOR, ARMOR_MODIFIER_ID.toString(),
                DEFENSE_PER_LEVEL / CombatFormula.PLAYER_ARMOR_COEF, AttributeModifier.Operation.ADDITION);
    }

    @Override
    public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
        return defensePoints(amplifier) / CombatFormula.PLAYER_ARMOR_COEF;
    }

    public static int defensePoints(int amplifier) {
        return DEFENSE_PER_LEVEL * AstralGameplayConstants.stackedEffectLevel(amplifier);
    }
}
