package com.merlinkitsune.astral_dice.compat.jei;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.block.ModBlocks;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.research.ResearchTopic;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Shows one chip from the shop catalog, shared pricing rules, and required terminal research / flash drive. */
public class ChipShopCategory implements IRecipeCategory<ChipShopRecipe> {

    public static final RecipeType<ChipShopRecipe> RECIPE_TYPE =
            RecipeType.create(AstralDiceMod.MODID, "chip_shop", ChipShopRecipe.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 138;
    private static final int SHOP_X = 31;
    private static final int COIN_X = 58;
    private static final int ARROW_X = 82;
    private static final int ARROW_Y = 8;
    private static final int CHIP_X = 111;
    private static final int SLOT_Y = 7;
    private static final int PRICE_Y = 30;
    private static final int DIVIDER_Y = 52;
    private static final int TERM_X = 58;
    private static final int FLASH_X = 84;
    private static final int RESEARCH_SLOT_Y = 61;
    private static final int RESEARCH_TEXT_Y = 84;
    private static final int TEXT_PADDING = 6;
    private static final int RESEARCH_TEXT_WIDTH = WIDTH - 2 * TEXT_PADDING;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int HEADER_COLOR = 0xFF1F5A7A;
    private static final int DIVIDER_COLOR = 0x33000000;

    private final IDrawable icon;
    private final IDrawable arrow;

    public ChipShopCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.CHIP_SHOP.get()));
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public RecipeType<ChipShopRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.astral_dice.chip_shop");
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public Identifier getRegistryName(ChipShopRecipe recipe) {
        Identifier key = BuiltInRegistries.ITEM.getKey(recipe.chip());
        return Identifier.fromNamespaceAndPath(AstralDiceMod.MODID,
                "chip_shop/" + (key == null ? "unknown" : key.getPath()));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ChipShopRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, SHOP_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(ModBlocks.CHIP_SHOP.get()));
        builder.addInputSlot(COIN_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(ModItems.STAR_COIN.get()));
        builder.addOutputSlot(CHIP_X, SLOT_Y)
                .setOutputSlotBackground()
                .addItemStack(new ItemStack(recipe.chip()));

        ResearchTopic topic = ChipShopJeiRecipes.topicFor(recipe.chip());
        if (topic != null) {
            builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, TERM_X, RESEARCH_SLOT_Y)
                    .setStandardSlotBackground()
                    .addItemStack(new ItemStack(ModItems.PARTY_TERMINAL.get()));
            builder.addInputSlot(FLASH_X, RESEARCH_SLOT_Y)
                    .setStandardSlotBackground()
                    .addItemStack(new ItemStack(topic.flash.get()));
        }
    }

    @Override
    public void draw(ChipShopRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics,
            double mouseX, double mouseY) {
        this.arrow.draw(guiGraphics, ARROW_X, ARROW_Y);
        Font font = Minecraft.getInstance().font;
        Component price = Component.translatable("jei.astral_dice.chip_shop.price",
                ChipShopCatalog.PRICE_INITIAL, ChipShopCatalog.PRICE_STEP, ChipShopCatalog.PRICE_MAX);
        int y = PRICE_Y;
        for (FormattedCharSequence line : font.split(price, WIDTH - 2 * TEXT_PADDING)) {
            if (y + font.lineHeight > DIVIDER_Y - 1) break;
            int x = (WIDTH - font.width(line)) / 2;
            guiGraphics.text(font, line, x, y, TEXT_COLOR, false);
            y += font.lineHeight + 1;
        }

        guiGraphics.fill(6, DIVIDER_Y, WIDTH - 6, DIVIDER_Y + 1, DIVIDER_COLOR);

        ResearchTopic topic = ChipShopJeiRecipes.topicFor(recipe.chip());
        if (topic == null) {
            Component generic = Component.translatable("jei.astral_dice.chip_shop.generic");
            drawCenteredWrapped(guiGraphics, font, generic, RESEARCH_TEXT_Y + 4, RESEARCH_TEXT_WIDTH, TEXT_COLOR);
            return;
        }

        Component header = Component.translatable("jei.astral_dice.chip_shop.research_header",
                Component.translatable("terminal.astral_dice.study",
                        Component.translatable("terminal.astral_dice." + topic.id() + ".school")),
                Component.translatable("terminal.astral_dice." + topic.id() + ".title"));
        Component method = Component.translatable("jei.astral_dice.chip_shop.research_method",
                topic.jobs(), ChipShopJeiRecipes.taskKinds(topic));
        int ry = drawCenteredWrapped(guiGraphics, font, header, RESEARCH_TEXT_Y, RESEARCH_TEXT_WIDTH, HEADER_COLOR);
        drawCenteredWrapped(guiGraphics, font, method, ry + 2, RESEARCH_TEXT_WIDTH, TEXT_COLOR);
    }

    private static int drawCenteredWrapped(GuiGraphicsExtractor guiGraphics, Font font, Component text,
            int y, int maxWidth, int color) {
        int step = font.lineHeight + 1;
        for (FormattedCharSequence line : font.split(text, maxWidth)) {
            if (y + font.lineHeight > HEIGHT) break;
            int x = (WIDTH - font.width(line)) / 2;
            guiGraphics.text(font, line, x, y, color, false);
            y += step;
        }
        return y;
    }
}
