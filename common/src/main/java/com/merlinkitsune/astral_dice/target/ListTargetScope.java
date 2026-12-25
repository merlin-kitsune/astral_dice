package com.merlinkitsune.astral_dice.target;

/**
 * 列表目标选择器的候选玩家范围。
 */
public enum ListTargetScope {
    /** 仅显示同队玩家（名字金色）。 */
    TEAMMATES_ONLY,
    /** 显示所有符合条件的在线玩家（同队排在最前且名字金色，非同队名字白色）。 */
    ALL_PLAYERS
}
