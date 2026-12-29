package com.merlinkitsune.astral_dice.compat.jei;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.block.ModBlocks;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.starengine.api.astral.anvil.AnvilJeiEntry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * JEI 自定义类别「星愿铁砧」（astral_dice:astral_anvil）。
 *
 * <p>展示三类星愿铁砧规则：
 * <ol>
 *   <li>13 种骰子 × 0/1/2 星的升星规则（{@link DiceStarUpgrade}）；</li>
 *   <li>全部立牌（{@link BaseSignItem}）的 LV0→LV6 升级规则（{@link SignLevelUpgrade}）；</li>
 *   <li>开放潜能（{@link SignPotentialUpgrade.Awakenable}）立牌在 LV6 时的潜能激发规则。</li>
 * </ol>
 */
public final class AstralAnvilJeiCategory implements IRecipeCategory<AstralAnvilJeiCategory.Recipe> {

    public static final RecipeType<Recipe> RECIPE_TYPE =
            RecipeType.create(AstralDiceMod.MODID, "astral_anvil", Recipe.class);

    private static final String KEY_TITLE = "jei.astral_dice.astral_anvil";
    private static final String KEY_STAR_COST = "jei.astral_dice.astral_anvil.star_cost";
    private static final String KEY_SIGN_LEVEL_COST = "jei.astral_dice.astral_anvil.sign_level_cost";
    private static final String KEY_XP_COST = "jei.astral_dice.astral_anvil.xp_cost";
    private static final String KEY_XP_LEVELS = "gui.astral_dice.astral_anvil.xp_levels";
    private static final String KEY_POTENTIAL = "jei.astral_dice.astral_anvil.potential";
    private static final String KEY_POTENTIAL_COST = "jei.astral_dice.astral_anvil.potential_cost";

    private static final int WIDTH = 176;
    private static final int HEIGHT = 64;
    private static final int SLOT_Y = 8;
    private static final int ANVIL_X = 16;
    private static final int INPUT_X = 40;
    private static final int MAT1_X = 62;
    private static final int MAT2_X = 82;
    private static final int ARROW_X = 106;
    private static final int ARROW_Y = 9;
    private static final int OUT_X = 140;
    private static final int TEXT_X = 6;
    private static final int TEXT_Y = 32;
    private static final int TEXT_MAX_WIDTH = WIDTH - 2 * TEXT_X;
    private static final int TEXT_COLOR = 0xFF404040;

    private static final List<Item> DICE_ITEMS = List.of(
            ModItems.DICE.get(),
            ModItems.GOLDEN_DICE.get(),
            ModItems.DIAMOND_DICE.get(),
            ModItems.NETHERITE_DICE.get(),
            ModItems.EMERALD_DICE.get(),
            ModItems.GLASS_DICE.get(),
            ModItems.NETHERRACK_DICE.get(),
            ModItems.OBSIDIAN_DICE.get(),
            ModItems.WEIRD_DICE.get(),
            ModItems.AMETHYST_DICE.get(),
            ModItems.CRIMSON_DICE.get(),
            ModItems.ENDER_DICE.get(),
            ModItems.NETHER_STAR_DICE.get());

    private final IDrawable icon;
    private final IDrawable arrow;

    public AstralAnvilJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.ASTRAL_ANVIL.get()));
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public RecipeType<Recipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(KEY_TITLE);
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
    public ResourceLocation getRegistryName(Recipe recipe) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(recipe.item());
        String path = key == null ? "unknown" : key.getPath();
        return switch (recipe.kind()) {
            case DICE_STAR -> ResourceLocation.fromNamespaceAndPath(
                    AstralDiceMod.MODID, "astral_anvil/" + path + "_" + recipe.level());
            case SIGN_UPGRADE -> ResourceLocation.fromNamespaceAndPath(
                    AstralDiceMod.MODID, "astral_anvil/sign/" + path + "_" + recipe.level());
            case SIGN_POTENTIAL -> ResourceLocation.fromNamespaceAndPath(
                    AstralDiceMod.MODID, "astral_anvil/potential/" + path);
            case ADDON -> ResourceLocation.fromNamespaceAndPath(
                    AstralDiceMod.MODID, "astral_anvil/addon/"
                    + (key == null ? "unknown" : key.getNamespace()) + "_" + path + "_" + recipe.level());
        };
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CATALYST, ANVIL_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(ModBlocks.ASTRAL_ANVIL.get()));
        switch (recipe.kind()) {
            case DICE_STAR -> {
                builder.addInputSlot(INPUT_X, SLOT_Y)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(recipe.item()));
                builder.addInputSlot(MAT1_X, SLOT_Y)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(ModItems.STAR_COIN.get(), recipe.coinCost()));
                builder.addOutputSlot(OUT_X, SLOT_Y)
                        .setOutputSlotBackground()
                        .addItemStack(new ItemStack(recipe.item()));
            }
            case SIGN_UPGRADE -> {
                SignLevelUpgrade.Cost cost = SignLevelUpgrade.nextCost(recipe.level());
                ItemStack input = signAtLevel(recipe.item(), recipe.level());
                ItemStack output = AstralDicePlatforms.get() != null
                        ? SignLevelUpgrade.resultFor(input, recipe.level())
                        : new ItemStack(recipe.item());
                builder.addInputSlot(INPUT_X, SLOT_Y)
                        .setStandardSlotBackground()
                        .addItemStack(input);
                if (cost != null) {
                    builder.addInputSlot(MAT1_X, SLOT_Y)
                            .setStandardSlotBackground()
                            .addItemStack(new ItemStack(ModItems.STAR_COIN.get(), cost.starCoins()));
                    builder.addInputSlot(MAT2_X, SLOT_Y)
                            .setStandardSlotBackground()
                            .addItemStack(new ItemStack(catalystItem(cost.catalystId()), cost.catalystCount()));
                }
                builder.addOutputSlot(OUT_X, SLOT_Y)
                        .setOutputSlotBackground()
                        .addItemStack(output);
            }
            case SIGN_POTENTIAL -> {
                ItemStack input = signAtLevel(recipe.item(), SignLevelUpgrade.MAX_LEVEL);
                ItemStack output = input.copy();
                if (AstralDicePlatforms.get() != null) {
                    SignPotentialUpgrade.awaken(output);
                }
                builder.addInputSlot(INPUT_X, SLOT_Y)
                        .setStandardSlotBackground()
                        .addItemStack(input);
                builder.addInputSlot(MAT1_X, SLOT_Y)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(ModItems.STAR_COIN.get(), SignPotentialUpgrade.STAR_COIN_COST));
                builder.addInputSlot(MAT2_X, SLOT_Y)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(ModItems.MAGIC_CORE.get(), SignPotentialUpgrade.CORE_COUNT));
                builder.addOutputSlot(OUT_X, SLOT_Y)
                        .setOutputSlotBackground()
                        .addItemStack(output);
            }
            case ADDON -> {
                AnvilJeiEntry entry = recipe.addon();
                if (entry != null) {
                    if (!entry.input().isEmpty()) {
                        builder.addInputSlot(INPUT_X, SLOT_Y)
                                .setStandardSlotBackground()
                                .addItemStack(entry.input());
                    }
                    if (!entry.firstMaterial().isEmpty()) {
                        builder.addInputSlot(MAT1_X, SLOT_Y)
                                .setStandardSlotBackground()
                                .addItemStack(entry.firstMaterial());
                    }
                    if (!entry.secondMaterial().isEmpty()) {
                        builder.addInputSlot(MAT2_X, SLOT_Y)
                                .setStandardSlotBackground()
                                .addItemStack(entry.secondMaterial());
                    }
                    if (!entry.output().isEmpty()) {
                        builder.addOutputSlot(OUT_X, SLOT_Y)
                                .setOutputSlotBackground()
                                .addItemStack(entry.output());
                    }
                }
            }
        }
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
            double mouseX, double mouseY) {
        this.arrow.draw(guiGraphics, ARROW_X, ARROW_Y);
        Font font = Minecraft.getInstance().font;
        Component line1;
        Component line2;
        switch (recipe.kind()) {
            case DICE_STAR -> {
                line1 = Component.translatable(KEY_STAR_COST,
                        recipe.level(), recipe.level() + 1, recipe.coinCost());
                line2 = Component.translatable(KEY_XP_COST,
                        Component.translatable(KEY_XP_LEVELS, recipe.xpCost()));
            }
            case SIGN_UPGRADE -> {
                line1 = Component.translatable(KEY_SIGN_LEVEL_COST,
                        recipe.level(), recipe.level() + 1, recipe.coinCost());
                line2 = Component.translatable(KEY_XP_COST,
                        Component.translatable(KEY_XP_LEVELS, recipe.xpCost()));
            }
            case SIGN_POTENTIAL -> {
                line1 = Component.translatable(KEY_POTENTIAL);
                line2 = Component.translatable(KEY_POTENTIAL_COST,
                        recipe.coinCost(), Component.translatable(KEY_XP_LEVELS, recipe.xpCost()));
            }
            case ADDON -> {
                AnvilJeiEntry entry = recipe.addon();
                if (entry == null) {
                    return;
                }
                line1 = entry.descriptionKey() != null ? Component.translatable(entry.descriptionKey()) : null;
                line2 = entry.xpCost() > 0
                        ? Component.translatable(KEY_XP_COST, Component.translatable(KEY_XP_LEVELS, entry.xpCost()))
                        : null;
                if (line1 == null && line2 == null) {
                    return;
                }
                if (line1 == null) {
                    drawWrapped(guiGraphics, font, line2, TEXT_X, TEXT_Y);
                    return;
                }
                if (line2 == null) {
                    drawWrapped(guiGraphics, font, line1, TEXT_X, TEXT_Y);
                    return;
                }
            }
            default -> {
                return;
            }
        }
        int y = drawWrapped(guiGraphics, font, line1, TEXT_X, TEXT_Y);
        drawWrapped(guiGraphics, font, line2, TEXT_X, y + 2);
    }

    private static int drawWrapped(GuiGraphics guiGraphics, Font font, Component text, int x, int y) {
        List<FormattedCharSequence> lines = font.split(text, TEXT_MAX_WIDTH);
        int step = font.lineHeight + 1;
        for (FormattedCharSequence line : lines) {
            if (y + font.lineHeight > HEIGHT) {
                break;
            }
            guiGraphics.drawString(font, line, x, y, TEXT_COLOR, false);
            y += step;
        }
        return y;
    }

    private static ItemStack signAtLevel(Item item, int level) {
        ItemStack stack = new ItemStack(item);
        if (level <= 0 || AstralDicePlatforms.get() == null) {
            return stack;
        }
        for (int current = 0; current < level; current++) {
            SignLevelUpgrade.applyLevel(stack, SignLevelUpgrade.resultFor(stack, current));
        }
        return stack;
    }

    private static Item catalystItem(String id) {
        return switch (id) {
            case "astral_dice:star_plate" -> ModItems.STAR_PLATE.get();
            case "astral_dice:golden_star_plate" -> ModItems.GOLDEN_STAR_PLATE.get();
            case "minecraft:nether_star" -> Items.NETHER_STAR;
            case SignPotentialUpgrade.CORE_ID -> ModItems.MAGIC_CORE.get();
            default -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElse(Items.AIR);
        };
    }

    /** 全部展示记录：骰子升星 + 全部立牌 LV0→LV6 升级 + 开放潜能立牌 LV6 激发。 */
    public static List<Recipe> recipes() {
        List<Recipe> list = new ArrayList<>();
        for (Item dice : DICE_ITEMS) {
            for (int star = 0; star < 3; star++) {
                list.add(new Recipe(Kind.DICE_STAR, dice, star));
            }
        }
        List<Item> signs = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof BaseSignItem) {
                signs.add(item);
            }
        }
        signs.sort(Comparator.comparing(item -> {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            return key == null ? "" : key.getPath();
        }));
        for (Item sign : signs) {
            for (int level = 0; level < SignLevelUpgrade.MAX_LEVEL; level++) {
                list.add(new Recipe(Kind.SIGN_UPGRADE, sign, level));
            }
        }
        for (Item sign : signs) {
            if (sign instanceof SignPotentialUpgrade.Awakenable) {
                list.add(new Recipe(Kind.SIGN_POTENTIAL, sign, SignLevelUpgrade.MAX_LEVEL));
            }
        }
        List<AnvilJeiEntry> addonEntries = AstralAnvilJeiBridge.addonEntries();
        for (int i = 0; i < addonEntries.size(); i++) {
            AnvilJeiEntry entry = addonEntries.get(i);
            if (!entry.input().isEmpty() || !entry.output().isEmpty()) {
                Item iconItem = !entry.input().isEmpty() ? entry.input().getItem() : entry.output().getItem();
                list.add(new Recipe(Kind.ADDON, iconItem, i, entry));
            }
        }
        return List.copyOf(list);
    }

    /** 全部展示记录，但把命中的那条排到首位；找不到时按原顺序。 */
    public static List<Recipe> recipesStartingWith(Recipe first) {
        List<Recipe> list = new ArrayList<>(recipes());
        if (first != null) {
            if (first.kind() == Kind.ADDON) {
                list.removeIf(r -> r.kind() == Kind.ADDON && r.level() == first.level() && r.item() == first.item());
            } else {
                list.remove(first);
            }
            list.add(0, first);
        }
        return List.copyOf(list);
    }

    /** 按输入骰子或立牌找完全匹配的记录；不可升级返回 null。 */
    public static Recipe find(ItemStack input) {
        if (DiceStarUpgrade.isDice(input)) {
            int star = DiceStarUpgrade.starLevel(input);
            if (star >= 0 && star < 3) {
                return new Recipe(Kind.DICE_STAR, input.getItem(), star);
            }
            return null;
        }
        if (SignPotentialUpgrade.canAwaken(input)) {
            return new Recipe(Kind.SIGN_POTENTIAL, input.getItem(), SignLevelUpgrade.MAX_LEVEL);
        }
        if (SignLevelUpgrade.isSign(input)) {
            int level = SignLevelUpgrade.level(input);
            if (level >= 0 && level < SignLevelUpgrade.MAX_LEVEL) {
                return new Recipe(Kind.SIGN_UPGRADE, input.getItem(), level);
            }
        }
        if (input != null && !input.isEmpty()) {
            List<AnvilJeiEntry> addonEntries = AstralAnvilJeiBridge.addonEntries();
            for (int i = 0; i < addonEntries.size(); i++) {
                AnvilJeiEntry entry = addonEntries.get(i);
                if (!entry.input().isEmpty() && entry.input().is(input.getItem())) {
                    return new Recipe(Kind.ADDON, entry.input().getItem(), i, entry);
                }
            }
        }
        return null;
    }

    public enum Kind {
        DICE_STAR,
        SIGN_UPGRADE,
        SIGN_POTENTIAL,
        ADDON
    }

    /** 一条展示记录：类型 + 物品 + 起始星阶/等级（潜能激发固定为 MAX_LEVEL；附属记录存放索引与快照）。 */
    public record Recipe(Kind kind, Item item, int level, AnvilJeiEntry addon) {
        public Recipe(Kind kind, Item item, int level) {
            this(kind, item, level, null);
        }

        public int coinCost() {
            return switch (this.kind) {
                case DICE_STAR -> DiceStarUpgrade.starCoinCost(this.level);
                case SIGN_UPGRADE -> {
                    SignLevelUpgrade.Cost cost = SignLevelUpgrade.nextCost(this.level);
                    yield cost == null ? 0 : cost.starCoins();
                }
                case SIGN_POTENTIAL -> SignPotentialUpgrade.STAR_COIN_COST;
                case ADDON -> this.addon == null ? 0 : this.addon.starCoinCost();
            };
        }

        public int xpCost() {
            return switch (this.kind) {
                case DICE_STAR -> DiceStarUpgrade.xpCost();
                case SIGN_UPGRADE -> {
                    SignLevelUpgrade.Cost cost = SignLevelUpgrade.nextCost(this.level);
                    yield cost == null ? 0 : cost.experienceLevels();
                }
                case SIGN_POTENTIAL -> SignPotentialUpgrade.XP_COST;
                case ADDON -> this.addon == null ? 0 : this.addon.xpCost();
            };
        }
    }
}
