package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Mob.class)
abstract class MobWeaponAttackMixin {
    // Apply only to native, non-dice strikes. Scripted hits never enter this call site.
    @ModifyArgs(method = "doHurtTarget", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private void astralDice$adjustWeaponHit(Args args, ServerLevel level, Entity target) {
        Entity recipient = target instanceof PartEntity<?> part ? part.getParent() : target;
        if (!(recipient instanceof LivingEntity living)) return;
        DamageSource source = args.get(1);
        float amount = args.get(2);
        float adjusted = DiceCombatEvents.plainMobWeaponDamage((Mob) (Object) this, living, source, amount);
        if (adjusted != amount) args.set(2, adjusted);
    }
}
