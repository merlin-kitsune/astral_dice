package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.apiimpl.EntityActionService;
import com.merlinkitsune.starengine.api.astral.EntityActions;
import com.merlinkitsune.starengine.api.astral.card.AddonEffectCardSpec;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 玩家保留原用牌流程。实体的无目标请求只允许可以自用的牌。 */
public final class CardUseService {


    private CardUseService() {
    }

    /** 尝试让该实体使用一张卡；返回是否消耗/生效。 */
    public static boolean useCardFor(LivingEntity user, ItemStack stack) {
        if (user == null || stack == null || stack.isEmpty()) return false;
        if (user instanceof Player player) {
            if (AddonCardRegistry.findEffect(stack) != null) {
                return useAddonEffect(player, stack, EntityActions.Target.NONE).committed();
            }
            InteractionResultHolder<ItemStack> result = stack.use(player.level(), player, InteractionHand.MAIN_HAND);
            return result.getResult().consumesAction();
        }
        return useCardForEntity(user, stack);
    }

    public static boolean useCardForEntity(LivingEntity user, ItemStack stack) {
        return EntityActionService.INSTANCE.useCard(user, stack, EntityActions.Target.NONE).committed();
    }

    /** Previews an addon effect card for either a player or a registered non-player actor. */
    public static EntityActions.Result previewAddonEffect(LivingEntity user, ItemStack stack,
                                                           EntityActions.Target target) {
        if (user == null || stack == null || stack.isEmpty()) {
            return EntityActionService.result(EntityActions.Reason.INVALID_ACTOR);
        }
        if (user instanceof Player player) {
            return runPlayerAddonEffect(player, stack, target, false);
        }
        return EntityActionService.INSTANCE.previewCard(user, stack,
                target == null ? EntityActions.Target.NONE : target);
    }

    /** Executes an addon effect card, consuming one unit from the live stack on commit. */
    public static EntityActions.Result useAddonEffect(LivingEntity user, ItemStack stack,
                                                       EntityActions.Target target) {
        if (user == null || stack == null || stack.isEmpty()) {
            return EntityActionService.result(EntityActions.Reason.INVALID_ACTOR);
        }
        if (user instanceof Player player) {
            return runPlayerAddonEffect(player, stack, target, true);
        }
        return EntityActionService.INSTANCE.useCard(user, stack,
                target == null ? EntityActions.Target.NONE : target);
    }

    private static EntityActions.Result runPlayerAddonEffect(Player player, ItemStack stack,
                                                             EntityActions.Target target, boolean commit) {
        if (player.level().isClientSide()) {
            return EntityActionService.result(EntityActions.Reason.REJECTED);
        }
        AddonEffectCardSpec spec = AddonCardRegistry.findEffect(stack);
        if (spec == null) {
            return EntityActionService.result(EntityActions.Reason.UNSUPPORTED);
        }
        EntityActions.Target resolved = target == null ? EntityActions.Target.NONE : target;
        EntityActions.Reason targetReason = checkPlayerTarget(player, spec.aim(), resolved);
        if (targetReason != EntityActions.Reason.READY) {
            return EntityActionService.result(targetReason);
        }
        long cardLeft = AddonCardRegistry.effectCooldownRemaining(player, spec);
        if (cardLeft > 0) {
            return new EntityActions.Result(EntityActions.Reason.COOLDOWN, cardLeft, 0);
        }
        if (spec.consumesRoundPlay() && EffectCardPeriod.isBlocked(player)) {
            return new EntityActions.Result(EntityActions.Reason.COOLDOWN,
                    EffectCardPeriod.getRemainingBlockTicks(player), 0);
        }
        EntityActions.Result preview = spec.preview().apply(player, stack, resolved);
        if (preview == null) return EntityActionService.result(EntityActions.Reason.REJECTED);
        if (!preview.ready() || !commit) return preview;
        if (stack.isEmpty()) return EntityActionService.result(EntityActions.Reason.NOT_OWNED);
        EntityActions.Result outcome = spec.execute().apply(player, stack, resolved);
        if (outcome == null) return EntityActionService.result(EntityActions.Reason.REJECTED);
        if (!outcome.committed()) return outcome;
        int consumed = 0;
        if (!stack.isEmpty()) {
            stack.shrink(1);
            consumed = 1;
        }
        long cardCooldown = AddonCardRegistry.startEffectCooldown(player, spec);
        long roundTicks = 0L;
        if (spec.consumesRoundPlay()) {
            EffectCardPeriod.registerPlay(player);
            roundTicks = EffectCardPeriod.getRemainingBlockTicks(player);
        }
        return new EntityActions.Result(outcome.reason(),
                Math.max(outcome.remainingTicks(), Math.max(cardCooldown, roundTicks)),
                Math.max(outcome.consumed(), consumed));
    }

    private static EntityActions.Reason checkPlayerTarget(Player player, EntityActions.Aim aim,
                                                          EntityActions.Target target) {
        return switch (aim) {
            case SELF -> target.block() == null && (target.entity() == null || target.entity() == player)
                    ? EntityActions.Reason.READY : EntityActions.Reason.INVALID_TARGET;
            case BLOCK -> target.block() == null
                    ? (target.entity() == null ? EntityActions.Reason.TARGET_REQUIRED : EntityActions.Reason.INVALID_TARGET)
                    : EntityActions.Reason.READY;
            case ENTITY -> target.block() != null ? EntityActions.Reason.INVALID_TARGET : EntityActions.Reason.READY;
        };
    }
}
