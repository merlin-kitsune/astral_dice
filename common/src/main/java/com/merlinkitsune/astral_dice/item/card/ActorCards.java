package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.apiimpl.ActorTargets;
import com.merlinkitsune.astral_dice.combat.DamageCardFxScheduler;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import com.merlinkitsune.astral_dice.event.EventCardService;
import com.merlinkitsune.astral_dice.event.LivingPageFlightScheduler;
import com.merlinkitsune.astral_dice.event.SkillTeleport;
import com.merlinkitsune.astral_dice.item.FriendlyHealing;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.RepulsionPlacement;
import com.merlinkitsune.astral_dice.item.sign.ActorSigns;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.EntityActions.Ability;
import com.merlinkitsune.starengine.api.astral.EntityActions.Aim;
import com.merlinkitsune.starengine.api.astral.EntityActions.CardCycle;
import com.merlinkitsune.starengine.api.astral.EntityActions.Reason;
import com.merlinkitsune.starengine.api.astral.EntityActions.Result;
import com.merlinkitsune.starengine.api.astral.EntityActions.Target;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.target.SelfTargetable;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.Set;

import static com.merlinkitsune.astral_dice.apiimpl.EntityActionService.result;

/** Entity adapter for native effect cards. No synthetic player, simulated keypress or second inventory. */
public final class ActorCards {
    private ActorCards() {}

    private static final Set<Class<?>> SUPPORTED = Set.of(
            EffectCardItem.class, BerserkCardItem.class, UnwaveringCardItem.class, ExpressDeliveryCardItem.class,
            ChocolateCakeCardItem.class, HamburgerCardItem.class, DonutCardItem.class, LuxuryFeastCardItem.class,
            RallyCardItem.class, AssaultChallengeCardItem.class, YouHaveIHaveCardItem.class,
            FightPoisonWithPoisonCardItem.class, FateGuidanceCardItem.class, FuCardItem.class, HuoCardItem.class,
            BarricadeCardItem.class, RepulsionCardItem.class, MonsterLaserCardItem.class, MonsterBrickCardItem.class,
            OrbitalStrikeCardItem.class, DirectionalBlastCardItem.class, LivingPageItem.class);

    public static Ability describe(ItemStack stack) {
        if (!(stack.getItem() instanceof BaseEffectCardItem card) || !SUPPORTED.contains(card.getClass())) return null;
        if (card instanceof BarricadeCardItem || card instanceof RepulsionCardItem)
            return new Ability(Aim.BLOCK, Optional.empty(), false, card instanceof BarricadeCardItem
                    ? BarricadeCardItem.PLACE_REACH : RepulsionPlacement.PLACE_REACH);
        if (card.selectorActionId() == null) return new Ability(Aim.SELF, Optional.empty(), true, 0);
        var action = TargetSelectionRegistry.get(card.selectorActionId());
        if (!(action instanceof SelfTargetable self) || !BaseEffectCardItem.isEffectCardAction(action.id())) return null;
        return new Ability(Aim.ENTITY, Optional.of(action.targetType()), self.allowSelf(), action.radius());
    }

    public static boolean isExclusiveToOther(LivingEntity actor, ItemStack stack) {
        if (actor == null || stack == null || stack.isEmpty()) return false;
        boolean bound = ExclusiveCardUtil.isExclusive(stack)
                || stack.getItem() instanceof BaseEffectCardItem card && card.isExclusive();
        return bound && !ExclusiveCardUtil.ownerOf(stack).orElse(actor.getUUID()).equals(actor.getUUID());
    }

    public static CardCycle cycle(LivingEntity actor) { return ActorCardRound.read(actor); }

    public static Result run(LivingEntity actor, ItemStack stack, Target target, boolean commit) {
        var card = (BaseEffectCardItem) stack.getItem();
        ServerLevel level = (ServerLevel) actor.level();
        var id = actor.getUUID();
        if (card.isExclusive() && !ExclusiveCardUtil.ownerOf(stack).orElse(id).equals(id)) return result(Reason.NOT_OWNED);
        if (!TemporaryCardUtil.isUsableByActor(actor, stack)) return result(Reason.NOT_OWNED);
        LivingEntity other = target.entity() == null ? actor : target.entity();
        if ((card instanceof RallyCardItem || card instanceof DonutCardItem) && !PartyRelations.isSameTeam(actor, other))
            return result(Reason.INVALID_TARGET);
        if (card instanceof YouHaveIHaveCardItem && !(other instanceof ServerPlayer)) return result(Reason.INVALID_TARGET);
        if (card instanceof RepulsionCardItem && (!com.merlinkitsune.astral_dice.item.CurioSlotUtil.hasDiceEquipped(actor)
                || !PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                || !BaseSignItem.equippedSignStack(actor).is(ModItems.LINGLING_SIGN.get())))
            return result(Reason.WRONG_EQUIPMENT);
        if (card.isEffectAtLimit(other)
                || card instanceof ExpressDeliveryCardItem && !ExpressDeliveryCardItem.canApplyTo(other)
                || card instanceof FightPoisonWithPoisonCardItem && !FightPoisonWithPoisonCardItem.canApplyTo(actor)
                || card instanceof FateGuidanceCardItem && !FateGuidanceCardItem.canApplyTo(actor)
                || card instanceof RallyCardItem && !RallyCardItem.rallyAll(level, actor, other, false))
            return result(Reason.LIMIT);
        if (card instanceof LuxuryFeastCardItem && !feast(actor, other, false)) return result(Reason.LIMIT);
        CardCycle before = cycle(actor);
        if (before.full()) return new Result(Reason.COOLDOWN, before.remainingTicks(), 0);
        BlockPos place = null;
        Vec3 landing = null;
        if (target.block() != null) {
            var dest = target.block().relative(target.face());
            ServerPlayer owner = ActorAuthority.owner(actor);
            if (owner == null) return result(Reason.REJECTED);
            place = card instanceof RepulsionCardItem ? RepulsionPlacement.validate(level, owner, dest)
                    : BarricadeCardItem.validate(level, owner, dest);
            if (place == null) return result(Reason.INVALID_TARGET);
        }
        if (card instanceof AssaultChallengeCardItem) {
            if (ClaudeBanEffect.banned(actor) || actor.isPassenger() || actor.isVehicle()) return result(Reason.REJECTED);
            landing = SkillTeleport.findLanding(level, actor, other, AssaultChallengeCardItem.LANDING_RADIUS);
            if (landing == null) return result(Reason.OBSTRUCTED);
        }
        if (!commit) return result(Reason.READY);
        var handler = PlayerLikeTargets.find(actor);
        if (handler == null || !handler.ownsStack(actor, stack) || stack.isEmpty()) return result(Reason.NOT_OWNED);
        if (before.remainingTicks() == 0
                && !ActorCardRound.keepsGrant(ModAttachments.getEffectCardCooldownEnd(actor), level.getGameTime())) {
            ActorCardRound.resetExpiredRound(actor);
        }
        int ordinary = ActorCardRound.ordinary(actor);
        boolean emaExtraPlay = com.merlinkitsune.astral_dice.item.sign.EmaSignItem.qualifiesForExtraPlay(actor);
        boolean emaHealEligible = com.merlinkitsune.astral_dice.item.sign.EmaSignItem.hasEnoughEffectCards(actor);
        // Effects can kill the caster or put a gift in the newly freed slot. Reserve before either callback.
        ItemStack payment = stack.split(1);
        boolean regular = !card.isExclusive() && !TemporaryCardUtil.isTemporary(payment)
                && !BaseEffectCardItem.isQuiverRefund(payment);
        boolean damaging = BaseEffectCardItem.isDamageEffectCard(payment);
        BlockPos resolvedPlace = place;
        Vec3 resolvedLanding = landing;
        boolean accepted = false;
        Reason[] outcomeBox = {Reason.REJECTED};
        try {
            var dragonPlay = com.merlinkitsune.astral_dice.item.sign.DragonSkill.begin(
                    actor, card.cardTypeId(), regular, damaging);
            try {
                accepted = com.merlinkitsune.astral_dice.item.sign.Permissions.tryPlay(
                        actor, before.played(), ordinary, () -> {
                            Reason outcome = execute(card, level, actor, other, payment, resolvedPlace, resolvedLanding, emaHealEligible);
                            outcomeBox[0] = outcome;
                            return outcome == Reason.APPLIED || outcome == Reason.SCHEDULED;
                        });
            } finally {
                com.merlinkitsune.astral_dice.item.sign.DragonSkill.end(actor, dragonPlay, accepted);
            }
            if (!accepted) return result(outcomeBox[0]);
            if (!stack.isEmpty() && card.isExclusive() && ExclusiveCardUtil.ownerOf(stack).isEmpty())
                ExclusiveCardUtil.setActorOwner(stack, actor);
            long ticks = ActorCardRound.commit(actor, before, card, emaExtraPlay);
            CardSettlement.after("ai effect card hooks", () -> {
                com.merlinkitsune.astral_dice.item.sign.Outsourcing.usedCard(actor);
                if (card instanceof HamburgerCardItem || card instanceof ChocolateCakeCardItem
                        || card instanceof DonutCardItem || card instanceof LuxuryFeastCardItem) {
                    com.merlinkitsune.astral_dice.item.sign.Outsourcing.mealActor(actor);
                }
            });
            return new Result(outcomeBox[0], ticks, 1);
        } finally {
            try {
                if (!accepted) refund(level, actor, handler, stack, payment);
            } finally {
                ActorAuthority.changed(handler, actor);
            }
        }
    }

    private static void refund(ServerLevel level, LivingEntity actor, PlayerLikeTargets.Handler handler,
                               ItemStack original, ItemStack payment) {
        // A listener may have filled the slot or normalized it to EMPTY. A dead caster has already dropped its inventory.
        CardSettlement.refund(() -> {
            if (!ActorAuthority.live(actor) || actor.level() != level || PlayerLikeTargets.find(actor) != handler
                    || !original.isEmpty() && original.getCount() >= original.getMaxStackSize()) return false;
            original.grow(1);
            boolean restored = false;
            try {
                restored = ItemStack.matches(original.copyWithCount(1), payment) && handler.ownsStack(actor, original);
                return restored;
            } finally {
                if (!restored) original.shrink(1);
            }
        }, () -> ActorAuthority.live(actor) && actor.level() == level && PlayerLikeTargets.find(actor) == handler
                && handler.giveCard(null, actor, payment), () -> {
            if (!payment.isEmpty()) Containers.dropItemStack(level, actor.getX(), actor.getY(), actor.getZ(), payment);
        }, failure -> org.slf4j.LoggerFactory.getLogger(ActorCards.class).error("Card refund handler failed", failure));
    }

    private static Reason execute(BaseEffectCardItem card, ServerLevel level, LivingEntity actor, LivingEntity other,
                                  ItemStack stack, BlockPos place, Vec3 landing, boolean emaHealEligible) {
        if (card instanceof LivingPageItem)
            return LivingPageFlightScheduler.launch(level, actor, other, stack) ? Reason.SCHEDULED : Reason.REJECTED;
        var kind = projectile(card);
        if (kind != null)
            return DamageCardFxScheduler.launch(kind, level, actor, other, stack) ? Reason.SCHEDULED : Reason.REJECTED;
        if (card instanceof StackingEffectCardItem stacking) return applied(stacking.applyStack(level, actor, other, stack));
        if (card instanceof ExpressDeliveryCardItem) {
            if (!ExpressDeliveryCardItem.applySpeed(other)) return Reason.REJECTED;
            CardSettlement.after("express delivery cooldown", () -> ActorSigns.expressDelivery(actor));
            return Reason.APPLIED;
        }
        if (card instanceof DonutCardItem)
            return applied(heal(actor, other, DonutCardItem.amount(other)
                    + com.merlinkitsune.astral_dice.item.sign.EmaSignItem.cardHealingBonus(actor, other, emaHealEligible)));
        if (card instanceof HamburgerCardItem) return applied(food(actor, HamburgerCardItem.HEAL_RATIO, emaHealEligible));
        if (card instanceof ChocolateCakeCardItem) return applied(food(actor, ChocolateCakeCardItem.HEAL_RATIO, emaHealEligible));
        if (card instanceof LuxuryFeastCardItem) return applied(feast(actor, other, true, emaHealEligible));
        if (card instanceof RallyCardItem) return applied(RallyCardItem.rallyAll(level, actor, other));
        if (card instanceof AssaultChallengeCardItem) return applied(SkillTeleport.moveActor(actor, level, landing));
        if (card instanceof BarricadeCardItem) return applied(BarricadeCardItem.place(level, actor, place));
        if (card instanceof RepulsionCardItem) return applied(RepulsionCardItem.place(level, actor, place));
        if (card instanceof YouHaveIHaveCardItem) return applied(deal(actor, (ServerPlayer) other));
        if (card instanceof HuoCardItem) return applied(HuoCardItem.cast(level, actor, other, stack));
        if (card instanceof FuCardItem) {
            heal(actor, other, FuCardItem.HEAL_AMOUNT
                    + com.merlinkitsune.astral_dice.item.sign.EmaSignItem.cardHealingBonus(actor, other, emaHealEligible));
            return Reason.APPLIED; // The bonus play is part of commit, including when the recipient is at full health.
        }
        if (card instanceof FateGuidanceCardItem) {
            if (!FateGuidanceCardItem.applyIcon(actor)) return Reason.REJECTED;
            CardSettlement.after("fate bonuses", () -> {
                ModAttachments.setFateActiveUntil(actor, level.getGameTime() + 6000L);
                ActorSigns.applyFate(actor);
            });
            return Reason.APPLIED;
        }
        if (card instanceof FightPoisonWithPoisonCardItem) {
            if (!FightPoisonWithPoisonCardItem.poison(actor)) return Reason.REJECTED;
            CardSettlement.after("poison recovery", () -> {
                ModAttachments.setFightPoisonWithPoisonRegenAt(actor,
                        level.getGameTime() + FightPoisonWithPoisonCardItem.REGEN_DELAY_TICKS);
                resume(actor);
            });
            return Reason.SCHEDULED;
        }
        return Reason.UNSUPPORTED;
    }

    private static Reason applied(boolean applied) { return applied ? Reason.APPLIED : Reason.REJECTED; }

    private static DamageCardFxScheduler.Kind projectile(BaseEffectCardItem card) {
        if (card instanceof MonsterLaserCardItem) return DamageCardFxScheduler.Kind.LASER;
        if (card instanceof MonsterBrickCardItem) return DamageCardFxScheduler.Kind.BRICK;
        if (card instanceof OrbitalStrikeCardItem) return DamageCardFxScheduler.Kind.ORBITAL;
        if (card instanceof DirectionalBlastCardItem) return DamageCardFxScheduler.Kind.BLAST;
        return null;
    }

    private static boolean food(LivingEntity actor, float ratio, boolean emaHealEligible) {
        return heal(actor, actor, Math.max(1, (int) (actor.getMaxHealth() * ratio))
                + com.merlinkitsune.astral_dice.item.sign.EmaSignItem.cardHealingBonus(actor, actor, emaHealEligible));
    }

    static boolean heal(LivingEntity actor, LivingEntity target, float amount) {
        return com.merlinkitsune.astral_dice.item.sign.Permissions.tryHeal(actor, target, amount);
    }

    private static boolean feast(LivingEntity actor, LivingEntity center, boolean commit) {
        return feast(actor, center, commit, false);
    }

    private static boolean feast(LivingEntity actor, LivingEntity center, boolean commit, boolean emaHealEligible) {
        int amount = Math.max(1, (int) (actor.getMaxHealth() * LuxuryFeastCardItem.HEAL_RATIO));
        var allies = RadiusTargets.find(actor.level(), LivingEntity.class, center.position(), LuxuryFeastCardItem.RANGE,
                candidate -> candidate != center && candidate.isAlive() && !candidate.isSpectator()
                        && PartyRelations.isSameTeam(actor, candidate));
        boolean applied = feastTarget(actor, center, amount, commit, emaHealEligible);
        if (applied && !commit) return true;
        for (var ally : allies) {
            if (applied) CardSettlement.after("additional feast target",
                    () -> feastTarget(actor, ally, amount, true, emaHealEligible));
            else applied = feastTarget(actor, ally, amount, commit, emaHealEligible);
            if (applied && !commit) return true;
        }
        return applied;
    }

    private static boolean feastTarget(LivingEntity actor, LivingEntity target, int amount, boolean commit,
                                       boolean emaHealEligible) {
        if (LuxuryFeastCardItem.isUndead(target)) {
            if (!ActorTargets.mayDamage(actor, target)) return false;
            return !commit || LuxuryFeastCardItem.applyFeast(actor, target, amount);
        }
        return !commit || heal(actor, target, amount
                + com.merlinkitsune.astral_dice.item.sign.EmaSignItem.cardHealingBonus(actor, target, emaHealEligible));
    }

    private static boolean deal(LivingEntity actor, ServerPlayer other) {
        var own = RandomCardHandler.randomCard(RandomCardHandler.CardCategory.ALL);
        var gift = RandomCardHandler.randomCard(RandomCardHandler.CardCategory.ALL);
        if (own.isEmpty() || gift.isEmpty() || !PlayerLikeTargets.giveCardFrom(actor, actor, own)) return false;
        // The actor's grant is irreversible. The player funnel normally inserts or drops and reports success.
        try {
            if (!PlayerLikeTargets.giveCardFrom(actor, other, gift) && !gift.isEmpty())
                Containers.dropItemStack(other.level(), other.getX(), other.getY(), other.getZ(), gift);
        } catch (RuntimeException failure) {
            // A foreign listener may throw after insertion. Issuing a second card or refunding would duplicate it.
            org.slf4j.LoggerFactory.getLogger(ActorCards.class).error("Player card delivery failed after the actor received its card", failure);
        }
        return true;
    }

    /** Only award the marked hit to an active round. */
    public static void pageBonus(LivingEntity actor) {
        if (ModAttachments.getEffectCardCooldownEnd(actor) <= actor.level().getGameTime()
                || ModAttachments.getEffectCardPlayCount(actor) <= 0) return;
        ModAttachments.setLivingPageCycleBonus(actor, Math.min(AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS,
                ModAttachments.getLivingPageCycleBonus(actor) + 1));
    }

    public static void resume(LivingEntity actor) {
        if (!(actor.level() instanceof ServerLevel level) || actor instanceof Player) return;
        if (!PlayerLikeTargets.isPlayerLike(actor)) return;
        long at = ModAttachments.getFightPoisonWithPoisonRegenAt(actor);
        if (at <= 0) return;
        var id = actor.getUUID();
        int delay = (int) Math.min(Integer.MAX_VALUE, Math.max(1L, at - level.getGameTime()));
        EventCardService.schedule(level, delay, world -> {
            if (world.getEntity(id) instanceof LivingEntity current && current.isAlive() && !(current instanceof Player)
                    && ModAttachments.getFightPoisonWithPoisonRegenAt(current) == at)
                FightPoisonWithPoisonCardItem.tickActor(current);
        });
    }
}
