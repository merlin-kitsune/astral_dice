package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class AttackFxRenderer {
    private static final ResourceLocation ATLAS =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, AttackFxGeometry.TEXTURE);

    private AttackFxRenderer() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        AttackFxTimeline.tick();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 camera = event.getCamera().getPosition();
        var frames = AttackFxTimeline.frames(mc.level, camera, event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if (frames == null) return;
        if (frames.stream().anyMatch(AttackFxGeometry::hasBody)) renderLayer(event, frames, true);
        renderLayer(event, frames, false);
    }

    private static void renderLayer(RenderLevelStageEvent event, java.util.List<AttackFxTimeline.Frame> frames,
                                    boolean body) {
        Minecraft mc = Minecraft.getInstance();
        PoseStack stack = event.getPoseStack();
        RenderType type = body ? RenderType.entityTranslucent(ATLAS, false) : RenderType.entityTranslucentEmissive(ATLAS);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer buffer = buffers.getBuffer(type);
        for (var frame : frames) {
            if (body && !AttackFxGeometry.hasBody(frame)) continue;
            Vec3 offset = frame.offset();
            stack.pushPose();
            try {
                stack.translate(offset.x, offset.y, offset.z);
                PoseStack.Pose pose = stack.last();
                AttackFxGeometry.draw(frame, body, (x, y, z, color, alpha) ->
                        buffer.addVertex(pose, x, y, z)
                                .setColor(color >> 16, color >> 8 & 255, color & 255, alpha)
                                .setUv(.5f, .5f).setOverlay(OverlayTexture.NO_OVERLAY)
                                .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0));
            } finally {
                stack.popPose();
            }
        }
        buffers.endBatch(type);
    }
}
