package com.merlinkitsune.astral_dice.mixin.bridge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.merlinkitsune.astral_dice.event.EliteArmorDrops;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
abstract class EliteArmorDropMixin {
    @WrapOperation(method = "dropCustomDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getEquipmentDropChance(Lnet/minecraft/world/entity/EquipmentSlot;)F"),
            require = 1, allow = 1)
    private float astralDice$armorDropChance(Mob mob, EquipmentSlot slot, Operation<Float> original) {
        float chance = original.call(mob, slot);
        if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR
                || !(mob.getItemBySlot(slot).getItem() instanceof ArmorItem armor)
                || armor.getEquipmentSlot() != slot) return chance;
        return EliteArmorDrops.filterChance(mob, chance);
    }
}
