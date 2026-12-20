package com.merlinkitsune.astral_dice.loot;

import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import java.util.function.Supplier;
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

    public static final DeferredRegister<LootItemConditionType> TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, AstralDiceMod.MODID);
    private static final Supplier<LootItemConditionType> TYPE =
            TYPES.register("star_coin_chance", () -> new LootItemConditionType(CODEC));

    @Override
    public LootItemConditionType getType() {
        return TYPE.get();
    }

    @Override
    public boolean test(LootContext context) {
        Entity actor = context.getParamOrNull(LootContextParams.LAST_DAMAGE_PLAYER);
        if (actor == null) {
            actor = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        }
        return context.getRandom().nextFloat() < SignLevelSixUpgrade.starCoinDropChance(chance, actor);
    }
}
