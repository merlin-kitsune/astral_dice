package com.merlinkitsune.astral_dice.mixin.bridge;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerPlayer.class)
public interface ServerPlayerSpawnProtectionAccessor {
    @Accessor("spawnInvulnerableTime")
    int astralDice$getSpawnInvulnerableTime();
}
