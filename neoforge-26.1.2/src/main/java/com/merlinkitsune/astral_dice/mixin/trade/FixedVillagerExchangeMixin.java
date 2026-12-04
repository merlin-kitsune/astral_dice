package com.merlinkitsune.astral_dice.mixin.trade;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.trade.EmeraldDiceTrade;
import com.merlinkitsune.astral_dice.trade.VillagerExchangeTracker;
import com.merlinkitsune.astral_dice.world.ModVillagerProfessions;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetLoreFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(Villager.class)
public abstract class FixedVillagerExchangeMixin extends AbstractVillager implements VillagerExchangeTracker {
    @Unique
    private static final String EXCHANGE_SAVE_KEY = "astral_dice:fixed_exchange";

    @Unique
    private static final ResourceKey<TradeSet> CARD_TRADER_EXCHANGE = ResourceKey.create(
            Registries.TRADE_SET, Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "card_trader/emerald_exchange"));
    @Unique
    private static final ResourceKey<TradeSet> CHIP_TRADER_EXCHANGE = ResourceKey.create(
            Registries.TRADE_SET, Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "chip_trader/emerald_exchange"));

    @Unique
    private String astralDice$handledExchange = "";

    protected FixedVillagerExchangeMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "updateTrades", at = @At("HEAD"))
    private void astralDice$recordFreshHigherTier(ServerLevel level, CallbackInfo callback) {
        if (offers == null || !offers.isEmpty()) return;
        VillagerData data = ((Villager) (Object) this).getVillagerData();
        if (data.level() <= ModVillagerProfessions.EXCHANGE_LEVEL) return;

        // Villagers initialized above level three generate only their starting tier.
        ResourceKey<TradeSet> exchange = astralDice$exchangeFor(data);
        if (exchange != null) {
            astralDice$handledExchange = exchange.identifier().toString();
        }
    }

    @Inject(method = "updateTrades", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/npc/villager/Villager;addOffersFromTradeSet("
                    + "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/trading/MerchantOffers;"
                    + "Lnet/minecraft/resources/ResourceKey;)V",
            shift = At.Shift.AFTER))
    private void astralDice$addFixedExchange(ServerLevel level, CallbackInfo callback) {
        VillagerData data = ((Villager) (Object) this).getVillagerData();
        if (data.level() != ModVillagerProfessions.EXCHANGE_LEVEL) return;

        ResourceKey<TradeSet> exchange = astralDice$exchangeFor(data);
        if (exchange == null) return;
        String exchangeId = exchange.identifier().toString();
        if (exchangeId.equals(astralDice$handledExchange)) return;

        astralDice$addExchange(level, getOffers(), exchange);
    }

    @Override
    public void astralDice$recordGeneratedExchange(VillagerTrade trade) {
        if (!(level() instanceof ServerLevel level)) return;
        VillagerData data = ((Villager) (Object) this).getVillagerData();
        if (data.level() != ModVillagerProfessions.EXCHANGE_LEVEL) return;
        ResourceKey<TradeSet> exchange = astralDice$exchangeFor(data);
        if (exchange == null) return;

        boolean generatedExchange = level.registryAccess().lookupOrThrow(Registries.TRADE_SET)
                .getOptional(exchange).stream()
                .flatMap(tradeSet -> tradeSet.getTrades().stream())
                .anyMatch(entry -> entry.value() == trade);
        if (generatedExchange) astralDice$handledExchange = exchange.identifier().toString();
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void astralDice$backfillSavedExchange(ValueInput input, CallbackInfo callback) {
        astralDice$handledExchange = input.getStringOr(EXCHANGE_SAVE_KEY, "");
        if (!(level() instanceof ServerLevel level) || offers == null) return;

        VillagerData data = ((Villager) (Object) this).getVillagerData();
        if (data.level() < ModVillagerProfessions.EXCHANGE_LEVEL) return;
        ResourceKey<TradeSet> exchange = astralDice$exchangeFor(data);
        if (exchange == null) return;
        String exchangeId = exchange.identifier().toString();
        if (exchangeId.equals(astralDice$handledExchange)) return;

        // Older offers have no trade ID. Preserve the original exchange even if its data changed.
        boolean hasOriginal = offers.stream().anyMatch(offer -> EmeraldDiceTrade.isEmeraldToStarCoin(offer)
                && offer.getBaseCostA().getCount() == 1 && offer.getResult().getCount() == 1
                && offer.getCostB().isEmpty()
                && offer.getBaseCostA().getComponentsPatch().isEmpty()
                && offer.getResult().getComponentsPatch().isEmpty());
        if (hasOriginal || astralDice$hasMatchingExchange(level, offers, exchange)) {
            astralDice$handledExchange = exchangeId;
        } else {
            astralDice$addExchange(level, offers, exchange);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void astralDice$saveExchange(ValueOutput output, CallbackInfo callback) {
        if (!astralDice$handledExchange.isEmpty()) {
            output.putString(EXCHANGE_SAVE_KEY, astralDice$handledExchange);
        }
    }

    @Unique
    private static ResourceKey<TradeSet> astralDice$exchangeFor(VillagerData data) {
        if (data.profession().is(ModVillagerProfessions.CARD_TRADER.getKey())) return CARD_TRADER_EXCHANGE;
        if (data.profession().is(ModVillagerProfessions.CHIP_TRADER.getKey())) return CHIP_TRADER_EXCHANGE;
        return null;
    }

    @Unique
    private void astralDice$addExchange(ServerLevel level, MerchantOffers current, ResourceKey<TradeSet> exchange) {
        MerchantOffers generated = new MerchantOffers();
        addOffersFromTradeSet(level, generated, exchange);
        if (generated.isEmpty()) return;

        current.add(generated.getFirst());
        astralDice$handledExchange = exchange.identifier().toString();
    }

    @Unique
    private static boolean astralDice$hasMatchingExchange(ServerLevel level, MerchantOffers offers,
                                                           ResourceKey<TradeSet> exchange) {
        return level.registryAccess().lookupOrThrow(Registries.TRADE_SET).getOptional(exchange).stream()
                .flatMap(tradeSet -> tradeSet.getTrades().stream())
                .map(Holder::value)
                .anyMatch(trade -> astralDice$matchesTemplate(offers, (VillagerTradeTemplateAccess) trade));
    }

    @Unique
    private static boolean astralDice$matchesTemplate(MerchantOffers offers, VillagerTradeTemplateAccess trade) {
        TradeCost payment = trade.astralDice$getWants();
        var additionalPayment = trade.astralDice$getAdditionalWants();
        ItemStack baseCost = astralDice$costTemplate(payment);
        ItemStack secondCost = additionalPayment.map(FixedVillagerExchangeMixin::astralDice$costTemplate)
                .orElse(ItemStack.EMPTY);
        Set<ItemStack> payouts = astralDice$possiblePayouts(trade, false);
        ItemStack expectedPayout = payouts != null && payouts.size() == 1 ? payouts.iterator().next().copy() : null;
        if (expectedPayout != null) expectedPayout.remove(DataComponents.ADDITIONAL_TRADE_COST);
        Set<ItemStack> pricePayouts = payouts == null ? astralDice$possiblePayouts(trade, true) : payouts;

        // Legacy saves lack a trade ID. A randomized payout may also come from an older
        // data pack, so preserve an existing offer with the same payments in that case.
        return offers.stream().anyMatch(offer ->
                ItemStack.isSameItemSameComponents(offer.getBaseCostA(), baseCost)
                        && ItemStack.isSameItemSameComponents(offer.getCostB(), secondCost)
                        && (expectedPayout == null || ItemStack.isSameItemSameComponents(offer.getResult(), expectedPayout))
                        && astralDice$matchesPrimaryPayment(trade, payment, offer.getBaseCostA(), pricePayouts)
                        && additionalPayment.map(cost -> astralDice$matchesPaymentCount(cost, offer.getCostB(), 0))
                                .orElse(true));
    }

    @Unique
    private static @Nullable Set<ItemStack> astralDice$possiblePayouts(VillagerTradeTemplateAccess trade, boolean priceOnly) {
        var payouts = ItemStackLinkedSet.createTypeAndComponentsSet();
        payouts.add(trade.astralDice$getGives().create());
        for (LootItemFunction modifier : trade.astralDice$getGivenItemModifiers()) {
            if (modifier instanceof SetItemFunction replacement) {
                var predicates = ((TradeLootConditionAccess) replacement).astralDice$getPredicates();
                if (predicates.stream().anyMatch(rule -> astralDice$constantChance(rule) <= 0.0F)) continue;
                var replaced = ItemStackLinkedSet.createTypeAndComponentsSet();
                for (ItemStack possible : payouts) {
                    replaced.add(possible.transmuteCopy(((TradePayoutItemAccess) replacement).astralDice$getItem().value()));
                }
                if (!predicates.stream().allMatch(rule -> astralDice$constantChance(rule) >= 1.0F)) {
                    replaced.addAll(payouts);
                }
                payouts = replaced;
            } else if (!(modifier instanceof SetItemCountFunction || modifier instanceof LimitCount
                    || modifier instanceof ApplyBonusCount || modifier instanceof EnchantedCountIncreaseFunction
                    || priceOnly && (modifier instanceof SetNameFunction || modifier instanceof SetLoreFunction))) {
                return null;
            }
        }
        return payouts;
    }

    @Unique
    private static float astralDice$constantChance(LootItemCondition condition) {
        if (condition instanceof LootItemRandomChanceCondition chance && chance.chance() instanceof ConstantValue count) {
            return count.value();
        }
        if (condition instanceof InvertedLootItemCondition inverted) {
            float chance = astralDice$constantChance(inverted.term());
            if (chance <= 0.0F) return 1.0F;
            if (chance >= 1.0F) return 0.0F;
        }
        return Float.NaN;
    }

    @Unique
    private static boolean astralDice$matchesPrimaryPayment(VillagerTradeTemplateAccess trade, TradeCost cost,
                                                            ItemStack saved, @Nullable Set<ItemStack> payouts) {
        if (payouts == null || !(cost.count() instanceof ConstantValue)) return true;
        return payouts.stream().anyMatch(payout -> {
            int surcharge = payout.getOrDefault(DataComponents.ADDITIONAL_TRADE_COST, 0);
            var stored = payout.get(DataComponents.STORED_ENCHANTMENTS);
            if (stored != null && trade.astralDice$getDoubleTradePriceEnchantments()
                    .filter(enchantments -> stored.keySet().stream().anyMatch(enchantments::contains)).isPresent()) {
                surcharge *= 2;
            }
            return astralDice$matchesPaymentCount(cost, saved, surcharge);
        });
    }

    @Unique
    private static boolean astralDice$matchesPaymentCount(TradeCost cost, ItemStack stack, int surcharge) {
        if (!(cost.count() instanceof ConstantValue fixed)) return true;
        int expected = Mth.clamp(Math.round(fixed.value()) + surcharge, 0, cost.item().value().getDefaultMaxStackSize());
        return stack.getCount() == expected;
    }

    @Unique
    private static ItemStack astralDice$costTemplate(TradeCost cost) {
        return new ItemStack(cost.item(), 1, cost.components().asPatch());
    }
}
