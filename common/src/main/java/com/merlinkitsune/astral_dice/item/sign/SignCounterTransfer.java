package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class SignCounterTransfer {
    private record QuickMove(Player wearer, ItemStack source, SignStackCounters counters) {}

    private static final ThreadLocal<QuickMove> QUICK_MOVE = new ThreadLocal<>();

    private SignCounterTransfer() {}

    public static SignStackCounters equippedCounters(Player player, ItemStack stack) {
        if (player == null || player.level().isClientSide() || !(stack.getItem() instanceof SignStackCounters counters)) {
            return null;
        }
        return CurioSlotUtil.hasAnyCurioMatching(player, equipped -> equipped == stack) ? counters : null;
    }

    public static ItemStack quickMove(AbstractContainerMenu menu, Player player, int slotIndex) {
        ItemStack source = menu.getSlot(slotIndex).getItem();
        SignStackCounters counters = equippedCounters(player, source);
        if (counters == null) return menu.quickMoveStack(player, slotIndex);

        QuickMove previous = QUICK_MOVE.get();
        QUICK_MOVE.set(new QuickMove(player, source, counters));
        try {
            return menu.quickMoveStack(player, slotIndex);
        } finally {
            if (previous == null) QUICK_MOVE.remove();
            else QUICK_MOVE.set(previous);
        }
    }

    public static void afterSplit(ItemStack source, ItemStack moved) {
        QuickMove move = QUICK_MOVE.get();
        // 部分饰品后端覆写了快捷转移。各后端都用 split 取得实际送入背包的那一份。
        if (move != null && move.source() == source && source.isEmpty() && !moved.isEmpty()) {
            move.counters().clearSignData(move.wearer(), moved);
        }
    }
}
