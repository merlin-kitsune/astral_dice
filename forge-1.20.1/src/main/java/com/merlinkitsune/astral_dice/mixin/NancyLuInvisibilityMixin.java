package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;

@Mixin(LivingEntity.class)
abstract class NancyLuInvisibilityMixin {
    @Redirect(method = "updateInvisibilityStatus", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z"))
    private boolean astralDice$includeCloakInInvisibility(LivingEntity entity, MobEffect effect) {
        return entity.hasEffect(effect) || astralDice$hasCloak()
                || (Object) this instanceof Player player && player.hasEffect(ModEffects.INKSHADOW_PLACING.get());
    }

    @ModifyArg(method = "updateInvisibilityStatus", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/alchemy/PotionUtils;getColor(Ljava/util/Collection;)I"))
    private Collection<MobEffectInstance> astralDice$hidePotionColor(Collection<MobEffectInstance> effects) {
        if (!astralDice$hasCloak()) return effects;
        return effects.stream().filter(effect -> effect.getEffect() != MobEffects.INVISIBILITY).toList();
    }

    @Unique
    private boolean astralDice$hasCloak() {
        return (Object) this instanceof LivingEntity living && living.hasEffect(ModEffects.HIRO_STEALTH.get());
    }
}
