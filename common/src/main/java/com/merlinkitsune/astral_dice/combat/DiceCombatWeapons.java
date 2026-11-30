package com.merlinkitsune.astral_dice.combat;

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
import java.util.function.Predicate;

final class DiceCombatWeapons {
    private DiceCombatWeapons() {
    }

    static boolean isMeleeWeapon(ItemStack held, Set<String> extraIncludes, Predicate<ItemStack> isFirearm) {
        if (held.isEmpty()) return false;

        var item = held.getItem();
        var id = BuiltInRegistries.ITEM.getKey(item);
        // Keep the pan eligible even when it is placeable or tagged as a tool.
        if (id != null && extraIncludes.contains(id.toString())) return true;

        if (held.is(Items.SHIELD) || item instanceof BlockItem || item instanceof ProjectileWeaponItem) return false;
        if (item instanceof BucketItem || item instanceof FishingRodItem || item instanceof ShearsItem
                || item instanceof FlintAndSteelItem || item instanceof BrushItem || item instanceof SpyglassItem) return false;
        // A multi-tool in a non-axe mining category is still a tool.
        if (held.is(ItemTags.PICKAXES) || held.is(ItemTags.SHOVELS) || held.is(ItemTags.HOES)) return false;
        // The conventional mining-tools tag can also contain regular axes.
        if (!held.is(ItemTags.AXES) && held.is(ModTags.Items.DICE_COMBAT_TOOLS)) return false;

        return !isFirearm.test(held);
    }
}
