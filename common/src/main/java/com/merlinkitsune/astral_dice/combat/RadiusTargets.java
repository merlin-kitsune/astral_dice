package com.merlinkitsune.astral_dice.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Predicate;

/** Spatial queries for gameplay ranges, measured in three-dimensional block units. */
public final class RadiusTargets {
    private RadiusTargets() {
    }

    public static <T extends Entity> List<T> find(Level level, Class<T> type, Vec3 center,
                                                  double radius, Predicate<? super T> eligible) {
        double radiusSquared = radius * radius;
        // Include candidates whose bounding boxes start precisely at the radius boundary.
        AABB search = new AABB(center, center).inflate(radius + 1.0E-6D);
        return level.getEntitiesOfClass(type, search, target ->
                target.position().distanceToSqr(center) <= radiusSquared && eligible.test(target));
    }
}
