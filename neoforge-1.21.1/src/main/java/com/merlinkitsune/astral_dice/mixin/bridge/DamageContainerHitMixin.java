package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DamageContainer.class, remap = false)
public abstract class DamageContainerHitMixin implements DamageRuleRegistry.HitStorage {
    @Unique
    private DamageRuleRegistry.Hit astralDice$damageHit;

    @Shadow
    public abstract float getBlockedDamage();

    @Shadow
    public abstract float getNewDamage();

    @Inject(method = "setBlockedDamage", at = @At("RETURN"))
    private void astralDice$recordShieldBlock(LivingShieldBlockEvent event, CallbackInfo callback) {
        // Capture the remainder before armor, effects or damage listeners can change it.
        if (astralDice$damageHit != null && getBlockedDamage() > 0.0F && getNewDamage() <= 0.0F) {
            astralDice$damageHit.markFullyBlockedByShield();
        }
    }

    @Override
    public DamageRuleRegistry.Hit astralDice$getDamageHit() {
        return astralDice$damageHit;
    }

    @Override
    public void astralDice$setDamageHit(DamageRuleRegistry.Hit hit) {
        astralDice$damageHit = hit;
    }
}
