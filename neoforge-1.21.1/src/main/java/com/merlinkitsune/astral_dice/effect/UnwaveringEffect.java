package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.starengine.combat.CombatFormula;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 岿然不动每级提供 6 点防御力，并通过原版护甲属性作用于原版伤害。 */
public class UnwaveringEffect extends MobEffect {
    public static final int DURATION_TICKS = 20 * 120;
    public static final int DEFENSE_PER_LEVEL = 6;
    public static final ResourceLocation ARMOR_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "unwavering_armor");

    public UnwaveringEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x4A90D9);
        this.addAttributeModifier(Attributes.ARMOR, ARMOR_MODIFIER_ID, AttributeModifier.Operation.ADD_VALUE,
                amplifier -> defensePoints(amplifier) / CombatFormula.PLAYER_ARMOR_COEF);
    }

    public static int defensePoints(int amplifier) {
        return DEFENSE_PER_LEVEL * AstralGameplayConstants.stackedEffectLevel(amplifier);
    }
}
