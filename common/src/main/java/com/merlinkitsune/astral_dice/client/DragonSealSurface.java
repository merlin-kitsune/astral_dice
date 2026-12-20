package com.merlinkitsune.astral_dice.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cache the collision tops beneath the seal. Moving its UV window needs no per-frame block queries. */
record DragonSealSurface(BlockPos origin, List<Top> tops) {
    record Top(double x0, double z0, double x1, double z1, double y) {}

    boolean covers(Vec3 position) {
        return origin.equals(BlockPos.containing(position));
    }

    static DragonSealSurface sample(ClientLevel level, Vec3 center, int radius) {
        BlockPos origin = BlockPos.containing(center);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // A flying target over a void has no supporting surface. Keep the whole seal at its feet.
        boolean supported = false;
        for (int dy = 0; dy >= -3; dy--) {
            cursor.set(origin.getX(), origin.getY() + dy, origin.getZ());
            if (level.isLoaded(cursor) && !level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty()) {
                supported = true;
                break;
            }
        }
        if (!supported) return new DragonSealSurface(origin, List.of());
        List<Top> tops = new ArrayList<>();
        // One extra cell accommodates interpolation across a block edge.
        int extent = radius + 1;
        for (int dx = -extent; dx <= extent; dx++) {
            for (int dz = -extent; dz <= extent; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                for (int dy = 0; dy >= -3; dy--) {
                    int y = origin.getY() + dy;
                    cursor.set(x, y, z);
                    if (!level.isLoaded(cursor)) continue;
                    VoxelShape shape = level.getBlockState(cursor).getCollisionShape(level, cursor);
                    if (shape.isEmpty()) continue;
                    shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                            tops.add(new Top(x + minX, z + minZ, x + maxX, z + maxZ, y + maxY)));
                    break;
                }
            }
        }
        return new DragonSealSurface(origin, List.copyOf(tops));
    }
}
