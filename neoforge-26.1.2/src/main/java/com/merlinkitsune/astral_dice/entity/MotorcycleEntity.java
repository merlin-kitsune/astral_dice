package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.starengine.geckolib.animatable.GeoEntity;
import com.merlinkitsune.starengine.geckolib.animatable.instance.AnimatableInstanceCache;
import com.merlinkitsune.starengine.geckolib.animatable.manager.AnimatableManager;
import com.merlinkitsune.starengine.geckolib.util.GeckoLibUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class MotorcycleEntity extends AbstractMotorcycle implements GeoEntity {
    private final InterpolationHandler interpolation = new InterpolationHandler(this, 3);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MotorcycleEntity(EntityType<? extends MotorcycleEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(UNIFORM, false);
        builder.define(SKILL_RIDE, false);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        return board(player);
    }

    @Override
    public void tick() {
        super.tick();
        interpolation.interpolate();
        rideTickFromInput(isLocalInstanceAuthoritative());
        applyEffectsFromBlocks();
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return interpolation;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        entityData.set(UNIFORM, input.getBooleanOr("Uniform", false));
        entityData.set(SKILL_RIDE, input.getBooleanOr("LukaRide", false));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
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
