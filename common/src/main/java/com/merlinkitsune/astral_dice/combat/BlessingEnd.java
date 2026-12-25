package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
import com.merlinkitsune.astral_dice.network.ChatNotices;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

final class BlessingEnd {
    private static final Set<Player> SETTLED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Player, List<AppliedStone>> PENDING = new WeakHashMap<>();

    private BlessingEnd() {}

    // 计时器可能为同一轮赐福补回另一个效果实例，只有真正开始下一轮才允许再次结算。
    static void begin(Player player) {
        SETTLED.remove(player);
    }

    // Forge 提前移除效果后，下一 tick 的排程可先于玩家计时守卫执行。
    // 最后 1 tick 既可能是等待补回，也可能是正常到期后尚未清除的计时记录。
    static boolean canStart(Player player, long ticksLeft) {
        return ticksLeft == 0 || (ticksLeft == 1 && SETTLED.contains(player));
    }

    static boolean firstSettlement(Player player, long ticksLeft) {
        // 守卫在玩家 tick 开始时校正时长，剩 1 tick 会在本 tick 正常结束。更早的到期会被补回。
        return ticksLeft <= 1 && SETTLED.add(player);
    }

    // 记下本轮实际参与的装配，防止补发时把新装的蓄力一起扣掉。
    static void queueCharges(Player player, ItemStack die) {
        if (die.isEmpty()) return;
        List<AppliedStone> charges = DiceLoadoutAccess.enhancement(die).appliedStones().stream()
                .filter(card -> !card.deferred() && "charge".equals(card.type())).toList();
        if (!charges.isEmpty()) PENDING.put(player, charges);
    }

    /** 每张生效的蓄力扣 1 次。耗尽时移除，多张牌合计发 1 张全力攻击。 */
    private static boolean consumeCharges(Player player, ItemStack die, List<AppliedStone> charges) {
        if (die.isEmpty()) return false;
        WeaponEnhancement current = DiceLoadoutAccess.enhancement(die);
        List<AppliedStone> cards = current.appliedStones();
        List<AppliedStone> remaining = null;
        boolean reward = false;
        for (int i = 0; i < cards.size(); i++) {
            AppliedStone card = cards.get(i);
            if (card.deferred() || !"charge".equals(card.type()) || charges.stream().noneMatch(card::sameMount)) {
                if (remaining != null) remaining.add(card);
                continue;
            }
            if (remaining == null) remaining = new ArrayList<>(cards.subList(0, i));
            reward |= card.uses() > 0;
            if (card.uses() > 1) remaining.add(card.spendAttackUse());
        }
        if (remaining == null) return false;
        // 多次蓄力可能跨越脚本重载。按剩余牌重算，避免拿新费用去减旧总价。
        int attackCost = 0;
        for (AppliedStone card : remaining) {
            if (!CardRegistry.isDefense(card.type())) attackCost += CardRegistry.cost(card.type(), player);
        }
        DiceLoadoutAccess.setEnhancement(die, new WeaponEnhancement(attackCost,
                current.maxCost(), current.usedDefenseCost(), current.maxDefenseCost(), current.starLevel(),
                List.copyOf(remaining)));
        return reward;
    }

    // 已结束本轮效果遍历，在临时牌清理前同时扣耐久和发牌。死亡或离线不扣牌。
    static void grantPending(Player player) {
        if (PENDING.isEmpty()) return;
        List<AppliedStone> charges = PENDING.remove(player);
        if (charges == null || player.isRemoved() || !player.isAlive()) return;
        if (!consumeCharges(player, DiceCombatEvents.findEquippedDie(player), charges)) return;
        VitaminPillChipItem.giveCard(player, new ItemStack(ModItems.ATTACK_CARD_FULL_POWER.get()));
        if (player instanceof ServerPlayer sp) {
            ChatNotices.send(sp, "msg.astral_dice.charge_refund_full_power");
        }
    }
}
