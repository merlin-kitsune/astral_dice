package com.merlinkitsune.astral_dice.mixin.bridge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.merlinkitsune.astral_dice.event.EliteArmorDrops;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.DropChances;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
abstract class EliteArmorDropMixin {
    @WrapOperation(method = "dropCustomDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/DropChances;byEquipment(Lnet/minecraft/world/entity/EquipmentSlot;)F"),
            require = 1, allow = 1)
    private float astralDice$armorDropChance(DropChances drops, EquipmentSlot slot, Operation<Float> original) {
        float chance = original.call(drops, slot);
        Mob mob = (Mob) (Object) this;
        var tag = switch (slot) {
            case HEAD -> ItemTags.HEAD_ARMOR;
            case CHEST -> ItemTags.CHEST_ARMOR;
            case LEGS -> ItemTags.LEG_ARMOR;
            case FEET -> ItemTags.FOOT_ARMOR;
            default -> null;
        };
        if (tag == null || !mob.getItemBySlot(slot).is(tag)) return chance;
        return EliteArmorDrops.filterChance(mob, chance);
    }
}
