package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.item.DiceStarUpgrade;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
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

/** 只在玩家取走骰子配方的成品时结算，预览不发放奖励。 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class DiceUpgradeCraftHandler {
    private DiceUpgradeCraftHandler() {
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        settleDiceCraft(player, event.getInventory(), event.getCrafting());
    }

    private static void settleDiceCraft(Player player, Container ingredients, ItemStack crafted) {
        if (ingredients == null) return;
        DiceUpgradeShapedRecipe recipe = selectedRecipe(player);
        ItemStack output = recipe != null ? recipe.output() : crafted;
        var inputs = DiceStarUpgrade.inputs(ingredients.getContainerSize(), ingredients::getItem, output);
        if (inputs.source().isEmpty()) return;
        // 独立工作台可能没有原版结果槽。只对确实升阶、清星且没有继承装牌的成品退牌。
        if (recipe == null) {
            var data = DiceLoadoutAccess.enhancement(output);
            if (!inputs.upgraded() || data.starLevel() != 0 || !data.appliedStones().isEmpty()) return;
        }
        // 取走成品后才卸牌，后续剩余物结算不会再退同一批牌。
        for (ItemStack source : inputs.unload()) DiceCardLoadout.unequipAll(source, player);
        if (recipe == null) return;
        if (inputs.upgraded()) Adv.award(player, "n13");
        int bonus = SignLevelUpgrade.shopRefreshesForDiceUpgrade(player);
        if (bonus > 0) AstralDicePlatforms.get().grantSignUpgradeShopRefreshes(player, bonus);
    }

    // 快速移动时事件里的成品可能已清空，结果槽仍记录选中的配方。
    private static DiceUpgradeShapedRecipe selectedRecipe(Player player) {
        var menu = player.containerMenu;
        if (!(menu instanceof CraftingMenu) && !(menu instanceof InventoryMenu)) return null;
        if (!(menu.getSlot(0).container instanceof ResultContainer result)) return null;
        var recipe = result.getRecipeUsed();
        return recipe != null && recipe.value() instanceof DiceUpgradeShapedRecipe upgrade ? upgrade : null;
    }
}
