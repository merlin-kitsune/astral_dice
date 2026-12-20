package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 允许原版凋灵（{@link WitherBoss}）与末影龙（{@link EnderDragon}）接受本模组的
 * 「标记」与「渊蚀印记」状态效果，避免 Boss 免疫覆写 {@code addEffect -> return false}
 * 静默吞掉这两种效果。
 *
 * <p>严格白名单：仅放行 {@code astral_dice:marked} 与 {@code astral_dice:abyss_mark}，
 * 并通过 {@code super.addEffect} 完整走原版与 NeoForge 的事件/判定链路（含
 * {@code CommonHooks.canMobEffectBeApplied} 与 {@code MobEffectEvent.Added}）；
 * 其他任何原版或第三方模组效果均直接跳过，不破坏既有免疫行为。
 */
@Mixin({WitherBoss.class, EnderDragon.class})
public abstract class BossMarkEffectMixin extends LivingEntity {

    protected BossMarkEffectMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), cancellable = true)
    private void astralDice$allowBossMarks(MobEffectInstance effectInstance, @Nullable Entity source,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (!astralDice$isAllowedBossMark(effectInstance)) return;
        cir.setReturnValue(super.addEffect(effectInstance, source));
    }

    @Unique
    private static boolean astralDice$isAllowedBossMark(MobEffectInstance effectInstance) {
        if (effectInstance == null) return false;
        Holder<MobEffect> effect = effectInstance.getEffect();
        if (effect == null) return false;
        if (ModEffects.MARKED.isBound() && effect.value() == ModEffects.MARKED.get()) return true;
        return ModEffects.ABYSS_MARK.isBound() && effect.value() == ModEffects.ABYSS_MARK.get();
    }
}
