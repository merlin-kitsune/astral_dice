package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
abstract class SignDamageInvocationMixin extends LivingEntity {
    protected SignDamageInvocationMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Redirect(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean astralDice$trackSignDamage(LivingEntity player, DamageSource source, float amount) {
        return SignHealthDamage.withDamageInvocation(player, source, () -> super.hurt(source, amount));
    }
}
