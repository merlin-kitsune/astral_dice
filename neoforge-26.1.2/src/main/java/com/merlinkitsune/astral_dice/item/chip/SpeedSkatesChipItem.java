package com.merlinkitsune.astral_dice.item.chip;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CurioAttributeModifiers;

/**
 * 速度轮滑筹码(初级/中级/高级):移动速度 +5%/+15%/+20%(属性修饰器,装备期间生效)。
 */
public class SpeedSkatesChipItem extends BaseChipItem {
    /** 速度轮滑-初级移动速度加成 */
    public static final double SPEED_LOW = 0.05;
    /** 速度轮滑-中级移动速度加成 */
    public static final double SPEED_MEDIUM = 0.15;
    /** 速度轮滑-高级移动速度加成 */
    public static final double SPEED_HIGH = 0.20;

    private final double speedBonus;

    public SpeedSkatesChipItem(Properties properties, double speedBonus) {
        super(properties);
        this.speedBonus = speedBonus;
    }

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
        return CurioAttributeModifiers.builder()
                .addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(attributeModifierId("speed"),
                        speedBonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), "chip")
                .build();
    }
}
