package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.chip.AbyssReagentChipItem;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

/** 玩家级治愈层数。装备发放与一分钟结算共用独立计时器。 */
public final class HealingManager {
    /** 治愈点上限(固定 32 点,不再随最大生命值变化) */
    public static final int HEALING_POINT_CAP = 32;
    public static final int HEALING_TIMER_SECONDS = 60;
    private static final long HEALING_PERIOD_TICKS = HEALING_TIMER_SECONDS * 20L;
    public static final int MEDKIT_EMERGENCY_POINTS = 1;
    public static final int MEDKIT_COMPLETE_POINTS = 3;

    // 登录和重生时饰品后端可能重放 onEquip，装备发放按筹码去重。
    /** 装备触发闸门位:紧急医疗箱(见 {@link #claimMedkitEquipGrant}) */
    public static final int GRANT_BIT_MEDKIT_EMERGENCY = 1;
    /** 装备触发闸门位:完备医疗箱 */
    public static final int GRANT_BIT_MEDKIT_COMPLETE = 1 << 1;
    // 与医疗箱共用已持久化的装备位图，保留原来的存档键名。
    private static final int RETAINED_ABYSS_REAGENT_BIT = 1 << 2;
    /** 账本每件占 4 bit(名义值最大 3,4 bit 足够) */
    private static final int MEDKIT_GRANT_AMOUNT_BITS = 4;

    private static int medkitGrantShift(int bit) {
        return Integer.numberOfTrailingZeros(bit) * MEDKIT_GRANT_AMOUNT_BITS;
    }

    /** 申领本件的一次性装备触发:未申领过则置位并返回 true(重复调用 / Curios 重放返回 false)。 */
    public static boolean claimMedkitEquipGrant(Player player, int bit) {
        int flags = ModAttachments.getMedkitEquipGrantFlags(player);
        if ((flags & bit) != 0) return false;
        ModAttachments.setMedkitEquipGrantFlags(player, flags | bit);
        return true;
    }

    /** 卸下筹码后允许下一次装备发放。 */
    public static void releaseMedkitEquipGrant(Player player, int bit) {
        int flags = ModAttachments.getMedkitEquipGrantFlags(player);
        if ((flags & bit) != 0) {
            ModAttachments.setMedkitEquipGrantFlags(player, flags & ~bit);
        }
    }

    /** 读出本件「本次装备会话实际获得的治愈层数」(0 = 无待回撤额度)。 */
    public static int grantedMedkitPoints(Player player, int bit) {
        return (ModAttachments.getMedkitEquipGrantAmounts(player) >>> medkitGrantShift(bit)) & 0xF;
    }

    private static void addGrantedMedkitPoints(Player player, int bit, int amount) {
        int shift = medkitGrantShift(bit);
        int packed = ModAttachments.getMedkitEquipGrantAmounts(player);
        int next = Math.max(0, Math.min(0xF, ((packed >>> shift) & 0xF) + amount));
        ModAttachments.setMedkitEquipGrantAmounts(player, (packed & ~(0xF << shift)) | (next << shift));
    }

    private static void clearGrantedMedkitPoints(Player player, int bit) {
        int shift = medkitGrantShift(bit);
        int packed = ModAttachments.getMedkitEquipGrantAmounts(player);
        ModAttachments.setMedkitEquipGrantAmounts(player, packed & ~(0xF << shift));
    }

    /** 为本次新装备的医疗箱发放基础治愈层数。 */
    public static void triggerMedkitOnEquip(Player player) {
        if (player.level().isClientSide() || !player.isAlive() || !CurioSlotUtil.hasDiceEquipped(player)) return;
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_EMERGENCY_CHIP.get()))) {
            equipTrigger(player, GRANT_BIT_MEDKIT_EMERGENCY, MEDKIT_EMERGENCY_POINTS);
        }
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_COMPLETE_CHIP.get()))) {
            equipTrigger(player, GRANT_BIT_MEDKIT_COMPLETE, MEDKIT_COMPLETE_POINTS);
        }
    }

    /** 单件的完整装备触发。已申领过闸门(重复调用 / Curios 重放)时整体空操作。 */
    private static void equipTrigger(Player player, int bit, int points) {
        if (!claimMedkitEquipGrant(player, bit)) return;
        int before = getPoints(player);
        add(player, points);
        int granted = getPoints(player) - before;
        if (granted > 0) addGrantedMedkitPoints(player, bit, granted);
        triggerHealing(player);
    }

    /**
     * 卸下医疗箱筹码:「卸除即扣除」—— 按账本把本次装备会话期间由**装备触发**累计获得的治愈层数回撤,
     * 并释放闸门(再次装备可再触发)。
     *
     * <p>⚠️ 层数是**共享的单一数值池**,回撤可能超过当前层数(已被 1:00 结算减半、被其它来源消耗)
     * ⇒ 按 {@code max(0, ...)} 截断,差额不再追讨(绝不回退到负值)。
     */
    public static void revokeMedkitOnUnequip(Player player, int bit) {
        int granted = grantedMedkitPoints(player, bit);
        clearGrantedMedkitPoints(player, bit);
        releaseMedkitEquipGrant(player, bit);
        if (granted <= 0) return;
        ModAttachments.setHealingPoints(player, Math.max(0, getPoints(player) - granted));
        updateEffect(player);
    }

    private HealingManager() {
    }

    // ── 点数读取 ──────────────────────────────────────────────────────────────

    /** 当前治愈点(单一数值池,恒 ≥ 0),供显示/回血/美工刀增伤使用 */
    public static int getPoints(Player player) {
        return ModAttachments.getHealingPoints(player);
    }

    /**
     * 治愈点上限 = 固定 32 点(不再随最大生命值变化)。
     */
    public static int getCap(Player player) {
        return HEALING_POINT_CAP;
    }

    // ── 点数增减 ─────────────────────────────────────────────────────────────

    /**
     * 获得治愈点(纯加点,受上限;不立即回血——回血统一在触发骰神赐福时结算)。
     * 返回增加后的总治愈点。
     */
    public static int add(Player player, int amount) {
        if (player.level().isClientSide() || !player.isAlive()) return getPoints(player);
        int cap = getCap(player);
        int newPoints = Math.min(getPoints(player) + amount, cap);
        ModAttachments.setHealingPoints(player, newPoints);
        updateEffect(player);
        return newPoints;
    }

    /**
     * 消耗治愈点(按总点扣除,下限 0),返回实际消耗的量。
     */
    public static int spend(Player player, int amount) {
        if (player.level().isClientSide()) return 0;
        int total = getPoints(player);
        int spent = Math.min(total, amount);
        if (spent > 0) {
            ModAttachments.setHealingPoints(player, total - spent);
            updateEffect(player);
        }
        return spent;
    }

    /** 玩家死亡时清除治愈层数、计时与装备发放记录。 */
    public static void clear(Player player) {
        if (player.level().isClientSide()) return;
        ModAttachments.setHealingPoints(player, 0);
        ModAttachments.setHealingTimerEnd(player, 0);
        ModAttachments.setMedkitEquipGrantFlags(player, 0);
        ModAttachments.setMedkitEquipGrantAmounts(player, 0);
        ModAttachments.releaseAbyssReagentGrant(player);
        ModEffectRemoval.remove(player, ModEffects.HEALING);
    }

    /** 重生时为保留的筹码登记装备状态，使 onEquip 重放不会回填层数。 */
    public static void resetAfterDeath(Player player) {
        clear(player);
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_EMERGENCY_CHIP.get()))) {
            claimMedkitEquipGrant(player, GRANT_BIT_MEDKIT_EMERGENCY);
        }
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_COMPLETE_CHIP.get()))) {
            claimMedkitEquipGrant(player, GRANT_BIT_MEDKIT_COMPLETE);
        }
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.ABYSS_REAGENT_CHIP.get()))) {
            claimMedkitEquipGrant(player, RETAINED_ABYSS_REAGENT_BIT);
        }
    }

    public static boolean claimAbyssReagentEquip(Player player) {
        int equipFlags = ModAttachments.getMedkitEquipGrantFlags(player);
        return (equipFlags & RETAINED_ABYSS_REAGENT_BIT) == 0 && ModAttachments.claimAbyssReagentGrant(player);
    }

    public static void revokeAbyssReagentOnUnequip(Player player) {
        releaseMedkitEquipGrant(player, RETAINED_ABYSS_REAGENT_BIT);
        if (!ModAttachments.hasAbyssReagentGrant(player)) return;
        ModAttachments.releaseAbyssReagentGrant(player);
        spend(player, AbyssReagentChipItem.EQUIP_POINTS);
    }

    public static void onBlessingTriggered(Player player) {
        if (player.level().isClientSide() || !player.isAlive()) return;
        long timerEnd = ModAttachments.getHealingTimerEnd(player);
        if (timerEnd > 0 && player.level().getGameTime() >= timerEnd) {
            onTimerEnded(player);
            return;
        }
        if (timerEnd == 0 && (getPoints(player) > 0 || equippedBasePoints(player) > 0)) {
            ModAttachments.setHealingTimerEnd(player, player.level().getGameTime() + HEALING_PERIOD_TICKS);
        }
        triggerHealing(player);
    }

    /** 先将现有层数减半并向下取整，再补给装备的筹码，最后回血。 */
    private static void onTimerEnded(Player player) {
        int points = Math.min(HEALING_POINT_CAP, getPoints(player) / 2 + equippedBasePoints(player));
        ModAttachments.setHealingPoints(player, points);
        long nextEnd = points > 0 ? player.level().getGameTime() + HEALING_PERIOD_TICKS : 0;
        ModAttachments.setHealingTimerEnd(player, nextEnd);
        AbyssReagentChipItem.onPeriodicHealing(player, triggerHealing(player));
        updateEffect(player);
    }

    /** 返回这一轮实际恢复的生命值，供周期筹码结算。 */
    private static float triggerHealing(Player player) {
        int total = getPoints(player);
        float before = player.getHealth();
        if (total <= 0 || before >= player.getMaxHealth()) return 0;
        player.heal(total * 2);
        return Math.max(0, player.getHealth() - before);
    }

    private static int equippedBasePoints(Player player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return 0;
        int points = 0;
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_EMERGENCY_CHIP.get()))) {
            points += MEDKIT_EMERGENCY_POINTS;
        }
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_COMPLETE_CHIP.get()))) {
            points += MEDKIT_COMPLETE_POINTS;
        }
        if (AbyssReagentChipItem.isEquipped(player)) {
            points += AbyssReagentChipItem.BOON_POINTS;
        }
        return points;
    }

    public static void tick(Player player) {
        if (player.level().isClientSide() || !player.isAlive()) return;
        if (getPoints(player) > HEALING_POINT_CAP) {
            ModAttachments.setHealingPoints(player, HEALING_POINT_CAP);
        }
        long timerEnd = ModAttachments.getHealingTimerEnd(player);
        if (timerEnd > 0 && player.level().getGameTime() >= timerEnd) {
            onTimerEnded(player);
        } else {
            updateEffect(player);
        }
    }

    /** 指示器显示当前层数和独立治愈周期的剩余时间。 */
    public static void updateEffect(Player player) {
        if (player.level().isClientSide() || !player.isAlive()) return;
        int total = getPoints(player);
        if (total <= 0) {
            ModEffectRemoval.remove(player, ModEffects.HEALING);
            return;
        }
        long now = player.level().getGameTime();
        long timerEnd = ModAttachments.getHealingTimerEnd(player);
        if (timerEnd == 0) {
            timerEnd = now + HEALING_PERIOD_TICKS;
            ModAttachments.setHealingTimerEnd(player, timerEnd);
        }
        int remain = (int) Math.max(1L, timerEnd - now);
        // 效果已存在、层级一致且剩余充足时不重复施加,避免每 tick 触发效果更新/同步包。
        MobEffectInstance existing = player.getEffect(ModEffects.HEALING);
        if (existing != null && existing.getAmplifier() == total - 1 && Math.abs(existing.getDuration() - remain) <= 1) return;
        // 层级下降(治愈点被减半/消耗)时必须先移除旧实例:原版 MobEffectInstance#update 只接受
        // 更高的 amplifier,直接 addEffect 低层实例会被忽略(只进 hiddenEffect),HUD 等级会停在旧值。
        if (existing != null && existing.getAmplifier() > total - 1) {
            ModEffectRemoval.remove(player, ModEffects.HEALING);
        }
        MobEffectInstance instance =
                new MobEffectInstance(ModEffects.HEALING, remain, total - 1, false, false, true);
        player.addEffect(instance);
        // ⚠️ 本效果自 2026-09-30 起是**有限时长**,会进入 EffectTimerGuard 的记账
        // (自定义效果由 MobEffectEvent.Added 统一记录);而效果已存在时原版只发 Changed、
        // Added 不触发 ⇒ 守卫的结束刻不会刷新,下一 tick 会把时长截断回旧值。
        // 故此处显式同步一次(record 内部取 max,不会缩短)。
        if (existing != null) {
            EffectTimerGuard.record(player, instance);
        }
    }    /**
     * 装备的深渊试剂在**触发骰神赐福**与**每 1:00 治愈结算**两条入口各 +2 治愈点
     * (2026-10-15 用户裁决「与医疗箱同口径」;加点时机与 {@link #addMedkitPoints} 完全一致,
     * 受 {@link #HEALING_POINT_CAP} 上限约束)。
     * <p>⚠️ 卸下时的 -2 仍走 {@code spend(2)} 的**名义值**口径(不做按账本回撤),与医疗箱不同 ——
     * 见 {@code AbyssReagentChipItem} 类头的取舍说明。
     */
    private static void addAbyssReagentPoints(Player player) {
        if (!com.merlinkitsune.astral_dice.item.chip.AbyssReagentChipItem.isEquipped(player)) return;
        add(player, com.merlinkitsune.astral_dice.item.chip.AbyssReagentChipItem.BOON_POINTS);
    }


}
