package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.loot.DiceKillCredit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnderDragon.class)
abstract class DragonCrystalLootCreditMixin {
    @Redirect(method = "onCrystalDestroyed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/boss/enderdragon/EnderDragon;hurt(Lnet/minecraft/server/level/ServerLevel;"
                    + "Lnet/minecraft/world/entity/boss/enderdragon/EnderDragonPart;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean astralDice$creditCrystalDamage(EnderDragon dragon, ServerLevel level, EnderDragonPart part, DamageSource damage,
                                                   float amount, ServerLevel callbackLevel, EndCrystal crystal, BlockPos pos, DamageSource crystalDamage) {
        return DiceKillCredit.withCrystalExplosion(crystalDamage, damage, () -> dragon.hurt(level, part, damage, amount));
    }
}
