package com.merlinkitsune.astral_dice.item.chip;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.economy.StarCoinBalanceSync;
import com.merlinkitsune.astral_dice.economy.StarCoinCurrency;
import com.merlinkitsune.starengine.economy.StarEngineEconomy;
import com.merlinkitsune.astral_dice.item.StarLightManager;

/**
 * 星币锤：装备时补充星光。进入赐福时，至少有 30 星币的玩家从钱包支付 12 星币，
 * 按付款前余额的 30% 获得攻击力加成，最多 60 点，持续至本次赐福结束。
 */
public class StarCoinHammerChipItem extends BaseChipItem {
    public static final int THRESHOLD_COINS = 30;
    public static final int CONSUME_COINS = 12;
    public static final int MAX_ATTACK_BONUS = 60;
    public static final int STARLIGHT_ON_EQUIP = 5;

    public StarCoinHammerChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.STAR_COIN_HAMMER.get())).isPresent();
    }

    public static void onBlessingStart(Player player) {
        if (player.level().isClientSide() || !isEquipped(player)) return;
        if (!StarCoinCurrency.isWalletEnabled() || !StarEngineEconomy.isAvailable()) return;

        long balance = StarEngineEconomy.getBalance(player);
        if (balance < THRESHOLD_COINS || !StarEngineEconomy.withdraw(player, CONSUME_COINS)) return;

        int bonus = (int) Math.min(MAX_ATTACK_BONUS, Math.floor(balance * 0.30D));
        ModAttachments.setStarCoinHammerBonus(player, bonus);
        StarCoinBalanceSync.notifyChanged(player);
    }

    /**
     * 骰神赐福结束时调用:清除本次赐福的攻击加成。
     */
    public static void onBlessingEnd(Player player) {
        if (player.level().isClientSide()) return;
        ModAttachments.setStarCoinHammerBonus(player, 0);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (ChipResearch.locked(slotContext.entity(), stack)) return;
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        // ⚠️ 第 3 参 stack 才是刚装上的那件(恒非空);旧代码把空槽守卫写在第 3 参上 ⇒ 恒 return、星光从未发放。
        // 一次性发放改由「装备会话闸门」判定:Curios 登录 / 重生 / 切维度后会重放 onEquip
        // (重放时 prevStack 恰好是空栈,空槽守卫拦不住)⇒ 见 StarLightManager#claimEquipGrant。
        // 装备时发放 STARLIGHT_ON_EQUIP 点星光(上限由 StarLightManager 统一管理);走统一发放入口 ——
        // 把**实际**抬升量记账,卸除时按账本严格扣回(见 StarLightManager#revokeStarlightOnUnequip)。
        StarLightManager.grantStarlightOnEquip(player, StarLightManager.GRANT_BIT_STAR_COIN_HAMMER, STARLIGHT_ON_EQUIP);
    }

    // 卸下筹码:清除当前赐福的攻击加成(下次装备重新计算)+ 按账本严格扣除装备时获得的星光
    @Override
    protected void onChipUnequip(Player player, ItemStack stack) {
        ModAttachments.setStarCoinHammerBonus(player, 0);
        StarLightManager.revokeStarlightOnUnequip(player, StarLightManager.GRANT_BIT_STAR_COIN_HAMMER);
    }
}
