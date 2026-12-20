package com.merlinkitsune.astral_dice.compat.jei;

import net.minecraft.network.chat.Component;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import com.merlinkitsune.astral_dice.event.NetherrackDiceHandler;
import com.merlinkitsune.astral_dice.item.MagicCoreRewards;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.block.ModBlocks;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 星愿铁砧的 JEI 插件：注册「星愿铁砧」升星类别，并把界面箭头的点击转成该类别里的精确配方页。
 *
 * <p>本类只由 JEI 发现/实例化；未安装 JEI 时不会被加载。配方跳转本身通过
 * {@link AstralAnvilJeiBridge} 暴露给屏幕，屏幕不直接依赖 JEI 类型。
 */
@JeiPlugin
public final class AstralAnvilJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "astral_anvil");

    private AstralAnvilJeiCategory category;

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        this.category = new AstralAnvilJeiCategory(registration.getJeiHelpers().getGuiHelper());
        registration.addRecipeCategories(this.category);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(AstralAnvilJeiCategory.RECIPE_TYPE, AstralAnvilJeiCategory.recipes());
        registration.addItemStackInfo(new ItemStack(ModItems.MAGIC_CORE.get()),
                Component.translatable("jei.astral_dice.magic_core.obtain",
                        MagicCoreRewards.WITHER_COUNT, MagicCoreRewards.DRAGON_COUNT),
                SignPotentialUpgrade.magicCoreUseDescription());
        registration.addItemStackInfo(new ItemStack(ModItems.GOLDEN_STAR_PLATE.get()),
                Component.translatable("jei.astral_dice.golden_star_plate.chests"),
                Component.translatable("jei.astral_dice.golden_star_plate.mobs",
                        DiceKillLootHandler.GOLDEN_STAR_PLATE_ELITE_DROP_PERCENT),
                Component.translatable("jei.astral_dice.golden_star_plate.vault"));
        registration.addItemStackInfo(new ItemStack(ModItems.STAR_COIN.get()),
                Component.translatable("jei.astral_dice.star_coin.chests"),
                Component.translatable("jei.astral_dice.star_coin.mobs"),
                Component.translatable("jei.astral_dice.star_coin.other",
                        Math.round(NetherrackDiceHandler.STAR_COIN_CHANCE * 100)));
        registration.addItemStackInfo(new ItemStack(ModItems.STAR_PLATE.get()),
                Component.translatable("jei.astral_dice.star_plate.chests"),
                Component.translatable("jei.astral_dice.star_plate.mobs"),
                Component.translatable("jei.astral_dice.star_plate.bosses"),
                Component.translatable("jei.astral_dice.star_plate.other",
                        Math.round(NetherrackDiceHandler.STAR_PLATE_CHANCE * 100)));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.ASTRAL_ANVIL.get()),
                AstralAnvilJeiCategory.RECIPE_TYPE);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        GuideRecipeBridge.Jei.install(runtime);
        AstralAnvilJeiBridge.setRecipeOpener(stack -> {
            AstralAnvilJeiCategory.Recipe recipe = AstralAnvilJeiCategory.find(stack);
            if (this.category == null) {
                return;
            }
            runtime.getRecipesGui().showRecipes(this.category, AstralAnvilJeiCategory.recipesStartingWith(recipe), List.of());
        });
    }

    @Override
    public void onRuntimeUnavailable() {
        GuideRecipeBridge.Jei.clear();
        AstralAnvilJeiBridge.setRecipeOpener(null);
    }
}
