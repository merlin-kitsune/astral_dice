package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class NancyLuInvisibilityMixin {

    @Inject(method = "updateInvisibilityStatus", at = @At("TAIL"))
    private void astralDice$applyCloakInvisibility(CallbackInfo ci) {
        if ((Object) this instanceof Player player && NancyLuSignItem.hasCloakEffect(player)) {
            player.setInvisible(true);
        }
    }
}
