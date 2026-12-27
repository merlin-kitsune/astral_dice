package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;

/** 仅给原版怪物增加星骰防御点数，不写原版护甲，也不改变精英判定。 */
final class VanillaMonsterDefense {
    private VanillaMonsterDefense() {
    }

    static int bonus(LivingEntity entity) {
        if (!(entity instanceof Enemy) && entity.getType().getCategory() != MobCategory.MONSTER) return 0;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (id == null || !"minecraft".equals(id.getNamespace())) return 0;
        boolean elite = DiceKillLootHandler.isBoss(entity) || DiceKillLootHandler.isResearchElite(entity);
        return MeleeCombatRules.monsterDefense(entity.getUUID(), elite, entity.level().getGameTime());
    }
}
