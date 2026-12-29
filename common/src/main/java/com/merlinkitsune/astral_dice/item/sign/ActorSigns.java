package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.chip.ExtraBatteryChipItem;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.card.CardSettlement;
import com.merlinkitsune.astral_dice.event.EventCardService;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import com.merlinkitsune.starengine.api.astral.EntityActions.Ability;
import com.merlinkitsune.starengine.api.astral.EntityActions.Aim;
import com.merlinkitsune.starengine.api.astral.EntityActions.Reason;
import com.merlinkitsune.starengine.api.astral.EntityActions.Result;
import com.merlinkitsune.starengine.api.astral.EntityActions.Target;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.merlinkitsune.astral_dice.apiimpl.EntityActionService.result;

/** Explicit allowlist. A player-only selector, an animation or a log is never a successful entity cast. */
public final class ActorSigns {
    private ActorSigns() {}

    public static Ability describe(BaseSignItem sign) {
        if (sign instanceof MisakiSignItem)
            return new Ability(Aim.ENTITY, Optional.of(TargetType.ENEMY_OR_RIVAL), false, MisakiSkill.ACTIVE_RANGE);
        if (sign instanceof MosesSignItem || sign instanceof HaiqingSignItem
                || sign instanceof NancyLuSignItem || sign instanceof HiroSignItem
                || sign instanceof BonnieSignItem || sign instanceof MegasSignItem
                || sign instanceof GptSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(sign.selectorActionId());
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(skill.targetType()), false, skill.radius());
        }
        if (sign instanceof Z3000SignItem)
            return new Ability(Aim.ENTITY, Optional.of(TargetType.ENEMY_OR_RIVAL), false, Z3000SignItem.RANGE);
        if (sign instanceof SouriSignItem)
            return new Ability(Aim.BLOCK, Optional.empty(), false, SouriSignItem.PLACE_RANGE);
        if (sign instanceof SykesSignItem)
            return new Ability(Aim.BLOCK, Optional.empty(), false, SykesSignItem.PLACE_RANGE);
        if (sign instanceof LuluSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(LuluSignItem.ACTION_ID);
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    true, skill.radius());
        }
        if (sign instanceof RenSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(RenSignItem.ACTION_ID);
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    true, skill.radius());
        }
        if (sign instanceof ZhaoSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(ZhaoSignItem.ACTION_ID);
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    true, skill.radius());
        }
        if (sign instanceof TeruSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(TeruSignItem.ACTION_ID);
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    false, skill.radius());
        }
        if (sign instanceof DorothySignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(DorothySignItem.ACTION_ID);
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    false, skill.radius());
        }
        if (sign instanceof ClaudeSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(ClaudeSignItem.ACTION_ID);
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.LIVING),
                    true, skill.radius());
        }
        if (sign instanceof DeepseekSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(DeepseekSignItem.ACTION_ID);
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    true, skill.radius());
        }
        if (sign instanceof JillSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(sign.selectorActionId());
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    true, skill.radius());
        }
        if (sign instanceof AlSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(sign.selectorActionId());
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    false, skill.radius());
        }
        if (sign instanceof EmaSignItem) {
            var skill = com.merlinkitsune.starengine.target.TargetSelectionRegistry.get(sign.selectorActionId());
            return skill == null ? null : new Ability(Aim.ENTITY, Optional.of(TargetType.PLAYER_OR_REGISTERED),
                    false, skill.radius());
        }
        if (sign instanceof InkShadowSignItem)
            return new Ability(Aim.BLOCK, Optional.empty(), false, InkShadowSignItem.PLACE_RANGE);
        if (sign instanceof JasmineSignItem || sign instanceof AlanaSignItem || sign instanceof RinSignItem
                || sign instanceof PadmanSignItem || sign instanceof PaparaSignItem
                || sign instanceof HannaSignItem || sign instanceof AmeSignItem
                || sign instanceof KomachiSignItem || sign instanceof FenSignItem
                || sign instanceof PandamanSignItem || sign instanceof SherrySignItem
                || sign instanceof LinglingSignItem || sign instanceof MimiSignItem
                || sign instanceof MamushiSignItem || sign instanceof KangelSignItem
                || sign instanceof GeminiSignItem || sign instanceof NardisSignItem
                || sign instanceof LukaSignItem)
            return new Ability(Aim.SELF, Optional.empty(), true, 0);
        return null;
    }

    public static Ability adjusted(LivingEntity actor, BaseSignItem sign, Ability base) {
        if (base == null || base.aim() != Aim.ENTITY || sign == null) return base;
        String actionId = sign.selectorActionId();
        if (actionId == null) return base;
        double range = com.merlinkitsune.astral_dice.target.SelectorRangeModifiers.apply(actor, actionId, base.range());
        return new Ability(base.aim(), base.selector(), base.allowSelf(), range);
    }

    private static String key(BaseSignItem sign) {
        return "astral_dice:active_until/" + BuiltInRegistries.ITEM.getKey(sign);
    }

    // A negative value stores the cooldown duration while an actual effect is still locking the skill.
    // Do not run down a cooldown during unloaded ticks in which the effect itself does not advance.
    static long duration(long stored, int effectTicks, long now) {
        return stored < 0 ? -stored - 1 + Math.max(0, effectTicks) : Math.max(0, stored - now);
    }

    public static long remaining(LivingEntity actor, BaseSignItem sign) {
        return duration(ModAttachments.actorDeadline(actor, key(sign)), sign.actorLockTicks(actor), actor.level().getGameTime());
    }

    public static long startCooldown(LivingEntity actor, BaseSignItem sign) {
        long base = sign.registeredActiveCooldownTicks();
        long cooldown = ExtraBatteryChipItem.applySignActiveCooldownReduction(actor, base);
        actor.getPersistentData().putLong(key(sign) + "/base", base);
        actor.getPersistentData().putLong(key(sign) + "/maximum", cooldown);
        int effect = sign.actorLockTicks(actor);
        if (effect > 0) {
            actor.getPersistentData().putLong(key(sign), -(cooldown + 1));
            follow(actor, sign);
        } else {
            actor.getPersistentData().putLong(key(sign), actor.level().getGameTime() + cooldown);
        }
        CardSettlement.after("active sign chips", () -> BattleChipItem.onSkill(actor));
        return cooldown + effect;
    }

    static boolean shouldRestartFollow(long lastFollowTick, long now) {
        return lastFollowTick <= 0L || now < lastFollowTick || now - lastFollowTick > 2L;
    }

    private static void follow(LivingEntity actor, BaseSignItem sign) {
        String id = key(sign);
        String genKey = id + "/follow_gen";
        long gen = ModAttachments.actorDeadline(actor, genKey) + 1L;
        actor.getPersistentData().putLong(genKey, gen);
        actor.getPersistentData().putLong(id + "/follow_tick", actor.level().getGameTime());
        scheduleFollow(actor, sign, gen);
    }

    private static void scheduleFollow(LivingEntity actor, BaseSignItem sign, long gen) {
        var entityId = actor.getUUID();
        String id = key(sign);
        String genKey = id + "/follow_gen";
        String tickKey = id + "/follow_tick";
        EventCardService.schedule((ServerLevel) actor.level(), 1, level -> {
            if (level.getEntity(entityId) instanceof LivingEntity current && current.isAlive()
                    && ModAttachments.actorDeadline(current, genKey) == gen) {
                current.getPersistentData().putLong(tickKey, level.getGameTime());
                if (sign instanceof KomachiSignItem) KomachiSignItem.tickActorLock(current);
                if (sign instanceof InkShadowSignItem) InkShadowSignManager.tickEntity(current);
                if (!unlock(current, sign)) scheduleFollow(current, sign, gen);
            }
        });
    }

    // A revival can preserve the original instance without a join event. Keep previews read-only.
    static void reconcile(LivingEntity actor, BaseSignItem sign) {
        if (actor.tickCount % 20 == 0 && ModAttachments.actorDeadline(actor, key(sign)) < 0
                && !unlock(actor, sign)
                && shouldRestartFollow(ModAttachments.actorDeadline(actor, key(sign) + "/follow_tick"),
                        actor.level().getGameTime())) {
            follow(actor, sign);
        }
    }

    public static boolean isLockActive(LivingEntity actor, Item item) {
        return actor != null && item instanceof BaseSignItem sign && ModAttachments.actorDeadline(actor, key(sign)) < 0;
    }

    public static LivingEntity findTarget(LivingEntity actor, UUID targetId) {
        if (actor == null || targetId == null || !(actor.level() instanceof ServerLevel)) return null;
        return SignActiveTargetLocks.findTarget(actor, targetId);
    }

    public static void unlockKomachiIfExpired(LivingEntity actor) {
        if (actor == null || actor instanceof net.minecraft.world.entity.player.Player || actor.level().isClientSide()) return;
        if (ModItems.KOMACHI_SIGN.get() instanceof BaseSignItem komachi) {
            KomachiSignItem.reconcileActorLock(actor);
            if (ModAttachments.actorDeadline(actor, key(komachi)) < 0) {
                unlock(actor, komachi);
            }
        }
    }

    public static void unlockInkShadow(LivingEntity actor) {
        if (actor == null || actor instanceof net.minecraft.world.entity.player.Player || actor.level().isClientSide()) return;
        if (ModItems.INKSHADOW_SIGN.get() instanceof BaseSignItem ink && ModAttachments.actorDeadline(actor, key(ink)) < 0) {
            unlock(actor, ink);
        }
    }

    public static void unlockLuka(LivingEntity actor) {
        if (actor == null || actor instanceof net.minecraft.world.entity.player.Player || actor.level().isClientSide()) return;
        if (ModItems.LUKA_SIGN.get() instanceof BaseSignItem luka && ModAttachments.actorDeadline(actor, key(luka)) < 0) {
            unlock(actor, luka);
        }
    }

    static long lukaCooldownAfterHits(long stored, int hostileHits) {
        if (stored >= 0) return 0L;
        return LukaSkill.cooldownTicks(-stored - 1L, hostileHits);
    }

    static long afterEffect(long stored, int effectTicks, long now) {
        return stored < 0 && effectTicks <= 0 ? now + (-stored - 1) : stored;
    }

    static boolean shouldReconcileAbsenceInUnlock(Class<?> signClass, boolean targetLocked) {
        return !targetLocked
                && (signClass == null
                        || (!KomachiSignItem.class.isAssignableFrom(signClass)
                                && !DeepseekSignItem.class.isAssignableFrom(signClass)));
    }

    private static boolean unlock(LivingEntity actor, BaseSignItem sign) {
        String id = key(sign);
        long stored = ModAttachments.actorDeadline(actor, id);
        if (stored >= 0) return true;
        if (sign instanceof KomachiSignItem) KomachiSignItem.reconcileActorLock(actor);
        if (sign instanceof InkShadowSignItem && !InkShadowSignManager.hasPending(actor)
                && !ModAttachments.getInkShadowPendingUuid(actor).isEmpty()) {
            InkShadowSignManager.voidPortal(actor);
        }
        String signId = BuiltInRegistries.ITEM.getKey(sign).toString();
        boolean targetLocked = SignActiveTargetLocks.tracks(signId);
        if (shouldReconcileAbsenceInUnlock(sign.getClass(), targetLocked) && sign.actorLockTicks(actor) > 0) {
            var action = Tier1SignLogic.reconcileSignAbsence(
                    SignEquipCheck.isEquipped(actor, sign),
                    SignEquipCheck.hasSign(actor, sign));
            if (action == Tier1SignLogic.UnequipAction.SUSPEND_ONLY) {
                SignDiceState.suspendEntitySkills(actor);
            } else if (action == Tier1SignLogic.UnequipAction.CLEAR_SIGN_DATA) {
                sign.clearEntitySignData(actor, ItemStack.EMPTY);
            }
            stored = ModAttachments.actorDeadline(actor, id);
            if (stored >= 0) return true;
        }
        int lockTicks = sign.actorLockTicks(actor);
        long now = actor.level().getGameTime();
        if (sign instanceof LukaSignItem) {
            if (lockTicks > 0) return false;
            int hits = LukaRide.takeHostileCount(actor);
            long adjusted = lukaCooldownAfterHits(stored, hits);
            LukaRide.dismiss(actor);
            actor.getPersistentData().putLong(id, now + adjusted);
            return true;
        }
        long endTick = targetLocked && lockTicks <= 0
                ? SignActiveTargetLocks.consumeEndTime(actor, signId, now)
                : now;
        long deadline = afterEffect(stored, lockTicks, endTick);
        if (deadline < 0) return false;
        actor.getPersistentData().putLong(id, deadline);
        return true;
    }

    static java.util.List<BaseSignItem> lockableSigns() {
        return java.util.List.of(
                (BaseSignItem) ModItems.ALANA_SIGN.get(),
                (BaseSignItem) ModItems.JASMINE_SIGN.get(),
                (BaseSignItem) ModItems.MISAKI_SIGN.get(),
                (BaseSignItem) ModItems.PAPARA_SIGN.get(),
                (BaseSignItem) ModItems.HANNA_SIGN.get(),
                (BaseSignItem) ModItems.AME_SIGN.get(),
                (BaseSignItem) ModItems.KOMACHI_SIGN.get(),
                (BaseSignItem) ModItems.FEN_SIGN.get(),
                (BaseSignItem) ModItems.NANCY_LU_SIGN.get(),
                (BaseSignItem) ModItems.LINGLING_SIGN.get(),
                (BaseSignItem) ModItems.ZHAO_SIGN.get(),
                (BaseSignItem) ModItems.TERU_SIGN.get(),
                (BaseSignItem) ModItems.GEMINI_SIGN.get(),
                (BaseSignItem) ModItems.DEEPSEEK_SIGN.get(),
                (BaseSignItem) ModItems.JILL_SIGN.get(),
                (BaseSignItem) ModItems.INKSHADOW_SIGN.get(),
                (BaseSignItem) ModItems.LUKA_SIGN.get());
    }

    public static void resume(LivingEntity actor) {
        // Only a stored lock matters here. Removing the die can revoke the handler before reload.
        if (actor instanceof net.minecraft.world.entity.player.Player || actor.level().isClientSide()) return;
        if (SherrySignItem.isEquipped(actor)) {
            SherrySignItem.trackCompanion(actor);
        }
        if (ZhaoSignItem.isEquipped(actor)) {
            ZhaoSignItem.trackCompanion(actor);
        }
        if (TeruSignItem.isEquipped(actor) || ModAttachments.getTeruDescentTarget(actor).isPresent()
                || ModAttachments.getTeruAtkBonusCache(actor) != 0) {
            TeruSignItem.trackEntityCaster(actor);
        }
        if (KangelSignItem.wearsSignFor(actor)) {
            KangelSignItem.trackCompanion(actor);
        }
        if (AmeSignItem.wearsSign(actor)) {
            AmeSignItem.trackCompanion(actor);
        }
        if (ModAttachments.isZhaoBlessingActive(actor)) {
            ZhaoSignItem.trackEntityBlessing(actor);
        }
        if (ModAttachments.getTeruDescentCaster(actor).isPresent()) {
            TeruSignItem.trackEntityDescent(actor);
        }
        if (com.merlinkitsune.astral_dice.item.card.HuoCardItem.count(actor) > 0) {
            com.merlinkitsune.astral_dice.item.card.HuoCardItem.trackEntity(actor);
        }
        if (com.merlinkitsune.astral_dice.item.RenShieldManager.isShielded(actor)) {
            com.merlinkitsune.astral_dice.item.RenShieldManager.trackEntity(actor);
        }
        if (com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(actor)) {
            if (com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.hasPrivilege(actor)) {
                com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.realignExpiry(actor);
            } else if (com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.countTemporaryTotal(actor) > 0) {
                com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.purgeAll(actor);
            }
        }
        if (!ModAttachments.getInkShadowPendingUuid(actor).isEmpty() || InkShadowSignItem.isEquipped(actor)) {
            InkShadowSignManager.tickEntity(actor);
        }
        AiSignRuntime.resumeCompanion(actor);
        for (BaseSignItem sign : lockableSigns()) {
            if (ModAttachments.actorDeadline(actor, key(sign)) < 0) follow(actor, sign);
        }
    }

    static void removed(LivingEntity actor, BaseSignItem sign) {
        SignPlans.clear(actor.getUUID());
        if (sign instanceof MosesSignItem) {
            SignControls.release(actor, "moses_sign");
            com.merlinkitsune.astral_dice.combat.DiceCombatEvents.cancelWeaknessRevealDecay(actor);
            com.merlinkitsune.astral_dice.effect.WeaknessRevealEffect.removeAll(actor);
        }
        if (sign instanceof SouriSignItem) SouriSignManager.clearAll(actor);
        if (sign instanceof FannySignItem) com.merlinkitsune.astral_dice.event.GlobalEventService.cancel(actor);
        if (sign instanceof LuluSignItem) SignControls.release(actor, "lulu_sign");
        if (sign instanceof PandamanSignItem) SignControls.release(actor, "pandaman_sign");
        if (sign instanceof HiroSignItem) SignControls.release(actor, "hiro_sign");
        if (sign instanceof ClaudeSignItem) SignControls.release(actor, "claude_sign");
        if (sign instanceof EmaSignItem) SignChoiceSessions.clear(actor.getUUID());
        if (sign instanceof InkShadowSignItem) InkShadowSignManager.onUnequip(actor);
        if (sign instanceof LukaSignItem) LukaRide.cancel(actor);
        unlock(actor, sign);
    }

    static long reduced(long stored, long reduction, long now) {
        if (reduction <= 0) return stored;
        // -1 represents zero pending cooldown. The effect itself must still run to completion.
        if (stored < 0) return -1 - Math.max(0, (-1 - stored) - reduction);
        return stored > now ? Math.max(now, stored - reduction) : stored;
    }

    static long reducedPercent(long stored, int percent, long now) {
        if (percent <= 0 || stored <= now) return stored;
        long remaining = stored - now;
        return reduced(stored, remaining * percent / 100L, now);
    }

    public static boolean reduceRemainingPercent(LivingEntity actor, BaseSignItem sign, int percent) {
        if (actor == null || sign == null || percent <= 0) return false;
        String id = key(sign);
        long stored = ModAttachments.actorDeadline(actor, id);
        long now = actor.level().getGameTime();
        if (stored <= now) return false;
        long next = reducedPercent(stored, percent, now);
        actor.getPersistentData().putLong(id, next);
        return true;
    }

    public static void applyFate(LivingEntity actor) {
        if (BaseSignItem.equippedSignStack(actor).getItem() instanceof BaseSignItem sign
                && SignEquipCheck.isEquipped(actor, sign)) reduce(actor, sign, "/base");
    }

    public static void expressDelivery(LivingEntity actor) {
        if (ModItems.JASMINE_SIGN.get() instanceof BaseSignItem sign && SignEquipCheck.isEquipped(actor, sign))
            reduce(actor, sign, "/maximum");
    }

    public static boolean reduceCooldownByMaxFraction(LivingEntity actor, double fraction) {
        if (actor == null || actor.level().isClientSide() || !Double.isFinite(fraction) || fraction <= 0.0D) {
            return false;
        }
        double clamped = Math.min(1.0D, fraction);
        ItemStack equipped = BaseSignItem.equippedSignStack(actor);
        if (equipped.isEmpty()) return false;
        if (equipped.getItem() instanceof BaseSignItem sign) {
            String id = key(sign);
            long stored = ModAttachments.actorDeadline(actor, id);
            if (stored == 0L) return false;
            long maximum = ModAttachments.actorDeadline(actor, id + "/maximum");
            if (maximum <= 0L) maximum = sign.registeredActiveCooldownTicks();
            if (maximum <= 0L) return false;
            long reduction = Math.max(1L, Math.round(maximum * clamped));
            long next = reduced(stored, reduction, actor.level().getGameTime());
            if (stored != next) {
                actor.getPersistentData().putLong(id, next);
                return true;
            }
            return false;
        }
        com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec addon = AddonSignRegistry.find(equipped);
        return addon != null && AddonSignRegistry.reduceCooldownByMaxFraction(actor, addon, clamped);
    }

    private static void reduce(LivingEntity actor, BaseSignItem sign, String basis) {
        String id = key(sign);
        long stored = ModAttachments.actorDeadline(actor, id);
        if (stored == 0) return;
        long maximum = ModAttachments.actorDeadline(actor, id + basis);
        if (maximum <= 0) maximum = sign.registeredActiveCooldownTicks();
        long next = reduced(stored, maximum / 2, actor.level().getGameTime());
        if (stored != next) actor.getPersistentData().putLong(id, next);
    }

    private static void unlockOtherTargetLocks(LivingEntity actor, BaseSignItem current) {
        for (Item item : List.of(ModItems.ZHAO_SIGN.get(), ModItems.TERU_SIGN.get(), ModItems.JILL_SIGN.get())) {
            if (item instanceof BaseSignItem other && other != current
                    && ModAttachments.actorDeadline(actor, key(other)) < 0) {
                unlock(actor, other);
            }
        }
    }

    private static List<ItemStack> copySingleCards(List<ItemStack> cards) {
        List<ItemStack> copies = new java.util.ArrayList<>(cards.size());
        for (ItemStack card : cards) {
            copies.add(card.copyWithCount(1));
        }
        return copies;
    }

    public static Result runWithCards(LivingEntity actor, ItemStack stack, Target target,
                                      List<ItemStack> cards, boolean commit, Runnable consumeCards) {
        BaseSignItem sign = (BaseSignItem) stack.getItem();
        long left = remaining(actor, sign);
        if (left > 0) return new Result(Reason.COOLDOWN, left, 0);
        LivingEntity other = target.entity() == null ? actor : target.entity();
        if (sign instanceof JillSignItem) {
            if (SignActiveTargetLocks.hasOtherActiveCast(actor, SignActiveTargetLocks.JILL)) {
                return result(Reason.REJECTED);
            }
            if (sign.actorLockTicks(actor) > 0) return result(Reason.REJECTED);
            if (!JillSignItem.canApplyMixForEntity(actor, other, cards)) {
                return result(Reason.UNSUPPORTED);
            }
            if (!commit) return result(Reason.READY);
            List<ItemStack> spentCopies = copySingleCards(cards);
            if (consumeCards != null) consumeCards.run();
            unlockOtherTargetLocks(actor, sign);
            boolean applied = JillSignItem.applyMixForEntity(actor, other, spentCopies);
            return applied ? new Result(Reason.APPLIED, startCooldown(actor, sign), spentCopies.size()) : result(Reason.REJECTED);
        }
        if (sign instanceof AlSignItem) {
            if (other == actor || !com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(other)) {
                return result(Reason.INVALID_TARGET);
            }
            if (!AlSignItem.canApplyGiftForEntity(actor, other, cards)) {
                return result(Reason.UNSUPPORTED);
            }
            if (!commit) return result(Reason.READY);
            List<ItemStack> spentCopies = copySingleCards(cards);
            if (consumeCards != null) consumeCards.run();
            boolean applied = AlSignItem.applyGiftForEntity(actor, other, spentCopies);
            return applied ? new Result(Reason.APPLIED, startCooldown(actor, sign), spentCopies.size()) : result(Reason.REJECTED);
        }
        return result(Reason.UNSUPPORTED);
    }

    public static Result run(LivingEntity actor, ItemStack stack, Target target, boolean commit) {
        BaseSignItem sign = (BaseSignItem) stack.getItem();
        if (sign instanceof JillSignItem || sign instanceof AlSignItem || sign instanceof EmaSignItem) {
            return result(Reason.UNSUPPORTED);
        }
        // InkShadow step 2: placing the end portal completes the active lock and transitions into cooldown.
        if (sign instanceof InkShadowSignItem && InkShadowSignManager.hasPending(actor)) {
            if (target.block() == null) return result(Reason.TARGET_REQUIRED);
            if (!InkShadowSignManager.canPlaceEndPortal(actor)) return result(Reason.REJECTED);
            if (!commit) return result(Reason.READY);
            boolean placed = InkShadowSignManager.placeEndForEntity(
                    (ServerLevel) actor.level(), actor, target.block().relative(target.face()));
            if (!placed) return result(Reason.REJECTED);
            unlockInkShadow(actor);
            return new Result(Reason.APPLIED, remaining(actor, sign), 0);
        }
        long left = remaining(actor, sign);
        if (left > 0) return new Result(Reason.COOLDOWN, left, 0);
        LivingEntity other = target.entity() == null ? actor : target.entity();
        if (sign instanceof NardisSignItem) {
            NardisCardGrant cards = NardisCardGrant.check(actor, stack);
            if (cards.atLimit() || !cards.hasSpace()) return result(Reason.LIMIT);
            if (!commit) return result(Reason.READY);
            return NardisSignItem.activateForEntity(actor, stack)
                    ? new Result(Reason.APPLIED, startCooldown(actor, sign), 0) : result(Reason.REJECTED);
        }
        if (sign instanceof LukaSignItem) {
            if (!LukaRide.canStartOnLand(actor)) return result(Reason.REJECTED);
            if (!LukaRide.canPlaceBike(actor)) return result(Reason.OBSTRUCTED);
            if (sign.actorLockTicks(actor) > 0) return result(Reason.REJECTED);
            if (!commit) return result(Reason.READY);
            return LukaRide.start(actor, stack)
                    ? new Result(Reason.SCHEDULED, startCooldown(actor, sign), 0) : result(Reason.OBSTRUCTED);
        }
        if (sign instanceof InkShadowSignItem) {
            if (target.block() == null) return result(Reason.TARGET_REQUIRED);
            if (sign.actorLockTicks(actor) > 0) return result(Reason.REJECTED);
            if (!commit) return result(Reason.READY);
            return InkShadowSignManager.placeStartForEntity(
                    (ServerLevel) actor.level(), actor, target.block().relative(target.face()))
                    ? new Result(Reason.SCHEDULED, startCooldown(actor, sign), 0) : result(Reason.REJECTED);
        }
        if (sign instanceof LuluSignItem && !com.merlinkitsune.astral_dice.item.FriendlyHealing.canReceive(other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof MosesSignItem && !MosesSignItem.canApplyBroken(actor, other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof HaiqingSignItem && !HaiqingSignItem.canApplyWeakMark(other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof BonnieSignItem && !BonnieSignItem.canTarget(other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof HiroSignItem && !HiroSignItem.canTarget(actor, other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof Z3000SignItem && !Z3000SignItem.canPull(actor, other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof MegasSignItem && PackCast.handCount(actor, true) < MegasSignItem.MIN_CARDS_TO_ACTIVATE)
            return result(Reason.LIMIT);
        if (sign instanceof GptSignItem && !AiTargetSignItem.hostile(actor, other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof ClaudeSignItem && !ClaudeSignItem.eligible(actor, other))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof DeepseekSignItem) {
            if (Outsourcing.issued(actor) || !Outsourcing.canUseOrderWallet(actor)) return result(Reason.REJECTED);
            if (!DeepseekSignItem.eligible(actor, other) || !Outsourcing.canUseOrderWallet(other))
                return result(Reason.INVALID_TARGET);
        }
        if (sign instanceof ZhaoSignItem && SignActiveTargetLocks.hasOtherActiveCast(actor, ZhaoSignItem.SIGN_ID))
            return result(Reason.REJECTED);
        if (sign instanceof TeruSignItem && (SignActiveTargetLocks.hasOtherActiveCast(actor, TeruSignItem.SIGN_ID)
                || !TeruSignItem.canCastDescent(actor, other)))
            return result(Reason.REJECTED);
        if (sign instanceof DorothySignItem) {
            if (other == actor || !com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(other)
                    || other.level() != actor.level())
                return result(Reason.INVALID_TARGET);
            if (com.merlinkitsune.astral_dice.effect.ClaudeBanEffect.banned(actor)
                    || actor.isPassenger() || actor.isVehicle())
                return result(Reason.REJECTED);
            if (DorothySignItem.findSafeSpot(other) == null)
                return result(Reason.OBSTRUCTED);
        }
        if (sign instanceof SykesSignItem && (target.block() == null
                || !SykesSignItem.canPlaceTentacle(actor, target.block().relative(target.face()))))
            return result(Reason.INVALID_TARGET);
        if (sign instanceof LinglingSignItem && !LinglingSignItem.canActivateForEntity(actor))
            return result(Reason.REJECTED);
        if (sign instanceof KomachiSignItem && !KomachiSignItem.canActivateForEntity(actor))
            return result(Reason.LIMIT);
        if (sign instanceof NancyLuSignItem) {
            if (com.merlinkitsune.astral_dice.effect.ClaudeBanEffect.banned(actor)
                    || actor.isPassenger() || actor.isVehicle()
                    || !NancyLuSignItem.canActivateForEntity(actor))
                return result(Reason.REJECTED);
            if (DorothySignItem.findSafeSpot(other) == null)
                return result(Reason.OBSTRUCTED);
        }
        if (sign.actorLockTicks(actor) > 0) return result(Reason.REJECTED);
        if (sign instanceof SherrySignItem) {
            int preview = SherrySignItem.previewThrow(actor);
            if (preview == SherrySignItem.THROW_BAD_GROUND) return result(Reason.OBSTRUCTED);
            if (preview <= 0) return result(Reason.INVALID_TARGET);
            if (!commit) return result(Reason.READY);
            int thrown = SherrySignItem.castThrow(actor);
            if (thrown == SherrySignItem.THROW_BAD_GROUND) return result(Reason.OBSTRUCTED);
            if (thrown <= 0) return result(Reason.REJECTED);
            return new Result(Reason.SCHEDULED, startCooldown(actor, sign), 0);
        }
        if (!commit) return result(Reason.READY);
        if (sign instanceof HiroSignItem) {
            return HiroSignItem.castJudgment(actor, other)
                    ? new Result(Reason.SCHEDULED, startCooldown(actor, sign), 0) : result(Reason.REJECTED);
        }
        if (sign instanceof Z3000SignItem) {
            return Z3000SignItem.castPull(actor, other)
                    ? new Result(Reason.SCHEDULED, startCooldown(actor, sign), 0) : result(Reason.REJECTED);
        }
        if (sign instanceof MegasSignItem) {
            return MegasSignItem.performOrbitalBombardment(actor, other)
                    ? new Result(Reason.SCHEDULED, startCooldown(actor, sign), 0) : result(Reason.REJECTED);
        }
        if (sign instanceof GptSignItem) {
            DragonSkill.cast(actor, other, stack);
            return new Result(Reason.SCHEDULED, startCooldown(actor, sign), 0);
        }
        boolean applied;
        if (sign instanceof MisakiSignItem misaki) applied = misaki.activateAt(actor, other);
        else if (sign instanceof SouriSignItem souri)
            applied = souri.placeDrink(actor, target.block().relative(target.face()));
        else if (sign instanceof SykesSignItem sykes)
            applied = sykes.placeTentacle(actor, target.block().relative(target.face()), stack);
        else if (sign instanceof MosesSignItem) applied = MosesSignItem.applyBroken(actor, other);
        else if (sign instanceof LuluSignItem) applied = LuluSignItem.assist(actor, other);
        else if (sign instanceof HaiqingSignItem) applied = HaiqingSignItem.applyWeakMark(actor, other);
        else if (sign instanceof BonnieSignItem) applied = BonnieSignItem.castUndercover(actor, other);
        else if (sign instanceof RenSignItem) applied = RenSignItem.activateAt(actor, other);
        else if (sign instanceof ZhaoSignItem) {
            unlockOtherTargetLocks(actor, sign);
            applied = ZhaoSignItem.applyBlessing(actor, other);
        } else if (sign instanceof TeruSignItem) {
            unlockOtherTargetLocks(actor, sign);
            applied = TeruSignItem.castDescent(actor, other);
        }
        else if (sign instanceof NancyLuSignItem) applied = NancyLuSignItem.activateAt(actor, other);
        else if (sign instanceof DorothySignItem) applied = DorothySignItem.activateAt(actor, other);
        else if (sign instanceof ClaudeSignItem) {
            Permissions.cast(actor, other, stack);
            applied = true;
        } else if (sign instanceof DeepseekSignItem) applied = Outsourcing.startOrder(actor, other, stack);
        else applied = sign.activateForEntity(actor);
        return applied ? new Result(Reason.APPLIED, startCooldown(actor, sign), 0) : result(Reason.REJECTED);
    }
}
