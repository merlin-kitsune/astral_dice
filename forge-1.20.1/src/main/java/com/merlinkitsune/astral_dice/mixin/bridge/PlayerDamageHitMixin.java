package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.item.RenShieldHealth;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.merlinkitsune.astral_dice.combat.ForgeMeleeSettlement;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerDamageHitMixin {
    @ModifyVariable(method = "setAbsorptionAmount(F)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float astralDice$preserveRenShield(float amount) {
        Player player = (Player) (Object) this;
        return ForgeMeleeSettlement.isApplyingDamageTo(player) ? amount : RenShieldHealth.protectExternalWrite(player, amount);
    }

    @Inject(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private void astralDice$continuePlayerHit(DamageSource source, float amount, CallbackInfoReturnable<Boolean> callback) {
        ForgeMeleeSettlement.delegatePlayerHurt((Player) (Object) this, source);
    }
}
