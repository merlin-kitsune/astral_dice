package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.entity.AbstractMotorcycle;
import com.merlinkitsune.astral_dice.event.EventAnimationLock;
import com.merlinkitsune.astral_dice.event.EventChoiceManager;
import com.merlinkitsune.astral_dice.target.ListTargetSelectionManager;
import com.merlinkitsune.astral_dice.target.TargetSelectionManager;
import com.merlinkitsune.astral_dice.item.sign.ParunanSignItem;
import com.merlinkitsune.astral_dice.shop.CardShopMenu;
import com.merlinkitsune.astral_dice.shop.CardShopOpener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.card.ActorCardRound;
import com.merlinkitsune.astral_dice.item.card.ActorCards;
import com.merlinkitsune.astral_dice.item.card.AddonCardRegistry;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Consumer;
import java.util.concurrent.CopyOnWriteArrayList;
import com.merlinkitsune.astral_dice.item.sign.ActorSigns;
import com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry;
import com.merlinkitsune.astral_dice.item.sign.AlSignItem;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;
import com.merlinkitsune.astral_dice.item.sign.InkShadowSignItem;
import com.merlinkitsune.astral_dice.item.sign.InkShadowSignManager;
import com.merlinkitsune.astral_dice.item.sign.JillSignItem;
import com.merlinkitsune.astral_dice.item.sign.LukaRide;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignChoiceSessions;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.SignPlans;
import com.merlinkitsune.astral_dice.item.sign.SherrySignItem;
import com.merlinkitsune.astral_dice.shop.ShopCardChoiceMenu;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.EntityActions;
import com.merlinkitsune.starengine.api.astral.card.AddonEffectCardSpec;
import com.merlinkitsune.starengine.api.astral.choice.CardChoiceType;
import com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** The inventory and target checks run again at commit, even immediately after a successful preview. */
public final class EntityActionService implements EntityActions {
    public static final EntityActionService INSTANCE = new EntityActionService();
    private static final int OWNER_SHOP_RANGE = 16;
    private final Set<LivingEntity> executing = Collections.newSetFromMap(new IdentityHashMap<>());
    private final CopyOnWriteArrayList<Consumer<Commit>> listeners = new CopyOnWriteArrayList<>();
    private EntityActionService() {}

    @Override public Runnable observe(Consumer<Commit> listener) {
        java.util.Objects.requireNonNull(listener);
        Consumer<Commit> handle = listener::accept;
        listeners.add(handle);
        return () -> listeners.remove(handle);
    }

    private Result publish(Kind kind, LivingEntity actor, String item, Target target, Result result) {
        if (result.committed()) {
            if (kind == Kind.SIGN) {
                com.merlinkitsune.astral_dice.item.sign.SignActivationBus.fire(actor, BaseSignItem.equippedSignStack(actor));
            }
            if (!listeners.isEmpty()) {
                var event = new Commit(kind, actor, item, target, result);
                for (var listener : listeners) {
                    try {
                        listener.accept(event);
                    } catch (RuntimeException failure) {
                        org.slf4j.LoggerFactory.getLogger(EntityActionService.class).error("Action observer failed", failure);
                    }
                }
            }
        }
        return result;
    }

    @Override public Optional<Combat> combat(LivingEntity actor, LivingEntity target) {
        if (!ActorAuthority.registered(actor) || !ActorAuthority.live(target) || actor.level() != target.level()
                || target == actor) return Optional.empty();
        return Optional.of(new Combat(DiceCombatEvents.isEquipmentCombatant(actor), CurioSlotUtil.hasDiceEquipped(actor),
                DiceCombatEvents.isMeleeWeaponAttack(actor), AstralDicePlatforms.get().hasDiceBlessing(actor),
                DiceCombatEvents.isBlessingTarget(target, actor), ActorTargets.mayDamage(actor, target)));
    }

    @Override public Result previewEquip(LivingEntity actor, ItemStack card) { return mount(actor, card, false); }
    @Override public Result equip(LivingEntity actor, ItemStack card) { return mount(actor, card, true); }

    private Result mount(LivingEntity actor, ItemStack card, boolean commit) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            var handler = PlayerLikeTargets.find(actor);
            if (handler == null) return result(Reason.NOT_REGISTERED);
            if (InkShadowSignManager.hasPending(actor)) return result(Reason.REJECTED);
            if (card == null || card.isEmpty() || CardRegistry.itemToType(card) == null)
                return result(Reason.UNSUPPORTED);
            if (!handler.ownsStack(actor, card) || ActorCards.isExclusiveToOther(actor, card))
                return result(Reason.NOT_OWNED);
            if (TemporaryCardUtil.isTemporary(card) && !TemporaryCardUtil.isUsableByActor(actor, card))
                return result(Reason.NOT_OWNED);
            ItemStack dice = TemporaryCardUtil.findEquippedDice(actor);
            if (dice.isEmpty()) return result(Reason.MISSING_DICE);
            if (!DiceCardLoadout.equipInternal(dice, card, actor, !commit)) return result(Reason.LIMIT);
            if (!commit) return result(Reason.READY);
            var item = BuiltInRegistries.ITEM.getKey(card.getItem()).toString();
            card.shrink(1);
            ActorAuthority.changed(handler, actor);
            return publish(Kind.EQUIP_CARD, actor, item, Target.NONE, new Result(Reason.APPLIED, 0, 1));
        } finally {
            executing.remove(actor);
        }
    }

    @Override public Optional<Ability> describe(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Optional.empty();
        // Discovery only. The dedicated owner request below checks the actual player and UI state.
        if (stack.getItem() instanceof ParunanSignItem)
            return Optional.of(new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER), false, OWNER_SHOP_RANGE));
        if (stack.getItem() instanceof BaseSignItem sign)
            return Optional.ofNullable(ActorSigns.describe(sign));
        AddonSignSpec addonSign = AddonSignRegistry.find(stack);
        if (addonSign != null) return Optional.of(addonSign.ability());
        Ability nativeCard = ActorCards.describe(stack);
        if (nativeCard != null) return Optional.of(nativeCard);
        AddonEffectCardSpec addonCard = AddonCardRegistry.findEffect(stack);
        return addonCard == null ? Optional.empty() : Optional.of(AddonCardRegistry.abilityOf(addonCard));
    }

    @Override public Optional<Ability> describe(LivingEntity actor, ItemStack stack) {
        return ActorAuthority.registered(actor) ? describe(stack).map(base -> adjusted(actor, stack, base)) : Optional.empty();
    }

    private static Ability adjusted(LivingEntity actor, ItemStack stack, Ability base) {
        if (base.aim() != Aim.ENTITY || stack.getItem() instanceof ParunanSignItem) return base;
        if (stack.getItem() instanceof com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem card) {
            double range = com.merlinkitsune.astral_dice.target.SelectorRangeModifiers.applyCard(actor,
                    card.selectorActionId(), base.range());
            return new Ability(base.aim(), base.selector(), base.allowSelf(), range);
        }
        if (stack.getItem() instanceof BaseSignItem sign) {
            return ActorSigns.adjusted(actor, sign, base);
        }
        return base;
    }

    @Override public boolean matches(TargetType type, LivingEntity actor, LivingEntity target, boolean self) {
        return type != null && ActorAuthority.registered(actor) && ActorTargets.matches(type, actor, target, self);
    }

    @Override public Optional<CardCycle> cardCycle(LivingEntity actor) {
        return ActorAuthority.registered(actor) ? Optional.of(ActorCards.cycle(actor)) : Optional.empty();
    }

    @Override public Result previewSign(LivingEntity actor, ItemStack stack, Target target) {
        return request(actor, stack, target, true, false);
    }

    @Override public Result activateSign(LivingEntity actor, ItemStack stack, Target target) {
        return request(actor, stack, target, true, true);
    }

    @Override public Result previewCard(LivingEntity actor, ItemStack stack, Target target) {
        return request(actor, stack, target, false, false);
    }

    @Override public Result useCard(LivingEntity actor, ItemStack stack, Target target) {
        return request(actor, stack, target, false, true);
    }

    @Override public Optional<CardRequirement> cardRequirement(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Optional.empty();
        if (stack.getItem() instanceof JillSignItem) {
            return Optional.of(new CardRequirement(3, 3, CardChoiceType.ANY));
        }
        if (stack.getItem() instanceof AlSignItem) {
            return Optional.of(new CardRequirement(1, 3, CardChoiceType.ANY));
        }
        return Optional.empty();
    }

    /** Pure quantity checker shared with offline unit tests (duplicate stack identity counts must fit available count). */
    public static <T> boolean fitsCardCounts(int minCards, int maxCards, List<T> entries,
                                             java.util.function.ToIntFunction<T> availableCount) {
        if (entries == null || entries.size() < minCards || entries.size() > maxCards) return false;
        IdentityHashMap<T, Integer> needed = new IdentityHashMap<>();
        for (T entry : entries) {
            if (entry == null) return false;
            int count = needed.merge(entry, 1, Integer::sum);
            if (count > availableCount.applyAsInt(entry)) return false;
        }
        return true;
    }

    @Override public Result previewSignWithCards(LivingEntity actor, ItemStack equipped, Target target, List<ItemStack> cards) {
        return requestWithCards(actor, equipped, target, cards, false);
    }

    @Override public Result activateSignWithCards(LivingEntity actor, ItemStack equipped, Target target, List<ItemStack> cards) {
        return requestWithCards(actor, equipped, target, cards, true);
    }

    @Override public Set<Aim> signAims(LivingEntity actor, ItemStack stack) {
        if (ActorAuthority.registered(actor) && stack != null && !stack.isEmpty()
                && stack.getItem() instanceof SherrySignItem) return Set.of(Aim.SELF, Aim.BLOCK);
        return EntityActions.super.signAims(actor, stack);
    }

    private static Reason planCheck(ServerPlayer owner, LivingEntity actor, ItemStack stack, Target target) {
        if (owner == null || ActorAuthority.owner(actor) != owner || owner.level() != actor.level())
            return Reason.NOT_OWNED;
        Reason equipment = checkEquipped(actor, stack, PlayerLikeTargets.find(actor));
        if (equipment != Reason.READY) return equipment;
        if (target == null) return Reason.TARGET_REQUIRED;
        var sign = (BaseSignItem) stack.getItem();
        if (sign instanceof SherrySignItem)
            return ActorTargets.throwSite(actor, target, SherrySignItem.AIM_MIN_DISTANCE, SherrySignItem.AIM_MAX_DISTANCE);
        var ability = ActorSigns.describe(sign);
        if (ability == null) return Reason.UNSUPPORTED;
        return ActorTargets.check(actor, target, adjusted(actor, stack, ability));
    }

    @Override public SignPlan previewSignPlan(ServerPlayer owner, LivingEntity actor, ItemStack sign, Target target) {
        return plan(owner, actor, sign, target, false);
    }

    @Override public SignPlan prepareSignPlan(ServerPlayer owner, LivingEntity actor, ItemStack sign, Target target) {
        return plan(owner, actor, sign, target, true);
    }

    private SignPlan plan(ServerPlayer owner, LivingEntity actor, ItemStack sign, Target target, boolean prepare) {
        if (!ActorAuthority.registered(actor)) return SignPlan.rejected(result(Reason.INVALID_ACTOR));
        if (!executing.add(actor)) return SignPlan.rejected(result(Reason.BUSY));
        try {
            if (prepare && owner != null && ActorAuthority.owner(actor) == owner) SignPlans.clear(actor.getUUID());
            var reason = planCheck(owner, actor, sign, target);
            if (reason != Reason.READY) return SignPlan.rejected(result(reason));
            return SignPlans.inspect(owner, actor, sign, target, prepare);
        } finally {
            executing.remove(actor);
        }
    }

    @Override public boolean discardSignPlan(ServerPlayer owner, LivingEntity actor, long token) {
        return ActorAuthority.live(actor) && SignPlans.take(owner, actor, token) != null;
    }

    @Override public Result confirmSignPlan(ServerPlayer owner, LivingEntity actor, long token) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            var order = SignPlans.take(owner, actor, token);
            if (order == null) return result(Reason.REJECTED);
            var reason = planCheck(owner, actor, order.sign(), order.target());
            if (reason != Reason.READY) return result(reason);
            String id = BuiltInRegistries.ITEM.getKey(order.sign().getItem()).toString();
            return publish(Kind.SIGN, actor, id, order.target(), order.execute());
        } finally {
            executing.remove(actor);
        }
    }

    private static Reason checkEquipped(LivingEntity actor, ItemStack equipped, PlayerLikeTargets.Handler handler) {
        if (handler == null) return Reason.NOT_REGISTERED;
        if (equipped == null || equipped.isEmpty()) return Reason.WRONG_EQUIPMENT;
        if (!CurioSlotUtil.hasDiceEquipped(actor)) return Reason.MISSING_DICE;
        if (!(equipped.getItem() instanceof BaseSignItem sign)
                || !PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                || BaseSignItem.equippedSignStack(actor) != equipped
                || SignEquipCheck.findActiveSign(actor, sign) != equipped) return Reason.WRONG_EQUIPMENT;
        return InkShadowSignManager.hasPending(actor) ? Reason.REJECTED : Reason.READY;
    }

    private static Reason checkMaterial(LivingEntity actor, PlayerLikeTargets.Handler handler,
                                        CardRequirement req, ItemStack card) {
        if (req == null || card == null || card.isEmpty() || !req.type().matches(card)
                || TemporaryCardUtil.isTemporary(card)) return Reason.UNSUPPORTED;
        if (!handler.ownsStack(actor, card) || ActorCards.isExclusiveToOther(actor, card)) return Reason.NOT_OWNED;
        return Reason.READY;
    }

    @Override public Result previewSignMaterial(LivingEntity actor, ItemStack equipped, ItemStack live) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            var handler = PlayerLikeTargets.find(actor);
            Reason equipment = checkEquipped(actor, equipped, handler);
            if (equipment != Reason.READY) return result(equipment);
            return result(checkMaterial(actor, handler, cardRequirement(equipped).orElse(null), live));
        } finally {
            executing.remove(actor);
        }
    }

    @Override public Optional<PendingGate> pendingGate(LivingEntity actor) {
        if (!hasPendingSign(actor)) return Optional.empty();
        int left = InkShadowSignManager.pendingRemainingTicks(actor);
        String dimension = ModAttachments.getInkShadowPendingDim(actor);
        long packed = ModAttachments.getInkShadowPendingPos(actor);
        if (left <= 0 || dimension.isBlank() || packed == Long.MIN_VALUE) return Optional.empty();
        return Optional.of(new PendingGate(dimension, BlockPos.of(packed), left));
    }

    @Override public Result previewOwnerShop(LivingEntity actor, ItemStack equipped, ServerPlayer owner) {
        return ownerShop(actor, equipped, owner, false);
    }

    @Override public Result openOwnerShop(LivingEntity actor, ItemStack equipped, ServerPlayer owner) {
        return ownerShop(actor, equipped, owner, true);
    }

    private Result ownerShop(LivingEntity actor, ItemStack equipped, ServerPlayer owner, boolean commit) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            Reason equipment = checkEquipped(actor, equipped, PlayerLikeTargets.find(actor));
            if (equipment != Reason.READY) return result(equipment);
            if (!(equipped.getItem() instanceof ParunanSignItem sign)) return result(Reason.UNSUPPORTED);
            if (owner == null || ActorAuthority.owner(actor) != owner || actor.level() != owner.level())
                return result(Reason.INVALID_TARGET);
            if (actor.distanceToSqr(owner) > OWNER_SHOP_RANGE * OWNER_SHOP_RANGE) return result(Reason.OUT_OF_RANGE);
            if (owner.containerMenu != owner.inventoryMenu || EventAnimationLock.isAnimating(owner)
                    || EventChoiceManager.isChoosing(owner) || TargetSelectionManager.isSelectingByKey(owner)
                    || ListTargetSelectionManager.isSelecting(owner)) return result(Reason.BUSY);
            long left = ActorSigns.remaining(actor, sign);
            if (left > 0) return new Result(Reason.COOLDOWN, left, 0);
            if (!commit) return result(Reason.READY);
            // Never grant the player's active-skill bonus for a companion's cast.
            CardShopOpener.open(owner);
            if (!(owner.containerMenu instanceof CardShopMenu)) return result(Reason.REJECTED);
            long cooldown = ActorSigns.startCooldown(actor, sign);
            return publish(Kind.SIGN, actor, BuiltInRegistries.ITEM.getKey(sign).toString(),
                    Target.at(owner), new Result(Reason.APPLIED, cooldown, 0));
        } finally {
            executing.remove(actor);
        }
    }

    private Result requestWithCards(LivingEntity actor, ItemStack equipped, Target target,
                                    List<ItemStack> cards, boolean commit) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            var handler = PlayerLikeTargets.find(actor);
            Reason equipment = checkEquipped(actor, equipped, handler);
            if (equipment != Reason.READY) return result(equipment);
            BaseSignItem baseSign = (BaseSignItem) equipped.getItem();
            var req = cardRequirement(equipped).orElse(null);
            if (req == null) return result(Reason.UNSUPPORTED);
            Ability ability = ActorSigns.describe(baseSign);
            if (ability == null) return result(Reason.UNSUPPORTED);
            Reason targetCheck = ActorTargets.check(actor, target, adjusted(actor, equipped, ability));
            if (targetCheck != Reason.READY) return result(targetCheck);
            if (cards == null || cards.size() < req.minCards() || cards.size() > req.maxCards()) {
                return result(Reason.LIMIT);
            }
            for (ItemStack card : cards) {
                Reason material = checkMaterial(actor, handler, req, card);
                if (material != Reason.READY) return result(material);
            }
            if (!fitsCardCounts(req.minCards(), req.maxCards(), cards, ItemStack::getCount)) {
                return result(Reason.NOT_OWNED);
            }
            if (!commit) {
                return ActorSigns.runWithCards(actor, equipped, target, cards, false, null);
            }
            Runnable consumeCards = () -> {
                for (ItemStack card : cards) {
                    card.shrink(1);
                }
                ActorAuthority.changed(handler, actor);
            };
            Result outcome = ActorSigns.runWithCards(actor, equipped, target, cards, true, consumeCards);
            if (!outcome.committed()) return outcome;
            String id = BuiltInRegistries.ITEM.getKey(equipped.getItem()).toString();
            return publish(Kind.SIGN, actor, id, target, outcome);
        } finally {
            executing.remove(actor);
        }
    }

    @Override public boolean requiresSignChoice(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof EmaSignItem;
    }

    private Result validateChoiceReady(LivingEntity actor, ItemStack equipped, Target target) {
        if (!PlayerLikeTargets.isPlayerLike(actor)) return result(Reason.NOT_REGISTERED);
        if (equipped == null || equipped.isEmpty()) return result(Reason.WRONG_EQUIPMENT);
        if (!CurioSlotUtil.hasDiceEquipped(actor)) return result(Reason.MISSING_DICE);
        if (!(equipped.getItem() instanceof EmaSignItem emaSign)
                || !PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                || BaseSignItem.equippedSignStack(actor) != equipped
                || SignEquipCheck.findActiveSign(actor, emaSign) != equipped) {
            return result(Reason.WRONG_EQUIPMENT);
        }
        if (InkShadowSignManager.hasPending(actor)) return result(Reason.REJECTED);
        Ability ability = ActorSigns.describe(emaSign);
        if (ability == null) return result(Reason.UNSUPPORTED);
        Reason check = ActorTargets.check(actor, target, adjusted(actor, equipped, ability));
        if (check != Reason.READY) return result(check);
        LivingEntity other = target.entity();
        if (other == null || !EmaSignItem.canTarget(actor, other)) return result(Reason.INVALID_TARGET);
        long left = ActorSigns.remaining(actor, emaSign);
        if (left > 0) return new Result(Reason.COOLDOWN, left, 0);
        if (SignChoiceSessions.hasConflictingOffer(actor.getUUID(), EmaSignItem.SIGN_ID,
                other.getUUID(), actor.level().getGameTime())) {
            return result(Reason.REJECTED);
        }
        if (!ShopCardChoiceMenu.canOfferChoices(actor)) return result(Reason.REJECTED);
        return result(Reason.READY);
    }

    @Override public Result previewSignChoice(LivingEntity actor, ItemStack equipped, Target target) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            return validateChoiceReady(actor, equipped, target);
        } finally {
            executing.remove(actor);
        }
    }

    @Override public Optional<SignChoiceOffer> offerSignChoice(LivingEntity actor, ItemStack equipped, Target target) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return Optional.empty();
        if (!executing.add(actor)) return Optional.empty();
        try {
            if (!validateChoiceReady(actor, equipped, target).ready()) return Optional.empty();
            long now = actor.level().getGameTime();
            return SignChoiceSessions.offer(actor.getUUID(), EmaSignItem.SIGN_ID, target.entity().getUUID(), now,
                    ShopCardChoiceMenu.CHOICE_COUNT, () -> ShopCardChoiceMenu.rollChoices(actor))
                    .map(SignChoiceSessions::toOffer);
        } finally {
            executing.remove(actor);
        }
    }

    @Override public Result chooseSignOption(LivingEntity actor, long token, int index) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            if (!PlayerLikeTargets.isPlayerLike(actor)) return result(Reason.NOT_REGISTERED);
            long now = actor.level().getGameTime();
            var entry = SignChoiceSessions.peekValid(actor.getUUID(), token, now).orElse(null);
            if (entry == null) return result(Reason.REJECTED);
            if (index < 0 || index >= entry.options().size()) return result(Reason.REJECTED);
            if (!CurioSlotUtil.hasDiceEquipped(actor)) {
                SignChoiceSessions.removeIfToken(actor.getUUID(), token);
                return result(Reason.MISSING_DICE);
            }
            if (InkShadowSignManager.hasPending(actor)) return result(Reason.REJECTED);
            ItemStack equipped = BaseSignItem.equippedSignStack(actor);
            if (!(equipped.getItem() instanceof EmaSignItem emaSign)
                    || !EmaSignItem.SIGN_ID.equals(entry.signId())
                    || !PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                    || SignEquipCheck.findActiveSign(actor, emaSign) != equipped) {
                SignChoiceSessions.removeIfToken(actor.getUUID(), token);
                return result(Reason.WRONG_EQUIPMENT);
            }
            long left = ActorSigns.remaining(actor, emaSign);
            if (left > 0) {
                SignChoiceSessions.removeIfToken(actor.getUUID(), token);
                return new Result(Reason.COOLDOWN, left, 0);
            }
            LivingEntity targetEntity = ActorSigns.findTarget(actor, entry.targetId());
            if (targetEntity == null || !ActorAuthority.live(targetEntity) || targetEntity.level() != actor.level()) {
                SignChoiceSessions.removeIfToken(actor.getUUID(), token);
                return result(Reason.INVALID_TARGET);
            }
            Target target = Target.at(targetEntity);
            Ability ability = ActorSigns.describe(emaSign);
            if (ability == null) return result(Reason.UNSUPPORTED);
            Reason targetCheck = ActorTargets.check(actor, target, adjusted(actor, equipped, ability));
            if (targetCheck != Reason.READY) return result(targetCheck);
            if (!EmaSignItem.canTarget(actor, targetEntity)) return result(Reason.INVALID_TARGET);
            var consumed = SignChoiceSessions.removeIfToken(actor.getUUID(), token).orElse(null);
            if (consumed == null) return result(Reason.REJECTED);
            ItemStack chosen = new ItemStack(consumed.options().get(index));
            if (!EmaSignItem.giveGiftForEntity(actor, targetEntity, chosen)) return result(Reason.REJECTED);
            long cd = ActorSigns.startCooldown(actor, emaSign);
            return publish(Kind.SIGN, actor, EmaSignItem.SIGN_ID, target, new Result(Reason.APPLIED, cd, 0));
        } finally {
            executing.remove(actor);
        }
    }

    @Override public boolean cancelSignChoice(LivingEntity actor, long token) {
        if (!ActorAuthority.registered(actor)) return false;
        return SignChoiceSessions.cancel(actor.getUUID(), token, actor.level().getGameTime());
    }

    @Override public boolean hasPendingSign(LivingEntity actor) {
        return ActorAuthority.registered(actor) && InkShadowSignManager.hasPending(actor);
    }

    @Override public boolean cancelPendingSign(LivingEntity actor) {
        if (!ActorAuthority.registered(actor)) return false;
        if (!executing.add(actor)) return false;
        try {
            if (!InkShadowSignManager.hasPending(actor)) return false;
            InkShadowSignManager.voidPortal(actor);
            ActorSigns.unlockInkShadow(actor);
            return true;
        } finally {
            executing.remove(actor);
        }
    }

    @Override public boolean isRidingSignMount(LivingEntity actor) {
        return ActorAuthority.registered(actor) && LukaRide.isRiding(actor);
    }

    @Override public boolean steerSignMount(LivingEntity actor, float forward, float strafe) {
        if (!ActorAuthority.registered(actor)) return false;
        if (!(actor.getVehicle() instanceof AbstractMotorcycle bike) || !bike.isAlive()
                || !bike.isSkillRide() || bike.getControllingPassenger() != actor) {
            return false;
        }
        bike.setAiSteering(forward, strafe, actor.level().getGameTime() + 5L);
        return true;
    }

    @Override public boolean dismountSignMount(LivingEntity actor) {
        if (!ActorAuthority.registered(actor)) return false;
        if (!executing.add(actor)) return false;
        try {
            if (!LukaRide.isRiding(actor)) return false;
            LukaRide.cancel(actor);
            return true;
        } finally {
            executing.remove(actor);
        }
    }

    // Only the old no-target entry may choose a different placement. Never retry a committed action.
    static Target legacyPlacement(Target aimed, Target support, Target below,
                                  java.util.function.Predicate<Target> ready) {
        if (aimed.block() != null && ready.test(aimed)) return aimed;
        if (!support.equals(aimed) && ready.test(support)) return support;
        if (!below.equals(aimed) && !below.equals(support) && ready.test(below)) return below;
        return Target.NONE;
    }

    /** Legacy no-target API. Only the historical Misaki action may infer Mob#getTarget. */
    public boolean legacySign(LivingEntity actor, ItemStack stack) {
        if (!ActorAuthority.registered(actor) || stack == null || stack.isEmpty()) return false;
        ItemStack equipped = BaseSignItem.equippedSignStack(actor);
        if (!equipped.is(stack.getItem())) return false;
        var ability = describe(equipped).orElse(null);
        Target target = Target.NONE;
        if (equipped.getItem() instanceof MisakiSignItem && ability != null
                && ability.selector().orElse(null) == TargetType.ENEMY_OR_RIVAL
                && actor instanceof Mob mob && mob.getTarget() != null) target = Target.at(mob.getTarget());
        if (ability != null && ability.aim() == Aim.BLOCK) {
            var ray = actor.pick(ability.range(), 1.0F, false);
            if (ray instanceof net.minecraft.world.phys.BlockHitResult hit
                    && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                target = Target.at(hit.getBlockPos(), hit.getDirection());
            }
            target = legacyPlacement(target, Target.at(actor.getOnPos(), net.minecraft.core.Direction.UP),
                    Target.at(actor.blockPosition().below(), net.minecraft.core.Direction.UP),
                    candidate -> previewSign(actor, equipped, candidate).ready());
            if (target == Target.NONE) return false;
        }
        return activateSign(actor, equipped, target).committed();
    }

    private Result request(LivingEntity actor, ItemStack stack, Target target, boolean sign, boolean commit) {
        if (!ActorAuthority.live(actor) || actor instanceof Player) return result(Reason.INVALID_ACTOR);
        if (!executing.add(actor)) return result(Reason.BUSY);
        try {
            if (!PlayerLikeTargets.isPlayerLike(actor)) return result(Reason.NOT_REGISTERED);
            if (stack == null || stack.isEmpty()) return result(Reason.WRONG_EQUIPMENT);
            if ((sign || TemporaryCardUtil.isTemporary(stack)) && !CurioSlotUtil.hasDiceEquipped(actor))
                return result(Reason.MISSING_DICE);
            if (sign) {
                if (!(stack.getItem() instanceof BaseSignItem baseSign)) {
                    AddonSignSpec addonSign = AddonSignRegistry.find(stack);
                    if (addonSign == null) return result(Reason.WRONG_EQUIPMENT);
                    if (!PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                            || BaseSignItem.equippedSignStack(actor) != stack
                            || SignEquipCheck.findActiveSign(actor, s -> s == stack) != stack)
                        return result(Reason.WRONG_EQUIPMENT);
                    if (InkShadowSignManager.hasPending(actor)) return result(Reason.REJECTED);
                    Reason targetCheck = ActorTargets.check(actor, target, addonSign.ability());
                    if (targetCheck != Reason.READY) return result(targetCheck);
                    var outcome = runAddonSign(actor, stack, target, addonSign, commit);
                    return commit ? publish(Kind.SIGN, actor, addonSign.itemId(), target, outcome) : outcome;
                }
                if (!PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                        || BaseSignItem.equippedSignStack(actor) != stack
                        || SignEquipCheck.findActiveSign(actor, baseSign) != stack)
                    return result(Reason.WRONG_EQUIPMENT);
                if (InkShadowSignManager.hasPending(actor) && !(baseSign instanceof InkShadowSignItem))
                    return result(Reason.REJECTED);
                if (cardRequirement(stack).isPresent() || requiresSignChoice(stack))
                    return result(Reason.UNSUPPORTED);
            } else {
                if (InkShadowSignManager.hasPending(actor)) return result(Reason.REJECTED);
                if (!PlayerLikeTargets.ownsStack(actor, stack)) return result(Reason.NOT_OWNED);
                if (ActorCards.describe(stack) == null) {
                    AddonEffectCardSpec addonCard = AddonCardRegistry.findEffect(stack);
                    if (addonCard == null) return result(Reason.UNSUPPORTED);
                    Reason targetCheck = ActorTargets.check(actor, target, AddonCardRegistry.abilityOf(addonCard));
                    if (targetCheck != Reason.READY) return result(targetCheck);
                    var outcome = runAddonEffectCard(actor, stack, target, addonCard, commit);
                    return commit ? publish(Kind.EFFECT_CARD, actor, addonCard.itemId(), target, outcome) : outcome;
                }
            }
            Ability ability = sign ? ActorSigns.describe((BaseSignItem) stack.getItem()) : ActorCards.describe(stack);
            if (ability == null) return result(Reason.UNSUPPORTED);
            Reason check = ActorTargets.check(actor, target, adjusted(actor, stack, ability));
            if (check != Reason.READY) return result(check);
            String id = commit ? BuiltInRegistries.ITEM.getKey(stack.getItem()).toString() : "";
            var outcome = sign ? ActorSigns.run(actor, stack, target, commit) : ActorCards.run(actor, stack, target, commit);
            return commit ? publish(sign ? Kind.SIGN : Kind.EFFECT_CARD, actor, id, target, outcome) : outcome;
        } finally {
            executing.remove(actor);
        }
    }

    private static Result runAddonSign(LivingEntity actor, ItemStack stack, Target target,
                                       AddonSignSpec spec, boolean commit) {
        long cdLeft = AddonSignRegistry.cooldownRemaining(actor, spec);
        if (cdLeft > 0) return new Result(Reason.COOLDOWN, cdLeft, 0);
        Result preview = spec.preview().apply(actor, stack, target);
        if (preview == null) return result(Reason.REJECTED);
        if (!preview.ready() || !commit) return preview;
        Result outcome = spec.activate().apply(actor, stack, target);
        if (outcome == null) return result(Reason.REJECTED);
        if (!outcome.committed()) return outcome;
        long cooldown = AddonSignRegistry.startCooldown(actor, spec);
        return new Result(outcome.reason(), Math.max(outcome.remainingTicks(), cooldown), outcome.consumed());
    }

    private static Result runAddonEffectCard(LivingEntity actor, ItemStack stack, Target target,
                                             AddonEffectCardSpec spec, boolean commit) {
        long cdLeft = AddonCardRegistry.effectCooldownRemaining(actor, spec);
        if (cdLeft > 0) return new Result(Reason.COOLDOWN, cdLeft, 0);
        CardCycle before = null;
        if (spec.consumesRoundPlay()) {
            before = ActorCards.cycle(actor);
            if (before.full()) return new Result(Reason.COOLDOWN, before.remainingTicks(), 0);
        }
        Result preview = spec.preview().apply(actor, stack, target);
        if (preview == null) return result(Reason.REJECTED);
        if (!preview.ready() || !commit) return preview;
        var handler = PlayerLikeTargets.find(actor);
        if (handler == null || !handler.ownsStack(actor, stack) || stack.isEmpty()) {
            return result(Reason.NOT_OWNED);
        }
        Result outcome = spec.execute().apply(actor, stack, target);
        if (outcome == null) return result(Reason.REJECTED);
        if (!outcome.committed()) return outcome;
        int consumed = 0;
        if (!stack.isEmpty()) {
            stack.shrink(1);
            consumed = 1;
        }
        long cardCooldown = AddonCardRegistry.startEffectCooldown(actor, spec);
        long roundTicks = 0L;
        if (spec.consumesRoundPlay()) {
            long now = actor.level().getGameTime();
            long deadline = ModAttachments.getEffectCardCooldownEnd(actor);
            if (before.remainingTicks() == 0 && deadline != 0 && deadline <= now) {
                ActorCardRound.resetExpiredRound(actor);
            }
            ModAttachments.setEffectCardPlayCount(actor, before.played() + 1);
            roundTicks = ChargeManager.effectCardCooldownTicks(actor,
                    com.merlinkitsune.astral_dice.item.card.EffectCardPeriod.COOLDOWN_SECONDS * 20L);
            ModAttachments.setEffectCardCooldownEnd(actor, now + roundTicks);
        }
        ActorAuthority.changed(handler, actor);
        return new Result(outcome.reason(),
                Math.max(outcome.remainingTicks(), Math.max(cardCooldown, roundTicks)),
                Math.max(outcome.consumed(), consumed));
    }

    public static Result result(Reason reason) { return new Result(reason, 0, 0); }
}
