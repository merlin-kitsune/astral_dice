package com.merlinkitsune.astral_dice.mixin.bridge;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.merlinkitsune.astral_dice.damage.MoneyBombSource;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Maid Spell 1.9.3-alpha.1 also filters damage caused by a maid in its common handlers. */
@Pseudo
@Mixin(targets = "com.github.yimeng261.maidspell.Global", remap = false)
abstract class MaidSpellBombAttackMixin {
    @ModifyExpressionValue(method = "lambda$resetCommonDamageCalc$2(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;Lcom/github/tartaricacid/touhoulittlemaid/entity/passive/EntityMaid;)Ljava/lang/Void;",
            at = @At(value = "INVOKE", remap = false,
                    target = "Lcom/github/yimeng261/maidspell/compat/MaidSpellAllyResolver;areFriendly(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Z"),
            remap = false, require = 0)
    private static boolean astralDice$checkBombAttacker(boolean friendly, LivingIncomingDamageEvent event) {
        return friendly && !MoneyBombSource.hitsSelf(event.getSource(), event.getEntity());
    }
}
