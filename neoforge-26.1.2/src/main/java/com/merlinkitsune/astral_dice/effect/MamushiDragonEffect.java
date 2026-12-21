package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 「真龙形态」(蛟龙立牌 mamushi 的**锁存态**):无层数、无属性修饰符的**状态载体**。
 *
 * <p><b>为什么用常驻(无限)时长</b>:形态是锁存态(「觉醒 ≥ 8 且佩戴立牌」),没有自己的倒计时 ——
 * 用 {@link MobEffectInstance#INFINITE_DURATION}(前置库 {@code EffectTimerGuard} 视其为永续、不做计时守卫,
 * 与 {@code effect/ChargeEffect}、{@link ZhaoBlessingEffect} 同一写法)表达"没有自己的倒计时",
 * 施加/移除时机完全由 {@code item/sign/MamushiSignItem#onCurioTick} 的
 * {@code isDragonForm} 判定驱动(满足即 {@link #refresh} 续期,不满足即 {@link #remove})。
 *
 * <p>⚠️ **不做** {@code EffectTimerGuard} 登记:守卫按 {@code INFINITE_THRESHOLD} 自动跳过无限时长效果,
 * 本效果既不必也不得走守卫(规格 §1 效果表:不登记 {@code EffectTimerGuard})。
 *
 * <p>形态收益(攻击力 +5、主动技能取消范围限制、撕咬转龙之咆哮)一律**不挂在本效果上**:
 * 攻击修饰器读实时谓词 {@code MamushiSignItem#isDragonForm}(裁决 4 的实时口径),
 * 牌转换由 {@code MamushiSignItem#transformToDragon} 完成 ⇒ 本效果只承担玩家可见的图标与状态显示。
 *
 * <p>图标 = {@code images/蛟龙立牌.png}(与立牌本体同一张图;实装路径
 * {@code textures/mob_effect/mamushi_dragon.png},与 {@code textures/item/mamushi_sign.png} 逐字节相同,
 * 先例:nardis / zhao / teru 三批的 {@code *_privilege/_blessing/_descent.png})。
 */
public class MamushiDragonEffect extends MobEffect {
    /** 效果时长(无限;移除由 {@code MamushiSignItem#isDragonForm} 的 tick 判定驱动,而非倒计时) */
    public static final int DURATION_TICKS = MobEffectInstance.INFINITE_DURATION;

    public MamushiDragonEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x2E8B57);
    }

    /** 是否处于「真龙形态」(可见载体口径:效果实例是否存在;真正判据见 {@code MamushiSignItem#isDragonForm}) */
    public static boolean has(Player player) {
        return has((LivingEntity) player);
    }

    public static boolean has(LivingEntity holder) {
        return holder != null && holder.hasEffect(ModEffects.MAMUSHI_DRAGON);
    }

    /** 施加「真龙形态」(已存在时不重复施加) */
    public static void apply(Player player) {
        apply((LivingEntity) player);
    }

    public static void apply(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        if (holder.hasEffect(ModEffects.MAMUSHI_DRAGON)) return;
        holder.addEffect(new MobEffectInstance(ModEffects.MAMUSHI_DRAGON,
                DURATION_TICKS, 0, false, false, true));
    }

    public static void refresh(Player player) {
        refresh((LivingEntity) player);
    }

    public static void refresh(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        MobEffectInstance existing = holder.getEffect(ModEffects.MAMUSHI_DRAGON);
        if (existing == null) {
            apply(holder);
            return;
        }
        // 无限时长不随 tick 递减，故判据是"当前实例不是无限时长"
        // （兼容旧存档里曾被改写成有限时长的实例）
        if (!existing.isInfiniteDuration()) {
            holder.addEffect(new MobEffectInstance(ModEffects.MAMUSHI_DRAGON,
                    DURATION_TICKS, 0, false, false, true));
        }
    }

    /**
     * 移除「真龙形态」(走本模组统一移除通道:外部清除拦截器会拦下 {@code astral_dice:*} 效果的移除,
     * 内部通道才放行 —— 同 {@link ZhaoBlessingEffect#remove})。
     */
    public static void remove(Player player) {
        remove((LivingEntity) player);
    }

    public static void remove(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        ModEffectRemoval.remove(holder, ModEffects.MAMUSHI_DRAGON);
    }
}
