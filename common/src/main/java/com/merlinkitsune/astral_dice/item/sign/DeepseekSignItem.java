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
        super(properties, SIGN_ID, ACTION_ID, RANGE, TargetType.PLAYER, true);
    }

    @Override protected boolean eligible(Player player, LivingEntity target) {
        return ally(player, target) && (!(target instanceof ServerPlayer recipient) || !Outsourcing.busy(recipient));
    }

    @Override protected boolean cast(ServerPlayer player, LivingEntity target, ItemStack stack) {
        if (!(target instanceof ServerPlayer recipient) || !Outsourcing.start(player, recipient, stack)) return false;
        beginActiveLock(player, SIGN_ID, player.level().getGameTime() + Outsourcing.DURATION);
        return true;
    }

    @Override protected boolean isGateEffectActive(Player player) {
        return player instanceof ServerPlayer server ? Outsourcing.issued(server)
                : player.level().getGameTime() < com.merlinkitsune.astral_dice.component.ModAttachments.getSignActiveLockEnd(player);
    }

    @Override protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        AiSignRuntime.unequip(player);
    }
}
