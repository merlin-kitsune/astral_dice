package com.merlinkitsune.astral_dice.damage;

import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ModDamageTypes {
    public static final ResourceKey<DamageType> DICE_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "dice_damage")
    );

    public static final ResourceKey<DamageType> COUNTER_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "counter_damage")
    );

    /** 绯红骰子与符卡-祸共用的自伤类型。绕过护甲，遵守受击无敌帧和减伤。 */
    public static final ResourceKey<DamageType> SELF_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "self_damage")
    );

    /**
     * 本模组的效果牌魔法伤害。它进入魔法增伤链，默认穿透护甲、盾牌、抗性、保护附魔和固定减伤。
     * 原版受击冷却、吸收和保命效果正常结算。
     */
    public static final ResourceKey<DamageType> CARD_SPELL = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "card_spell")
    );

    /** 筹码直接造成的魔法伤害，使用与效果牌相同的防御与受击冷却规则。 */
    public static final ResourceKey<DamageType> CHIP_SPELL = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "chip_spell")
    );

    /**
     * 固定点数技能伤害。默认穿透护甲、盾牌、抗性、保护附魔和固定减伤。
     * 原版受击冷却、吸收和保命效果正常结算。
     */
    public static final ResourceKey<DamageType> SKILL_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "skill_damage")
    );

    public static final ResourceKey<DamageType> RAILGUN_LIGHTNING = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "railgun_lightning")
    );

    /**
     * **独立加伤**:鹰眼瞄具、正向状态属性和外部额外伤害修饰器的结算通道
     * —— 它们**不进「攻击力」**(否则会污染教主立牌降神「狐光攻击基数」的攻击力快照),
     * 而是命中落地后按本类型单独造成一段伤害。登记于 {@code minecraft:bypasses_armor} 与
     * {@code minecraft:bypasses_cooldown} ⇒ 无视护甲与受击无敌帧。
     */
    public static final ResourceKey<DamageType> EXTRA_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "extra_damage")
    );

    /** 不可减免的出牌代价，跳过护甲、抗性、保护附魔、固定减伤和受击无敌帧。 */
    public static final ResourceKey<DamageType> CARD_COST = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "card_cost")
    );

    /**
     * 狂暴等机制在一次受击结算后造成的独立追加伤害。
     *
     * <p>登记于 {@code bypasses_armor} + {@code bypasses_enchantments} + {@code bypasses_resistance}
     * + {@code bypasses_cooldown} ⇒ 护甲 / 盔甲韧性 / 保护附魔 / 抗性提升**全部跳过**，且不受受击无敌帧约束。
     * 另外 {@code event/ChipDamageHandler} 把它（与 {@link #CARD_COST}、{@link #SKILL_DAMAGE}）识别为**不可削减** ⇒
     * 本模组的固定点数减伤（磨刀石 -2、怪力侦探立牌 -N）对它一律跳过；**保命**机制照常
     * （安全气囊、不死图腾、末影骰子）。
     *
     * <p><b>不</b>登记 {@code bypasses_invulnerability}：创造模式 / 重生无敌期仍然免疫，与 {@link #CARD_COST} 同口径。
     */
    public static final ResourceKey<DamageType> UNREDUCIBLE_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "unreducible_damage")
    );

    public static final ResourceKey<DamageType> MONEY_BOMB = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "money_bomb")
    );

    /** 每个受击者分别自伤。旧 MONEY_BOMB 注册项只保留给存档和外部引用。 */
    public static DamageSource moneyBomb(Level level, Entity victim) {
        return new MoneyBombSource(holder(level, SELF_DAMAGE), victim);
    }

    public static DamageSource diceDamage(Level level, Entity source) {
        return new DamageSource(holder(level, DICE_DAMAGE), source);
    }

    /** 反击保留击杀归属。伤害值包含本模组的攻防对骰结算。 */
    public static DamageSource counterDamage(Level level, Entity causing) {
        return new DamageSource(holder(level, COUNTER_DAMAGE), null, causing);
    }

    /** 自伤的制造者与归属者相同。无来源的厄运可传入 null。 */
    public static DamageSource selfDamage(Level level, Entity source) {
        return new DamageSource(holder(level, SELF_DAMAGE), source);
    }

    public static DamageSource tideCharm(Level level) {
        return new TideCharmSource(holder(level, SELF_DAMAGE));
    }

    /** 效果牌直接造成的魔法伤害，保留施法者归属。 */
    public static DamageSource cardSpell(Level level, Entity causing) {
        return new DamageSource(holder(level, CARD_SPELL), null, causing);
    }

    /** Keeps the spent card associated with its own delayed and area damage. */
    public static DamageSource cardSpell(Level level, Entity causing, ItemStack card) {
        return cardSpell(level, causing, card, null);
    }

    /** A selected primary target is a direct attack even inside a recursion guard. */
    public static DamageSource cardSpell(Level level, Entity causing, ItemStack card, Entity primary) {
        return new EffectCardSource(holder(level, CARD_SPELL), causing, card, primary);
    }

    public static boolean targetsCardVictim(DamageSource source, Entity victim) {
        return source instanceof EffectCardSource card && card.primary == victim;
    }

    public static ItemStack effectCard(DamageSource source) {
        return source instanceof EffectCardSource cardSource ? cardSource.card : ItemStack.EMPTY;
    }

    public static void dragonStrike(net.minecraft.server.level.ServerLevel level, Entity caster,
                                    net.minecraft.world.entity.LivingEntity target, float damage) {
        target.hurt(skillDamage(level, caster), damage);
    }

    public static com.merlinkitsune.astral_dice.item.sign.DragonSkill.Play dragon(DamageSource source) {
        return source instanceof EffectCardSource spell ? spell.play : null;
    }

    private static final class EffectCardSource extends DamageSource {
        private final com.merlinkitsune.astral_dice.item.sign.DragonSkill.Play play;
        private final ItemStack card;
        private final Entity primary;

        private EffectCardSource(Holder<DamageType> type, Entity causing, ItemStack card, Entity primary) {
            super(type, null, causing);
            this.primary = primary;
            this.play = com.merlinkitsune.astral_dice.item.sign.DragonSkill.capture(causing);
            this.card = card.copyWithCount(1);
        }
    }

    /** 筹码直接造成的魔法伤害，保留调用方指定的归属。 */
    public static DamageSource chipSpell(Level level, Entity causing) {
        return new DamageSource(holder(level, CHIP_SPELL), null, causing);
    }

    public static boolean isMagicDamage(DamageSource source) {
        return source != null && (source.is(CARD_SPELL) || source.is(CHIP_SPELL));
    }

    /** 技能伤害保留施放者的击杀归属，直接伤害实体为空。 */
    public static DamageSource skillDamage(Level level, Entity causing) {
        return new DamageSource(holder(level, SKILL_DAMAGE), null, causing);
    }

    public static boolean isSkillDamage(DamageSource source) {
        return source.is(SKILL_DAMAGE) || source.is(RAILGUN_LIGHTNING);
    }

    public static DamageSource railgunLightning(Level level) {
        return new DamageSource(holder(level, RAILGUN_LIGHTNING));
    }

    /** 武器额外加伤单独结算，直接伤害实体为空，保留击杀归属。 */
    public static DamageSource extraDamage(Level level, Entity causing) {
        return new DamageSource(holder(level, EXTRA_DAMAGE), null, causing);
    }


    /**
     * 卡牌代价伤害源:**直接伤害实体 = 使用者本人**（与 {@link #diceDamage} 同形，
     * 沿用「玩家自伤」的既有链路判定）。骰战对 {@code target == attacker} 已在
     * {@code DiceCombatEvents#onLivingDamagePre} 中先行 {@code return} ⇒ 不会重走骰战；
     * 赐福/降神计时器与隐匿解除两处挂点都有 {@code attacker != target} / {@code !(target instanceof Player)}
     * 前置 ⇒ 自伤不误触发。
     */
    public static DamageSource cardCost(Level level, Entity source) {
        return new DamageSource(holder(level, CARD_COST), source);
    }

    /** 狂暴反噬等独立伤害可保留击杀归属，直接伤害实体为空。 */
    public static DamageSource unreducibleDamage(Level level, Entity causing) {
        return new DamageSource(holder(level, UNREDUCIBLE_DAMAGE), null, causing);
    }

    private static Holder<DamageType> holder(Level level, ResourceKey<DamageType> key) {
        return level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(key);
    }
}
