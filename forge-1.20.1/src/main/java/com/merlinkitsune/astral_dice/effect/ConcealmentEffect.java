package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.item.MarkManager;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 隐匿（秘密侦探「隐匿调查」核心状态，I / II / III 三级，时长 1:00）。
 *
 * <ul>
 *   <li>刚获得时阻止敌对生物索敌；对任意其他目标发动有效攻击后恢复索敌，但效果本身保留至到期。</li>
 *   <li>I / II 级攻击力 +2；III 级攻击力 +3。</li>
 *   <li>II 级攻击带「标记」目标追加 标记层数 × 1.0 伤害；III 级追加 标记层数 × 2.0 伤害。</li>
 * </ul>
 */
public class ConcealmentEffect extends MobEffect {
    private static final Set<UUID> AGGRO_BROKEN = ConcurrentHashMap.newKeySet();

    public ConcealmentEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8A7FB5);
    }

    /** 施加/刷新隐匿（默认 I 级）。 */
    public static void apply(Player player, int durationTicks) {
        apply((LivingEntity) player, durationTicks, 0);
    }

    public static void apply(LivingEntity holder, int durationTicks) {
        apply(holder, durationTicks, 0);
    }

    /** 施加/刷新指定等级的隐匿（amplifier 0/1/2），并重置为未被索敌状态。 */
    public static void apply(Player player, int durationTicks, int amplifier) {
        apply((LivingEntity) player, durationTicks, amplifier);
    }

    public static void apply(LivingEntity holder, int durationTicks, int amplifier) {
        if (holder == null || holder.level().isClientSide()) return;
        int clampedAmp = Math.max(0, Math.min(2, amplifier));
        AGGRO_BROKEN.remove(holder.getUUID());
        // 避免低级刷新无法覆盖高级时残留状态，直接按本次隐匿隐匿调查施加新实例。
        MobEffectInstance existing = holder.getEffect(ModEffects.CONCEALMENT.get());
        if (existing != null && existing.getAmplifier() > clampedAmp) {
            com.merlinkitsune.starengine.event.ModEffectRemoval.remove(holder, ModEffects.CONCEALMENT.get());
        }
        holder.addEffect(new MobEffectInstance(ModEffects.CONCEALMENT.get(), durationTicks, clampedAmp, false, true));
    }

    /** 当前是否持有隐匿效果。 */
    public static boolean has(Player player) {
        return has((LivingEntity) player);
    }

    public static boolean has(LivingEntity holder) {
        return holder != null && holder.hasEffect(ModEffects.CONCEALMENT.get());
    }

    /** 当前是否仍阻止敌对生物索敌（持有隐匿且尚未发动攻击破除索敌）。 */
    public static boolean blocksMobTargeting(Player player) {
        return blocksMobTargeting((LivingEntity) player);
    }

    public static boolean blocksMobTargeting(LivingEntity holder) {
        return has(holder) && !AGGRO_BROKEN.contains(holder.getUUID());
    }

    /** 对任意其他目标发动攻击后恢复敌对生物索敌（保留隐匿效果本身的攻强与追伤增益）。 */
    public static void breakOnAttack(Player player) {
        breakOnAttack((LivingEntity) player);
    }

    public static void breakOnAttack(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        if (!holder.hasEffect(ModEffects.CONCEALMENT.get())) return;
        if (holder instanceof Player player) {
            var stage = Attempt.find(player, "investigation");
            if (stage != null) stage.ready = true;
        }
        AGGRO_BROKEN.add(holder.getUUID());
    }

    public static void clearAggroBroken(Player player) {
        clearAggroBroken((LivingEntity) player);
    }

    public static void clearAggroBroken(LivingEntity holder) {
        if (holder != null) AGGRO_BROKEN.remove(holder.getUUID());
    }

    public static void clearAggroBroken(UUID uuid) {
        if (uuid != null) AGGRO_BROKEN.remove(uuid);
    }

    /** 隐匿期间攻击力加成：I / II 级 +2，III 级 +3。 */
    public static int attackBonus(LivingEntity attacker) {
        if (attacker == null) return 0;
        MobEffectInstance effect = attacker.getEffect(ModEffects.CONCEALMENT.get());
        if (effect == null) return 0;
        return effect.getAmplifier() >= 2 ? 3 : 2;
    }

    /** 隐匿 II / III 对带标记目标的追加伤害（保留小数）。 */
    public static double markedBonusDamage(LivingEntity attacker, LivingEntity victim) {
        if (attacker == null || victim == null || attacker == victim) return 0.0D;
        MobEffectInstance effect = attacker.getEffect(ModEffects.CONCEALMENT.get());
        if (effect == null || effect.getAmplifier() < 1) return 0.0D;
        int marks = MarkManager.getLevel(victim);
        if (marks <= 0) return 0.0D;
        if (effect.getAmplifier() == 1) {
            return marks;
        }
        return marks * 2.0D;
    }
}
