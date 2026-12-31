package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.entity.AbstractMotorcycle;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.entity.MotorcycleEntity;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.starengine.combat.CreatureTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.UUID;

/** Server-only cast state, owned by one temporary motorcycle. */
public final class LukaRide {
    // A forced dismount can detach the rider before the lock machine runs. Keep only
    // the count until settlement, with no strong references to riders or vehicles.
    private static final Map<LivingEntity, Integer> PENDING_HITS = new WeakHashMap<>();
    private final UUID rider;
    private final int duration;
    private final int bonus;
    private final Set<UUID> credited = new HashSet<>();
    private Set<UUID> touching = new HashSet<>();
    private Set<UUID> next = new HashSet<>();
    // Accepted packet endpoints between two entity ticks. Bound work even during a long stall.
    private static final int MAX_PATH_STEPS = 20;
    private final ArrayDeque<Vec3> waypoints = new ArrayDeque<>();
    private boolean pathOverflow;
    private boolean overflowHazard;
    private Vec3 previous;
    private long endTick;
    private long lastMovementTick;
    private double spareTicks = 1;

    private LukaRide(LivingEntity riderEntity, ItemStack sign, ItemStack dice) {
        rider = riderEntity.getUUID();
        previous = riderEntity.position();
        lastMovementTick = riderEntity.level().getGameTime();
        var cards = DiceCardLoadout.read(dice);
        duration = LukaSkill.durationTicks(minimumSeconds(sign), cards.usedAttackCost(), cards.usedDefenseCost());
        bonus = damageBonus(sign);
        if (!(riderEntity instanceof Player)) {
            // Non-player riders cannot keep an idle skill motorcycle alive indefinitely.
            endTick = lastMovementTick + duration;
        }
    }

    public static int minimumSeconds(ItemStack sign) {
        return SignSkillUpgrade.LUKA_MIN_SECONDS.value(sign, LukaSkill.MIN_SECONDS);
    }

    public static int damageBonus(ItemStack sign) {
        return SignSkillUpgrade.LUKA_DAMAGE_BONUS.value(sign, 0);
    }

    public static boolean canStartOnLand(LivingEntity rider) {
        return rider != null && rider.isAlive() && !rider.isSpectator() && !ClaudeBanEffect.banned(rider)
                && !rider.isPassenger() && !rider.isVehicle() && rider.onGround()
                && !(rider instanceof Player player && player.getAbilities().flying)
                && !rider.isInWater() && !rider.isInLava();
    }

    /** Read-only placement check without spawning a motorcycle entity. */
    public static boolean canPlaceBike(LivingEntity rider) {
        if (rider == null || !(rider.level() instanceof ServerLevel level) || !canStartOnLand(rider)) return false;
        ItemStack dice = TemporaryCardUtil.findEquippedDice(rider);
        if (dice.isEmpty()) return false;
        AABB bikeBox = ModEntityTypes.MOTORCYCLE.get().getDimensions().makeBoundingBox(rider.position());
        AABB seatedBox = rider.getBoundingBox().move(0, AbstractMotorcycle.SEAT_HEIGHT, 0);
        return !touchesFluid(level, bikeBox, false)
                && level.noCollision(rider, bikeBox)
                && level.noCollision(rider, seatedBox)
                && level.getWorldBorder().isWithinBounds(bikeBox);
    }

    public static boolean start(LivingEntity rider, ItemStack sign) {
        if (rider == null || !(rider.level() instanceof ServerLevel level) || !canStartOnLand(rider)) return false;
        ItemStack dice = TemporaryCardUtil.findEquippedDice(rider);
        if (dice.isEmpty()) return false;
        var bike = new MotorcycleEntity(ModEntityTypes.MOTORCYCLE.get(), level);
        bike.setPos(rider.getX(), rider.getY(), rider.getZ());
        bike.setYRot(rider.getYRot());
        if (touchesFluid(level, bike.getBoundingBox(), false)
                || !level.noCollision(bike, bike.getBoundingBox()) || !level.noCollision(rider, bike.seatedBox(rider))
                || !level.getWorldBorder().isWithinBounds(bike.getBoundingBox())) return false;
        bike.bindRide(new LukaRide(rider, sign, dice));
        if (!level.addFreshEntity(bike)) return false;
        if (rider.startRiding(bike)) {
            PENDING_HITS.remove(rider);
            return true;
        }
        bike.discard();
        return false;
    }

    public boolean owns(LivingEntity entity) {
        return entity != null && rider.equals(entity.getUUID());
    }

    public static boolean isRiding(LivingEntity rider) {
        return rider != null && rider.getVehicle() instanceof AbstractMotorcycle bike && bike.isAlive() && bike.isSkillRide();
    }

    public static int remainingTicks(LivingEntity rider) {
        if (!isRiding(rider)) return 0;
        LukaRide ride = ((AbstractMotorcycle) rider.getVehicle()).activeRide();
        if (ride == null || !ride.owns(rider)) return 0;
        if (ride.endTick == 0L) return Math.max(1, ride.duration);
        long left = ride.endTick - rider.level().getGameTime();
        return left <= 0L ? 0 : (int) Math.min(Integer.MAX_VALUE, left);
    }

    public static void cancel(LivingEntity rider) {
        if (rider == null) return;
        if (rider instanceof Player player) {
            if (!LukaSkill.SIGN_ID.equals(BaseSignItem.getSignActiveLockSignId(player))) return;
            if (isRiding(player)) player.getVehicle().discard();
            BaseSignItem.tickSignActiveLock(player);
            return;
        }
        if (isRiding(rider)) rider.getVehicle().discard();
        LukaSignItem.clearTimer(rider);
        if (ActorSigns.isLockActive(rider, ModItems.LUKA_SIGN.get())) {
            ActorSigns.unlockLuka(rider);
        }
    }

    public static int takeHostileCount(LivingEntity rider) {
        if (rider == null) return 0;
        Integer count = PENDING_HITS.remove(rider);
        return count == null ? 0 : count;
    }

    public static void dismiss(LivingEntity rider) {
        if (rider == null) return;
        if (isRiding(rider)) rider.getVehicle().discard();
        LukaSignItem.clearTimer(rider);
    }

    private static boolean touchesFluid(ServerLevel level, AABB box, boolean lavaOnly) {
        // A shallow stream beside a dry slab can occupy the same block cell below the tyres.
        double bottom = box.minY + 1.0E-5;
        BlockPos min = BlockPos.containing(box.minX + 1.0E-5, bottom, box.minZ + 1.0E-5);
        BlockPos max = BlockPos.containing(box.maxX - 1.0E-5, box.maxY - 1.0E-5, box.maxZ - 1.0E-5);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            var fluid = level.getFluidState(pos);
            if (fluid.isEmpty() || (lavaOnly && !fluid.is(FluidTags.LAVA))) continue;
            if (pos.getY() + fluid.getHeight(level, pos) > bottom) return true;
        }
        return false;
    }

    private static boolean inHazard(ServerLevel level, AbstractMotorcycle bike, LivingEntity rider, Vec3 point) {
        Vec3 offset = point.subtract(bike.position());
        if (touchesFluid(level, bike.getBoundingBox().move(offset), true)) return true;
        double head = bike.seatedBox(rider).maxY + offset.y - 1.0E-4;
        BlockPos pos = BlockPos.containing(point.x, head, point.z);
        var fluid = level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && pos.getY() + fluid.getHeight(level, pos) >= head;
    }

    public void tick(ServerLevel level, AbstractMotorcycle bike) {
        LivingEntity riderEntity = bike.getControllingPassenger();
        boolean locked = riderEntity instanceof Player player
                ? LukaSkill.SIGN_ID.equals(BaseSignItem.getSignActiveLockSignId(player))
                : riderEntity != null && ActorSigns.isLockActive(riderEntity, ModItems.LUKA_SIGN.get());
        if (riderEntity == null || !owns(riderEntity) || !locked) {
            bike.discard();
            return;
        }
        long now = level.getGameTime();
        if (!riderEntity.isAlive() || riderEntity.isSpectator() || !SignEquipCheck.isEquipped(riderEntity, ModItems.LUKA_SIGN.get())
                || bike.isInLava() || riderEntity.isInLava()
                || (endTick != 0 && now >= endTick)) {
            cancel(riderEntity);
            return;
        }
        // Sample the accepted position *before* each subsequent vanilla vehicle move,
        // plus the final position here. A rejected packet can be rolled back after move().
        double available = Math.min(MAX_PATH_STEPS, spareTicks + now - lastMovementTick);
        while (!waypoints.isEmpty()) {
            Vec3 point = waypoints.removeFirst();
            if (inHazard(level, bike, riderEntity, point)) {
                cancel(riderEntity);
                return;
            }
            available = travel(level, bike, riderEntity, point, now, available);
            if (!bike.isAlive() || !riderEntity.isAlive() || riderEntity.getVehicle() != bike) return;
        }
        if (overflowHazard || inHazard(level, bike, riderEntity, bike.position())) {
            cancel(riderEntity);
            return;
        }
        startTimerIfMoved(bike.position(), now);
        if (pathOverflow) {
            // Never draw a straight collision path through points we could not retain.
            previous = bike.position();
            lastMovementTick = now;
            available = 0;
            pathOverflow = false;
            if (!touching.isEmpty()) collide(level, bike, riderEntity, previous, false);
        } else {
            available = travel(level, bike, riderEntity, bike.position(), now, available);
        }
        if (lastMovementTick == now) spareTicks = Math.min(1, available);
        if (endTick != 0 && riderEntity.getVehicle() == bike && riderEntity.isAlive()) {
            LukaSignItem.showTimer(riderEntity, (int) Math.max(1L, endTick - now));
        }
    }

    // A confirmed horizontal displacement starts the timer even if that path is
    // too long to sweep for impacts, or the rider returns to the starting point.
    private void startTimerIfMoved(Vec3 point, long now) {
        if (endTick == 0 && point.subtract(previous).horizontalDistanceSqr() > 1.0E-8) {
            endTick = now + duration;
        }
    }

    public void beforePlayerMove(ServerLevel level, AbstractMotorcycle bike) {
        Vec3 position = bike.position();
        Vec3 last = waypoints.isEmpty() ? previous : waypoints.getLast();
        if (position.equals(last)) return;
        startTimerIfMoved(position, level.getGameTime());
        if (waypoints.size() < MAX_PATH_STEPS - 1) {
            waypoints.addLast(position);
        } else {
            pathOverflow = true;
            LivingEntity riderEntity = bike.getControllingPassenger();
            if (!overflowHazard && riderEntity != null) overflowHazard = inHazard(level, bike, riderEntity, position);
        }
    }

    private double travel(ServerLevel level, AbstractMotorcycle bike, LivingEntity riderEntity, Vec3 to, long now, double available) {
        Vec3 from = previous;
        previous = to;
        Vec3 delta = to.subtract(from);
        boolean moved = delta.horizontalDistanceSqr() > 1.0E-8;
        if (moved) {
            // Consecutive samples can cross the threshold even when both are near the start.
            if (endTick == 0) endTick = now + duration;
            double used = LukaSkill.travelTicks(Math.sqrt(delta.horizontalDistanceSqr()), delta.y);
            lastMovementTick = now;
            if (used > available + 1.0E-5 || used > 4.0 + 1.0E-5) {
                // Reconcile existing contact at the endpoint without sweeping a teleport.
                if (!touching.isEmpty()) collide(level, bike, riderEntity, to, false);
                return 0;
            }
            available = Math.max(0, available - used);
        }
        if (moved || !touching.isEmpty()) collide(level, bike, riderEntity, from, moved);
        return available;
    }

    private void collide(ServerLevel level, AbstractMotorcycle bike, LivingEntity riderEntity, Vec3 from, boolean moved) {
        // Sweep the bike's collision box along the server-observed path. The broad phase
        // alone would hit targets beside diagonal movement and on the floors below stairs.
        double radius = bike.getBbWidth() * 0.5;
        double height = bike.getBbHeight();
        AABB sweep = bike.getBoundingBox().move(previous.subtract(bike.position()))
                .expandTowards(from.subtract(previous));
        next.clear();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, sweep)) {
            if (target == riderEntity || !target.isAlive() || target.isSpectator()) continue;
            AABB contact = target.getBoundingBox().inflate(radius, 0, radius).expandTowards(0, -height, 0);
            UUID id = target.getUUID();
            boolean inside = contact.contains(previous);
            if (inside && (moved || touching.contains(id))) next.add(id);
            if (!moved || touching.contains(id) || (!inside && !contact.contains(from)
                    && contact.clip(from, previous).isEmpty())) continue;
            // The combat predicate includes neutral mobs. The damage-card selector
            // additionally includes passive animals, which are not valid for this skill.
            boolean validHostile = riderEntity instanceof Player player
                    ? (TeamTargets.isHostileTo(player, target)
                            && !(target instanceof Player rival && !player.canHarmPlayer(rival)))
                    : com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(riderEntity, target)
                            && TeamTargets.isHostileTo(riderEntity, target);
            if (!validHostile) continue;
            // Enemy takes precedence for dual-class mobs such as endermen. Neutral
            // mobs and provoked, unowned mounts take the hit without shortening cooldown.
            if (HostileTargets.isHostileMob(target)
                    || (!(target instanceof NeutralMob) && !CreatureTargets.isUntamedTamable(target))) {
                if (credited.size() * LukaSkill.REDUCTION_PERCENT < 100 && credited.add(id)) {
                    PENDING_HITS.put(riderEntity, credited.size());
                }
            }
            float damage = LukaSkill.impactDamage(DiceCombatModifiers.attackPowerOf(riderEntity), bonus);
            Vec3 incoming = target.getDeltaMovement();
            if (LukaSignItem.impact(level, riderEntity, target, damage) && target.isAlive() && target.level() == level) {
                launch(target, from, previous, incoming);
            }
            if (!bike.isAlive() || !riderEntity.isAlive() || riderEntity.getVehicle() != bike) break;
        }
        Set<UUID> old = touching;
        touching = next;
        next = old;
    }

    private static void launch(LivingEntity target, Vec3 from, Vec3 to, Vec3 incoming) {
        // The native knockback hook expects the direction towards the source.
        // Use the accepted segment, since the rider may already be past the target.
        double dx = from.x - to.x;
        double dz = from.z - to.z;
        double distance = Math.hypot(dx, dz);
        var event = LukaSignItem.impactKnockback(target, dx / distance, dz / distance);
        if (event.isCanceled()) return;

        double strength = event.getStrength() * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        double x = event.getRatioX();
        double z = event.getRatioZ();
        double length = Math.hypot(x, z);
        if (strength <= 0 || length == 0 || !Double.isFinite(strength) || !Double.isFinite(length)) return;

        // Replace hurt()'s push, retaining half the original horizontal motion as in
        // vanilla. Scale lift with the accepted impulse instead of capping it at 0.4.
        double lift = LukaSkill.IMPACT_LIFT * Math.min(1.0, strength / LukaSkill.IMPACT_KNOCKBACK);
        Vec3 current = target.getDeltaMovement();
        target.push(incoming.x * 0.5 - x / length * strength - current.x,
                Math.max(incoming.y, lift) - current.y,
                incoming.z * 0.5 - z / length * strength - current.z);
        target.hurtMarked = true;
    }
}
