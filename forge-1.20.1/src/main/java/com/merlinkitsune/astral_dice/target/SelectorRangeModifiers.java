package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.sign.TeruSignItem;
import com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.RinPageRangeEffect;
import com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem;
import com.merlinkitsune.astral_dice.item.card.LivingPageItem;
import com.merlinkitsune.astral_dice.item.chip.SatelliteChipItem;
import net.minecraft.world.entity.player.Player;

/** 先应用立牌等级，再叠加卫星与书页射程的百分比，最后加古老法杖的固定距离。 */
public final class SelectorRangeModifiers {
    /** 加成后(会话最终)半径的硬上限(格):32 × (1 + 0.5 + 0.5) = 64 */
    public static final double MAX_ENHANCED_RADIUS = 64.0D;

    private SelectorRangeModifiers() {
    }

    /**
     * 对动作声明(或配置缺省)的半径施加玩家侧加成;无加成时原样返回。
     *
     * @param player     选择者(服务端)
     * @param actionId   本次动作 id
     * @param baseRadius 已按契约上限 32 夹取过的声明半径
     * @return 加成并夹取后的会话半径(客户端与服务端共用)
     */
    public static double apply(Player player, String actionId, double baseRadius) {
        return apply((net.minecraft.world.entity.LivingEntity) player, actionId, baseRadius);
    }

    public static double apply(net.minecraft.world.entity.LivingEntity player, String actionId, double baseRadius) {
        if (player == null || actionId == null || baseRadius <= 0.0D) return baseRadius;
        if (ZhaoSignItem.ACTION_ID.equals(actionId)) {
            int range = SignSkillUpgrade.ZHAO_TARGET_RANGE.value(player, 0);
            return range > 0 ? range : baseRadius;
        }
        if (TeruSignItem.ACTION_ID.equals(actionId)) {
            int range = SignSkillUpgrade.TERU_TARGET_RANGE.value(player, 0);
            return range > 0 ? range : baseRadius;
        }
        return applyCard(player, actionId, baseRadius);
    }

    public static double applyCard(net.minecraft.world.entity.LivingEntity player, String actionId, double baseRadius) {
        if (!(player instanceof Player) && !com.merlinkitsune.astral_dice.item.CurioSlotUtil.hasDiceEquipped(player))
            return baseRadius;
        double bonus = 0.0D;
        boolean card = BaseEffectCardItem.isEffectCardAction(actionId)
                && PlayerLikeTargets.supports(player, PlayerLikeTargets.Capability.CHIPS);
        double flat = card && BattleChipItem.equipped(player, com.merlinkitsune.astral_dice.item.ModItems.ANCIENT_STAFF_CHIP)
                ? BattleChipItem.STAFF_RANGE : 0.0D;
        if (card && SatelliteChipItem.isEquipped(player)) {
            bonus += SatelliteChipItem.EFFECT_CARD_RANGE_BONUS;
        }
        if (LivingPageItem.isLivingPageAction(actionId)) {
            if (player instanceof Player viewer) {
                baseRadius = SignSkillUpgrade.RIN_PAGE_RANGE.value(viewer, (int) LivingPageItem.LOCK_RANGE);
            } else if (PlayerLikeTargets.supports(player, PlayerLikeTargets.Capability.SIGNS)) {
                baseRadius = SignSkillUpgrade.RIN_PAGE_RANGE.value(
                        com.merlinkitsune.astral_dice.item.sign.BaseSignItem.equippedSignStack(player),
                        (int) LivingPageItem.LOCK_RANGE);
            }
            if (player.hasEffect(ModEffects.RIN_PAGE_RANGE.get())) bonus += RinPageRangeEffect.RANGE_BONUS;
        }
        if (bonus <= 0.0D && flat == 0.0D) return baseRadius;
        return Math.min(baseRadius * (1.0D + bonus) + flat, MAX_ENHANCED_RADIUS);
    }
}
