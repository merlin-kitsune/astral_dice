package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.HealingManager;

/** 医疗箱-紧急治疗筹码。装备时和治愈周期补给均为 1 层。 */
public class MedkitEmergencyChipItem extends BaseChipItem {
    public MedkitEmergencyChipItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        if (!(slotContext.entity() instanceof Player)) return;
        if (ChipResearch.locked(slotContext.entity(), stack)) return;
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        // 装备重放由 HealingManager 按筹码去重。
        // HealingManager#triggerMedkitOnEquip 与 #claimMedkitEquipGrant。
        HealingManager.triggerMedkitOnEquip(player);
    }

    @Override
    protected void onChipUnequip(Player player, ItemStack stack) {
        // 「卸除即扣除」:按账本回撤本次装备触发累计获得的层数(其它来源的层数不受影响)。
        HealingManager.revokeMedkitOnUnequip(player, HealingManager.GRANT_BIT_MEDKIT_EMERGENCY);
    }
}
