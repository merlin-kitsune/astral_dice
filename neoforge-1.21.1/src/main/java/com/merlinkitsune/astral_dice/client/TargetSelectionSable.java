package com.merlinkitsune.astral_dice.client;

import dev.ryanhcode.sable.companion.ClientSubLevelAccess;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.LevelPoseProviderExtension;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;

/** 只有在支持的 Sable 版本已装载时才调用。 */
final class TargetSelectionSable {
    private TargetSelectionSable() {
    }

    static TargetSelectionGeometry.Ray ray(LocalPlayer player, Camera camera, float partialTick, double radius) {
        Level level = player.level();
        SableCompanion sable = SableCompanion.INSTANCE;

        Vec3 eye = sable.getEyePositionInterpolated(player, partialTick);
        Vec3 look = player.getViewVector(partialTick);
        if (camera.getEntity() == player && !camera.isDetached()) {
            eye = camera.getPosition();
            var direction = camera.getLookVector();
            look = new Vec3(direction.x(), direction.y(), direction.z());
        }

        SubLevelAccess containingEye = sable.getContaining(level, eye);
        if (containingEye != null) {
            Pose3dc pose = poseFor(containingEye, partialTick);
            eye = pose.transformPosition(eye);
            look = pose.transformNormal(look);
        }
        look = look.normalize();

        ClipContext clip = new ClipContext(eye, eye.add(look.scale(radius)),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player);
        BlockHitResult blockHit = clipAtRenderPose(level, clip, partialTick);
        Vec3 obstruction = null;
        if (blockHit.getType() != HitResult.Type.MISS) {
            obstruction = blockHit.getLocation();
            SubLevelAccess containingHit = sable.getContaining(level, blockHit.getBlockPos());
            if (containingHit != null) {
                obstruction = poseFor(containingHit, partialTick).transformPosition(obstruction);
            }
        }
        return TargetSelectionGeometry.Ray.clipped(eye, look, radius, obstruction, null);
    }

    static TargetSelectionGeometry.Frame frame(LivingEntity entity, AABB box, float partialTick) {
        SableCompanion sable = SableCompanion.INSTANCE;
        SubLevelAccess containing = sable.getContaining(entity);
        if (containing != null) {
            Matrix4d plotToWorld = poseFor(containing, partialTick).bakeIntoMatrix(new Matrix4d());
            return new TargetSelectionGeometry.Frame(box, plotToWorld);
        }
        // Sable's LevelRenderer interpolates tracked, non-passenger entities in the ship's space.
        if (!entity.isPassenger() && sable.getTrackingSubLevel(entity) instanceof ClientSubLevelAccess tracking) {
            Vec3 previous = new Vec3(entity.xOld, entity.yOld, entity.zOld);
            Vec3 current = entity.position();
            Vec3 localPrevious = tracking.lastPose().transformPositionInverse(previous);
            Vec3 localCurrent = tracking.logicalPose().transformPositionInverse(current);
            Vec3 renderPosition = tracking.renderPose(partialTick)
                    .transformPosition(localPrevious.lerp(localCurrent, partialTick));
            box = box.move(renderPosition.subtract(previous.lerp(current, partialTick)));
        }
        return new TargetSelectionGeometry.Frame(box, null);
    }

    private static BlockHitResult clipAtRenderPose(Level level, ClipContext clip, float partialTick) {
        if (!(level instanceof LevelPoseProviderExtension poses)) return level.clip(clip);
        poses.sable$pushPoseSupplier(subLevel -> poseFor((SubLevelAccess) subLevel, partialTick));
        try {
            return level.clip(clip);
        } finally {
            poses.sable$popPoseSupplier();
        }
    }

    private static Pose3dc poseFor(SubLevelAccess subLevel, float partialTick) {
        return subLevel instanceof ClientSubLevelAccess client
                ? client.renderPose(partialTick) : subLevel.logicalPose();
    }
}
