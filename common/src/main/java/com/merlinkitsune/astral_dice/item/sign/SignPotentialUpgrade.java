package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Potential requires both an awakened stand and the holder's unlock for its item type. */
public final class SignPotentialUpgrade {
    public static final String CORE_ID = "astral_dice:magic_core";
    public static final int XP_COST = 30;
    public static final int STAR_COIN_COST = 60;
    public static final int CORE_COUNT = 1;
    public static final SignLevelUpgrade.Cost COST =
            new SignLevelUpgrade.Cost(XP_COST, STAR_COIN_COST, CORE_ID, CORE_COUNT);

    private SignPotentialUpgrade() {
    }

    /** Implemented by stand items that provide a potential ability. */
    public interface Awakenable {
        /** Localized effect descriptions in tooltip order, including previews before awakening. */
        default List<Component> potentialDescription(ItemStack stack) {
            return List.of();
        }
    }

    public static boolean hasPotential(ItemStack stack) {
        return stack != null && !stack.isEmpty() && isPotentialStand(stack.getItem());
    }

    private static boolean isPotentialStand(Item item) {
        if (item instanceof BaseSignItem && item instanceof Awakenable) {
            return true;
        }
        AddonSignSpec spec = AddonSignRegistry.findByItem(item);
        return spec != null && spec.awakenable();
    }

    public static List<Component> potentialDescription(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return List.of();
        }
        if (stack.getItem() instanceof BaseSignItem && stack.getItem() instanceof Awakenable potential) {
            List<Component> description = potential.potentialDescription(stack);
            return description == null ? List.of() : description;
        }
        AddonSignSpec spec = AddonSignRegistry.find(stack);
        if (spec != null && spec.awakenable()) {
            List<Component> description = spec.potentialDescriptions().apply(stack);
            return description == null ? List.of() : description;
        }
        return List.of();
    }

    private static boolean hasAnyAddonPotential() {
        for (AddonSignSpec spec : AddonSignRegistry.all()) {
            if (spec.awakenable()) {
                return true;
            }
        }
        return false;
    }

    public static MutableComponent magicCoreUseDescription() {
        return Component.translatable(RegisteredPotentials.AVAILABLE || hasAnyAddonPotential()
                ? "tooltip.astral_dice.magic_core" : "tooltip.astral_dice.magic_core_unavailable");
    }

    /** The tooltip and JEI first query this after item registration has completed. */
    private static final class RegisteredPotentials {
        private static final boolean AVAILABLE = findAny();

        private static boolean findAny() {
            for (Item item : BuiltInRegistries.ITEM) {
                if (isPotentialStand(item)) return true;
            }
            return false;
        }
    }

    public static boolean isAwakened(ItemStack stack) {
        return hasMaxLevelPotential(stack) && AstralDicePlatforms.get().signAwakened(stack);
    }

    public static boolean canAwaken(ItemStack stack) {
        return hasMaxLevelPotential(stack) && !AstralDicePlatforms.get().signAwakened(stack);
    }

    private static boolean hasMaxLevelPotential(ItemStack stack) {
        return hasPotential(stack) && SignLevelUpgrade.level(stack) == SignLevelUpgrade.MAX_LEVEL;
    }

    public static void awaken(ItemStack stack) {
        if (canAwaken(stack)) {
            AstralDicePlatforms.get().markSignAwakened(stack);
        }
    }

    /** Tests the potential of this stack for a particular holder on the server. */
    public static boolean isActive(Player player, ItemStack stack) {
        if (player == null || player.level().isClientSide() || !isAwakened(stack)) return false;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && AstralDicePlatforms.get().unlockedSignPotentials(player).contains(id.toString());
    }

    /** Records the item type after the anvil has paid for an awakening. */
    public static void recordActivation(Player player, ItemStack stack) {
        if (player.level().isClientSide() || !hasMaxLevelPotential(stack)) return;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null) return;
        String sign = id.toString();
        var platform = AstralDicePlatforms.get();
        List<String> current = platform.unlockedSignPotentials(player);
        if (current.contains(sign)) return;
        List<String> unlocked = new ArrayList<>(current);
        unlocked.add(sign);
        platform.setUnlockedSignPotentials(player, List.copyOf(unlocked));
    }
}
