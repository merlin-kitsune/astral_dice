package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.item.CardReturnHelper;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.astral_dice.recipe.DiceUpgradeShapedRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 骰子升阶合成结算 LV6 立牌的额外刷新，并在实验模式下退回母体骰子上的卡牌。
 *
 * <p>退卡仅在服务端开启实验开关，且产物为 0★ 空卡骰子时执行。装牌费用不退。
 * <p>铁砧升星始终只 +1，不经过本处理器。
 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class DiceUpgradeCraftHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(DiceUpgradeCraftHandler.class);

    private DiceUpgradeCraftHandler() {
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        grantRefreshForDiceUpgrade(player, event.getInventory());
        if (!DiceStarUpgrade.experimentalEnabled()) {
            return;
        }
        ItemStack crafted = event.getCrafting();
        if (!DiceStarUpgrade.isDice(crafted)) {
            return;
        }
        WeaponEnhancement result = crafted.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY);
        if (result.starLevel() != 0 || !result.appliedStones().isEmpty()) {
            return;
        }
        Container matrix = event.getInventory();
        if (matrix == null) {
            return;
        }
        for (int i = 0; i < matrix.getContainerSize(); i++) {
            ItemStack source = matrix.getItem(i);
            if (!DiceStarUpgrade.isDice(source)) {
                continue;
            }
            WeaponEnhancement sourceEnhancement = source.getOrDefault(
                    ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY);
            if (sourceEnhancement.appliedStones().isEmpty()) {
                continue;
            }
            int returned = CardReturnHelper.returnCards(player, sourceEnhancement.appliedStones());
            LOGGER.info("[astral_dice] CRAFT_STAR_RESET_CARDS_RETURNED player={} source={} star={}->0 cards={}",
                    player.getName().getString(), source.getItem(), sourceEnhancement.starLevel(), returned);
            return;
        }
    }

    private static void grantRefreshForDiceUpgrade(Player player, Container ingredients) {
        var menu = player.containerMenu;
        if (!(menu instanceof CraftingMenu) && !(menu instanceof InventoryMenu)) return;
        if (!(menu.getSlot(0).container instanceof ResultContainer result)) return;
        // The result stack may already be empty on shift-click. The result container still holds the chosen recipe.
        var recipe = result.getRecipeUsed();
        if (recipe == null || !(recipe.value() instanceof DiceUpgradeShapedRecipe upgrade)
                || !DiceStarUpgrade.isDice(upgrade.output())) return;
        if (ingredients == null || !ingredients.hasAnyMatching(DiceStarUpgrade::isDice)) return;
        int tier = DiceStarUpgrade.diceTier(upgrade.output());
        if (ingredients.hasAnyMatching(stack -> DiceStarUpgrade.isDice(stack)
                && DiceStarUpgrade.diceTier(stack) >= 0 && DiceStarUpgrade.diceTier(stack) < tier)) {
            Adv.award(player, "n13");
        }

        int bonus = SignLevelUpgrade.shopRefreshesForDiceUpgrade(player);
        if (bonus > 0) {
            AstralDicePlatforms.get().grantSignUpgradeShopRefreshes(player, bonus);
        }
    }
}
