package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class PlayerAttackCriticalMixin {
    @Unique
    private static final String ASTRAL_DICE_PRIMARY_HURT =
            "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z";
    @Unique
    private float astralDice$resolvedCriticalMultiplier;
    @Unique
    private boolean astralDice$resolvedVanillaCritical;

    // Read the resolved local immediately before the primary hit. Sweep hits have their own damage.
    @ModifyVariable(method = "attack", at = @At(value = "INVOKE", target = ASTRAL_DICE_PRIMARY_HURT, ordinal = 0),
            ordinal = 0)
    private CriticalHitEvent astralDice$readResolvedCritical(CriticalHitEvent result) {
        boolean critical = result.isCriticalHit();
        astralDice$resolvedCriticalMultiplier = critical ? result.getDamageMultiplier() : 1.0F;
        astralDice$resolvedVanillaCritical = critical && result.isVanillaCritical();
        return result;
    }

    @Redirect(method = "attack", at = @At(value = "INVOKE", target = ASTRAL_DICE_PRIMARY_HURT, ordinal = 0))
    private boolean astralDice$attachResolvedCritical(Entity target, DamageSource source, float amount) {
        return ((DamageRuleRegistry.PlayerCriticalSource) source).astralDice$withPlayerCritical(target,
                astralDice$resolvedCriticalMultiplier, astralDice$resolvedVanillaCritical,
                () -> target.hurtOrSimulate(source, amount));
    }
}
