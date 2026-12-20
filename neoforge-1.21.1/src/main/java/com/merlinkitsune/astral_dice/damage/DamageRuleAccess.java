package com.merlinkitsune.astral_dice.damage;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

final class DamageRuleAccess {
    private static final TagKey<DamageType> MELEE =
            TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("astral_dice", "melee"));

    private DamageRuleAccess() {
    }

    static String sourceId(DamageSource source) {
        return source == null ? null : source.typeHolder().unwrapKey().map(key -> key.location().toString()).orElse(null);
    }

    static String entityTypeId(LivingEntity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    static boolean isTaggedMelee(DamageSource source) {
        return source.is(MELEE);
    }
}
