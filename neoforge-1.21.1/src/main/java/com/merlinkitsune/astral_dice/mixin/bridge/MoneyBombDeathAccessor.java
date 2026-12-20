package com.merlinkitsune.astral_dice.mixin.bridge;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface MoneyBombDeathAccessor {
    @Accessor("lastHurtByPlayer")
    void astralDice$setLastHurtByPlayer(Player player);

    @Accessor("lastHurtByPlayerTime")
    void astralDice$setLastHurtByPlayerTicks(int ticks);
}
