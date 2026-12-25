package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.AbyssMarkManager;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Reconciles stand effects and attributes when the dice slot stops supplying skills. */
public final class SignDiceState {
    private static final Set<Player> WITHOUT_DICE = Collections.newSetFromMap(new WeakHashMap<>());

    private SignDiceState() {}

    public static void reconcile(Player player, boolean hasDice) {
        if (hasDice) {
            if (WITHOUT_DICE.remove(player)) {
                AlanaSignItem.refreshBonus(player);
                DorothySignItem.refreshAttackBonus(player);
                KangelSignItem.refreshTeamDefense(player);
            }
            return;
        }
        if (!WITHOUT_DICE.add(player)) return;
        suspendPlayerSkills(player);
    }

    public static void suspendStandSlot(Player player) {
        if (player == null || player.level().isClientSide()) return;
        suspendPlayerSkills(player);
        BaseSignItem.refreshUpgradeAttributes(player, false);
    }

    private static void suspendPlayerSkills(Player player) {
        float oldMaximum = player.getMaxHealth();
        suspendSelfEffects(player);
        ModEffectRemoval.remove(player, ModEffects.HIRO_START_OVER.get());
        var reasoning = player.getEffect(ModEffects.SHERRY_REASONING.get());
        if (reasoning != null && reasoning.isInfiniteDuration()) {
            ModEffectRemoval.remove(player, ModEffects.SHERRY_REASONING.get());
        }
        PlayerEffectProtection.removeNow(player, ModEffects.FEN_FRENZY.get());
        PlayerEffectProtection.removeNow(player, ModEffects.FEN_SWIFTNESS.get());
        ModEffectRemoval.remove(player, ModEffects.PAPARA_BITE.get());
        ModEffectRemoval.remove(player, ModEffects.HANNA_FLOAT.get());
        ModEffectRemoval.remove(player, ModEffects.AME_OVERDOSE.get());
        ModEffectRemoval.remove(player, ModEffects.HIRO_STEALTH.get());
        ModEffectRemoval.remove(player, ModEffects.NANCY_LU_HACK.get());
        LinglingSignManager.clearAll(player);
        AiSignRuntime.unequip(player);
        LukaRide.cancel(player);
        SignActiveTargetLocks.endCastsOnDiceRemoval(player);
        JillSignItem.endOwnSwiftness(player);
        CounterStateManager.reconcile(player);

        // Cumulative counters remain attached to their original owner or stand.
        AlanaSignItem.refreshBonus(player);
        AlSignItem.clearStarlightAttributes(player);
        DorothySignItem.refreshWarmthModifier(player);
        DorothySignItem.refreshAttackBonus(player);
        SouriSignManager.refreshDefense(player);
        Z3000SignItem.refreshAttackBonus(player);
        PandamanSignItem.refreshMaxHealthBonus(player);
        AmeSignItem.clearModifiers(player);
        AbyssMarkManager.clearAttackBonus(player);
        SignAttributeUtil.remove(player, Attributes.ARMOR, "fen_def_armor");
        SignAttributeUtil.remove(player, Attributes.ARMOR, "jasmine_def_armor");
        JasmineSignItem.clearPotentialEffects(player, true);
        SignAttributeUtil.remove(player, Attributes.ARMOR, "padman_def_armor");
        SignAttributeUtil.remove(player, Attributes.MOVEMENT_SPEED, "padman_active_speed");
        SignAttributeUtil.remove(player, Attributes.ARMOR, "papara_def_armor");
        SignAttributeUtil.remove(player, Attributes.ARMOR, "nancy_lu_def_armor");
        SignAttributeUtil.remove(player, Attributes.ARMOR, NardisSignItem.DEFENSE_ARMOR_KEY);
        KangelSignItem.refreshTeamDefense(player);
        com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem.reconcileArmor(player);
        if (player.getMaxHealth() < oldMaximum && player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void suspendEntitySkills(LivingEntity holder) {
        if (!(holder instanceof Player)) {
            float oldMaximum = holder.getMaxHealth();
            com.merlinkitsune.astral_dice.event.GlobalEventService.cancel(holder);
            CounterStateManager.reconcile(holder);
            SouriSignManager.suspend(holder);
            suspendSelfEffects(holder);
            ModEffectRemoval.remove(holder, ModEffects.HIRO_START_OVER.get());
            var reasoning = holder.getEffect(ModEffects.SHERRY_REASONING.get());
            if (reasoning != null && reasoning.isInfiniteDuration()) {
                ModEffectRemoval.remove(holder, ModEffects.SHERRY_REASONING.get());
            }
            SherrySignItem.untrackCompanion(holder);
            PlayerEffectProtection.removeNow(holder, ModEffects.FEN_FRENZY.get());
            PlayerEffectProtection.removeNow(holder, ModEffects.FEN_SWIFTNESS.get());
            com.merlinkitsune.astral_dice.effect.StandSwiftnessEffect.refreshSpeed(holder);
            ModEffectRemoval.remove(holder, ModEffects.PAPARA_BITE.get());
            ModEffectRemoval.remove(holder, ModEffects.HANNA_FLOAT.get());
            ModEffectRemoval.remove(holder, ModEffects.AME_OVERDOSE.get());
            NancyLuSignItem.clearActiveInvisibility(holder);
            ModEffectRemoval.remove(holder, ModEffects.HIRO_STEALTH.get());
            ModEffectRemoval.remove(holder, ModEffects.NANCY_LU_HACK.get());
            LinglingSignManager.clearAll(holder);
            AiSignRuntime.unequip(holder);
            LukaRide.cancel(holder);
            SignActiveTargetLocks.endCastsOnDiceRemoval(holder);
            JillSignItem.endOwnSwiftness(holder);
            SignChoiceSessions.clear(holder.getUUID());
            if (!com.merlinkitsune.astral_dice.component.ModAttachments.getInkShadowPendingUuid(holder).isEmpty()) {
                InkShadowSignManager.voidPortal(holder);
                ActorSigns.unlockInkShadow(holder);
            }
            InkShadowSignManager.refreshStacks(holder);
            ZhaoSignItem.untrackCompanion(holder);
            TeruSignItem.untrackEntityCaster(holder);
            com.merlinkitsune.astral_dice.component.ModAttachments.setTeruAtkBonusCache(holder, 0);
            com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                    holder, TeruSignItem.DEF_ARMOR_KEY, 0);
            com.merlinkitsune.astral_dice.effect.HuguangEffect.clear(holder);
            com.merlinkitsune.astral_dice.effect.MamushiDragonEffect.remove(holder);
            MamushiSignItem.setBiteBonusActive(holder, false);
            com.merlinkitsune.astral_dice.effect.KangelFanIndicatorEffect.clear(holder);
            KangelSignItem.untrackCompanion(holder);
            AmeSignItem.untrackCompanion(holder);
            AlSignItem.clearStarlightAttributes(holder);
            DorothySignItem.refreshWarmthModifier(holder);
            DorothySignItem.refreshAttackBonus(holder);
            Z3000SignItem.refreshAttackBonus(holder);
            AmeSignItem.clearModifiers(holder);
            AbyssMarkManager.clearAttackBonus(holder);
            PandamanSignItem.refreshMaxHealthBonus(holder);
            SignAttributeUtil.remove(holder, Attributes.ARMOR, "fen_def_armor");
            SignAttributeUtil.remove(holder, Attributes.ARMOR, "padman_def_armor");
            SignAttributeUtil.remove(holder, Attributes.MOVEMENT_SPEED, "padman_active_speed");
            SignAttributeUtil.remove(holder, Attributes.ARMOR, "papara_def_armor");
            SignAttributeUtil.remove(holder, Attributes.ARMOR, "nancy_lu_def_armor");
            SignAttributeUtil.remove(holder, Attributes.ARMOR, NardisSignItem.DEFENSE_ARMOR_KEY);
            KangelSignItem.refreshTeamDefense(holder);
            com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem.reconcileArmor(holder);
            if (holder.getMaxHealth() < oldMaximum && holder.getHealth() > holder.getMaxHealth()) {
                holder.setHealth(holder.getMaxHealth());
            }
        }
    }

    private static void suspendSelfEffects(LivingEntity holder) {
        ModEffectRemoval.remove(holder, ModEffects.ALANA_IRON_MAIDEN.get());
        ModEffectRemoval.remove(holder, ModEffects.JASMINE_SWEEP.get());
        ModEffectRemoval.remove(holder, ModEffects.MISAKI_BURST.get());
    }
}
