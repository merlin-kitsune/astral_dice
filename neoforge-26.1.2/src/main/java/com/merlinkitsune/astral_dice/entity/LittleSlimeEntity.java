package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.starengine.geckolib.animatable.GeoEntity;
import com.merlinkitsune.starengine.geckolib.animatable.instance.AnimatableInstanceCache;
import com.merlinkitsune.starengine.geckolib.animatable.manager.AnimatableManager;
import com.merlinkitsune.starengine.geckolib.animation.AnimationController;
import com.merlinkitsune.starengine.geckolib.animation.RawAnimation;
import com.merlinkitsune.starengine.geckolib.util.GeckoLibUtil;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public final class LittleSlimeEntity extends AbstractLittleSlime implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.littleslime.idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public LittleSlimeEntity(EntityType<? extends LittleSlimeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<LittleSlimeEntity>("idle", 0,
                state -> state.setAndContinue(IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        paired = input.getBooleanOr("Twin", false);
        expiresAt = input.getLongOr(EXPIRES_AT, 0L);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (owner != null) output.store("Owner", UUIDUtil.CODEC, owner);
        output.putBoolean("Twin", paired);
        output.putLong(EXPIRES_AT, expiresAt);
    }
}
