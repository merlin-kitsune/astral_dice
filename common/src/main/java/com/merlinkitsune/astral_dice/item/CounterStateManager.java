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
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.ObjIntConsumer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 玩家共用一份待用层数。效果只保存正在生效的反击时间。 */
public final class CounterStateManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(CounterStateManager.class);
    public static final int DURATION_TICKS = 10 * 20;
    private static final CopyOnWriteArrayList<ObjIntConsumer<LivingEntity>> GRANTED_LISTENERS =
            new CopyOnWriteArrayList<>();
    private static final ThreadLocal<Boolean> SUPPRESS_OBSERVER = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private CounterStateManager() {}

    public static Runnable observeGranted(ObjIntConsumer<LivingEntity> listener) {
        Objects.requireNonNull(listener, "listener");
        ObjIntConsumer<LivingEntity> handle = listener::accept;
        GRANTED_LISTENERS.add(handle);
        return () -> GRANTED_LISTENERS.remove(handle);
    }

    public static boolean grantQuiet(LivingEntity actor, int amount) {
        boolean prev = SUPPRESS_OBSERVER.get();
        SUPPRESS_OBSERVER.set(Boolean.TRUE);
        try {
            return grantAndCheck(actor, amount);
        } finally {
            SUPPRESS_OBSERVER.set(prev);
        }
    }

    /** 旧护盾层是总数的子集，只有闪避牌的独立余额需要合并。 */
    static void migrate(Player player) {
        int cards = ModAttachments.getDodgeCounterCharges(player);
        if (cards > 0) add(player, cards);
        if (cards != 0) ModAttachments.setDodgeCounterCharges(player, 0);
    }

    public static int charges(Player player) {
        return charges((LivingEntity) player);
    }

    public static int charges(LivingEntity player) {
        return Math.max(0, ModAttachments.getRenCounterCharges(player));
    }

    /** Non-player grants use the holder's existing counter attachment, never the owner's. */
    public static void grantEntity(LivingEntity actor, int amount) {
        grantAndCheck(actor, amount);
    }

    public static void grant(Player player, int amount) {
        grantAndCheck(player, amount);
    }

    public static boolean grantAndCheck(Player player, int amount) {
        return grantAndCheck((LivingEntity) player, amount);
    }

    public static boolean grantAndCheck(LivingEntity player, int amount) {
        if (!canAct(player) || amount <= 0 || charges(player) == Integer.MAX_VALUE) return false;
        int before = charges(player);
        add(player, amount);
        int gained = charges(player) - before;
        if (gained > 0 && !SUPPRESS_OBSERVER.get() && !GRANTED_LISTENERS.isEmpty()) {
            for (ObjIntConsumer<LivingEntity> listener : GRANTED_LISTENERS) {
                try {
                    listener.accept(player, gained);
                } catch (RuntimeException failure) {
                    LOGGER.error("Counter grant listener failed for {}", player.getName().getString(), failure);
                }
            }
        }
        return true;
    }

    private static void add(LivingEntity player, int amount) {
        long total = (long) charges(player) + amount;
        ModAttachments.setRenCounterCharges(player, (int) Math.min(Integer.MAX_VALUE, total));
    }

    public static boolean isActive(Player player) {
        return isActive((LivingEntity) player);
    }

    public static boolean isActive(LivingEntity player) {
        return remainingTicks(player) > 0;
    }

    public static int remainingTicks(Player player) {
        return remainingTicks((LivingEntity) player);
    }

    public static int remainingTicks(LivingEntity player) {
        if (player == null) return 0;
        MobEffectInstance effect = player.getEffect(ModEffects.counterEffect());
        if (effect == null || !player.isAlive()) return 0;
        if (!player.level().isClientSide() && !CurioSlotUtil.hasDiceEquipped(player)) return 0;
        return effect.getDuration();
    }

    /** 只有命中前已开启反击或已持有层数，才能在这次受击时反击。 */
    public static boolean ready(Player player) {
        return ready((LivingEntity) player);
    }

    public static boolean ready(LivingEntity player) {
        return charges(player) > 0 || isActive(player);
    }

    public static boolean onHit(Player player) {
        return onHit((LivingEntity) player);
    }

    public static boolean onHit(LivingEntity player) {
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
        if (player instanceof Player owner) CombatGoals.opening(owner, spent);
        if (SouriSignItem.isEquipped(player)) {
            int old = SouriSignManager.getGoldScales(player);
            SouriSignManager.addGoldScale(player);
            if (player instanceof Player owner) {
                var run = Attempt.find(owner, "carp");
                if (run != null && run.ready && SouriSignManager.getGoldScales(owner) > old && ++run.count == 2)
                    Adv.award(owner, "h61");
            }
        }
        return true;
    }

    private static boolean canAct(LivingEntity player) {
        return player != null && !player.level().isClientSide() && player.isAlive();
    }

    public static void reconcile(Player player) {
        reconcile((LivingEntity) player);
    }

    public static void reconcile(LivingEntity player) {
        if (player.hasEffect(ModEffects.counterEffect()) && !isActive(player)) {
            PlayerEffectProtection.removeNow(player, ModEffects.counterEffect());
        }
    }
}
