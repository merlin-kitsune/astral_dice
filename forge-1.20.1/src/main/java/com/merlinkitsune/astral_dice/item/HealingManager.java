package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.chip.AbyssReagentChipItem;
import com.merlinkitsune.astral_dice.item.sign.LuluPotential;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 玩家级治愈层数。装备发放与一分钟结算共用独立计时器。 */
public final class HealingManager {
    /** 治愈点上限(固定 20 点,不再随最大生命值变化) */
    public static final int HEALING_POINT_CAP = AstralGameplayConstants.MAX_HEALING;
    public static final int HEALING_TIMER_SECONDS = 60;
    private static final long HEALING_PERIOD_TICKS = HEALING_TIMER_SECONDS * 20L;
    private static final String HEALING_EFFECT_ID = "astral_dice:healing";
    public static final int MEDKIT_EMERGENCY_POINTS = 1;
    public static final int MEDKIT_COMPLETE_POINTS = 3;

    // 登录和重生时饰品后端可能重放 onEquip，装备发放按筹码去重。
    /** 装备触发闸门位:紧急医疗箱(见 {@link #claimMedkitEquipGrant}) */
    public static final int GRANT_BIT_MEDKIT_EMERGENCY = 1;
    /** 装备触发闸门位:完备医疗箱 */
    public static final int GRANT_BIT_MEDKIT_COMPLETE = 1 << 1;
    // 兼容先前测试构建保存的重生防重标记。
    private static final int LEGACY_RETAINED_ABYSS_REAGENT_BIT = 1 << 2;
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
        grantEquippedMedkits(player, true);
    }

    private static void grantEquippedMedkits(Player player, boolean healOnGrant) {
        if (player.level().isClientSide() || !player.isAlive() || !CurioSlotUtil.hasDiceEquipped(player)) return;
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_EMERGENCY_CHIP.get()))) {
            equipTrigger(player, GRANT_BIT_MEDKIT_EMERGENCY, MEDKIT_EMERGENCY_POINTS, healOnGrant);
        }
        if (CurioSlotUtil.hasAnyCurioMatching(player, stack -> stack.is(ModItems.MEDKIT_COMPLETE_CHIP.get()))) {
            equipTrigger(player, GRANT_BIT_MEDKIT_COMPLETE, MEDKIT_COMPLETE_POINTS, healOnGrant);
        }
    }

    /** 为单件医疗箱发放并记录层数，装备回调重放时跳过已发放的筹码。 */
    private static void equipTrigger(Player player, int bit, int points, boolean healOnGrant) {
        if (!claimMedkitEquipGrant(player, bit)) return;
        int before = getPoints(player);
        add(player, points);
        int granted = getPoints(player) - before;
        if (granted > 0) addGrantedMedkitPoints(player, bit, granted);
        if (healOnGrant) triggerHealing(player);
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
        revokeGrant(player, granted);
    }

    // 回收装备赠送的层数不属于技能消耗。
    private static void revokeGrant(Player player, int granted) {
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
     * 治愈点上限 = 固定 20 点(不再随最大生命值变化)。
     */
    public static int getCap(Player player) {
        return HEALING_POINT_CAP;
    }

    // ── 点数增减 ─────────────────────────────────────────────────────────────

    /**
     * 增加治愈层数并同步指示器。本方法只处理层数。
     * 返回增加后的总治愈点。
     */
    public static int add(Player player, int amount) {
        if (amount < 0) {
            if (player.isAlive()) spend(player, (int) Math.min(-(long) amount, HEALING_POINT_CAP));
            return getPoints(player);
        }
        return add((LivingEntity) player, amount);
    }

    static int add(LivingEntity holder, int amount) {
        int before = ModAttachments.getHealingPoints(holder);
        if (holder.level().isClientSide() || !holder.isAlive()) return before;
        int newPoints = (int) Math.min((long) before + amount, HEALING_POINT_CAP);
        ModAttachments.setHealingPoints(holder, newPoints);
        updateEffect(holder);
        return newPoints;
    }

    /**
     * 消耗治愈点(按总点扣除,下限 0),返回实际消耗的量。
     */
    public static int spend(Player player, int amount) {
        if (amount <= 0 || player.level().isClientSide()) return 0;
        int total = getPoints(player);
        int spent = Math.min(total, amount);
        if (spent > 0) {
            ModAttachments.setHealingPoints(player, total - spent);
            updateEffect(player);
            LuluPotential.onSpent(player, spent);
        }
        return spent;
    }

    /** 玩家死亡时清除治愈层数、计时与装备发放记录。 */
    public static void clear(Player player) {
        if (player.level().isClientSide()) return;
        LuluPotential.resetProgress(player);
        ModAttachments.setHealingPoints(player, 0);
        ModAttachments.setHealingTimerEnd(player, 0);
        ModAttachments.setMedkitEquipGrantFlags(player, 0);
        ModAttachments.setMedkitEquipGrantAmounts(player, 0);
        ModAttachments.releaseAbyssReagentGrant(player);
        ModEffectRemoval.remove(player, ModEffects.HEALING.get());
    }

    /** 死亡已清空治愈。重生后复用装备发放记录，为保留的筹码回填基础层数。 */
    public static void replenishAfterDeath(Player player) {
        grantEquippedMedkits(player, false);
        grantAbyssReagentBase(player);
    }

    public static void grantAbyssReagentBase(Player player) {
        if (player.level().isClientSide() || !player.isAlive() || !AbyssReagentChipItem.isEquipped(player)) return;
        int equipFlags = ModAttachments.getMedkitEquipGrantFlags(player);
        if ((equipFlags & LEGACY_RETAINED_ABYSS_REAGENT_BIT) == 0 && ModAttachments.claimAbyssReagentGrant(player)) {
            add(player, AbyssReagentChipItem.EQUIP_POINTS);
        }
    }

    public static void revokeAbyssReagentOnUnequip(Player player) {
        boolean legacyGrant = (ModAttachments.getMedkitEquipGrantFlags(player) & LEGACY_RETAINED_ABYSS_REAGENT_BIT) != 0;
        if (!legacyGrant && !ModAttachments.hasAbyssReagentGrant(player)) return;
        releaseMedkitEquipGrant(player, LEGACY_RETAINED_ABYSS_REAGENT_BIT);
        ModAttachments.releaseAbyssReagentGrant(player);
        revokeGrant(player, AbyssReagentChipItem.EQUIP_POINTS);
    }

    /** 登录时恢复旧存档的治愈周期。装备基础筹码但未保存计时的空池从完整周期开始。 */
    public static void resumeOnLogin(Player player) {
        if (player.level().isClientSide() || !player.isAlive()) return;
        if (ModAttachments.getHealingTimerEnd(player) == 0 && getPoints(player) == 0
                && equippedBasePoints(player) > 0) {
            ModAttachments.setHealingTimerEnd(player, player.level().getGameTime() + HEALING_PERIOD_TICKS);
        }
        tick(player);
    }

    /** 先将现有层数减半并向下取整，再补给装备的筹码，最后回血。 */
    private static void onTimerEnded(Player player) {
        int before = getPoints(player);
        int retained = before / 2;
        int points = Math.min(HEALING_POINT_CAP, retained + equippedBasePoints(player));
        ModAttachments.setHealingPoints(player, points);
        long nextEnd = points > 0 ? player.level().getGameTime() + HEALING_PERIOD_TICKS : 0;
        ModAttachments.setHealingTimerEnd(player, nextEnd);
        LuluPotential.onSpent(player, before - retained);
        AbyssReagentChipItem.onPeriodicHealing(player, triggerHealing(player));
        updateEffect(player);
    }

    /** 返回这一轮实际恢复的生命值，供周期筹码结算。 */
    private static float triggerHealing(Player player) {
        int total = getPoints(player);
        float before = player.getHealth();
        if (total <= 0 || before >= player.getMaxHealth()) return 0;
        player.heal(total * AstralGameplayConstants.HEALING_HP_PER_POINT);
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
        long timerEnd = ModAttachments.getHealingTimerEnd(player);
        if (timerEnd > 0 && player.level().getGameTime() >= timerEnd) {
            onTimerEnded(player);
        } else {
            updateEffect(player);
        }
    }

    /** 指示器显示当前层数和独立治愈周期的剩余时间。 */
    public static void updateEffect(LivingEntity holder) {
        if (holder.level().isClientSide() || !holder.isAlive()) return;
        int total = ModAttachments.getHealingPoints(holder);
        if (total <= 0) {
            ModEffectRemoval.remove(holder, ModEffects.HEALING.get());
            return;
        }
        long now = holder.level().getGameTime();
        long timerEnd = ModAttachments.getHealingTimerEnd(holder);
        if (timerEnd == 0) {
            timerEnd = now + HEALING_PERIOD_TICKS;
            ModAttachments.setHealingTimerEnd(holder, timerEnd);
        }
        int remain = (int) Math.max(1L, timerEnd - now);
        // 效果已存在、层级一致且剩余充足时不重复施加,避免每 tick 触发效果更新/同步包。
        MobEffectInstance existing = holder.getEffect(ModEffects.HEALING.get());
        if (existing != null && existing.getAmplifier() == total - 1 && Math.abs(existing.getDuration() - remain) <= 1) return;
        MobEffectInstance instance =
                new MobEffectInstance(ModEffects.HEALING.get(), remain, total - 1, false, false, true);
        if (existing == null) {
            holder.addEffect(instance);
            return;
        }

        // HUD 必须跟随附件的截止刻。原版合并会保留更长时长或更高层数。
        if (holder instanceof Player player) EffectTimerGuard.forget(player, HEALING_EFFECT_ID);
        holder.forceAddEffect(instance, null);
        if (holder instanceof Player player) EffectTimerGuard.record(player, instance);
    }
}
