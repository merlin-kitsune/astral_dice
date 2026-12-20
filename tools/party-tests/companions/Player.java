package net.minecraft.world.entity.player;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public class Player extends LivingEntity {
    public Player() { super(new EntityType<Player>()); }
}
