package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.starengine.geckolib.animatable.GeoEntity;
import com.merlinkitsune.starengine.geckolib.animatable.instance.AnimatableInstanceCache;
import com.merlinkitsune.starengine.geckolib.animation.AnimatableManager;
import com.merlinkitsune.starengine.geckolib.util.GeckoLibUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class MotorcycleEntity extends AbstractMotorcycle implements GeoEntity {
    private int lerpSteps;
    private double targetX, targetY, targetZ;
    private float targetYaw;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this, true);

    public MotorcycleEntity(EntityType<? extends MotorcycleEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(UNIFORM, false);
        builder.define(SKILL_RIDE, false);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return board(player);
    }

    @Override
    public void tick() {
        super.tick();
        boolean local = isControlledByLocalInstance();
        if (local) lerpSteps = 0;
        if (lerpSteps > 0) {
            double t = 1.0 / lerpSteps--;
            setPos(Mth.lerp(t, getX(), targetX), Mth.lerp(t, getY(), targetY), Mth.lerp(t, getZ(), targetZ));
            setYRot(Mth.rotLerp((float)t, getYRot(), targetYaw));
        }
        rideTickFromInput(local);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        targetX = x;
        targetY = y;
        targetZ = z;
        targetYaw = yaw;
        lerpSteps = Math.max(1, steps);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag input) {
        entityData.set(UNIFORM, input.getBoolean("Uniform"));
        entityData.set(SKILL_RIDE, input.getBoolean("LukaRide"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag output) {
        output.putBoolean("Uniform", uniform());
        if (isSkillRide()) output.putBoolean("LukaRide", true);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Both passes sample the same wheel distance, even after a camera or skin change.
    }
}
