package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.attributeslib.impl.AttributeEvents", remap = false)
public abstract class ApothicCriticalStrikeMixin {
    // AttributesLib 1.3.7 lacks the NeoForge damage-type tag. Skip only its roll and particles.
    @Inject(method = "apothCriticalStrike(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void astralDice$skipCardCritical(LivingHurtEvent event, CallbackInfo callback) {
        if (event.getSource().is(ModDamageTypes.CARD_SPELL)) {
            callback.cancel();
        }
    }

    @Redirect(method = "apothCriticalStrike(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/entity/living/LivingHurtEvent;setAmount(F)V"),
            remap = false, require = 0)
    private void astralDice$captureCriticalMultiplier(LivingHurtEvent event, float amount) {
        float original = event.getAmount();
        event.setAmount(amount);
        DamageRuleRegistry.captureApothicCritical(event.getSource(), event.getEntity(), original, event.getAmount());
    }
}
