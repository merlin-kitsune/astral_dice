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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Publishes Astral Dice combat stats to the player attributes read by Apothic Attributes. */
public final class ApothicAttributesCompat {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, AstralDiceMod.MODID);
    private static final RegistryObject<Attribute> BASE_ATTACK = registerStat("base_attack", 0);
    private static final RegistryObject<Attribute> BASE_DEFENSE = registerStat("base_defense", 0);
    private static final RegistryObject<Attribute> MAGIC_DAMAGE_BONUS = registerStat("magic_damage_bonus", 0);
    private static final RegistryObject<Attribute> SIGN_ACTIVE_COOLDOWN = registerStat("sign_active_cooldown", 0);
    private static final RegistryObject<Attribute> EFFECT_CARD_COOLDOWN =
            registerStat("effect_card_cooldown", EffectCardPeriod.COOLDOWN_SECONDS);
    private static final RegistryObject<Attribute> EFFECT_CARD_PLAY_LIMIT =
            registerStat("effect_card_play_limit", EffectCardPeriod.BASE_PLAYS);
    private static final RegistryObject<Attribute> COUNTERATTACK_DAMAGE =
            registerStat("counterattack_damage", 0);
    private static final RegistryObject<Attribute> DODGE_CHANCE =
            ATTRIBUTES.register("dodge_chance", () -> new RangedAttribute(
                    "attribute.astral_dice.dodge_chance", 0, 0, 100).setSyncable(true));
    private static final RegistryObject<Attribute> FLAT_DAMAGE_REDUCTION =
            registerStat("flat_damage_reduction", 0);
    private static final RegistryObject<Attribute> GENERAL_DAMAGE_REDUCTION =
            registerStat("general_damage_reduction", 0);

    private static final String STAT_MODIFIER = "combat_stat";
    private static final int REFRESH_INTERVAL = 5;
    private static final double TICKS_PER_SECOND = 20.0;

    private ApothicAttributesCompat() {
    }

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
        modBus.addListener(ApothicAttributesCompat::addDodgeChance);
        if (ModList.get().isLoaded("attributeslib")) {
            modBus.addListener(ApothicAttributesCompat::addPlayerAttributes);
        }
        MinecraftForge.EVENT_BUS.addListener(ApothicAttributesCompat::onPlayerTick);
    }

    private static RegistryObject<Attribute> registerStat(String name, double baseValue) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute(
                "attribute.astral_dice." + name, baseValue, 0, Integer.MAX_VALUE).setSyncable(true));
    }

    private static void addDodgeChance(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, DODGE_CHANCE.get());
    }

    /** Current percentage points, including modifiers supplied by other content. */
    public static double dodgeChance(LivingEntity defender) {
        return dodgeChance(defender, DiceCombatEvents.dodgeCounterCards(DiceCombatEvents.findEquippedDie(defender)));
    }

    static double dodgeChance(LivingEntity defender, int dodgeCards) {
        double cardBonus = dodgeCards * CardRegistry.DODGE_COUNTER_BONUS;
        if (defender instanceof Player player) {
            SignAttributeUtil.apply(player, DODGE_CHANCE.get(), STAT_MODIFIER,
                    AdrenalineChipItem.dodgeBonus(player) + SignSkillUpgrade.MOSES_DODGE_CHANCE.value(player, 0) + cardBonus,
                    AttributeModifier.Operation.ADDITION);
        }
        var attribute = defender.getAttribute(DODGE_CHANCE.get());
        double attributeValue = attribute == null ? 0.0 : attribute.getValue();
        if (defender instanceof Player) return attributeValue;
        var sign = SignEquipCheck.findActiveSign(defender, ModItems.MOSES_SIGN.get());
        return attributeValue + cardBonus + AdrenalineChipItem.dodgeBonus(defender) + SignSkillUpgrade.MOSES_DODGE_CHANCE.value(sign, 0);
    }

    private static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, BASE_ATTACK.get());
        event.add(EntityType.PLAYER, BASE_DEFENSE.get());
        event.add(EntityType.PLAYER, MAGIC_DAMAGE_BONUS.get());
        event.add(EntityType.PLAYER, SIGN_ACTIVE_COOLDOWN.get());
        event.add(EntityType.PLAYER, EFFECT_CARD_COOLDOWN.get());
        event.add(EntityType.PLAYER, EFFECT_CARD_PLAY_LIMIT.get());
        event.add(EntityType.PLAYER, COUNTERATTACK_DAMAGE.get());
        event.add(EntityType.PLAYER, FLAT_DAMAGE_REDUCTION.get());
        event.add(EntityType.PLAYER, GENERAL_DAMAGE_REDUCTION.get());
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % REFRESH_INTERVAL != 0) return;
        dodgeChance(player);
        if (!ModList.get().isLoaded("attributeslib")) return;

        // A transient modifier lets the panel's unchanged filter compare each readout against its default.
        SignAttributeUtil.apply(player, BASE_ATTACK.get(), STAT_MODIFIER,
                DiceCombatModifiers.attackPowerBeforeRolls(player), AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, BASE_DEFENSE.get(), STAT_MODIFIER,
                DiceCombatModifiers.equipmentDefenseOf(player), AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, MAGIC_DAMAGE_BONUS.get(), STAT_MODIFIER,
                SpellDamageRegistry.effectCardDamageBonus(player)
                        + com.merlinkitsune.astral_dice.item.sign.DragonSkill.shownBonus(player), AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, SIGN_ACTIVE_COOLDOWN.get(), STAT_MODIFIER,
                BaseSignItem.equippedActiveCooldownTicks(player) / TICKS_PER_SECOND, AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, EFFECT_CARD_COOLDOWN.get(), STAT_MODIFIER,
                EffectCardPeriod.cooldownTicks(player) / TICKS_PER_SECOND - EffectCardPeriod.COOLDOWN_SECONDS,
                AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, EFFECT_CARD_PLAY_LIMIT.get(), STAT_MODIFIER,
                EffectCardPeriod.getMaxAllowed(player) - EffectCardPeriod.BASE_PLAYS, AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, COUNTERATTACK_DAMAGE.get(), STAT_MODIFIER,
                DiceCombatEvents.counterDamageBeforeRolls(player), AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, FLAT_DAMAGE_REDUCTION.get(), STAT_MODIFIER,
                ChipDamageHandler.fixedDamageReduction(player), AttributeModifier.Operation.ADDITION);
        SignAttributeUtil.apply(player, GENERAL_DAMAGE_REDUCTION.get(), STAT_MODIFIER,
                DamageRuleRegistry.generalReduction(player) * 100.0, AttributeModifier.Operation.ADDITION);
    }
}
