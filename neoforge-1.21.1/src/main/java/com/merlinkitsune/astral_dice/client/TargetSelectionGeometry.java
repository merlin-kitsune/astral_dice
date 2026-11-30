package com.merlinkitsune.astral_dice.client;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Vector3d;

final class TargetSelectionGeometry {
    private TargetSelectionGeometry() {
    }

    record Ray(Vec3 eye, Vec3 end, double limitSquared, AABB searchBox) {
        static Ray clipped(Vec3 eye, Vec3 look, double radius, Vec3 obstruction, AABB playerBox) {
            double limitSquared = radius * radius;
            if (obstruction != null) {
                double obstructionSquared = eye.distanceToSqr(obstruction);
                if (Double.isFinite(obstructionSquared)) {
                    limitSquared = Math.min(limitSquared, obstructionSquared);
                }
            }
            Vec3 offset = look.scale(Math.sqrt(limitSquared));
            Vec3 end = eye.add(offset);
            AABB search = playerBox == null ? new AABB(eye, end) : playerBox.expandTowards(offset);
            return new Ray(eye, end, limitSquared, search.inflate(1.5D));
        }
    }

    static AABB modelProbeBounds(AABB cullingBounds) {
        // Leave a full body size around the culling box for extended limbs and animations.
        double margin = Math.max(1.5D, Math.max(cullingBounds.getXsize(),
                Math.max(cullingBounds.getYsize(), cullingBounds.getZsize())));
        return cullingBounds.inflate(margin);
    }

    /** 外框可位于子世界，射线和命中距离都使用世界坐标。 */
    record Frame(AABB box, Matrix4d frameToWorld) {
        double hitDistanceSquared(Vec3 eye, Vec3 end) {
            Vec3 frameEye = eye;
            Vec3 frameEnd = end;
            if (frameToWorld != null) {
                Matrix4d worldToFrame = frameToWorld.invertAffine(new Matrix4d());
                frameEye = transform(worldToFrame, eye);
                frameEnd = transform(worldToFrame, end);
            }

            // AABB.clip requires an entry from outside the box.
            if (box.contains(frameEye)) return 0.0D;
            Vec3 hit = box.clip(frameEye, frameEnd).orElse(null);
            if (hit == null) return Double.POSITIVE_INFINITY;
            return eye.distanceToSqr(frameToWorld == null ? hit : transform(frameToWorld, hit));
        }

        Matrix4f cameraRelativePose(Vec3 camera, Vec3 center) {
            // Rebase in double precision before handing off the matrix to the renderer.
            return new Matrix4f(new Matrix4d().translation(-camera.x, -camera.y, -camera.z)
                    .mul(frameToWorld).translate(center.x, center.y, center.z));
        }

        private static Vec3 transform(Matrix4d matrix, Vec3 point) {
            Vector3d result = matrix.transformPosition(new Vector3d(point.x, point.y, point.z));
            return new Vec3(result.x, result.y, result.z);
        }
    }
}
