package com.merlinkitsune.astral_dice.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

/** The falling projectile and the actual impact both aim below airborne targets. */
public final class OrbitalImpact {
    private static final int SCAN_DEPTH = 16;

    private OrbitalImpact() {}

    public static Vec3 surface(BlockGetter level, Vec3 feet) {
        int x = Mth.floor(feet.x);
        int z = Mth.floor(feet.z);
        int start = Mth.floor(feet.y + .001D);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = start; y >= start - SCAN_DEPTH; y--) {
            var state = level.getBlockState(pos.set(x, y, z));
            if (!state.isAir() && state.blocksMotion()) return new Vec3(feet.x, y + 1.0, feet.z);
        }
        return feet;
    }
}
