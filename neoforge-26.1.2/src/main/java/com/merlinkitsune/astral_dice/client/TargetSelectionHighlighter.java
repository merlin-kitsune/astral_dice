package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import org.joml.Matrix4fc;

import java.util.List;

/** 将既有选取外框、选点与范围交给三线共享的几何层。只绘制，不改变命中盒。 */
@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class TargetSelectionHighlighter {
    /** 16×16 纯白全不透明纹理（几何颜色 100% 由顶点色决定，纹理只是 shader 的必需采样源） */
    private static final Identifier BLANK_TEXTURE =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/special/blank.png");

    /** 保留原三档外框尺寸和命中语义，视觉线宽独立计算。 */
    private static final float WIDTH_HIT = 1.0F / 16.0F;
    private static final float WIDTH_HIT_REJECTED = 1.0F / 24.0F;
    private static final float WIDTH_NEARBY = 1.0F / 128.0F;

    /**
     * 底部抬升余量（格）：下棱最低点抬到可见外框底面（≈ 脚底 / 地面方块顶面）之上，
     * 避免下棱柱嵌进地面方块并与之共面造成深度测试打架（2026-09-18 用户要求「外框底部向上抬升」）。
     */
    private static final double BOTTOM_LIFT = 0.02D;

    // The public camera state precedes the bob/hurt transforms in 26.1.2.
    // Keep the render-thread matrix only until this world's geometry submission.
    private static Matrix4fc worldProjection;

    public static void captureWorldProjection(Matrix4fc matrix) {
        worldProjection = matrix;
    }

    private TargetSelectionHighlighter() {
    }

    static boolean interiorFocus(Minecraft mc, LivingEntity target, boolean locked) {
        if (!mc.options.getCameraType().isFirstPerson() || (mc.options.hideGui && mc.screen == null) || !isPresent(mc, target)) return false;
        float width = locked ? WIDTH_HIT : WIDTH_HIT_REJECTED;
        Vec3 eye = mc.gameRenderer.getMainCamera().position();
        return TargetBoxGeometry.needsFocus(eye, borderBox(target, width), null);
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
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        Matrix4fc projection = worldProjection;
        worldProjection = null;
        if (!TargetSelectionClient.isActive()) {
            TargetOutlineCapture.clearIfIdle();
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        LivingEntity target = TargetSelectionClient.currentTarget();
        LivingEntity rejected = TargetSelectionClient.rejectedTarget();
        List<LivingEntity> nearby = TargetSelectionClient.nearbyTargets();

        PoseStack poseStack = event.getPoseStack();
        if (poseStack == null) return;
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        if (collector == null) return;
        RenderType prism = RenderTypes.entitySolid(BLANK_TEXTURE);
        // 双面，保留地形深度测试，透明光晕只写颜色，避免遮断后续粒子。
        RenderType fxType = RenderTypes.entityTranslucentEmissive(BLANK_TEXTURE, false);
        var camera = event.getLevelRenderState().cameraRenderState;
        Vec3 cam = camera.pos;
        Vec3 point = TargetSelectionClient.isGroundAiming() ? TargetSelectionClient.groundMarkerPos() : null;
        TargetVisuals visuals = new TargetVisuals(cam, camera.orientation, point,
                point == null ? null : TargetSelectionClient.groundMarkerTone());
        visuals.boxes.fitView(projection != null ? projection : camera.projectionMatrix);
        LivingEntity focus = target != null ? target : rejected;
        boolean inHud = TargetSelectOverlay.INSTANCE.consumeFocus(focus);
        if (target != null && isPresent(mc, target) && !inHud) {
            addFrame(visuals, target, WIDTH_HIT, true);
        }
        if (rejected != null && rejected != target && isPresent(mc, rejected) && !(inHud && focus == rejected)) {
            addFrame(visuals, rejected, WIDTH_HIT_REJECTED, false);
        }
        for (LivingEntity other : nearby) {
            if (other == target || other == rejected || !isPresent(mc, other)) continue;
            addFrame(visuals, other, WIDTH_NEARBY, false);
        }
        collectRanges(visuals, mc, target);

        // Deferred callbacks consume only this frame's camera-relative geometry.
        if (visuals.hasSolid()) {
            collector.submitCustomGeometry(poseStack, prism,
                    (pose, buffer) -> visuals.solid(vertices(buffer, pose)));
        }
        collector.submitCustomGeometry(poseStack, fxType,
                (pose, buffer) -> visuals.accents(vertices(buffer, pose)));
    }

    private static void addFrame(TargetVisuals visuals, LivingEntity entity, float width, boolean locked) {
        visuals.boxes.add(borderBox(entity, width), null, width, colorOf(entity), locked);
    }

    /** 复用原先的外框计算。渲染投影与显示尺寸不能反过来参与射线判定。 */
    private static AABB borderBox(LivingEntity entity, float lineWidth) {
        double h = lineWidth / 2.0D;
        AABB outline = TargetOutlineCapture.outlineOf(entity);
        // 兜底：盒高小于 BOTTOM_LIFT 时把下棱中心夹到上棱中心以内，避免盒被上下翻转
        // （普通实体盒高远大于 BOTTOM_LIFT，此分支不可达；t39 验证：阈值 0.0199999999999889，仅零高盒退化）
        double bottom = Math.min(outline.minY + h + BOTTOM_LIFT, outline.maxY + h);
        return new AABB(outline.minX - h, bottom, outline.minZ - h,
                outline.maxX + h, outline.maxY + h, outline.maxZ + h);
    }

    /**
     * 「已指向」判定所用的外框盒 —— 与渲染**同一个盒**（线宽取命中档 {@link #WIDTH_HIT}）。
     *
     * <p>2026-09-19 用户要求「目标选择器只需指向目标外框范围即视为指向,不必完全对准目标本身」:
     * 准星判定（{@link TargetSelectionClient}）必须与这里的描边几何**同源**,否则会出现
     * 「看着在框里、却点不中」的观感缺陷。故把渲染用的 {@link #borderBox(LivingEntity, float)}
     * 暴露成包内方法供判定复用。
     *
     * <p>26.1.2 移植：与 1.21.1 基准逐字同形（纯几何 + {@link TargetOutlineCapture#outlineOf}，
     * 无版本相关 API）；调用方 {@code client/TargetSelectionClient#pickFrameTarget} 用
     * {@code AABB#contains(Vec3)}（视点已在盒内 ⇒ 距离 0）与 {@code AABB#clip(Vec3, Vec3)} 取最近命中。
     */
    static AABB hitFrameBox(LivingEntity entity) {
        return borderBox(entity, WIDTH_HIT);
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
                    .setLight(LightCoordsUtil.FULL_BRIGHT)
                    .setNormal(0.0F, 1.0F, 0.0F);
        };
    }
}
