package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.TrialGoals;

import com.merlinkitsune.astral_dice.advancement.SocialGoals;

import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.sign.KangelSignItem;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.item.chip.AirbagChipItem;
import com.merlinkitsune.astral_dice.item.RenShieldManager;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.chip.WhetstoneChipItem;
import com.merlinkitsune.astral_dice.item.sign.SherrySignItem;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 筹码受击侧钩子(最终伤害阶段):
 * <ul>
 *   <li>安全气囊:受到致命伤害时消耗 6 点充能使本次伤害无效(1:00 冷却);</li>
 *   <li>磨刀石:低血量时受到伤害 -2。</li>
 * </ul>
 *
 * 统一在 {@link LivingDamageEvent} 处理:该阶段护甲/药水减免已结算、生命扣减尚未发生,
 * 可直接改写最终伤害值(设置 0 即完全无效化)。
 *
 * <p><b>安全气囊对「无视无敌」的伤害源同样生效</b>:不再按
 * {@code DamageTypeTags.BYPASSES_INVULNERABILITY} 排除。原版源码依据:本事件由
 * {@code ForgeHooks.onLivingDamage} 在 {@code LivingEntity#actuallyHurt} 内派发,
 * 且 {@code actuallyHurt} 的 {@code isInvulnerableTo} 前置判定对 bypasses_invulnerability
 * 的伤害源为假 → 事件照常派发;把最终伤害改成 0 后 {@code if (f1 != 0.0F)} 分支跳过扣血,
 * 与普通致命伤完全等价。故 {@code /kill}(generic_kill)与其他模组绕过无敌的伤害都会在气囊前止步。
 * <b>虚空伤害(out_of_world)例外</b>:虚空击杀优先级最高,气囊不阻止
 * (见 {@link #onLivingDamage})。另有 {@link #onLivingDeath} 兜底:绕过伤害管线直接致死时仍由气囊接管。
 *
 * <p><b>保命优先级(安全气囊 &gt; 不死图腾 &gt; 末影骰子)</b>:本处理器使用 {@link EventPriority#LOWEST},
 * 即排在所有同事件伤害修正(雨中/水下放大、狂暴/虚弱印记加成等)之后执行,保证按<b>最终伤害</b>
 * 判定是否致命;而原版不死图腾的保命判定(checkTotemDeathProtection)与末影骰子的伪图腾
 * (EnderDiceHandler,监听死亡事件)都发生在本次伤害落地之后 —— 只要安全气囊成功无效化伤害
 * (生命不会降到 0),两者均不会触发,气囊恒为第一顺位。死亡事件侧的兜底用
 * {@link EventPriority#HIGHEST},同样早于末影骰子的死亡处理(默认优先级)。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class ChipDamageHandler {
    private static final float HOLY_SWORD_REDUCTION = 2.0F;

    private ChipDamageHandler() {
    }

    /** 固定点数减伤，适用于允许该减伤且无特定攻击者条件的伤害。 */
    public static float fixedDamageReduction(Player player) {
        float whetstone = WhetstoneChipItem.isLowHealth(player) && WhetstoneChipItem.isEquipped(player)
                ? WhetstoneChipItem.DAMAGE_REDUCTION : 0.0F;
        float holySword = player.hasEffect(ModEffects.HOLY_SWORD_GUARD.get()) ? HOLY_SWORD_REDUCTION : 0.0F;
        return whetstone + reasoningReduction(player) + holySword + BattleChipItem.snakeReduction(player);
    }

    private static float reasoningReduction(Player player) {
        return SherrySignItem.getLayers(player) + SherrySignItem.guardianReductionFor(player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof Player player)) {
            try {
                if (RenShieldManager.remainingShieldAbsorption(entity) > 0.0F) return;
                // 圣剑守护对经 DiceCombatParticipants 注册的非玩家生物同样生效(如骰战女仆)
                if (com.merlinkitsune.astral_dice.combat.DiceCombatParticipants.isParticipant(entity)
                        && DamageRuleRegistry.allowsBuiltinReduction(event.getSource())) {
                    float cut = BattleChipItem.snakeReduction(entity);
                    if (WhetstoneChipItem.isLowHealth(entity) && WhetstoneChipItem.isEquipped(entity)) {
                        cut += WhetstoneChipItem.DAMAGE_REDUCTION;
                    }
                    if (SherrySignItem.isEquipped(entity)) {
                        cut += SherrySignItem.getLayers(entity);
                    }
                    cut += SherrySignItem.guardianReductionFor(entity);
                    cut += KangelSignItem.fanDamageReduction(entity, event.getSource());
                    if (entity.hasEffect(ModEffects.HOLY_SWORD_GUARD.get())) cut += HOLY_SWORD_REDUCTION;
                    if (cut > 0.0F) event.setAmount(Math.max(0.0F, event.getAmount() - cut));
                }
            } finally {
                DiceCombatEvents.compensateAbsorption(entity, event.getAmount());
            }
            return;
        }
        // 2026-10-27 批次F(P2-B):本处理器是「settle 之后改金额」的最后一站 —— 气囊归零 / 磨刀石 /
        // 怪力侦探立牌 / 超天酱立牌四条分支都会改 event.getAmount()。骰战 settle 写回的吸收里含幻影 H,
        // 金额被改后平台 :1684 的扣减量就不再等于 H(气囊归零时 :1681 整段跳过 ⇒ 黄心白涨 H)⇒ 必须在
        // **所有出口**(含下面的早退)统一把吸收重对齐一次;无幻影登记时是 no-op。
        try {
            applyChipMitigation(player, event);
        } finally {
            DiceCombatEvents.compensateAbsorption(player, event.getAmount());
        }
    }

    /** 原 {@link #onLivingDamage} 的主体(2026-10-27 批次F 原样搬出,只为给它一个 finally 收尾点)。 */
    private static void applyChipMitigation(Player player, LivingDamageEvent event) {
        float damage = event.getAmount();
        if (damage <= 0.0F) return;

        // 近战终值与非近战减免后的伤害均已按护盾生命截断，保命筹码无需介入。
        if (RenShieldManager.remainingShieldAbsorption(player) > 0.0F) return;

        boolean builtinProtection = DamageRuleRegistry.allowsBuiltinProtection(event.getSource());
        boolean unreducible = !DamageRuleRegistry.allowsBuiltinReduction(event.getSource());
        if (!builtinProtection && unreducible) return;
        if (!unreducible) {
            float cut = BattleChipItem.snakeReduction(player);
            if (cut > 0.0F) {
                damage = Math.max(0.0F, damage - cut);
                event.setAmount(damage);
                if (damage <= 0.0F) return;
            }
        }

        // 安全气囊:致命伤害(伤害 ≥ 当前血量)时消耗 6 点充能使本次伤害无效。
        // 不排除「无视无敌」(bypasses_invulnerability)的伤害源:气囊必须始终有效(见类注释)。
        // A6 口径(致命判定按**吸收(黄心)之后**)在本版本达标:
        // 1.20.1 的 LivingDamageEvent 由 ForgeHooks.onLivingDamage 在
        // forge-1.20.1-47.4.10 LivingEntity#actuallyHurt L1680 派发,晚于 L1669-1670 的吸收结算,
        // 传入的 damage 已是"吸收后仍会扣的生命值"⇒ 直接与生命值比较即为同一口径。
        // N2之后骰战两条写终值路径也归到同一口径:DiceCombatEvents#settleDiceDamage
        // 写入的金额 = F' - min(F', A0)(F' = 护盾钳制后的骰战终值,A0 = 护甲前的吸收余额)⇒ 本处读到的就是红心量。
        if (builtinProtection && damage >= player.getHealth() && AirbagChipItem.tryNegateFatal(player)) {
            event.setAmount(0.0F);
            return;
        }

        // 磨刀石与其他固定点数减伤均遵循伤害类型的减免规则。
        float modified = WhetstoneChipItem.modifyIncomingDamage(player, damage, !unreducible);
        if (modified != damage) {
            event.setAmount(modified);
        }

        // 怪力侦探立牌(sherry):「推理时间」每层受到伤害 −1;外加「挚友守护」(同队有装备人偶师立牌的
        // 玩家时再 −1)。两者都是**固定点数减法**,与磨刀石同阶段(LOWEST = 最终伤害阶段)结算;

        // ⚠️ 与骰战的先后顺序(2026-09-26 固化):骰战在 LivingDamageEvent(@NORMAL)自算并
        //    setAmount(骰战层下限 1 点),本处理器 @LOWEST 在其**之后**执行 ⇒ 固定值减伤作用在
        //    「骰战最终伤害」之上,且 `Math.max(0, …)` **允许扣到 0**(用户裁决:算完最终伤害再扣除)。
        float totalCut = reasoningReduction(player);
        if (!unreducible && totalCut > 0.0F) {
            float current = event.getAmount();
            float capped = Math.max(0.0F, current - totalCut);
            if (capped != current) {
                TrialGoals.protection(player);
                event.setAmount(capped);
            }
        }

        // 圣剑守护(石中剑-精良):受到伤害 -2;不可削减伤害(CARD_COST / UNREDUCIBLE_DAMAGE / SKILL_DAMAGE)跳过
        if (!unreducible && player.hasEffect(ModEffects.HOLY_SWORD_GUARD.get())) {
            float current = event.getAmount();
            float capped = Math.max(0.0F, current - HOLY_SWORD_REDUCTION);
            if (capped != current) {
                event.setAmount(capped);
            }
        }

        // 超天酱立牌(kangel)被动「小天使请安」+ 地雷女立牌(ame)备注「一心同体」:
        // 带「粉丝」(kangel_fan)的目标攻击**超天酱立牌佩戴者本人**,或与其一心同体的
        // **地雷女佩戴者**(且其队内确实存在超天酱佩戴者)时,造成的伤害 -1。
        // ⚠️ 判据只认**目标标记** kangel_fan —— 佩戴者自己的计数指示器是另一个 id
        // (kangel_fan_indicator,2026-10-17 拆分),绝不参与本段,否则超天酱互殴会互相误判 -1。
        // 与上面 sherry 的段落**同一口径**:固定点数减法、与磨刀石同阶段(LOWEST = 最终伤害阶段)、
        // `Math.max(0, …)` **允许扣到 0**、**不可减免**伤害类型(CARD_COST / UNREDUCIBLE_DAMAGE / SKILL_DAMAGE)
        // 一律跳过(「不可削减」段已在上面算好 unreducible);刻意**不**附带"不可致死保护"。
        // 判据口径(2026-10-16 收窄,实现在 KangelSignItem#wearsFanPassive):其余普通队友**不**享有本被动。
        int fanReduction = unreducible ? 0 : KangelSignItem.fanDamageReduction(player, event.getSource());
        if (fanReduction > 0) {
            float current = event.getAmount();
            float capped = Math.max(0.0F, current - fanReduction);
            if (capped != current) {
                SocialGoals.reduced(player, event.getSource().getEntity());
                event.setAmount(capped);
            }
        }
    }

    /**
     * 安全气囊兜底:能走到死亡事件,说明这次致死<b>没有</b>经过 {@link LivingDamageEvent}
     * (例如外部直接把血量清零、或原版 {@code LivingEntity#tick} 因血量 ≤ 0 直接 {@code die()}),
     * 气囊触发后取消死亡，生命值按同一个上限恢复。
     * <p>若伤害管线已由上面无效化,则不会产生死亡事件,此处不会重复结算。
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof Player player)) return;
        if (event.isCanceled()) return;
        // 虚空击杀不可被保命阻止(见 onLivingDamage);/kill(generic_kill)维持现状(照旧可救)
        if (!DamageRuleRegistry.allowsBuiltinProtection(event.getSource())) return;
        if (!AirbagChipItem.tryNegateFatal(player)) return;

        event.setCanceled(true);
    }
}
