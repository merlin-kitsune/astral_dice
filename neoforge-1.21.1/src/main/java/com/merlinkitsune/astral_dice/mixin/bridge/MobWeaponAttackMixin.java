package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Mob.class)
abstract class MobWeaponAttackMixin {
    // Observe the native invocation without changing the damage or re-running enchantments.
    @ModifyArgs(method = "doHurtTarget", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private void astralDice$observeWeaponHit(Args args, Entity target) {
        DamageSource source = args.get(0);
        if (source instanceof DamageRuleRegistry.MobWeaponSource nativeHit) {
            nativeHit.astralDice$markMobWeapon(target, args.get(1));
        }
    }
}
