package com.merlinkitsune.astral_dice.mixin.bountiful;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Pseudo
@Mixin(targets = "io.ejekta.bountiful.content.BountifulContent", priority = 0, remap = false)
abstract class BountifulSavedBoardMixin {
    @Inject(method = "getDecrees(Ljava/util/Set;)Ljava/util/Set;", at = @At("RETURN"),
            cancellable = true, remap = false, require = 0)
    private void astralDice$resolveRemovedDecree(Set<String> ids, CallbackInfoReturnable<Set<?>> cir) {
        // Old boards with only retired third-party decrees can still refresh.
        if (!ids.isEmpty() && !ids.contains("astral") && cir.getReturnValue().isEmpty()) {
            cir.setReturnValue(getDecrees(Set.of("astral")));
        }
    }

    @Shadow(remap = false)
    public abstract Set<?> getDecrees(Set<String> ids);
}
