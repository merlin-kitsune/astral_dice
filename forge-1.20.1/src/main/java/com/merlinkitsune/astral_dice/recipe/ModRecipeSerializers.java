package com.merlinkitsune.astral_dice.recipe;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, AstralDiceMod.MODID);

    public static final RegistryObject<RecipeSerializer<?>> DICE_UPGRADE =
            RECIPE_SERIALIZERS.register("dice_upgrade", () -> DiceUpgradeShapedRecipe.Serializer.INSTANCE);
}
