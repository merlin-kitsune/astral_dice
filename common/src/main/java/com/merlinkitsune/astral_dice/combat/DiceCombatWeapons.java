package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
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

    static boolean isMeleeWeapon(ItemStack stack, boolean isDiggerItem) {
        if (stack == null || stack.isEmpty()) return false;
        boolean extra = stack.is(ModTags.Items.DICE_COMBAT_EXTRA_WEAPONS);
        if (!extra && !stack.is(ModTags.Items.DICE_COMBAT_WEAPONS)) return false;

        var item = stack.getItem();
        var id = BuiltInRegistries.ITEM.getKey(item);
        if (id == null || AstralDiceMod.MODID.equals(id.getNamespace()) || isFirearm(id.getNamespace(), id.toString())) {
            return false;
        }
        // 补充名单允许明确指定的锅类武器兼具工具或方块属性。
        if (extra) return true;
        // c:tools/melee_weapon 同时收录了斧，普通工具仍按工具处理。
        return !(isDiggerItem || stack.is(ModTags.Items.DICE_COMBAT_TOOLS)
                || stack.is(ItemTags.AXES) || stack.is(ItemTags.PICKAXES)
                || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)
                || stack.is(Items.SHIELD) || item instanceof ProjectileWeaponItem
                || item instanceof BlockItem || item instanceof BucketItem || item instanceof SpyglassItem
                || item instanceof ShearsItem || item instanceof FishingRodItem
                || item instanceof FlintAndSteelItem || item instanceof BrushItem);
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
