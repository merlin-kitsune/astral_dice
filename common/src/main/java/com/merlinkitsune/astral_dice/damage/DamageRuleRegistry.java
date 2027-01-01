package com.merlinkitsune.astral_dice.damage;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.SocialGoals;

import com.merlinkitsune.astral_dice.advancement.WitherChallenge;

import com.merlinkitsune.astral_dice.advancement.CombatGoals;

import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.combat.SpellDamageRegistry;
import com.merlinkitsune.starengine.api.astral.combat.DamageCategory;
import com.merlinkitsune.starengine.api.astral.combat.SpellDamageMatcher;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;

/** Server damage rules. A reload publishes one immutable snapshot for both registries. */
public final class DamageRuleRegistry {
    public enum Category {
        DICE_MELEE, MELEE, RANGED, GUN, EXPLOSION, MAGIC, SKILL, OTHER, COUNTER, EXTERNAL_MAGIC;

        private final DamageCategory apiCategory = DamageCategory.valueOf(name());

        public DamageCategory apiCategory() {
            return apiCategory;
        }

        static Category parse(String id) {
            return valueOf(id.toUpperCase(Locale.ROOT));
        }

        boolean isMelee() {
            return this == MELEE || this == DICE_MELEE;
        }
    }

    record SourceRule(Category category, Boolean bypassArmor, Boolean bypassCooldown,
                      Boolean builtinReduction, Boolean builtinProtection) {
        static final SourceRule INHERIT = new SourceRule(null, null, null, null, null);
    }

    record Mitigation(String source, Category category, String targetType, float multiplier) {
        boolean matches(String sourceId, Category hitCategory, String targetId) {
            return (source == null || source.equals(sourceId))
                    && (category == null || category == hitCategory)
                    && (targetType == null || targetType.equals(targetId));
        }
    }

    record Snapshot(Map<String, SourceRule> sources, List<Mitigation> mitigations) {
        Snapshot {
            sources = Map.copyOf(sources);
            mitigations = List.copyOf(mitigations);
        }
    }

    /** The platform supplies the state attached to the innermost native damage call. */
    public interface HitLookup {
        Hit astralDice$currentDamageHit(DamageSource source);

        default boolean astralDice$exceedsLastHurt(float amount) {
            return false;
        }
    }

    public interface HitStorage {
        Hit astralDice$getDamageHit();

        void astralDice$setDamageHit(Hit hit);

        default boolean astralDice$wasFullyBlockedByShield() {
            Hit hit = astralDice$getDamageHit();
            return hit != null && hit.fullyBlockedByShield;
        }
    }

    /** A Mob creates one source for its native attack. Only entry into the real hit consumes it. */
    public interface NativeMobSource {
        void astralDice$prepareMobHit(LivingEntity target, Hit hit);

        Hit astralDice$mobHit(LivingEntity target, boolean consume);
    }

    public interface PlayerCriticalSource {
        boolean astralDice$withPlayerCritical(Entity target, float multiplier, boolean vanillaCritical, BooleanSupplier hurt);

        float astralDice$playerCriticalMultiplier(Entity target, float attackCharge);
    }

    public static final class Hit {
        private final Snapshot rules;
        private final String sourceId;
        private final Category category;
        private final boolean counter;
        private boolean suppressCounter;
        private final LivingEntity meleeAttacker;
        private final boolean attackerUsesEquipment;
        private final boolean defenderUsesEquipment;
        private final ItemStack attackerDie;
        private final DiceCombatModifiers.WeaponSnapshot weapon;
        private double nativeFixedAttack = Double.NaN;

        public double nativeFixedAttack() {
            return nativeFixedAttack;
        }

        public void recordNativeFixedAttack(double value) {
            nativeFixedAttack = value;
        }

        private float attackCharge = -1;
        private ItemStack mobEnchantments;

        public void recordCharge(float value) {
            attackCharge = value;
        }

        public float attackCharge() {
            return attackCharge;
        }

        public void recordMobEnchantments(ItemStack stack) {
            mobEnchantments = stack.copy();
        }

        public ItemStack mobEnchantments() {
            return mobEnchantments == null ? weapon.stack() : mobEnchantments;
        }

        public DiceCombatModifiers.WeaponSnapshot weapon() {
            return weapon;
        }
        private int attackRoll = -1;
        public CombatGoals goals;

        public CombatGoals goals() {
            if (goals == null) goals = new CombatGoals();
            return goals;
        }
        private int attackOrigin = -1;
        private Runnable pairHit;
        private java.util.UUID investigationOwner;

        public void markInvestigationHit(java.util.UUID owner) {
            investigationOwner = owner;
        }

        /** Force = 0, purchased six = 4, otherwise use the actual modified face. */
        public void markAttackOrigin(int value) { attackOrigin = value; }
        public int attackOrigin(int result) { return attackOrigin < 0 ? result : attackOrigin; }
        public boolean paidSix() { return attackOrigin == 4; }
        public void afterPairHit(Runnable effect) { pairHit = effect; }

        /** Called once after actual health loss or absorption. The order may grant a relay for the NEXT hit. */
        public void confirmHit(LivingEntity target, DamageSource source) {
            if (fullyBlockedByShield) return;
            // 接头成功只依赖本次实际生效的隐匿标记追加伤害，不要求骰战、掷骰或二次命中。
            if (investigationOwner != null && source.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                var owner = investigationOwner;
                investigationOwner = null;
                Adv.pair(player, Adv.online(player, owner), "n24");
            }
            SocialGoals.hit(source.getEntity(), target);
            WitherChallenge.hurt(target, source.getEntity(), actualHealthDamage);
            if (goals != null) goals.settle(target, meleeAttacker, isDiceBattle() && attackerUsesEquipment && !counter,
                    attackRoll, defenseRoll, actualHealthDamage);
            if (target instanceof net.minecraft.server.level.ServerPlayer
                    || !(target instanceof net.minecraft.world.entity.player.Player) && com.merlinkitsune.astral_dice.combat.DiceCombatParticipants.isParticipant(target))
                BattleChipItem.onDamaged(target, source);
            if ((meleeAttacker != null || counter || category == Category.RANGED || category == Category.GUN)
                    && source.getEntity() instanceof LivingEntity owner && !owner.level().isClientSide()) {
                com.merlinkitsune.astral_dice.item.sign.MosesSignItem.confirmAttack(owner, target);
            }
            if (counter) com.merlinkitsune.astral_dice.combat.Counterattack.confirm(source);
            if (counter || meleeAttacker == null || meleeAttacker.level().isClientSide()) return;
            if (pairHit != null) {
                Runnable effect = pairHit;
                pairHit = null;
                effect.run();
            }
            com.merlinkitsune.astral_dice.item.sign.AiSignRuntime.meleeHit(meleeAttacker, target, isDiceBattle() && attackRoll > 0);
        }

        private int defenseRoll = -1;
        private boolean checkedEvasion;
        private Runnable rollEffects;
        private Runnable shieldEffects;
        private boolean fullyBlockedByShield;
        private float preArmorDamage = Float.NaN;
        private float healthBeforeWrite;
        private float actualHealthDamage;
        private boolean measuredHealthLoss;
        private double apothicCriticalMultiplier = 1.0;
        private float firstCurseMultiplier = 1.0F;
        private Runnable spellHitEffects;
        private java.util.function.DoubleConsumer healthDamageEffects;

        private Hit(Snapshot rules, String sourceId, Category category, boolean counter,
                    LivingEntity meleeAttacker, boolean attackerUsesEquipment,
                    boolean defenderUsesEquipment, ItemStack attackerDie, DiceCombatModifiers.WeaponSnapshot weapon) {
            this.weapon = weapon;
            this.rules = rules;
            this.sourceId = sourceId;
            this.category = category;
            this.counter = counter;
            this.meleeAttacker = meleeAttacker;
            this.attackerUsesEquipment = attackerUsesEquipment;
            this.defenderUsesEquipment = defenderUsesEquipment;
            this.attackerDie = attackerDie;
        }

        public LivingEntity meleeAttacker() {
            return meleeAttacker;
        }

        public boolean isDiceBattle() {
            return meleeAttacker != null && category == Category.DICE_MELEE;
        }

        public boolean isCounter() {
            return counter;
        }

        public void suppressCounter() {
            this.suppressCounter = true;
        }

        public boolean suppressesCounter() {
            return suppressCounter;
        }

        public boolean attackerUsesEquipment() {
            return attackerUsesEquipment;
        }

        public boolean defenderUsesEquipment() {
            return defenderUsesEquipment;
        }

        public ItemStack attackerDie() {
            return attackerDie;
        }

        public boolean beginEvasionCheck() {
            if (checkedEvasion) return false;
            checkedEvasion = true;
            return true;
        }

        public void lockAttackRoll() {
            attackRoll = 0;
        }

        public boolean isAttackRollLocked() {
            return attackRoll == 0;
        }

        public void lockDefenseRoll() {
            defenseRoll = 0;
        }

        public int attackRoll(java.util.function.IntSupplier roll) {
            if (attackRoll < 0) attackRoll = roll.getAsInt();
            return attackRoll;
        }

        public int defenseRoll(java.util.function.IntSupplier roll) {
            if (defenseRoll < 0) defenseRoll = roll.getAsInt();
            return defenseRoll;
        }

        /** A sampled roll can outlive the incoming event. Commit its effects only on damage or evasion. */
        public void deferRollEffect(Runnable effect) {
            rollEffects = appendEffect(rollEffects, effect);
        }

        public void commitRollEffects() {
            Runnable effect = rollEffects;
            rollEffects = null;
            if (effect != null) effect.run();
        }

        public void markFullyBlockedByShield() {
            fullyBlockedByShield = true;
        }

        private void deferShieldEffect(Runnable effect) {
            shieldEffects = appendEffect(shieldEffects, effect);
        }

        public void finishShieldEffects(boolean dodged) {
            Runnable effect = shieldEffects;
            shieldEffects = null;
            if (!dodged && effect != null) effect.run();
        }

        private static Runnable appendEffect(Runnable previous, Runnable effect) {
            return previous == null ? effect : () -> {
                previous.run();
                effect.run();
            };
        }

        public float preArmorDamage() {
            return preArmorDamage;
        }

        public void capturePreArmorDamage(float amount) {
            preArmorDamage = amount;
        }

        public double apothicCriticalMultiplier() {
            return apothicCriticalMultiplier;
        }

        public float firstCurseMultiplier() {
            return firstCurseMultiplier;
        }

        public void actualLoss(float amount) {
            actualHealthDamage = Math.max(0.0F, amount);
            measuredHealthLoss = true;
        }
        public void captureHealthBeforeWrite(float health) {
            healthBeforeWrite = health;
        }

        public void captureHealthAfterWrite(float health) {
            actualHealthDamage = Math.max(0.0F, healthBeforeWrite - health);
            measuredHealthLoss = true;
        }

        /** Distinguishes zero after rounding from a platform supplying the POST delta directly. */
        public boolean hasHealthMeasurement() {
            return measuredHealthLoss;
        }

        public float actualHealthDamage() {
            return actualHealthDamage;
        }

        public void deferHealthDamageEffects(java.util.function.DoubleConsumer effects) {
            healthDamageEffects = effects;
        }

        public void runHealthDamageEffects(float healthDamage) {
            var effects = healthDamageEffects;
            healthDamageEffects = null;
            if (effects != null) effects.accept(healthDamage);
        }

        public void deferSpellHitEffects(Runnable effects) {
            spellHitEffects = effects;
        }

        public void runSpellHitEffects() {
            Runnable effects = spellHitEffects;
            spellHitEffects = null;
            if (effects != null) effects.run();
        }
    }

    private static final Set<String> BYPASS_FIXED_REDUCTION = Set.of(
            DefaultDamageCategories.CARD_SPELL_SOURCE, DefaultDamageCategories.CHIP_SPELL_SOURCE,
            "astral_dice:skill_damage", "astral_dice:railgun_lightning",
            "astral_dice:card_cost", "astral_dice:unreducible_damage",
            "minecraft:out_of_world");
    private static final List<SpellDamageMatcher> SPELL_MATCHERS = new CopyOnWriteArrayList<>();
    private static final ThreadLocal<Boolean> MATCHING_SPELL = new ThreadLocal<>();
    private static volatile Snapshot snapshot = new Snapshot(Map.of(), List.of());

    private DamageRuleRegistry() {
    }

    static void install(Snapshot loaded) {
        snapshot = loaded;
    }

    public static Category sourceCategory(DamageSource source) {
        return source == null ? Category.OTHER : sourceCategory(source, snapshot);
    }

    /** Delay native shield wear and reactions only while a pending dice hit awaits cooldown admission. */
    public static void runShieldEffect(LivingEntity defender, DamageSource source, Runnable action) {
        if (defender.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
            Hit hit = currentHit(source, defender);
            if (hit != null && hit.isDiceBattle()) {
                hit.deferShieldEffect(action);
                return;
            }
        }
        action.run();
    }

    public static Hit currentHit(DamageSource source, LivingEntity target) {
        return target instanceof HitLookup lookup ? lookup.astralDice$currentDamageHit(source) : null;
    }

    public static float playerCriticalMultiplier(DamageSource source, Entity target, float attackCharge) {
        return source instanceof PlayerCriticalSource critical ? critical.astralDice$playerCriticalMultiplier(target, attackCharge) : 1.0F;
    }

    /** Only native Astral secondary damage is isolated. External attacks keep their own rules. */
    public static boolean skipsApothicAttributes(DamageSource source) {
        String id = DamageRuleAccess.sourceId(source);
        return id != null && id.startsWith("astral_dice:") && !"astral_dice:dice_damage".equals(id);
    }

    /** Stores the multiplier already rolled by Apothic Attributes for this hit. */
    public static void captureApothicCritical(DamageSource source, LivingEntity target,
                                              float original, float modified) {
        if (!(original > 0.0F && modified > original) || !Float.isFinite(modified)) return;
        Hit hit = currentHit(source, target);
        if (hit != null && hit.isDiceBattle()) {
            hit.apothicCriticalMultiplier = (double) modified / original;
        }
    }

    /** Retains the exact first curse multiplier when melee replaces the native damage amount. */
    public static void captureFirstCurseMultiplier(DamageSource source, LivingEntity target,
                                                  float original, float adjusted) {
        Hit hit = currentHit(source, target);
        if (hit == null || hit.meleeAttacker == null) return;
        float multiplier = adjusted / original;
        if (multiplier > 0.0F && Float.isFinite(multiplier)) hit.firstCurseMultiplier = multiplier;
    }

    public static Category hitCategory(DamageSource source, LivingEntity target) {
        Hit hit = currentHit(source, target);
        if (hit != null) return hit.category;
        return source == null ? Category.OTHER : hitCategory(source, target, snapshot);
    }

    /** Resolve the routing decisions before the platform runs any listeners for this hit. */
    public static Hit resolveHit(DamageSource source, LivingEntity target,
                                 Predicate<LivingEntity> usesEquipment, Predicate<LivingEntity> hasWeapon,
                                 Function<LivingEntity, ItemStack> findDie) {
        Snapshot rules = snapshot;
        String id = DamageRuleAccess.sourceId(source);
        Category override = sourceRule(rules, id).category();
        Category category = classifySource(source, id, override);
        boolean counter = DefaultDamageCategories.COUNTER_SOURCE.equals(id) || override == Category.COUNTER;
        boolean settlesMelee = override != null ? override.isMelee() : category == Category.MELEE;
        if (!settlesMelee || target == null) {
            return new Hit(rules, id, category, counter, null, false, false, ItemStack.EMPTY, DiceCombatModifiers.WeaponSnapshot.EMPTY);
        }

        if (counter || target.level().isClientSide() || DiceCombatEvents.isInternalAoe()
                || DiceCombatEvents.isInCounterChain() || !(source.getDirectEntity() instanceof LivingEntity attacker)
                || source.getEntity() != attacker || attacker == target) {
            return new Hit(rules, id, Category.MELEE, counter, null, false, false, ItemStack.EMPTY, DiceCombatModifiers.WeaponSnapshot.EMPTY);
        }

        boolean attackerUsesEquipment = usesEquipment.test(attacker);
        boolean defenderUsesEquipment = usesEquipment.test(target);
        ItemStack attackerDie = ItemStack.EMPTY;
        // 入站回调可能换装。固定出手时的档位、主手属性标识和武器栈，不能用结算时的新武器。
        boolean eligible = attackerUsesEquipment && hasWeapon.test(attacker);
        var weapon = DiceCombatModifiers.captureWeapon(attacker, eligible);
        boolean diceBattle = false;
        if (override != Category.MELEE) {
            if (eligible) {
                attackerDie = findDie.apply(attacker);
                // Equipment combatants oppose each other even when their rolls are both fixed.
                diceBattle = defenderUsesEquipment || !attackerDie.isEmpty();
            } else if (!attackerUsesEquipment) {
                diceBattle = defenderUsesEquipment;
            }
        }
        return new Hit(rules, id, diceBattle ? Category.DICE_MELEE : Category.MELEE,
                false, attacker, attackerUsesEquipment, defenderUsesEquipment, attackerDie, weapon);
    }

    private static Category hitCategory(DamageSource source, LivingEntity target, Snapshot rules) {
        Category category = sourceCategory(source, rules);
        if (category.isMelee() && target != null && settlesMelee(source, rules)) {
            return DiceCombatEvents.isDiceBattleSettledDamage(source, target) ? Category.DICE_MELEE : Category.MELEE;
        }
        return category;
    }

    private static Category sourceCategory(DamageSource source, Snapshot rules) {
        String id = DamageRuleAccess.sourceId(source);
        return classifySource(source, id, sourceRule(rules, id).category());
    }

    private static Category classifySource(DamageSource source, String id, Category override) {
        if (source == null) return Category.OTHER;
        if (override != null) {
            return override == Category.MAGIC && !DefaultDamageCategories.isNativeMagic(id)
                    ? Category.EXTERNAL_MAGIC : override;
        }
        Category builtin = DefaultDamageCategories.find(id);
        if (builtin != null && builtin != Category.RANGED) return builtin;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return Category.EXPLOSION;
        if (SpellDamageRegistry.matchesFirearmFallback(source)) return Category.GUN;
        if (builtin != null) return builtin;
        if (matchesRegisteredSpell(source, source.getDirectEntity())) return Category.EXTERNAL_MAGIC;
        if (DamageRuleAccess.isTaggedMelee(source)) return Category.MELEE;
        if (SpellDamageRegistry.matchesProjectile(source.getDirectEntity())) return Category.RANGED;
        return Category.OTHER;
    }

    /** Counter damage cannot enter the active melee pipeline, even when its source is reclassified. */
    public static boolean isCounter(DamageSource source) {
        String id = DamageRuleAccess.sourceId(source);
        return DefaultDamageCategories.COUNTER_SOURCE.equals(id)
                || sourceRule(snapshot, id).category() == Category.COUNTER;
    }

    public static boolean isMelee(DamageSource source) {
        return source != null && settlesMelee(source, snapshot);
    }

    private static boolean settlesMelee(DamageSource source, Snapshot rules) {
        Category override = sourceRule(rules, DamageRuleAccess.sourceId(source)).category();
        return override != null ? override.isMelee() : sourceCategory(source, rules) == Category.MELEE;
    }

    /** Default melee sources use equipment-based eligibility. An explicit melee binding settles as plain melee. */
    public static boolean allowsDiceBattle(DamageSource source) {
        return sourceRule(snapshot, DamageRuleAccess.sourceId(source)).category() != Category.MELEE;
    }

    public static void registerSpellMatcher(SpellDamageMatcher matcher) {
        SPELL_MATCHERS.add(Objects.requireNonNull(matcher, "matcher"));
    }

    public static boolean matchesRegisteredSpell(DamageSource source, Entity direct) {
        if (SPELL_MATCHERS.isEmpty() || Boolean.TRUE.equals(MATCHING_SPELL.get())) return false;
        MATCHING_SPELL.set(true);
        try {
            for (SpellDamageMatcher matcher : SPELL_MATCHERS) {
                if (matcher.matches(source, direct)) return true;
            }
            return false;
        } finally {
            MATCHING_SPELL.remove();
        }
    }

    /** Supplies the historical default for a nested hit whose source lacks the vanilla tag. */
    public static boolean needsDefaultCooldownBypass(DamageSource source) {
        return sourceRule(snapshot, DamageRuleAccess.sourceId(source)).bypassCooldown() == null
                && !source.is(DamageTypeTags.BYPASSES_COOLDOWN);
    }

    private static final StackWalker DAMAGE_CALLERS = StackWalker.getInstance();

    // Apothic redirects vanilla's resistance calculation into a method merged into LivingEntity.
    // It separately checks this tag before adding Sundering. Answer only that direct call, so
    // self damage, counters and explosions still receive vanilla resistance when applicable.
    private static boolean checkingSundering() {
        return DAMAGE_CALLERS.walk(frames -> frames
                .dropWhile(f -> f.getClassName().equals(DamageRuleRegistry.class.getName())
                        || f.getClassName().equals(DamageSource.class.getName()))
                .findFirst().map(f -> f.getClassName().equals(LivingEntity.class.getName())
                        && f.getMethodName().endsWith("apoth_sunderingApplyEffect")).orElse(false));
    }

    /** A null return lets the original Minecraft tag answer the question. */
    public static Boolean overrideTag(DamageSource source, TagKey<DamageType> tag) {
        if (source instanceof MoneyBombSource && DamageTypeTags.NO_ANGER.equals(tag)) return Boolean.TRUE;
        if (DamageTypeTags.BYPASSES_RESISTANCE.equals(tag) && skipsApothicAttributes(source)
                && checkingSundering()) return Boolean.TRUE;
        if (!DamageTypeTags.BYPASSES_ARMOR.equals(tag) && !DamageTypeTags.BYPASSES_COOLDOWN.equals(tag)) {
            return null;
        }
        String id = DamageRuleAccess.sourceId(source);
        SourceRule rule = sourceRule(snapshot, id);
        if (DamageTypeTags.BYPASSES_ARMOR.equals(tag)) return rule.bypassArmor();
        if (rule.bypassCooldown() != null) return rule.bypassCooldown();
        if (source instanceof TideCharmSource) return Boolean.TRUE;
        return "astral_dice:dice_damage".equals(id) || DefaultDamageCategories.COUNTER_SOURCE.equals(id)
                ? Boolean.TRUE : null;
    }

    /** Resolve the native armor and magic-reduction checks against the current hit. */
    public static boolean bypassesDefense(DamageSource source, LivingEntity target, TagKey<DamageType> tag) {
        if (!source.is(tag)) return false;
        boolean armor = DamageTypeTags.BYPASSES_ARMOR.equals(tag);
        if (!armor && !DamageTypeTags.BYPASSES_EFFECTS.equals(tag)
                && !DamageTypeTags.BYPASSES_RESISTANCE.equals(tag)
                && !DamageTypeTags.BYPASSES_ENCHANTMENTS.equals(tag)) {
            return true;
        }

        Hit hit = currentHit(source, target);
        Category category = hit != null ? hit.category : hitCategory(source, target);
        if (category != Category.RANGED && category != Category.GUN) return true;

        String id = hit != null ? hit.sourceId : DamageRuleAccess.sourceId(source);
        Snapshot rules = hit != null ? hit.rules : snapshot;
        return armor && Boolean.TRUE.equals(sourceRule(rules, id).bypassArmor());
    }

    public static boolean allowsBuiltinReduction(DamageSource source) {
        String id = DamageRuleAccess.sourceId(source);
        Boolean value = sourceRule(snapshot, id).builtinReduction();
        return value == null ? id == null || !BYPASS_FIXED_REDUCTION.contains(id) : value;
    }

    public static boolean allowsBuiltinProtection(DamageSource source) {
        String id = DamageRuleAccess.sourceId(source);
        Boolean value = sourceRule(snapshot, id).builtinProtection();
        return value == null ? !"minecraft:out_of_world".equals(id) : value;
    }

    public static boolean isImmune(LivingEntity target, DamageSource source) {
        return multiplier(target, source, true) == 0.0F;
    }

    public static float reduce(LivingEntity target, DamageSource source, float damage) {
        if (damage <= 0.0F) return damage;
        if (source != null && source.getEntity() instanceof LivingEntity attacker) {
            var platform = AstralDicePlatforms.get();
            if (platform != null) damage += platform.outgoingFlatDamage(attacker, target);
            damage = com.merlinkitsune.astral_dice.item.sign.Permissions.restrict(target, attacker, damage);
        }
        return damage * multiplier(target, source, false);
    }

    /** Applies the registry rules that do not depend on a damage source or category. */
    public static float generalReduction(LivingEntity target) {
        Snapshot rules = snapshot;
        if (rules.mitigations().isEmpty() || target == null || target.level().isClientSide()) return 0.0F;
        String targetId = DamageRuleAccess.entityTypeId(target);
        return 1.0F - matchingMultiplier(rules, null, null, targetId, false);
    }

    private static float multiplier(LivingEntity target, DamageSource source, boolean immunityOnly) {
        if (target == null || source == null || target.level().isClientSide()) return 1.0F;
        Hit hit = currentHit(source, target);
        Snapshot rules = hit == null ? snapshot : hit.rules;
        if (rules.mitigations().isEmpty()) return 1.0F;
        String sourceId = hit == null ? DamageRuleAccess.sourceId(source) : hit.sourceId;
        String targetId = DamageRuleAccess.entityTypeId(target);
        Category category = hit == null ? hitCategory(source, target, rules) : hit.category;
        return matchingMultiplier(rules, sourceId, category, targetId, immunityOnly);
    }

    private static float matchingMultiplier(Snapshot rules, String sourceId, Category category,
                                            String targetId, boolean immunityOnly) {
        float multiplier = 1.0F;
        for (Mitigation rule : rules.mitigations()) {
            if (immunityOnly && rule.multiplier() != 0.0F) continue;
            if (rule.matches(sourceId, category, targetId)) {
                if (rule.multiplier() == 0.0F) return 0.0F;
                multiplier *= rule.multiplier();
            }
        }
        return multiplier;
    }

    private static SourceRule sourceRule(Snapshot rules, String id) {
        return id == null ? SourceRule.INHERIT : rules.sources().getOrDefault(id, SourceRule.INHERIT);
    }
}
