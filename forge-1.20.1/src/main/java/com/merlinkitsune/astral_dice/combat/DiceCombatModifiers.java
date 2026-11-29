package com.merlinkitsune.astral_dice.combat;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.ModEffects;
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
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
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
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.Collections;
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
 * - 效果类加成(王之力/狂暴/力量 / 抗性);
 * - 卡牌掷骰(攻击/防御);
 * - 全部立牌与筹码的战斗加成(护法 misaki/扫地机 jasmine/吸血鬼 papara/秘密侦探 bonnie/
 *   上班族 padman/调查阶段,以及美工刀/瞄具/标靶/手电筒等筹码)。
 *
 * 防御力规范(必须遵守):**仅战斗牌(防御牌)参与骰战防御修饰器**(只有防御牌数值是区间变动,
 * 由 {@link CardRegistry} 掷骰);效果牌/立牌/筹码提供的防御力一律折算为真实护甲
 * (1 防御力 = 1÷护甲系数 护甲值),经 {@link #setDefenseArmorBonus} 挂到玩家 ARMOR 属性——
 * 骰战经护甲项(护甲×0.30,取自库 CombatFormula)自动计入,原版伤害管线(骰战伤害无穿透标志)同样按真实护甲减伤。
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

    public static List<AttackPowerModifier> attackModifiers() {
        return List.copyOf(ATTACK_MODIFIERS);
    }

    /**
     * **额外加伤**唯一求值入口:命中落地后按独立伤害类型({@code astral_dice:extra_damage})单独结算的加伤合计。
     *
     * <p>与 {@link #attackModifiers()} **分离**:这些加伤不得并进「攻击力」—— 否则会污染依赖「攻击力快照」
     * 的效果(教主立牌降神的「狐光攻击基数」)⇒ 2026-09-25 用户裁决拆成独立通道,文案一律称「攻击伤害」
     * (加到玩家基础伤害的才叫「攻击力」)。
     */
    public static int extraDamageOf(DiceCombatContext ctx) {
        if (ctx == null) return 0;
        int sum = 0;
        for (ExtraDamageModifier modifier : EXTRA_DAMAGE_MODIFIERS) {
            sum += Math.max(0, modifier.extraDamage(ctx));
        }
        return sum;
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

    // A3「恰好一次」口径:本次伤害实例已登记的受击侧倍率与受害者。
    // 仅在**单次伤害事件的同步处理链**内存活(下一个伤害实例的前置消费点会整槽刷新,
    // 且读取方必须校验受害者同一),不跨 tick/跨实例持久化;服务端主线程假设与
    // aoeDepth / counterDepth 一致(见 docs/scan2/P3 的 A17)。
    private static LivingEntity instanceVictim;
    private static double instanceFactor = 1.0;

    /** 注册受击侧伤害修饰器(按注册顺序连乘) */
    public static void registerVictimDamageModifier(VictimDamageModifier modifier) {
        VICTIM_DAMAGE_MODIFIERS.add(modifier);
    }

    /** 本次伤害应应用的受击侧倍率乘积(纯函数,不落地状态) */
    private static double victimDamageFactor(LivingEntity victim, DamageSource source) {
        if (victim == null) return 1.0;
        double factor = 1.0;
        for (VictimDamageModifier modifier : VICTIM_DAMAGE_MODIFIERS) {
            factor *= modifier.multiplier(victim, source);
        }
        return factor;
    }

    /**
     * **修饰器的唯一应用点**:把受击侧修饰器应用到当前伤害值,并把本次实例的倍率登记下来
     * (供骰战路径搬运)。
     *
     * <p><b>A3 口径(恰好一次)</b>:修饰器在整个伤害实例内只被求值一次、倍率只落在**最终落地的那个值**上。
     * 骰战在 {@code LivingDamageEvent} 以 {@code setAmount} **覆盖式**写入自算的最终伤害,
     * 前置消费点乘出的那份值会被整段替换(见 {@code docs/interaction-audit-1.2.1.md} 的 A3)——
     * 若骰战路径再消费一次修饰器,同一次伤害就经过两套独立计算("丢弃"变成"重复");
     * 故骰战路径只调用 {@link #instanceVictimFactor(LivingEntity)} 搬运同一倍率。
     *
     * <p>damage ≤ 0 时仍刷新登记(只是不乘),避免骰战路径读到上一次实例的陈旧倍率。
     */
    public static double applyVictimDamageModifiers(LivingEntity victim, DamageSource source, double damage) {
        if (victim == null) return damage;
        double factor = victimDamageFactor(victim, source);
        instanceVictim = victim;
        instanceFactor = factor;
        return damage > 0 ? damage * factor : damage;
    }

    /**
     * 取**本次伤害实例**已登记的受击侧倍率(仅当受害者与登记对象相同时有效,否则返回 1.0)。
     *
     * <p>只做"搬运",不重新消费修饰器:保证同一次伤害恰好应用一次(见
     * {@link #applyVictimDamageModifiers})。
     */
    public static double instanceVictimFactor(LivingEntity victim) {
        return victim != null && victim == instanceVictim ? instanceFactor : 1.0;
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

    /**
     * **有效护甲**(防御力换算与骰战结算的唯一读法):取 ARMOR 属性的 double 终值。
     *
     * <p>不能用 {@code LivingEntity#getArmorValue()}:它是 {@code Mth.floor(ARMOR)},而本模组
     * 折算出的护甲常带小数(如「防御力 +8」= 26.6667 护甲)⇒ 先截断会让防御力少算 1 点
     * (2 + 26 x 0.30 = 9.8 ⇒ 9,而非 10;2026-10-25 实机暴露)。护甲上限已移除,不需要再钳制。
     */
    public static double effectiveArmorPoints(net.minecraft.world.entity.LivingEntity entity) {
        if (entity == null) return 0.0D;
        return Math.max(0.0D, entity.getAttributeValue(Attributes.ARMOR));
    }

    /**
     * 效果牌/立牌/筹码的防御力统一按「1 防御力 = 1 ÷ 阵营护甲系数 护甲值」折算为真实护甲值
     * (见 {@link #armorValueForDefensePoints})。
     * 通过瞬态 ARMOR 属性修饰器施加:仅当数值变化时才增删(避免每 tick 属性同步)。
     * 数值 ≤ 0 时移除修饰器(护甲属性下限 0,负防御自然失效)。
     *
     * <p><b>口径修正(2026-10-25 用户裁决)</b>:旧实现按固定「×2.0 护甲」折算 —— 那只是旧防御公式「2 + 护甲÷2」的遗留
     * (当时 2 护甲恰 = 1 防御力)。公式改为「2 + 护甲×0.30 + 0.85×韧性」后,同一折算只兑现 60% 的
     * {@code defensePoints} ⇒ 文案「防御力 +X」与实机读数不符(数值口径失真)。现按系数倒数换算:
     * 玩家 +X 防御力落 +X 防御力(≈3.33X 护甲),生物按 0.40 系数(2.5X 护甲)。
     */
    // 石中剑-精良 / 完美树枝(2026-11-14):圣剑守护攻击 +2;超强精力每层攻击 +2(最多 10 层)
    static {
        registerAttackModifier((ctx, ap) -> {
            if (ctx.attacker.level().isClientSide()) return ap;
            if (ctx.attacker.hasEffect(ModEffects.HOLY_SWORD_GUARD.get())) {
                ap += 2;
            }
            if (ctx.attacker instanceof Player player) {
                net.minecraft.world.effect.MobEffectInstance energy =
                        player.getEffect(ModEffects.SUPER_ENERGY.get());
                if (energy != null) {
                    ap += 2 * Math.min(10, energy.getAmplifier() + 1);
                }
            }
            return ap;
        });
    }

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
     * 传 {@code attackPoints <= 0} 表示移除。**瞬态**：死亡/重登即丢失（用户裁决 2026-10-10）。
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
            attr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, modifierKey, bonus, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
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
            attr.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, modifierKey, armor, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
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
     * **战斗牌专用掷骰**(2026-09-26 用户裁决):单次随机 + **点数越高命中率越低**。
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
    /** G6(2026-11-08)：玩家专属修饰器在注册生物上按「不适用」跳过。 */
    private static Player playerOrNull(DiceCombatContext ctx) {
        return ctx != null && ctx.attacker instanceof Player p ? p : null;
    }

    private static boolean hasCurio(net.minecraft.world.entity.LivingEntity player, net.minecraft.world.item.Item item) {
        if (player == null) return false;
        // 总闸门:未佩戴骰子 ⇒ 立牌/筹码的战斗数值加成一律不生效(数值仍保留在附件/物品上)
        if (!com.merlinkitsune.astral_dice.item.CurioSlotUtil.hasDiceEquipped(player)) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(item)).isPresent();
    }

    static {
        // === 内置:效果类攻击加成(王之力/狂暴/力量) ===
        registerAttackModifier((ctx, ap) -> {
            var kingPower = ctx.attacker.getEffect(ModEffects.KING_POWER.get());
            if (kingPower != null) {
                ap += 5 * (kingPower.getAmplifier() + 1);
            }
            var berserk = ctx.attacker.getEffect(ModEffects.BERSERK.get());
            if (berserk != null) {
                ap += 3 * (berserk.getAmplifier() + 1);
            }
            return ap;
        });
        registerAttackModifier((ctx, ap) -> {
            var strength = ctx.attacker.getEffect(MobEffects.DAMAGE_BOOST);
            if (strength != null) {
                ap += (strength.getAmplifier() + 1) * 2;
            }
            return ap;
        });

        // === 内置:攻击卡掷骰(仅收集结果写入上下文,不直接修改攻击力;
        //       骰点+卡牌总和作为 diceAttackBonus 统一经七咒减益后在主方法加入) ===
        registerAttackModifier((ctx, ap) -> {
            // 显示口径不掷卡：骰战里的随机点数不属于「固定攻击力」，不得进 HUD（2026-10-25 用户裁决）
            if (ctx.displaySnapshot) return ap;
            int sum = 0;
            for (AppliedStone stone : ctx.enhancement.appliedStones()) {
                // 掷骰逻辑统一由 CardRegistry 提供(含 shadow_strike/charge/full_power/meito 等特殊卡)
                // 玻璃骰子:攻击牌点数始终取最大值
                sum += CardRegistry.roll(stone.type(), ctx, ctx.attackerCardsMax);
            }
            ctx.attackCardSum = sum;
            return ap;
        });

        // === 内置:护法立牌(misaki)被动与爆发 ===
        registerAttackModifier((ctx, ap) -> {
            // 被动:层数基础伤害加成(1层+1,2层+2,3层+5)
            if (ctx.misakiStacks > 0) {
                ap += switch (ctx.misakiStacks) {
                    case 1 -> 1;
                    case 2 -> 2;
                    case 3 -> 5;
                    default -> 0;
                };
            }
            // 爆发期间伤害 +4
            if (ctx.misakiBurst) {
                    ap += 4;
            }
            return ap;
        });

        // === 美工刀 / 美工刀-锋利 ===
        // 2026-09-26 用户裁决(修订 2026-09-25 那次「整块进额外加伤」):「美工刀提供的基础攻击力
        // (+2 和 +4)被错误的划分到了伤害加成。正确情况是**基础值为攻击力加成,治愈点提供伤害加成**」
        // ⇒ 拆成两条链,门槛共用 CutterChipItem.isActive(两条链必须同进同出):
        //   ① 基础值 +2 / +4 → **攻击力修饰器**(进战斗攻击力,也进 HUD 攻击力条);
        //   ② 当前治愈层数   → **额外加伤修饰器**(独立 astral_dice:extra_damage 结算)。
        // ⚠️ 已知并接受的代价:① 进攻击力后,教主立牌「降神」的**狐光攻击基数快照**会随之变化 ——
        //   TeruSignItem 施法瞬间快照处(`DiceCombatModifiers.attackPowerOf(caster)`),而本修饰器在该
        //   口径内生效。这是 2026-09-25「三项不进攻击力以免污染降神快照」的初衷被本次需求**覆盖**
        //   后的必然结果,不是缺陷(2026-09-26 用户明确选择「进攻击力,快照含它」)。
        // ⚠️ ②「每枚各计 1 份」同样是 2026-09-26 用户裁决:两枚美工刀同时装备 ⇒ 治愈部分**叠加两次**。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (!CutterChipItem.isActive(ctx.attacker)) return ap;
            if (hasCurio(ctx.attacker, ModItems.CUTTER_CHIP.get())) ap += CutterChipItem.BASE_ATTACK;
            if (hasCurio(ctx.attacker, ModItems.CUTTER_BLADE_CHIP.get())) ap += CutterBladeChipItem.BASE_ATTACK;
            return ap;
        });
        registerExtraDamageModifier(ctx -> {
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
        // ⚠️ 2026-09-24 用户裁决:「瞄具类攻击实际上受**骰神赐福门控** —— 不按骰神赐福模式攻击目标
        //   (近战类)则不应该触发」⇒ 标记与鹰眼的加成都要求 `DICE_BLESSING` 生效;
        //   普通瞄具的固定 +2 仍**无条件**(与 tooltip 同源:「攻击力 +2。骰神赐福期间攻击时对目标施加 1 层标记」)。
        //   旧实现只判「是否佩戴」⇒ 未处于赐福期间也会施加标记/加成,与文案不符,本次补齐门控。
        // ⚠️ 2026-10-15 用户裁决:**鹰眼瞄具的加成已从本修饰器移出**(攻击力通道 → 额外加伤通道,
        //   见下方同件筹码的专属块)—— 本处只负责「施加 1 层标记」与「记录命中前的标记层数」。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            // ⚠️ 本线(forge)必须 .get():此处 ModEffects 暴露的是 RegistryObject,hasEffect 只收 MobEffect 实例;
            //    neo 两线是 DeferredHolder(实现 Holder<MobEffect>)⇒ 可直接传给 hasEffect(Holder)。勿互相照抄。
            boolean blessed = ctx.attacker.hasEffect(ModEffects.DICE_BLESSING.get());
            if (hasCurio(ctx.attacker, ModItems.SCOPE_CHIP.get())) {
                ap += 2;
                if (blessed && ctx.event != null) MarkManager.apply(ctx.target);
            }
            if (hasCurio(ctx.attacker, ModItems.EAGLE_SCOPE_CHIP.get())) {
                if (blessed) {
                    // 2026-10-15:加伤不再进攻击力 —— 这里只记录**命中前**的层数(必须在下方
                    // MarkManager.apply 之前读,否则会读到本次新施加的那 1 层),供额外加伤修饰器消费。
                    ctx.eagleScopeMarkLevel = MarkManager.getLevel(ctx.target);
                    if (ctx.event != null) MarkManager.apply(ctx.target);
                }
            }
            return ap;
        });

        // === 额外加伤:鹰眼瞄具(对带标记目标 + 标记层数 ×2 点攻击伤害) ===
        // 2026-10-15 用户裁决:原「本次战斗 ap += 标记层数×2」走的是**攻击力**通道(会被暴击 ×1.5
        // 放大、并参与骰战「攻击点 − 防御点」的差值结算),现改为与手电筒-爆闪同款的**额外加伤**
        // 独立结算(`astral_dice:extra_damage` 单次伤害实例,命中落地后施加)。
        // 数值口径不变:层数取**命中前**的层数(由上方瞄具攻击修饰器在 MarkManager.apply 之前写入 ctx)。
        // ⚠️ 附带结果(如实登记):该加伤自此**不进反击伤害** —— injectCounterDamage 只汇总攻击修饰器,
        //    不消费额外加伤(与手电筒-爆闪/强光/美工刀等既有额外加伤一致)。
        registerExtraDamageModifier(ctx -> {
            if (ctx.attacker.level().isClientSide()) return 0;
            if (ctx.eagleScopeMarkLevel <= 0) return 0;
            if (!hasCurio(ctx.attacker, ModItems.EAGLE_SCOPE_CHIP.get())) return 0;
            return ctx.eagleScopeMarkLevel * EagleScopeChipItem.DAMAGE_PER_MARK;
        });

        // === 内置:标靶(攻击力+1) ===
        // 手电筒-强光(每 4 星光 +1)自 2026-09-25 起改为**额外加伤**(见下方专属块)。
        registerAttackModifier((ctx, ap) -> {
            if (hasCurio(ctx.attacker, ModItems.TARGET_CHIP.get())) {
                ap += 1;
            }
            return ap;
        });

        // === 额外加伤:手电筒-强光(每 4 层星光 +1 点) ===
        registerExtraDamageModifier(ctx -> {
            if (!hasCurio(ctx.attacker, ModItems.FLASHLIGHT_CHIP.get())) return 0;
            return StarLightManager.get(ctx.attacker) / 4;
        });

        // === 额外加伤:手电筒-爆闪(每 2 层星光 +1 点) ===
        // ⚠️ 装备判定走 FlashlightBurstChipItem#isEquipped(含 hasDiceEquipped 总闸门,与同族
        //    FlashlightChipItem 的 isEquipped 同款)。这是本件与上方「手电筒-强光」在本注册表里的
        //    唯一差异 —— 强光先例只判 hasCurio;本件的星光加伤同样要求玩家佩戴骰子。
        registerExtraDamageModifier(ctx -> {
            if (ctx.attacker.level().isClientSide()) return 0;
            Player __pl = playerOrNull(ctx);
            if (__pl == null) return 0;
            return com.merlinkitsune.astral_dice.item.chip.FlashlightBurstChipItem.extraDamage(__pl);
        });

        // === 内置:电流剑(每 4 点充能 +1 攻击力) ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            Player __pl = playerOrNull(ctx);
            if (__pl == null) return ap;
            ap += ElectricSwordChipItem.getAttackBonus(__pl);
            return ap;
        });

        // === 内置:高级外设(充能 ≥ 4 时攻击力 +4) ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            Player __pl2 = playerOrNull(ctx);
            if (__pl2 == null) return ap;
            ap += AdvancedPeripheralsChipItem.getAttackBonus(__pl2);
            return ap;
        });

        // === 内置:夹心饼干-美味(最大生命值超过 20 点的部分,每 4 点 +1 攻击力) ===
        registerAttackModifier((ctx, ap) -> {
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (skipOnClient(ctx)) return ap;
            if (hasCurio(p, ModItems.SANDWICH_HIGH.get())) {
                ap += com.merlinkitsune.astral_dice.item.chip.SandwichChipItem.getAttackBonus(p);
            }
            return ap;
        });

        // === 内置:扫地机立牌(jasmine)攻击力增益 ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            var curios = CuriosCompat.getCuriosInventory(ctx.attacker);
            if (curios.isPresent()) {
                var r = curios.get().findFirstCurio(s -> s.is(ModItems.JASMINE_SIGN.get()));
                if (r.isPresent()) {
                    ap += JasmineSignItem.getAttackBonus(r.get().stack());
                }
            }
            return ap;
        });

        // === 内置:吸血鬼立牌(papara)被动(半血或"汲取"期间攻击力+3) ===
        registerAttackModifier((ctx, ap) -> {
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (skipOnClient(ctx)) return ap;
            boolean active = p.getHealth() <= p.getMaxHealth() / 2.0f || p.hasEffect(ModEffects.PAPARA_BITE.get());
            if (active && hasCurio(p, ModItems.PAPARA_SIGN.get())) {
                ap += 3;
            }
            return ap;
        });

        // === 内置:拳击手套(初级/中级/高级:骰神赐福攻击力 +1/+3/+5) ===
        registerAttackModifier((ctx, ap) -> {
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
        // 2026-09-25 用户裁决:由「攻击力修饰器」改为**额外加伤修饰器**(独立伤害类型)。
        registerExtraDamageModifier(ctx -> {
            if (!hasCurio(ctx.attacker, ModItems.STAR_COIN_HAMMER.get())) return 0;
            Player __pl3 = playerOrNull(ctx);
            if (__pl3 == null) return 0;
            return ModAttachments.getStarCoinHammerBonus(__pl3);
        });

        // === 内置:诅咒之剑(装备时受青之诅咒;每击杀 1 个不少于 20 血的敌对目标攻击力 +1,上限由配置决定) ===
        registerAttackModifier((ctx, ap) -> {
            if (hasCurio(ctx.attacker, ModItems.CURSED_SWORD.get())) {
                Player __pl4 = playerOrNull(ctx);
            if (__pl4 == null) return ap;
            ap += ModAttachments.getCursedSwordBonus(__pl4);
            }
            return ap;
        });

        // === 内置:复仇之戟(拥有指定负面/诅咒效果时攻击力 +6,只触发一次不叠加) ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (RevengeHalberdChipItem.isEquipped(ctx.attacker)
                    && playerOrNull(ctx) != null && RevengeHalberdChipItem.hasAttackTriggerEffect(playerOrNull(ctx))) {
                ap += RevengeHalberdChipItem.BONUS;
            }
            return ap;
        });

        // === 内置:大当家立牌(boss)被动:拥有养精蓄锐时攻击力 +2 ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (playerOrNull(ctx) != null && FenSignItem.isEquipped(playerOrNull(ctx))
                    && (ctx.attacker instanceof Player __pa ? ModAttachments.getFenRecharge(__pa) : 0) > 0) {
                ap += 2;
            }
            return ap;
        });

        // === 内置:大当家立牌(fen)主动"战斗爽":攻击力 +3(持续 1:00) ===
        registerAttackModifier((ctx, ap) -> {
            if (ctx.attacker.hasEffect(ModEffects.FEN_FRENZY.get())) {
                ap += 3;
            }
            return ap;
        });

        // === 内置:风水师立牌(zhao)主动「白泽赐福」—— 溢出治疗等量转化的攻击力(2026-09-26) ===
        // 加成本身是玩家附件(唯一写入方 = ZhaoSignItem#onLivingHeal,唯一回收动作 = clearZhaoOverflowBonus,
        // 在"赐福结束 / 被移除 / 死亡 / 重登"四处幂等调用),
        // 故效果不存在时附件必为 0(回收彻底、与本表其它来源互不影响)。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            Player __pl5 = playerOrNull(ctx);
            if (__pl5 == null) return ap;
            ap += ModAttachments.getZhaoOverflowBonus(__pl5);
            return ap;
        });

        // === 内置:骇客立牌(nancy_lu)被动攻击/主动远程侵入攻击力 ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            ap += ctx.attacker instanceof Player __pb ? NancyLuSignItem.getAttackBonus(__pb) : 0;
            ap += ctx.attacker instanceof Player __pc ? NancyLuSignItem.getActiveAttackBonus(__pc) : 0;
            return ap;
        });

        // === 内置:秘密侦探立牌(bonnie)被动(攻击带"标记"目标攻击力+3) ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (MarkManager.getLevel(ctx.target) > 0 && hasCurio(ctx.attacker, ModItems.BONNIE_SIGN.get())) {
                ap += 3;
            }
            return ap;
        });
        // === 内置:枪匠立牌(moses)弱点识破攻击力(每层 +1) ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (ctx.attacker instanceof Player __pd && MosesSignItem.isEquipped(__pd)) {
                ap += ctx.attacker instanceof Player __pe ? WeaknessRevealEffect.getStacks(__pe) : 0;
            }
            return ap;
        });


        // === 内置:调查阶段增益(阶段 II 及以上对非 boss 敌对目标/真相揭露对 boss) ===
        registerAttackModifier((ctx, ap) -> {
            var investigation = ctx.attacker.getEffect(ModEffects.INVESTIGATION_BONUS.get());
            if (investigation == null) return ap;
            int stage = investigation.getAmplifier(); // 1=I,2=II,3=III,4=真相揭露(I 无攻击加成)
            int markLevel = MarkManager.getLevel(ctx.target);
            boolean isBoss = BossEntityUtil.isBossEntity(ctx.target);
            // 2026-09-24 口径统一:改用**法伤链同一闸门** isBlessingTarget(比 HostileTargets 更宽:
            // 含非同队玩家 / Boss / 会反击的中立怪)⇒ 与骰神赐福、贯穿之铳、忍术飞镖一致
            boolean isHostile = com.merlinkitsune.astral_dice.combat.DiceCombatEvents
                    .isBlessingTarget(ctx.target, ctx.attacker);
            if (!isBoss && isHostile) {
                if (stage >= 3) {
                    ap += 2 + markLevel;
                } else if (stage == 2) {
                    ap += 2;
                }
            } else if (isBoss && stage == 4) {
                ap += 2 + markLevel * 2;
            }
            return ap;
        });

        // === 额外加伤:秘密侦探「调查阶段」—— 隐匿被攻击解除后追加「目标标记层数」伤害(2026-09-28 用户裁决) ===
        // 条件:调查阶段增益仍在 且 隐匿**已解除**(判据见 ConcealmentEffect#revealedMarkDamage);
        // 走独立伤害类型(不进骰战攻击力),与上方调查阶段的攻击力加成**互不替代**(两者可同时生效)。
        // ⚠️ 闸门沿用 isBlessingTarget:只有"骰战适用目标"才追加(与上方同源)。
        registerExtraDamageModifier(ctx -> {
            if (ctx.attacker.level().isClientSide()) return 0;
            if (!com.merlinkitsune.astral_dice.combat.DiceCombatEvents
                    .isBlessingTarget(ctx.target, ctx.attacker)) return 0;
            if (!(ctx.attacker instanceof Player __pq)) return 0;
            return com.merlinkitsune.astral_dice.effect.ConcealmentEffect
                    .revealedMarkDamage(__pq, ctx.target);
        });

        // === 内置:上班族立牌(padman)攻击力增益 + 破防标志 ===
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            var curios = CuriosCompat.getCuriosInventory(ctx.attacker);
            if (curios.isPresent()) {
                var r = curios.get().findFirstCurio(s -> s.is(ModItems.PADMAN_SIGN.get()));
                if (r.isPresent()) {
                    ItemStack stack = r.get().stack();
                    ap += PadmanSignItem.getAttackBonus(stack);
                    if (ctx.baseDice == 6) {
                        ctx.padmanDefBypass = true;
                    }
                }
            }
            return ap;
        });

        // === 内置:绿洲女王立牌(nardis)被动「威压」—— 每装备一张**攻击牌**攻击力 +2 ===
        // 计数直接取**攻击方骰子的 enhancement**(ctx.enhancement)⇒ 与实战同源;
        // tooltip/GUI 走 getDisplayAttackRange 时传的是按卡牌栏实时构建的 enhancement,口径一致
        // (所以不需要第二条链路)。临时牌**同样计入**它只是一张普通战斗牌,只是被打了标记;
        // 被动防御力(+2/防御牌)走真实护甲折算,见 NardisSignItem#onCurioTick。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (!(ctx.attacker instanceof Player __pf) || !NardisSignItem.isEquipped(__pf)) return ap;
            WeaponEnhancement enh = ctx.enhancement != null
                    ? ctx.enhancement
                    : NardisSignItem.equippedEnhancement(__pf);
            return ap + NardisSignItem.BONUS_PER_CARD * NardisSignItem.countStones(enh, false);
        });

        // === 内置:肾上腺素-高效筹码(生命值为 50% 或更低时攻击力 +8;汲取期间无条件触发) ===
        registerAttackModifier((ctx, ap) -> {
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (skipOnClient(ctx)) return ap;
            if (!com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem.isLowHp(p)) return ap;
            if (hasCurio(p, ModItems.ADRENALINE_LOW.get())) ap += AdrenalineChipItem.BONUS_LOW;
            if (hasCurio(p, ModItems.ADRENALINE_HIGH.get())) ap += AdrenalineChipItem.BONUS_HIGH;
            return ap;
        });

        // === 内置:原初核心筹码(每层"赋能"攻击力 +1;防御力经 tick 折算为真实护甲,不在骰战修饰器内) ===
        registerAttackModifier((ctx, ap) -> {
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (skipOnClient(ctx)) return ap;
            return ap + com.merlinkitsune.astral_dice.item.chip.PrimordialCoreChipItem.getAttackBonus(p);
        });

        // === 内置:电磁炮筹码(充能不少于 6 层时攻击力 +5) ===
        registerAttackModifier((ctx, ap) -> {
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (skipOnClient(ctx)) return ap;
            return ap + com.merlinkitsune.astral_dice.item.chip.RailgunChipItem.getAttackBonus(p);
        });

        // === 内置:磨刀石筹码(生命值为 50% 或更低时攻击力 +4;减伤在受击侧处理) ===
        registerAttackModifier((ctx, ap) -> {
            Player p = playerOrNull(ctx);
            if (p == null) return ap;
            if (skipOnClient(ctx)) return ap;
            return ap + com.merlinkitsune.astral_dice.item.chip.WhetstoneChipItem.getAttackBonus(p);
        });

        // === 内置:教主立牌(teru)主动「降神」—— 施法者获得目标 50% 攻击力(镜像缓存) ===
        // 攻击加成真值在**目标**身上(施法瞬间快照),施法者侧只读每 tick 派生出来的镜像缓存
        // (见 item/sign/TeruSignItem#tickCasterSide):目标效果结束/死亡/登出 ⇒ 同 tick 归 0,不留残留。
        // 防御加成同源,但走真实护甲(setDefenseArmorBonus),不在攻击修饰器内。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            return ap + (ctx.attacker instanceof Player __pg ? ModAttachments.getTeruAtkBonusCache(__pg) : 0);
        });

        // === 额外加伤:教主立牌(teru)「狐光」—— 降神目标攻击敌对目标触发「追击」(2026-09-28 用户裁决) ===
        // 追击伤害 = 狐光攻击基数(施法者快照攻击力 = 施加时的基础攻击力 + 从目标获得的 50%,施法瞬间快照)
        //           + 当前「狐光」层数;⚠️ **不进骰战攻击力**,按独立伤害类型单独结算(不受目标防御力抵扣、
        //           不参与全力攻击等倍率)—— 与美工刀"治愈点"同一条链。
        // 「新目标」判定与消耗/登记全部收敛在 TeruSignItem#descendChaseDamage
        // (层数已为 0 ⇒ 不消耗、本击不追加;施法者离线 ⇒ 不加成、不消耗)。
        registerExtraDamageModifier(ctx -> {
            if (ctx.attacker.level().isClientSide()) return 0;
            if (!(ctx.attacker instanceof Player __pr)) return 0;
            return com.merlinkitsune.astral_dice.item.sign.TeruSignItem
                    .descendChaseDamage(__pr, ctx.target);
        });

        // === 内置:蛟龙立牌(mamushi)「真龙形态」—— 觉醒 ≥ 8 层且佩戴立牌 ⇒ 攻击力 +5 ===
        // 实时谓词:判据 = isEquipped(p) && getAwakening(p) >= AWAKEN_MAX,不落地任何状态
        // (卸下立牌/觉醒归零当刻立即失效)。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (!(ctx.attacker instanceof Player __p1)
                    || !com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.isDragonForm(__p1)) return ap;
            return ap + com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.DRAGON_FORM_ATTACK_BONUS;
        });

        // === 内置:蛟龙立牌(mamushi)「撕咬」—— 赐福期间按**当前觉醒层数**加攻(实时,上限 4) ===
        // 锁存口径:触发赐福时有装备撕咬(bite_bonus_active)且此刻仍在骰神赐福内 ⇒ +min(觉醒, 4);
        // 层数变化立即体现、赐福结束即失效(清锁存在 onDiceBlessingExpired / 立牌 tick 兜底)。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (!(ctx.attacker instanceof Player __p2)
                    || !com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.getBiteBonusActive(__p2)) return ap;
            if (!ctx.attacker.hasEffect(ModEffects.DICE_BLESSING.get())) return ap;
            int awakening = com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.getAwakening(__p2);
            return ap + Math.min(awakening, com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.BITE_BONUS_CAP);
        });

        // === 内置:怪力侦探立牌(sherry)「推理时间」—— 每层攻击力 +1 ===
        // 层数真值在附件(死亡不清),这里以**实时谓词**读取、不落地任何状态 ⇒ 层数变化立即体现,
        // 卸下立牌(clearSignData 归零)后即刻失效。与「弱点识破」同款写法。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            return ap + (ctx.attacker instanceof Player __pk ? com.merlinkitsune.astral_dice.item.sign.SherrySignItem.getLayers(__pk) : 0);
        });

        // === 内置:地雷女立牌(ame)被动「无法承受的爱」—— 每层「爱」攻击力 +1(2026-10-16) ===
        // 层数真值在附件(跨死亡保留),这里以**实时谓词**读取、不落地任何状态 ⇒ 层数变化立即体现,
        // 卸下立牌(clearSignData 归零)后即刻失效。与「推理时间」同款写法。
        // ⚠️ 防御力(-1/层,最低 0)与「爱 > 4 时最大生命 +(爱 - 4)」都是**瞬态属性修饰器**,
        //    由 AmeSignItem#onCurioTick 节流重挂,不在骰战修饰器内(照 setDefenseArmorBonus 的既有规范)。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            // 2026-10-16 收口:每层「爱」的攻击加成**只在佩戴地雷女立牌时生效** ⇒
            // 先过纯槽位闸门(层数跨死亡保留,未重新佩戴的玩家不得吃加成)。
            if (!(ctx.attacker instanceof Player __pm) || !com.merlinkitsune.astral_dice.item.sign.AmeSignItem.wearsSign(__pm)) return ap;
            return ap + (ctx.attacker instanceof Player __pn ? com.merlinkitsune.astral_dice.item.sign.AmeSignItem.getLove(__pn) : 0);
        });

        // === 内置:金鲤立牌(souri)「酒意」—— 葫芦饮 +3 / 仙酿 +4 / 化龙后每层金鳞 +1(2026-11-09) ===
        // 三条都与 neoforge-1.21.1 蓝本同一口径,且全部以**实时谓词**读取:
        // 饮品效果本身就是"一次只能拾取一个"的独占态(见 GourdDrinkEffect javadoc) ⇒ 两条 if 互斥;
        // 金鳞层数在化龙后仍然保留(层数不变),故攻加成为 dragon 态下 getGoldScales × ATTACK_PER_SCALE。
        // ⚠️ 金鳞的**防御力**(每层 +1)不在这里,走 setDefenseArmorBonus 的既有规范(见 SouriSignManager#refreshDefense)。
        registerAttackModifier((ctx, ap) -> {
            if (skipOnClient(ctx)) return ap;
            if (!(ctx.attacker instanceof Player __sp)) return ap;
            if (__sp.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.GOURD_DRINK.get())) {
                ap += com.merlinkitsune.astral_dice.effect.GourdDrinkEffect.ATTACK_BONUS;
            }
            if (__sp.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.IMMORTAL_BREW.get())) {
                ap += com.merlinkitsune.astral_dice.effect.ImmortalBrewEffect.ATTACK_BONUS;
            }
            if (__sp.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.SOURI_DRAGON.get())) {
                ap += com.merlinkitsune.astral_dice.item.sign.SouriSignManager.getGoldScales(__sp)
                        * com.merlinkitsune.astral_dice.item.sign.SouriSignManager.ATTACK_PER_SCALE;
            }
            return ap;
        });

        // === 内置:防御卡掷骰(收集结果写入上下文;目标无骰子时 targetEnhancement 为 null,结果 0)。
        // 防御力规范:骰战防御修饰器仅保留战斗防御牌(区间变动);效果牌/立牌/筹码的防御力
        // 统一折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值),由各自 tick 经 setDefenseArmorBonus 挂到 ARMOR 属性,
        // 骰战经护甲项自动计入(见 DiceCombatEvents 防御结算) ===
        registerDefenseModifier((ctx, dp) -> {
            int sum = 0;
            if (ctx.targetEnhancement != null) {
                // 防御牌在骰战期间持续生效,每次受击独立随机判定;耐久由防御方在每次受骰战攻击时各扣 1 点
                for (AppliedStone stone : ctx.targetEnhancement.appliedStones()) {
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
        // 唯一应用点是 applyVictimDamageModifiers(EnderDiceHandler@HIGH 调用):覆盖环境/怪物/弹射物/
        // 非赐福攻击等全部来源;骰战路径只搬运 instanceVictimFactor,不再二次消费(见 applyVictimDamageModifiers 注释)。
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
     * <p><b>本口径含手持武器</b>:属性起点是 {@code ATTACK_DAMAGE} 原值,已含主/副手物品的修饰器。
     * HUD 攻击力条要的是**不含武器**的版本 ⇒ 用 {@link #attackPowerDisplayOf}。
     */
    public static int attackPowerOf(Player player) {
        return attackPowerOf(player, false);
    }

    private static int attackPowerOf(Player player, boolean forHud) {
        if (player == null) return 0;
        WeaponEnhancement enhancement = WeaponEnhancement.EMPTY;
        ItemStack diceStack = ItemStack.EMPTY;
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isPresent()) {
            var r = curios.get().findFirstCurio(com.merlinkitsune.astral_dice.item.dice.DiceCurioItem::isDiceItem);
            if (r.isPresent()) {
                diceStack = r.get().stack();
                enhancement = ModDataComponents.WEAPON_ENHANCEMENT.getOrDefault(diceStack, WeaponEnhancement.EMPTY);
            }
        }
        // 显示口径（HUD 攻击力条）剔除手持武器；战斗口径保留属性原值（含武器 + 附魔加伤）
        // ⚠️ 含武器口径才含附魔：附魔加伤来自武器本身 ⇒ HUD 的「不含手持武器」口径自然也不含它。
        double start = forHud
                ? attackDamageExcludingHeldWeapon(player)
                : enchantedAttackDamage(player);
        int base = (int) Math.floor(attackPowerBase(player, diceStack, enhancement, start));
        return base + (forHud ? minimumCardPower(player, enhancement, false) : 0);
    }

    /**
     * 玩家的**防御力**(与 GUI/tooltip 同源的口径):{@code 2 + 有效护甲×0.30 + 0.85×盔甲韧性}。
     *
     * <p>效果牌/立牌/筹码的防御力都已折算为**真实护甲**(1 防御 = 1/护甲系数 护甲值,见
     * {@link #setDefenseArmorBonus}),故 {@link #effectiveArmorPoints} 已包含它们 ⇒ 本方法自动反映
     * 「当前实际防御力」。与 {@link #getDisplayDefenseRange} 的基础项逐字同源。
     */
    public static int defensePowerOf(Player player) {
        return defensePowerOf(player, false);
    }

    /** HUD 显示的防御基值与装备防御牌的最低加成。 */
    public static int defensePowerDisplayOf(Player player) {
        return defensePowerOf(player, true);
    }

    private static int defensePowerOf(Player player, boolean forHud) {
        if (player == null) return 0;
        WeaponEnhancement enhancement = WeaponEnhancement.EMPTY;
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isPresent()) {
            var r = curios.get().findFirstCurio(com.merlinkitsune.astral_dice.item.dice.DiceCurioItem::isDiceItem);
            if (r.isPresent()) {
                enhancement = ModDataComponents.WEAPON_ENHANCEMENT.getOrDefault(r.get().stack(), WeaponEnhancement.EMPTY);
            }
        }
        // +1e-6 防浮点尘埃:系数倒数换算(如 3/0.30 = 9.999999999999998)会让 floor 少算 1 点。
        return (int) Math.floor(defensePowerBase(player, enhancement) + 1.0E-6D)
                + (forHud ? minimumCardPower(player, enhancement, true) : 0);
    }

    private static int minimumCardPower(Player player, WeaponEnhancement enhancement, boolean defense) {
        boolean misakiBurst = !defense && player.hasEffect(ModEffects.MISAKI_BURST.get()) && MisakiSignItem.hasMisakiEquipped(player);
        int total = 0;
        for (AppliedStone stone : enhancement.appliedStones()) {
            String type = stone.type();
            if (stone.uses() <= 0 || !CardRegistry.exists(type) || CardRegistry.isDefense(type) != defense) continue;
            total += "meito".equals(type) ? CardRegistry.meitoMinRoll(misakiBurst, enhancement.starLevel())
                    : CardRegistry.minRoll(type);
        }
        return total;
    }

    /**
     * 攻击力基础值(属性 + 攻击修饰器链，**不含附魔加伤**)。
     *
     * <p>用于 {@link #getDisplayAttackRange}（tooltip 区间）。该方法实际在服务端求值（菜单 broadcastChanges），
     * 而附魔加伤在客户端取不到（见 {@link #enchantedAttackDamage}）⇒ 此处刻意不含附魔，
     * 与**原版客户端 tooltip 同样不显示武器附魔加伤**的行为一致。战斗/降神口径（含附魔）见 {@link #attackPowerOf}。
     */
    private static double attackPowerBase(Player player, ItemStack diceStack, WeaponEnhancement enhancement) {
        return attackPowerBase(player, diceStack, enhancement, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    /**
     * 属性攻击力经**附魔加伤**之后的取值（2026-09-26 裁决④：附魔项加入显示口径）。
     *
     * <p>与结算侧 {@code DiceCombatEvents#enchantDamageBonus} 同源（1.20.1 走
     * {@code EnchantmentHelper.getDamageBonus(主手, 目标 MobType)}，是**绝对量**加法）。
     * 上下文按既有显示口径近似：目标取玩家自身（{@code getMobType()} = {@code UNDEFINED}）。
     *
     * <p>⚠️ <b>客户端环境无法算出附魔项</b>：本侧虽不强制 {@code ServerLevel}，但为与 NeoForge 两线
     * 保持**同一语义边界**（tooltip 在客户端不含附魔、降神快照在服务端含附魔），此处统一以
     * {@code ServerLevel} 作门禁 ⇒ 客户端返回原值。这与原版客户端 tooltip 行为一致。
     */
    static double enchantedAttackDamage(Player player) {
        double base = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel)) {
            return base;
        }
        return base + net.minecraft.world.item.enchantment.EnchantmentHelper
                .getDamageBonus(player.getMainHandItem(), player.getMobType());
    }

    /**
     * 同 {@link #attackPowerBase(Player, ItemStack, WeaponEnhancement)},但**起点**(属性攻击力)由调用方给定。
     * 唯一用途是让 HUD 显示口径传入「已剔除手持武器」的起点(见 {@link #attackDamageExcludingHeldWeapon})。
     */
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
        int misakiStacks = 0;
        boolean misakiBurst = player.hasEffect(ModEffects.MISAKI_BURST.get());
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isPresent()) {
            var r = curios.get().findFirstCurio(s -> s.is(ModItems.MISAKI_SIGN.get()));
            if (r.isPresent()) {
                misakiStacks = ModDataComponents.MISAKI_SIGN_STACKS.getOrDefault(r.get().stack(), 0);
            }
        }
        DiceCombatContext ctx = new DiceCombatContext(
                player, player, null, 0, diceStack, enhancement, false,
                misakiBurst, misakiStar, misakiStacks);
        ctx.displaySnapshot = displaySnapshot;
        double ap = attackDamageStart;
        for (AttackPowerModifier modifier : attackModifiers()) {
            ap = modifier.apply(ctx, ap);
        }
        return ap;
    }

    /**
     * HUD 攻击力条使用的手持槽位：主手 + 副手（用户裁决）。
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
        if (instance == null) return player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Set<UUID> held = heldWeaponModifierIds(player);
        Set<UUID> lastHeld = LAST_HELD_WEAPON_MODIFIERS.get(player);
        Set<UUID> excluded = new HashSet<>(held);
        if (lastHeld != null) excluded.addAll(lastHeld);
        if (!held.isEmpty()) LAST_HELD_WEAPON_MODIFIERS.put(player, Set.copyOf(held));
        if (excluded.isEmpty()) return player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double base = instance.getBaseValue();
        double added = 0;
        double multipliedBase = 0;
        double multipliedTotal = 1;
        for (AttributeModifier modifier : instance.getModifiers()) {
            if (excluded.contains(modifier.getId())) continue;
            switch (modifier.getOperation()) {
                case ADDITION -> added += modifier.getAmount();
                case MULTIPLY_BASE -> multipliedBase += modifier.getAmount();
                case MULTIPLY_TOTAL -> multipliedTotal *= 1.0 + modifier.getAmount();
            }
        }
        // ATTACK_DAMAGE 是 RangedAttribute(0..2048):原版 calculateValue 末尾会 sanitize,这里对齐下界
        return Math.max(0.0, (base + added) * (1.0 + multipliedBase) * multipliedTotal);
    }

    /** 主手 / 副手物品提供的 {@code ATTACK_DAMAGE} 修饰器 id（与原版 detectEquipmentUpdates 同源的枚举方式）。 */
    private static Set<UUID> heldWeaponModifierIds(Player player) {
        Set<UUID> ids = new HashSet<>();
        for (EquipmentSlot slot : HELD_WEAPON_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            stack.getAttributeModifiers(slot).forEach((attribute, modifier) -> {
                if (attribute == Attributes.ATTACK_DAMAGE) ids.add(modifier.getId());
            });
        }
        return ids;
    }

    /** 防御力基础值(2 + 护甲×0.30 + 0.85×韧性,取自库 CombatFormula);{@link #getDisplayDefenseRange} 与 {@link #defensePowerOf} 共用 */
    private static double defensePowerBase(Player player, WeaponEnhancement enhancement) {
        if (enhancement == null) enhancement = WeaponEnhancement.EMPTY;
        DiceCombatContext ctx = new DiceCombatContext(
                player, player, null, 0, ItemStack.EMPTY, enhancement, false,
                false, 0, 0);
        double modifierDefense = 0;
        for (DefensePowerModifier modifier : defenseModifiers()) {
            modifierDefense = modifier.apply(ctx, modifierDefense);
        }
        // 效果牌/立牌/筹码的防御力已折算为真实护甲(1 防御力 = 1/护甲系数 护甲值,见 setDefenseArmorBonus),
        // effectiveArmorPoints() 已包含其瞬态修饰器;此处 modifierDefense 恒为 0(仅防御卡掷骰写 ctx.defenseCardSum)
        // ⚠️ 护甲 20 硬上限已于 2026-09-26 移除;公式下沉至库 CombatFormula,与骰战结算**同源**,
        //    避免「HUD/tooltip 一个值、结算另一个值」的漂移。
        double effectiveArmor = Math.max(0, effectiveArmorPoints(player) + armorValueForDefensePoints(modifierDefense, true));
        double toughness = player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        return com.merlinkitsune.starengine.combat.CombatFormula.playerDefense(effectiveArmor, toughness);
    }

    // === GUI 显示用:攻击/防御范围(基础值+修饰器+卡牌下限/上限) ===
    public static PowerRange getDisplayAttackRange(Player player, ItemStack diceStack, WeaponEnhancement enhancement) {
        if (player == null) return new PowerRange(0, 0);
        if (enhancement == null) enhancement = WeaponEnhancement.EMPTY;
        // 2026-10-21 用户裁决：骰子界面的攻击力与 HUD 同口径 ⇒ **剔除手持武器**
        // （war 里 attackPowerBase 的默认起点是 ATTACK_DAMAGE，含武器；HUD 用 attackPowerDisplayOf 的起点）。
        double ap = attackPowerBase(player, diceStack, enhancement, attackDamageExcludingHeldWeapon(player));
        int base = (int) Math.floor(ap);
        int min = base;
        int max = base;
        for (AppliedStone stone : enhancement.appliedStones()) {
            if (CardRegistry.isDefense(stone.type())) continue;
            min += CardRegistry.minRoll(stone.type());
            max += CardRegistry.maxRoll(stone.type());
        }
        return new PowerRange(min, max);
    }

    public static PowerRange getDisplayDefenseRange(Player player, WeaponEnhancement enhancement) {
        if (player == null) return new PowerRange(0, 0);
        if (enhancement == null) enhancement = WeaponEnhancement.EMPTY;
        double dp = defensePowerBase(player, enhancement);
        int base = (int) Math.floor(dp);
        int min = base;
        int max = base;
        // 2026-10-21 修复：结算侧自 2026-09-26 起**不再要求** DICE_BLESSING 才掷防御骰
        // （DiceCombatEvents「防御方装备骰子即掷」）⇒ 显示口径同步去掉该闸门，否则非赐福时少算全部防御牌。
        for (AppliedStone stone : enhancement.appliedStones()) {
            if (!CardRegistry.isDefense(stone.type())) continue;
            min += CardRegistry.minRoll(stone.type());
            max += CardRegistry.maxRoll(stone.type());
        }
        return new PowerRange(min, max);
    }


}
