package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.ForgeMeleeSettlement;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.event.DamageEffectCardHandler;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingDamageHitMixin implements DamageRuleRegistry.HitLookup {

    @Shadow
    protected float lastHurt;

    @Override
    public boolean astralDice$exceedsLastHurt(float amount) {
        return amount > lastHurt;
    }

    @Shadow
    protected abstract void hurtCurrentlyUsedShield(float amount);

    @Shadow
    protected abstract void blockUsingShield(LivingEntity attacker);

    // Forge posts LivingHurtEvent after the vanilla cooldown comparison.
    @ModifyVariable(method = "setAbsorptionAmount(F)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float astralDice$preserveEntityRenShield(float amount) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof net.minecraft.world.entity.player.Player) return amount;
        return ForgeMeleeSettlement.isApplyingDamageTo(self)
                ? amount : com.merlinkitsune.astral_dice.item.RenShieldHealth.protectExternalWrite(self, amount);
    }

    @Inject(method = "onEffectRemoved", at = @At("HEAD"))
    private void astralDice$releaseEntityRenShield(net.minecraft.world.effect.MobEffectInstance effect,
                                                   org.spongepowered.asm.mixin.injection.callback.CallbackInfo callback) {
        if (effect != null && effect.getEffect() instanceof com.merlinkitsune.astral_dice.effect.RenShieldEffect) {
            com.merlinkitsune.astral_dice.item.RenShieldHealth.release((LivingEntity) (Object) this);
        }
    }

    @ModifyVariable(method = "hurt", argsOnly = true, ordinal = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z"))
    private float astralDice$prepareIncomingDamage(float amount, DamageSource source) {
        LivingEntity target = (LivingEntity) (Object) this;
        float boosted = SignLevelSixUpgrade.addProjectileDamage(target, source, amount);
        return DamageEffectCardHandler.prepareMagicDamage(target, source, boosted);
    }

    @Override
    public DamageRuleRegistry.Hit astralDice$currentDamageHit(DamageSource source) {
        return ForgeMeleeSettlement.damageHit((LivingEntity) (Object) this, source);
    }

    // Vanilla has calculated shield reduction and entered its cooldown branch. Check the same adjusted amount
    // before running the queued block effects, which a successful dodge discards.
    @Inject(method = "hurt", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/LivingEntity;lastHurt:F", opcode = Opcodes.GETFIELD, ordinal = 0),
            cancellable = true)
    private void astralDice$evadeAfterCooldown(DamageSource source, float amount,
                                                CallbackInfoReturnable<Boolean> callback) {
        LivingEntity target = (LivingEntity) (Object) this;
        var outcome = DamageRuleRegistry.currentHit(source, target);
        if (!(amount <= lastHurt)) {
            DiceCombatEvents.tryDiceBattleEvasion(target, source, amount, () -> callback.setReturnValue(false));
        }
        if (outcome != null) outcome.finishShieldEffects(callback.isCancelled());
    }

    @Redirect(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"))
    private void astralDice$shieldDurability(LivingEntity target, float wear, DamageSource source, float amount) {
        DamageRuleRegistry.runShieldEffect(target, source, () -> hurtCurrentlyUsedShield(wear));
    }

    @Redirect(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;blockUsingShield(Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void astralDice$shieldReaction(LivingEntity target, LivingEntity attacker, DamageSource source, float amount) {
        DamageRuleRegistry.runShieldEffect(target, source, () -> blockUsingShield(attacker));
    }

}
