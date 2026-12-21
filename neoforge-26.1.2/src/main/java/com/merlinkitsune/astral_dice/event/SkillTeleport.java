package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.chip.WarpEngineChipItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SkillTeleport {
    private SkillTeleport() {}

    public static boolean move(ServerPlayer player, ServerLevel destination, Vec3 landing, boolean showEffects) {
        return move(player, destination, landing, showEffects, WarpEngineChipItem.isEquipped(player));
    }

    /** Death-triggered teleports use the chip eligibility at the time of death. */
    public static boolean move(ServerPlayer player, ServerLevel destination, Vec3 landing, boolean showEffects,
                               boolean warpEligible) {
        if (ClaudeBanEffect.banned(player)) return false;
        ServerLevel origin = (ServerLevel) player.level();
        Vec3 start = player.position();
        player.stopRiding();
        WarpEngineChipItem.duringSkillTeleport(player, () -> {
            if (origin == destination) {
                player.teleportTo(landing.x, landing.y, landing.z);
            } else {
                player.teleportTo(destination, landing.x, landing.y, landing.z,
                            java.util.Set.of(), player.getYRot(), player.getXRot(), false);
            }
        });
        if (player.level() != destination || player.position().distanceToSqr(landing) > 1.0E-6D) return false;

        player.resetFallDistance();
        if (showEffects) {
            EnderDiceHandler.playTeleportEffectAt(origin, start);
            EnderDiceHandler.playTeleportEffectAt(destination, player.position());
        }
        WarpEngineChipItem.onSkillTeleport(player, warpEligible);
        return true;
    }

    public static boolean moveActor(LivingEntity actor, ServerLevel level, Vec3 landing) {
        return moveActor(actor, level, landing, true);
    }

    public static boolean moveActor(LivingEntity actor, ServerLevel level, Vec3 landing, boolean showEffects) {
        if (landing == null || actor.level() != level || ClaudeBanEffect.banned(actor)
                || actor.isPassenger() || actor.isVehicle()) return false;
        Vec3 start = actor.position();
        actor.teleportTo(landing.x, landing.y, landing.z);
        if (actor.level() != level || actor.position().distanceToSqr(landing) > 1.0E-6D) return false;
        actor.resetFallDistance();
        if (showEffects) {
            EnderDiceHandler.playTeleportEffectAt(level, start);
            EnderDiceHandler.playTeleportEffectAt(level, actor.position());
        }
        return true;
    }

    public static Vec3 findLanding(ServerLevel level, ServerPlayer player, LivingEntity target, int radius) {
        return findLanding(level, (LivingEntity) player, target, radius);
    }

    public static Vec3 findLanding(ServerLevel level, LivingEntity player, LivingEntity target, int radius) {
        BlockPos center = target.blockPosition();
        var border = level.getWorldBorder();
        Vec3 best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (BlockPos feet : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            Vec3 point = Vec3.atBottomCenterOf(feet);
            double distance = target.distanceToSqr(point);
            if (distance > radius * radius || distance >= bestDistance) continue;
            if (!level.isLoaded(feet)) continue;
            if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()) continue;

            BlockPos floorPos = feet.below();
            var floor = level.getBlockState(floorPos);
            if (!floor.isFaceSturdy(level, floorPos, Direction.UP) || !floor.getFluidState().isEmpty()
                    || floor.is(Blocks.MAGMA_BLOCK) || floor.is(Blocks.CACTUS)
                    || floor.is(Blocks.CAMPFIRE) || floor.is(Blocks.SOUL_CAMPFIRE)) continue;

            AABB bounds = player.getDimensions(Pose.STANDING).makeBoundingBox(point);
            if (bounds.minX < border.getMinX() || bounds.maxX > border.getMaxX()
                    || bounds.minZ < border.getMinZ() || bounds.maxZ > border.getMaxZ()) continue;
            if (bounds.intersects(target.getBoundingBox()) || level.containsAnyLiquid(bounds)
                    || !level.noCollision(player, bounds)) continue;
            best = point;
            bestDistance = distance;
        }
        return best;
    }
}
