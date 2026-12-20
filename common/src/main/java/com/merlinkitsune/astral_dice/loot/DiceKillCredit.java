package com.merlinkitsune.astral_dice.loot;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

/** Kill credit with the highest dice tier equipped when the player caused the damage. */
public record DiceKillCredit(UUID playerId, int diceTier) {
    private static final DiceKillCredit NO_PLAYER = new DiceKillCredit(null, 0);
    private static final ThreadLocal<BlockExplosion> EXPLOSION = new ThreadLocal<>();

    /** Bed and anchor damage sources have no player attached. */
    public static <T> T withBlockExplosion(DiceKillCredit killer, DamageSource source, Supplier<T> explode) {
        BlockExplosion previous = EXPLOSION.get();
        setExplosion(killer == null ? null : new BlockExplosion(killer, source));
        try {
            return explode.get();
        } finally {
            setExplosion(previous);
        }
    }

    private static void setExplosion(BlockExplosion explosion) {
        if (explosion == null) {
            EXPLOSION.remove();
        } else {
            EXPLOSION.set(explosion);
        }
    }

    /** The anchor creates the damage source inside its detonation method. */
    public static DamageSource bindAnchorDamageSource(DamageSource source) {
        BlockExplosion explosion = EXPLOSION.get();
        if (explosion != null && explosion.source == null) explosion.source = source;
        return source;
    }

    public static DiceKillCredit fromBlockExplosion(DamageSource source) {
        BlockExplosion explosion = EXPLOSION.get();
        return source != null && explosion != null && explosion.source == source ? explosion.killer : null;
    }

    /** A crystal can create a damage source whose vanilla credit is the nearest player. */
    public static <T> T withCrystalExplosion(DamageSource crystalDamage, DamageSource dragonDamage, Supplier<T> hurt) {
        if (crystalDamage.getEntity() instanceof Player) return hurt.get();
        DiceKillCredit credit = fromBlockExplosion(crystalDamage);
        return withBlockExplosion(credit == null ? NO_PLAYER : credit, dragonDamage, hurt);
    }

    private static final class BlockExplosion {
        final DiceKillCredit killer;
        DamageSource source;

        BlockExplosion(DiceKillCredit killer, DamageSource source) {
            this.killer = killer;
            this.source = source;
        }
    }
}
