package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.entity.LittleSlimeEntity;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class LuluPotential {
    public static final int COST = 2;
    public static final int RADIUS = 6;
    public static final int MAX_PER_SETTLEMENT = 2;
    public static final int LIFETIME_MINUTES = 10;
    public static final int LIFETIME_TICKS = LIFETIME_MINUTES * 60 * 20;
    public static final int HEALING_POINTS = 2;
    public static final int RECOVERY = 4;

    private LuluPotential() {}

    public static void onSpent(Player player, int spent) {
        if (spent <= 0 || !(player instanceof ServerPlayer owner) || !owner.isAlive()
                || owner.isSpectator() || !(owner.level() instanceof ServerLevel level)) return;
        var sign = SignEquipCheck.findActiveSign(owner, ModItems.LULU_SIGN.get());
        if (!SignPotentialUpgrade.isActive(owner, sign)) return;

        var storage = LittleSlimeStorage.get(level.getServer());
        int count = storage.state.consume(owner.getUUID(), spent);
        if (spent % COST != 0) storage.setDirty();
        if (count > 0) place(level, owner, count);
    }

    public static void resetProgress(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        var data = LittleSlimeStorage.find(level.getServer());
        if (data != null && data.state.resetProgress(player.getUUID())) data.setDirty();
    }

    public static boolean claimLegacy(ServerLevel level, UUID owner, UUID id) {
        if (owner == null) return false;
        var storage = LittleSlimeStorage.find(level.getServer());
        if (storage == null || !storage.state.claimLegacy(owner, id)) return false;
        storage.setDirty();
        return true;
    }

    private static void place(ServerLevel level, ServerPlayer owner, int count) {
        // 随机抽取不重复的地面列，直到放够本次消耗对应的数量或找不到更多落点。
        LittleSlimeEntity first = null;
        int width = RADIUS * 2 + 1;
        int[] columns = new int[width * width];
        for (int i = 0; i < columns.length; i++) columns[i] = i;
        BlockPos origin = owner.blockPosition();
        for (int remaining = columns.length; remaining > 0 && count > 0; remaining--) {
            int pick = level.getRandom().nextInt(remaining);
            int column = columns[pick];
            columns[pick] = columns[remaining - 1];
            BlockPos base = origin.offset(column % width - RADIUS, 0, column / width - RADIUS);
            Vec3 spot = findGround(level, owner, base);
            if (spot == null) continue;

            LittleSlimeEntity slime = new LittleSlimeEntity(ModEntityTypes.LITTLE_SLIME.get(), level);
            slime.place(owner.getUUID(), spot);
            if (level.addFreshEntity(slime) && !slime.isRemoved()) {
                count--;
                if (first == null) first = slime;
                else {
                    first.markPair();
                    slime.markPair();
                }
            }
        }
    }

    private static Vec3 findGround(ServerLevel level, ServerPlayer owner, BlockPos base) {
        double x = base.getX() + 0.5;
        double z = base.getZ() + 0.5;
        if (!inRange(owner.position(), x, owner.getY(), z) || !level.hasChunkAt(base)) return null;
        for (int step = 0; step <= RADIUS * 2; step++) {
            int dy = (step + 1) / 2 * (step % 2 == 0 ? -1 : 1);
            BlockPos feet = base.offset(0, dy, 0);
            if (!inRange(owner.position(), x, feet.getY(), z) || !supports(level, feet)) continue;
            Vec3 pos = new Vec3(x, feet.getY(), z);
            AABB box = ModEntityTypes.LITTLE_SLIME.get().getDimensions().makeBoundingBox(pos);
            if (!level.getWorldBorder().isWithinBounds(box) || !level.noCollision(box)) continue;
            if (!level.getEntities((Entity) null, box, e -> e instanceof LittleSlimeEntity
                    || e instanceof LivingEntity living && living.isAlive() && !living.isSpectator()).isEmpty()) continue;
            if (level.clip(new ClipContext(owner.getEyePosition(), box.getCenter(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS) {
                return pos;
            }
        }
        return null;
    }

    static boolean inRange(Vec3 origin, double x, double y, double z) {
        return origin.distanceToSqr(x, y, z) <= RADIUS * RADIUS;
    }

    private static boolean supports(ServerLevel level, BlockPos feet) {
        var floor = feet.below();
        if (!level.isInWorldBounds(feet) || !level.getFluidState(feet).isEmpty()) return false;
        var state = level.getBlockState(floor);
        return state.isFaceSturdy(level, floor, Direction.UP)
                && !state.is(Blocks.MAGMA_BLOCK) && !state.is(Blocks.CACTUS)
                && !level.getBlockState(feet).is(BlockTags.FIRE);
    }
}
