package com.merlinkitsune.astral_dice.mixin.bridge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.merlinkitsune.astral_dice.item.RenShieldHealth;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures clamped player health loss for reactions that depend on actual HP removed. */
@Mixin(Player.class)
public abstract class PlayerHealthDamageMixin {
    @Inject(method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V"))
    private void astralDice$beforeHealthWrite(ServerLevel level, DamageSource source, float amount, CallbackInfo callback) {
        Player player = (Player) (Object) this;
        var hit = DamageRuleRegistry.currentHit(source, player);
        if (hit != null) hit.captureHealthBeforeWrite(player.getHealth());
    }

    @Inject(method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V", shift = At.Shift.AFTER))
    private void astralDice$afterHealthWrite(ServerLevel level, DamageSource source, float amount, CallbackInfo callback) {
        Player player = (Player) (Object) this;
        var hit = DamageRuleRegistry.currentHit(source, player);
        if (hit != null) hit.captureHealthAfterWrite(player.getHealth());
    }

    // 只记录原版这一笔伤害抵扣，避免把受击回调中的黄心补给也算进护盾。
    @WrapOperation(method = "actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V"))
    private void astralDice$settleRenShield(Player player, float next, Operation<Void> original) {
        float before = player.getAbsorptionAmount();
        original.call(player, next);
        RenShieldHealth.onAbsorbed(player, before - player.getAbsorptionAmount());
    }
}
