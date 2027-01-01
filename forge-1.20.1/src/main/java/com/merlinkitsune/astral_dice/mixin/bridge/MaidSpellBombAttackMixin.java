package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.damage.MoneyBombSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge Maid Spell 1.9.3 and 1.9.4.2 cancel every maid target in this dedicated ally handler. */
@Pseudo
@Mixin(targets = "com.github.yimeng261.maidspell.Global", remap = false)
abstract class MaidSpellBombAttackMixin {
    @Inject(method = "lambda$resetCommonDamageCalc$2(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;Lcom/github/tartaricacid/touhoulittlemaid/entity/passive/EntityMaid;)Ljava/lang/Void;",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void astralDice$checkBombAttacker(LivingHurtEvent event, @Coerce Object maid,
                                                      CallbackInfoReturnable<Void> callback) {
        if (event.getEntity() == maid && MoneyBombSource.hitsSelf(event.getSource(), event.getEntity())) {
            callback.setReturnValue(null);
        }
    }
}
