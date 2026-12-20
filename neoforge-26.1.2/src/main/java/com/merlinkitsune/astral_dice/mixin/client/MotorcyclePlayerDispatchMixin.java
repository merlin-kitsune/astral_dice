package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.client.MotorcycleRenderer;
import com.merlinkitsune.astral_dice.client.YsmMotorcycleFrame;
import com.merlinkitsune.astral_dice.entity.MotorcycleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Capture the rider in extraction. Submission may be delayed past model or vehicle changes. */
// Fallback cancellation must precede the dispatcher's alpha push/pop pair.
@Mixin(value = EntityRenderDispatcher.class, priority = 900)
public abstract class MotorcyclePlayerDispatchMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void astral$rideVisibility(Entity entity, Frustum frustum, double x, double y, double z,
                                       CallbackInfoReturnable<Boolean> ci) {
        if (MotorcycleRenderer.YSM && entity instanceof AbstractClientPlayer player
                && player.getVehicle() instanceof MotorcycleEntity bike && bike.getControllingPassenger() == player) {
            // Remote players can have a much larger range than the motorcycle.
            ci.setReturnValue(((EntityRenderDispatcher) (Object) this).shouldRender(bike, frustum, x, y, z));
        }
    }

    @Inject(method = "extractEntity", at = @At("RETURN"))
    private void astral$extractRide(Entity entity, float partial, CallbackInfoReturnable<EntityRenderState> ci) {
        if (MotorcycleRenderer.YSM && entity instanceof AbstractClientPlayer player
                && player.getVehicle() instanceof MotorcycleEntity bike && bike.getControllingPassenger() == player
                && ci.getReturnValue() instanceof AvatarRenderState state
                && ((EntityRenderDispatcher) (Object) this).getRenderer(bike) instanceof MotorcycleRenderer renderer) {
            state.setRenderData(MotorcycleRenderer.RIDE, renderer.prepareRide(bike, state, partial));
        }
    }

    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void astral$beginRide(EntityRenderState state, CameraRenderState camera, double x, double y, double z,
                                  PoseStack stack, SubmitNodeCollector collector, CallbackInfo ci) {
        if (!MotorcycleRenderer.YSM) return;
        YsmMotorcycleFrame frame = null;
        if (state instanceof AvatarRenderState avatar && Math.abs(stack.last().pose().determinant3x3()) < 8F) {
            MotorcycleRenderer.Ride ride = avatar.getRenderData(MotorcycleRenderer.RIDE);
            if (ride != null) {
                frame = ride.frame(x, y, z, stack, collector, camera);
            }
        }
        if (frame == YsmMotorcycleFrame.HIDDEN && !MotorcycleRenderer.canHideYsmMesh()) {
            // Unknown YSM build. Suppress the whole extra rider but still draw vanilla flames.
            if (state.displayFireAnimation) {
                var offset = ((EntityRenderDispatcher) (Object) this).getRenderer(state).getRenderOffset(state);
                PoseStack fire = YsmMotorcycleFrame.origin(stack, x + offset.x(), y + offset.y(), z + offset.z());
                collector.submitFlame(fire, state, Mth.rotationAroundAxis(Mth.Y_AXIS, camera.orientation, new Quaternionf()));
            }
            if (!state.shadowPieces.isEmpty()) {
                collector.submitShadow(YsmMotorcycleFrame.origin(stack, x, y, z), state.shadowRadius, state.shadowPieces);
            }
            ci.cancel();
            return;
        }
        YsmMotorcycleFrame.enter(state, frame);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void astral$endRide(EntityRenderState state, CameraRenderState camera, double x, double y, double z,
                                PoseStack stack, SubmitNodeCollector collector, CallbackInfo ci) {
        if (MotorcycleRenderer.YSM) YsmMotorcycleFrame.leave(state);
    }
}
