package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

@Mixin(DamageSource.class)
public abstract class DamageSourceRulesMixin implements DamageRuleRegistry.PlayerCriticalSource, DamageRuleRegistry.NativeMobSource {
    @Unique
    private DamageRuleRegistry.Hit astralDice$preparedMobHit;
    @Unique
    private int astralDice$mobTarget;
    @Unique
    private long astralDice$mobTick;

    @Override
    public void astralDice$prepareMobHit(LivingEntity target, DamageRuleRegistry.Hit hit) {
        astralDice$mobTarget = target.getId();
        astralDice$mobTick = target.level().getGameTime();
        astralDice$preparedMobHit = hit;
    }

    @Override
    public DamageRuleRegistry.Hit astralDice$mobHit(LivingEntity target, boolean consume) {
        var hit = astralDice$preparedMobHit;
        if (hit == null || target == null || target.getId() != astralDice$mobTarget) return null;
        if (consume) astralDice$preparedMobHit = null;
        return target.level().getGameTime() == astralDice$mobTick ? hit : null;
    }

    @Unique
    private Entity astralDice$criticalTarget;
    @Unique
    private float astralDice$criticalMultiplier;
    @Unique
    private boolean astralDice$vanillaCritical;

    @Override
    public boolean astralDice$withPlayerCritical(Entity target, float multiplier, boolean vanillaCritical, BooleanSupplier hurt) {
        Entity previousTarget = astralDice$criticalTarget;
        float previousMultiplier = astralDice$criticalMultiplier;
        boolean previousVanillaCritical = astralDice$vanillaCritical;
        astralDice$criticalTarget = target;
        astralDice$criticalMultiplier = multiplier;
        astralDice$vanillaCritical = vanillaCritical;
        try {
            return hurt.getAsBoolean();
        } finally {
            astralDice$criticalTarget = previousTarget;
            astralDice$criticalMultiplier = previousMultiplier;
            astralDice$vanillaCritical = previousVanillaCritical;
        }
    }

    @Override
    public float astralDice$playerCriticalMultiplier(Entity target, float attackCharge) {
        // Dice battle charge excludes Eternal Motion's attack speed bonus on the loaders that apply it.
        return target == astralDice$criticalTarget && (!astralDice$vanillaCritical || attackCharge > 0.9F)
                ? astralDice$criticalMultiplier : 1.0F;
    }

    @Inject(method = "is(Lnet/minecraft/tags/TagKey;)Z", at = @At("HEAD"), cancellable = true)
    private void astralDice$overrideDamageFlags(TagKey<DamageType> tag, CallbackInfoReturnable<Boolean> callback) {
        Boolean value = DamageRuleRegistry.overrideTag((DamageSource) (Object) this, tag);
        if (value != null) callback.setReturnValue(value);
    }
}
