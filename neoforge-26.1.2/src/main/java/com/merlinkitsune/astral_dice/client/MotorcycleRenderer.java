package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.entity.MotorcycleEntity;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import com.merlinkitsune.starengine.geckolib.model.GeoModel;
import com.merlinkitsune.starengine.geckolib.renderer.GeoEntityRenderer;
import com.merlinkitsune.starengine.geckolib.constant.DataTickets;
import com.merlinkitsune.starengine.geckolib.constant.dataticket.DataTicket;
import com.merlinkitsune.starengine.geckolib.renderer.base.BoneSnapshots;
import com.merlinkitsune.starengine.geckolib.renderer.base.GeoRenderState;
import com.merlinkitsune.starengine.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** YSM can take the rider pass. The racing suit is always drawn by the bike. */
@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class MotorcycleRenderer extends GeoEntityRenderer<MotorcycleEntity, EntityRenderState> {
    public static final boolean YSM = ModList.get().isLoaded("yes_steve_model");
    public static final String YSM_TARGET = "com.elfmcys.yesstevemodel.Oo000OOoO0O0oOO00o0oO0o0";
    public static final String YSM_DRAW = "OO0OoO00ooOOo0o00O000OoO("
            + "Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;"
            + "Lcom/elfmcys/yesstevemodel/oooOoOoo000OoOo0OOoO0oO0;Ljava/nio/ByteBuffer;[FIIIIFFFFZ)V";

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

    public static final ContextKey<Ride> RIDE =
            new ContextKey<>(Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "motorcycle_ride"));

    public interface Ride {
        Ride HIDDEN = (x, y, z, stack, collector, camera) -> YsmMotorcycleFrame.HIDDEN;
        YsmMotorcycleFrame frame(double x, double y, double z, PoseStack stack,
                                 SubmitNodeCollector collector, CameraRenderState camera);
    }

    public Ride prepareRide(MotorcycleEntity bike, AvatarRenderState avatar, float partial) {
        if (bike.uniform() || passenger(bike) == null) return Ride.HIDDEN;
        EntityRenderState fallback = rider.createRenderState(bike, partial);
        float yaw = Mth.rotLerp(partial, bike.yRotO, bike.getYRot());
        float phase = bike.wheelPhase(partial);
        var slope = MotorcyclePose.Slope.sample(bike, partial);
        int id = avatar.id;
        var offset = bike.getPosition(partial).subtract(avatar.x, avatar.y, avatar.z);
        return (x, y, z, stack, collector, camera) -> {
            PoseStack origin = YsmMotorcycleFrame.origin(stack, x + offset.x, y + offset.y, z + offset.z);
            return new YsmMotorcycleFrame(id, () -> rider.submit(fallback, origin, collector, camera),
                    origin, yaw, slope, ((Model) rider.getGeoModel()).pose, phase);
        };
    }

    // Let YSM draw and cancel its player first. Only handle the remaining vanilla pass.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPlayer(RenderPlayerEvent.Pre<?> event) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var player = level.getEntity(event.getRenderState().id);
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

    private static final DataTicket<EntityRenderState> PASSENGER =
            DataTicket.create("astral_dice_motorcycle_passenger", EntityRenderState.class);
    private static final DataTicket<Integer> LAYERS = DataTicket.create("astral_dice_motorcycle_layers", Integer.class);
    private static final DataTicket<MotorcyclePose.Slope> SLOPE =
            DataTicket.create("astral_dice_motorcycle_slope", MotorcyclePose.Slope.class);
    private static final DataTicket<Float> PHASE = DataTicket.create("astral_dice_motorcycle_phase", Float.class);
    private static final DataTicket<Identifier> SKIN = DataTicket.create("astral_dice_motorcycle_skin", Identifier.class);
    private static final DataTicket<Identifier> GEOMETRY = DataTicket.create("astral_dice_motorcycle_geometry", Identifier.class);

    @Override
    public void extractRenderState(MotorcycleEntity bike, EntityRenderState state, float partial) {
        super.extractRenderState(bike, state, partial);
        GeoRenderState geo = (GeoRenderState) state;
        if (rider == null && !bike.uniform() && bike.getControllingPassenger() instanceof net.minecraft.world.entity.player.Player player) {
            geo.addGeckolibData(LAYERS, MotorcyclePose.visibleLayers(player));
        }
        geo.addGeckolibData(SLOPE, MotorcyclePose.Slope.sample(bike, partial));
        geo.addGeckolibData(PHASE, bike.wheelPhase(partial));
        geo.addGeckolibData(DataTickets.ENTITY_BODY_YAW, Mth.rotLerp(partial, bike.yRotO, bike.getYRot()));
        if (rider != null && (!YSM || bike.uniform()) && passenger(bike) != null) {
            geo.addGeckolibData(PASSENGER, rider.createRenderState(bike, partial));
        }
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected void applyRotations(RenderPassInfo pass, PoseStack stack, float scale) {
        super.applyRotations(pass, stack, scale);
        ((MotorcyclePose.Slope) pass.getOrDefaultGeckolibData(SLOPE, MotorcyclePose.Slope.FLAT)).apply(stack);
    }

    @Override
    public void submit(EntityRenderState state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, stack, collector, camera);
        EntityRenderState passenger = ((GeoRenderState) state).getGeckolibData(PASSENGER);
        if (rider != null && passenger != null) rider.submit(passenger, stack, collector, camera);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void adjustModelBonesForRender(RenderPassInfo pass, BoneSnapshots bones) {
        int flags = (Integer) pass.getOrDefaultGeckolibData(LAYERS, -1);
        if (flags != -1) {
            MotorcyclePose.OVERLAYS.forEach((name, part) ->
                    bones.ifPresent(name, bone -> bone.skipRender((flags & part.getMask()) == 0)));
        }
        float phase = (Float) pass.getOrDefaultGeckolibData(PHASE, 0F);
        ((Model) getGeoModel()).pose.sample(phase, (name, rotation, x, y, z) ->
                bones.ifPresent(name, bone -> {
                    if (rotation) bone.setRotation(x, y, z);
                    else bone.setTranslation(x, y, z);
                }));
    }

    private static final class Model extends GeoModel<MotorcycleEntity> {
        private static final Identifier BIKE = geo("motorcycle");
        private static final Identifier UNIFORM = geo("motorcycle_rider");
        private static final Identifier PLAYER = geo("motorcycle_player");
        private static final Identifier SLIM = geo("motorcycle_player_slim");
        private static final Identifier ATLAS = id("textures/entity/motorcycle.png");
        private final boolean rider;
        private final Identifier animation;
        private final MotorcyclePose pose;

        Model(boolean rider) {
            this.rider = rider;
            String name = rider ? "motorcycle_rider" : "motorcycle";
            animation = id(name);
            try {
                var resources = Minecraft.getInstance().getResourceManager();
                pose = new MotorcyclePose(resources.openAsReader(id("geckolib/animations/" + name + ".animation.json")),
                        rider ? "animation.motorcycle.ride" : "animation.motorcycle.drive");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        private static Identifier id(String path) {
            return Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, path);
        }

        private static Identifier geo(String name) {
            return id(name);
        }

        private Identifier geometry(MotorcycleEntity bike) {
            if (!rider) return BIKE;
            if (bike.uniform() || !(bike.getControllingPassenger() instanceof AbstractClientPlayer player)) return UNIFORM;
            return player.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM ? SLIM : PLAYER;
        }

        private Identifier texture(MotorcycleEntity bike) {
            if (rider && !bike.uniform() && bike.getControllingPassenger() instanceof AbstractClientPlayer player) {
                return player.getSkin().body().texturePath();
            }
            return ATLAS;
        }

        @Override
        public void addAdditionalStateData(MotorcycleEntity bike, Object related, GeoRenderState state) {
            state.addGeckolibData(GEOMETRY, geometry(bike));
            state.addGeckolibData(SKIN, texture(bike));
        }

        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return state.getGeckolibData(GEOMETRY);
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return state.getGeckolibData(SKIN);
        }

        @Override
        public Identifier getAnimationResource(MotorcycleEntity bike) {
            return animation;
        }
    }
}
