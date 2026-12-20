package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class AttackFxRenderer {
    private static final Identifier ATLAS =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, AttackFxGeometry.TEXTURE);
    private static final ContextKey<java.util.List<AttackFxTimeline.Frame>> FRAME =
            new ContextKey<>(Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "attack_fx"));

    private AttackFxRenderer() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        AttackFxTimeline.tick();
    }

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        var state = event.getRenderState();
        var frames = AttackFxTimeline.frames(event.getLevel(), state.cameraRenderState.pos,
                event.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        state.setRenderData(FRAME, frames);
    }

    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent event) {
        var state = event.getLevelRenderState();
        var frames = state.getRenderData(FRAME);
        if (frames == null) return;
        if (frames.stream().anyMatch(AttackFxGeometry::hasBody)) renderLayer(event, frames, true);
        renderLayer(event, frames, false);
    }

    private static void renderLayer(SubmitCustomGeometryEvent event, java.util.List<AttackFxTimeline.Frame> frames,
                                    boolean body) {
        PoseStack stack = event.getPoseStack();
        var type = body ? RenderTypes.entityTranslucent(ATLAS, false) : RenderTypes.entityTranslucentEmissive(ATLAS);
        for (var frame : frames) {
            if (body && !AttackFxGeometry.hasBody(frame)) continue;
            Vec3 offset = frame.offset();
            stack.pushPose();
            try {
                stack.translate(offset.x, offset.y, offset.z);
                event.getSubmitNodeCollector().submitCustomGeometry(stack, type, (pose, buffer) ->
                        AttackFxGeometry.draw(frame, body, (x, y, z, color, alpha) ->
                                buffer.addVertex(pose, x, y, z)
                                        .setColor(color >> 16, color >> 8 & 255, color & 255, alpha)
                                        .setUv(.5f, .5f).setOverlay(OverlayTexture.NO_OVERLAY)
                                        .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0)));
            } finally {
                stack.popPose();
            }
        }
    }
}
