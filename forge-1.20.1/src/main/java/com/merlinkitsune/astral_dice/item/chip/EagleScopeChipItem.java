package com.merlinkitsune.astral_dice.item.chip;

/** 鹰眼瞄具在赐福期间每 5 秒可施加一次标记，按施加后的标记层数追加骰战伤害。 */
public class EagleScopeChipItem extends BaseChipItem {
    /** 每 1 层目标标记提供的**攻击伤害**加成(额外加伤通道) */
    public static final int DAMAGE_PER_MARK = 2;

    public EagleScopeChipItem(Properties properties) {
        super(properties);
    }
}
