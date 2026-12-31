package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Apothic replaces CombatRules itself. Calling it from here would enter the same hook again.
// Use the platform's vanilla reductions only when the hit actually reached this defense stage.
@Pseudo
@Mixin(targets = "dev.shadowsoffire.apothic_attributes.api.ALCombatRules", remap = false)
abstract class ApothicDefenseMixin {
    @Inject(method = "getDamageAfterArmor", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void astralDice$armor(LivingEntity victim, DamageSource source, float damage,
                                         float armor, float toughness, CallbackInfoReturnable<Float> callback) {
        if (!DamageRuleRegistry.skipsApothicAttributes(source)) return;
        float effective = armor - damage / (2.0F + toughness / 4.0F);
        float fraction = Mth.clamp(effective, armor * 0.2F, 20.0F) / 25.0F;
        var weapon = source.getWeaponItem();
        if (weapon != null && victim.level() instanceof ServerLevel level) {
            fraction = Mth.clamp(EnchantmentHelper.modifyArmorEffectiveness(level, weapon, victim, source, fraction), 0.0F, 1.0F);
        }
        callback.setReturnValue(damage * (1.0F - fraction));
    }

    @Inject(method = "getDamageAfterProtection", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void astralDice$protection(LivingEntity victim, DamageSource source, float damage,
                                              float protection, CallbackInfoReturnable<Float> callback) {
        if (DamageRuleRegistry.skipsApothicAttributes(source)) {
            callback.setReturnValue(damage * (1.0F - Mth.clamp(protection, 0.0F, 20.0F) / 25.0F));
        }
    }
}
