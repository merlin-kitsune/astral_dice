package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.chip.RailgunChipItem;
import com.merlinkitsune.starengine.api.combat.damage.DamageContext;
import com.merlinkitsune.starengine.api.combat.damage.DamagePhase;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** NeoForge 1.21.1 伤害链桥：四个阶段都有原生事件。 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class StarEngineDamageBridge {

    private StarEngineDamageBridge() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void refreshAttackerUpgradeAttributes(AttackEntityEvent event) {
        Player player = event.getEntity();
        com.merlinkitsune.astral_dice.item.sign.HiroSignItem.breakStealth(player);
        if (!player.level().isClientSide()) BaseSignItem.refreshUpgradeAttributes(player);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void incoming(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            BaseSignItem.refreshUpgradeAttributes(player);
        }
        if (DamageRuleRegistry.isImmune(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
            return;
        }
        float before = event.getAmount();
        float amount = SignLevelSixUpgrade.addProjectileDamage(event.getEntity(), event.getSource(), before);
        com.merlinkitsune.astral_dice.item.sign.HiroSignItem.breakStealth(event.getSource().getEntity());
        DamageContext context = DamageBridge.fire(DamagePhase.INCOMING, event.getEntity(), event.getSource(), amount);
        if (context.isCanceled()) {
            event.setCanceled(true);
        } else if (context.amount() != before) {
            event.setAmount(context.amount());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void reduceNativeDamage(LivingDamageEvent.Pre event) {
        if (!DiceCombatEvents.isMeleeSettlementDamage(event.getSource(), event.getEntity())) {
            float amount = event.getNewDamage();
            float bonus = amount > 0.0F ? (float) (DiceCombatModifiers.baseMarkDamageBonus(event.getEntity(), event.getSource())
                    + DiceCombatModifiers.markedTargetDamageBonus(event.getEntity(), event.getSource())
                    + DiceCombatModifiers.concealmentMarkDamageBonus(event.getEntity(), event.getSource())) : 0.0F;
            bonus *= (float) DiceCombatModifiers.instanceVictimFactor(event.getEntity());
            float adjusted = DamageRuleRegistry.reduce(event.getEntity(), event.getSource(), amount + bonus);
            if (amount != adjusted) event.setNewDamage(adjusted);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterArmor(LivingDamageEvent.Pre event) {
        if (((DamageRuleRegistry.HitStorage) event.getContainer()).astralDice$wasFullyBlockedByShield()) return;
        float before = event.getNewDamage();
        DamageContext context = DamageBridge.fire(DamagePhase.AFTER_ARMOR, event.getEntity(), event.getSource(), before);
        if (context.isCanceled()) {
            event.setNewDamage(0.0F);
        } else if (context.amount() != before) {
            event.setNewDamage(context.amount());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void post(LivingDamageEvent.Post event) {
        float damage = event.getNewDamage() + event.getReduction(DamageContainer.Reduction.ABSORPTION);
        if (damage > 0.0F) {
            var hit = DamageRuleRegistry.currentHit(event.getSource(), event.getEntity());
            if (hit != null) {
                if (!hit.hasHealthMeasurement()) hit.actualLoss(event.getNewDamage());
                if (hit.actualHealthDamage() > 0 || damage > event.getNewDamage())
                    hit.confirmHit(event.getEntity(), event.getSource());
            }
        }
        ElectricShockDamage.confirmSettledStrike(event.getSource(), damage);
        DamageBridge.fire(DamagePhase.POST, event.getEntity(), event.getSource(), event.getNewDamage());
        RailgunChipItem.onAttackHit(event.getEntity(), event.getSource(), damage);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        DamageContext context = DamageBridge.fire(DamagePhase.DEATH, event.getEntity(), event.getSource(), 0.0F);
        if (context.isCanceled()) {
            event.setCanceled(true);
        }
    }
}
