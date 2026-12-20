package com.merlinkitsune.astral_dice.compat.jei;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

public final class GuideRecipeBridge {
    private static volatile Predicate<ItemStack> opener;

    private GuideRecipeBridge() {}

    public static boolean show(ItemStack output) {
        var current = opener;
        return current != null && !output.isEmpty() && current.test(output);
    }

    // Only the JEI plugin loads this class. The reader also works without JEI.
    static final class Jei {
        static void install(IJeiRuntime runtime) {
            opener = output -> {
                var manager = runtime.getRecipeManager();
                var category = manager.getRecipeCategory(RecipeTypes.CRAFTING);
                if (category == null) return false;
                var focus = runtime.getJeiHelpers().getFocusFactory().createFocus(
                        RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, output);
                var recipes = manager.createRecipeLookup(RecipeTypes.CRAFTING)
                        .limitFocus(List.of(focus)).get().toList();
                if (recipes.isEmpty()) return false;
                runtime.getRecipesGui().showRecipes(category, recipes, List.of(focus));
                return true;
            };
        }

        static void clear() {
            opener = null;
        }
    }
}
