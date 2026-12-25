package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.target.GroundTargetActions.MarkerTone;
import com.merlinkitsune.starengine.geckolib.animatable.GeoAnimatable;
import com.merlinkitsune.starengine.geckolib.animatable.instance.AnimatableInstanceCache;
import com.merlinkitsune.starengine.geckolib.animatable.manager.AnimatableManager;
import com.merlinkitsune.starengine.geckolib.animation.AnimationController;
import com.merlinkitsune.starengine.geckolib.animation.RawAnimation;
import com.merlinkitsune.starengine.geckolib.animation.object.PlayState;
import com.merlinkitsune.starengine.geckolib.constant.dataticket.DataTicket;
import com.merlinkitsune.starengine.geckolib.model.GeoModel;
import com.merlinkitsune.starengine.geckolib.renderer.GeoObjectRenderer;
import com.merlinkitsune.starengine.geckolib.renderer.base.GeoRenderState;
import com.merlinkitsune.starengine.geckolib.renderer.base.RenderPassInfo;
import com.merlinkitsune.starengine.geckolib.util.GeckoLibUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 3D 全息定位标 GeckoLib 5 渲染器（NeoForge 26.1.2，R2）。
 */
public final class TargetMarkerRenderer {
    private static final DataTicket<Integer> TONE =
            DataTicket.create("astral_dice_target_marker_tone", Integer.class);
    private static final Identifier GEO =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "target_marker");
    private static final Identifier ANIM =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "target_marker");
    private static final Identifier TEX_GREEN =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/target_marker_green.png");
    private static final Identifier TEX_RED =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/target_marker_red.png");
    private static final Identifier TEX_INVALID =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/target_marker_invalid.png");
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");

    private static final MarkerAnimatable ANIMATABLE = new MarkerAnimatable();
    private static final MarkerGeoRenderer RENDERER = new MarkerGeoRenderer();

    private TargetMarkerRenderer() {}

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState,
                              Vec3 markerPos, MarkerTone tone, float partialTick) {
        if (markerPos == null || tone == null) return;
        ANIMATABLE.tone = tone;
        poseStack.pushPose();
        try {
            poseStack.translate(markerPos.x - cameraState.pos.x,
                    markerPos.y - cameraState.pos.y + 0.02D,
                    markerPos.z - cameraState.pos.z);
            RENDERER.performRenderPass(ANIMATABLE, null, poseStack, collector, cameraState,
                    LightCoordsUtil.FULL_BRIGHT, partialTick);
        } finally {
            poseStack.popPose();
        }
    }

    private static Identifier textureFor(int ordinal) {
        if (ordinal == MarkerTone.RED.ordinal()) return TEX_RED;
        if (ordinal == MarkerTone.INVALID.ordinal()) return TEX_INVALID;
        return TEX_GREEN;
    }

    private static final class MarkerAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private MarkerTone tone = MarkerTone.GREEN;

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<>("idle_controller", 0, state -> {
                state.controller().setAnimation(IDLE_ANIM);
                return PlayState.CONTINUE;
            }));
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return cache;
        }
    }

    private static final class MarkerGeoModel extends GeoModel<MarkerAnimatable> {
        @Override
        public void addAdditionalStateData(MarkerAnimatable animatable, @Nullable Object relatedObject,
                                           GeoRenderState renderState) {
            renderState.addGeckolibData(TONE, animatable.tone.ordinal());
        }

        @Override
        public Identifier getModelResource(GeoRenderState renderState) {
            return GEO;
        }

        @Override
        public Identifier getTextureResource(GeoRenderState renderState) {
            return textureFor(renderState.getOrDefaultGeckolibData(TONE, MarkerTone.GREEN.ordinal()));
        }

        @Override
        public Identifier getAnimationResource(MarkerAnimatable animatable) {
            return ANIM;
        }
    }

    private static final class MarkerGeoRenderer extends GeoObjectRenderer<MarkerAnimatable, Void, GeoRenderState> {
        private MarkerGeoRenderer() {
            super(new MarkerGeoModel());
        }

        @Override
        public RenderType getRenderType(GeoRenderState renderState, Identifier texture) {
            return RenderTypes.entityTranslucent(texture);
        }

        @Override
        public void adjustRenderPose(RenderPassInfo<GeoRenderState> renderPassInfo) {
            // 移除 GeckoLib GeoObjectRenderer 默认的 (0.5, 0.51, 0.5) 偏移，使底环精确贴合目标地面原点。
        }
    }
}
