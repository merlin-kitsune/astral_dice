package com.merlinkitsune.astral_dice.item.chip;
import com.merlinkitsune.astral_dice.compat.curios.CuriosApi;

import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.astral_dice.compat.curios.CuriosApi;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.item.sign.MimiSignItem;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.platform.event.entity.player.PlayerEvent;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.astral_dice.platform.event.SubscribeEvent;

/**
 * 维生素药丸筹码:通过合成或奖励途径获得任意卡牌时,治愈 +1。
 *
 * <p>触发范围包括:直接合成卡牌,以及随机/事件/立牌/筹码/效果牌特定能力发放的卡牌。
 * 发放卡牌的代码统一走 {@link #giveCard} 以便在成功放入背包时触发;
 * 合成由本类自身的 ItemCraftedEvent 监听补充。
 * 拾取地面卡牌不会触发,避免反复丢弃/拾取刷治愈点。
 */
public class VitaminPillChipItem extends BaseChipItem {
    /** 获得每张卡牌时增加的治愈点数 */
    public static final int HEALING_POINTS_PER_CARD = 1;

    public VitaminPillChipItem(Properties properties) {
        super(properties);
    }

    /**
     * 发放一张卡牌:成功放入背包时触发维生素药丸。
     * 背包满则掉落,但不会在拾取时触发(防止丢弃/拾取刷治愈点)。
     * 注意:此路径不触发看板娘立牌(mimi)被动(奖励/复制/返还等发放不再计星币,
     * mimi 仅由合成与主动返还两条显式路径触发)。
     */
    public static void giveCard(Player player, ItemStack card) {
        giveCard(null, player, card);
    }

    /**
     * 发放一张卡牌(带**发放者**):成功放入背包时触发维生素药丸,并把发放者透传给立牌被动。
     *
     * <p>蛟龙立牌(mamushi)被动「湖沼之王」:佩戴者使**其他**角色获得卡牌时按受益人去重计觉醒层数
     * (唯一漏斗即本方法;{@code giver == null} 的路径等价于"无发放者",不会误计其它立牌的给牌)。
     */
    public static void giveCard(Player giver, Player receiver, ItemStack card) {
        if (receiver == null || receiver.level().isClientSide()) return;
        if (card == null || card.isEmpty()) return;
        int amount = card.getCount();
        // 教主立牌「狐光」:经本模组发牌漏斗**成功入包**的攻击牌 +1 层/张(掉落不计)。
        // ⚠️ 必须在 add(...) 之前判定/取数:add 会把传入栈清空;且拾取路径**刻意不挂钩**(防刷,见 TeruSignItem)。
        boolean attackCard = com.merlinkitsune.astral_dice.item.sign.TeruSignItem.isAttackCard(card);
        receiver.getInventory().add(card);
        int inserted = amount - card.getCount();
        if (!card.isEmpty()) receiver.drop(card, false);
        if (inserted <= 0) return;

        onCardGained(receiver, inserted);
        if (attackCard) {
            com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onAttackCardCount(receiver, inserted);
        }
        // 蛟龙立牌(mamushi)被动:仅"使其他角色获得卡牌"才计层(giver == receiver 时由立牌侧自行判空)
        if (giver != null) {
            com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.onCardGivenToOther(giver, receiver);
            // 2026-11-09（C）：少主立牌「双赢」A 面 —— 中立发牌钩子（发牌方已知为玩家时）
            if (giver instanceof net.minecraft.server.level.ServerPlayer serverGiver) {
                com.merlinkitsune.astral_dice.item.sign.CardGivenHooks.fire(serverGiver, receiver);
            }
        }
    }

    /**
     * 由事件/发放逻辑调用:玩家获得任意卡牌时,若佩戴本筹码则治愈 +1(按卡牌数量)。
     * 调用前需确保传入的 stack 是卡牌且数量仍可读。
     * 注意:此路径不触发看板娘立牌(mimi)被动(见 {@link #giveCard})。
     */
    public static void onCardGained(Player player, ItemStack card) {
        if (card == null || card.isEmpty() || !ModItems.isCardItem(card)) return;
        onCardGained(player, card.getCount());
    }

    /**
     * 按卡牌数量增加治愈点(内部不校验卡牌类型)。
     */
    public static void onCardGained(Player player, int amount) {
        if (player == null || player.level().isClientSide()) return;
        if (amount <= 0) return;
        var curios = CuriosApi.getCuriosInventory(player);
        if (curios.isEmpty()) return;
        if (curios.get().findFirstCurio(s -> s.is(ModItems.VITAMIN_PILL_CHIP.get())).isEmpty()) return;
        HealingManager.add(player, HEALING_POINTS_PER_CARD * amount);
    }

    /**
     * 通用入口：任意来源(合成 / 掉落 / 商店购买 / 命令发放)玩家获得卡牌时调用。
     * 治愈 +1/张(经 {@link #onCardGained(Player, int)}，**不**触发看板娘立牌 mimi 被动)
     * + 照 forge 语义追加看板娘立牌(teru)「攻击牌获得」被动。
     *
     * <p>与 {@link #giveCard} 的区别：giveCard 是**本筹码自己发放**的卡(走 receiver 路径 + mamushi 被动)，
     * 且不调 teru；notifyCardObtained 只做「已经获得」的事后通知，1:1 对应 forge 的同名方法。
     */
    public static void notifyCardObtained(Player player, ItemStack card) {
        if (player == null || player.level().isClientSide()) return;
        if (card == null || card.isEmpty() || !ModItems.isCardItem(card)) return;
        onCardGained(player, card.getCount());
        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onAttackCardGained(player, card);
    }

    // 维生素药丸:通过合成卡牌获得时触发(合成战斗牌同时触发看板娘立牌被动)
    @SubscribeEvent
    public static void onCardCrafted(PlayerEvent.ItemCraftedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        ItemStack result = event.getCrafting();
        if (!result.isEmpty()) {
            VitaminPillChipItem.onCardGained(player, result);
            // 看板娘立牌被动:合成战斗牌 → +1 星币(仅合成路径,见 giveCard 注释)
            if (CardRegistry.itemToType(result) != null) {
                MimiSignItem.onBattleCardGained(player);
            }
        }
    }
}
