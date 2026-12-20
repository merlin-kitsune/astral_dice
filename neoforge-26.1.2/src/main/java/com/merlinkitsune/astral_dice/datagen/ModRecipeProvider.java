package com.merlinkitsune.astral_dice.datagen;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;

public class ModRecipeProvider extends RecipeProvider {
    // 通用标签 c:bricks(砖块,对怪板砖配方使用)
    private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> BRICKS_TAG =
            net.minecraft.tags.ItemTags.create(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "bricks"));

    protected ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TOOLS, ModItems.DICE.get())
                .pattern("RRR")
                .pattern("RQR")
                .pattern("RRR")
                .define('R', Items.REDSTONE)
                .define('Q', Items.QUARTZ_BLOCK)
                .unlockedBy("has_quartz_block", has(Items.QUARTZ_BLOCK))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.BLANK_SIGN.get())
                .pattern("SSS")
                .pattern("SCS")
                .pattern("SSS")
                .define('S', ModItems.STAR_COIN.get())
                .define('C', Items.CLAY_BALL)
                .unlockedBy("has_star_coin", has(ModItems.STAR_COIN.get()))
                .save(output);

        // === 立牌(均含空白立牌;配方难度按角色强度分级,强力立牌加入骰子/稀有材料) ===
        // T1 弱:史莱姆立牌(史莱姆球×4 + 星币×3 + 黄金骰子×1,有序,空白立牌置中,黄金骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.LULU_SIGN.get())
                .pattern("SZS")
                .pattern("ZCZ")
                .pattern("SDS")
                .define('S', Items.SLIME_BALL)
                .define('Z', ModItems.STAR_COIN.get())
                .define('C', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.GOLDEN_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T1-2 中:经商立牌(3 绿宝石 + 4 星币 + 1 骰子,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.PARUNAN_SIGN.get())
                .pattern("SES")
                .pattern("ECE")
                .pattern("SDS")
                .define('S', ModItems.STAR_COIN.get())
                .define('E', Items.EMERALD)
                .define('C', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T2 中:扫地机立牌(4 甘蔗 + 3 铁锭 + 1 骰子,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.JASMINE_SIGN.get())
                .pattern("SIS")
                .pattern("IEI")
                .pattern("SDS")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('I', Items.IRON_INGOT)
                .define('S', Items.SUGAR_CANE)
                .define('D', ModItems.DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T2 中:看板娘立牌(3 白色染料 + 2 蓝色染料 + 骰子×1 + 星币×2,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.MIMI_SIGN.get())
                .pattern("WWW")
                .pattern("SES")
                .pattern("BDB")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('W', Items.WHITE_DYE)
                .define('B', Items.BLUE_DYE)
                .define('S', ModItems.STAR_COIN.get())
                .define('D', ModItems.DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T2 中:忍者立牌(黄金骰子 + 羽毛×2 + 紫水晶碎片×1 + 黑色染料×2 + 发射器×2,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.KOMACHI_SIGN.get())
                .pattern("FIF")
                .pattern("BEB")
                .pattern("LDL")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('F', Items.FEATHER)
                .define('I', Items.AMETHYST_SHARD)
                .define('B', Items.BLACK_DYE)
                .define('L', Items.DISPENSER)
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T2 中:大侦探立牌(黄金骰子 + 红石粉×3 + 金锭×2 + 星币×2,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.FANNY_SIGN.get())
                .pattern("RRR")
                .pattern("GEG")
                .pattern("BTB")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('R', Items.REDSTONE)
                .define('B', ModItems.STAR_COIN.get())
                .define('G', Items.GOLD_INGOT)
                .define('T', ModItems.GOLDEN_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T3 强:调查员立牌(钻石骰子 + 书与笔×2 + 钟 + 星币×2 + 黄金星盘×2,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.RIN_SIGN.get())
                .pattern("SCS")
                .pattern("BEB")
                .pattern("PDP")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('C', Items.CLOCK)
                .define('S', ModItems.STAR_COIN.get())
                .define('B', Items.WRITABLE_BOOK)
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 占星师立牌（史诗）
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.HAIQING_SIGN.get())
                .pattern("GCG")
                .pattern("LEL")
                .pattern("PDP")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('C', Items.SPYGLASS)
                .define('L', Items.PRISMARINE_CRYSTALS)
                .define('G', Items.GOLD_INGOT)
                .define('P', ModItems.STAR_PLATE.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.PAPARA_SIGN.get())
                .pattern("PRP")
                .pattern("BEB")
                .pattern("KDK")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('R', Items.REDSTONE_BLOCK)
                .define('P', ModItems.STAR_PLATE.get())
                .define('B', Items.BLACK_DYE)
                .define('K', Items.BONE_BLOCK)
                .define('D', ModItems.GOLDEN_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T3 强:上班族立牌(黄金骰子 + 黑色染色玻璃×2 + 黄色染料×1 + 陶瓦×4,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.PADMAN_SIGN.get())
                .pattern("WYW")
                .pattern("TET")
                .pattern("TDT")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('W', Items.BLACK_STAINED_GLASS)
                .define('Y', Items.YELLOW_DYE)
                .define('T', Items.TERRACOTTA)
                .define('D', ModItems.GOLDEN_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T3 强:护法立牌(钻石骰子 + 铁剑×2 + 红色染料×2 + 青色染料×2 + 星盘×1,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.MISAKI_SIGN.get())
                .pattern("RPR")
                .pattern("IEI")
                .pattern("CDC")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('R', Items.RED_DYE)
                .define('P', ModItems.STAR_PLATE.get())
                .define('I', Items.IRON_SWORD)
                .define('C', Items.CYAN_DYE)
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // T4 极强:秘密侦探立牌(下界合金骰子 + 标记涂料×2 + 末地水晶 + 黄金星盘×2 + 金苹果×2,有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.BONNIE_SIGN.get())
                .pattern("PCP")
                .pattern("TET")
                .pattern("ADA")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('C', Items.END_CRYSTAL)
                .define('T', ModItems.MARK_PAINT.get())
                .define('A', Items.GOLDEN_APPLE)
                .define('D', ModItems.NETHERITE_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 袋装星币:9 枚星币打包成 1 袋
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.STAR_COIN_BAG.get())
                .pattern("CCC")
                .pattern("CCC")
                .pattern("CCC")
                .define('C', ModItems.STAR_COIN.get())
                .unlockedBy("has_star_coin", has(ModItems.STAR_COIN.get()))
                .save(output);

        // 袋装星币:1 袋拆解回 9 枚星币
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, ModItems.STAR_COIN.get(), 9)
                .requires(ModItems.STAR_COIN_BAG.get())
                .unlockedBy("has_star_coin_bag", has(ModItems.STAR_COIN_BAG.get()))
                .save(output, net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "star_coin_from_bag")));

        // 《恋的规则书》:1 本书 + 1 星币,产出 patchouli:guide_book(手写配方见
        // src/main/resources/data/astral_dice/recipe/astral_guide.json,因 Patchouli 书籍物品
        // 在数据生成阶段尚未注册,无法在此动态引用)

        // === 骰子升级 ===
        // 注:黄金骰子/钻石骰子/下界合金骰子使用自定义配方类型 astral_dice:dice_upgrade
        //     (升级时继承骰子 WeaponEnhancement 配置),配方定义在
        //     src/main/resources/data/astral_dice/recipe/(golden_dice.json / diamond_dice.json / netherite_dice.json),此处不生成。

        // 大当家立牌:空白立牌 + 黄金骰子 + 红石块×4 + 金块×1 + 星盘×2(有序,空白立牌置中,骰子置中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.FEN_SIGN.get())
                .pattern("RPR")
                .pattern("RER")
                .pattern("GDG")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('R', Items.REDSTONE_BLOCK)
                .define('P', Items.GOLD_BLOCK)
                .define('G', ModItems.STAR_PLATE.get())
                .define('D', ModItems.GOLDEN_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.NANCY_LU_SIGN.get())
                .pattern("YFY")
                .pattern("BLB")
                .pattern("PZP")
                .define('L', ModItems.BLANK_SIGN.get())
                .define('Y', Items.CYAN_CONCRETE)
                .define('F', Items.PINK_CONCRETE)
                .define('B', Items.BLACK_CONCRETE)
                .define('P', ModItems.STAR_PLATE.get())
                .define('Z', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.MOSES_SIGN.get())
                .pattern("GPG")
                .pattern("TCT")
                .pattern("AZA")
                .define('G', Items.CROSSBOW)
                .define('P', ModItems.STAR_PLATE.get())
                .define('A', ModItems.GOLDEN_STAR_PLATE.get())
                .define('Z', ModItems.DIAMOND_DICE.get())
                .define('C', ModItems.BLANK_SIGN.get())
                .define('T', Items.REDSTONE_BLOCK)
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 肉弹战车立牌(Pandaman):WHW/HCH/BDB(W=白色混凝土,H=黑色混凝土,C=空白立牌,B=星币,D=骰子)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.PANDAMAN_SIGN.get())
                .pattern("WHW")
                .pattern("HCH")
                .pattern("BDB")
                .define('W', Items.WHITE_CONCRETE)
                .define('H', Items.BLACK_CONCRETE)
                .define('C', ModItems.BLANK_SIGN.get())
                .define('B', ModItems.STAR_COIN.get())
                .define('D', ModItems.DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.REN_SIGN.get())
                .pattern("PSP")
                .pattern("PEP")
                .pattern("ADA")
                .define('P', Items.PAPER)
                .define('S', ModItems.STAR_COIN.get())
                .define('E', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .define('A', ModItems.GOLDEN_STAR_PLATE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // === 合成材料(1.2.0) ===
        // 再生试剂:红石粉 + 粘液球 + 金西瓜片 + 蜂蜜瓶(无序)
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, ModItems.REGENERATION_REAGENT.get())
                .requires(Items.REDSTONE)
                .requires(Items.SLIME_BALL)
                .requires(Items.GLISTERING_MELON_SLICE)
                .requires(Items.HONEY_BOTTLE)
                .unlockedBy("has_glistering_melon_slice", has(Items.GLISTERING_MELON_SLICE))
                .save(output);

        // 导电线材:DLD/DLD/RRR(D=钻石,L=线,R=红石粉)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.CONDUCTIVE_WIRE.get())
                .pattern("DLD")
                .pattern("DLD")
                .pattern("RRR")
                .define('D', Items.DIAMOND)
                .define('L', Items.STRING)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_diamond", has(Items.DIAMOND))
                .save(output);

        // 星币尘:星币 + 下界石英 + 荧石粉(无序)
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, ModItems.STAR_COIN_DUST.get())
                .requires(ModItems.STAR_COIN.get())
                .requires(Items.QUARTZ)
                .requires(Items.GLOWSTONE_DUST)
                .unlockedBy("has_star_coin", has(ModItems.STAR_COIN.get()))
                .save(output);

        // 标记涂料:空/Y/空, I/R/I, C/G/C(Y=岩浆膏,I=铁锭,R=红石粉,C=铜锭,G=金锭)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.MARK_PAINT.get())
                .pattern(" Y ")
                .pattern("IRI")
                .pattern("CGC")
                .define('Y', Items.MAGMA_CREAM)
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .define('C', Items.COPPER_INGOT)
                .define('G', Items.GOLD_INGOT)
                .unlockedBy("has_magma_cream", has(Items.MAGMA_CREAM))
                .save(output);

        // ===== 第 4 代新增配方=====
        // ⚠️ 与 `ModItemModelProvider` 同源问题：26.1.2 迁移时整体漏抄了 1.21.1 provider 的
        //    这一段（1.21.1 见 ModRecipeProvider 第 303-330 / 1325-1420 行）⇒ 8 个物品
        //    **合成不出来**（配方书里也看不到）。两个 provider 都是逐条硬编码，新增内容
        //    必须**两边同步**。



        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.ZHAO_SIGN.get())
                .pattern("GCG")
                .pattern("RER")
                .pattern("PZP")
                .define('G', Items.GOLD_INGOT)
                .define('C', Items.COMPASS)
                .define('E', ModItems.BLANK_SIGN.get())
                .define('R', Items.REDSTONE_BLOCK)
                .define('Z', ModItems.DIAMOND_DICE.get())
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 教主使用荧石和普通星盘，主材料为钻石骰子。
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.TERU_SIGN.get())
                .pattern("GCG")
                .pattern("LEL")
                .pattern("PZP")
                .define('G', Items.GOLD_INGOT)
                .define('C', Items.COMPASS)
                .define('E', ModItems.BLANK_SIGN.get())
                .define('L', Items.GLOWSTONE)
                .define('Z', ModItems.DIAMOND_DICE.get())
                .define('P', ModItems.STAR_PLATE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);
        // 绿洲女王立牌（史诗）
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.NARDIS_SIGN.get())
                .pattern("CYC")
                .pattern("TET")
                .pattern("PDP")
                .define('C', Items.CACTUS)
                .define('Y', Items.YELLOW_DYE)
                .define('T', Items.TERRACOTTA)
                .define('E', ModItems.BLANK_SIGN.get())
                .define('P', ModItems.STAR_PLATE.get())
                .define('D', ModItems.GOLDEN_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);
        // 蛟龙立牌(mamushi,传奇):SPS/SES/GDG(S=海晶灯,P=金块,E=空白立牌,G=黄金星盘×2,
        // D=钻石骰子)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.MAMUSHI_SIGN.get())
                .pattern("SPS")
                .pattern("SES")
                .pattern("GDG")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('S', Items.SEA_LANTERN)
                .define('P', Items.GOLD_BLOCK)
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);
        // 金鲤立牌(souri,传奇):B/Y/B + Z/C/Z + P/D/P（B=星币尘、Y=热带鱼、Z=钟、C=空白立牌、
        // P=黄金星盘、D=钻石骰子）—— 与 1.21.1 参考实现同网格同材料。
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.SOURI_SIGN.get())
                .pattern("BYB")
                .pattern("ZCZ")
                .pattern("PDP")
                .define('B', ModItems.STAR_COIN_DUST.get())
                .define('Y', Items.TROPICAL_FISH)
                .define('Z', Items.CLOCK)
                .define('C', ModItems.BLANK_SIGN.get())
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.Z3000_SIGN.get())
                .pattern("RHR")
                .pattern("ISI")
                .pattern("TDT")
                .define('H', Items.HOPPER)
                .define('R', Items.REDSTONE)
                .define('I', Items.IRON_INGOT)
                .define('S', ModItems.BLANK_SIGN.get())
                .define('T', Items.IRON_NUGGET)
                .define('D', ModItems.DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.INKSHADOW_SIGN.get())
                .pattern("XBX")
                .pattern("KCK")
                .pattern("XDX")
                .define('B', Items.ENDER_PEARL)
                .define('X', ModItems.STAR_COIN.get())
                .define('K', Items.YELLOW_DYE)
                .define('C', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.AL_SIGN.get())
                .pattern("BKB")
                .pattern("ICI")
                .pattern("XDX")
                .define('B', Items.BLACK_DYE)
                .define('X', ModItems.STAR_COIN_DUST.get())
                .define('K', Items.GOLD_BLOCK)
                .define('C', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .define('I', Items.GOLD_INGOT)
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 调酒师立牌(jill,奇特):紫晶骰子 + 黄金星盘×2（PVP/GEG/WDW）
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.JILL_SIGN.get())
                .pattern("PVP")
                .pattern("GEG")
                .pattern("WDW")
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('V', net.minecraft.world.item.Items.GLASS_BOTTLE)
                .define('G', net.minecraft.world.item.Items.SUGAR)
                .define('W', net.minecraft.world.item.Items.WHEAT)
                .define('E', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);
        // 多萝西立牌(dorothy,奇特):紫晶骰子 + 黄金星盘×2（PHP/LEL/TDT）
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.DOROTHY_SIGN.get())
                .pattern("PHP")
                .pattern("LEL")
                .pattern("TDT")
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('H', net.minecraft.world.item.Items.HONEY_BOTTLE)
                .define('L', com.merlinkitsune.astral_dice.item.ModItems.REGENERATION_REAGENT.get())
                .define('T', net.minecraft.world.item.Items.BREAD)
                .define('E', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);
        // 修女立牌（史诗）
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.ALANA_SIGN.get())
                .pattern("SBS")
                .pattern("CEC")
                .pattern("PDP")
                .define('S', net.minecraft.world.item.Items.STONE_BRICKS)
                .define('B', net.minecraft.world.item.Items.BOOK)
                .define('C', net.minecraft.world.item.Items.QUARTZ)
                .define('P', ModItems.STAR_PLATE.get())
                .define('E', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.SHERRY_SIGN.get())
                .pattern("PBP")
                .pattern("AEA")
                .pattern("IDI")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('B', Items.BOOK)
                .define('A', Items.ANVIL)
                .define('I', Items.BLUE_DYE)
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 人偶师立牌(hanna):紫晶骰子 + 黄金星盘×2 档。GQG/LEL/TDT
        // (G=黄金星盘×2、Q=白色羊毛、L=皮革、E=空白立牌、T=木棍、D=紫晶骰子;空白立牌置中、骰子固定中下)
        // 本配方六个填料的格位与全部其它立牌均不复用,材料多重集亦不同 ⇒ 网格全局唯一
        // (守门:scripts/verify/verify_crafting_recipe_uniqueness.py)。
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.HANNA_SIGN.get())
                .pattern("GQG")
                .pattern("LEL")
                .pattern("TDT")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('Q', Items.WHITE_WOOL)
                .define('L', Items.LEATHER)
                .define('T', Items.STICK)
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.EMA_SIGN.get())
                .pattern("LGL")
                .pattern("YSY")
                .pattern("GDG")
                .define('L', Items.AZURE_BLUET)
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('Y', Items.CHERRY_SAPLING)
                .define('S', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.HIRO_SIGN.get())
                .pattern("YGY")
                .pattern("HSH")
                .pattern("GDG")
                .define('H', Items.CRYING_OBSIDIAN)
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('Y', Items.POPPY)
                .define('S', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.CLAUDE_SIGN.get())
                .pattern("OBF")
                .pattern("BSB")
                .pattern("GDG")
                .define('B', Items.BOOK)
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('O', Items.ORANGE_DYE)
                .define('F', Items.OXEYE_DAISY)
                .define('S', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.GPT_SIGN.get())
                .pattern("HLH")
                .pattern("MSM")
                .pattern("PDP")
                .define('H', Items.SHIELD)
                .define('L', ModItems.MARK_PAINT.get())
                .define('M', Items.PHANTOM_MEMBRANE)
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('S', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.GEMINI_SIGN.get())
                .pattern("APA")
                .pattern("ISI")
                .pattern("PDP")
                .define('A', Items.AMETHYST_SHARD)
                .define('I', Items.IRON_SWORD)
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('S', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.DEEPSEEK_SIGN.get())
                .pattern("RPR")
                .pattern("BSB")
                .pattern("PDP")
                .define('R', Items.TROPICAL_FISH)
                .define('P', ModItems.GOLDEN_STAR_PLATE.get())
                .define('B', Items.LAPIS_BLOCK)
                .define('S', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.LUKA_SIGN.get())
                .pattern("PPP")
                .pattern("ISI")
                .pattern("WDW")
                .define('I', Items.IRON_INGOT)
                .define('P', ModItems.STAR_PLATE.get())
                .define('W', Items.BLACK_WOOL)
                .define('S', ModItems.BLANK_SIGN.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.MEGAS_SIGN.get())
                .pattern("SFS")
                .pattern("XLX")
                .pattern("GDG")
                .define('L', ModItems.BLANK_SIGN.get())
                .define('S', Items.GOLD_INGOT)
                .define('F', Items.DISPENSER)
                .define('X', Items.NETHERITE_INGOT)
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 超天酱立牌(kangel,奇特):GNG/WEW/ADA
        // (G=黄金星盘×2、N=音符盒、W=白色羊毛×2、A=红石灯×2、E=空白立牌、D=紫晶骰子;
        //  空白立牌置中、骰子固定中下)
        // 与 sherry(PBP/AEA/IDI)、hanna(GQG/LEL/TDT)同档(黄金星盘 + 紫晶骰子),填充材料互不相同 ⇒
        // 网格与材料多重集全局唯一(守门:scripts/verify/verify_crafting_recipe_uniqueness.py)。
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.KANGEL_SIGN.get())
                .pattern("GNG")
                .pattern("WEW")
                .pattern("ADA")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('N', Items.NOTE_BLOCK)
                .define('W', Items.WHITE_WOOL)
                .define('A', Items.REDSTONE_LAMP)
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.SYKES_SIGN.get())
                .pattern("MYM")
                .pattern("OCO")
                .pattern("GDG")
                .define('M', Items.ENDER_EYE)
                .define('Y', Items.SCULK_CATALYST)
                .define('C', ModItems.BLANK_SIGN.get())
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('D', ModItems.DIAMOND_DICE.get())
                .define('O', Items.OBSIDIAN)
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);

        // 地雷女立牌(ame,奇特):GKG/WEW/CDC
        // (G=黄金星盘×2、K=黑色羊毛、W=蜘蛛网×2、C=墨囊×2、E=空白立牌、D=紫晶骰子;
        //  空白立牌置中、骰子固定中下)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.AME_SIGN.get())
                .pattern("GKG")
                .pattern("WEW")
                .pattern("CDC")
                .define('E', ModItems.BLANK_SIGN.get())
                .define('G', ModItems.GOLDEN_STAR_PLATE.get())
                .define('K', Items.BLACK_WOOL)
                .define('W', Items.COBWEB)
                .define('C', Items.INK_SAC)
                .define('D', ModItems.AMETHYST_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);
        // 怪力乱神立牌(lingling,史诗):PDP/DRD/PTP(用户指定;2026-11-22 中心改为空白立牌)
        // (P=星盘、D=导电线材、R=空白立牌、T=钻石骰子)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.LINGLING_SIGN.get())
                .pattern("PDP")
                .pattern("DRD")
                .pattern("PTP")
                .define('P', ModItems.STAR_PLATE.get())
                .define('D', ModItems.CONDUCTIVE_WIRE.get())
                .define('R', ModItems.BLANK_SIGN.get())
                .define('T', ModItems.DIAMOND_DICE.get())
                .unlockedBy("has_blank_sign", has(ModItems.BLANK_SIGN.get()))
                .save(output);
        // 符卡-福 / 符卡-祸:**无配方**(专属牌,仅由风水师立牌的被动「福祸相倚」与主动「白泽赐福」
        // 及「心意相连」发放,与活体书页/命运的指引等专属牌同一口径:不进随机池、不进合成表)。
    }

    /**
     * 26.1.2 的数据生成运行器：{@code RecipeProvider.Runner} 在本版本是**抽象类**，
     * 必须由模组实现 {@code createRecipeProvider} 与 {@code getName}；旧版直接把
     * {@code RecipeProvider} 交给 {@code addProvider(PackOutput, CompletableFuture)} 的写法已不存在。
     */
    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, java.util.concurrent.CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Astral Dice Recipes";
        }
    }
}
