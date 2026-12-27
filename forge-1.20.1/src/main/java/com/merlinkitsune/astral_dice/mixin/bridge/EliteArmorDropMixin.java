package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.event.EliteArmorDrops;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Mob.class)
abstract class EliteArmorDropMixin {
    @Shadow protected abstract float getEquipmentDropChance(EquipmentSlot slot);

    @Redirect(method = "dropCustomDeathLoot(Lnet/minecraft/world/damagesource/DamageSource;IZ)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getEquipmentDropChance(Lnet/minecraft/world/entity/EquipmentSlot;)F"),
            require = 1, allow = 1)
    private float astralDice$armorDropChance(Mob mob, EquipmentSlot slot) {
        float chance = getEquipmentDropChance(slot);
        if (!(mob.getItemBySlot(slot).getItem() instanceof ArmorItem armor)
                || armor.getEquipmentSlot() != slot) return chance;
        return EliteArmorDrops.filterChance(mob, chance);
    }
}
