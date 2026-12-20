package com.merlinkitsune.astral_dice.loot;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.registries.DeferredRegister;

public record StarCoinDropCondition(float chance) implements LootItemCondition {
    private static final MapCodec<StarCoinDropCondition> CODEC =
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance")
                    .xmap(StarCoinDropCondition::new, StarCoinDropCondition::chance);

    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, AstralDiceMod.MODID);
    static {
        TYPES.register("star_coin_chance", () -> CODEC);
    }

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext context) {
        Entity actor = context.getOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER);
        if (actor == null) {
            actor = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        }
        return context.getRandom().nextFloat() < SignLevelSixUpgrade.starCoinDropChance(chance, actor);
    }
}
