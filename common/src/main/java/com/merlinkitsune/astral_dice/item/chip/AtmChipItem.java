package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.network.ChatNotices;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AtmChipItem extends BaseChipItem {
    public static final int TRANSFER_STARLIGHT = 1;
    public static final int TRANSFER_COINS = 2;

    public AtmChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return holder != null && CurioSlotUtil.hasDiceEquipped(holder)
                && CurioSlotUtil.hasAnyCurioMatching(holder,
                stack -> stack.is(ModItems.ATM.get()) && !ChipResearch.locked(holder, stack));
    }

    static void reward(Player sender, Player recipient) {
        int light = com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("chip", "atm_chip", "starlight", TRANSFER_STARLIGHT);
        int coins = com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("chip", "atm_chip", "coins", TRANSFER_COINS);
        grant(sender, light, coins);
        grant(recipient, light, coins);
        if (light > 0 || coins > 0) {
            ChatNotices.sendToOther(sender, recipient, "msg.astral_dice.atm_transfer_received",
                    sender.getDisplayName(), light, coins);
        }
    }

    private static void grant(Player player, int light, int coins) {
        if (light > 0) StarLightManager.add(player, light);
        if (coins > 0) ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), coins));
    }
}
