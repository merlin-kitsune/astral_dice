package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.List;

/** 将既有选取外框、选点与范围交给三线共享的几何层。只绘制，不改变命中盒。 */
@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class TargetSelectionHighlighter {
    /** 16×16 纯白全不透明纹理（几何颜色 100% 由顶点色决定，纹理只是 shader 的必需采样源） */
    private static final ResourceLocation BLANK_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/blank.png");

    /** 保留原三档外框尺寸和命中语义，视觉线宽独立计算。 */
    private static final float WIDTH_HIT = 1.0F / 16.0F;
    private static final float WIDTH_HIT_REJECTED = 1.0F / 24.0F;
    private static final float WIDTH_NEARBY = 1.0F / 128.0F;

    /**
     * 底部抬升余量（格）：下棱最低点抬到可见外框底面（≈ 脚底 / 地面方块顶面）之上，
     * 避免下棱柱嵌进地面方块并与之共面造成深度测试打架（2026-09-18 用户要求「外框底部向上抬升」）。
     */
    private static final double BOTTOM_LIFT = 0.02D;

    /** 晶体与四角亮芯通道（公开 API 构造；`endBatch(PRISM)` 收尾） */
    private static final RenderType PRISM = RenderType.create(
            "astral_dice_target_prism",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_SOLID_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(BLANK_TEXTURE, false, false))
                    .setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
                    .setCullState(RenderStateShard.CULL)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .setOverlayState(RenderStateShard.OVERLAY)
                    .createCompositeState(false));

    private static final RenderType TRANSLUCENT_FX = RenderType.create(
            "astral_dice_target_fx",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1024,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(BLANK_TEXTURE, false, false))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .setOverlayState(RenderStateShard.OVERLAY)
                    .createCompositeState(false));

    // Match the 26.1.2 range material without changing the marker or frame pass.
    private static final RenderType RANGE_GLOW = RenderType.entityTranslucentEmissive(BLANK_TEXTURE, false);

    private TargetSelectionHighlighter() {
    }

    static boolean interiorFocus(Minecraft mc, LivingEntity target, boolean locked, DeltaTracker deltaTracker) {
        if (!mc.options.getCameraType().isFirstPerson() || (mc.options.hideGui && mc.screen == null) || !isPresent(mc, target)) return false;
        float width = locked ? WIDTH_HIT : WIDTH_HIT_REJECTED;
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        TargetSelectionGeometry.Frame frame = frameFor(target, width, deltaTracker);
        return TargetBoxGeometry.needsFocus(eye, frame.box(), frame.frameToWorld());
    }

    private static void collectRanges(TargetVisuals visuals, Minecraft mc, LivingEntity target) {
        if (!TargetSelectionClient.isActive() || mc.player == null) return;
        String action = TargetSelectionClient.currentActionId();
        if (action == null || action.isEmpty()) return;

        if ("claude_ban".equals(action)) {
            Vec3 center = target != null ? target.position() : mc.player.position();
            double enemyR = com.merlinkitsune.astral_dice.item.sign.ClaudeSignItem.BAN_RADIUS;
            double allyR = com.merlinkitsune.astral_dice.item.sign.ClaudeSignItem.ALLY_PERMIT_RADIUS;
            visuals.range(center, enemyR, TargetSelectionClient.COLOR_HOSTILE);
            visuals.range(center, allyR, TargetSelectionClient.COLOR_FRIENDLY);
            return;
        }
        if ("lulu_healing_slime".equals(action)) {
            Vec3 center = target != null ? target.position() : mc.player.position();
            visuals.range(center,
                    com.merlinkitsune.astral_dice.component.AstralGameplayConstants.LULU_ACTIVE_RANGE,
                    TargetSelectionClient.COLOR_HOSTILE);
            return;
        }
        if (com.merlinkitsune.astral_dice.target.GroundTargetActions.SHERRY_ACTION.equals(action)) {
            Vec3 center = mc.player.position();
            visuals.range(center,
                    com.merlinkitsune.astral_dice.item.sign.SherrySignItem.THROW_RADIUS,
                    TargetSelectionClient.COLOR_HOSTILE);
            return;
        }
        if (com.merlinkitsune.astral_dice.target.GroundTargetActions.SYKES_ACTION.equals(action)) {
            if (!TargetSelectionClient.isGroundValid()) return;
            Vec3 center = TargetSelectionClient.groundMarkerPos();
            if (center == null) return;
            visuals.range(center,
                    com.merlinkitsune.astral_dice.entity.SykeTentacleEntity.ZONE_RADIUS,
                    TargetSelectionClient.COLOR_HOSTILE);
            return;
        }
        if ("megas_orbital_bombardment".equals(action) && target != null) {
            Vec3 center = target.position();
            visuals.range(center,
                    com.merlinkitsune.astral_dice.combat.OrbitalBombardmentManager.RADIUS,
                    TargetSelectionClient.COLOR_HOSTILE);
            return;
        }
        if ("gpt_breath".equals(action) && target != null) {
            net.minecraft.world.item.ItemStack sign = com.merlinkitsune.astral_dice.item.sign.SignEquipCheck.findActiveSign(
                    mc.player, com.merlinkitsune.astral_dice.item.ModItems.GPT_SIGN.get());
            double r = com.merlinkitsune.astral_dice.item.sign.DragonSkill.radius(sign);
            Vec3 center = target.position();
            visuals.range(center, r, TargetSelectionClient.COLOR_HOSTILE);
            return;
        }
        if ("directional_blast".equals(action) && target != null) {
            Vec3 center = target.position();
            visuals.range(center,
                    com.merlinkitsune.astral_dice.combat.DamageCardFxScheduler.BLAST_RADIUS,
                    TargetSelectionClient.highlightColor(target));
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        PoseStack poseStack = event.getPoseStack();
        if (poseStack == null) return;
        DeltaTracker deltaTracker = event.getPartialTick();
        TargetSelectionClient.updateSableRay(mc, event.getCamera(), deltaTracker);

        boolean active = TargetSelectionClient.isActive();
        LivingEntity target = TargetSelectionClient.currentTarget();
        LivingEntity rejected = TargetSelectionClient.rejectedTarget();
        List<LivingEntity> nearby = TargetSelectionClient.nearbyTargets();
        if (!active && target == null && rejected == null && nearby.isEmpty()) {
            TargetOutlineCapture.clearIfIdle();
            return;
        }

        Vec3 cam = event.getCamera().getPosition();
        Vec3 point = TargetSelectionClient.isGroundAiming() ? TargetSelectionClient.groundMarkerPos() : null;
        TargetVisuals visuals = new TargetVisuals(cam, event.getCamera().rotation(), point,
                point == null ? null : TargetSelectionClient.groundMarkerTone());
        visuals.boxes.fitView(event.getProjectionMatrix());
        if (target != null && isPresent(mc, target) && !interiorFocus(mc, target, true, deltaTracker)) {
            addFrame(visuals, deltaTracker, target, WIDTH_HIT, true);
        }
        if (rejected != null && rejected != target && isPresent(mc, rejected)
                && (target != null || !interiorFocus(mc, rejected, false, deltaTracker))) {
            addFrame(visuals, deltaTracker, rejected, WIDTH_HIT_REJECTED, false);
        }
        for (LivingEntity other : nearby) {
            if (other == target || other == rejected || !isPresent(mc, other)) continue;
            addFrame(visuals, deltaTracker, other, WIDTH_NEARBY, false);
        }
        collectRanges(visuals, mc, target);

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        if (visuals.hasSolid()) {
            visuals.solid(vertices(buffers.getBuffer(PRISM), poseStack.last()));
            buffers.endBatch(PRISM);
        }
        visuals.details(vertices(buffers.getBuffer(TRANSLUCENT_FX), poseStack.last()));
        buffers.endBatch(TRANSLUCENT_FX);
        if (visuals.hasRanges()) {
            visuals.ranges(vertices(buffers.getBuffer(RANGE_GLOW), poseStack.last()));
            buffers.endBatch(RANGE_GLOW);
        }
    }

    private static void addFrame(TargetVisuals visuals, DeltaTracker deltaTracker,
                                 LivingEntity entity, float width, boolean locked) {
        TargetSelectionGeometry.Frame frame = frameFor(entity, width, deltaTracker);
        visuals.boxes.add(frame.box(), frame.frameToWorld(), width, colorOf(entity), locked);
    }

    /** 复用原先的外框计算。渲染投影与显示尺寸不能反过来参与射线判定。 */
    private static AABB borderBox(AABB outline, float lineWidth) {
        double h = lineWidth / 2.0D;
        // 兜底：盒高小于 BOTTOM_LIFT 时把下棱中心夹到上棱中心以内，避免盒被上下翻转
        // （普通实体盒高远大于 BOTTOM_LIFT，此分支不可达；t39 验证：阈值 0.0199999999999889，仅零高盒退化）
        double bottom = Math.min(outline.minY + h + BOTTOM_LIFT, outline.maxY + h);
        return new AABB(outline.minX - h, bottom, outline.minZ - h,
                outline.maxX + h, outline.maxY + h, outline.maxZ + h);
    }

    /** 命中判定和描边使用同一个外框计算。 */
    static TargetSelectionGeometry.Frame hitFrame(LivingEntity entity, DeltaTracker deltaTracker) {
        return frameFor(entity, WIDTH_HIT, deltaTracker);
    }

    private static TargetSelectionGeometry.Frame frameFor(LivingEntity entity, float width, DeltaTracker deltaTracker) {
        if (!TargetSelectionClient.usesSableTargeting()) {
            return new TargetSelectionGeometry.Frame(borderBox(TargetOutlineCapture.outlineOf(entity), width), null);
        }

        // Use the same freeze-aware interpolation as LevelRenderer for each entity.
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(!entity.level().tickRateManager().isEntityFrozen(entity));
        AABB box = borderBox(TargetOutlineCapture.interpolatedOutlineOf(entity, partialTick), width);
        return TargetSelectionSable.frame(entity, box, partialTick);
    }

    /** 实体仍在当前世界内（避免拿上一 tick 的引用渲染已移除实体） */
    private static boolean isPresent(Minecraft mc, LivingEntity entity) {
        return mc.level != null && mc.level.getEntity(entity.getId()) == entity;
    }

    private static int colorOf(LivingEntity entity) {
        return TargetSelectionClient.highlightColor(entity);
    }

    private static TargetVisuals.Vertex vertices(VertexConsumer vc, PoseStack.Pose pose) {
        return (x, y, z, rgb, a) -> {
            float r = (rgb >> 16 & 255) / 255.0F;
            float g = (rgb >> 8 & 255) / 255.0F;
            float b = (rgb & 255) / 255.0F;
            vc.addVertex(pose, x, y, z)
                    .setColor(r, g, b, a)
                    .setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(0.0F, 1.0F, 0.0F);
        };
    }
}
