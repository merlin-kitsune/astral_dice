package com.merlinkitsune.astral_dice.item.chip;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.astral_dice.item.sign.CardGivenHooks;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.entity.player.Player;

/**
 * 维生素药丸筹码:通过**获得**任意卡牌时,治愈 +1。
 *
 * <p>触发范围:随机/事件/立牌/筹码/效果牌特定能力等**模组发牌路径**(统一走 {@link #giveCard}),
 * 以及**购买路径** —— 卡牌商店购买与村民交易购得卡牌都经 {@link #notifyCardObtained} 视为「获得」。
 * 拾取地面卡牌不会触发,避免反复丢弃/拾取刷治愈点。
 *
 * <p><b>2026-10-09 用户裁决</b>:卡牌合成配方已全部移除 ⇒ 原先的 {@code ItemCraftedEvent} 监听**已删除**
 * (商店购买视为获得)。若将来有数据包补回卡牌配方,不再有合成触发。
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
     * mimi 仅由主动返还这一条显式路径触发)。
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
        giveCard(giver, receiver, card, false);
    }

    /** Card copies retain the ordinary acquisition effects, without emitting another delivery. */
    public static void giveCopiedCard(Player player, ItemStack card) {
        giveCard(null, player, card, true);
    }

    public static boolean wouldDiscardCreativeCard(Player player, ItemStack card) {
        if (!player.getAbilities().instabuild) return false;
        var inventory = player.getInventory();
        return inventory.getFreeSlot() < 0 && (card.isDamaged() || inventory.getSlotWithRemainingSpace(card) < 0);
    }

    private static void giveCard(Player giver, Player receiver, ItemStack card, boolean copied) {
        if (receiver == null || receiver.level().isClientSide()) return;
        if (card == null || card.isEmpty()) return;
        boolean reportDelivery = !copied && ((giver != null && giver != receiver) || CardGivenHooks.isFullAudienceEvent());
        boolean creativeOverflow = wouldDiscardCreativeCard(receiver, card);
        if (copied && creativeOverflow) {
            receiver.drop(card, false);
            return;
        }
        ItemStack delivered = reportDelivery && !creativeOverflow ? card.copy() : ItemStack.EMPTY;
        int amount = card.getCount();
        // 教主立牌「狐光」:经本模组发牌漏斗**成功入包**的攻击牌 +1 层/张(掉落不计)。
        // ⚠️ 必须在 add(...) 之前判定/取数:add 会把传入栈清空;且拾取路径**刻意不挂钩**(防刷,见 TeruSignItem)。
        boolean attackCard = com.merlinkitsune.astral_dice.item.sign.TeruSignItem.isAttackCard(card);
        if (!receiver.getInventory().add(card)) {
            receiver.drop(card, false);
        } else {
            int inserted = amount - card.getCount();
            if (!delivered.isEmpty() && inserted > 0) {
                delivered.setCount(inserted);
                CardGivenHooks.fireDelivered(giver, receiver, delivered);
            }
            if (!creativeOverflow) onCardGained(receiver, inserted);
            if (attackCard) {
                com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onAttackCardCount(receiver, amount);
            }
            // 蛟龙立牌(mamushi)被动:仅"使其他角色获得卡牌"才计层(giver == receiver 时由立牌侧自行判空)
            if (giver != null) {
                com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.onCardGivenToOther(giver, receiver);
                // 「给牌」中立钩子(2026-11-08 类玩家能力面):主动发卡与「你有我有」都走本漏斗,
                // 订阅者(例:少主立牌「双赢」)因此只需实现一份。掉落分支刻意不计。
                if (giver instanceof net.minecraft.server.level.ServerPlayer serverGiver) {
                    com.merlinkitsune.astral_dice.item.sign.CardGivenHooks.fire(serverGiver, receiver);
                }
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
        BattleChipItem.onCardGained(player, amount);
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isEmpty()) return;
        if (curios.get().findFirstCurio(s -> s.is(ModItems.VITAMIN_PILL_CHIP.get())).isEmpty()) return;
        HealingManager.add(player, HEALING_POINTS_PER_CARD * amount);
    }

    /**
     * **购买即「获得」**:卡牌商店购买与村民交易购得卡牌时,由调用方在卡牌**已写入玩家背包/槽位后**
     * 调用本方法 —— 只做「获得」语义的触发(维生素药丸治愈 + 教主立牌狐光层数),**不再插入物品**、
     * 也**不触发看板娘立牌被动**(mimi 只按「返还卡牌」计数)。
     *
     * <p>注意与 {@link #giveCard} 的分工:后者是「发牌 + 触发」(奖励/随机/事件路径,物品由它插入);
     * 本方法是「物品已入包 + 只触发」(购买路径,物品由原版成交或商店结算插入)。
     */
    public static void notifyCardObtained(Player player, ItemStack card) {
        if (player == null || player.level().isClientSide()) return;
        if (card == null || card.isEmpty() || !ModItems.isCardItem(card)) return;
        onCardGained(player, card.getCount());
        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onAttackCardGained(player, card);
    }
}
