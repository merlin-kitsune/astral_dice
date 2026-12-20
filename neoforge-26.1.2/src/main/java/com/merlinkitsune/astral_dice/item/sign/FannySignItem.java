package com.merlinkitsune.astral_dice.item.sign;

import java.util.List;
import net.minecraft.network.chat.Component;
import com.merlinkitsune.astral_dice.event.EventChoiceManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 「事件选择」由服务端建立会话，确认后通过统一事件派发器结算。 */
public class FannySignItem extends BaseSignItem implements SignPotentialUpgrade.Awakenable {
    @Override
    public List<Component> potentialDescription(ItemStack stack) {
        return List.of(Component.translatable("tooltip.astral_dice.sign.fanny_potential"));
    }

    public FannySignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer && EventChoiceManager.start(serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        // 旧版存档可能还持有这个主动的锁定，交给状态机结算。
        return false;
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        return SignEntitySkills.deny("fanny", owner, "needs_player_target");
    }
}
