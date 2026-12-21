package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.Map;

@Mixin(LivingEntity.class)
abstract class NancyLuInvisibilityMixin {
    @Redirect(method = "updateInvisibilityStatus", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean astralDice$includeCloakInInvisibility(LivingEntity entity, Holder<MobEffect> effect) {
        return entity.hasEffect(effect) || astralDice$hasCloak()
                || (Object) this instanceof Player player && player.hasEffect(ModEffects.INKSHADOW_PLACING);
    }

    @Redirect(method = "updateSynchronizedMobEffectParticles", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;values()Ljava/util/Collection;", ordinal = 0))
    private Collection<MobEffectInstance> astralDice$hidePotionParticles(Map<Holder<MobEffect>, MobEffectInstance> effects) {
        if (!astralDice$hasCloak()) return effects.values();
        return effects.values().stream().filter(effect -> !effect.is(MobEffects.INVISIBILITY)).toList();
    }

    @Unique
    private boolean astralDice$hasCloak() {
        return (Object) this instanceof LivingEntity living && living.hasEffect(ModEffects.HIRO_STEALTH);
    }
}
