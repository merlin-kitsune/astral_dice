package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.effect.StandSwiftnessEffect;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;


import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

/**
 * 大当家立牌(命名:fen)。
 * <p>计数器:养精蓄锐(玩家级附件 fen_recharge,上限 {@value #MAX_RECHARGE} 层)。
 * <p>被动:
 * <ul>
 *   <li>拥有养精蓄锐(层数 &gt; 0)时,攻击力 +2、防御力 +2(DiceCombatModifiers 修饰器,动态判断);</li>
 *   <li>1 分钟内没有触发骰神赐福 → 养精蓄锐 +1 层(tick 驱动);</li>
 *   <li>触发骰神赐福 → 养精蓄锐 -1 层;若触发时已满 {@value #MAX_RECHARGE} 层,则改为
 *       **消耗 {@value #SPLASH_COST} 层**,并在**本次攻击结算时立即**引爆一次
 *       "战斗爽·溅射"(**单次效果**):对目标及其 {@value #SPLASH_RANGE} 格范围内的敌对目标
 *       (**含主目标**)造成本次攻击伤害 88%(**下限 5 点**)的技能伤害
 *       ({@code astral_dice:skill_damage})，遵守原版受击无敌帧;</li>
 *   <li>使用治疗类效果牌 → 养精蓄锐 +1 层(BaseEffectCardItem 钩子)。</li>
 * </ul>
 * <p>主动"战斗爽"(1:00):攻击力 +3;若拥有养精蓄锐则恢复 6 点血量并获得迅捷 1:00。
 * <p>旧的"主动消耗 2 层 → 下次骰神赐福期间持续扩散"已移除:溅射改为**被动触发 + 单次生效**。
 */
public class FenSignItem extends BaseSignItem implements SignHooks.SplashBlessingTrigger, SignHooks.SplashCost {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(FenSignItem.class);

    /** 养精蓄锐上限 */
    public static final int MAX_RECHARGE = 5;
    /** 战斗爽持续时长(tick) */
    public static final int FRENZY_DURATION_TICKS = 1200;
    /** 主动恢复生命值 */
    public static final int ACTIVE_HEAL = 6;
    /** 战斗爽·溅射消耗的养精蓄锐层数(满层触发时替代常规的 -1 层) */
    public static final int SPLASH_COST = 2;
    /** 溅射范围(格):目标及其附近,含主目标本身 */
    public static final double SPLASH_RANGE = 6.0;
    /** 溅射伤害比例(本次攻击伤害的 88%) */
    public static final double SPLASH_RATIO = 0.88;
    /** 溅射伤害下限(点):本次攻击伤害过低时按此值结算(高于全局"不足 1 按 1"的兜底) */
    public static final double SPLASH_DAMAGE_MIN = 5.0;

    public FenSignItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        net.minecraft.world.entity.LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (!CurioSlotUtil.hasDiceEquipped(holder)) return;
        startEquipInterval(holder);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        net.minecraft.world.entity.LivingEntity holder = slotContext.entity();
        if (holder == null || holder instanceof Player || holder.level().isClientSide()) return;
        if (holder.tickCount % 20 == 0) {
            tick(holder);
        }
    }

    private static boolean startEquipInterval(net.minecraft.world.entity.LivingEntity player) {
        // ⚠️ 第 3 参 stack 才是刚装上的那件(恒非空);旧代码把空槽守卫写在第 3 参上 ⇒ 恒 return,
        // 所以"装备时重置计时起点"从未生效过。空槽守卫换成「装备会话闸门」:Curios 登录 / 重生 / 切维度后
        // 会重放 onEquip(重放时 prevStack 恰好是空栈,守卫拦不住),没有闸门就会每次登录白重置一次"1 分钟"
        // 计时、把玩家刚攒的进度抹掉。
        if (!StarLightManager.claimEquipGrant(player, StarLightManager.GRANT_BIT_FEN_SIGN)) return false;
        // 装备时重置"1 分钟未触发赐福"计时起点
        ModAttachments.setFenLastBlessingTick(player, player.level().getGameTime());
        return true;
    }

    // 卸下立牌:释放发放闸门 ⇒ 再次装备可重新计时
    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        StarLightManager.releaseEquipGrant(player, StarLightManager.GRANT_BIT_FEN_SIGN);
    }

    @Override
    public void clearEntitySignData(net.minecraft.world.entity.LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        StarLightManager.releaseEquipGrant(holder, StarLightManager.GRANT_BIT_FEN_SIGN);
        PlayerEffectProtection.removeNow(holder, ModEffects.FEN_FRENZY.get());
        PlayerEffectProtection.removeNow(holder, ModEffects.FEN_SWIFTNESS.get());
        StandSwiftnessEffect.refreshSpeed(holder);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(holder, "fen_def_armor", 0);
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        // 战斗爽保留图标和粒子，附带的迅捷只负责移速。
        PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.FEN_FRENZY.get(),
                FRENZY_DURATION_TICKS, 0, false, true, true));

        int stacks = ModAttachments.getFenRecharge(player);
        // 若拥有养精蓄锐:恢复 6 点血量并获得迅捷 1:00
        if (stacks > 0) {
            if (stacks >= MAX_RECHARGE) Attempt.begin(player, "fen").forTicks(FRENZY_DURATION_TICKS);
            player.heal(ACTIVE_HEAL);
            if (PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.FEN_SWIFTNESS.get(),
                    FRENZY_DURATION_TICKS, 0, false, false, false))) {
                StandSwiftnessEffect.refreshSpeed(player);
            }
        }
        // 被动「心意相连」(风水师立牌 zhao):本立牌**使用主动技能**时,同队中装备风水师立牌的玩家
        // 各获得 1 张符卡-福;**未组队时不生效**(判定全部在 ZhaoSignItem#onAllyActiveSkill 内,
        // 这里只负责在"主动技能真正成功"之后调用;门控/冷却/充能仍由本类既有流程负责)。
        int linked = ZhaoSignItem.onAllyActiveSkill(player);
        if (linked > 0) {
            LOGGER.debug("[Astral Dice][Fen][心意相连] 主动技能为 {} 名同队风水师立牌佩戴者发放符卡-福",
                    linked);
        }
        // 注:"战斗爽·溅射"已移至被动(触发骰神赐福且满层时消耗 2 层),主动不再消耗层数
        return InteractionResultHolder.success(stack);
    }

    // 第二批「三态化」:主动施加 "战斗爽" 1:00(若有养精蓄锐则迅捷同为 1:00)⇒ 进入锁定(生效中)态
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        net.minecraft.world.effect.MobEffectInstance instance = player.getEffect(ModEffects.FEN_FRENZY.get());
        if (instance == null) return false;
        beginActiveLock(player, "astral_dice:fen_sign", now + instance.getDuration());
        return true;
    }

    // 门控效果实例仍在:效果被外力提前移除时锁定提前结束(硬上界不延长)
    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.FEN_FRENZY.get());
    }

    @Override
    protected int actorLockTicks(net.minecraft.world.entity.LivingEntity actor) {
        var instance = actor.getEffect(ModEffects.FEN_FRENZY.get());
        return instance == null ? 0 : Math.max(0, instance.getDuration());
    }

    public static boolean isEquipped(Player player) {
        return isEquipped((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.FEN_SIGN.get());
    }

    // 使用治疗类效果牌时调用(佩戴立牌且未满上限时):养精蓄锐 +1 层
    public static void onHealingCardUsed(Player player) {
        onHealingCardUsed((net.minecraft.world.entity.LivingEntity) player);
    }

    public static void onHealingCardUsed(net.minecraft.world.entity.LivingEntity holder) {
        addRecharge(holder, 1);
    }

    /**
     * 把养精蓄锐**直接拉满**到 {@value #MAX_RECHARGE} 层(2026-09-28 用户裁决:风水师立牌「完美帮手」)。
     */
    public static void fillRecharge(Player player) {
        fillRecharge((net.minecraft.world.entity.LivingEntity) player);
    }

    public static void fillRecharge(net.minecraft.world.entity.LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        ModAttachments.setFenRecharge(holder, MAX_RECHARGE);
    }

    public static void addRecharge(Player player, int amount) {
        addRecharge((net.minecraft.world.entity.LivingEntity) player, amount);
    }

    public static void addRecharge(net.minecraft.world.entity.LivingEntity holder, int amount) {
        if (holder == null || amount <= 0) return;
        if (holder.level().isClientSide()) return;
        if (!isEquipped(holder)) return;
        int current = ModAttachments.getFenRecharge(holder);
        if (current >= MAX_RECHARGE) return;
        ModAttachments.setFenRecharge(holder, Math.min(MAX_RECHARGE, current + amount));
    }

    public static boolean onBlessingTriggered(Player player) {
        return onBlessingTriggered((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean onBlessingTriggered(net.minecraft.world.entity.LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return false;
        long now = holder.level().getGameTime();
        ModAttachments.setFenLastBlessingTick(holder, now);
        if (!isEquipped(holder)) return false;
        int stacks = ModAttachments.getFenRecharge(holder);
        if (stacks >= MAX_RECHARGE) {
            return true;
        }
        if (stacks > 0) {
            ModAttachments.setFenRecharge(holder, stacks - 1);
        }
        return false;
    }

    public static void consumeSplashCost(Player player) {
        consumeSplashCost((net.minecraft.world.entity.LivingEntity) player);
    }

    public static void consumeSplashCost(net.minecraft.world.entity.LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        int stacks = ModAttachments.getFenRecharge(holder);
        ModAttachments.setFenRecharge(holder, Math.max(0, stacks - SPLASH_COST));
    }

    // === B1 注册式钩子分发入口（实例方法转发；静态方法保留以兼容 KubeJS 探针等外部直调） ===

    @Override
    public boolean handleBlessingTriggered(Player player) {
        return onBlessingTriggered(player);
    }

    @Override
    public boolean handleBlessingTriggered(net.minecraft.world.entity.LivingEntity actor) {
        return onBlessingTriggered(actor);
    }

    @Override
    public void handleSplashCost(Player player) {
        consumeSplashCost(player);
    }

    @Override
    public void handleSplashCost(net.minecraft.world.entity.LivingEntity actor) {
        consumeSplashCost(actor);
    }

    /**
     * 每 20 tick 驱动(PlayerTickEvents.onPlayerTick / 非玩家 onCurioTick):1 分钟内没有触发骰神赐福 → 养精蓄锐 +1 层。
     * 计时起点:装备立牌时(onEquip)或首次 tick 惰性初始化。
     */
    public static void tick(Player player) {
        tick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static void tick(net.minecraft.world.entity.LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        // 被动:拥有养精蓄锐层数时防御力 +2 → 护甲 +4(经 ARMOR 属性;层数/卸下后自动移除)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                holder, "fen_def_armor", isEquipped(holder) && ModAttachments.getFenRecharge(holder) > 0 ? 2 : 0);
        long now = holder.level().getGameTime();
        long last = ModAttachments.getFenLastBlessingTick(holder);
        if (last <= 0) {
            ModAttachments.setFenLastBlessingTick(holder, now);
            return;
        }
        if (!isEquipped(holder)) return;
        if (startEquipInterval(holder)) return;
        if (now - last < FRENZY_DURATION_TICKS) return;
        if (ModAttachments.getFenRecharge(holder) >= MAX_RECHARGE) return;
        ModAttachments.setFenRecharge(holder, ModAttachments.getFenRecharge(holder) + 1);
        // 重新计时
        ModAttachments.setFenLastBlessingTick(holder, now);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (owner == null || owner.level().isClientSide() || !isEquipped(owner)) return false;
        boolean applied = PlayerEffectProtection.apply(owner, new MobEffectInstance(ModEffects.FEN_FRENZY.get(),
                FRENZY_DURATION_TICKS, 0, false, true, true));
        if (!applied && !owner.hasEffect(ModEffects.FEN_FRENZY.get())) return false;
        int stacks = ModAttachments.getFenRecharge(owner);
        if (stacks > 0) {
            owner.heal(ACTIVE_HEAL);
            if (PlayerEffectProtection.apply(owner, new MobEffectInstance(ModEffects.FEN_SWIFTNESS.get(),
                    FRENZY_DURATION_TICKS, 0, false, false, false))) {
                StandSwiftnessEffect.refreshSpeed(owner);
            }
        }
        int linked = ZhaoSignItem.onAllyActiveSkill(owner);
        if (linked > 0) {
            LOGGER.debug("[Astral Dice][Fen][心意相连] 非玩家主动技能为 {} 名同队风水师立牌佩戴者发放符卡-福", linked);
        }
        return SignEntitySkills.ok("fen", owner, FRENZY_DURATION_TICKS);
    }
}
