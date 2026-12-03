package com.merlinkitsune.astral_dice.effect;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public final class ProtectionFeedback {
    private ProtectionFeedback() {
    }

    public static void play(Player player, ParticleOptions burst) {
        if (!(player.level() instanceof ServerLevel level)) return;

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        level.sendParticles(burst, player.getX(), player.getY() + player.getBbHeight() * 0.5D,
                player.getZ(), 32, 0.35D, 0.45D, 0.35D, 0.12D);
    }
}
