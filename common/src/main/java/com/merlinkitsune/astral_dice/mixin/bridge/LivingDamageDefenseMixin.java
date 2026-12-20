package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingDamageDefenseMixin {
    @Redirect(method = {"getDamageAfterArmorAbsorb", "getDamageAfterMagicAbsorb"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean astralDice$applyDefenseRules(DamageSource source, TagKey<DamageType> tag) {
        return DamageRuleRegistry.bypassesDefense(source, (LivingEntity) (Object) this, tag);
    }
}
