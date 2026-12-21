package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 精密技巧保留旧注册 ID，已保存的层数、计时与七咒联动继续有效。 */
public class WeaknessRevealEffect extends MobEffect {
    public static final int ATTACK_PER_STACK = 2;
    public static final int MIN_ROLL_PER_STACK = 1;
    public static final int STACKS_PER_TRIGGER = 1;
    public static final int MAX_STACKS = 4;
    /** 自然到期时扣一层，剩余层数重新计时。 */
    public static final int DURATION_TICKS = 20 * 60;

    public WeaknessRevealEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xC8A415);
    }

    public static int maxStacks(ItemStack stand) {
        return SignSkillUpgrade.MOSES_WEAKNESS_STACK_CAP.value(stand, MAX_STACKS);
    }

    public static int maxStacks(Player player) {
        return maxStacks((LivingEntity) player);
    }

    public static int maxStacks(LivingEntity player) {
        // 摘下骰子会暂停加成，仍在槽内的立牌决定已有层数的上限。
        return player != null && CurioSlotUtil.hasAnyCurioMatching(player, stack -> maxStacks(stack) > MAX_STACKS)
                ? SignSkillUpgrade.MOSES_WEAKNESS_STACK_CAP.upgradedValue() : MAX_STACKS;
    }

    /** 增加层数并重置衰减倒计时，满层时也刷新。 */
    public static void addStacks(Player player, int stacks) {
        addStacks((LivingEntity) player, stacks);
    }

    public static void addStacks(LivingEntity player, int stacks) {
        if (player == null || player.level().isClientSide() || stacks <= 0) return;
        MobEffectInstance current = player.getEffect(ModEffects.precisionEffect());
        int previous = current == null ? DiceCombatEvents.takePendingWeaknessRevealStacks(player)
                : current.getAmplifier() + 1;
        int total = (int) Math.min(maxStacks(player), (long) previous + stacks);
        applyStacks(player, current, total, DURATION_TICKS);
    }

    public static int attackPerStack(Player player) {
        return com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player, "sign", "moses_sign",
                "attackPerStack", ATTACK_PER_STACK);
    }

    public static int attackBonus(Player player) {
        return attackBonus((LivingEntity) player);
    }

    public static int attackBonus(LivingEntity player) {
        return attackPerStack(player instanceof Player owner ? owner : null) * getStacks(player);
    }

    public static int minimumRoll(int stacks) {
        return Math.min(6, 1 + MIN_ROLL_PER_STACK * stacks);
    }

    public static int getStacks(Player player) {
        return getStacks((LivingEntity) player);
    }

    public static int getStacks(LivingEntity player) {
        if (player == null) return 0;
        MobEffectInstance instance = player.getEffect(ModEffects.precisionEffect());
        return effectiveStacks(player, instance);
    }

    private static int effectiveStacks(LivingEntity player, MobEffectInstance instance) {
        if (instance == null) return 0;
        int stacks = instance.getAmplifier() + 1;
        return stacks > MAX_STACKS ? Math.min(stacks, maxStacks(player)) : stacks;
    }

    /** 在原效果移除后重施剩余层数。 */
    public static void applyDecayed(Player player, int expiredAmplifier) {
        applyDecayed((LivingEntity) player, expiredAmplifier);
    }

    public static void applyDecayed(LivingEntity player, int expiredAmplifier) {
        if (player == null || player.level().isClientSide()
                || !SignEquipCheck.hasSign(player, ModItems.MOSES_SIGN.get())
                || player.hasEffect(ModEffects.precisionEffect())) return;
        if (expiredAmplifier > 0) {
            applyStacks(player, null, Math.min(expiredAmplifier, maxStacks(player)), DURATION_TICKS);
        }
    }

    private static void applyStacks(LivingEntity player, MobEffectInstance current, int stacks, int duration) {
        if (current != null && (current.getAmplifier() >= stacks || current.getDuration() > duration)) {
            ModEffectRemoval.remove(player, ModEffects.precisionEffect());
        }
        player.addEffect(new MobEffectInstance(ModEffects.precisionEffect(), duration, stacks - 1, false, true, true));
    }

    public static void removeAll(Player player) {
        removeAll((LivingEntity) player);
    }

    public static void removeAll(LivingEntity player) {
        if (player == null || player.level().isClientSide()) return;
        ModEffectRemoval.remove(player, ModEffects.precisionEffect());
    }
}
