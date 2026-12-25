package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.target.GroundTargetActions.MarkerTone;
import com.merlinkitsune.starengine.geckolib.animatable.GeoAnimatable;
import com.merlinkitsune.starengine.geckolib.animatable.instance.AnimatableInstanceCache;
import com.merlinkitsune.starengine.geckolib.animation.AnimatableManager;
import com.merlinkitsune.starengine.geckolib.animation.AnimationController;
import com.merlinkitsune.starengine.geckolib.animation.PlayState;
import com.merlinkitsune.starengine.geckolib.animation.RawAnimation;
import com.merlinkitsune.starengine.geckolib.cache.object.BakedGeoModel;
import com.merlinkitsune.starengine.geckolib.model.GeoModel;
import com.merlinkitsune.starengine.geckolib.renderer.GeoObjectRenderer;
import com.merlinkitsune.starengine.geckolib.util.GeckoLibUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * 3D 全息定位标 GeckoLib 渲染器（NeoForge 1.21.1，R2）。
 */
public final class TargetMarkerRenderer {
    private static final ResourceLocation GEO =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "geo/target_marker.geo.json");
    private static final ResourceLocation ANIM =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "animations/target_marker.animation.json");
    private static final ResourceLocation TEX_GREEN =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/target_marker_green.png");
    private static final ResourceLocation TEX_RED =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/target_marker_red.png");
    private static final ResourceLocation TEX_INVALID =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/target_marker_invalid.png");
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");

    private static final MarkerAnimatable ANIMATABLE = new MarkerAnimatable();
    private static final MarkerGeoRenderer RENDERER = new MarkerGeoRenderer();

    private TargetMarkerRenderer() {}

    public static void render(PoseStack poseStack, MultiBufferSource buffers, Vec3 cameraPos,
                              Vec3 markerPos, MarkerTone tone, float partialTick) {
        if (markerPos == null || tone == null) return;
        ANIMATABLE.tone = tone;
        ResourceLocation texture = textureFor(tone);
        RenderType renderType = RenderType.entityTranslucent(texture);

        poseStack.pushPose();
        try {
            poseStack.translate(markerPos.x - cameraPos.x, markerPos.y - cameraPos.y + 0.02D, markerPos.z - cameraPos.z);
            RENDERER.render(poseStack, ANIMATABLE, buffers, renderType, null, LightTexture.FULL_BRIGHT, partialTick);
        } finally {
            poseStack.popPose();
        }
    }

    private static ResourceLocation textureFor(MarkerTone tone) {
        return switch (tone) {
            case GREEN -> TEX_GREEN;
            case RED -> TEX_RED;
            case INVALID -> TEX_INVALID;
        };
    }

    private static final class MarkerAnimatable implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private MarkerTone tone = MarkerTone.GREEN;

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<>(this, "idle_controller", 0, state -> {
                state.getController().setAnimation(IDLE_ANIM);
                return PlayState.CONTINUE;
            }));
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return cache;
        }

        @Override
        public double getTick(Object object) {
            return (System.nanoTime() / 1_000_000_000.0D) * 20.0D;
        }
    }

    private static final class MarkerGeoModel extends GeoModel<MarkerAnimatable> {
        @Override
        public ResourceLocation getModelResource(MarkerAnimatable animatable) {
            return GEO;
        }

        @Override
        public ResourceLocation getTextureResource(MarkerAnimatable animatable) {
            return textureFor(animatable.tone);
        }

        @Override
        public ResourceLocation getAnimationResource(MarkerAnimatable animatable) {
            return ANIM;
        }

        @Override
        public RenderType getRenderType(MarkerAnimatable animatable, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class MarkerGeoRenderer extends GeoObjectRenderer<MarkerAnimatable> {
        private MarkerGeoRenderer() {
            super(new MarkerGeoModel());
        }

        @Override
        public void preRender(PoseStack poseStack, MarkerAnimatable animatable, BakedGeoModel model,
                              @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer,
                              boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
            // 移除 GeoObjectRenderer 默认的 (0.5, 0.51, 0.5) 偏移，使底环精确贴合目标地面原点。
            this.objectRenderTranslations = new Matrix4f(poseStack.last().pose());
            scaleModelForRender(this.scaleWidth, this.scaleHeight, poseStack, animatable, model,
                    isReRender, partialTick, packedLight, packedOverlay);
        }
    }
}
