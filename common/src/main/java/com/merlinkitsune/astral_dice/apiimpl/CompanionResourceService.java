package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ChargeEffect;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.MaidHealing;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.astral_dice.shop.CardShopMenu;
import com.merlinkitsune.astral_dice.shop.StarlightExchange;
import com.merlinkitsune.starengine.api.astral.CompanionResources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

final class CompanionResourceService implements CompanionResources {
    static final CompanionResourceService INSTANCE = new CompanionResourceService();
    private CompanionResourceService() {}

    private static boolean supported(LivingEntity actor) {
        return ActorAuthority.registered(actor) || ActorAuthority.companion(actor);
    }

    @Override public Layers layers(LivingEntity actor) {
        if (!supported(actor)) throw new IllegalArgumentException("Expected a loaded non-player actor");
        return new Layers(ModAttachments.getHealingPoints(actor), ModAttachments.getHealingTimerEnd(actor),
                StarLightManager.get(actor), ChargeEffect.getStacks(actor));
    }

    @Override public int add(LivingEntity actor, Layer layer, int amount) {
        if (amount <= 0 || !supported(actor)) return 0;
        return switch (layer) {
            case HEALING -> {
                int before = ModAttachments.getHealingPoints(actor);
                MaidHealing.add(actor, amount);
                yield ModAttachments.getHealingPoints(actor) - before;
            }
            case STARLIGHT -> {
                int before = StarLightManager.get(actor);
                yield StarLightManager.add(actor, amount) - before;
            }
            case CHARGE -> {
                int before = ChargeEffect.getStacks(actor);
                yield ChargeEffect.addStacks(actor, amount) - before;
            }
        };
    }

    @Override public int spend(LivingEntity actor, Layer layer, int amount) {
        if (amount <= 0 || !supported(actor)) return 0;
        return switch (layer) {
            case HEALING -> {
                int before = ModAttachments.getHealingPoints(actor);
                int spent = Math.min(before, amount);
                if (spent > 0) {
                    ModAttachments.setHealingPoints(actor, before - spent);
                    if (before == spent) ModAttachments.setHealingTimerEnd(actor, 0);
                    HealingManager.updateEffect(actor);
                }
                yield spent;
            }
            case STARLIGHT -> StarLightManager.spend(actor, amount);
            case CHARGE -> ChargeEffect.consume(actor, amount);
        };
    }

    @Override public void setTokenBudget(ServerPlayer owner, int remaining) {
        TokenWallet.companionBudget(owner, remaining);
    }
    @Override public int tokenBudget(ServerPlayer owner) { return TokenWallet.companionBudget(owner); }
    @Override public Optional<Tokens> tokens(LivingEntity actor) { return TokenWallet.companionBalance(actor); }
    @Override public int earnTokens(LivingEntity actor, int amount) {
        return TokenWallet.creditCompanion(actor, amount);
    }
    @Override public boolean canEnhance(LivingEntity actor, Enhancement kind) {
        return TokenWallet.canEnhanceCompanion(actor, kind);
    }
    @Override public boolean enhance(LivingEntity actor, Enhancement kind, BooleanSupplier action) {
        return TokenWallet.enhanceCompanion(actor, kind, action);
    }
    @Override public Optional<Quote> quote(ServerPlayer owner, List<? extends LivingEntity> selected) {
        return StarlightExchange.quote(owner, selected);
    }
    @Override public boolean exchange(ServerPlayer owner, List<? extends LivingEntity> selected, Quote quote) {
        return ActorAuthority.live(owner) && owner.containerMenu instanceof CardShopMenu shop
                && shop.exchangeSelected(owner, selected, quote);
    }
}
