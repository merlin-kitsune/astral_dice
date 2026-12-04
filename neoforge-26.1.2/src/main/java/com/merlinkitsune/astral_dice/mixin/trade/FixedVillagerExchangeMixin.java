package com.merlinkitsune.astral_dice.mixin.trade;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.trade.EmeraldDiceTrade;
import com.merlinkitsune.astral_dice.world.ModVillagerProfessions;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemFunction;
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
public abstract class FixedVillagerExchangeMixin extends AbstractVillager {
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

        MerchantOffers current = getOffers();
        boolean overlappingPools = astralDice$poolsOverlap(level, data, exchange);
        if (astralDice$hasMatchingExchange(level, current, exchange, overlappingPools)) {
            astralDice$handledExchange = exchangeId;
        } else {
            astralDice$addExchange(level, current, exchange);
        }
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
                && offer.getCostB().isEmpty()
                && offer.getBaseCostA().getComponentsPatch().isEmpty()
                && offer.getResult().getComponentsPatch().isEmpty());
        if (hasOriginal || astralDice$hasMatchingExchange(level, offers, exchange, true)) {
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
    private static boolean astralDice$poolsOverlap(ServerLevel level, VillagerData data,
                                                    ResourceKey<TradeSet> exchange) {
        ResourceKey<TradeSet> regularPool = data.profession().value().getTrades(data.level());
        if (regularPool == null) return false;
        var tradeSets = level.registryAccess().lookupOrThrow(Registries.TRADE_SET);
        var regular = tradeSets.getOptional(regularPool);
        var fixed = tradeSets.getOptional(exchange);
        return regular.isPresent() && fixed.isPresent()
                && fixed.get().getTrades().stream().anyMatch(regular.get().getTrades()::contains);
    }

    @Unique
    private static boolean astralDice$hasMatchingExchange(ServerLevel level, MerchantOffers offers,
                                                           ResourceKey<TradeSet> exchange,
                                                           boolean retainUnknownPayout) {
        return level.registryAccess().lookupOrThrow(Registries.TRADE_SET).getOptional(exchange).stream()
                .flatMap(tradeSet -> tradeSet.getTrades().stream())
                .map(Holder::value)
                .anyMatch(trade -> astralDice$matchesTemplate(offers, (VillagerTradeTemplateAccess) trade,
                        retainUnknownPayout));
    }

    @Unique
    private static boolean astralDice$matchesTemplate(MerchantOffers offers, VillagerTradeTemplateAccess trade,
                                                     boolean retainUnknownPayout) {
        ItemStack baseCost = astralDice$costTemplate(trade.astralDice$getWants());
        ItemStack secondCost = trade.astralDice$getAdditionalWants()
                .map(FixedVillagerExchangeMixin::astralDice$costTemplate).orElse(ItemStack.EMPTY);
        Set<ItemStack> payouts = astralDice$possiblePayouts(trade);

        // An offer has no source trade ID. Fall back to its payments only when an
        // unknown payout may be an existing exchange.
        return offers.stream().anyMatch(offer ->
                ItemStack.isSameItemSameComponents(offer.getBaseCostA(), baseCost)
                        && ItemStack.isSameItemSameComponents(offer.getCostB(), secondCost)
                        && (payouts == null ? retainUnknownPayout : payouts.contains(offer.getResult())));
    }

    @Unique
    private static @Nullable Set<ItemStack> astralDice$possiblePayouts(VillagerTradeTemplateAccess trade) {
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
                    || modifier instanceof ApplyBonusCount || modifier instanceof EnchantedCountIncreaseFunction)) {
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
    private static ItemStack astralDice$costTemplate(TradeCost cost) {
        return new ItemStack(cost.item(), 1, cost.components().asPatch());
    }
}
