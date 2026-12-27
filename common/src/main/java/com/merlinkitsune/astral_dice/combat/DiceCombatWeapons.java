package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SpyglassItem;

import java.util.Set;
import java.util.function.Predicate;

/** 玩家与注册参战生物主动发起骰战时的主手武器判定。 */
final class DiceCombatWeapons {

    private static final Set<String> FIREARM_ITEM_NAMESPACES = Set.of(
            "tacz", "bf", "irons_artifice", "immersiveengineering", "pneumaticcraft",
            "superbwarfare", "terra_guns");

    // 汇流来世本体也有近战武器，只排除对应的枪械。
    private static final Set<String> FIREARM_ITEM_IDS = Set.of(
            "confluence:star_cannon", "confluence:bee_gun", "confluence:space_gun");

    private DiceCombatWeapons() {
    }

    static boolean isMeleeWeapon(ItemStack stack, boolean isDiggerItem, Predicate<ItemStack> hasMeleeToolAction) {
        if (stack == null || stack.isEmpty()) return false;
        var item = stack.getItem();
        var id = BuiltInRegistries.ITEM.getKey(item);
        if (id == null || AstralDiceMod.MODID.equals(id.getNamespace()) || isFirearm(id.getNamespace(), id.toString())) {
            return false;
        }

        // 明确指定的特殊武器可以兼具方块或工具属性。
        if (stack.is(ModTags.Items.DICE_COMBAT_EXTRA_WEAPONS)) return true;
        if (stack.is(Items.SHIELD) || item instanceof ProjectileWeaponItem
                || item instanceof BlockItem || item instanceof BucketItem || item instanceof SpyglassItem
                || item instanceof ShearsItem || item instanceof FishingRodItem
                || item instanceof FlintAndSteelItem || item instanceof BrushItem) {
            return false;
        }

        // 部分模组将整套工具（包括镐和扳手）都加入通用近战标签。发生冲突时须有独立的武器或复合工具证据。
        if (item instanceof AxeItem) return true;
        if (!isDiggerItem && stack.is(ModTags.Items.DICE_COMBAT_WEAPONS)
                && !stack.is(ModTags.Items.DICE_COMBAT_TOOLS)) return true;
        if (stack.is(ItemTags.AXES) && stack.is(ItemTags.PICKAXES) && stack.is(ItemTags.SHOVELS)) return true;
        return hasMeleeToolAction.test(stack);
    }

    /** 只对已经通过近战白名单的主手分类。复合斧在三个平台采用同一档。 */
    static MeleeCombatRules.WeaponPenalty penalty(net.minecraft.world.entity.LivingEntity holder) {
        if (!DiceCombatEvents.isMeleeWeaponAttack(holder)) return MeleeCombatRules.WeaponPenalty.NONE;
        ItemStack stack = holder.getMainHandItem();
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if ("minecraft".equals(id.getNamespace())) {
            switch (id.getPath()) {
                case "wooden_sword", "stone_sword", "copper_sword", "iron_sword", "golden_sword",
                     "wooden_axe", "stone_axe", "copper_axe", "iron_axe", "golden_axe",
                     "wooden_spear", "stone_spear", "copper_spear", "iron_spear", "golden_spear":
                    return MeleeCombatRules.WeaponPenalty.LOW_TIER;
                case "trident", "mace", "diamond_spear", "netherite_spear":
                    return MeleeCombatRules.WeaponPenalty.OTHER;
            }
        }
        // 森罗物语会把农夫乐事的刀具也加入 swords。具体武器类型优先于兼容标签。
        if (stack.is(ModTags.Items.DICE_COMBAT_OTHER_WEAPONS)) return MeleeCombatRules.WeaponPenalty.OTHER;
        return stack.getItem() instanceof AxeItem || stack.is(ModTags.Items.DICE_COMBAT_SWORDS_AND_AXES)
                ? MeleeCombatRules.WeaponPenalty.SWORD_OR_AXE : MeleeCombatRules.WeaponPenalty.OTHER;
    }

    static boolean isFirearmItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && isFirearm(id.getNamespace(), id.toString());
    }

    private static boolean isFirearm(String namespace, String id) {
        return FIREARM_ITEM_NAMESPACES.contains(namespace) || FIREARM_ITEM_IDS.contains(id);
    }
}
