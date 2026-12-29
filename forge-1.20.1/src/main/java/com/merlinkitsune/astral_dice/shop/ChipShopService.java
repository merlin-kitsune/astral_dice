package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.advancement.ShopGoals;

import com.merlinkitsune.astral_dice.compat.playerlike.PlayerLikeWallet;
import com.merlinkitsune.astral_dice.compat.playerlike.PlayerLikeWallets;
import com.merlinkitsune.astral_dice.item.chip.RecurrenceChipItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.UUID;

/**
 * 筹码商店的**无界面**服务面（1.20.1 移植）：询价 / 购买 / 发刷新 / 发折扣。
 *
 * <p>与 {@link ChipShopMenu} 的关系同 1.21.1：菜单仍是玩家 UI 外壳，价格与扣款口径同源
 * （{@link ChipShopDiscounts} + {@link PlayerLikeWallet}）。购买后不重抽候选。
 */
public final class ChipShopService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChipShopService.class);

    public enum Result { OK, INVALID, NO_OFFER, NO_WALLET, WALLET_UNAVAILABLE, NO_COINS, DELIVERY_FAILED }

    public record Quote(int basePrice, int discount, int price, long balance, boolean affordable) {
    }

    private ChipShopService() {
    }

    public static Quote quote(LivingEntity holder) {
        ChipShopState state = ChipShopState.get(holder);
        int base = state.price();
        int price = ChipShopDiscounts.effectivePrice(holder, base);
        PlayerLikeWallet wallet = PlayerLikeWallets.resolve(holder);
        long balance = wallet == null ? 0L : wallet.balance(holder);
        return new Quote(base, base - price, price, balance,
                price == 0 || (wallet != null && wallet.isAvailable(holder) && balance >= price));
    }

    public static Result purchase(LivingEntity holder, int offerIndex) {
        if (holder == null || holder.level().isClientSide()) return Result.INVALID;
        ChipShopState state = ChipShopState.get(holder);
        ChipShopCatalog.Entry entry = state.visibleOffer(holder, offerIndex).orElse(null);
        if (entry == null) return Result.NO_OFFER;
        Purchase purchase = preparePurchase(holder, state, entry);
        if (purchase == null) return Result.NO_OFFER;
        int price = ChipShopDiscounts.effectivePrice(holder, state.price());
        PlayerLikeWallet wallet = null;
        if (price > 0) {
            wallet = PlayerLikeWallets.resolve(holder);
            if (wallet == null) return Result.NO_WALLET;
            if (!wallet.isAvailable(holder)) return Result.WALLET_UNAVAILABLE;
            if (!wallet.withdraw(holder, price)) return Result.NO_COINS;
        }
        Delivery delivery = deliver(holder, purchase.stack(), price == 0);
        if (!delivery.success()) {
            boolean refunded = wallet == null || wallet.deposit(holder, price);
            LOGGER.info("AP_CHIP_SHOP_SERVICE: delivery_failed holder={}:index={}:price={}:refunded={}",
                    holder.getName().getString(), offerIndex, price, refunded);
            return Result.DELIVERY_FAILED;
        }
        ShopGoals.purchase(holder, state, price);
        ChipShopState.store(holder, purchase.stateAfterDelivery(delivery));
        LOGGER.info("AP_CHIP_SHOP_SERVICE: holder={}:index={}:price={}:delivered={}",
                holder.getName().getString(), offerIndex, price, true);
        return Result.OK;
    }

    public static boolean grantRefresh(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return false;
        ChipShopState state = ChipShopState.get(holder);
        ChipShopState next = state.withRefreshGranted();
        // 封顶时 withRefreshGranted() 仍会 new 一个等值记录，引用比较不可用；按次数判断是否真的授予。
        if (next.refreshesLeft() == state.refreshesLeft()) return false;
        ChipShopState.store(holder, next);
        return true;
    }

    /**
     * 只为「候选播种」的服务面入口：注册生物没有界面，但也需要一批候选才能买。
     *
     * <p>等价于玩家进店时的免费补抽（{@code ChipShopOpener#ensureOffers}），幂等。
     */
    public static boolean prepareOffers(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return false;
        ChipShopOpener.ensureOffers(holder);
        return ChipShopState.get(holder).visibleOffers(holder).stream()
                .anyMatch(Optional::isPresent);
    }

    public static void grantDiscount(LivingEntity holder, int amount, long durationTicks) {
        if (holder == null || holder.level().isClientSide()) return;
        ChipShopDiscounts.grant(holder, amount, durationTicks);
    }

    /** Issue an authenticated stack only as part of a shop purchase. */
    static Purchase preparePurchase(LivingEntity holder, ChipShopState state, ChipShopCatalog.Entry entry) {
        Item item = entry.item();
        int permissions = ChipResearch.permissions(holder);
        if (item == Items.AIR || ChipResearch.locked(permissions, item)
                || AddonChipRegistry.isAdvancedLocked(permissions, item)) return null;
        ItemStack stack = entry.stack();
        ChipShopState next = state.withPurchased(entry.category());
        if (stack.getItem() instanceof RecurrenceChipItem) {
            if (!(holder instanceof Player player) || state.recurrence().redeemed()) return null;
            RecurrenceProgress progress = state.recurrence();
            if (progress.serial().isEmpty()) progress = progress.issue(UUID.randomUUID());
            RecurrenceChipItem.bind(stack, player.getUUID(), progress.serial().orElseThrow());
            next = next.withRecurrence(progress);
        }
        return new Purchase(stack, next);
    }

    record Purchase(ItemStack stack, ChipShopState state) {
        ChipShopState stateAfterDelivery(Delivery delivery) {
            ItemEntity drop = delivery.drop();
            if (drop == null || !(drop.getItem().getItem() instanceof RecurrenceChipItem)) return state;
            return state.withRecurrence(state.recurrence().withShopDrop(drop.getUUID()));
        }
    }

    public static void grantVouchers(LivingEntity holder, int count) {
        if (holder == null || holder.level().isClientSide() || count <= 0) return;
        ChipShopState.store(holder, ChipShopState.get(holder).withVouchersGranted(count));
    }

    record Delivery(boolean success, ItemEntity drop) {
        private static final Delivery IN_INVENTORY = new Delivery(true, null);
        private static final Delivery FAILED = new Delivery(false, null);
    }

    static Delivery deliverPlayer(Player player, ItemStack stack, boolean requireDelivery) {
        if (!requireDelivery || !player.getAbilities().instabuild || player.getInventory().getFreeSlot() >= 0) {
            if (player.getInventory().add(stack)) return Delivery.IN_INVENTORY;
        }
        return dropped(player, player.drop(stack, false), requireDelivery);
    }

    private static Delivery deliver(LivingEntity holder, ItemStack stack, boolean voucherPurchase) {
        if (stack.isEmpty()) return Delivery.IN_INVENTORY;
        if (holder instanceof Player player) {
            return deliverPlayer(player, stack, voucherPurchase || stack.getItem() instanceof RecurrenceChipItem);
        }
        if (PlayerLikeTargets.giveItem(holder, stack)) return Delivery.IN_INVENTORY;
        return dropped(holder, holder.spawnAtLocation(stack), voucherPurchase);
    }

    private static Delivery dropped(LivingEntity holder, ItemEntity drop, boolean requireDelivery) {
        // Forge can return an ItemEntity even when a mod vetoes adding it to the level.
        if (drop == null || (requireDelivery && holder.level().getEntity(drop.getId()) != drop)) {
            return Delivery.FAILED;
        }
        return new Delivery(true, drop);
    }
}
