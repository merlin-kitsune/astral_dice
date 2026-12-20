package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.entity.LittleSlimeEntity;
import com.merlinkitsune.starengine.geckolib.model.GeoModel;
import com.merlinkitsune.starengine.geckolib.renderer.GeoEntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class LittleSlimeRenderer extends GeoEntityRenderer<LittleSlimeEntity> {
    public LittleSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
    }

    private static final class Model extends GeoModel<LittleSlimeEntity> {
        private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "geo/littleslime.geo.json");
        private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/entity/littleslime.png");
        private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "animations/littleslime.animation.json");

        @Override
        public RenderType getRenderType(LittleSlimeEntity slime, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture, false);
        }

        @Override
        public ResourceLocation getModelResource(LittleSlimeEntity slime) {
            return MODEL;
        }

        @Override
        public ResourceLocation getTextureResource(LittleSlimeEntity slime) {
            return TEXTURE;
        }

        @Override
        public ResourceLocation getAnimationResource(LittleSlimeEntity slime) {
            return ANIMATION;
        }
    }
}
