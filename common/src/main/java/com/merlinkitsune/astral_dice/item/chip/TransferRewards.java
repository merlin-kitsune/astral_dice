package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.world.entity.player.Player;

/** 商店转账或立牌赠币成功时调用一次。只看发放者的有效装备，不重复校验选人规则。 */
public final class TransferRewards {
    private boolean badge;
    private boolean atm;

    private TransferRewards(Player sender) {
        int permissions = ChipResearch.permissions(sender);
        CurioSlotUtil.forEachCurioStack(sender, "chip", stack -> {
            if (stack.is(ModItems.FRIENDSHIP_BADGE.get())) {
                badge = !ChipResearch.locked(permissions, stack.getItem());
            } else if (stack.is(ModItems.ATM.get())) {
                atm = !ChipResearch.locked(permissions, stack.getItem());
            }
        });
    }

    public static void onTransfer(Player sender, Player recipient) {
        if (sender.level().isClientSide() || sender.getUUID().equals(recipient.getUUID())
                || !CurioSlotUtil.hasDiceEquipped(sender)) return;
        TransferRewards equipped = new TransferRewards(sender);
        if (equipped.badge) FriendshipBadgeChipItem.reward(sender, recipient);
        if (equipped.atm) AtmChipItem.reward(sender, recipient);
    }
}
