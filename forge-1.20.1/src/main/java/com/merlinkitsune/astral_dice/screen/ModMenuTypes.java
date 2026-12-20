package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.network.ActionBars;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.shop.ShopCardChoiceMenu;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, AstralDiceMod.MODID);

    public static final RegistryObject<MenuType<PartyTerminalMenu>> PARTY_TERMINAL =
            MENU_TYPES.register("party_terminal", () -> IForgeMenuType.create(PartyTerminalMenu::new));

    public static final RegistryObject<MenuType<CardInventoryMenu>> CARD_INVENTORY = MENU_TYPES.register("card_inventory",
            () -> IForgeMenuType.create(CardInventoryMenu::new));

    /** 星愿铁砧菜单：骰子 + 两格材料升星；见 screen/AstralAnvilMenu。 */
    public static final RegistryObject<MenuType<AstralAnvilMenu>> ASTRAL_ANVIL =
            MENU_TYPES.register("astral_anvil",
                    () -> new MenuType<>(AstralAnvilMenu::new, FeatureFlags.DEFAULT_FLAGS));

    /** 卡牌商店菜单(方块交互与经商立牌主动技能共用;见 shop/CardShopMenu)。 */
    public static final RegistryObject<MenuType<com.merlinkitsune.astral_dice.shop.CardShopMenu>> CARD_SHOP =
            MENU_TYPES.register("card_shop",
                    () -> new MenuType<>(com.merlinkitsune.astral_dice.shop.CardShopMenu::new, FeatureFlags.DEFAULT_FLAGS));

    /** 筹码商店菜单(逻辑批已完整实现;见 shop/ChipShopMenu)。 */
    public static final RegistryObject<MenuType<com.merlinkitsune.astral_dice.shop.ChipShopMenu>> CHIP_SHOP =
            MENU_TYPES.register("chip_shop",
                    () -> new MenuType<>(com.merlinkitsune.astral_dice.shop.ChipShopMenu::new, FeatureFlags.DEFAULT_FLAGS));

    /**
     * 通用「选卡界面」菜单：槽位数（1/3）与卡牌类型由**打开参数**决定，
     * 必须走 {@link IForgeMenuType#create} + extra data（token + slotCount + type.ordinal()），
     * 不能用 2 参 {@code MenuType::new}（否则客户端会构造出 0 槽 / 类型未知的菜单）。
     */
    public static final RegistryObject<MenuType<CardChoiceMenu>> CARD_CHOICE =
            MENU_TYPES.register("card_choice", () -> IForgeMenuType.create(CardChoiceMenu::new));

    public static final RegistryObject<MenuType<ShopCardChoiceMenu>> SHOP_CARD_CHOICE =
            MENU_TYPES.register("shop_card_choice", () -> IForgeMenuType.create(ShopCardChoiceMenu::new));

    /** 服务端打开卡牌栏(原 OpenCardInventoryPayload 的服务端逻辑;需佩戴骰子)。 */
    /**
     * 服务端打开卡牌栏（原 {@code OpenCardInventoryPayload} 的服务端逻辑；需佩戴骰子）。
     *
     * @return 是否打开了界面；未佩戴骰子时已向玩家提示并返回 false
     */
    public static boolean openCardInventory(ServerPlayer serverPlayer) {
        ItemStack dice = TemporaryCardUtil.findEquippedDice(serverPlayer);
        if (dice.isEmpty()) {
            ActionBars.deny(serverPlayer, "msg.astral_dice.no_dice_equipped");
            return false;
        }
        // 菜单槽位按服务端骰子确定，打开时客户端的 Curios 装备可能仍在同步。
        int cardSlots = DiceCurioItem.getCardSlots(dice);
        int starLevel = DiceCurioItem.configStarLevel(dice);
        NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                (containerId, inventory, player) -> new CardInventoryMenu(containerId, inventory, dice, cardSlots, starLevel),
                Component.translatable("gui.astral_dice.card_inventory")
        ), buf -> {
            buf.writeVarInt(cardSlots);
            buf.writeVarInt(starLevel);
        });
        return true;
    }
}
