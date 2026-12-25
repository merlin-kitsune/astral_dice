package com.merlinkitsune.astral_dice.target;

/**
 * 地面选点类主动技能的两段式目标选择器登记表（R2）。
 *
 * <p>三项技能进入地面 3D 全息定位标瞄准模式：
 * <ul>
 *   <li>金鲤（{@value #SOURI_ACTION}）：绿标（中立/友方增益）。</li>
 *   <li>怪力侦探雪莉（{@value #SHERRY_ACTION}）：红标（对敌投掷）+ 以施法者为中心的 12 格红色范围场。</li>
 *   <li>魔渊幼体（{@value #SYKES_ACTION}）：红标（对敌区域）+ 以定位标为中心的 2.5 格红色范围场。</li>
 * </ul>
 * 小猎手（Option A）改为脚下直接放置，不进地面选点；路障与强化拒止为物品放置，不纳入本表。
 */
public final class GroundTargetActions {
    public static final String SOURI_ACTION = "souri_place_drink";
    public static final String SHERRY_ACTION = "sherry_throw";
    public static final String SYKES_ACTION = "sykes_summon_tentacle";

    public enum MarkerTone {
        GREEN,
        RED,
        INVALID
    }

    private GroundTargetActions() {}

    public static boolean isGroundAction(String actionId) {
        return SOURI_ACTION.equals(actionId)
                || SHERRY_ACTION.equals(actionId)
                || SYKES_ACTION.equals(actionId);
    }

    public static MarkerTone markerTone(String actionId) {
        if (SOURI_ACTION.equals(actionId)) return MarkerTone.GREEN;
        if (SHERRY_ACTION.equals(actionId) || SYKES_ACTION.equals(actionId)) return MarkerTone.RED;
        return MarkerTone.INVALID;
    }
}
