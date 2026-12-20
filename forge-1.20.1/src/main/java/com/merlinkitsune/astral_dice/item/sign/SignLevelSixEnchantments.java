package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantments;

public final class SignLevelSixEnchantments {
    private SignLevelSixEnchantments() {
    }

    public static int extraFireProtection(LivingEntity victim, DamageSource source) {
        if (!source.is(DamageTypeTags.IS_FIRE)) return 0;
        int level = SignLevelSixUpgrade.fireProtectionLevel(victim);
        return level == 0 ? 0 : Enchantments.FIRE_PROTECTION.getDamageProtection(level, source);
    }
}
