package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * 本模组的数据标签常量。
 *
 * <p>每个常量都与 {@code data/astral_dice/tags/item/<路径>.json} 一一对应；命名空间必须是本模组 id，
 * 否则读到的是另一个（空的）标签。
 */
public final class ModTags {

    private ModTags() {
    }

    /** 物品标签（对应 data/astral_dice/tags/item/）。 */
    public static final class Items {
        public static final TagKey<Item> DICE_COMBAT_TOOLS =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_combat_tools"));
        public static final TagKey<Item> DICE_COMBAT_WEAPONS =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_combat_weapons"));
        public static final TagKey<Item> DICE_COMBAT_OTHER_WEAPONS =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_combat_other_weapons"));
        public static final TagKey<Item> DICE_COMBAT_SWORDS_AND_AXES =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_combat_swords_and_axes"));
        public static final TagKey<Item> DICE_COMBAT_EXTRA_WEAPONS =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_combat_extra_weapons"));

        private Items() {
        }

        /**
         * 专属牌（7 张，见 data/astral_dice/tags/item/is_exclusive.json）。
         *
         * <p>商店货架与村民交易一律不得出现专属牌 —— 判据见
         * {@link com.merlinkitsune.astral_dice.shop.CardTradeFilter#isSellable(net.minecraft.world.item.ItemStack)}。
         */
        public static final TagKey<Item> IS_EXCLUSIVE =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "is_exclusive"));

        /** 高阶筹码的研究标签。 */
        public static final TagKey<Item> EXCLUSIVE_CHIPS =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "exclusive_chips"));

        /** 星光筹码。 */
        public static final TagKey<Item> SCHOOL_STARLIGHT =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "school_starlight"));

        /** 治愈筹码。 */
        public static final TagKey<Item> SCHOOL_HEALING =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "school_healing"));

        /** 标记筹码。 */
        public static final TagKey<Item> SCHOOL_MARK =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "school_mark"));

        /** 充能筹码。 */
        public static final TagKey<Item> SCHOOL_CHARGE =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "school_charge"));

        /** 工作台升阶按输入和产物的品阶标签比较，T0 至 T4 对应普通至下界之星。 */
        public static final TagKey<Item> DICE_T0 =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_t0"));

        /** 骰子分级标签 T1（黄金 / 玻璃 / 下界岩）。 */
        public static final TagKey<Item> DICE_T1 =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_t1"));

        /** 骰子分级标签 T2（钻石 / 绿宝石 / 黑曜石 / 诡异 / 紫晶）。 */
        public static final TagKey<Item> DICE_T2 =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_t2"));

        /** 骰子分级标签 T3（下界合金 / 绯红 / 末影）。 */
        public static final TagKey<Item> DICE_T3 =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_t3"));

        /** 骰子分级标签 T4（下界之星）。 */
        public static final TagKey<Item> DICE_T4 =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_t4"));

        /**
         * 星愿铁砧材料槽可接受的物品（对应 data/astral_dice/tags/item/astral_anvil_materials.json）。
         *
         * <p>⚠️ 目前只作为数据标签常量存在：JSON 由资源批次落地，本批不新建 / 不改任何 tag JSON。
         */
        public static final TagKey<Item> ASTRAL_ANVIL_MATERIALS =
                ItemTags.create(ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "astral_anvil_materials"));
    }
}
