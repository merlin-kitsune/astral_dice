package com.merlinkitsune.astral_dice.recipe;

import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.neoforged.neoforge.common.CommonHooks;

/** 骰子合成按配方输入、产物的实际品阶决定是否清星。 */
public class DiceUpgradeShapedRecipe extends ShapedRecipe {
    private final ItemStack output;

    public DiceUpgradeShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
        this.output = result;
    }

    public ItemStack output() {
        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.DICE_UPGRADE.get();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack resultStack = super.assemble(input, registries);
        ItemStack source = DiceStarUpgrade.inputs(input.size(), input::getItem, resultStack).source();
        return source.isEmpty() ? resultStack : DiceStarUpgrade.craft(source, resultStack);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var base = super.getRemainingItems(input);
        var player = CommonHooks.getCraftingPlayer();
        if (player != null && player.level().isClientSide()) return base;
        return DiceStarUpgrade.remainders(DiceStarUpgrade.inputs(input.size(), input::getItem, output()), base);
    }

    public static class Serializer implements RecipeSerializer<DiceUpgradeShapedRecipe> {
        public static final Serializer INSTANCE = new Serializer();

        public static final MapCodec<DiceUpgradeShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
                        CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapedRecipe::category),
                        ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
                        ItemStack.STRICT_CODEC.fieldOf("result").forGetter(DiceUpgradeShapedRecipe::output),
                        Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ShapedRecipe::showNotification)
                ).apply(instance, DiceUpgradeShapedRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, DiceUpgradeShapedRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork, Serializer::fromNetwork);

        @Override
        public MapCodec<DiceUpgradeShapedRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DiceUpgradeShapedRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static DiceUpgradeShapedRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            boolean showNotification = buffer.readBoolean();
            return new DiceUpgradeShapedRecipe(group, category, pattern, result, showNotification);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, DiceUpgradeShapedRecipe recipe) {
            buffer.writeUtf(recipe.getGroup());
            buffer.writeEnum(recipe.category());
            ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.pattern);
            ItemStack.STREAM_CODEC.encode(buffer, recipe.output());
            buffer.writeBoolean(recipe.showNotification());
        }
    }
}
