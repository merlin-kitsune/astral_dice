package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.card.FateGuidanceCardItem;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Pseudo
@Mixin(targets = "auviotre.enigmatic.legacy.contents.item.rings.CursedRing$Events", remap = false)
public abstract class EnigmaticCurseMixin {
    // Select the first damage write after the handler reads the first curse setting.
    @Redirect(method = "onDamageIncoming(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            slice = @Slice(from = @At(value = "FIELD", remap = false,
                    target = "Lauviotre/enigmatic/legacy/contents/item/rings/CursedRing;painMultiplier:Lnet/neoforged/neoforge/common/ModConfigSpec$IntValue;")),
            at = @At(value = "INVOKE", ordinal = 0, remap = false,
                    target = "Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;setAmount(F)V"),
            remap = false, require = 0)
    private static void astralDice$applyFirstCurse(LivingIncomingDamageEvent event, float cursedAmount) {
        event.setAmount(FateGuidanceCardItem.adjustFirstCurse(
                event.getSource(), event.getEntity(), event.getAmount(), cursedAmount));
    }

    // Astral Dice's counterattack formula already weights the dice and attack-card points.
    @Redirect(method = "onDamageIncoming(Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;)V",
            slice = @Slice(from = @At(value = "FIELD", remap = false,
                    target = "Lauviotre/enigmatic/legacy/contents/item/rings/CursedRing;monsterDamageDebuff:Lnet/neoforged/neoforge/common/ModConfigSpec$IntValue;")),
            at = @At(value = "INVOKE", ordinal = 0, remap = false,
                    target = "Lnet/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent;setAmount(F)V"),
            remap = false, require = 0)
    private static void astralDice$applyFourthCurse(LivingIncomingDamageEvent event, float cursedAmount) {
        if (DiceCombatEvents.isInCounterChain() && event.getSource().is(ModDamageTypes.COUNTER_DAMAGE)) {
            return;
        }
        event.setAmount(cursedAmount);
    }
}
