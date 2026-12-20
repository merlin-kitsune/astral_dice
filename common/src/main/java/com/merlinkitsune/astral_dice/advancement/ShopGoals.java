package com.merlinkitsune.astral_dice.advancement;

import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.shop.ChipShopDiscounts;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class ShopGoals {
    private ShopGoals() {}

    private static final Map<ServerPlayer, Deal> DEALS = new WeakHashMap<>();
    private static final String VOUCHER_USED = "SaleUsed";

    private static final class Deal {
        final long until;
        UUID buyer;

        Deal(ServerPlayer a) {
            until = a.level().getGameTime() + ChipShopDiscounts.DURATION_TICKS;
        }
    }

    public static int category(ItemStack card) {
        String key = CardRegistry.itemToType(card);
        return key != null ? (CardRegistry.isDefense(key) ? 2 : 1) : ModItems.isEffectCard(card) ? 4 : 0;
    }

    public static void discount(LivingEntity first, LivingEntity second, int categories) {
        if (first instanceof ServerPlayer a && second instanceof ServerPlayer b && Adv.teammates(a, b)) {
            DEALS.remove(a);
            DEALS.remove(b);
            if (categories != 7) return;
            var deal = new Deal(a);
            DEALS.put(a, deal);
            DEALS.put(b, deal);
        }
    }

    public static void clearance(LivingEntity recipient) {
        if (recipient instanceof ServerPlayer player) Adv.state(player).remove(VOUCHER_USED);
    }

    public static void purchase(LivingEntity buyer, ChipShopState state, int price) {
        if (!(buyer instanceof ServerPlayer p)) return;
        if (price == 0 && state.vouchers() > 0) {
            if (state.clearanceDiscount()) Adv.state(p).putBoolean(VOUCHER_USED, true);
            if (Adv.has(p, "h33", "voucher")) Adv.award(p, "h33");
            return;
        }
        int amount = ChipShopDiscounts.remaining(p);
        boolean usedVoucher = Adv.state(p).contains(VOUCHER_USED);
        Adv.state(p).remove(VOUCHER_USED);
        if (usedVoucher && state.clearanceDiscount()
                && price < ChipShopDiscounts.effectivePrice(state.price(), amount)) Adv.award(p, "h09");
        Deal deal = DEALS.get(p);
        int otherPrice = state.clearanceDiscount()
                ? ChipShopDiscounts.effectivePrice(state.price(), ChipShopDiscounts.DISCOUNT) : state.price();
        if (deal == null || p.level().getGameTime() >= deal.until || price >= otherPrice || amount <= 0) return;
        if (deal.buyer == null) deal.buyer = p.getUUID();
        else if (!deal.buyer.equals(p.getUUID())) {
            var partner = Adv.online(p, deal.buyer);
            if (DEALS.get(partner) == deal) Adv.pair(p, partner, "h52");
        }
    }
}
