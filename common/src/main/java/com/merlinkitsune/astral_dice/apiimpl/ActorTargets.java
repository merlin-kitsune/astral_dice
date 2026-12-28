package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.starengine.api.astral.EntityActions.Ability;
import com.merlinkitsune.starengine.api.astral.EntityActions.Aim;
import com.merlinkitsune.starengine.api.astral.EntityActions.Reason;
import com.merlinkitsune.starengine.api.astral.EntityActions.Target;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.target.SelectorTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Server validation for explicit targets. Never changes the actor's look vector or attack memories. */
public final class ActorTargets {
    private ActorTargets() {}

    public static boolean mayDamage(LivingEntity actor, LivingEntity target) {
        if (actor == target || !ActorAuthority.live(actor) || !ActorAuthority.live(target)
                || actor.level() != target.level() || PartyRelations.isSameTeam(actor, target)) return false;
        var principal = PartyRelations.principalId(target);
        if (principal == null) return true;
        return actor instanceof Player player ? TeamTargets.mayHarmPrincipal(player, target, principal)
                : TeamTargets.companionMayHarm(actor, target, principal);
    }

    public static boolean delayedHit(LivingEntity actor, LivingEntity target) {
        return mayDamage(actor, target)
                && SelectorTargets.matchesEntity(TargetType.CREATURE, actor, target, false);
    }

    public static boolean matches(TargetType type, LivingEntity actor, LivingEntity target, boolean self) {
        if (!ActorAuthority.live(target) || actor.level() != target.level()
                || !SelectorTargets.matchesEntity(type, actor, target, self)) return false;
        return switch (type) {
            case CREATURE_OR_RIVAL, ENEMY_OR_RIVAL, ENEMY, CREATURE -> mayDamage(actor, target);
            default -> true;
        };
    }

    public static Reason check(LivingEntity actor, Target target, Ability ability) {
        if (target == null) return Reason.TARGET_REQUIRED;
        if (ability.aim() == Aim.SELF) {
            return target.block() == null && (target.entity() == null || target.entity() == actor)
                    ? Reason.READY : Reason.INVALID_TARGET;
        }
        if (ability.aim() == Aim.BLOCK) return block(actor, target, ability.range());
        if (target.block() != null) return Reason.INVALID_TARGET;
        LivingEntity other = target.entity();
        if (other == null) {
            if (!ability.allowSelf()) return Reason.TARGET_REQUIRED;
            other = actor;
        }
        if (!matches(ability.selector().orElseThrow(), actor, other, ability.allowSelf())) return Reason.INVALID_TARGET;
        if (actor.distanceToSqr(other) > ability.range() * ability.range()) return Reason.OUT_OF_RANGE;
        return actor == other || actor.hasLineOfSight(other) ? Reason.READY : Reason.OBSTRUCTED;
    }

    /** A throw uses a surface, not a block placement. Retain world protection and line of sight.
     * The skill verifies the surface height, clearance and every secondary destination. */
    static Reason throwSite(LivingEntity actor, Target target, double min, double max) {
        if (target.block() == null || target.face() != net.minecraft.core.Direction.UP) return Reason.INVALID_TARGET;
        ServerPlayer owner = ActorAuthority.owner(actor);
        var level = actor.level();
        var pos = target.block();
        var center = Vec3.atCenterOf(pos);
        double distance = Math.hypot(center.x - actor.getX(), center.z - actor.getZ());
        if (distance < min || distance > max || Math.abs(center.y - actor.getY()) > 9) return Reason.OUT_OF_RANGE;
        if (owner == null || !level.isInWorldBounds(pos) || !level.isInWorldBounds(pos.above())
                || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.mayInteract(owner, pos) || !level.mayInteract(owner, pos.above())) return Reason.INVALID_TARGET;
        return Reason.READY;
    }

    private static Reason block(LivingEntity actor, Target target, double range) {
        if (target.block() == null) return target.entity() == null ? Reason.TARGET_REQUIRED : Reason.INVALID_TARGET;
        ServerPlayer owner = ActorAuthority.owner(actor);
        var level = actor.level();
        if (owner == null || owner.level() != level || !owner.mayBuild()) return Reason.REJECTED;
        BlockPos clicked = target.block();
        BlockPos dest = clicked.relative(target.face());
        Vec3 eye = actor.getEyePosition();
        Vec3 normal = Vec3.atCenterOf(dest).subtract(Vec3.atCenterOf(clicked));
        // Reject a distant packet before reading any block state, including on a chunk boundary.
        if (eye.distanceToSqr(Vec3.atCenterOf(clicked)) > (range + 2) * (range + 2)) return Reason.OUT_OF_RANGE;
        if (!level.isInWorldBounds(clicked) || !level.isInWorldBounds(dest)
                || !level.hasChunkAt(clicked) || !level.hasChunkAt(dest)
                || !level.getWorldBorder().isWithinBounds(clicked) || !level.getWorldBorder().isWithinBounds(dest)
                || !level.mayInteract(owner, clicked) || !level.mayInteract(owner, dest)
                || !level.getBlockState(dest).canBeReplaced()) return Reason.INVALID_TARGET;
        // Use the actual shape, including low slabs and paths, and verify the first hit on the server.
        var shape = level.getBlockState(clicked).getShape(level, clicked,
                net.minecraft.world.phys.shapes.CollisionContext.of(actor));
        boolean tooFar = false;
        for (var part : shape.toAabbs()) {
            double x = facePoint(part.minX, part.maxX, normal.x);
            double y = facePoint(part.minY, part.maxY, normal.y);
            double z = facePoint(part.minZ, part.maxZ, normal.z);
            var end = new Vec3(clicked.getX() + x, clicked.getY() + y, clicked.getZ() + z);
            var hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, actor));
            if (hit.getType() != HitResult.Type.BLOCK || !clicked.equals(hit.getBlockPos())
                    || hit.getDirection() != target.face()) continue;
            if (eye.distanceToSqr(hit.getLocation()) <= range * range) return Reason.READY;
            tooFar = true;
        }
        return tooFar ? Reason.OUT_OF_RANGE : Reason.OBSTRUCTED;
    }

    static double facePoint(double min, double max, double normal) {
        // Projecting a fence's raised edge into the neighbouring cell would miss the source voxel.
        if (min < 1.0D && max > 0.0D) {
            min = Math.max(0.0D, min);
            max = Math.min(1.0D, max);
        }
        double inset = Math.min(0.001D, (max - min) / 2);
        return normal == 0 ? (min + max) / 2 : normal < 0 ? min + inset : max - inset;
    }
}
