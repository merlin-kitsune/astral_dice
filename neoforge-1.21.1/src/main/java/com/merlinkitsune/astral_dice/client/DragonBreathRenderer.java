package com.merlinkitsune.astral_dice.client;

import static com.merlinkitsune.astral_dice.client.DragonBreathGeometry.TEXEL;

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
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class DragonBreathRenderer {
    private static final ResourceLocation ATLAS =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, DragonBreathGeometry.TEXTURE);

    private DragonBreathRenderer() {}

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent event) {
        DragonBreathPreview.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        DragonBreathPreview.tick();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        var frames = DragonBreathPreview.frames(mc.level,
                event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if (frames == null) return;
        for (var frame : frames) draw(event, frame);
    }

    private static void draw(RenderLevelStageEvent event, DragonBreathPreview.Frame frame) {
        Minecraft mc = Minecraft.getInstance();
        PoseStack stack = event.getPoseStack();
        Vec3 offset = frame.center().subtract(event.getCamera().getPosition());
        RenderType type = RenderType.entityTranslucent(ATLAS, false);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        stack.pushPose();
        try {
            stack.translate(offset.x, offset.y, offset.z);
            PoseStack.Pose pose = stack.last();
            VertexConsumer buffer = buffers.getBuffer(type);
            DragonBreathGeometry.draw(frame, event.getCamera().rotation(), (x, y, z, u, v, color, alpha) ->
                    buffer.addVertex(pose, x, y, z)
                            .setColor(color >> 16, color >> 8 & 255, color & 255, alpha)
                            .setUv(u * TEXEL, v * TEXEL).setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0));
            buffers.endBatch(type);
        } finally {
            stack.popPose();
        }
    }
}
