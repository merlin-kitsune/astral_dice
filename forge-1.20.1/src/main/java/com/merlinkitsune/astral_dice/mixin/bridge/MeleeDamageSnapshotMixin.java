package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.ForgeMeleeSettlement;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin({LivingEntity.class, Player.class})
public abstract class MeleeDamageSnapshotMixin {
    @ModifyVariable(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            slice = @Slice(from = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraftforge/common/ForgeHooks;onLivingHurt(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;F)F")),
            at = @At(value = "STORE", ordinal = 0), argsOnly = true, ordinal = 0)
    private float astralDice$capturePreArmorAbsorption(float amount, DamageSource source) {
        // Both implementations first store ForgeHooks.onLivingHurt's result back in the amount argument.
        ForgeMeleeSettlement.captureAbsorption((LivingEntity) (Object) this, source, amount);
        return amount;
    }
}
