package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class DeepseekSignItem extends AiTargetSignItem {
    public static final String SIGN_ID = "astral_dice:deepseek_sign", ACTION_ID = "deepseek_order";
    public static final int RANGE = 16;

    public DeepseekSignItem(Properties properties) {
        super(properties, SIGN_ID, ACTION_ID, RANGE, TargetType.PLAYER_OR_REGISTERED, true);
    }

    @Override protected boolean eligible(Player player, LivingEntity target) {
        return eligible((LivingEntity) player, target);
    }

    static boolean eligible(LivingEntity caster, LivingEntity target) {
        return ally(caster, target) && (target.level().isClientSide() || !Outsourcing.busy(target));
    }

    @Override protected boolean cast(ServerPlayer player, LivingEntity target, ItemStack stack) {
        boolean started = target instanceof ServerPlayer recipient
                ? Outsourcing.start(player, recipient, stack)
                : com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(target)
                        && Outsourcing.startOrder(player, target, stack);
        if (!started) return false;
        beginActiveLock(player, SIGN_ID, player.level().getGameTime() + Outsourcing.DURATION);
        return true;
    }

    @Override protected boolean isGateEffectActive(Player player) {
        return player instanceof ServerPlayer server ? Outsourcing.issued(server)
                : player.level().getGameTime() < com.merlinkitsune.astral_dice.component.ModAttachments.getSignActiveLockEnd(player);
    }

    @Override protected int actorLockTicks(LivingEntity actor) {
        return Outsourcing.remainingOrderTicks(actor);
    }

    @Override protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        AiSignRuntime.unequipDeepseek(player);
    }

    @Override public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        AiSignRuntime.unequipDeepseek(holder);
    }
}
