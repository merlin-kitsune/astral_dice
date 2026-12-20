package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.shop.CardShopOpener;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 「网络购物」远程打开卡牌商店，「传奇商人」由商店结算。 */
public class ParunanSignItem extends BaseSignItem {

    public ParunanSignItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(Player player) {
        return SignEquipCheck.isEquipped(player, ModItems.PARUNAN_SIGN.get());
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide()) {
            CardShopOpener.open(player, true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        // 旧版存档可能还持有这个主动的锁定，交给状态机结算。
        return false;
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        return SignEntitySkills.deny("parunan", owner, "needs_player_shop_ui");
    }
}
