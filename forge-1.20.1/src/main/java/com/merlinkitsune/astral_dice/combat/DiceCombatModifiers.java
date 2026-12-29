package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.item.chip.CompanionChips;
import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.SouriSignItem;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem;
import com.merlinkitsune.astral_dice.item.sign.MisakiSkill;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.starengine.combat.CombatFormula;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.effect.BerserkEffect;
import com.merlinkitsune.astral_dice.effect.KingPowerEffect;
import com.merlinkitsune.astral_dice.effect.BlueCurseEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.UnwaveringEffect;
import com.merlinkitsune.astral_dice.effect.DragonRoarBreakEffect;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.chip.BoxingGlovesChipItem;
import com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem;
import com.merlinkitsune.astral_dice.item.chip.RevengeHalberdChipItem;
import com.merlinkitsune.astral_dice.item.chip.ElectricSwordChipItem;
import com.merlinkitsune.astral_dice.item.chip.AdvancedPeripheralsChipItem;
import com.merlinkitsune.astral_dice.item.chip.CutterChipItem;
import com.merlinkitsune.astral_dice.item.chip.CutterBladeChipItem;
import com.merlinkitsune.astral_dice.item.chip.EagleScopeChipItem;
import com.merlinkitsune.astral_dice.item.sign.FenSignItem;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import com.merlinkitsune.astral_dice.item.sign.MosesEnigmaticLink;
import com.merlinkitsune.astral_dice.item.sign.MosesSignItem;
import com.merlinkitsune.astral_dice.effect.WeaknessRevealEffect;
import com.merlinkitsune.astral_dice.item.sign.JasmineSignItem;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.PadmanSignItem;
import com.merlinkitsune.astral_dice.item.sign.NardisSignItem;
import com.merlinkitsune.starengine.item.BossEntityUtil;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import com.merlinkitsune.starengine.api.combat.HostileTargets;

/**
 * 骰神赐福攻防修饰器注册表:管理攻击力/防御力修饰器的有序注册与内置修饰器。
 *
 * 内置修饰器覆盖:
 * - 受击修饰和独立追加伤害
 * - 卡牌掷骰(攻击/防御);
 * - 全部立牌与筹码的战斗加成(护法 misaki/扫地机 jasmine/吸血鬼 papara/秘密侦探 bonnie/
 *   上班族 padman/隐匿调查,以及美工刀/瞄具/标靶/手电筒等筹码)。
 *
 * 防御力规范(必须遵守):**仅战斗牌(防御牌)参与骰战防御修饰器**(只有防御牌数值是区间变动,
 * 由 {@link CardRegistry} 掷骰。固定防御点数先计入，护甲与韧性随后折算。
 *
 * 附属内容(新立牌/筹码/效果/联动)实现 {@link AttackPowerModifier} / {@link DefensePowerModifier}
 * 并通过 register 注册即可影响攻防,无需修改 DiceCombatEvents 主流程。
 *
 * <p>另含**受击侧(受伤方)伤害修饰器**注册表({@link VictimDamageModifier}):作用于**任何来源**的
 * 最终伤害,与攻击方是否触发骰神赐福无关(内置:末影骰子雨中/水下 +40%)。
 */
public final class DiceCombatModifiers {

    // 额外加伤修饰器表(与攻击力修饰器**分离**:见 extraDamageOf 的口径说明)
    private static final List<ExtraDamageModifier> EXTRA_DAMAGE_MODIFIERS = new ArrayList<>();
    // 与独立追加伤害分表，避免影响反击、攻击力快照或再次触发受击事件。
    private static final List<ExtraDamageModifier> DEFENDED_CHIP_DAMAGE = new ArrayList<>();

    private static final List<AttackPowerModifier> BUILTIN_ATTACK_MODIFIERS = new ArrayList<>();
    private static final List<AttackPowerModifier> ATTACK_MODIFIERS = new ArrayList<>();
    private static final List<DefensePowerModifier> DEFENSE_MODIFIERS = new ArrayList<>();

    private DiceCombatModifiers() {
    }

    // 注册攻击力修饰器(按注册顺序执行)
    public static void registerAttackModifier(AttackPowerModifier modifier) {
        ATTACK_MODIFIERS.add(modifier);
    }

    // 注册防御力修饰器(按注册顺序执行;仅战斗防御牌使用)
    public static void registerDefenseModifier(DefensePowerModifier modifier) {
        DEFENSE_MODIFIERS.add(modifier);
    }

    static double builtinAttackPower(DiceCombatContext ctx, double attack) {
        if (ctx != null) {
            for (AttackPowerModifier modifier : BUILTIN_ATTACK_MODIFIERS) {
                attack = modifier.apply(ctx, attack);
            }
        }
        return attack;
    }

    public static List<AttackPowerModifier> attackModifiers() {
        return List.copyOf(ATTACK_MODIFIERS);
    }

    /**
     * **额外加伤**修饰器在这里汇总，结算时与状态属性增量合并为一次 {@code astral_dice:extra_damage} 命中。
     *
     * <p>与 {@link #attackModifiers()} **分离**:这些加伤不得并进「攻击力」—— 否则会污染依赖「攻击力快照」
     * 的效果(教主立牌降神的「狐光攻击基数」)⇒ 2026-09-25 用户裁决拆成独立通道,文案一律称「攻击伤害」
     * (加到玩家基础伤害的才叫「攻击力」)。
     */
    public static int extraDamageOf(DiceCombatContext ctx) {
        return sumDamage(ctx, EXTRA_DAMAGE_MODIFIERS);
    }

    static int defendedChipDamage(DiceCombatContext ctx) {
        return sumDamage(ctx, DEFENDED_CHIP_DAMAGE);
    }

    private static int sumDamage(DiceCombatContext ctx, List<ExtraDamageModifier> modifiers) {
        if (ctx == null) return 0;
        int sum = 0;
        for (ExtraDamageModifier modifier : modifiers) {
            sum += Math.max(0, modifier.extraDamage(ctx));
        }
        return sum;
    }

    /** 由立牌、筹码和效果牌状态直接提供的攻击点数。 */
    static int statusAttackPower(LivingEntity attacker) {
        var kingPower = attacker.getEffect(ModEffects.KING_POWER.get());
        var berserk = attacker.getEffect(ModEffects.BERSERK.get());
        int bonus = (kingPower == null ? 0 : KingPowerEffect.ATTACK_BONUS_PER_LEVEL * AstralGameplayConstants.stackedEffectLevel(kingPower.getAmplifier()))
                + (berserk == null ? 0 : BerserkEffect.ATTACK_BONUS_PER_LEVEL * AstralGameplayConstants.stackedEffectLevel(berserk.getAmplifier()));
        if (attacker.hasEffect(ModEffects.HOLY_SWORD_GUARD.get())) bonus += 2;
        bonus += com.merlinkitsune.astral_dice.effect.ConcealmentEffect.attackBonus(attacker);
        if (attacker.hasEffect(ModEffects.FEN_FRENZY.get())
                && CurioSlotUtil.hasDiceEquipped(attacker)) {
            bonus += SignSkillUpgrade.FEN_ACTIVE_ATTACK.value(attacker, 3);
        }
        bonus += NancyLuSignItem.getActiveAttackBonus(attacker);
        if (attacker instanceof Player player) {
            var energy = player.getEffect(ModEffects.SUPER_ENERGY.get());
            if (energy != null) bonus += 2 * Math.min(10, energy.getAmplifier() + 1);
            if (player.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.GOURD_DRINK.get())) {
                bonus += (int) com.merlinkitsune.astral_dice.effect.GourdDrinkEffect.ATTACK_BONUS;
            }
            if (player.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.IMMORTAL_BREW.get())) {
                bonus += (int) com.merlinkitsune.astral_dice.effect.ImmortalBrewEffect.ATTACK_BONUS;
            }
        }
        if (MosesSignItem.isEquipped(attacker)) bonus += WeaknessRevealEffect.attackBonus(attacker);
        if (SouriSignItem.isEquipped(attacker) && attacker.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.SOURI_DRAGON.get())) {
            bonus += com.merlinkitsune.astral_dice.item.sign.SouriSignManager.getGoldScales(attacker)
                    * com.merlinkitsune.astral_dice.item.sign.SouriSignManager.ATTACK_PER_SCALE;
        }

        if (attacker.hasEffect(ModEffects.MISAKI_BURST.get())
                && !SignEquipCheck.findActiveSign(attacker, ModItems.MISAKI_SIGN.get()).isEmpty()) {
            bonus += MisakiSkill.ACTIVE_ATTACK_BONUS;
        }
        bonus += ZhaoSignItem.activeOverflowAttackBonus(attacker);
        return bonus;
    }

    static int investigationAttackPower(LivingEntity attacker, LivingEntity target) {
        return 0;
    }

    /** 额外加伤修饰器:返回本次命中应额外结算的点数(0 = 不适用)。 */
    @FunctionalInterface
    public interface ExtraDamageModifier {
        int extraDamage(DiceCombatContext ctx);
    }

    /** 注册额外加伤修饰器(按注册顺序累加) */
    public static void registerExtraDamageModifier(ExtraDamageModifier modifier) {
        EXTRA_DAMAGE_MODIFIERS.add(modifier);
    }


    public static List<DefensePowerModifier> defenseModifiers() {
        return List.copyOf(DEFENSE_MODIFIERS);
    }

    // ===== 受击侧(受伤方)伤害修饰器注册表 =====

    /**
     * 受击侧伤害修饰器:按「受伤方 + 伤害来源」给出**伤害倍率**(1.0 = 不变)。
     *
     * <p>与攻击/防御修饰器不同,本表作用于**任何来源**的伤害(近战/远程/怪物/摔落/溺水/虚空等),
     * 因为"受伤方减益"与攻击方是否触发骰神赐福无关。
     *
     * <p>约定:修饰器必须是**实时谓词**(每次调用基于当前状态重新判定),不得缓存状态 ——
     * 条件不再成立时倍率立即失效(例:末影骰雨中/水下 +40% 在脱下骰子或离开雨/水后立刻消失)。
     */
    @FunctionalInterface
    public interface VictimDamageModifier {
        double multiplier(LivingEntity victim, DamageSource source);
    }

    private static final List<VictimDamageModifier> VICTIM_DAMAGE_MODIFIERS = new ArrayList<>();

    /** 注册受击侧伤害修饰器(按注册顺序连乘) */
    public static void registerVictimDamageModifier(VictimDamageModifier modifier) {
        VICTIM_DAMAGE_MODIFIERS.add(modifier);
    }

    /** 本次伤害应应用的受击侧倍率乘积(纯函数,不落地状态) */
    /** Flat +1 damage when target has Marked across all damage types (excluding derivative extra_damage sub-hits). */
    static int baseMarkDamageBonus(LivingEntity target, DamageSource source) {
        if (source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.EXTRA_DAMAGE)) return 0;
        return MarkManager.getLevel(target) > 0 ? 1 : 0;
    }

    /** Bonus damage from Concealment II (+1.0x Marked) / III (+1.5x Marked, +1.0x extra vs Boss); keeps fractions. */
    static double concealmentMarkDamageBonus(LivingEntity target, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == target) return 0.0D;
        if (source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.EXTRA_DAMAGE)
                || source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.UNREDUCIBLE_DAMAGE)) {
            return 0.0D;
        }
        double bonus = com.merlinkitsune.astral_dice.effect.ConcealmentEffect.markedBonusDamage(attacker, target);
        if (bonus > 0.0D && attacker instanceof Player player && !player.level().isClientSide()) {
            var stage = Attempt.find(player, "investigation");
            // Forge 的远程标记增伤早于解除隐匿。只检查有效调查和本次增伤，最终由 confirmHit 确认。
            if (stage != null && stage.source != null) {
                var hit = com.merlinkitsune.astral_dice.damage.DamageRuleRegistry.currentHit(source, target);
                if (hit != null) hit.markInvestigationHit(stage.source);
            }
        }
        return bonus;
    }

    /** Fixed damage from signs that reward attacking marked targets. */
    static int markedTargetDamageBonus(LivingEntity target, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == target) return 0;
        if (source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.EXTRA_DAMAGE)
                || source.is(com.merlinkitsune.astral_dice.damage.ModDamageTypes.UNREDUCIBLE_DAMAGE)) {
            return 0;
        }
        int bonus = MarkManager.getLevel(target) > 0
                && (attacker instanceof Player player
                        ? hasCurio(player, ModItems.BONNIE_SIGN.get())
                        : SignEquipCheck.isEquipped(attacker, ModItems.BONNIE_SIGN.get()))
                ? SignSkillUpgrade.BONNIE_MARK_DAMAGE.value(attacker, 3) : 0;
        int abyssStacks = com.merlinkitsune.astral_dice.item.AbyssMarkManager.getStacks(target);
        java.util.UUID abyssOwner = abyssStacks > 0
                ? com.merlinkitsune.astral_dice.item.AbyssMarkManager.getOwner(target) : null;
        if (abyssOwner != null
                && abyssOwner.equals(attacker.getUUID())
                && com.merlinkitsune.astral_dice.item.sign.SykesSignItem.wearsSign(attacker)) {
            bonus += abyssStacks;
        }
        return bonus;
    }

    static double victimDamageFactor(LivingEntity victim, DamageSource source) {
        if (victim == null) return 1.0;
        double factor = 1.0;
        for (VictimDamageModifier modifier : VICTIM_DAMAGE_MODIFIERS) {
            factor *= modifier.multiplier(victim, source);
        }
        return factor;
    }

    /** 1 点防御力折算到玩家 ARMOR 属性的护甲值(= 1 ÷ 玩家护甲系数;2026-10-25 口径修正)。 */
    public static final double PLAYER_ARMOR_PER_DEFENSE = 1.0 / com.merlinkitsune.starengine.combat.CombatFormula.PLAYER_ARMOR_COEF;
    /** 1 点防御力折算到生物 ARMOR 属性的护甲值(= 1 ÷ 生物护甲系数)。 */
    public static final double MOB_ARMOR_PER_DEFENSE = 1.0 / com.merlinkitsune.starengine.combat.CombatFormula.MOB_ARMOR_COEF;

    /**
     * 防御力点数 → 原版护甲值。玩家与生物两侧的护甲系数不同(0.30 / 0.40),必须分开换算,
     * 否则「防御力 +X」落到骰战防御力上只剩 X × 护甲系数 × 折算比。
     */
    public static double armorValueForDefensePoints(double defensePoints, boolean playerSide) {
        return defensePoints * (playerSide ? PLAYER_ARMOR_PER_DEFENSE : MOB_ARMOR_PER_DEFENSE);
    }

    /** 原版护甲值 → 防御力点数({@link #armorValueForDefensePoints} 的逆运算;反向换算的唯一入口)。 */
    public static double defensePointsForArmor(double armor, boolean playerSide) {
        return armor * (playerSide
                ? com.merlinkitsune.starengine.combat.CombatFormula.PLAYER_ARMOR_COEF
                : com.merlinkitsune.starengine.combat.CombatFormula.MOB_ARMOR_COEF);
    }

    /** 同上,按实体是否 Player 自动选阵营系数(用于目标可能是怪物的调用点)。 */
    public static double armorValueForDefensePoints(double defensePoints, net.minecraft.world.entity.LivingEntity entity) {
        return armorValueForDefensePoints(defensePoints, entity instanceof Player);
    }

    private record DefenseAttribute(double weighted, double astral) {}

    private static final EquipmentSlot[] EQUIPMENT_SLOTS = EquipmentSlot.values();

    /** Read each slot's own modifiers for the base-defense readout. */
    static int equipmentDefenseOf(Player player) {
        var armor = new HashMap<UUID, AttributeModifier>();
        var toughness = new HashMap<UUID, AttributeModifier>();
        for (EquipmentSlot slot : EQUIPMENT_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            forEachEquipmentModifier(stack, slot, (attribute, modifier) -> {
                if (attribute == Attributes.ARMOR) armor.put(modifier.getId(), modifier);
                if (attribute == Attributes.ARMOR_TOUGHNESS) toughness.put(modifier.getId(), modifier);
            });
        }
        double armorPoints = equipmentAttributeValue(player.getAttribute(Attributes.ARMOR), armor.values());
        double toughnessPoints = equipmentAttributeValue(player.getAttribute(Attributes.ARMOR_TOUGHNESS), toughness.values());
        double defense = armorPoints * CombatFormula.PLAYER_ARMOR_COEF + toughnessPoints * CombatFormula.PLAYER_TOUGHNESS_COEF;
        return (int) Math.floor(defense + 1.0E-6D);
    }

    private static void forEachEquipmentModifier(ItemStack stack, EquipmentSlot slot,
            java.util.function.BiConsumer<net.minecraft.world.entity.ai.attributes.Attribute, AttributeModifier> consumer) {
        var nbt = stack.getTag();
        if (nbt == null || !nbt.contains("AttributeModifiers", net.minecraft.nbt.Tag.TAG_LIST)) {
            stack.getItem().getAttributeModifiers(slot, stack).forEach(consumer);
            return;
        }
        var modifiers = nbt.getList("AttributeModifiers", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < modifiers.size(); i++) {
            var entry = modifiers.getCompound(i);
            if (entry.contains("Slot", net.minecraft.nbt.Tag.TAG_STRING) && !slot.getName().equals(entry.getString("Slot"))) continue;
            var attributeId = net.minecraft.resources.ResourceLocation.tryParse(entry.getString("AttributeName"));
            if (attributeId == null) continue;
            var attribute = net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.getOptional(attributeId);
            var modifier = AttributeModifier.load(entry);
            if (modifier != null && modifier.getId().getMostSignificantBits() != 0L
                    && modifier.getId().getLeastSignificantBits() != 0L) {
                attribute.ifPresent(value -> consumer.accept(value, modifier));
            }
        }
    }

    private static double equipmentAttributeValue(AttributeInstance instance, Iterable<AttributeModifier> equipment) {
        if (instance == null) return 0.0;
        var adjustment = new AttributeAdjustment();
        for (AttributeModifier modifier : equipment) applyAttributeModifier(adjustment, modifier);
        return instance.getAttribute().sanitizeValue(adjustment.value(instance.getBaseValue()));
    }

    /** 护甲与韧性、固定防御和属性权重在显示与战斗中采用同一口径。 */
    public static int defensePowerBeforeRolls(LivingEntity entity) {
        double defense = defensePowerBeforeRolls(entity, false, 0.0);
        return (int) Math.floor(defense + 1.0E-6D);
    }

    static double defensePowerBeforeRolls(LivingEntity entity, boolean bypassArmor, double modifier) {
        double defense = Math.max(0.0, defensePower(entity, bypassArmor) + VanillaMonsterDefense.bonus(entity) + modifier);
        return entity instanceof Player ? defense : Math.floor(defense + 1.0E-6D);
    }

    /** 强化怪按成长前的防御判定，避免把追加的防御再次算入门槛。 */
    public static int defenseForEliteCheck(LivingEntity entity) {
        return (int) Math.floor(Math.max(0.0, defensePower(entity, false)) + 1.0E-6D);
    }

    private static double defensePower(LivingEntity entity, boolean bypassArmor) {
        var armorAttribute = entity.getAttribute(Attributes.ARMOR);
        var toughnessAttribute = entity.getAttribute(Attributes.ARMOR_TOUGHNESS);
        boolean player = entity instanceof Player;
        boolean checkCurse = player && !bypassArmor;
        var armorCurse = checkCurse ? MosesEnigmaticLink.armorCurseModifier(armorAttribute) : null;
        var toughnessCurse = checkCurse ? MosesEnigmaticLink.armorCurseModifier(toughnessAttribute) : null;
        boolean suppressCurse = (armorCurse != null || toughnessCurse != null)
                && MosesEnigmaticLink.isActive((Player) entity);
        var armor = defenseAttribute(armorAttribute, bypassArmor, suppressCurse ? armorCurse : null);
        var toughness = defenseAttribute(toughnessAttribute, bypassArmor, suppressCurse ? toughnessCurse : null);
        var unwavering = entity.getEffect(ModEffects.UNWAVERING.get());
        double astral = unwavering == null ? 0.0 : UnwaveringEffect.defensePoints(unwavering.getAmplifier());
        if (entity.hasEffect(ModEffects.BLUE_CURSE.get())) astral -= BlueCurseEffect.DEFENSE_PENALTY;
        double armorCoefficient = player ? CombatFormula.PLAYER_ARMOR_COEF : CombatFormula.MOB_ARMOR_COEF;
        double toughnessCoefficient = player ? CombatFormula.PLAYER_TOUGHNESS_COEF : CombatFormula.MOB_TOUGHNESS_COEF;
        astral += armor.astral() * armorCoefficient + toughness.astral() * toughnessCoefficient;
        if (bypassArmor) return astral;

        // The native armor and toughness operands already include their attribute adjustments.
        return astral + armor.weighted() * armorCoefficient + toughness.weighted() * toughnessCoefficient;
    }

    /** Native armor and toughness include all modifiers except a temporarily suppressed ring curse. */
    public static double vanillaArmorAttribute(LivingEntity entity, Attribute attribute) {
        if (entity instanceof Player player) {
            AttributeInstance instance = entity.getAttribute(attribute);
            AttributeModifier curse = MosesEnigmaticLink.armorCurseModifier(instance);
            if (curse != null && MosesEnigmaticLink.isActive(player)) {
                var adjustment = new AttributeAdjustment();
                for (AttributeModifier modifier : instance.getModifiers()) {
                    if (modifier != curse) applyAttributeModifier(adjustment, modifier);
                }
                return instance.getAttribute().sanitizeValue(adjustment.value(instance.getBaseValue()));
            }
        }
        return entity.getAttributeValue(attribute);
    }

    private static DefenseAttribute defenseAttribute(AttributeInstance instance, boolean bypassArmor,
                                                     AttributeModifier ignoredCurse) {
        if (instance == null) return new DefenseAttribute(0.0, 0.0);
        double astral = 0.0;
        var weighted = new AttributeAdjustment();
        for (AttributeModifier modifier : instance.getModifiers()) {
            if (modifier == ignoredCurse) continue;
            if (UnwaveringEffect.ARMOR_MODIFIER_ID.equals(modifier.getId())) continue;
            if (isAstralFlatModifier(modifier)) {
                astral += modifier.getAmount();
            } else if (!bypassArmor) {
                if (DragonRoarBreakEffect.ARMOR_MODIFIER_ID.equals(modifier.getId())) {
                    astral += modifier.getAmount();
                } else {
                    applyAttributeModifier(weighted, modifier);
                }
            }
        }
        if (bypassArmor) return new DefenseAttribute(0.0, astral);
        return new DefenseAttribute(instance.getAttribute().sanitizeValue(weighted.value(instance.getBaseValue())), astral);
    }

    /**
     * 效果牌/立牌/筹码的防御力统一按「1 防御力 = 1 ÷ 阵营护甲系数 护甲值」折算为真实护甲值
     * (见 {@link #armorValueForDefensePoints})。
     * 通过瞬态 ARMOR 属性修饰器施加:仅当数值变化时才增删(避免每 tick 属性同步)。
     * 数值 ≤ 0 时移除修饰器(护甲属性下限 0,负防御自然失效)。
     *
     * <p><b>口径修正</b>:旧实现按固定「×2.0 护甲」折算 —— 那只是旧防御公式「2 + 护甲÷2」的遗留
     * (当时 2 护甲恰 = 1 防御力)。公式改为「2 + 护甲×0.30 + 0.85×韧性」后,同一折算只兑现 60% 的
     * {@code defensePoints} ⇒ 文案「防御力 +X」与实机读数不符(数值口径失真)。现按系数倒数换算:
     * 玩家 +X 防御力落 +X 防御力(≈3.33X 护甲),生物按 0.40 系数(2.5X 护甲)。
     */
    public static void setDefenseArmorBonus(Player player, String modifierKey, int defensePoints) {
        if (player == null || player.level().isClientSide()) return;
        AttributeInstance attr = player.getAttribute(Attributes.ARMOR);
        if (attr == null) return;
        java.util.UUID id = java.util.UUID.nameUUIDFromBytes(
                (AstralDiceMod.MODID + ":" + modifierKey).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        double armor = armorValueForDefensePoints(defensePoints, true);
        AttributeModifier existing = attr.getModifier(id);
        if (armor <= 0) {
            if (existing != null) attr.removeModifier(id);
            return;
        }
        if (existing == null || existing.getAmount() != armor) {
            attr.removeModifier(id);
            attr.addTransientModifier(new AttributeModifier(id, "astral_dice:" + modifierKey, armor,
                    AttributeModifier.Operation.ADDITION));
        }
    }

    /**
     * 客户端求值守卫。
     *
     * <p>本模组的真实战斗永远在服务端结算 ⇒ 客户端上跑这条修饰器链**只可能**是为了显示
     * （HUD 攻击力条）。2026-10-25 用户裁决「所有攻击力都要加入显示，除手持武器本身与
     * 骰战中的随机数值加成」⇒ 显示口径（{@code ctx.displaySnapshot}）不再跳过。
     * 其余客户端求值（未来若有非显示用途）仍然拦下，保持原语义。
     */
    private static boolean skipOnClient(DiceCombatContext ctx) {
        return ctx.attacker.level().isClientSide() && !ctx.displaySnapshot;
    }
    /**
     * 施加/覆盖一个**瞬态攻击力加成**（2026-10-10 事件效果「红温警告」引入）。
     *
     * <p>与 {@link #setDefenseArmorBonus} 同一口径：效果牌/立牌/事件提供的<b>攻击力点数</b>直接挂到
     * {@code ATTACK_DAMAGE} 属性（系数 1.0），由 {@link #attackPowerOf} 自动计入本模组的攻击力模型；
     * 传 {@code attackPoints <= 0} 表示移除。**瞬态**：死亡/重登即丢失。
     *
     * <p>用 {@code LivingEntity} 形参是为了同时服务敌对生物（「雷暴将至」给范围内怪物 +2 攻击力）。
     */
    public static void setAttackPowerBonus(net.minecraft.world.entity.LivingEntity entity, String modifierKey, int attackPoints) {
        if (entity == null || entity.level().isClientSide()) return;
        net.minecraft.world.entity.ai.attributes.AttributeInstance attr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr == null) return;
        java.util.UUID id = java.util.UUID.nameUUIDFromBytes((AstralDiceMod.MODID + ":" + modifierKey).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        double bonus = attackPoints;
        if (bonus <= 0) {
            if (attr.getModifier(id) != null) attr.removeModifier(id);
            return;
        }
        var existing = attr.getModifier(id);
        if (existing == null || existing.getAmount() != bonus) {
            attr.removeModifier(id);
            attr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, AstralDiceMod.MODID + ":" + modifierKey, bonus, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        }
    }

    /**
     * 同 {@link #setDefenseArmorBonus(net.minecraft.world.entity.player.Player, String, int)}，但接受任意生物
     * （「雷暴将至」给范围内敌对生物 +2 防御力）。
     */
    public static void setDefenseArmorBonus(net.minecraft.world.entity.LivingEntity entity, String modifierKey, int defensePoints) {
        if (entity == null || entity.level().isClientSide()) return;
        net.minecraft.world.entity.ai.attributes.AttributeInstance attr = entity.getAttribute(Attributes.ARMOR);
        if (attr == null) return;
        java.util.UUID id = java.util.UUID.nameUUIDFromBytes((AstralDiceMod.MODID + ":" + modifierKey).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        double armor = armorValueForDefensePoints(defensePoints, entity instanceof Player);
        if (armor <= 0) {
            if (attr.getModifier(id) != null) attr.removeModifier(id);
            return;
        }
        var existing = attr.getModifier(id);
        if (existing == null || existing.getAmount() != armor) {
            attr.removeModifier(id);
            attr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, AstralDiceMod.MODID + ":" + modifierKey, armor, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        }
    }

    // 通用掷骰:1~max(含)(public:供 CardRegistry 等外部使用)
    public static int rollDice(int max) {
        return ThreadLocalRandom.current().nextInt(1, max + 1);
    }

    // 带下限掷骰:min~max(含)(public:供 CardRegistry 等外部使用)
    public static int rollDice(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }


    /**
     * **战斗牌专用掷骰**:单次随机 + **点数越高命中率越低**。
     *
     * <p>取值范围 {@code [min, max]};令 {@code n = max - min + 1}、{@code j = 结果 - min}(0 基),
     * 权重 {@code w(j) = (2n - 1) - j} —— 最低点权重 {@code 2n-1}、最高点权重 {@code n}(比 ≈ 2:1),
     * 即**严格递减**;总权重 {@code n(3n-1)/2}。抽样为**一次** {@code nextInt(总权重)} + 线性累计
     * 权重扫描(逆变换法);n ≤ 20 故无需二分、也**不再**掷两次。
     *
     * <p>分布特征(离线复算,旧口径「掷 2 次取最大值」括号内):
     * <ul>
     *   <li>中位数落在取值区间**半程附近**:1~3 → 2、1~6 → 3、1~10 → 5、1~20 → 9;</li>
     *   <li>满值命中率 {@code 2/(3n-1)}:25% / 11.8% / 6.9% / 3.4%(旧:55.6% / 30.6% / 19% / 9.8%);</li>
     *   <li>期望值:1.83 / 3.16 / 4.93 / 9.37(旧:2.44 / 4.47 / 7.15 / 13.82,下调 25%~32%)。</li>
     * </ul>
     *
     * <p>⚠️ 玻璃骰子 / 上班族「真的生气了」的**「本次点数取最大值」不经此处** —— 仍由
     * {@code CardRegistry.maxRoll} 直接给上限(见 {@code CardRegistry.roll} 的 maxMode 分支)。
     */
    public static int rollDiceDescending(int min, int max) {
        int n = max - min + 1;
        if (n <= 1) return min;
        int total = n * (3 * n - 1) / 2; // Σ_{j=0}^{n-1} (2n-1-j);n(3n-1) 恒为偶数
        int r = ThreadLocalRandom.current().nextInt(total); // 单次随机
        int acc = 0;
        for (int j = 0; j < n; j++) {
            acc += (2 * n - 1) - j;
            if (r < acc) return min + j;
        }
        return max; // 不可达(acc 恒等于 total);保底
    }

    // 玩家是否佩戴指定 Curios 物品
    /** G6：玩家专属修饰器在注册生物上按「不适用」跳过。 */
    private static Player playerOrNull(DiceCombatContext ctx) {
        return ctx != null && ctx.attacker instanceof Player p ? p : null;
    }

    private static boolean hasCurio(net.minecraft.world.entity.LivingEntity player, net.minecraft.world.item.Item item) {
        if (item instanceof com.merlinkitsune.astral_dice.item.sign.BaseSignItem && CompanionEquipment.merged(player))
            return SignEquipCheck.isEquipped(player, item);
        if (CompanionEquipment.merged(player)) return CompanionEquipment.INSTANCE.loadout(player).entries().stream()
                .anyMatch(e -> e.active() && e.stack().is(item) && CompanionChips.usable(player, e.stack()));
        if (player == null) return false;
        // 总闸门:未佩戴骰子 ⇒ 立牌/筹码的战斗数值加成一律不生效(数值仍保留在附件/物品上)
        if (!com.merlinkitsune.astral_dice.item.CurioSlotUtil.hasDiceEquipped(player)) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(item) && CompanionChips.usable(player, s)).isPresent();
    }

    static {
        // === 内置:攻击卡掷骰(仅收集结果写入上下文,不直接修改攻击力;
        //       骰点+卡牌总和作为 diceAttackBonus 统一经七咒减益后在主方法加入) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            // 显示口径不掷卡：骰战里的随机点数不属于「固定攻击力」，不得进 HUD
            if (ctx.displaySnapshot) return ap;
            int sum = 0;
            for (AppliedStone stone : ctx.enhancement.appliedStones()) {
                if (stone.deferred() || (ctx.counterattack && CardRegistry.isDefense(stone.type()))) continue;
                // 掷骰逻辑统一由 CardRegistry 提供(含 shadow_strike/charge/full_power/meito 等特殊卡)
                // 玻璃骰子:攻击牌点数始终取最大值
                sum += CardRegistry.roll(stone.type(), ctx, ctx.attackerCardsMax);
            }
            ctx.attackCardSum = sum;
            return ap;
        });

        // === 内置:护法立牌(misaki)剑气 ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            // 被动:层数基础伤害加成(1层+1,2层+2,3层+5)
            if (ctx.misakiStacks > 0) {
                ap += switch (ctx.misakiStacks) {
                    case 1 -> 1;
                    case 2 -> 2;
                    case 3 -> 5;
                    default -> 0;
                };
            }
            return ap;
        });

        // === 美工刀 / 美工刀-锋利 ===
        // 2026-09-26 用户裁决(修订 2026-09-25 那次「整块进额外加伤」):「美工刀提供的基础攻击力
        // (+2 和 +4)被错误的划分到了伤害加成。正确情况是**基础值为攻击力加成,治愈点提供伤害加成**」
        // ⇒ 拆成两条链,门槛共用 CutterChipItem.isActive(两条链必须同进同出):
        //   ① 基础值 +2 / +4 → **攻击力修饰器**(进战斗攻击力,也进 HUD 攻击力条);
        //   ② 当前治愈层数   → 在骰战攻防差之前加入，不计入攻击力快照。
        // ⚠️ 已知并接受的代价:① 进攻击力后,教主立牌「降神」的**狐光攻击基数快照**会随之变化 ——
        //   TeruSignItem 施法瞬间快照处(`DiceCombatModifiers.attackPowerOf(caster)`),而本修饰器在该
        //   口径内生效。这是 2026-09-25「三项不进攻击力以免污染降神快照」的初衷被本次需求**覆盖**
        //   后的必然结果,不是缺陷(2026-09-26 用户明确选择「进攻击力,快照含它」)。
        // ⚠️ ②「每枚各计 1 份」同样是 2026-09-26 用户裁决:两枚美工刀同时装备 ⇒ 治愈部分**叠加两次**。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (!CutterChipItem.isActive(ctx.attacker)) return ap;
            if (hasCurio(ctx.attacker, ModItems.CUTTER_CHIP.get())) ap += CutterChipItem.BASE_ATTACK;
            if (hasCurio(ctx.attacker, ModItems.CUTTER_BLADE_CHIP.get())) ap += CutterBladeChipItem.BASE_ATTACK;
            return ap;
        });
        DEFENDED_CHIP_DAMAGE.add(ctx -> {
            if (ctx.attacker.level().isClientSide()) return 0;
            if (!CutterChipItem.isActive(ctx.attacker)) return 0;
            Player __pl = playerOrNull(ctx);
            if (__pl == null) return 0;
            int healing = HealingManager.getPoints(__pl);
            if (healing <= 0) return 0;
            int copies = 0;
            if (hasCurio(ctx.attacker, ModItems.CUTTER_CHIP.get())) copies++;
            if (hasCurio(ctx.attacker, ModItems.CUTTER_BLADE_CHIP.get())) copies++;
            return healing * copies;
        });

        // === 内置:普通瞄具/鹰眼瞄具(攻击力+2;骰神赐福期间攻击时施加 1 层标记) ===
        // ⚠️ 「瞄具类攻击实际上受**骰神赐福门控** —— 不按骰神赐福模式攻击目标
        //   (近战类)则不应该触发」⇒ 标记与鹰眼的加成都要求 `DICE_BLESSING` 生效;
        //   普通瞄具的固定 +2 仍**无条件**(与 tooltip 同源:「攻击力 +2。骰神赐福期间攻击时对目标施加 1 层标记」)。
        //   旧实现只判「是否佩戴」⇒ 未处于赐福期间也会施加标记/加成,与文案不符,本次补齐门控。
        // ⚠️ **鹰眼瞄具的加成已从本修饰器移出**(攻击力通道 → 额外加伤通道,
        //   见下方同件筹码的专属块)—— 本处只负责「施加 1 层标记」与「记录命中前的标记层数」。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            // ⚠️ 本线(forge)必须 .get():此处 ModEffects 暴露的是 RegistryObject,hasEffect 只收 MobEffect 实例;
            //    neo 两线是 DeferredHolder(实现 Holder<MobEffect>)⇒ 可直接传给 hasEffect(Holder)。勿互相照抄。
            boolean blessed = ctx.attacker.hasEffect(ModEffects.DICE_BLESSING.get());
            if (hasCurio(ctx.attacker, ModItems.SCOPE_CHIP.get())) {
                ap += 2;
                if (blessed && ctx.event != null) MarkManager.apply(ctx.target);
            }
            if (hasCurio(ctx.attacker, ModItems.EAGLE_SCOPE_CHIP.get())) {
                if (blessed && !ctx.displaySnapshot) {
                    // 加伤不再进攻击力 —— 这里只记录**命中前**的层数(必须在下方
                    // MarkManager.apply 之前读,否则会读到本次新施加的那 1 层),供额外加伤修饰器消费。
                    ctx.eagleScopeMarkLevel = MarkManager.getLevel(ctx.target);
                    if (ctx.event != null) MarkManager.apply(ctx.target);
                }
            }
            return ap;
        });

        // === 额外加伤:鹰眼瞄具(对带标记目标 + 标记层数 ×2 点攻击伤害) ===
        // 原「本次战斗 ap += 标记层数×2」走的是**攻击力**通道(会被暴击 ×1.5
        // 放大、并参与骰战「攻击点 − 防御点」的差值结算),现改为**额外加伤**
        // 独立结算(`astral_dice:extra_damage` 单次伤害实例,命中落地后施加)。
        // 数值口径不变:层数取**命中前**的层数(由上方瞄具攻击修饰器在 MarkManager.apply 之前写入 ctx)。
        // ⚠️ 附带结果(如实登记):该加伤自此**不进反击伤害** —— injectCounterDamage 只汇总攻击修饰器,
        //    不消费独立加伤或仅在主动骰战生效的筹码加伤。
        registerExtraDamageModifier(ctx -> {
            if (ctx.attacker.level().isClientSide()) return 0;
            if (ctx.eagleScopeMarkLevel <= 0) return 0;
            if (!hasCurio(ctx.attacker, ModItems.EAGLE_SCOPE_CHIP.get())) return 0;
            return ctx.eagleScopeMarkLevel * EagleScopeChipItem.DAMAGE_PER_MARK;
        });

        // === 内置:标靶(攻击力+1) ===
        // 手电筒-强光(每 4 星光 +1)自 2026-09-25 起改为**额外加伤**(见下方专属块)。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (hasCurio(ctx.attacker, ModItems.TARGET_CHIP.get())) {
                ap += 1;
            }
            return ap;
        });

        // === 额外加伤:手电筒-强光(每 4 层星光 +1 点) ===
        DEFENDED_CHIP_DAMAGE.add(ctx -> {
            if (!hasCurio(ctx.attacker, ModItems.FLASHLIGHT_CHIP.get())) return 0;
            return StarLightManager.get(ctx.attacker) / 4;
        });

        // === 额外加伤:手电筒-爆闪(每 2 层星光 +1 点) ===
        // ⚠️ 装备判定走 FlashlightBurstChipItem#isEquipped(含 hasDiceEquipped 总闸门,与同族
        //    FlashlightChipItem 的 isEquipped 同款)。这是本件与上方「手电筒-强光」在本注册表里的
        //    唯一差异 —— 强光先例只判 hasCurio;本件的星光加伤同样要求玩家佩戴骰子。
        DEFENDED_CHIP_DAMAGE.add(ctx -> {
            if (ctx.attacker.level().isClientSide()) return 0;
            Player __pl = playerOrNull(ctx);
            if (__pl == null) return 0;
            return com.merlinkitsune.astral_dice.item.chip.FlashlightBurstChipItem.extraDamage(__pl);
        });

        // === 内置:电流剑(每 4 点充能 +1 攻击力) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            Player __pl = playerOrNull(ctx);
            if (__pl == null) return ap;
            ap += ElectricSwordChipItem.getAttackBonus(__pl);
            return ap;
        });

        // === 内置:高级外设(充能 ≥ 4 时攻击力 +4) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            Player __pl2 = playerOrNull(ctx);
            if (__pl2 == null) return ap;
            ap += AdvancedPeripheralsChipItem.getAttackBonus(__pl2);
            return ap;
        });

        // === 内置:夹心饼干-美味(最大生命值超过 20 点的部分,每 4 点 +1 攻击力) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (ctx == null || ctx.attacker == null || skipOnClient(ctx)) return ap;
            ap += BattleChipItem.attackBonus(ctx.attacker);
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (hasCurio(p, ModItems.SANDWICH_HIGH.get())) {
                ap += com.merlinkitsune.astral_dice.item.chip.SandwichChipItem.getAttackBonus(p);
            }
            return ap;
        });

        // === 内置:扫地机立牌(jasmine)攻击力增益 ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            ItemStack sign = SignEquipCheck.findActiveSign(ctx.attacker, ModItems.JASMINE_SIGN.get());
            if (!sign.isEmpty()) {
                ap += JasmineSignItem.getAttackBonus(sign);
                if (ctx.attacker.hasEffect(ModEffects.JASMINE_SWEEP.get())) {
                    ap += SignSkillUpgrade.JASMINE_ACTIVE_ATTACK.value(sign, 0);
                }
            }
            return ap;
        });

        // === 内置:吸血鬼立牌(papara)半血被动与汲取的攻击加成 ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx) || ctx.attacker == null) return ap;
            if (ctx.attacker.getHealth() > ctx.attacker.getMaxHealth() / 2.0F) return ap;
            ItemStack sign = SignEquipCheck.findActiveSign(ctx.attacker, ModItems.PAPARA_SIGN.get());
            if (sign.isEmpty()) return ap;
            return ap + SignSkillUpgrade.PAPARA_POWER.value(sign, 3);
        });

        // === 内置:拳击手套(初级/中级/高级:骰神赐福攻击力 +1/+3/+5) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (hasCurio(ctx.attacker, ModItems.BOXING_GLOVES_LOW.get())) {
                ap += BoxingGlovesChipItem.BONUS_LOW;
            }
            if (hasCurio(ctx.attacker, ModItems.BOXING_GLOVES_MEDIUM.get())) {
                ap += BoxingGlovesChipItem.BONUS_MEDIUM;
            }
            if (hasCurio(ctx.attacker, ModItems.BOXING_GLOVES_HIGH.get())) {
                ap += BoxingGlovesChipItem.BONUS_HIGH;
            }
            return ap;
        });

        // === 额外加伤:星币锤(进入骰神赐福消耗星币,按持有总数 30% 加伤,赐福结束清除) ===
        // 在骰战攻防差之前加入，不计入攻击力快照。
        DEFENDED_CHIP_DAMAGE.add(ctx -> {
            if (!hasCurio(ctx.attacker, ModItems.STAR_COIN_HAMMER.get())) return 0;
            Player __pl3 = playerOrNull(ctx);
            if (__pl3 == null) return 0;
            return ModAttachments.getStarCoinHammerBonus(__pl3);
        });

        // === 内置:诅咒之剑(装备时受青之诅咒;每击杀 1 个不少于 20 血的敌对目标攻击力 +1,上限由配置决定) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (hasCurio(ctx.attacker, ModItems.CURSED_SWORD.get())) {
                Player __pl4 = playerOrNull(ctx);
            if (__pl4 == null) return ap;
            ap += ModAttachments.getCursedSwordBonus(__pl4);
            }
            return ap;
        });

        // === 内置:复仇之戟(拥有指定负面/诅咒效果时攻击力 +6,只触发一次不叠加) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (RevengeHalberdChipItem.isEquipped(ctx.attacker)
                    && playerOrNull(ctx) != null && RevengeHalberdChipItem.hasAttackTriggerEffect(playerOrNull(ctx))) {
                ap += RevengeHalberdChipItem.BONUS;
            }
            return ap;
        });

        // === 内置:大当家立牌(boss)被动:拥有养精蓄锐时攻击力 +2 ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx) || ctx.attacker == null) return ap;
            if (FenSignItem.isEquipped(ctx.attacker) && ModAttachments.getFenRecharge(ctx.attacker) > 0) {
                ap += 2;
            }
            return ap;
        });

        // === 内置:骇客立牌(nancy_lu)被动攻击力 ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx) || ctx.attacker == null) return ap;
            return ap + NancyLuSignItem.getAttackBonus(ctx.attacker);
        });

        // 隐匿 II / III 对带标记目标的追伤已移至 concealmentMarkDamageBonus（保留小数，覆盖近战/远程/法术等独立攻击）。

        // === 内置:上班族立牌(padman)攻击力增益 + 破防标志 ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            ItemStack sign = SignEquipCheck.findActiveSign(ctx.attacker, ModItems.PADMAN_SIGN.get());
            if (!sign.isEmpty()) {
                ap += PadmanSignItem.getAttackBonus(ctx.attacker, sign);
                if (ctx.baseDice == 6 && !ctx.appealBoost) {
                    ctx.padmanDefBypass = true;
                }
            }
            return ap;
        });

        // === 内置:绿洲女王立牌(nardis)被动「威压」—— 每装备一张**攻击牌**攻击力 +2 ===
        // 计数直接取**攻击方骰子的 enhancement**(ctx.enhancement)⇒ 与实战同源;
        // tooltip/GUI 走 getDisplayAttackRange 时传的是按卡牌栏实时构建的 enhancement,口径一致
        // (所以不需要第二条链路)。临时牌**同样计入**它只是一张普通战斗牌,只是被打了标记;
        // 被动防御力(+2/防御牌)走真实护甲折算,见 NardisSignItem#onCurioTick。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (ctx.attacker == null || skipOnClient(ctx)) return ap;
            if (!NardisSignItem.isEquipped(ctx.attacker)) return ap;
            WeaponEnhancement enh = ctx.enhancement != null
                    ? ctx.enhancement
                    : NardisSignItem.equippedEnhancement(ctx.attacker);
            return ap + NardisSignItem.BONUS_PER_CARD * NardisSignItem.countStones(enh, false);
        });

        // === 内置:肾上腺素-高效筹码(生命值为 50% 或更低时攻击力 +8;汲取期间无条件触发) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (ctx.attacker == null || skipOnClient(ctx)) return ap;
            if (!com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem.isLowHp(ctx.attacker)) return ap;
            if (AdrenalineChipItem.hasLowEquipped(ctx.attacker)) ap += AdrenalineChipItem.BONUS_LOW;
            if (AdrenalineChipItem.hasHighEquipped(ctx.attacker)) ap += AdrenalineChipItem.BONUS_HIGH;
            return ap;
        });

        // === 内置:原初核心筹码(每层"赋能"攻击力 +1;防御力经 tick 折算为真实护甲,不在骰战修饰器内) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (skipOnClient(ctx)) return ap;
            return ap + com.merlinkitsune.astral_dice.item.chip.PrimordialCoreChipItem.getAttackBonus(p);
        });

        // === 内置:磨刀石筹码(生命值为 50% 或更低时攻击力 +4;减伤在受击侧处理) ===
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (ctx.attacker == null || skipOnClient(ctx)) return ap;
            return ap + com.merlinkitsune.astral_dice.item.chip.WhetstoneChipItem.getAttackBonus(ctx.attacker);
        });

        // === 内置:教主立牌(teru)主动「降神」—— 施法者获得目标 50% 攻击力(镜像缓存) ===
        // 攻击加成真值在**目标**身上(施法瞬间快照),施法者侧只读每 tick 派生出来的镜像缓存
        // (见 item/sign/TeruSignItem#tickCasterSide):目标效果结束/死亡/登出 ⇒ 同 tick 归 0,不留残留。
        // 防御加成同源,但走真实护甲(setDefenseArmorBonus),不在攻击修饰器内。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (ctx.attacker == null || skipOnClient(ctx)) return ap;
            return ap + (CurioSlotUtil.hasDiceEquipped(ctx.attacker)
                    ? ModAttachments.getTeruAtkBonusCache(ctx.attacker) : 0);
        });

        // === 内置:蛟龙立牌(mamushi)「真龙形态」—— 觉醒 ≥ 8 层且佩戴立牌 ⇒ 攻击力 +5 ===
        // 实时谓词:判据 = isEquipped(e) && getAwakening(e) >= AWAKEN_MAX,不落地任何状态
        // (卸下立牌/觉醒归零当刻立即失效)。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (ctx.attacker == null || skipOnClient(ctx)) return ap;
            if (!com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.isDragonForm(ctx.attacker)) return ap;
            return ap + com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.DRAGON_FORM_ATTACK_BONUS;
        });

        // === 内置:蛟龙立牌(mamushi)「撕咬」—— 赐福期间按**当前觉醒层数**加攻(实时,上限 4) ===
        // 锁存口径:触发赐福时有装备撕咬(bite_bonus_active)且此刻仍在骰神赐福内 ⇒ +min(觉醒, 4);
        // 层数变化立即体现、赐福结束即失效(清锁存在 onDiceBlessingExpired / 立牌 tick 兜底)。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (ctx.attacker == null || skipOnClient(ctx)) return ap;
            if (!com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.getBiteBonusActive(ctx.attacker)) return ap;
            if (!ctx.attacker.hasEffect(ModEffects.DICE_BLESSING.get())) return ap;
            int awakening = com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.getAwakening(ctx.attacker);
            return ap + Math.min(awakening, com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.BITE_BONUS_CAP);
        });

        // === 内置:怪力侦探立牌(sherry)「推理时间」—— 每层攻击力 +1 ===
        // 层数真值在附件(死亡不清),这里以**实时谓词**读取、不落地任何状态 ⇒ 层数变化立即体现,
        // 卸下立牌(clearSignData 归零)后即刻失效。
        BUILTIN_ATTACK_MODIFIERS.add((ctx, ap) -> {
            if (skipOnClient(ctx) || ctx.attacker == null) return ap;
            if (ctx.attacker instanceof Player player) {
                return ap + com.merlinkitsune.astral_dice.item.sign.SherrySignItem.getLayers(player);
            }
            return ap + (com.merlinkitsune.astral_dice.item.sign.SherrySignItem.isEquipped(ctx.attacker)
                    ? com.merlinkitsune.astral_dice.item.sign.SherrySignItem.getLayers(ctx.attacker) : 0);
        });


        // === 内置:防御卡掷骰(收集结果写入上下文;目标无骰子时 targetEnhancement 为 null,结果 0)。
        registerDefenseModifier((ctx, dp) -> {
            int sum = 0;
            if (ctx.targetEnhancement != null) {
                // 防御牌在骰战期间持续生效,每次受击独立随机判定;耐久由防御方在每次受骰战攻击时各扣 1 点
                for (AppliedStone stone : ctx.targetEnhancement.appliedStones()) {
                    if (stone.deferred() || (ctx.counterattack && !CardRegistry.isDefense(stone.type()))) continue;
                    // 防御牌掷骰统一由 CardRegistry 提供(未知类型返回 0)
                    // 玻璃骰子:防御牌点数始终取最大值
                    sum += CardRegistry.roll(stone.type(), ctx, ctx.targetCardsMax);
                }
            }
            ctx.defenseCardSum = sum;
            return dp;
        });

        // === 内置:受击侧伤害修饰器 —— 末影骰子「雨中/水下受伤 +40%」(A3) ===
        // 判定口径**原样复用**原实现:佩戴末影骰子 + isInWaterRainOrBubble()(雨/水/气泡柱)。
        // 以"实时谓词"注册、不落地任何状态 ⇒ 脱下末影骰子或离开雨/水后该倍率立即失效。
        // 原版减免后、吸收前求值，由当前命中携带倍率供近战重算。
        registerVictimDamageModifier(com.merlinkitsune.astral_dice.item.sign.SykesSignItem::wardenDamageFactor);
        registerVictimDamageModifier((victim, source) -> {
            if (victim.level().isClientSide()) return 1.0;
            if (!(victim instanceof Player player)) return 1.0;
            if (!com.merlinkitsune.astral_dice.event.EnderDiceHandler.hasEnderDie(player)) return 1.0;
            if (!player.isInWaterRainOrBubble()) return 1.0;
            return com.merlinkitsune.astral_dice.event.EnderDiceHandler.RAIN_WATER_DAMAGE_MULTIPLIER;
        });
    }

    public record PowerRange(int min, int max) {
    }

    /** HUD 显示的攻击基值与装备攻击牌的最低加成。 */
    public static int attackPowerDisplayOf(Player player) {
        return attackPowerOf(player, true);
    }

    /**
     * 玩家的**攻击力**(与 GUI/tooltip 同源的口径):属性攻击力 + 全部已注册攻击修饰器。
     *
     * <p>唯一用途是「施法瞬间快照」(教主立牌 teru 的降神:目标攻击力 50%、狐光攻击基数),
     * 故这里取的是**显示口径的整数基值**(不含骰点与卡牌加成),与
     * {@link #getDisplayAttackRange} 的基础项**逐字同源**——两者都由
     * {@link #attackPowerBase} 计算,不存在"tooltip 一个值、结算另一个值"的漂移。
     *
     * <p><b>本口径含手持武器</b>:骰战属性攻击力已含主/副手物品的修饰器。
     * HUD 攻击力条要的是**不含武器**的版本 ⇒ 用 {@link #attackPowerDisplayOf}。
     */
    public static int attackPowerOf(LivingEntity entity) {
        if (entity == null) return 0;
        if (entity instanceof Player player) return attackPowerOf(player);
        var attribute = diceAttackAttribute(entity, entity.getAttribute(Attributes.ATTACK_DAMAGE));
        double base = com.merlinkitsune.starengine.combat.TargetBattleStats.baseAttack(entity)
                + attribute.base() + attribute.astral() + attribute.statusBonus();
        if (CurioSlotUtil.hasDiceEquipped(entity)) {
            ItemStack diceStack = equippedPowerDice(entity);
            WeaponEnhancement enhancement = powerEnhancement(diceStack);
            ItemStack misaki = SignEquipCheck.findActiveSign(entity, ModItems.MISAKI_SIGN.get());
            int misakiStacks = misaki.isEmpty() ? 0 : ModDataComponents.MISAKI_SIGN_STACKS.getOrDefault(misaki, 0);
            boolean misakiBurst = !misaki.isEmpty() && entity.hasEffect(ModEffects.MISAKI_BURST.get());
            DiceCombatContext ctx = new DiceCombatContext(
                    entity, entity, null, 0, diceStack, enhancement, false,
                    misakiBurst, enhancement.starLevel(), misakiStacks);
            ctx.displaySnapshot = entity.level().isClientSide();
            base = builtinAttackPower(ctx, base);
            for (AttackPowerModifier modifier : attackModifiers()) {
                base = modifier.apply(ctx, base);
            }
        }
        return (int) Math.max(0, Math.floor(base));
    }

    public static int defensePowerOf(LivingEntity entity) {
        return entity instanceof Player player ? defensePowerOf(player) : defensePowerBeforeRolls(entity);
    }

    public static int attackPowerOf(Player player) {
        return attackPowerOf(player, false);
    }

    private static int attackPowerOf(Player player, boolean forHud) {
        if (player == null) return 0;
        ItemStack diceStack = equippedPowerDice(player);
        WeaponEnhancement enhancement = powerEnhancement(diceStack);
        if (forHud) return getDisplayAttackRange(player, diceStack, enhancement).min();
        return (int) Math.floor(attackPowerBase(player, diceStack, enhancement, playerBaseAttackDamage(player)));
    }

    /** 攻击力面板读取手持武器和固定加成，命中后再计算掷骰、附魔与外部正向状态。 */
    static int attackPowerBeforeRolls(Player player) {
        ItemStack diceStack = equippedPowerDice(player);
        return (int) Math.floor(attackPowerBase(player, diceStack, powerEnhancement(diceStack),
                playerBaseAttackDamage(player), true));
    }

    private static ItemStack equippedPowerDice(LivingEntity holder) {
        if (CompanionEquipment.merged(holder)) return CompanionEquipment.INSTANCE.loadout(holder).dice();
        var curios = CuriosCompat.getCuriosInventory(holder);
        if (curios.isEmpty()) return ItemStack.EMPTY;
        return curios.get().findFirstCurio(com.merlinkitsune.astral_dice.item.dice.DiceCurioItem::isDiceItem)
                .map(result -> result.stack()).orElse(ItemStack.EMPTY);
    }

    private static WeaponEnhancement powerEnhancement(ItemStack diceStack) {
        return diceStack.isEmpty() ? WeaponEnhancement.EMPTY
                : ModDataComponents.WEAPON_ENHANCEMENT.getOrDefault(diceStack, WeaponEnhancement.EMPTY);
    }

    /** 当前防御力点数快照，供技能取值。 */
    public static int defensePowerOf(Player player) {
        return defensePowerOf(player, false);
    }

    /** HUD 显示的防御基值与装备防御牌的最低加成。 */
    public static int defensePowerDisplayOf(Player player) {
        return defensePowerOf(player, true);
    }

    private static int defensePowerOf(Player player, boolean forHud) {
        if (player == null) return 0;
        WeaponEnhancement enhancement = powerEnhancement(equippedPowerDice(player));
        if (forHud) return getDisplayDefenseRange(player, enhancement).min();
        return (int) Math.floor(defensePowerBase(player, enhancement) + 1.0E-6D);
    }

    /** 从调用方提供的属性起点计算攻击力。 */
    private static double attackPowerBase(Player player, ItemStack diceStack, WeaponEnhancement enhancement,
                                          double attackDamageStart) {
        return attackPowerBase(player, diceStack, enhancement, attackDamageStart,
                player.level().isClientSide());
    }

    /**
     * 同上，并由调用方显式给出**是否显示口径**（{@code displaySnapshot}）。
     * 客户端求值置 true ⇒ 修饰器里的客户端守卫放行，HUD 拿到与服务端一致的完整攻击力。
     */
    private static double attackPowerBase(Player player, ItemStack diceStack, WeaponEnhancement enhancement,
                                          double attackDamageStart, boolean displaySnapshot) {
        if (enhancement == null) enhancement = WeaponEnhancement.EMPTY;
        int misakiStar = enhancement.starLevel();
        ItemStack misaki = SignEquipCheck.findActiveSign(player, ModItems.MISAKI_SIGN.get());
        int misakiStacks = misaki.isEmpty() ? 0 : ModDataComponents.MISAKI_SIGN_STACKS.getOrDefault(misaki, 0);
        boolean misakiBurst = !misaki.isEmpty() && player.hasEffect(ModEffects.MISAKI_BURST.get());
        DiceCombatContext ctx = new DiceCombatContext(
                player, player, null, 0, diceStack, enhancement, false,
                misakiBurst, misakiStar, misakiStacks);
        ctx.displaySnapshot = displaySnapshot;
        double ap = builtinAttackPower(ctx, attackDamageStart);
        for (AttackPowerModifier modifier : attackModifiers()) {
            ap = modifier.apply(ctx, ap);
        }
        return ap;
    }

    /**
     * HUD 攻击力条使用的手持槽位：主手 + 副手。
     *
     * <p>⚠️ 副手这一项对**原版**武器是空操作：1.20.1 尚无 {@code EquipmentSlotGroup}，走
     * {@code getDefaultAttributeModifiers(EquipmentSlot)} 且**仅**对 {@code MAINHAND} 返回
     * 默认修饰器（源 {@code SwordItem.java:82-83} / {@code DiggerItem.java:67-68}：
     * {@code equipmentSlot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.…}）
     * ⇒ 挂到副手**不产生**攻击力加成（服务端属性读数也不变）。保留它是为了覆盖
     * **第三方**在副手提供 {@code ATTACK_DAMAGE} 的物品，并让口径与用户裁决逐字一致。
     */
    private static final EquipmentSlot[] HELD_WEAPON_SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    /** 上一次手持武器提供的 ATTACK_DAMAGE 修饰器 id；移出后属性尚未刷新时继续排除，避免显示回弹。 */
    private static final Map<Player, Set<UUID>> LAST_HELD_WEAPON_MODIFIERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * {@code ATTACK_DAMAGE} 的**不含手持武器（主手 + 副手）**取值：按原版
     * {@code AttributeInstance.calculateValue()} 的算法逐项重算,跳过手持物品提供的修饰器。
     *
     * <p>**不用「属性值 − 手持加成」直接相减**:原版求值是
     * {@code (base + ΣADDITION) × (1 + ΣMULTIPLY_BASE) × Π(1 + MULTIPLY_TOTAL)},
     * 乘法项会让相减失真。这里与 forge 源 {@code AttributeInstance:140-157} 同序重算。
     *
     * <p>**为什么要显式剔除**(而不是依赖"客户端本来就拿不到"):客户端对该属性天然不含武器
     * ——{@code ATTACK_DAMAGE} 未开启客户端同步({@code Attribute#syncable} 默认 {@code false},
     * 源 {@code Attributes:33} 未调 {@code setSyncable(true)}),且 {@code LivingEntity.tick()} 的
     * {@code !isClientSide} 守卫让客户端不本地重算装备修饰器(源 {@code LivingEntity:2350})。
     * 但那是**副作用**而非设计:同步策略一变、或有人按"补全客户端属性"的思路补注装备修饰器,
     * 武器就会悄悄进入显示。故此处两侧统一重算,使该口径不依赖副作用,
     * 且**服务端可复现同一数值**(便于测试台断言)。
     */
    private static double attackDamageExcludingHeldWeapon(Player player) {
        AttributeInstance instance = player.getAttributes().getInstance(Attributes.ATTACK_DAMAGE);
        if (instance == null) return 0.0;
        Set<UUID> held = heldWeaponModifierIds(player, HELD_WEAPON_SLOTS);
        Set<UUID> lastHeld = LAST_HELD_WEAPON_MODIFIERS.get(player);
        Set<UUID> excluded = new HashSet<>(held);
        if (lastHeld != null) excluded.addAll(lastHeld);
        if (!held.isEmpty()) LAST_HELD_WEAPON_MODIFIERS.put(player, Set.copyOf(held));
        return attackAttribute(player, instance, excluded, true, WeaponSnapshot.EMPTY).total();
    }

    record AttackAttribute(double astral, double base, double statusBonus,
                           MeleeCombatRules.WeaponPenalty weapon, double deducted) {
        double total() {
            return astral + base;
        }
    }

    public record WeaponSnapshot(ItemStack stack, MeleeCombatRules.WeaponPenalty penalty,
                                 Map<UUID, AttributeModifier> modifiers, double originalAttack, boolean captured) {
        // HUD 与脚本原值不回放主手。实际空手命中则必须排除回调新装备的武器。
        public static final WeaponSnapshot EMPTY = new WeaponSnapshot(ItemStack.EMPTY, MeleeCombatRules.WeaponPenalty.NONE, Map.of(), 0, false);
        private static final WeaponSnapshot UNARMED = new WeaponSnapshot(ItemStack.EMPTY, MeleeCombatRules.WeaponPenalty.NONE, Map.of(), 0, true);
    }

    public static WeaponSnapshot captureWeapon(LivingEntity attacker, boolean eligible) {
        ItemStack held = attacker.getMainHandItem();
        if (held.isEmpty()) return WeaponSnapshot.UNARMED;
        var penalty = eligible ? DiceCombatWeapons.penalty(held) : MeleeCombatRules.WeaponPenalty.NONE;
        var instance = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        var modifiers = new HashMap<UUID, AttributeModifier>();
        // Damaged or disabled equipment can still advertise modifiers that were never applied.
        if (instance != null) {
            collectAttackModifiers(held, EquipmentSlot.MAINHAND, modifier -> {
                var id = modifier.getId();
                var active = instance.getModifier(id);
                // Vanilla weapons share an ID. A hotbar swap can precede the equipment refresh.
                if (active != null) modifiers.put(id, modifier);
            });
        }
        return new WeaponSnapshot(held.copy(), penalty, Map.copyOf(modifiers),
                instance == null ? 0.0 : instance.getValue(), true);
    }

    static AttackAttribute plainAttackAttribute(LivingEntity attacker, AttributeInstance instance, WeaponSnapshot held) {
        return attackAttribute(attacker, instance, Set.of(), false, held);
    }

    static double playerBaseAttackDamage(Player player) {
        return diceAttackAttribute(player, player.getAttribute(Attributes.ATTACK_DAMAGE)).total();
    }

    static AttackAttribute diceAttackAttribute(LivingEntity attacker, AttributeInstance instance) {
        boolean eligible = DiceCombatEvents.isEquipmentCombatant(attacker) && DiceCombatEvents.isMeleeWeaponAttack(attacker);
        return diceAttackAttribute(attacker, instance, captureWeapon(attacker, eligible));
    }

    static AttackAttribute diceAttackAttribute(LivingEntity attacker, AttributeInstance instance, WeaponSnapshot held) {
        return attackAttribute(attacker, instance, Set.of(), true, held);
    }

    private static AttackAttribute attackAttribute(LivingEntity attacker, AttributeInstance instance,
                                                   Set<UUID> excluded, boolean separateStatus,
                                                   WeaponSnapshot held) {
        var weapon = held.penalty();
        double astral = statusAttackPower(attacker);
        if (instance == null) return new AttackAttribute(astral, 0.0, 0.0, weapon, 0.0);
        Set<UUID> effects = separateStatus ? positiveEffectAttackModifiers(attacker, instance) : Set.of();
        double attributeBase = instance.getBaseValue();
        var base = new AttributeAdjustment();
        var full = effects.isEmpty() ? base : new AttributeAdjustment();
        // 入站回调可能替换物品并刷新属性。排除新旧主手，随后只放回出手时记录的修饰器。
        Set<UUID> live = held.captured()
                ? heldWeaponModifierIds(attacker, EquipmentSlot.MAINHAND) : Set.of();
        for (AttributeModifier modifier : instance.getModifiers()) {
            var id = modifier.getId();
            if (excluded.contains(id) || held.modifiers().containsKey(id) || live.contains(id)) continue;
            if (isAstralFlatModifier(modifier)) {
                astral += modifier.getAmount();
                continue;
            }
            if (full != base) applyAttributeModifier(full, modifier);
            if (!effects.contains(id)) applyAttributeModifier(base, modifier);
        }
        double unarmed = base.value(attributeBase);
        double unarmedFull = full.value(attributeBase);
        for (AttributeModifier modifier : held.modifiers().values()) {
            if (weapon == MeleeCombatRules.WeaponPenalty.NONE && isAstralFlatModifier(modifier)) {
                astral += modifier.getAmount();
                continue;
            }
            applyAttributeModifier(base, modifier);
            if (full != base) applyAttributeModifier(full, modifier);
        }
        double raw = base.value(attributeBase);
        var attribute = instance.getAttribute();
        double points = attribute.sanitizeValue(weapon.apply(raw, unarmed));
        // 先按属性上下限处理两组数值，避免虚弱造成的负值被力量或重击重复补回。
        double total = full == base ? raw : full.value(attributeBase);
        double adjustedTotal = full == base ? points : attribute.sanitizeValue(weapon.apply(total, unarmedFull));
        double status = adjustedTotal - points;
        double deducted = Math.max(0.0, attribute.sanitizeValue(total) - adjustedTotal);
        return new AttackAttribute(astral, points, Double.isFinite(status) ? Math.max(0.0, status) : 0.0,
                weapon, deducted);
    }

    private static Set<UUID> positiveEffectAttackModifiers(LivingEntity attacker, AttributeInstance instance) {
        var effects = attacker.getActiveEffects();
        if (effects.isEmpty()) return Set.of();
        Set<UUID> ids = new HashSet<>();
        for (var active : effects) {
            AttributeModifier template = active.getEffect().getAttributeModifiers().get(Attributes.ATTACK_DAMAGE);
            if (template != null) addPositiveAttackModifier(instance, ids, template.getId());
        }
        return ids;
    }

    private static void addPositiveAttackModifier(AttributeInstance instance, Set<UUID> ids, UUID id) {
        AttributeModifier current = instance.getModifier(id);
        if (current != null && current.getAmount() > 0.0 && !isAstralFlatModifier(current)) ids.add(id);
    }

    private static void applyAttributeModifier(AttributeAdjustment adjustment, AttributeModifier modifier) {
        switch (modifier.getOperation()) {
            case ADDITION -> adjustment.added += modifier.getAmount();
            case MULTIPLY_BASE -> adjustment.multipliedBase += modifier.getAmount();
            case MULTIPLY_TOTAL -> adjustment.multipliedTotal *= 1.0 + modifier.getAmount();
        }
    }

    // Forge sync packets carry a UUID and the amount but omit the modifier name.
    // These are the existing fixed-power IDs, including Curios and status projections.
    private static final Set<UUID> ASTRAL_FLAT_MODIFIERS = java.util.stream.Stream.of(
            "adrenaline_def_armor3", "adrenaline_def_armor8", "al_starlight_armor", "al_starlight_attack",
            "alana_courage", "ame_link", "ame_love", "chip_moto_helmet_low_chip_armor",
            "chip_moto_helmet_medium_chip_armor", "chip_moto_helmet_high_chip_armor", "chip_moto_helmet_high_chip_toughness",
            "deepseek_buff_armor", "deepseek_buff_attack", "dice_obsidian_dice_armor", "dice_nether_star_dice_armor",
            "dice_nether_star_dice_attack", "dorothy_bond_attack", "dorothy_warmth_armor", "event_atk_red_heat_warning",
            "event_storm_atk", "event_storm_def", "fen_def_armor", "inkshadow_stack_attack", "jasmine_def_armor",
            "jill_target_armor", "jill_target_attack", "lingling_surge_attack", "nancy_lu_def_armor",
            "nardis_def_armor", "padman_def_armor", "papara_def_armor", "perfect_branch_defense", "primordial_core_def_armor",
            "revenge_halberd_def_armor", "sign_level_attack", "sign_level_defense", "souri_gold_scale",
            "sykes_abyss_attack", "teru_descent_def", "z3000_attack_bonus")
            .map(key -> UUID.nameUUIDFromBytes((AstralDiceMod.MODID + ":" + key)
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8)))
            .collect(java.util.stream.Collectors.toUnmodifiableSet());
    private static final UUID DOROTHY_SOCIALITE_ATTACK = UUID.fromString("d4b20452-7270-5185-ab1e-46ce1b3325ab");

    private static boolean isAstralFlatModifier(AttributeModifier modifier) {
        return modifier.getOperation() == AttributeModifier.Operation.ADDITION && modifier.getAmount() > 0.0
                && (ASTRAL_FLAT_MODIFIERS.contains(modifier.getId())
                || DOROTHY_SOCIALITE_ATTACK.equals(modifier.getId())
                || com.merlinkitsune.astral_dice.effect.RallyEffect.ATTACK_MODIFIER_ID.equals(modifier.getId())
                || modifier.getName().startsWith(AstralDiceMod.MODID + ":"));
    }

    /** 主手 / 副手物品提供的 {@code ATTACK_DAMAGE} 修饰器 id（与原版 detectEquipmentUpdates 同源的枚举方式）。 */
    private static Set<UUID> heldWeaponModifierIds(LivingEntity player, EquipmentSlot... slots) {
        Set<UUID> ids = new HashSet<>();
        for (EquipmentSlot slot : slots) {
            collectAttackModifiers(player.getItemBySlot(slot), slot, modifier -> ids.add(modifier.getId()));
        }
        return ids;
    }

    private static void collectAttackModifiers(ItemStack stack, EquipmentSlot slot,
                                               java.util.function.Consumer<AttributeModifier> consumer) {
        if (stack.isEmpty()) return;
        stack.getAttributeModifiers(slot).forEach((attribute, modifier) -> {
            if (attribute == Attributes.ATTACK_DAMAGE) consumer.accept(modifier);
        });
    }

    /** 显示和技能快照使用掷骰前的防御点数。 */
    private static double defensePowerBase(Player player, WeaponEnhancement enhancement) {
        if (enhancement == null) enhancement = WeaponEnhancement.EMPTY;
        DiceCombatContext ctx = new DiceCombatContext(
                player, player, null, 0, ItemStack.EMPTY, enhancement, false,
                false, 0, 0);
        double modifierDefense = 0;
        for (DefensePowerModifier modifier : defenseModifiers()) {
            modifierDefense = modifier.apply(ctx, modifierDefense);
        }
        return defensePowerBeforeRolls(player, false, modifierDefense);
    }

    // 菜单显示上下限，HUD 读取同一区间的下限。
    public static PowerRange getDisplayAttackRange(Player player, ItemStack diceStack, WeaponEnhancement enhancement) {
        if (player == null) return new PowerRange(0, 0);
        double base = attackPowerBase(player, diceStack, enhancement, attackDamageExcludingHeldWeapon(player), true);
        return displayCardRange(base, enhancement, false);
    }

    public static PowerRange getDisplayDefenseRange(Player player, WeaponEnhancement enhancement) {
        if (player == null) return new PowerRange(0, 0);
        int base = (int) Math.floor(defensePowerBase(player, enhancement) + 1.0E-6D);
        return displayCardRange(base, enhancement, true);
    }

    private static final ThreadLocal<Boolean> SNAPSHOT_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static boolean isSnapshotActive() {
        return SNAPSHOT_ACTIVE.get();
    }

    public static com.merlinkitsune.starengine.api.astral.combat.OwnerCombatSnapshot combatBonusSnapshot(Player owner) {
        if (owner == null || owner.level().isClientSide()) {
            return com.merlinkitsune.starengine.api.astral.combat.OwnerCombatSnapshot.EMPTY;
        }
        boolean prev = SNAPSHOT_ACTIVE.get();
        SNAPSHOT_ACTIVE.set(Boolean.TRUE);
        try {
            ItemStack diceStack = equippedPowerDice(owner);
            WeaponEnhancement enhancement = powerEnhancement(diceStack);
            double atkTotal = attackPowerBase(owner, diceStack, enhancement, attackDamageExcludingHeldWeapon(owner), true);
            int atkBonus = (int) Math.max(0L, Math.floor(atkTotal - owner.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)));
            int defBonus = Math.max(0, defensePowerBeforeRolls(owner) - equipmentDefenseOf(owner));
            ItemStack misaki = SignEquipCheck.findActiveSign(owner, ModItems.MISAKI_SIGN.get());
            int misakiStacks = misaki.isEmpty() ? 0 : ModDataComponents.MISAKI_SIGN_STACKS.getOrDefault(misaki, 0);
            boolean misakiBurst = !misaki.isEmpty() && owner.hasEffect(ModEffects.MISAKI_BURST.get());
            DiceCombatContext ctx = new DiceCombatContext(
                    owner, owner, null, 0, diceStack, enhancement, false,
                    misakiBurst, enhancement.starLevel(), misakiStacks);
            ctx.displaySnapshot = true;
            int extraDamage = Math.max(0, extraDamageOf(ctx) + defendedChipDamage(ctx));
            double damageMultiplier = DiceCombatEvents.externalDamageFactorSnapshot(owner, owner);
            double moveSpeedAddTotal = 0.0D;
            AttributeInstance speed = owner.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && speed.getBaseValue() > 0.0D) {
                moveSpeedAddTotal = Math.max(0.0D, (speed.getValue() / speed.getBaseValue()) - 1.0D);
            }
            return new com.merlinkitsune.starengine.api.astral.combat.OwnerCombatSnapshot(
                    atkBonus, defBonus, damageMultiplier, extraDamage, moveSpeedAddTotal);
        } finally {
            SNAPSHOT_ACTIVE.set(prev);
        }
    }

    private static PowerRange displayCardRange(double base, WeaponEnhancement enhancement, boolean defense) {
        if (enhancement == null) return new PowerRange((int) Math.floor(base), (int) Math.floor(base));
        int min = 0;
        int max = 0;
        boolean fullPower = false;
        for (AppliedStone stone : enhancement.appliedStones()) {
            if (stone.deferred() || stone.uses() <= 0) continue;
            String type = stone.type();
            CardRegistry.CardType card = CardRegistry.get(type);
            if (card == null || card.isDefense() != defense) continue;
            min += CardRegistry.minRoll(type);
            max += CardRegistry.maxRoll(type);
            fullPower |= "full_power".equals(type);
        }
        return new PowerRange((int) Math.floor(MeleeCombatRules.attackWithCards(base, min, fullPower)),
                (int) Math.floor(MeleeCombatRules.attackWithCards(base, max, fullPower)));
    }


}
