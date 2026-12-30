package com.merlinkitsune.astral_dice.platform;


import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import java.util.List;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import net.minecraft.server.level.ServerPlayer;
import com.merlinkitsune.starengine.api.astral.combat.AttackPowerModifier;
import com.merlinkitsune.starengine.api.astral.combat.DefensePowerModifier;
import com.merlinkitsune.starengine.api.astral.combat.DiceCombatFactor;
import com.merlinkitsune.starengine.api.astral.combat.ExtraDamageModifier;
import com.merlinkitsune.starengine.api.astral.combat.SpellDamageModifier;
import com.merlinkitsune.starengine.api.astral.combat.VictimDamageModifier;
import com.merlinkitsune.starengine.api.astral.playerlike.PlayerLikeHandler;
import com.merlinkitsune.astral_dice.combat.CombatApiAdapters;
import com.merlinkitsune.astral_dice.apiimpl.PlayerLikeTargetsAdapter;
import com.merlinkitsune.astral_dice.config.ModCommonConfig;
import com.merlinkitsune.astral_dice.economy.StarCoinCurrency;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.astral_dice.event.AstralEventDispatcher;
import com.merlinkitsune.astral_dice.event.AstralEventRegistry;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import com.merlinkitsune.starengine.api.astral.data.SignProgressView;
import net.minecraft.world.item.ItemStack;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.registries.DeferredHolder;

/** neoforge 平台实现（2026-11-18 门面桥接：类玩家注册 / 立牌激活 / 骰子祝福）。 */
public final class NeoForgeAstralDicePlatform implements AstralDicePlatform {
    @Override
    public float outgoingFlatDamage(LivingEntity attacker, LivingEntity target) {
        return com.merlinkitsune.astral_dice.item.sign.EmaSignItem.giftDamageBonus(attacker)
                + com.merlinkitsune.astral_dice.item.sign.HiroSignItem.markedDamageBonus(attacker, target);
    }

    @Override
    public String id() {
        return "neoforge";
    }

    @Override
    public void registerPlayerLike(String namespace, String path, PlayerLikeHandler handler) {
        PlayerLikeTargets.register(ResourceLocation.fromNamespaceAndPath(namespace, path), new PlayerLikeTargetsAdapter(handler));
    }

    @Override
    public boolean activateSign(ItemStack stack, LivingEntity holder) {
        if (stack == null || holder == null) {
            return false;
        }
        return stack.getItem() instanceof BaseSignItem sign && sign.activateFor(holder);
    }

    public static SignProgressView signProgress(ItemStack stack) {
        int level = SignLevelUpgrade.level(stack);
        if (level < 0) return null;
        SignLevelUpgrade.Cost cost = SignLevelUpgrade.nextCost(level);
        SignProgressView.UpgradeCost next = cost == null ? null : new SignProgressView.UpgradeCost(
                cost.experienceLevels(), cost.starCoins(), cost.catalystId(), cost.catalystCount());
        return new SignProgressView(level, SignLevelUpgrade.MAX_LEVEL, next);
    }

    @Override
    public int signLevel(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SIGN_LEVEL.get(), 0);
    }

    @Override
    public void setSignLevel(ItemStack stack, int level) {
        stack.set(ModDataComponents.SIGN_LEVEL.get(), level);
    }

    @Override
    public boolean signShopRefreshPending(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SIGN_SHOP_REFRESH_PENDING.get(), false);
    }

    @Override
    public void setSignShopRefreshPending(ItemStack stack, boolean pending) {
        if (pending) {
            stack.set(ModDataComponents.SIGN_SHOP_REFRESH_PENDING.get(), true);
        } else {
            stack.remove(ModDataComponents.SIGN_SHOP_REFRESH_PENDING.get());
        }
    }

    @Override
    public boolean signAwakened(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.SIGN_AWAKENED.get(), false);
    }

    @Override
    public void markSignAwakened(ItemStack stack) {
        stack.set(ModDataComponents.SIGN_AWAKENED.get(), true);
    }

    @Override
    public List<String> unlockedSignPotentials(Player player) {
        return player.getData(ModAttachments.UNLOCKED_SIGN_POTENTIALS.get());
    }

    @Override
    public void setUnlockedSignPotentials(Player player, List<String> signs) {
        player.setData(ModAttachments.UNLOCKED_SIGN_POTENTIALS.get(), signs);
    }

    @Override
    public boolean isTaggedDiceCombatant(LivingEntity entity) {
        return com.merlinkitsune.astral_dice.combat.DiceCombatEvents.isTaggedDiceCombatant(entity);
    }

    @Override
    public ItemStack findActiveSign(Player player, Predicate<ItemStack> matches) {
        return findActiveSign((LivingEntity) player, matches);
    }

    @Override
    public ItemStack findActiveSign(LivingEntity holder, Predicate<ItemStack> matches) {
        ItemStack found = com.merlinkitsune.astral_dice.item.sign.SignEquipCheck.findActiveSign(holder, matches);
        return found.isEmpty() ? ItemStack.EMPTY : found.copy();
    }

    @Override
    public com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade.StatBonuses signPassiveSkillBonuses(
            ItemStack stack, Player player, boolean equipped) {
        return com.merlinkitsune.astral_dice.item.sign.SignPassiveStatSummary.bonuses(stack, player, equipped);
    }

    @Override
    public boolean hasDiceBlessing(LivingEntity entity) {
        return entity != null && entity.hasEffect(ModEffects.DICE_BLESSING);
    }

    @Override
    public AppliedStone prepareCardForEquipment(LivingEntity owner, AppliedStone card) {
        return card.onEquipment(!CardRegistry.isDefense(card.type()) && hasDiceBlessing(owner));
    }

    // ------------------------------------------------------ B2 战斗注册口

    @Override
    public void registerAttackModifier(AttackPowerModifier modifier) {
        CombatApiAdapters.registerAttackModifier(modifier);
    }

    @Override
    public void registerDefenseModifier(DefensePowerModifier modifier) {
        CombatApiAdapters.registerDefenseModifier(modifier);
    }

    @Override
    public void registerExtraDamageModifier(ExtraDamageModifier modifier) {
        CombatApiAdapters.registerExtraDamageModifier(modifier);
    }

    @Override
    public void registerVictimDamageModifier(VictimDamageModifier modifier) {
        CombatApiAdapters.registerVictimDamageModifier(modifier);
    }

    @Override
    public void registerDiceCombatFactor(DiceCombatFactor modifier) {
        CombatApiAdapters.registerDiceCombatFactor(modifier);
    }

    @Override
    public void registerSpellDamageModifier(SpellDamageModifier modifier) {
        CombatApiAdapters.registerSpellDamageModifier(modifier);
    }

    // ------------------------------------------------------------- B3 效果 / 星界事件

    @Override
    public int astralEffectLevel(LivingEntity entity, String effectId) {
        Holder<MobEffect> holder = astralEffectHolder(effectId);
        MobEffectInstance instance = entity == null || holder == null ? null : entity.getEffect(holder);
        return instance == null ? 0 : instance.getAmplifier() + 1;
    }

    @Override
    public int astralEffectRemainingTicks(LivingEntity entity, String effectId) {
        Holder<MobEffect> holder = astralEffectHolder(effectId);
        MobEffectInstance instance = entity == null || holder == null ? null : entity.getEffect(holder);
        return instance == null ? 0 : instance.getDuration();
    }

    @Override
    public boolean applyAstralEffect(LivingEntity entity, String effectId, int durationTicks, int amplifier) {
        Holder<MobEffect> holder = astralEffectHolder(effectId);
        if (entity == null || holder == null || durationTicks <= 0) {
            return false;
        }
        entity.addEffect(new MobEffectInstance(holder, durationTicks, amplifier, false, false, true));
        return true;
    }

    @Override
    public Set<String> astralEffectIds() {
        Set<String> ids = new LinkedHashSet<>();
        for (DeferredHolder<MobEffect, ? extends MobEffect> holder : ModEffects.ALL) {
            ids.add(holder.getId().toString());
        }
        return ids;
    }

    @Override
    public AstralEvent findAstralEvent(String eventId) {
        ResourceLocation id = ResourceLocation.tryParse(eventId);
        return id == null ? null : AstralEventRegistry.get(id).orElse(null);
    }

    @Override
    public boolean triggerAstralEvent(Player triggerer, Player tierOwner, String eventId, AstralEventTrigger source) {
        ResourceLocation id = ResourceLocation.tryParse(eventId);
        if (triggerer == null || id == null) {
            return false;
        }
        AstralEventTrigger effective = source == null ? AstralEventTrigger.CUSTOM : source;
        return tierOwner == null
                ? AstralEventDispatcher.trigger(triggerer, id, effective)
                : AstralEventDispatcher.trigger(triggerer, tierOwner, id, effective);
    }

    @SuppressWarnings("unchecked")
    private static Holder<MobEffect> astralEffectHolder(String effectId) {
        ResourceLocation id = ResourceLocation.tryParse(effectId);
        if (id == null) {
            return null;
        }
        for (DeferredHolder<MobEffect, ? extends MobEffect> candidate : ModEffects.ALL) {
            if (candidate.getId().equals(id)) {
                return (Holder<MobEffect>) (Holder<?>) candidate;
            }
        }
        return null;
    }

    // ------------------------------------------------------------- B4 经济识别 / 发放 / 配置只读

    @Override
    public long starCoinValue(ItemStack stack) {
        return StarCoinCurrency.valueOf(stack);
    }

    @Override
    public long depositCarriedStarCoins(Player player) {
        return StarCoinCurrency.depositAllFromInventory(player);
    }

    @Override
    public boolean giveItemToPlayer(Player player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty() || player.level().isClientSide()) {
            return false;
        }
        ResourceConversion.giveItem(player, stack);
        return true;
    }

    @Override
    public void grantSignUpgradeShopRefreshes(Player player, int count) {
        if (player instanceof ServerPlayer serverPlayer) {
            ChipShopState state = ChipShopState.get(serverPlayer);
            ChipShopState.store(serverPlayer, state.withUpgradeRefreshesGranted(count));
        }
    }

    @Override
    public boolean walletFeatureEnabled() {
        return StarCoinCurrency.isWalletEnabled();
    }

    @Override
    public boolean autoDepositOnObtain() {
        return StarCoinCurrency.isAutoDepositEnabled();
    }

    @Override
    public int actionBarDurationTicks() {
        return ModCommonConfig.ACTIONBAR_DURATION_TICKS;
    }

    @Override
    public int actionBarFadeTicks() {
        return ModCommonConfig.ACTIONBAR_FADE_TICKS;
    }

    // ------------------------------------------------------------- B5 客户端面 / 界面入口

    @Override
    public boolean openCardInventory(ServerPlayer player) {
        return ModMenuTypes.openCardInventory(player);
    }

    @Override
    public net.minecraft.world.item.Rarity astralRarity(int tier) {
        return switch (tier) {
            case 1 -> com.merlinkitsune.astral_dice.item.AstralRarities.rare();
            case 2 -> com.merlinkitsune.astral_dice.item.AstralRarities.epic();
            case 3 -> com.merlinkitsune.astral_dice.item.AstralRarities.legendary();
            case 4 -> com.merlinkitsune.astral_dice.item.AstralRarities.pinnacle();
            case 5 -> com.merlinkitsune.astral_dice.item.AstralRarities.bizarre();
            default -> net.minecraft.world.item.Rarity.COMMON;
        };
    }

    @Override
    public boolean reducePlayerSignCooldown(Player player, double fraction) {
        if (player == null || player.level().isClientSide() || !Double.isFinite(fraction) || fraction <= 0.0D) {
            return false;
        }
        double clamped = Math.min(1.0D, fraction);
        BaseSignItem.tickSignActiveLock(player);
        long now = player.level().getGameTime();
        long maxCooldown = ModAttachments.getSignActiveMaxCooldown(player);
        if (maxCooldown <= 0L) {
            maxCooldown = BaseSignItem.equippedActiveCooldownTicks(player);
        }
        if (maxCooldown <= 0L) return false;
        long reduction = Math.max(1L, Math.round(maxCooldown * clamped));
        if (BaseSignItem.isSignActiveLocked(player)) {
            ModAttachments.addSignActiveReductionPool(player, reduction);
            return true;
        }
        long cdEnd = ModAttachments.getSignActiveCooldownEnd(player);
        if (cdEnd > now) {
            ModAttachments.setSignActiveCooldownEnd(player, Math.max(now, cdEnd - reduction));
            return true;
        }
        return false;
    }

    @Override
    public com.merlinkitsune.starengine.api.astral.combat.OwnerCombatSnapshot combatBonusSnapshot(Player owner) {
        return com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.combatBonusSnapshot(owner);
    }

    @Override
    public boolean isCombatSnapshotActive() {
        return com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.isSnapshotActive();
    }

    @Override
    public void setTransientAttackBonus(LivingEntity entity, String key, int points) {
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setAttackPowerBonus(entity, key, points);
    }

    @Override
    public void setTransientDefenseBonus(LivingEntity entity, String key, int points) {
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(entity, key, points);
    }

    @Override
    public void onAddonDiceEquip(LivingEntity holder, ItemStack prevStack, ItemStack stack) {
        com.merlinkitsune.astral_dice.item.dice.DiceCurioItem.handleAddonEquip(holder, prevStack, stack);
    }

    @Override
    public void onAddonDiceUnequip(LivingEntity holder, ItemStack newStack, ItemStack stack) {
        com.merlinkitsune.astral_dice.item.dice.DiceCurioItem.handleAddonUnequip(holder, newStack, stack);
    }

    @Override
    public void onAddonDiceTick(LivingEntity holder, ItemStack stack) {
        com.merlinkitsune.astral_dice.item.dice.DiceCurioItem.handleAddonTick(holder, stack);
    }

    @Override
    public boolean tryAutoEquipDice(Player player, ItemStack stack) {
        return com.merlinkitsune.astral_dice.item.dice.DiceCurioItem.tryAutoEquipDice(player, stack);
    }

    @Override
    public boolean triggerCompanionWarp(LivingEntity companion, Player owner,
                                        boolean causedByOwnerFollow, boolean usesPortalCooldown) {
        return com.merlinkitsune.astral_dice.item.chip.WarpEngineChipItem.triggerCompanionWarp(
                companion, owner, causedByOwnerFollow, usesPortalCooldown);
    }
}

