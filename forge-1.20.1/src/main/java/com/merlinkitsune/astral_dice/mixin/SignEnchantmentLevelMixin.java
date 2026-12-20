package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
abstract class SignEnchantmentLevelMixin {
    @Inject(
            method = "getEnchantmentLevel(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/entity/LivingEntity;)I",
            at = @At("RETURN"), cancellable = true
    )
    private static void astralDice$applyWornSignLevel(
            Enchantment enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> result
    ) {
        int level = 0;
        if (enchantment == Enchantments.MOB_LOOTING) {
            level = SignLevelSixUpgrade.lootingLevel(entity);
        } else if (enchantment == Enchantments.FIRE_PROTECTION) {
            level = SignLevelSixUpgrade.fireProtectionLevel(entity);
        } else if (enchantment == Enchantments.RESPIRATION) {
            level = SignLevelSixUpgrade.respirationLevel(entity);
        }
        if (level > result.getReturnValueI()) {
            result.setReturnValue(level);
        }
    }
}
