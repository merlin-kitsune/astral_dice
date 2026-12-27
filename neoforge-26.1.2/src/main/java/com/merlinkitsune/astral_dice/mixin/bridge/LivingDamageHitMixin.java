package com.merlinkitsune.astral_dice.mixin.bridge;


import com.merlinkitsune.astral_dice.effect.RenShieldEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.merlinkitsune.astral_dice.item.RenShieldHealth;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.Stack;

@Mixin(LivingEntity.class)
public abstract class LivingDamageHitMixin implements DamageRuleRegistry.HitLookup {

    @Shadow
    protected float lastHurt;

    @Override
    public boolean astralDice$exceedsLastHurt(float amount) {
        return amount > lastHurt;
    }

    @Shadow
    protected abstract void blockUsingItem(ServerLevel level, LivingEntity attacker);
    @Shadow
    protected Stack<DamageContainer> damageContainers;

    // 移除属性修饰器会把黄心钳回普通吸收上限，在此之前只结清一次护盾。
    @Inject(method = "onEffectsRemoved", at = @At("HEAD"))
    private void astralDice$releaseRenShield(Collection<MobEffectInstance> effects, CallbackInfo callback) {
        LivingEntity living = (LivingEntity) (Object) this;
        for (MobEffectInstance effect : effects) {
            if (effect.getEffect().value() instanceof RenShieldEffect) {
                RenShieldHealth.release(living);
                return;
            }
        }
    }

    @ModifyVariable(method = "setAbsorptionAmount(F)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float astralDice$preserveRenShield(float amount) {
        if (damageContainers == null || damageContainers.isEmpty()) {
            return RenShieldHealth.protectExternalWrite((LivingEntity) (Object) this, amount);
        }
        return amount;
    }

    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(
            method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V"))
    private void astralDice$settleEntityRenShield(
            LivingEntity living, float next,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original) {
        if (living instanceof Player) {
            original.call(living, next);
            return;
        }
        float before = living.getAbsorptionAmount();
        original.call(living, next);
        RenShieldHealth.onAbsorbed(living, before - living.getAbsorptionAmount());
    }

    @Override
    public DamageRuleRegistry.Hit astralDice$currentDamageHit(DamageSource source) {
        DamageContainer hit = damageContainers == null || damageContainers.isEmpty() ? null : damageContainers.peek();
        return hit != null && hit.getSource() == source
                ? ((DamageRuleRegistry.HitStorage) hit).astralDice$getDamageHit() : null;
    }

    // An invulnerability check may return before a damage container is opened.
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void astralDice$discardUnusedAttack(ServerLevel server, DamageSource source, float amount,
                                                 CallbackInfoReturnable<Boolean> callback) {
        if (source instanceof DamageRuleRegistry.NativeMobSource nativeSource) {
            nativeSource.astralDice$mobHit((LivingEntity) (Object) this, true);
        }
    }

    @Redirect(method = "hurtServer", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/neoforged/neoforge/common/CommonHooks;onEntityIncomingDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/neoforged/neoforge/common/damagesource/DamageContainer;)Z"))
    private boolean astralDice$beginHit(LivingEntity target, DamageContainer container) {
        try {
            ((DamageRuleRegistry.HitStorage) container).astralDice$setDamageHit(
                    DiceCombatEvents.beginHit(container.getSource(), target));
            return CommonHooks.onEntityIncomingDamage(target, container);
        } catch (RuntimeException | Error failure) {
            damageContainers.removeElement(container);
            throw failure;
        }
    }

    // Apply marks before an actual death, or after vanilla has cleared effects for a totem save.
    @Inject(method = "hurtServer", require = 2, at = {
            @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;die(Lnet/minecraft/world/damagesource/DamageSource;)V"),
            @At(value = "INVOKE", remap = false,
                    target = "Lnet/neoforged/neoforge/common/CommonHooks;onLivingDamagePost(Lnet/minecraft/world/entity/LivingEntity;Lnet/neoforged/neoforge/common/damagesource/DamageContainer;)V")
    })
    private void astralDice$completeSpellHit(ServerLevel level, DamageSource source, float amount,
                                          CallbackInfoReturnable<Boolean> callback) {
        if (!ModDamageTypes.isMagicDamage(source) || damageContainers.isEmpty()) return;
        DamageContainer container = damageContainers.peek();
        if (container.getSource() != source || container.getInflictedDamage() <= 0.0F) return;
        DamageRuleRegistry.Hit hit = ((DamageRuleRegistry.HitStorage) container).astralDice$getDamageHit();
        if (hit == null) return;
        try {
            hit.runSpellHitEffects();
        } catch (RuntimeException | Error failure) {
            damageContainers.removeElement(container);
            throw failure;
        }
    }

    // Vanilla has calculated shield reduction and entered its cooldown branch. Check the same adjusted amount
    // before running the queued block effects, which a successful dodge discards.
    @Inject(method = "hurtServer", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/LivingEntity;lastHurt:F", opcode = Opcodes.GETFIELD, ordinal = 0),
            cancellable = true)
    private void astralDice$evadeAfterCooldown(ServerLevel level, DamageSource source, float amount,
                                                CallbackInfoReturnable<Boolean> callback) {
        LivingEntity target = (LivingEntity) (Object) this;
        var outcome = DamageRuleRegistry.currentHit(source, target);
        DamageContainer hit = damageContainers.peek();
        try {
            if (!(amount <= lastHurt)) {
                DiceCombatEvents.tryDiceBattleEvasion(target, source, amount, () -> callback.setReturnValue(false));
            }
            if (outcome != null) outcome.finishShieldEffects(callback.isCancelled());
        } catch (RuntimeException | Error failure) {
            damageContainers.removeElement(hit);
            throw failure;
        }
        if (callback.isCancelled()) {
            damageContainers.removeElement(hit);
        }
    }

    @Inject(method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"))
    private void astralDice$beforeHealthWrite(ServerLevel level, DamageSource source, float amount, CallbackInfo callback) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (living instanceof Player) return;
        var hit = DamageRuleRegistry.currentHit(source, living);
        if (hit != null) hit.captureHealthBeforeWrite(living.getHealth());
    }

    @Inject(method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V", shift = At.Shift.AFTER))
    private void astralDice$afterHealthWrite(ServerLevel level, DamageSource source, float amount, CallbackInfo callback) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (living instanceof Player) return;
        var hit = DamageRuleRegistry.currentHit(source, living);
        if (hit != null) hit.captureHealthAfterWrite(living.getHealth());
    }

    @Redirect(method = "applyItemBlocking", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/BlocksAttacks;hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;FI)V"))
    private void astralDice$shieldDurability(BlocksAttacks blocking, Level itemLevel, ItemStack stack,
                                            LivingEntity target, InteractionHand hand, float blocked, int wear,
                                            ServerLevel server, DamageSource source, float amount) {
        DamageRuleRegistry.runShieldEffect(target, source,
                () -> blocking.hurtBlockingItem(itemLevel, stack, target, hand, blocked, wear));
    }

    @Redirect(method = "applyItemBlocking", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;blockUsingItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void astralDice$shieldReaction(LivingEntity target, ServerLevel level, LivingEntity attacker,
                                          ServerLevel server, DamageSource source, float amount) {
        DamageRuleRegistry.runShieldEffect(target, source, () -> blockUsingItem(level, attacker));
    }

}
