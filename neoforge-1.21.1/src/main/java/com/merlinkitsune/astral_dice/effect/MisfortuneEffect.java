package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 「厄运」:符卡-祸(zhao 专属牌)的**层数镜像效果**。
 *
 * <p><b>层数 == 持有者当前持有的符卡-祸张数</b>(层数 = {@code amplifier + 1};
 * 计数源 = **主物品栏** {@code player.getInventory().items},与
 * {@code item/chip/SmartWatchChipItem#countCards} 同口径 ⇒ 放进普通容器后不再计入);
 * 层数只由 {@code item/card/HuoCardItem} 的玩家级 tick 按实际张数镜像,
 * 与「每 2:00 周期伤害」的计时器**完全解耦**(计时器见
 * {@code ModAttachments#HUO_CARD_NEXT_DAMAGE_TICK}:张数在 >0 区间的增减不改写它,
 * 伤害取结算时刻的张数)。
 *
 * <p>与「反击」({@link RenCounterEffect})同款:本效果**不提供任何属性修饰符、不产生周期反噬**,
 * 只是把服务端附件/背包真相镜像成 HUD 图标 + 层数;张数归 0 时由镜像方移除
 * (N=0 ⇒ 既无该效果、也无周期伤害)。
 *
 * <p><b>降层必须"先移除再施加"</b>:原版 {@code MobEffectInstance#update} 只接受**更高**的 amplifier
 * (低层实例只会被塞进 {@code hiddenEffect}),直接 {@code addEffect} 低层实例会让可见层数永不下降
 * —— 与 {@code effect/ChargeEffect} 同一坑同一写法。
 *
 * <p>图标 = {@code images/厄运.png}(实装路径 {@code textures/mob_effect/misfortune.png})。
 */
public class MisfortuneEffect extends MobEffect {
    /** 效果时长(无限;层数归 0 时由镜像方移除) */
    public static final int DURATION_TICKS = MobEffectInstance.INFINITE_DURATION;

    public MisfortuneEffect() {
        super(MobEffectCategory.HARMFUL, 0x5B2C6F);
    }

    /** 当前「厄运」层数(无效果为 0) */
    public static int getStacks(Player player) {
        return getStacks((LivingEntity) player);
    }

    public static int getStacks(LivingEntity holder) {
        if (holder == null) return 0;
        MobEffectInstance instance = holder.getEffect(ModEffects.MISFORTUNE);
        return instance != null ? instance.getAmplifier() + 1 : 0;
    }

    /**
     * 把「厄运」层数镜像为 {@code count}(0 = 移除效果)。
     * 层数已等于目标值时不做任何写入(避免每 20 tick 的重复同步包)。
     */
    public static void mirror(Player player, int count) {
        mirror((LivingEntity) player, count);
    }

    public static void mirror(LivingEntity holder, int count) {
        if (holder == null || holder.level().isClientSide()) return;
        int current = getStacks(holder);
        if (current == count) return;
        ModEffectRemoval.remove(holder, ModEffects.MISFORTUNE);
        if (count > 0) {
            holder.addEffect(new MobEffectInstance(ModEffects.MISFORTUNE,
                    DURATION_TICKS, count - 1, false, false, true));
        }
    }

    /** 清空「厄运」效果(测试脚手架 / 死亡清场用) */
    public static void clear(Player player) {
        clear((LivingEntity) player);
    }

    public static void clear(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        ModEffectRemoval.remove(holder, ModEffects.MISFORTUNE);
    }
}
