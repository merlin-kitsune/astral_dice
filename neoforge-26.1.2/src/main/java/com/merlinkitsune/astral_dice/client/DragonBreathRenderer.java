package com.merlinkitsune.astral_dice.client;

import static com.merlinkitsune.astral_dice.client.DragonBreathGeometry.TEXEL;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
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
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Quaternionf;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class DragonBreathRenderer {
    private static final Identifier ATLAS =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, DragonBreathGeometry.TEXTURE);
    private static final ContextKey<java.util.List<DragonBreathPreview.Frame>> FRAME =
            new ContextKey<>(Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "dragon_breath_preview"));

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
    public static void extract(ExtractLevelRenderStateEvent event) {
        var frames = DragonBreathPreview.frames(event.getLevel(),
                event.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        event.getRenderState().setRenderData(FRAME, frames);
    }

    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent event) {
        var frames = event.getLevelRenderState().getRenderData(FRAME);
        if (frames == null) return;
        for (var frame : frames) draw(event, frame);
    }

    private static void draw(SubmitCustomGeometryEvent event, DragonBreathPreview.Frame frame) {
        CameraRenderState camera = event.getLevelRenderState().cameraRenderState;
        Quaternionf rotation = new Quaternionf(camera.orientation);
        Vec3 offset = frame.center().subtract(camera.pos);
        PoseStack stack = event.getPoseStack();
        stack.pushPose();
        try {
            stack.translate(offset.x, offset.y, offset.z);
            event.getSubmitNodeCollector().submitCustomGeometry(stack,
                    RenderTypes.entityTranslucent(ATLAS, false),
                    (pose, buffer) -> DragonBreathGeometry.draw(frame, rotation, (x, y, z, u, v, color, alpha) ->
                            buffer.addVertex(pose, x, y, z)
                                    .setColor(color >> 16, color >> 8 & 255, color & 255, alpha)
                                    .setUv(u * TEXEL, v * TEXEL).setOverlay(OverlayTexture.NO_OVERLAY)
                                    .setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0)));
        } finally {
            stack.popPose();
        }
    }
}
