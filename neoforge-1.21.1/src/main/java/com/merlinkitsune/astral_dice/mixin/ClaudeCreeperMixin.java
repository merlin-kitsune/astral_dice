package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Creeper.class)
abstract class ClaudeCreeperMixin {
    // Observers don't receive mob effects. Sync the fuse itself for players who start tracking mid-ban.
    @Unique private static final EntityDataAccessor<Integer> astralDice$pausedFuse =
            SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.INT);
    @Shadow private int swell;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void astralDice$defineFuse(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(astralDice$pausedFuse, -1);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void astralDice$syncFuse(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        SynchedEntityData data = creeper.getEntityData();
        int paused = data.get(astralDice$pausedFuse);
        if (creeper.level() instanceof ServerLevel && ClaudeBanEffect.suppressesAi(creeper) != (paused >= 0)) {
            paused = paused < 0 ? this.swell : -1;
            data.set(astralDice$pausedFuse, paused);
        }
        if (paused >= 0) this.swell = paused;
    }

    // Ignition can set the normal direction even with AI suspended. Leave it intact for release.
    @Inject(method = "getSwellDir", at = @At("HEAD"), cancellable = true)
    private void astralDice$pauseFuse(CallbackInfoReturnable<Integer> cir) {
        if (((Creeper) (Object) this).getEntityData().get(astralDice$pausedFuse) >= 0) cir.setReturnValue(0);
    }
}
