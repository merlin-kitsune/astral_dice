package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** A server-owned choice of one of three shop cards. Offers are previews; the menu has no slots. */
public final class ShopCardChoiceMenu extends AbstractContainerMenu {
    public static final int CHOICE_COUNT = 3;

    private final List<ItemStack> choices;
    private final BooleanSupplier available;
    private final Consumer<ItemStack> deliver;
    private boolean claimed;

    private ShopCardChoiceMenu(int containerId, List<Item> cards, BooleanSupplier available, Consumer<ItemStack> deliver) {
        super(ModMenuTypes.SHOP_CARD_CHOICE.get(), containerId);
        this.choices = cards.stream().map(ItemStack::new).toList();
        this.available = available;
        this.deliver = deliver;
    }

    public ShopCardChoiceMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
        this(containerId, List.of(
                BuiltInRegistries.ITEM.byId(data.readVarInt()),
                BuiltInRegistries.ITEM.byId(data.readVarInt()),
                BuiltInRegistries.ITEM.byId(data.readVarInt())), () -> true, card -> {});
    }

    /**
     * Opens a fresh selection on the server thread without modifying the player's shop shelf.
     * A successful confirmation grants one card. Returns false if a selection is already open
     * or the player cannot be offered three distinct purchasable cards.
     */
    public static boolean open(ServerPlayer player) {
        return open(player, () -> true, card -> deliverToPlayer(player, card));
    }

    /** Read-only check that at least {@link #CHOICE_COUNT} distinct sellable cards exist for the holder's star level. */
    public static boolean canOfferChoices(LivingEntity holder) {
        if (holder == null || !holder.isAlive() || holder.isSpectator()) return false;
        var pool = CardShopCatalog.availableEntries(CardShopShelf.currentStarLevel(holder));
        java.util.Set<Item> distinct = new java.util.HashSet<>();
        for (var entry : pool) {
            Item item = entry.item().get();
            ItemStack candidate = new ItemStack(item);
            if (ModItems.isCardItem(candidate) && CardTradeFilter.isSellable(candidate) && distinct.add(item)) {
                if (distinct.size() >= CHOICE_COUNT) return true;
            }
        }
        return false;
    }

    /** Rolls {@link #CHOICE_COUNT} distinct sellable shop cards using the holder's star level and RNG. */
    public static List<Item> rollChoices(LivingEntity holder) {
        if (holder == null || !holder.isAlive() || holder.isSpectator()) return List.of();
        var pool = CardShopCatalog.availableEntries(CardShopShelf.currentStarLevel(holder));
        pool.removeIf(entry -> {
            ItemStack candidate = new ItemStack(entry.item().get());
            return !ModItems.isCardItem(candidate) || !CardTradeFilter.isSellable(candidate);
        });
        List<Item> cards = new ArrayList<>(CHOICE_COUNT);
        for (int i = 0; i < CHOICE_COUNT; i++) {
            var picked = CardShopCatalog.pickWeighted(holder.getRandom(), pool);
            if (picked == null) {
                return List.of();
            }
            Item card = picked.item().get();
            cards.add(card);
            pool.removeIf(entry -> entry.item().get() == card);
        }
        return List.copyOf(cards);
    }

    /** Keeps the caller's delivery rule paired with the three server-owned offers. */
    public static boolean open(ServerPlayer player, BooleanSupplier available, Consumer<ItemStack> deliver) {
        if (!available.getAsBoolean() || !player.isAlive() || player.isSpectator() || player.containerMenu instanceof ShopCardChoiceMenu) {
            return false;
        }

        List<Item> cards = rollChoices(player);
        if (cards.size() < CHOICE_COUNT) {
            return false;
        }

        var menu = new SimpleMenuProvider(
                (containerId, inventory, owner) -> new ShopCardChoiceMenu(containerId, cards, available, deliver),
                Component.translatable("gui.astral_dice.card_choice.title_single_any"));
        NetworkHooks.openScreen(player, menu, data -> {
            for (Item card : cards) {
                data.writeVarInt(BuiltInRegistries.ITEM.getId(card));
            }
        });
        return player.containerMenu instanceof ShopCardChoiceMenu;
    }

    public ItemStack choice(int index) {
        return this.choices.get(index);
    }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (!(player instanceof ServerPlayer server) || server.containerMenu != this || !stillValid(player)
                || index < 0 || index >= this.choices.size()) {
            return false;
        }
        this.claimed = true;
        server.closeContainer();
        this.deliver.accept(choice(index).copy());
        return true;
    }

    private static void deliverToPlayer(ServerPlayer server, ItemStack reward) {
        if (VitaminPillChipItem.wouldDiscardCreativeCard(server, reward)) {
            server.drop(reward, false);
        } else {
            VitaminPillChipItem.giveCard(server, reward);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !this.claimed && player.isAlive() && !player.isSpectator() && this.available.getAsBoolean();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
