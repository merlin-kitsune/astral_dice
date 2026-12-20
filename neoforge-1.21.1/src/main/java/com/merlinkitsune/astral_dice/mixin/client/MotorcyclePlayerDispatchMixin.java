package com.merlinkitsune.astral_dice.mixin.client;

import com.merlinkitsune.astral_dice.client.MotorcycleRenderer;
import com.merlinkitsune.astral_dice.client.YsmMotorcycleFrame;
import com.merlinkitsune.astral_dice.entity.MotorcycleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Decide ownership before YSM can replace the call to PlayerRenderer. */
// Fallback cancellation must precede the dispatcher's alpha push/pop pair.
@Mixin(value = EntityRenderDispatcher.class, priority = 900)
public abstract class MotorcyclePlayerDispatchMixin {
    @Shadow private boolean shouldRenderShadow;

    @Shadow
    private static void renderShadow(PoseStack stack, MultiBufferSource buffers, Entity entity, float weight,
                                     float partial, LevelReader level, float radius) {
        throw new AssertionError();
    }

    @Shadow
    private static void renderHitbox(PoseStack stack, VertexConsumer vertices, Entity entity, float partial,
                                     float red, float green, float blue) {
        throw new AssertionError();
    }

    @Shadow
    private void renderFlame(PoseStack stack, MultiBufferSource buffers, Entity entity, Quaternionf rotation) {
        throw new AssertionError();
    }

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void astral$rideVisibility(Entity entity, Frustum frustum, double x, double y, double z,
                                       CallbackInfoReturnable<Boolean> ci) {
        if (MotorcycleRenderer.YSM && entity instanceof AbstractClientPlayer player
                && player.getVehicle() instanceof MotorcycleEntity bike && bike.getControllingPassenger() == player) {
            // Remote players can have a much larger range than the motorcycle.
            ci.setReturnValue(((EntityRenderDispatcher) (Object) this).shouldRender(bike, frustum, x, y, z));
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void astral$beginRide(Entity entity, double x, double y, double z, float yaw, float partial,
                                  PoseStack stack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (!MotorcycleRenderer.YSM) return;
        YsmMotorcycleFrame frame = null;
        if (entity instanceof AbstractClientPlayer player && player.getVehicle() instanceof MotorcycleEntity bike
                && bike.getControllingPassenger() == player && Math.abs(stack.last().pose().determinant3x3()) < 8F) {
            if (bike.uniform() || MotorcycleRenderer.passenger(bike) == null) {
                frame = YsmMotorcycleFrame.HIDDEN;
            } else if (((EntityRenderDispatcher) (Object) this).getRenderer(bike) instanceof MotorcycleRenderer renderer) {
                frame = renderer.prepareRide(bike, player, x, y, z, partial, stack, buffers, light);
            }
        }
        if (frame == YsmMotorcycleFrame.HIDDEN && !MotorcycleRenderer.canHideYsmMesh()) {
            // Unknown YSM build. Keep the dispatcher's non-model passes at their vanilla origins.
            var dispatcher = (EntityRenderDispatcher) (Object) this;
            var renderer = dispatcher.getRenderer(entity);
            if (entity.displayFireAnimation()) {
                var offset = renderer.getRenderOffset(entity, partial);
                PoseStack fire = YsmMotorcycleFrame.origin(stack, x + offset.x(), y + offset.y(), z + offset.z());
                renderFlame(fire, buffers, entity, Mth.rotationAroundAxis(Mth.Y_AXIS,
                        dispatcher.cameraOrientation(), new Quaternionf()));
            }
            if (!entity.isInvisible()) {
                PoseStack base = YsmMotorcycleFrame.origin(stack, x, y, z);
                if (shouldRenderShadow && dispatcher.options.entityShadows().get()
                        && renderer instanceof EntityRendererInvoker<?> access) {
                    float radius = access.astral$shadowRadius(entity);
                    double distance = dispatcher.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
                    float weight = (float) ((1 - distance / 256) * access.astral$shadowStrength());
                    if (radius > 0 && weight > 0) {
                        renderShadow(base, buffers, entity, weight, partial, entity.level(), Math.min(radius, 32));
                    }
                }
                if (dispatcher.shouldRenderHitBoxes() && !Minecraft.getInstance().showOnlyReducedInfo()) {
                    renderHitbox(base, buffers.getBuffer(RenderType.lines()), entity, partial, 1, 1, 1);
                }
            }
            ci.cancel();
            return;
        }
        YsmMotorcycleFrame.enter(entity, frame);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void astral$endRide(Entity entity, double x, double y, double z, float yaw, float partial,
                                PoseStack stack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (MotorcycleRenderer.YSM) YsmMotorcycleFrame.leave(entity);
    }
}
