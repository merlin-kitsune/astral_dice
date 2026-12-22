package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.item.sign.SignLevelSixEnchantments;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
abstract class SignEnchantmentLevelMixin {
    @Inject(
            method = "getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I",
            at = @At("RETURN"), cancellable = true
    )
    private static void astralDice$applyWornSignLevel(
            Holder<Enchantment> enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> result
    ) {
        int level = 0;
        if (enchantment.is(Enchantments.LOOTING)) {
            level = SignLevelSixUpgrade.lootingLevel(entity);
        } else if (enchantment.is(Enchantments.FIRE_PROTECTION)) {
            level = SignLevelSixUpgrade.fireProtectionLevel(entity);
        } else if (enchantment.is(Enchantments.RESPIRATION)) {
            level = SignLevelSixUpgrade.respirationLevel(entity);
        }
        if (level > result.getReturnValueI()) {
            result.setReturnValue(level);
        }
    }

    @Inject(method = "getDamageProtection", at = @At("RETURN"), cancellable = true)
    private static void astralDice$addSignFireProtection(
            ServerLevel level, LivingEntity victim, DamageSource source, CallbackInfoReturnable<Float> result
    ) {
        float original = result.getReturnValueF();
        float protection = SignLevelSixEnchantments.addFireProtection(level, victim, source, original);
        if (protection != original) {
            result.setReturnValue(protection);
        }
    }

    // The second equipment visit applies attacker-side effects to the victim's equipment drop.
    // NeoForge 21.1.x introduced a 5-parameter EquipmentSlot overload (with the 4-parameter method delegating to it);
    // listing both exact descriptors with require = 1 / allow = 1 ensures Mixin evaluates both selectors (rather than
    // stopping at the first overload under Quantifier.SINGLE) and redirects the attacker visit across all [21.1, 21.2).
    @Redirect(
            method = {
                    "processEquipmentDropChance(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;FLnet/minecraft/world/entity/EquipmentSlot;)F",
                    "processEquipmentDropChance(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;F)F"
            },
            at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;runIterationOnEquipment(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V"),
            require = 1,
            allow = 1
    )
    private static void astralDice$applySignLootingToEquipmentDrop(
            LivingEntity attacker, EnchantmentHelper.EnchantmentInSlotVisitor visitor
    ) {
        int signLevel = SignLevelSixUpgrade.lootingLevel(attacker);
        if (signLevel == 0) {
            EnchantmentHelper.runIterationOnEquipment(attacker, visitor);
            return;
        }

        boolean[] hasLooting = {false};
        EnchantmentHelper.runIterationOnEquipment(attacker, (enchantment, level, item) -> {
            if (enchantment.is(Enchantments.LOOTING)) {
                hasLooting[0] = true;
                visitor.accept(enchantment, Math.max(signLevel, level), item);
            } else {
                visitor.accept(enchantment, level, item);
            }
        });
        if (!hasLooting[0]) {
            attacker.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.LOOTING)
                    .ifPresent(looting -> visitor.accept(looting, signLevel,
                            new EnchantedItemInUse(attacker.getMainHandItem(), EquipmentSlot.MAINHAND, attacker)));
        }
    }
}
