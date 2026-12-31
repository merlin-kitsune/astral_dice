package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.apothic_attributes.impl.AttributeEvents", remap = false)
public abstract class ApothicCriticalStrikeMixin {
    @Inject(method = "apothCriticalStrike(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void astralDice$skipApothCriticalStrike(LivingIncomingDamageEvent event, CallbackInfo callback) {
        if (DamageRuleRegistry.skipsApothicAttributes(event.getSource())) callback.cancel();
    }

    @Inject(method = "meleeDamageAttributes(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void astralDice$skipMeleeDamageAttributes(LivingIncomingDamageEvent event, CallbackInfo callback) {
        if (DamageRuleRegistry.skipsApothicAttributes(event.getSource())) callback.cancel();
    }

    @Inject(method = "dodge(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void astralDice$skipDodge(LivingIncomingDamageEvent event, CallbackInfo callback) {
        if (DamageRuleRegistry.skipsApothicAttributes(event.getSource())) callback.cancel();
    }

    @Inject(method = "projDmg(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void astralDice$skipProjDmg(LivingIncomingDamageEvent event, CallbackInfo callback) {
        if (DamageRuleRegistry.skipsApothicAttributes(event.getSource())) callback.cancel();
    }

    @Inject(method = "lifeStealOverheal(Lnet/neoforged/neoforge/event/entity/living/LivingDamageEvent$Post;)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void astralDice$skipLifeStealOverheal(LivingDamageEvent.Post event, CallbackInfo callback) {
        if (DamageRuleRegistry.skipsApothicAttributes(event.getSource())) callback.cancel();
    }

    @Redirect(method = "apothCriticalStrike(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;setAmount(F)V"),
            remap = false, require = 0)
    private void astralDice$captureCriticalMultiplier(LivingIncomingDamageEvent event, float amount) {
        float original = event.getAmount();
        event.setAmount(amount);
        DamageRuleRegistry.captureApothicCritical(event.getSource(), event.getEntity(), original, event.getAmount());
    }
}
