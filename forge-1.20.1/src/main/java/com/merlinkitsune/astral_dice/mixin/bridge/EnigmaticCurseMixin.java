package com.merlinkitsune.astral_dice.mixin.bridge;

import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.card.FateGuidanceCardItem;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Pseudo
@Mixin(targets = "com.aizistral.enigmaticlegacy.handlers.EnigmaticEventHandler", remap = false)
public abstract class EnigmaticCurseMixin {
    // Select the first damage write after the handler reads the first curse setting.
    @Redirect(method = "onEntityHurt(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            slice = @Slice(from = @At(value = "FIELD", remap = false,
                    target = "Lcom/aizistral/enigmaticlegacy/items/CursedRing;painMultiplier:Lcom/aizistral/omniconfig/wrappers/Omniconfig$PerhapsParameter;")),
            at = @At(value = "INVOKE", ordinal = 0, remap = false,
                    target = "Lnet/minecraftforge/event/entity/living/LivingHurtEvent;setAmount(F)V"),
            remap = false, require = 0)
    private void astralDice$applyFirstCurse(LivingHurtEvent event, float cursedAmount) {
        event.setAmount(FateGuidanceCardItem.adjustFirstCurse(
                event.getSource(), event.getEntity(), event.getAmount(), cursedAmount));
    }

    // Astral Dice's counterattack formula already weights the dice and attack-card points.
    @Redirect(method = "onEntityHurt(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            slice = @Slice(from = @At(value = "FIELD", remap = false,
                    target = "Lcom/aizistral/enigmaticlegacy/items/CursedRing;monsterDamageDebuff:Lcom/aizistral/omniconfig/wrappers/Omniconfig$PerhapsParameter;")),
            at = @At(value = "INVOKE", ordinal = 0, remap = false,
                    target = "Lnet/minecraftforge/event/entity/living/LivingHurtEvent;setAmount(F)V"),
            remap = false, require = 0)
    private void astralDice$applyFourthCurse(LivingHurtEvent event, float cursedAmount) {
        if (DiceCombatEvents.isInCounterChain() && event.getSource().is(ModDamageTypes.COUNTER_DAMAGE)) {
            return;
        }
        event.setAmount(cursedAmount);
    }
}
