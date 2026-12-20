package com.merlinkitsune.astral_dice.item.sign;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.apache.commons.lang3.mutable.MutableFloat;

public final class SignLevelSixEnchantments {
    private static final String FIRE_DURATION = "sign_level_fire_protection";
    private static final String RESPIRATION = "sign_level_respiration";

    private SignLevelSixEnchantments() {
    }

    public static float addFireProtection(ServerLevel level, LivingEntity victim, DamageSource source, float protection) {
        if (!source.is(DamageTypeTags.IS_FIRE)) return protection;
        int rank = SignLevelSixUpgrade.fireProtectionLevel(victim);
        if (rank == 0) return protection;
        Enchantment fireProtection = fireProtection(level);
        if (fireProtection == null) return protection;

        MutableFloat result = new MutableFloat(protection);
        fireProtection.modifyDamageProtection(level, rank, ItemStack.EMPTY, victim, source, result);
        return result.floatValue();
    }

    static void refreshFireDuration(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        int rank = SignLevelSixUpgrade.fireProtectionLevel(player);
        if (rank > 0) {
            Enchantment fireProtection = fireProtection(level);
            if (fireProtection != null) {
                for (var attribute : fireProtection.getEffects(EnchantmentEffectComponents.ATTRIBUTES)) {
                    if (attribute.attribute().equals(Attributes.BURNING_TIME)) {
                        SignAttributeUtil.apply(player, Attributes.BURNING_TIME, FIRE_DURATION,
                                attribute.amount().calculate(rank), attribute.operation());
                        return;
                    }
                }
            }
        }
        SignAttributeUtil.remove(player, Attributes.BURNING_TIME, FIRE_DURATION);
    }

    // Breathing uses OXYGEN_BONUS directly. Read actual gear separately from the sign-aware level query.
    static void refreshRespiration(Player player, ItemStack sign) {
        if (!(player.level() instanceof ServerLevel level)) return;
        int rank = SignLevelSixUpgrade.respirationLevelForSign(sign);
        if (rank > 0) {
            var respiration = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                    .get(Enchantments.RESPIRATION).orElse(null);
            if (respiration != null) {
                int worn = 0;
                for (ItemStack item : respiration.value().getSlotItems(player).values()) {
                    worn = Math.max(worn, EnchantmentHelper.getItemEnchantmentLevel(respiration, item));
                }
                if (worn < rank) {
                    for (var attribute : respiration.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES)) {
                        if (attribute.attribute().equals(Attributes.OXYGEN_BONUS)) {
                            double fromGear = worn > 0 ? attribute.amount().calculate(worn) : 0;
                            SignAttributeUtil.apply(player, Attributes.OXYGEN_BONUS, RESPIRATION,
                                    attribute.amount().calculate(rank) - fromGear, attribute.operation());
                            return;
                        }
                    }
                }
            }
        }
        SignAttributeUtil.remove(player, Attributes.OXYGEN_BONUS, RESPIRATION);
    }

    private static Enchantment fireProtection(ServerLevel level) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.FIRE_PROTECTION)
                .map(Holder::value).orElse(null);
    }
}
