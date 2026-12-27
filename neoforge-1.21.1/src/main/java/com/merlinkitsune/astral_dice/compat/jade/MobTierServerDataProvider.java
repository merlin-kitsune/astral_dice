package com.merlinkitsune.astral_dice.compat.jade;

import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;

/** Jade 服务端数据提供器：写入目标的精英 / 首领等级（1 = 精英，2 = 首领）。 */
public enum MobTierServerDataProvider implements IServerDataProvider<EntityAccessor> {
    INSTANCE;

    public static final String DEFENSE_KEY = "astral_dice:mob_defense";
    public static final String NBT_KEY = "astral_dice:mob_tier";
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("astral_dice", "mob_tier");

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        if (!(accessor.getEntity() instanceof LivingEntity entity)) return;
        byte tier = DiceKillLootHandler.isBoss(entity) ? (byte) 2
                : DiceKillLootHandler.isResearchElite(entity) ? (byte) 1 : (byte) 0;
        if (!(entity instanceof net.minecraft.world.entity.player.Player)) {
            data.putInt(DEFENSE_KEY, com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.defensePowerBeforeRolls(entity));
        }
        if (tier > 0) {
            data.putByte(NBT_KEY, tier);
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
