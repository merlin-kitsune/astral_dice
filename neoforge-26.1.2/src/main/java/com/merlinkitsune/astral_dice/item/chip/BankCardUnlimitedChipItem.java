package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/** 银行卡的装备赠送与赐福结束奖励分别结算。 */
public class BankCardUnlimitedChipItem extends BaseChipItem {
    /** 装备时发放的星光量(一次性) */
    public static final int STARLIGHT_ON_EQUIP = 3;

    /** 赐福结束后发放的星币数量 */
    public static final int REWARD_COINS = 3;

    /**
     * 未加入任何队伍时,「自身及友方玩家」的判定半径(格;2026-10-15 用户裁决:
     * 无队伍一侧由「全服在线玩家」收紧为「自身 32 格内」)。
     */
    public static final double ALLY_RANGE = 32.0;

    public BankCardUnlimitedChipItem(Properties properties) {
        super(properties);
    }

    // 玩家是否佩戴本筹码
    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        return CompanionChips.equipped(player, ModItems.BANK_CARD_UNLIMITED.get());
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        if (!(slotContext.entity() instanceof Player)) return;
        if (ChipResearch.locked(slotContext.entity(), stack)) return;
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        // ⚠️ 第 3 参 stack 才是刚装上的那件(恒非空);旧代码把空槽守卫写在第 3 参上 ⇒ 恒 return、星光从未发放。
        // 一次性发放改由「装备会话闸门」判定:Curios 登录 / 重生 / 切维度后会重放 onEquip
        // (重放时 prevStack 恰好是空栈,空槽守卫拦不住),没有闸门就会每次登录重发 3 层
        // ⇒ 见 StarLightManager#claimEquipGrant。
        // 装备时发放 STARLIGHT_ON_EQUIP 点星光(上限由 StarLightManager 统一管理);走统一发放入口 ——
        // 把**实际**抬升量记账,卸除时按账本严格扣回(见 StarLightManager#revokeStarlightOnUnequip)。
        StarLightManager.grantStarlightOnEquip(player, StarLightManager.GRANT_BIT_BANK_CARD_UNLIMITED, STARLIGHT_ON_EQUIP);
    }

    // 卸下筹码:释放发放闸门 ⇒ 再次装备可再发
    @Override
    protected void onChipUnequip(Player player, ItemStack stack) {
        // 「卸除即扣除」全筹码底线:按账本把装备时**实际**获得的星光扣回(顺带释放发放闸门)。
        StarLightManager.revokeStarlightOnUnequip(player, StarLightManager.GRANT_BIT_BANK_CARD_UNLIMITED);
    }

    /** 组队时发给同维度队员，单人时改为发给范围内玩家。 */
    public static void onBlessingEnd(Player player) {
        if (player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        if (player.isDeadOrDying()) return;
        if (!(player.level() instanceof ServerLevel serverLevel)) return;
        boolean hasTeam = PartyRelations.hasTeam(player);
        java.util.List<Player> allies = hasTeam
                ? PartyRelations.collectTeamPlayers(player)
                : java.util.List.of();
        double rangeSqr = ALLY_RANGE * ALLY_RANGE;
        for (ServerPlayer sp : serverLevel.players()) {
            if (sp == player) { // 自身恒在列
                giveCoins(sp);
                continue;
            }
            if (hasTeam) {
                if (allies.contains(sp)) {
                    giveCoins(sp);
                    ChatNotices.sendToOther(player, sp, "msg.astral_dice.bank_card_ally_received",
                            player.getDisplayName(), REWARD_COINS);
                }
            } else if (sp.distanceToSqr(player) <= rangeSqr) {
                giveCoins(sp);
                ChatNotices.sendToOther(player, sp, "msg.astral_dice.bank_card_ally_received",
                        player.getDisplayName(), REWARD_COINS);
            }
        }
    }

    private static void giveCoins(Player player) {
        ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), REWARD_COINS));
    }
}
