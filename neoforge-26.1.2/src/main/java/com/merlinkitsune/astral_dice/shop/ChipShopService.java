package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.advancement.ShopGoals;

import com.merlinkitsune.astral_dice.compat.playerlike.PlayerLikeWallet;
import com.merlinkitsune.astral_dice.compat.playerlike.PlayerLikeWallets;
import com.merlinkitsune.astral_dice.item.chip.RecurrenceChipItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * 筹码商店的**无界面**服务面：给附属注册的类玩家生物（以及将来任何非 GUI 场景）提供
 * 「询价 / 购买 / 发刷新 / 发折扣」四件事。
 *
 * <p>与 {@link ChipShopMenu} 的关系：菜单仍是玩家 UI 外壳（DataSlot 显示、关店、创造模式吞栈语义），
 * 两者的**价格口径与扣款口径同源**（{@link ChipShopDiscounts#effectivePrice} + {@link PlayerLikeWallet}）。
 *
 * <p>⚠️ 购买后**不**做「重抽候选」：那是 UI 生命周期（换一批 offer 需要 {@code ChipShopCatalog.rollOffers}）。
 * 服务面只推进购买状态，调用方需要在合适的时机调
 * {@link ChipShopState#withOffers(List)} + {@code store} 完成换批。
 */
public final class ChipShopService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChipShopService.class);

    /** 购买结果。 */
    public enum Result {
        /** 成交。 */
        OK,
        /** 该实体没有商店状态（不是玩家 / 未注册）。 */
        INVALID,
        /** 索引越界或该格无候选。 */
        NO_OFFER,
        /** 没有可用钱包。 */
        NO_WALLET,
        /** 有绑定但当前不可用（例：主人离线 / 账户被冻结）。2026-11-09 B 新增。 */
        WALLET_UNAVAILABLE,
        /** 星币不足。 */
        NO_COINS,
        /** 扣款成功但物品既进不了容器也掉不出来（几乎不发生）。 */
        DELIVERY_FAILED
    }

    /** 询价结果。 */
    public record Quote(int basePrice, int discount, int price, long balance, boolean affordable) {
    }

    private ChipShopService() {
    }

    /** 当前成交单价与余额（供 UI / 附属显示；纯读）。 */
    public static Quote quote(LivingEntity holder) {
        ChipShopState state = ChipShopState.get(holder);
        int base = state.price();
        int price = ChipShopDiscounts.effectivePrice(holder, base);
        PlayerLikeWallet wallet = PlayerLikeWallets.resolve(holder);
        long balance = wallet == null ? 0L : wallet.balance(holder);
        return new Quote(base, base - price, price, balance,
                price == 0 || (wallet != null && wallet.isAvailable(holder) && balance >= price));
    }

    /** 购买第 {@code offerIndex} 格候选。 */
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
            // 2026-11-09（TLMDice 汇报）：扣款与交付必须同生共死 —— 交付失败一律退款、且**不**推进购买次数。
            boolean refunded = wallet == null || wallet.deposit(holder, price);
            LOGGER.warn("AP_CHIP_SHOP_SERVICE: delivery_failed holder={}:index={}:price={}:refunded={}",
                    holder.getName().getString(), offerIndex, price, refunded);
            return Result.DELIVERY_FAILED;
        }
        ShopGoals.purchase(holder, state, price);
        ChipShopState.store(holder, purchase.stateAfterDelivery(delivery));
        LOGGER.info("AP_CHIP_SHOP_SERVICE: holder={}:index={}:price={}:delivered=true",
                holder.getName().getString(), offerIndex, price);
        return Result.OK;
    }

    /** 无界面「进店」：三项前置校验 + 进店补抽（不开菜单）。返回 {@code false} 表示被拒。 */
    public static boolean prepareOffers(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return false;
        ChipShopOpener.ensureOffers(holder);
        return true;
    }

    /** 直接授予一次刷新（受 {@code REFRESH_MAX} 封顶，与 UI 同一 store）。 */
    public static boolean grantRefresh(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return false;
        ChipShopState state = ChipShopState.get(holder);
        ChipShopState next = state.withRefreshGranted();
        // 封顶时 withRefreshGranted() 仍会 new 一个等值记录，引用比较不可用；按次数判断是否真的授予。
        if (next.refreshesLeft() == state.refreshesLeft()) return false;
        ChipShopState.store(holder, next);
        return true;
    }

    /** 授予限时折扣（只刷新数值/到期时间，不叠加 - 语义见 {@link ChipShopDiscounts}）。 */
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
        return dropped(holder, holder.level() instanceof ServerLevel level ? holder.spawnAtLocation(level, stack) : null, voucherPurchase);
    }

    private static Delivery dropped(LivingEntity holder, ItemEntity drop, boolean requireDelivery) {
        // Forge can return an ItemEntity even when a mod vetoes adding it to the level.
        if (drop == null || (requireDelivery && holder.level().getEntity(drop.getId()) != drop)) {
            return Delivery.FAILED;
        }
        return new Delivery(true, drop);
    }
}
