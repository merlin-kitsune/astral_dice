package com.merlinkitsune.astral_dice.combat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SpyglassItem;

import java.util.Set;

/** 骰战和反击共用的近战武器判定。 */
final class DiceCombatWeapons {

    // 锅也可能是工具或 BlockItem，先按注册名放行。
    private static final Set<String> SPECIAL_MELEE_WEAPONS = Set.of(
            "enigmaticlegacy:eldritch_pan",
            "enigmaticdelicacy:voracious_pan",
            "kaleidoscope_cookery:pot");

    private static final Set<String> UTILITY_TOOL_TAGS = Set.of(
            "c:tools/brush",
            "c:tools/fishing_rod",
            "c:tools/igniter",
            "c:tools/shear",
            "c:tools/wrench",
            "forge:tools/fishing_rods");

    private static final Set<String> FIREARM_ITEM_NAMESPACES = Set.of(
            "tacz", "bf", "irons_artifice", "immersiveengineering", "pneumaticcraft",
            "superbwarfare", "terra_guns");

    // 汇流来世本体也有近战武器，只排除对应的枪械。
    private static final Set<String> FIREARM_ITEM_IDS = Set.of(
            "confluence:star_cannon", "confluence:bee_gun", "confluence:space_gun");

    private DiceCombatWeapons() {
    }

    static boolean isMeleeWeapon(ItemStack stack, boolean isDiggerItem, TagKey<Item> toolTag) {
        var item = stack.getItem();
        boolean isTool = isDiggerItem || item instanceof BucketItem || item instanceof SpyglassItem || stack.is(toolTag);
        return isMeleeWeapon(stack, isTool);
    }

    static boolean isMeleeWeapon(ItemStack stack, boolean isDiggerItem) {
        if (stack.isEmpty()) return false;
        var item = stack.getItem();
        var id = BuiltInRegistries.ITEM.getKey(item);
        if (id != null && SPECIAL_MELEE_WEAPONS.contains(id.toString())) return true;
        if (isDiggerItem || stack.is(Items.SHIELD)
                || item instanceof ProjectileWeaponItem || item instanceof BlockItem) {
            return false;
        }
        if (stack.is(ItemTags.AXES) || stack.is(ItemTags.PICKAXES)
                || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)
                || item instanceof ShearsItem || item instanceof FishingRodItem
                || item instanceof FlintAndSteelItem || item instanceof BrushItem) {
            return false;
        }
        if (item.builtInRegistryHolder().tags().anyMatch(tag -> UTILITY_TOOL_TAGS.contains(tag.location().toString()))) {
            return false;
        }
        return id == null || !isFirearm(id.getNamespace(), id.toString());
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
