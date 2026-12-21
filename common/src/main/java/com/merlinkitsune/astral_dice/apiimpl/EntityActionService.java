package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.card.ActorCards;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Consumer;
import java.util.concurrent.CopyOnWriteArrayList;
import com.merlinkitsune.astral_dice.item.sign.ActorSigns;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.astral.EntityActions;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Optional;
import java.util.Set;

/** The inventory and target checks run again at commit, even immediately after a successful preview. */
public final class EntityActionService implements EntityActions {
    public static final EntityActionService INSTANCE = new EntityActionService();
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
        if (result.committed() && !listeners.isEmpty()) {
            var event = new Commit(kind, actor, item, target, result);
            for (var listener : listeners) {
                try {
                    listener.accept(event);
                } catch (RuntimeException failure) {
                    org.slf4j.LoggerFactory.getLogger(EntityActionService.class).error("Action observer failed", failure);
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
            if (card == null || card.isEmpty() || CardRegistry.itemToType(card) == null
                    || TemporaryCardUtil.isTemporary(card)) return result(Reason.UNSUPPORTED);
            if (!handler.ownsStack(actor, card)) return result(Reason.NOT_OWNED);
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
        return Optional.ofNullable(stack.getItem() instanceof BaseSignItem sign
                ? ActorSigns.describe(sign) : ActorCards.describe(stack));
    }

    @Override public Optional<Ability> describe(LivingEntity actor, ItemStack stack) {
        return ActorAuthority.registered(actor) ? describe(stack).map(base -> adjusted(actor, stack, base)) : Optional.empty();
    }

    private static Ability adjusted(LivingEntity actor, ItemStack stack, Ability base) {
        if (base.aim() != Aim.ENTITY) return base;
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
                if (!(stack.getItem() instanceof BaseSignItem baseSign)
                        || !PlayerLikeTargets.supports(actor, PlayerLikeTargets.Capability.SIGNS)
                        || BaseSignItem.equippedSignStack(actor) != stack
                        || SignEquipCheck.findActiveSign(actor, baseSign) != stack)
                    return result(Reason.WRONG_EQUIPMENT);
            } else if (!PlayerLikeTargets.ownsStack(actor, stack)) return result(Reason.NOT_OWNED);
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

    public static Result result(Reason reason) { return new Result(reason, 0, 0); }
}
