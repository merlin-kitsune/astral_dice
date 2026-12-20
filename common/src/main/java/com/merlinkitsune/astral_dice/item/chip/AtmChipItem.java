package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.StarLightManager;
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
        grant(sender);
        grant(recipient);
    }

    private static void grant(Player player) {
        StarLightManager.add(player, TRANSFER_STARLIGHT);
        ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), TRANSFER_COINS));
    }
}
