package com.merlinkitsune.astral_dice.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(LivingEntity.class)
abstract class NancyLuInvisibilityMixin {
    @ModifyExpressionValue(method = "updateInvisibilityStatus", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean astralDice$includeCloakInInvisibility(boolean invisible) {
        return invisible || astralDice$hasCloak()
                || (Object) this instanceof Player player && player.hasEffect(ModEffects.INKSHADOW_PLACING);
    }

    @ModifyExpressionValue(method = "updateSynchronizedMobEffectParticles", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;values()Ljava/util/Collection;", ordinal = 0))
    private Collection<MobEffectInstance> astralDice$hidePotionParticles(Collection<MobEffectInstance> effects) {
        if (!astralDice$hasCloak()) return effects;
        // 隐身药水可独立存续，完全隐身期间暂时不向客户端同步其粒子。
        return effects.stream().filter(effect -> !effect.is(MobEffects.INVISIBILITY)).toList();
    }

    private boolean astralDice$hasCloak() {
        return (Object) this instanceof LivingEntity living && living.hasEffect(ModEffects.HIRO_STEALTH);
    }
}
