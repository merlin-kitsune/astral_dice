package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** 将既有选取外框、选点与范围交给三线共享的几何层。只绘制，不改变命中盒。 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class TargetSelectionHighlighter {
    /** 16×16 纯白全不透明纹理（几何颜色 100% 由顶点色决定，纹理只是 shader 的必需采样源） */
    private static final ResourceLocation BLANK_TEXTURE =
            new ResourceLocation(AstralDiceMod.MODID, "textures/special/blank.png");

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
                    .setShaderState(States.SHADER_ENTITY_SOLID)
                    .setTextureState(States.blankTexture(BLANK_TEXTURE))
                    .setTransparencyState(States.TRANSPARENCY_NONE)
                    .setDepthTestState(States.DEPTH_TEST_LEQUAL)
                    .setWriteMaskState(States.WRITE_MASK_COLOR_DEPTH)
                    .setCullState(States.CULL_BACK)
                    .setLightmapState(States.LIGHTMAP_ON)
                    .setOverlayState(States.OVERLAY_ON)
                    .createCompositeState(false));

    private static final RenderType TRANSLUCENT_FX = RenderType.create(
            "astral_dice_target_fx",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1024,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(States.SHADER_ENTITY_TRANSLUCENT)
                    .setTextureState(States.blankTexture(BLANK_TEXTURE))
                    .setTransparencyState(States.TRANSPARENCY_TRANSLUCENT)
                    .setDepthTestState(States.DEPTH_TEST_LEQUAL)
                    .setWriteMaskState(States.WRITE_MASK_COLOR)
                    .setCullState(States.CULL_NONE)
                    .setLightmapState(States.LIGHTMAP_ON)
                    .setOverlayState(States.OVERLAY_ON)
                    .createCompositeState(false));

    // Match the 26.1.2 range material without changing the marker or frame pass.
    private static final RenderType RANGE_GLOW = RenderType.entityTranslucentEmissive(BLANK_TEXTURE, false);

    private TargetSelectionHighlighter() {
    }

    static boolean interiorFocus(Minecraft mc, LivingEntity target, boolean locked) {
        if (!mc.options.getCameraType().isFirstPerson() || (mc.options.hideGui && mc.screen == null) || !isPresent(mc, target)) return false;
        float width = locked ? WIDTH_HIT : WIDTH_HIT_REJECTED;
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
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

    /**
     * {@code RenderStateShard} 的「只读再导出」子类。
     *
     * <p>用途只有一个：1.20.1 的 {@code NO_TRANSPARENCY} / {@code LEQUAL_DEPTH_TEST} /
     * {@code COLOR_DEPTH_WRITE} / {@code CULL} / {@code LIGHTMAP} / {@code OVERLAY} /
     * {@code RENDERTYPE_ENTITY_SOLID_SHADER} 都是 {@code protected static final}，
     * 而本类不在 {@code net.minecraft.client.renderer} 包内 —— 但**子类按简单名访问继承的 protected
     * 静态成员是合法的**（vanilla {@code RenderType} 就是这么用的）。这些常量本身**不复制、不重建**，
     * 仍是原版同一个对象实例（`==` 同一），故 PRISM 的行为与 1.21.1 完全一致。
     */
    private static final class States extends RenderStateShard {
        private States() {
            super("astral_dice_prism_states", () -> {
            }, () -> {
            });
        }

        static final ShaderStateShard SHADER_ENTITY_SOLID = RENDERTYPE_ENTITY_SOLID_SHADER;
        static final ShaderStateShard SHADER_ENTITY_TRANSLUCENT = RENDERTYPE_ENTITY_TRANSLUCENT_SHADER;
        static final TransparencyStateShard TRANSPARENCY_NONE = NO_TRANSPARENCY;
        static final TransparencyStateShard TRANSPARENCY_TRANSLUCENT = TRANSLUCENT_TRANSPARENCY;
        static final DepthTestStateShard DEPTH_TEST_LEQUAL = LEQUAL_DEPTH_TEST;
        static final WriteMaskStateShard WRITE_MASK_COLOR_DEPTH = COLOR_DEPTH_WRITE;
        static final WriteMaskStateShard WRITE_MASK_COLOR = COLOR_WRITE;
        static final CullStateShard CULL_BACK = CULL;
        static final CullStateShard CULL_NONE = NO_CULL;
        static final LightmapStateShard LIGHTMAP_ON = LIGHTMAP;
        static final OverlayStateShard OVERLAY_ON = OVERLAY;

        static TextureStateShard blankTexture(ResourceLocation location) {
            return new TextureStateShard(location, false, false);
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        PoseStack poseStack = event.getPoseStack();
        if (poseStack == null) return;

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
        TargetVisuals visuals = new TargetVisuals(cam, TargetBoxGeometry.forgeView(
                event.getCamera().getYRot(), event.getCamera().getXRot()), point,
                point == null ? null : TargetSelectionClient.groundMarkerTone());
        visuals.boxes.fitView(event.getProjectionMatrix());
        if (target != null && isPresent(mc, target) && !interiorFocus(mc, target, true)) {
            addFrame(visuals, target, WIDTH_HIT, true);
        }
        if (rejected != null && rejected != target && isPresent(mc, rejected)
                && (target != null || !interiorFocus(mc, rejected, false))) {
            addFrame(visuals, rejected, WIDTH_HIT_REJECTED, false);
        }
        for (LivingEntity other : nearby) {
            if (other == target || other == rejected || !isPresent(mc, other)) continue;
            addFrame(visuals, other, WIDTH_NEARBY, false);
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
            vc.vertex(pose.pose(), x, y, z)
                    .color(r, g, b, a)
                    .uv(0.0F, 0.0F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(LightTexture.FULL_BRIGHT)
                    .normal(pose.normal(), 0.0F, 1.0F, 0.0F)
                    .endVertex();
        };
    }
}
