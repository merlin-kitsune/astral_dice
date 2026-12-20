package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class ArmorCurseMixin {
    // Vanilla reads armor in getArmorValue and toughness in getDamageAfterArmorAbsorb.
    @Redirect(method = {"getArmorValue", "getDamageAfterArmorAbsorb"}, require = 2,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double astralDice$readArmorWithCurseCorrection(LivingEntity entity, Holder<Attribute> attribute) {
        return DiceCombatModifiers.vanillaArmorAttribute(entity, attribute);
    }
}
