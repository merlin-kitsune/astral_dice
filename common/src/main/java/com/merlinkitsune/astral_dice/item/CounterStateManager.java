package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.advancement.CombatGoals;
import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.sign.SouriSignItem;
import com.merlinkitsune.astral_dice.item.sign.SouriSignManager;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

/** 玩家共用一份待用层数。效果只保存正在生效的反击时间。 */
public final class CounterStateManager {
    public static final int DURATION_TICKS = 10 * 20;

    private CounterStateManager() {}

    /** 旧护盾层是总数的子集，只有闪避牌的独立余额需要合并。 */
    static void migrate(Player player) {
        int cards = ModAttachments.getDodgeCounterCharges(player);
        if (cards > 0) add(player, cards);
        if (cards != 0) ModAttachments.setDodgeCounterCharges(player, 0);
    }

    public static int charges(Player player) {
        return Math.max(0, ModAttachments.getRenCounterCharges(player));
    }

    public static void grant(Player player, int amount) {
        grantAndCheck(player, amount);
    }

    public static boolean grantAndCheck(Player player, int amount) {
        if (!canAct(player) || amount <= 0 || charges(player) == Integer.MAX_VALUE) return false;
        add(player, amount);
        return true;
    }

    private static void add(Player player, int amount) {
        long total = (long) charges(player) + amount;
        ModAttachments.setRenCounterCharges(player, (int) Math.min(Integer.MAX_VALUE, total));
    }

    public static boolean isActive(Player player) {
        return remainingTicks(player) > 0;
    }

    public static int remainingTicks(Player player) {
        if (player == null) return 0;
        MobEffectInstance effect = player.getEffect(ModEffects.counterEffect());
        if (effect == null || !player.isAlive()) return 0;
        if (!player.level().isClientSide() && !CurioSlotUtil.hasDiceEquipped(player)) return 0;
        return effect.getDuration();
    }

    /** 只有命中前已开启反击或已持有层数，才能在这次受击时反击。 */
    public static boolean ready(Player player) {
        return charges(player) > 0 || isActive(player);
    }

    public static boolean onHit(Player player) {
        if (!canAct(player) || !CurioSlotUtil.hasDiceEquipped(player)) return false;
        var current = player.getEffect(ModEffects.counterEffect());
        if (current != null && current.getDuration() > 0) return true;
        int available = charges(player);
        if (available <= 0) return false;
        int spent = BattleChipItem.equipped(player, ModItems.FINE_SWORD_SHIELD_CHIP) ? available : 1;
        int extra = spent - 1;
        long ticks = DURATION_TICKS + (long) extra * BattleChipItem.EXTRA_SECONDS * 20;
        MobEffectInstance effect = new MobEffectInstance(ModEffects.counterEffect(),
                (int) Math.min(Integer.MAX_VALUE, ticks), 0, false, false, true);
        if (!PlayerEffectProtection.apply(player, effect)) return false;
        ModAttachments.setRenCounterCharges(player, Math.max(0, charges(player) - spent));
        ModAttachments.setSpentCounterExtras(player, extra);
        CombatGoals.opening(player, spent);
        if (SouriSignItem.isEquipped(player)) {
            int old = SouriSignManager.getGoldScales(player);
            SouriSignManager.addGoldScale(player);
            var run = Attempt.find(player, "carp");
            if (run != null && run.ready && SouriSignManager.getGoldScales(player) > old && ++run.count == 2)
                Adv.award(player, "h61");
        }
        return true;
    }

    private static boolean canAct(Player player) {
        return player != null && !player.level().isClientSide() && player.isAlive();
    }

    public static void reconcile(Player player) {
        if (player.hasEffect(ModEffects.counterEffect()) && !isActive(player)) {
            PlayerEffectProtection.removeNow(player, ModEffects.counterEffect());
        }
    }
}
