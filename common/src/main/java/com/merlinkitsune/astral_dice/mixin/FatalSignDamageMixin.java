package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.combat.SignHealthDamage;
import com.merlinkitsune.astral_dice.combat.SignHealthDamage.FatalPlayerDamage;
import com.merlinkitsune.astral_dice.combat.SignHealthDamage.FatalPlayerDamageTarget;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class FatalSignDamageMixin implements FatalPlayerDamageTarget {
    @Unique
    private FatalPlayerDamage astralDice$fatalSignDamage;

    @Override
    public void astralDice$saveFatalSignDamage(FatalPlayerDamage damage) {
        this.astralDice$fatalSignDamage = damage;
    }

    @Override
    public FatalPlayerDamage astralDice$takeFatalSignDamage(DamageSource source) {
        FatalPlayerDamage damage = this.astralDice$fatalSignDamage;
        if (damage == null || damage.source() != source) return null;
        this.astralDice$fatalSignDamage = null;
        return damage;
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void astralDice$settleVanillaTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && (Object) this instanceof Player player) {
            SignHealthDamage.onRevived(player, source);
        }
    }
}
