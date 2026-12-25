package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.party.PartyOwner;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 目标选择器距离规则（R1）：
 * <ul>
 *   <li>友方目标（及双向选择器中的友方目标）统一使用<b>目视可见距离</b>（上限 {@value #ALLY_VISUAL_RANGE} 格 + 视线可达 {@code hasLineOfSight}）。</li>
 *   <li>敌对 / 中立非友方目标保留动作原有距离上限与射程加成。</li>
 * </ul>
 */
public final class TargetRangeRules {
    /** 友方目视可见距离服务端硬上限（格），防止超远距离区块异常或作弊发包。 */
    public static final double ALLY_VISUAL_RANGE = 128.0D;

    private TargetRangeRules() {}

    /** 该选择类型是否可能选中走「目视可见距离」的友方目标（客户端/服务端据此放宽候选搜索盒）。 */
    public static boolean supportsAllyVisualRange(TargetType type) {
        return type == TargetType.PLAYER
                || type == TargetType.PLAYER_OR_REGISTERED
                || type == TargetType.NON_HOSTILE
                || type == TargetType.LIVING;
    }

    /** 判定目标是否为选择者的友方（自身 / 同队 / 自己驯服 / 非敌对玩家）。 */
    public static boolean isAllyEntity(Player selector, LivingEntity target) {
        if (selector == null || target == null) return false;
        if (target == selector) return true;
        if (PartyRelations.isSameTeam(selector, target)) return true;
        if (target instanceof OwnableEntity ownable
                && selector.getUUID().equals(PartyOwner.id(ownable))) {
            return true;
        }
        return target instanceof Player && !PartyRelations.isHostileTo(selector, target);
    }

    /** 判定该次会话中的特定目标是否适用「友方目视可见距离」。 */
    public static boolean usesVisualRangeFor(TargetType type, Player selector, LivingEntity target) {
        if (type == TargetType.PLAYER
                || type == TargetType.PLAYER_OR_REGISTERED
                || type == TargetType.NON_HOSTILE) {
            return true;
        }
        if (type == TargetType.LIVING) {
            return isAllyEntity(selector, target);
        }
        return false;
    }

    /** 校验目标是否在本次会话允许的距离内（友方：≤128 格且视线可达；敌方：≤baseRadius 格）。 */
    public static boolean withinRange(TargetType type, double baseRadius, Player selector, LivingEntity target) {
        if (selector == null || target == null) return false;
        if (target == selector) return true;
        double distSq = selector.distanceToSqr(target);
        if (usesVisualRangeFor(type, selector, target)) {
            return distSq <= ALLY_VISUAL_RANGE * ALLY_VISUAL_RANGE && selector.hasLineOfSight(target);
        }
        return distSq <= baseRadius * baseRadius;
    }
}
