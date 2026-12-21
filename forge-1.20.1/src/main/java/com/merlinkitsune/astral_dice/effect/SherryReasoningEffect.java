package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 「推理时间」:怪力侦探立牌(sherry)专属资源的**层数镜像效果**(1.20.1 Forge 移植版)。
 *
 * <p><b>层数真值 == 附件 {@code ModAttachments#SHERRY_REASONING_LAYERS}</b>(层数 = {@code amplifier + 1},
 * 上限 {@code SherrySignItem.MAX_REASONING} = 4);本效果**不提供任何属性修饰符、不产生周期反噬**,
 * 只把附件真值镜像成 HUD 图标 + 层数,层数归 0 时由镜像方移除(与「狐光」{@link HuguangEffect} 同款写法)。
 *
 * <p><b>为什么层数不放效果里(与「精密技巧」{@link WeaknessRevealEffect} 的关键差异)</b>:
 * 用户要求「玩家**死亡不清**推理时间」,而 mob effect 实例在死亡重生时会被清空 ⇒ 真值只能放附件
 * (1.20.1 由 {@code AstralData#onPlayerClone} 的死亡保留白名单实现,对应 1.21.1 的
 * {@code AttachmentType.Builder#copyOnDeath()})。本效果纯粹是可丢弃、可重建的**显示载体**。
 *
 * <p><b>降层必须"先移除再施加"</b>:原版 {@code MobEffectInstance#update} 只接受更高的 amplifier
 * (低层实例只会被塞进 {@code hiddenEffect}),直接 {@code addEffect} 低层实例会让可见层数永不下降。
 *
 * <p>图标 = 与立牌相同的图(实装路径 {@code textures/mob_effect/sherry_reasoning.png},
 * 自 {@code textures/item/sherry_sign.png} 逐字节复制)。**两线逐字同形,仅注册项类型不同**
 * (本线 {@code ModEffects.SHERRY_REASONING} 是 {@code RegistryObject},故一律加 {@code .get()})。
 */
public class SherryReasoningEffect extends MobEffect {
    /**
     * 效果时长:由「无限」改为 **1 分钟** —— 与「精密技巧」同款的独立计时器,
     * 效果自然到期即把附件真值减 1 并重置本时长(见 {@code combat/DiceCombatEvents#onPassiveStackExpired})。
     * 层数归 0 时仍由镜像方移除。
     */
    public static final int DURATION_TICKS = 20 * 60;

    public SherryReasoningEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8C5A3C);
    }

    /** 当前「推理时间」层数(无效果为 0) */
    public static int getStacks(Player player) {
        return getStacks((LivingEntity) player);
    }

    public static int getStacks(LivingEntity player) {
        if (player == null) return 0;
        MobEffectInstance instance = player.getEffect(ModEffects.SHERRY_REASONING.get());
        return instance != null ? instance.getAmplifier() + 1 : 0;
    }

    /** 把已积累的层数镜像为带计时的效果，0 层时移除。 */
    public static void mirror(Player player, int count) {
        mirror((LivingEntity) player, count, false);
    }

    public static void mirror(LivingEntity player, int count) {
        mirror(player, count, false);
    }

    /** 仅显示队友联动下限时，效果不参与层数衰减。 */
    public static void mirror(Player player, int count, boolean minimumOnly) {
        mirror((LivingEntity) player, count, minimumOnly);
    }

    public static void mirror(LivingEntity player, int count, boolean minimumOnly) {
        if (player == null || player.level().isClientSide()) return;
        MobEffectInstance current = player.getEffect(ModEffects.SHERRY_REASONING.get());
        if (current != null) {
            if (current.getAmplifier() + 1 == count && current.isInfiniteDuration() == minimumOnly) return;
            ModEffectRemoval.remove(player, ModEffects.SHERRY_REASONING.get());
        }
        if (count > 0) {
            int duration = minimumOnly ? MobEffectInstance.INFINITE_DURATION : DURATION_TICKS;
            player.addEffect(new MobEffectInstance(ModEffects.SHERRY_REASONING.get(), duration, count - 1, false, false, true));
        }
    }

    /** 清空效果实例(层数真值另由附件负责;卸下立牌与测试脚手架用) */
    public static void clear(Player player) {
        clear((LivingEntity) player);
    }

    public static void clear(LivingEntity player) {
        if (player == null || player.level().isClientSide()) return;
        ModEffectRemoval.remove(player, ModEffects.SHERRY_REASONING.get());
    }
}
