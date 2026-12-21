package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.entity.MotorcycleEntity;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import com.merlinkitsune.starengine.geckolib.model.GeoModel;
import com.merlinkitsune.starengine.geckolib.renderer.GeoEntityRenderer;
import com.merlinkitsune.starengine.geckolib.animation.AnimationState;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** YSM can take the rider pass. The racing suit is always drawn by the bike. */
@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class MotorcycleRenderer extends GeoEntityRenderer<MotorcycleEntity> {
    public static final boolean YSM = ModList.get().isLoaded("yes_steve_model");
    public static final String YSM_TARGET = "com.elfmcys.yesstevemodel.OoooOoo0o0000O0o00o0O0Oo";
    public static final String YSM_DRAW = "oOo0OO0O0o000OO0O000oo0o("
            + "Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;"
            + "Lcom/elfmcys/yesstevemodel/O0OOo0OoOoo0o0o0oO000o00;[F[FIIIIFFFF)V";

    // Resolve only on the first hidden rider, after mod and renderer initialization.
    public static boolean canHideYsmMesh() {
        return MeshSupport.AVAILABLE;
    }

    private static final class MeshSupport {
        static final boolean AVAILABLE = YsmMotorcycleFrame.hasMeshHook(YSM_TARGET, YSM_DRAW);
    }

    private final MotorcycleRenderer rider;

    public MotorcycleRenderer(EntityRendererProvider.Context context) {
        this(context, false);
    }

    private MotorcycleRenderer(EntityRendererProvider.Context context, boolean passenger) {
        super(context, new Model(passenger));
        rider = passenger ? null : new MotorcycleRenderer(context, true);
        shadowRadius = passenger ? 0 : 0.6F;
    }

    public YsmMotorcycleFrame prepareRide(MotorcycleEntity bike, AbstractClientPlayer player,
                                            double x, double y, double z, float partial, PoseStack stack,
                                            MultiBufferSource buffers, int light) {
        var offset = bike.getPosition(partial).subtract(player.getPosition(partial));
        PoseStack origin = YsmMotorcycleFrame.origin(stack, x + offset.x, y + offset.y, z + offset.z);
        float yaw = Mth.rotLerp(partial, bike.yRotO, bike.getYRot());
        return new YsmMotorcycleFrame(player.getId(),
                () -> rider.render(bike, yaw, partial, origin, buffers, light),
                origin, yaw, MotorcyclePose.Slope.sample(bike, partial),
                ((Model) rider.getGeoModel()).pose, bike.wheelPhase(partial));
    }

    // Let YSM draw and cancel its player first. Only handle the remaining vanilla pass.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        var player = event.getEntity();
        if (player instanceof AbstractClientPlayer && player.getVehicle() instanceof MotorcycleEntity bike
                && bike.getControllingPassenger() == player) {
            // Inventory and GUI previews apply a pixel-scale transform before this event.
            // In-world player rendering starts at unit scale, including when a menu is open.
            if (Math.abs(event.getPoseStack().last().pose().determinant3x3()) < 8F) {
                event.setCanceled(true);
                // Reached only when YSM delegates this player to vanilla.
                if (YSM) YsmMotorcycleFrame.drawVanilla(player.getId());
            }
        }
    }

    public static AbstractClientPlayer passenger(MotorcycleEntity bike) {
        if (!(bike.getControllingPassenger() instanceof AbstractClientPlayer player)
                || player.isInvisible() || player.isSpectator()) return null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() == player && mc.options.getCameraType().isFirstPerson()) return null;
        if (player == mc.player && NancyLuSignItem.isHiddenClient(player)) return null;
        return player;
    }

    @Override
    public long getInstanceId(MotorcycleEntity bike) {
        // Separate GeckoLib 4's per-frame animation caches for the two passes.
        return rider == null ? ~bike.getId() : bike.getId();
    }

    @Override
    protected void applyRotations(MotorcycleEntity bike, PoseStack stack, float age, float yaw, float partial, float scale) {
        stack.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, bike.yRotO, bike.getYRot())));
        MotorcyclePose.Slope.sample(bike, partial).apply(stack);
    }

    @Override
    public void render(MotorcycleEntity bike, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        super.render(bike, yaw, partial, stack, buffers, light);
        if (rider != null && (!YSM || bike.uniform()) && passenger(bike) != null) {
            rider.render(bike, yaw, partial, stack, buffers, light);
        }
    }

    private static final class Model extends GeoModel<MotorcycleEntity> {
        private static final ResourceLocation BIKE = geo("motorcycle");
        private static final ResourceLocation UNIFORM = geo("motorcycle_rider");
        private static final ResourceLocation PLAYER = geo("motorcycle_player");
        private static final ResourceLocation SLIM = geo("motorcycle_player_slim");
        private static final ResourceLocation ATLAS = id("textures/entity/motorcycle.png");
        private final boolean rider;
        private final ResourceLocation animation;
        private final MotorcyclePose pose;

        Model(boolean rider) {
            this.rider = rider;
            String name = rider ? "motorcycle_rider" : "motorcycle";
            animation = id("animations/" + name + ".animation.json");
            try {
                var resources = Minecraft.getInstance().getResourceManager();
                pose = new MotorcyclePose(resources.openAsReader(animation),
                        rider ? "animation.motorcycle.ride" : "animation.motorcycle.drive");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private static ResourceLocation id(String path) {
            return ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, path);
        }

        private static ResourceLocation geo(String name) {
            return id("geo/" + name + ".geo.json");
        }

        private ResourceLocation geometry(MotorcycleEntity bike) {
            if (!rider) return BIKE;
            if (bike.uniform() || !(bike.getControllingPassenger() instanceof AbstractClientPlayer player)) return UNIFORM;
            return player.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM ? SLIM : PLAYER;
        }

        private ResourceLocation texture(MotorcycleEntity bike) {
            if (rider && !bike.uniform() && bike.getControllingPassenger() instanceof AbstractClientPlayer player) {
                return player.getSkin().texture();
            }
            return ATLAS;
        }

        @Override
        public ResourceLocation getModelResource(MotorcycleEntity bike) {
            return geometry(bike);
        }

        @Override
        public ResourceLocation getTextureResource(MotorcycleEntity bike) {
            return texture(bike);
        }

        @Override
        public void setCustomAnimations(MotorcycleEntity bike, long id, AnimationState<MotorcycleEntity> state) {
            if (rider && !bike.uniform() && bike.getControllingPassenger() instanceof net.minecraft.world.entity.player.Player player) {
                int flags = MotorcyclePose.visibleLayers(player);
                MotorcyclePose.OVERLAYS.forEach((name, part) -> {
                    var overlay = getAnimationProcessor().getBone(name);
                    if (overlay != null) overlay.setHidden((flags & part.getMask()) == 0);
                });
            }
            pose.sample(bike.wheelPhase(state.getPartialTick()), (name, rotation, x, y, z) -> {
                var bone = getAnimationProcessor().getBone(name);
                if (bone == null) return;
                if (rotation) {
                    bone.setRotX(x);
                    bone.setRotY(y);
                    bone.setRotZ(z);
                } else {
                    bone.setPosX(x);
                    bone.setPosY(y);
                    bone.setPosZ(z);
                }
            });
        }

        @Override
        public ResourceLocation getAnimationResource(MotorcycleEntity bike) {
            return animation;
        }
    }
}
