package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Creeper.class)
abstract class ClaudeCreeperMixin {
    @Shadow private int swell;

    // Only the server owns the pause. NeoForge sends the attachment on changes
    // and when a client starts tracking the creeper during Ban.
    @Inject(method = "tick", at = @At("HEAD"))
    private void astralDice$syncFuse(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        var type = ModAttachments.CLAUDE_PAUSED_FUSE.get();
        Integer paused = creeper.getExistingDataOrNull(type);
        if (creeper.level() instanceof ServerLevel) {
            if (!ClaudeBanEffect.suppressesAi(creeper)) {
                if (paused != null) creeper.removeData(type);
                return;
            }
            if (paused == null) {
                creeper.setData(type, this.swell);
                return;
            }
        }
        if (paused != null) this.swell = paused;
    }

    // Keep the original direction intact so ignition resumes after Ban.
    @Inject(method = "getSwellDir", at = @At("HEAD"), cancellable = true)
    private void astralDice$pauseFuse(CallbackInfoReturnable<Integer> cir) {
        if (((Creeper) (Object) this).hasData(ModAttachments.CLAUDE_PAUSED_FUSE.get())) cir.setReturnValue(0);
    }
}
