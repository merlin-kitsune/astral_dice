package com.merlinkitsune.astral_dice.item.card;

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
            InteractionResultHolder<ItemStack> result = stack.use(player.level(), player, InteractionHand.MAIN_HAND);
            return result.getResult().consumesAction();
        }
        return useCardForEntity(user, stack);
    }

    public static boolean useCardForEntity(LivingEntity user, ItemStack stack) {
        return com.merlinkitsune.astral_dice.apiimpl.EntityActionService.INSTANCE.useCard(user, stack,
                com.merlinkitsune.starengine.api.astral.EntityActions.Target.NONE).committed();
    }
}
