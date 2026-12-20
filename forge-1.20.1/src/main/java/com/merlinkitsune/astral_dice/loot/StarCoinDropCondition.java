package com.merlinkitsune.astral_dice.loot;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.registries.DeferredRegister;

public record StarCoinDropCondition(float chance) implements LootItemCondition {
    public static final DeferredRegister<LootItemConditionType> TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, AstralDiceMod.MODID);
    private static final Supplier<LootItemConditionType> TYPE =
            TYPES.register("star_coin_chance", () -> new LootItemConditionType(new ChanceSerializer()));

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

    private static final class ChanceSerializer implements Serializer<StarCoinDropCondition> {
        @Override
        public void serialize(JsonObject json, StarCoinDropCondition condition,
                              com.google.gson.JsonSerializationContext context) {
            json.addProperty("chance", condition.chance());
        }

        @Override
        public StarCoinDropCondition deserialize(JsonObject json, com.google.gson.JsonDeserializationContext context) {
            float chance = GsonHelper.getAsFloat(json, "chance");
            if (!(chance >= 0.0F && chance <= 1.0F)) {
                throw new JsonSyntaxException("Star coin drop chance must be between 0 and 1");
            }
            return new StarCoinDropCondition(chance);
        }
    }
}
