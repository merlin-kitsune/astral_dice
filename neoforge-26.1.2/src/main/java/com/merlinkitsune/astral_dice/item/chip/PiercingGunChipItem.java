package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import net.minecraft.world.entity.LivingEntity;

/** 本模组魔法命中获得等于目标防御力的伤害加成。 */
public class PiercingGunChipItem extends BaseChipItem {
    public PiercingGunChipItem(Properties properties) {
        super(properties);
    }

    public static int getTargetDefense(LivingEntity target) {
        return DiceCombatModifiers.defensePowerBeforeRolls(target);
    }
}
