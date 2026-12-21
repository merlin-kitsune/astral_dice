package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.astral_dice.item.sign.LukaRide;
import com.merlinkitsune.astral_dice.item.sign.LukaSkill;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Single-seat motorcycle. The controlling client uses vanilla vehicle movement packets. */
public abstract class AbstractMotorcycle extends Entity {
    protected static final EntityDataAccessor<Boolean> UNIFORM =
            SynchedEntityData.defineId(AbstractMotorcycle.class, EntityDataSerializers.BOOLEAN);

    protected static final EntityDataAccessor<Boolean> SKILL_RIDE =
            SynchedEntityData.defineId(AbstractMotorcycle.class, EntityDataSerializers.BOOLEAN);
    private LukaRide ride;

    // One wheel revolution on the exported 6.25 px tyres, in blocks.
    public static final float TYRE_RADIUS = 6.25F / 16;
    private static final double HALF_WHEELBASE = 12.75 / 16;
    private static final double CIRCUMFERENCE = 2 * Math.PI * TYRE_RADIUS;
    private boolean climbing;
    private float previousPitch, pitch;
    private float previousLift, lift;
    private static final double MAX_SPEED = CIRCUMFERENCE / 8;
    public static final double SEAT_HEIGHT = 0.22;
    private static final float TURN_DEGREES = 4;
    private double speed;
    private Vec3 previousPosition;
    private double turns;
    private double turnDelta;
    private float aiForward;
    private float aiStrafe;
    private long aiSteerUntil;

    protected AbstractMotorcycle(EntityType<?> type, Level level) {
        super(type, level);
    }

    public final void bindRide(LukaRide ride) {
        this.ride = ride;
        entityData.set(SKILL_RIDE, true);
    }

    public final LukaRide activeRide() {
        return ride;
    }

    public final void setAiSteering(float forward, float strafe, long untilTick) {
        aiForward = Float.isFinite(forward) ? Mth.clamp(forward, -1.0F, 1.0F) : 0.0F;
        aiStrafe = Float.isFinite(strafe) ? Mth.clamp(strafe, -1.0F, 1.0F) : 0.0F;
        aiSteerUntil = untilTick;
    }

    public final boolean isSkillRide() {
        return entityData.get(SKILL_RIDE);
    }

    public final AABB seatedBox(LivingEntity rider) {
        return rider.getBoundingBox().move(position().subtract(rider.position()).add(0, SEAT_HEIGHT, 0));
    }

    @Override
    public boolean shouldBeSaved() {
        return !isSkillRide() && super.shouldBeSaved();
    }

    public final boolean uniform() {
        return entityData.get(UNIFORM);
    }

    @Override
    public boolean isPickable() {
        return isAlive();
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity living ? living : null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (isVehicle()) return false;
        if (isSkillRide()) {
            return passenger instanceof LivingEntity living && ride != null && ride.owns(living);
        }
        return passenger instanceof Player;
    }

    protected final InteractionResult board(Player player) {
        if (isSkillRide() || player.isSecondaryUseActive() || !isAlive() || !canAddPassenger(player)) return InteractionResult.PASS;
        return level().isClientSide() || player.startRiding(this) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        if (passenger.getVehicle() == this) {
            // Match the eye height of the tucked rider, not vanilla's upright seated pose.
            move.accept(passenger, getX(), getY() + SEAT_HEIGHT, getZ());
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        double yaw = Math.toRadians(getYRot());
        double dx = Math.cos(yaw);
        double dz = Math.sin(yaw);
        // A block centre can round back into the vehicle on a diagonal. Try the precise
        // side offset as well and validate a scaled player's full standing box.
        double separation = (getBbWidth() + passenger.getBbWidth()) * 0.5 + 0.1;
        double radius = Math.max(1.35, separation / Math.max(Math.abs(dx), Math.abs(dz)));
        for (int side : new int[] {1, -1}) {
            double x = getX() + side * radius * dx;
            double z = getZ() + side * radius * dz;
            BlockPos spot = BlockPos.containing(x, getY(), z);
            Vec3 safe = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), spot, true);
            if (safe == null) continue;
            for (Vec3 candidate : new Vec3[] {safe, new Vec3(x, safe.y, z)}) {
                AABB box = passenger.getDimensions(Pose.STANDING).makeBoundingBox(candidate);
                if (!box.intersects(getBoundingBox()) && level().getWorldBorder().isWithinBounds(box)
                        && level().noCollision(passenger, box)
                        // The vanilla helper checked only the centre block. Include neighbouring
                        // fire or lava and the surface under the rider's full footprint.
                        && level().getBlockStates(box.deflate(1.0E-6).expandTowards(0, -0.01, 0))
                                .noneMatch(passenger.getType()::isBlockDangerous)) return candidate;
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        if (ride != null && type == MoverType.PLAYER && level() instanceof ServerLevel server) {
            ride.beforePlayerMove(server, this);
        }
        super.move(type, movement);
    }

    // Vanilla handles the actual step, including partial shapes.
    @Override
    public final float maxUpStep() {
        return 1.0F;
    }

    // The bike's short collision box does not cover the rider. Find the top of
    // the tread under the next footprint and check the rider's swept head space.
    private double riderRise(double dx, double dz, double fall) {
        AABB box = getBoundingBox();
        if (!onGround()) {
            // Vanilla resolves the fall before horizontal travel. Use its landing
            // height so a floor below the rider cannot act as a ceiling.
            for (var shape : level().getBlockCollisions(this, box.expandTowards(0, fall, 0))) {
                fall = shape.collide(Direction.Axis.Y, box, fall);
            }
            return fall;
        }
        AABB next = box.move(dx, 0, dz);
        AABB raised = next.move(0, maxUpStep(), 0);
        double descent = -maxUpStep();
        for (var shape : level().getBlockCollisions(this, next)) {
            descent = shape.collide(Direction.Axis.Y, raised, descent);
        }
        return maxUpStep() + descent;
    }

    private boolean hasHeadroom(LivingEntity rider, double dx, double dz, double rise) {
        double half = rider.getBbWidth() * 0.5;
        double eye = getY() + SEAT_HEIGHT + rider.getEyeHeight();
        AABB head = new AABB(getX() - half, eye - 0.1, getZ() - half,
                getX() + half, eye + 0.1, getZ() + half);
        // Braking only cancels horizontal travel. Compare both alternatives at
        // the same height after the unavoidable fall, before any optional step.
        if (rise < 0) head = head.move(0, rise, 0);
        AABB sweep = head.expandTowards(dx, Math.max(0, rise), dz);
        double delta = 0;
        for (var shape : level().getBlockCollisions(rider, sweep)) {
            // Never enter a new obstruction. If blocks were placed around
            // the rider, count the combined overlap so seams cannot trap them.
            for (AABB part : shape.toAabbs()) {
                if (!part.intersects(sweep)) continue;
                if (rise > 0 || !part.intersects(head)) return false;
                delta += overlap(part, head.move(dx, 0, dz)) - overlap(part, head);
            }
        }
        return delta <= 1.0E-8;
    }

    private static double overlap(AABB part, AABB head) {
        if (!part.intersects(head)) return 0;
        AABB b = part.intersect(head);
        return (b.maxX - b.minX) * (b.maxY - b.minY) * (b.maxZ - b.minZ);
    }

    // Use actual collision shapes, including the portions of fences and walls
    // protruding above their own block cells. The leading tyre can be either end.
    private double barrier(double dx, double dz, double length, double rise) {
        Vec3 from = position().add(0, maxUpStep() + rise + 1.0E-4, 0);
        Vec3 to = from.add(dx * length, 0, dz * length);
        double nearest = length;
        for (var shape : level().getBlockCollisions(this, new AABB(from, to).inflate(1.0E-5))) {
            var hit = shape.clip(from, to, BlockPos.ZERO);
            if (hit != null && !hit.isInside()) nearest = Math.min(nearest, hit.getLocation().distanceTo(from));
        }
        return nearest;
    }

    private double clearTravel(double dx, double dz) {
        if (speed == 0 || !onGround()) return speed;
        double reach = HALF_WHEELBASE + TYRE_RADIUS;
        double length = reach + Math.abs(speed);
        if (speed < 0) { dx = -dx; dz = -dz; }
        double stop = barrier(dx, dz, length, 0);
        if (stop < length) {
            // An upper stair tread can raise the bike before the wheel meets
            // the next riser, even when the short collider has not reached it.
            double tread = surface(dx * (stop - 0.001), dz * (stop - 0.001));
            if (tread > 0) stop = barrier(dx, dz, length, tread);
        }
        return Math.copySign(Math.max(0, stop - reach), speed);
    }

    // Sample the track once per client tick, not per mesh or texture pass.
    // Use the same interpolated axle pose for the motorcycle and all rider skins.
    private double surface(double dx, double dz) {
        Vec3 axle = position().add(dx, 0, dz);
        // Shape clipping advances slightly along the ray before its inside test.
        // Leave clearance so the top of a full step is still reported as a hit.
        var hit = level().clip(new ClipContext(axle.add(0, maxUpStep() + 0.03125, 0), axle.add(0, -2.01, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        // A missing surface must not outrank the lower road under the other
        // edge of a tyre. Treating air as ground would pitch the nose uphill.
        if (hit.getType() == HitResult.Type.MISS || hit.isInside()) return Double.NEGATIVE_INFINITY;
        double height = hit.getLocation().y - getY();
        return height <= maxUpStep() + 1.0E-5 ? height : Double.NEGATIVE_INFINITY;
    }

    private double tyreSupport(double dx, double dz) {
        // Let the leading edge meet the riser before the axle crosses it. Check
        // the inner edge as well so a tyre clearing the lip still has support.
        double outer = HALF_WHEELBASE + TYRE_RADIUS, inner = HALF_WHEELBASE - TYRE_RADIUS;
        return Math.max(surface(dx * outer, dz * outer), surface(dx * inner, dz * inner));
    }

    // As the chassis pitches, its horizontal reach shrinks. If a tread is
    // still beyond the raised tyre, rest it against the riser instead of
    // snapping it up to a tread it cannot yet reach. Keep the lower axle planted.
    private double approachSine(double dx, double dz, double height, double sine) {
        double reach = HALF_WHEELBASE + TYRE_RADIUS;
        Vec3 start = position().add(0, height - 1.0E-4, 0);
        var hit = level().clip(new ClipContext(start, start.add(dx * reach, 0, dz * reach),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() == HitResult.Type.MISS || hit.isInside()) return sine;
        double cosine = Math.max(0, (hit.getLocation().distanceTo(start) - TYRE_RADIUS) / HALF_WHEELBASE);
        double limit = Math.sqrt(Math.max(0, 1 - cosine * cosine));
        if (limit >= sine) return sine;
        // A shorter tread can already support the axle below a higher riser.
        double projected = HALF_WHEELBASE * cosine;
        double tread = surface(dx * projected, dz * projected);
        return Math.min(sine, Math.max(limit, tread / (2 * HALF_WHEELBASE)));
    }

    private void sampleSlope() {
        previousPitch = pitch;
        previousLift = lift;
        // Parked bikes keep their pose. Recheck stationary terrain periodically.
        if (!isVehicle() && position().equals(previousPosition) && tickCount % 5 != 0) {
            return;
        }
        float target = 0;
        lift = 0;
        double yaw = Math.toRadians(getYRot());
        double x = -Math.sin(yaw), z = Math.cos(yaw);
        double front = tyreSupport(x, z), rear = tyreSupport(-x, -z);
        climbing = front > 0.01 && front > rear && Double.isFinite(rear);
        // Do not lower the whole vehicle into an isolated ridge or a drop.
        if (!Double.isFinite(front) || !Double.isFinite(rear) || Math.max(front, rear) < -0.01) {
            target = pitch * 0.8F;
            lift = previousLift * 0.8F;
        } else if (Math.min(front, rear) <= 0.01) {
            // The axle separation is fixed in model space. Its vertical component is L sin(pitch).
            double sine = Mth.clamp((front - rear) / (HALF_WHEELBASE * 2), -Math.sqrt(0.5), Math.sqrt(0.5));
            if (front > 0 && rear == 0) {
                sine = approachSine(x, z, front, sine);
                front = 2 * HALF_WHEELBASE * sine;
            } else if (rear > 0 && front == 0) {
                sine = -approachSine(-x, -z, rear, -sine);
                rear = -2 * HALF_WHEELBASE * sine;
            }
            target = (float)Math.asin(sine);
            // The wheelbase cannot span two full rises at a 45 degree pitch.
            // Keep the leading tyre clear of the upper step.
            double midpoint = (front + rear) * 0.5;
            double upper = Math.max(front, rear) - HALF_WHEELBASE * Math.abs(sine);
            lift = Mth.clamp((float)Math.max(midpoint, upper), -0.5F, 0.5F);
        }
        pitch += (target - pitch) * 0.55F;
        if (Math.abs(pitch) < 0.001F) pitch = 0;
    }

    public final float slopePitch(float partial) {
        return Mth.lerp(partial, previousPitch, pitch);
    }

    public final float slopeLift(float partial) {
        return Mth.lerp(partial, previousLift, lift);
    }

    protected final void rideTickFromInput(boolean authoritative) {
        if (authoritative) {
            LivingEntity driver = getControllingPassenger();
            float throttle = 0;
            if (driver instanceof Player player) {
                throttle = Mth.clamp(player.zza, -1, 1);
                setYRot(getYRot() - Mth.clamp(player.xxa, -1, 1) * TURN_DEGREES);
            } else if (driver != null && !level().isClientSide()) {
                float turn = 0;
                if (level().getGameTime() <= aiSteerUntil) {
                    throttle = aiForward;
                    turn = aiStrafe;
                }
                setYRot(getYRot() - turn * TURN_DEGREES);
                driver.setYRot(getYRot());
                driver.setYHeadRot(getYRot());
                driver.yBodyRot = getYRot();
            }
            double limit = MAX_SPEED;
            if (isSkillRide()) {
                // Vanilla dampens forward input even at full throttle.
                if (throttle >= 0.97F) throttle = 1;
                limit = (climbing && onGround() && throttle > 0 ? LukaSkill.CLIMB_SPEED : LukaSkill.SPEED) / 20.0;
            }
            double target = throttle * (throttle < 0 ? limit * 0.45 : limit);
            speed += Mth.clamp(target - speed, -0.04, 0.04);
            if (speed > limit) speed = limit;
            double yaw = Math.toRadians(getYRot());
            double fall = isNoGravity() ? 0 : Math.max(-3, getDeltaMovement().y - 0.08);
            double dx = -Math.sin(yaw), dz = Math.cos(yaw);
            speed = clearTravel(dx, dz);
            if (driver != null && speed != 0) {
                double rise = riderRise(dx * speed, dz * speed, fall);
                if (isSkillRide() && speed > LukaSkill.CLIMB_SPEED / 20.0 && rise > 1.0E-5) {
                    speed = LukaSkill.CLIMB_SPEED / 20.0;
                    rise = riderRise(dx * speed, dz * speed, fall);
                }
                if (!hasHeadroom(driver, dx * speed, dz * speed, rise)) speed = 0;
            }
            setDeltaMovement(dx * speed, fall, dz * speed);
            move(MoverType.SELF, getDeltaMovement());
            if (horizontalCollision || driver == null) speed = 0;
            if (verticalCollision) setDeltaMovement(getDeltaMovement().multiply(1, 0, 1));
        } else {
            speed = 0;
            setDeltaMovement(Vec3.ZERO);
        }
        if (level() instanceof ServerLevel server && isSkillRide()) {
            // A player autosave can include its root vehicle even when shouldBeSaved is false.
            if (ride == null) discard();
            else ride.tick(server, this);
        }
        if (level().isClientSide()) {
            sampleSlope();
            // Integrate rendered travel, including interpolation for remote drivers. Ignore teleports.
            turns = (turns + turnDelta) % 1;
            turnDelta = 0;
            if (previousPosition != null) {
                Vec3 travel = position().subtract(previousPosition);
                if (travel.horizontalDistanceSqr() < 1) {
                    double yaw = Math.toRadians(getYRot());
                    turnDelta = (travel.z * Math.cos(yaw) - travel.x * Math.sin(yaw)) / CIRCUMFERENCE;
                }
            }
            previousPosition = position();
        }
    }

    public final float wheelPhase(float partialTick) {
        double phase = turns + turnDelta * partialTick;
        return (float)(phase - Math.floor(phase));
    }
}
