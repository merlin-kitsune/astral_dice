package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.event.ChipDamageHandler;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignAttributeUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Publishes Astral Dice combat stats to the player attributes read by Apothic Attributes. */
public final class ApothicAttributesCompat {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, AstralDiceMod.MODID);
    private static final DeferredHolder<Attribute, Attribute> BASE_ATTACK = registerStat("base_attack", 0);
    private static final DeferredHolder<Attribute, Attribute> BASE_DEFENSE = registerStat("base_defense", 0);
    private static final DeferredHolder<Attribute, Attribute> MAGIC_DAMAGE_BONUS = registerStat("magic_damage_bonus", 0);
    private static final DeferredHolder<Attribute, Attribute> SIGN_ACTIVE_COOLDOWN = registerStat("sign_active_cooldown", 0);
    private static final DeferredHolder<Attribute, Attribute> EFFECT_CARD_COOLDOWN =
            registerStat("effect_card_cooldown", EffectCardPeriod.COOLDOWN_SECONDS);
    private static final DeferredHolder<Attribute, Attribute> EFFECT_CARD_PLAY_LIMIT =
            registerStat("effect_card_play_limit", EffectCardPeriod.BASE_PLAYS);
    private static final DeferredHolder<Attribute, Attribute> COUNTERATTACK_DAMAGE =
            registerStat("counterattack_damage", 0);
    private static final DeferredHolder<Attribute, Attribute> DODGE_CHANCE =
            ATTRIBUTES.register("dodge_chance", () -> new RangedAttribute(
                    "attribute.astral_dice.dodge_chance", 0, 0, 100).setSyncable(true));
    private static final DeferredHolder<Attribute, Attribute> FLAT_DAMAGE_REDUCTION =
            registerStat("flat_damage_reduction", 0);
    private static final DeferredHolder<Attribute, Attribute> GENERAL_DAMAGE_REDUCTION =
            registerStat("general_damage_reduction", 0);

    private static final String STAT_MODIFIER = "combat_stat";
    private static final int REFRESH_INTERVAL = 5;
    private static final double TICKS_PER_SECOND = 20.0;

    private ApothicAttributesCompat() {
    }

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
        modBus.addListener(ApothicAttributesCompat::addDodgeChance);
        if (ModList.get().isLoaded("apothic_attributes")) {
            modBus.addListener(ApothicAttributesCompat::addPlayerAttributes);
        }
        NeoForge.EVENT_BUS.addListener(ApothicAttributesCompat::onPlayerTick);
    }

    private static DeferredHolder<Attribute, Attribute> registerStat(String name, double baseValue) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute(
                "attribute.astral_dice." + name, baseValue, 0, Integer.MAX_VALUE).setSyncable(true));
    }

    private static void addDodgeChance(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, DODGE_CHANCE);
    }

    /** Current percentage points, including modifiers supplied by other content. */
    public static double dodgeChance(LivingEntity defender) {
        return dodgeChance(defender, DiceCombatEvents.dodgeCounterCards(DiceCombatEvents.findEquippedDie(defender)));
    }

    static double dodgeChance(LivingEntity defender, int dodgeCards) {
        double cardBonus = dodgeCards * CardRegistry.DODGE_COUNTER_BONUS;
        if (defender instanceof Player player) {
            SignAttributeUtil.apply(player, DODGE_CHANCE, STAT_MODIFIER,
                    AdrenalineChipItem.dodgeBonus(player) + SignSkillUpgrade.MOSES_DODGE_CHANCE.value(player, 0) + cardBonus,
                    AttributeModifier.Operation.ADD_VALUE);
        }
        var attribute = defender.getAttribute(DODGE_CHANCE);
        double attributeValue = attribute == null ? 0.0 : attribute.getValue();
        if (defender instanceof Player) return attributeValue;
        var sign = SignEquipCheck.findActiveSign(defender, ModItems.MOSES_SIGN.get());
        return attributeValue + cardBonus + AdrenalineChipItem.dodgeBonus(defender) + SignSkillUpgrade.MOSES_DODGE_CHANCE.value(sign, 0);
    }

    private static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, BASE_ATTACK);
        event.add(EntityType.PLAYER, BASE_DEFENSE);
        event.add(EntityType.PLAYER, MAGIC_DAMAGE_BONUS);
        event.add(EntityType.PLAYER, SIGN_ACTIVE_COOLDOWN);
        event.add(EntityType.PLAYER, EFFECT_CARD_COOLDOWN);
        event.add(EntityType.PLAYER, EFFECT_CARD_PLAY_LIMIT);
        event.add(EntityType.PLAYER, COUNTERATTACK_DAMAGE);
        event.add(EntityType.PLAYER, FLAT_DAMAGE_REDUCTION);
        event.add(EntityType.PLAYER, GENERAL_DAMAGE_REDUCTION);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % REFRESH_INTERVAL != 0) return;
        dodgeChance(player);
        if (!ModList.get().isLoaded("apothic_attributes")) return;

        // A transient modifier lets the panel's unchanged filter compare each readout against its default.
        SignAttributeUtil.apply(player, BASE_ATTACK, STAT_MODIFIER,
                DiceCombatModifiers.attackPowerBeforeRolls(player), AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, BASE_DEFENSE, STAT_MODIFIER,
                DiceCombatModifiers.equipmentDefenseOf(player), AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, MAGIC_DAMAGE_BONUS, STAT_MODIFIER,
                SpellDamageRegistry.effectCardDamageBonus(player)
                        + com.merlinkitsune.astral_dice.item.sign.DragonSkill.shownBonus(player), AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, SIGN_ACTIVE_COOLDOWN, STAT_MODIFIER,
                BaseSignItem.equippedActiveCooldownTicks(player) / TICKS_PER_SECOND, AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, EFFECT_CARD_COOLDOWN, STAT_MODIFIER,
                EffectCardPeriod.cooldownTicks(player) / TICKS_PER_SECOND - EffectCardPeriod.COOLDOWN_SECONDS,
                AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, EFFECT_CARD_PLAY_LIMIT, STAT_MODIFIER,
                EffectCardPeriod.getMaxAllowed(player) - EffectCardPeriod.BASE_PLAYS, AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, COUNTERATTACK_DAMAGE, STAT_MODIFIER,
                DiceCombatEvents.counterDamageBeforeRolls(player), AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, FLAT_DAMAGE_REDUCTION, STAT_MODIFIER,
                ChipDamageHandler.fixedDamageReduction(player), AttributeModifier.Operation.ADD_VALUE);
        SignAttributeUtil.apply(player, GENERAL_DAMAGE_REDUCTION, STAT_MODIFIER,
                DamageRuleRegistry.generalReduction(player) * 100.0, AttributeModifier.Operation.ADD_VALUE);
    }
}
