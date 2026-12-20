package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.attributeslib.impl.AttributeEvents", remap = false)
public abstract class ApothicCriticalStrikeMixin {
    @Redirect(method = "apothCriticalStrike(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/entity/living/LivingHurtEvent;setAmount(F)V"),
            remap = false, require = 0)
    private void astralDice$captureCriticalMultiplier(LivingHurtEvent event, float amount) {
        float original = event.getAmount();
        event.setAmount(amount);
        DamageRuleRegistry.captureApothicCritical(event.getSource(), event.getEntity(), original, event.getAmount());
    }
}
