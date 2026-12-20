package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.apothic_attributes.impl.AttributeEvents", remap = false)
public abstract class ApothicCriticalStrikeMixin {
    @Redirect(method = "apothCriticalStrike(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;setAmount(F)V"),
            remap = false, require = 0)
    private void astralDice$captureCriticalMultiplier(LivingIncomingDamageEvent event, float amount) {
        float original = event.getAmount();
        event.setAmount(amount);
        DamageRuleRegistry.captureApothicCritical(event.getSource(), event.getEntity(), original, event.getAmount());
    }
}
