package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.entity.LittleSlimeEntity;
import com.merlinkitsune.starengine.geckolib.model.GeoModel;
import com.merlinkitsune.starengine.geckolib.renderer.GeoEntityRenderer;
import com.merlinkitsune.starengine.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class LittleSlimeRenderer extends GeoEntityRenderer<LittleSlimeEntity, EntityRenderState> {
    public LittleSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new Model());
    }

    @Override
    public RenderType getRenderType(EntityRenderState state, Identifier texture) {
        return state.isInvisible ? super.getRenderType(state, texture) : RenderTypes.entityTranslucent(texture, false);
    }

    private static final class Model extends GeoModel<LittleSlimeEntity> {
        private static final Identifier RESOURCE = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "littleslime");
        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/entity/littleslime.png");

        @Override
        public Identifier getModelResource(GeoRenderState state) {
            return RESOURCE;
        }

        @Override
        public Identifier getTextureResource(GeoRenderState state) {
            return TEXTURE;
        }

        @Override
        public Identifier getAnimationResource(LittleSlimeEntity slime) {
            return RESOURCE;
        }
    }
}
