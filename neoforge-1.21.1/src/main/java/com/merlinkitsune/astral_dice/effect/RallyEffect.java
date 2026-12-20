package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class RallyEffect extends MobEffect {
    public static final double ATTACK_BONUS = 2.0D;

    public RallyEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE53C34);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE,
                ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "rally_attack"),
                AttributeModifier.Operation.ADD_VALUE,
                amp -> ATTACK_BONUS);
    }
}
