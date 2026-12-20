package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.combat.DamageCardFxScheduler;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 轨道炮（伤害效果牌，金）：**目标选择器**类 —— 主手手持即自动进入选择会话（移出主手即退出），
 * 确认后对选中目标造成 <b>8</b> 点法术伤害。
 *
 * <h2>目标口径</h2>
 * {@link com.merlinkitsune.starengine.api.target.TargetType#CREATURE} —— 敌对生物 ∪ 中立生物（宠物除外）
 * ∪ 未驯服的可驯服生物，**不含玩家**（与「活体书页」同一口径，见 {@code combat/CreatureTargets}）。
 *
 * <h2>FX 与结算时点</h2>
 * 金环聚拢 0.5 秒后命中，光柱持续 1 秒。
 * ⚠️ 伤害**不在使用瞬间**落地，而是**延迟到 FX 命中时点**才结算（见 {@link DamageCardFxScheduler}）；
 * 伤害类型 = **法术伤害**（{@code astral_dice:card_spell}，与活体书页同一条法伤链），
 * 数值 = 固定基础值 <b>8</b> + 「效果牌伤害加成」（忍者立牌效果牌伤害增益 + 书签筹码）。
 *
 * <h2>音效</h2>
 * 释放音效 {@code effect_card_use1.wav}、命中音效 {@code laser_big.wav}（均在服务端由 {@link DamageCardFxScheduler} 播放）。
 *
 */
public class OrbitalStrikeCardItem extends BaseEffectCardItem {

    public static final String ACTION_ID = "orbital_strike";

    /**
     * 锁定范围（格）：「轨道炮」的初始射程。
     *
     * <p>该值同时决定客户端准星的射线长度、半径高亮圆与服务端确认允许的最大距离（距离一律
     * 按三维计算，含垂直高度差）。声明值上限 32 格；玩家侧加成（探天卫星筹码 / 书页射程）经
     * {@code target/SelectorRangeModifiers} 统一生效。半径契约见 AGENTS.md 第 15 条。
     */
    public static final double LOCK_RANGE = 24.0D;

    static {
        // CREATURE = 效果牌口径的敌对目标（不含玩家），不可对自己使用
        registerSelectorAction(ACTION_ID, TargetType.CREATURE, false, LOCK_RANGE);
    }

    public OrbitalStrikeCardItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String cardTypeId() {
        return ACTION_ID;
    }

    @Override
    public String selectorActionId() {
        return ACTION_ID;
    }

    @Override
    protected void applyEffect(Level level, Player user, LivingEntity applyTo, ItemStack stack) {
        if (level instanceof ServerLevel serverLevel && user instanceof ServerPlayer caster
                && applyTo != null && applyTo != user) {
            DamageCardFxScheduler.launch(DamageCardFxScheduler.Kind.ORBITAL, serverLevel, caster, applyTo, stack);
        }
    }
}
