package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.item.sign.SignLevelSixEnchantments;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
abstract class SignFireProtectionMixin {
    @Redirect(
            method = "getDamageAfterMagicAbsorb",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Ljava/lang/Iterable;Lnet/minecraft/world/damagesource/DamageSource;)I")
    )
    private int astralDice$addSignFireProtection(Iterable<ItemStack> armor, DamageSource source) {
        return EnchantmentHelper.getDamageProtection(armor, source)
                + SignLevelSixEnchantments.extraFireProtection((LivingEntity) (Object) this, source);
    }
}
