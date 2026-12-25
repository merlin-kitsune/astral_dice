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

/**
 * 目标选择器描边渲染（仅选择者本地可见）—— **Create 强力胶式实体棱柱边框**（1.20.1 Forge 移植版）。
 *
 * <p>渲染口径（2026-09-17 用户裁决；只做边框，**不复刻胶面效果**：无棋盘纹 / 无簇高亮 / 无余辉），
 * 与 1.21.1 逐条对等：
 * <ul>
 *   <li>RenderType 由公开 API {@code RenderType.create} 构造：
 *       {@code DefaultVertexFormat.NEW_ENTITY} + {@code VertexFormat.Mode.QUADS} + 缓冲 256 +
 *       {@code affectsCrumbling=false, sortOnUpload=false}；shader {@code RENDERTYPE_ENTITY_SOLID_SHADER}；
 *       半透明关闭（{@code NO_TRANSPARENCY}）；{@code LEQUAL_DEPTH_TEST} + {@code COLOR_DEPTH_WRITE} +
 *       {@code CULL} + {@code LIGHTMAP} + {@code OVERLAY}；{@code createCompositeState(false)}；
 *       纹理 = 16×16 不透明白色纹理 {@code assets/astral_dice/textures/special/blank.png}
 *       （颜色完全由顶点色给出）；</li>
 *   <li>每条边 = 一个棱柱，每棱柱 4 个侧面四边形（半宽 = 线宽/2，不含端面）；12 条边共 48 面；</li>
 *   <li>顶点：{@code FULL_BRIGHT}（{@code uv2}）+ {@code NO_OVERLAY}，UV 取 0,0，法线 (0,1,0)
 *       —— 恒亮光照下法线不参与着色，取值仅按口径固定；</li>
 *   <li>渲染 stage = {@code AFTER_ENTITIES}（Sodium 不整体替换 {@code LevelRenderer.renderLevel}、
 *       Iris 保留事件点，与既有验证一致）；</li>
 *   <li>线宽三档：命中目标 1/16、命中但不可选 1/24、半径内其它可选目标 **1/128**（取最近 ≤24 个；
 *       第三档于 2026-09-19 由 1/64 收细一半，加大「已指向 / 未指向」的区分度）；</li>
 *   <li>框所套的盒 = **可见外框**（碰撞盒 ∪ {@link TargetOutlineCapture} 实测的模型外框）再外扩半线宽
 *       —— 不直接用碰撞盒（1.20.1 同样无覆盖模型外框的原版 API，详见
 *       {@link TargetOutlineCapture} 的根因说明）。</li>
 * </ul>
 *
 * <p>配色保留旧口径：友方 {@code 0x55FF55} / 敌对 {@code 0xFF5555} / 中立 {@code 0xFFFF55}。
 *
 * <h2>1.20.1 平台差异（与 1.21.1 的逐条对照）</h2>
 * <ul>
 *   <li><b>状态常量取名方式不同</b>：1.21.1（NeoForge）里 {@code RenderStateShard.NO_TRANSPARENCY} 等
 *       可直接引用；<b>1.20.1 的这些常量是 {@code protected static final}（包外不可见）</b>，
 *       且 {@code RenderType} 本身是 {@code RenderStateShard} 的子类（vanilla 正是靠子类身份按简单名使用它们）。
 *       故这里用同样合法的公开途径：{@link States} 以 {@code RenderStateShard} 子类身份把所需常量
 *       **只读再导出**（子类体内按简单名访问继承来的 protected 静态成员，JLS 6.6.2.1），
 *       不引入 mixin 访问器、也不动 access transformer —— 于是本 RenderType 的
 *       CompositeState 与 1.21.1 逐项相同（唯一差别是"怎么拿到那个常量对象"）。</li>
 *   <li><b>顶点 API 是 1.20.1 形态</b>：{@code vertex(Matrix4f,x,y,z).color(r,g,b,a).uv(u,v)
 *       .overlayCoords(...).uv2(...).normal(...).endVertex()}（1.21.1 是
 *       {@code addVertex(pose,...).setColor/setUv/setOverlay/setLight/setNormal}）。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class TargetSelectionHighlighter {
    /** 16×16 纯白全不透明纹理（棱柱颜色 100% 由顶点色决定，纹理只是 shader 的必需采样源） */
    private static final ResourceLocation BLANK_TEXTURE =
            new ResourceLocation(AstralDiceMod.MODID, "textures/special/blank.png");

    /** 线宽三档（半宽 = 线宽 / 2）—— 2026-09-19「未指向的目标外框变细」把第三档由 1/64 收到 1/128 */
    private static final float WIDTH_HIT = 1.0F / 16.0F;
    private static final float WIDTH_HIT_REJECTED = 1.0F / 24.0F;
    private static final float WIDTH_NEARBY = 1.0F / 128.0F;

    /**
     * 底部抬升余量（格）：下棱最低点抬到可见外框底面（≈ 脚底 / 地面方块顶面）之上，
     * 避免下棱柱嵌进地面方块并与之共面造成深度测试打架（2026-09-18 用户要求「外框底部向上抬升」）。
     */
    private static final double BOTTOM_LIFT = 0.02D;

    /** 实体棱柱描边通道（公开 API 构造；`endBatch(PRISM)` 收尾） */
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

    private TargetSelectionHighlighter() {
    }

    private static float effectTimeSeconds() {
        return (System.nanoTime() / 1_000_000_000.0F) % 1000.0F;
    }

    private static void emitActiveRangeFields(TargetRangeFieldGeometry.Vertex sink, Minecraft mc, Vec3 cam,
                                              LivingEntity target, float timeSec) {
        if (!TargetSelectionClient.isActive() || mc.player == null) return;
        String action = TargetSelectionClient.currentActionId();
        if (action == null || action.isEmpty()) return;

        if ("claude_ban".equals(action)) {
            Vec3 center = target != null ? target.position() : mc.player.position();
            double ox = center.x - cam.x, oy = center.y - cam.y, oz = center.z - cam.z;
            TargetRangeFieldGeometry.Vertex shifted = (x, y, z, r, g, b, a) ->
                    sink.put((float) (x + ox), (float) (y + oy), (float) (z + oz), r, g, b, a);
            double enemyR = com.merlinkitsune.astral_dice.item.sign.ClaudeSignItem.BAN_RADIUS;
            double allyR = com.merlinkitsune.astral_dice.item.sign.ClaudeSignItem.ALLY_PERMIT_RADIUS;
            TargetRangeFieldGeometry.emitPulsingField(shifted, 0.0D, enemyR, TargetSelectionClient.COLOR_HOSTILE, timeSec, true);
            TargetRangeFieldGeometry.emitDividerRing(shifted, enemyR - 0.03D, enemyR + 0.05D, 0xFFFFFF, 0.90F);
            TargetRangeFieldGeometry.emitPulsingField(shifted, enemyR + 0.05D, allyR, TargetSelectionClient.COLOR_FRIENDLY, timeSec, true);
            return;
        }
        if ("lulu_healing_slime".equals(action)) {
            Vec3 center = target != null ? target.position() : mc.player.position();
            double ox = center.x - cam.x, oy = center.y - cam.y, oz = center.z - cam.z;
            TargetRangeFieldGeometry.Vertex shifted = (x, y, z, r, g, b, a) ->
                    sink.put((float) (x + ox), (float) (y + oy), (float) (z + oz), r, g, b, a);
            TargetRangeFieldGeometry.emitPulsingField(shifted, 0.0D,
                    com.merlinkitsune.astral_dice.component.AstralGameplayConstants.LULU_ACTIVE_RANGE,
                    TargetSelectionClient.COLOR_HOSTILE, timeSec, true);
            return;
        }
        if (com.merlinkitsune.astral_dice.target.GroundTargetActions.SHERRY_ACTION.equals(action)) {
            Vec3 center = mc.player.position();
            double ox = center.x - cam.x, oy = center.y - cam.y, oz = center.z - cam.z;
            TargetRangeFieldGeometry.Vertex shifted = (x, y, z, r, g, b, a) ->
                    sink.put((float) (x + ox), (float) (y + oy), (float) (z + oz), r, g, b, a);
            TargetRangeFieldGeometry.emitPulsingField(shifted, 0.0D,
                    com.merlinkitsune.astral_dice.item.sign.SherrySignItem.THROW_RADIUS,
                    TargetSelectionClient.COLOR_HOSTILE, timeSec, true);
            return;
        }
        if (com.merlinkitsune.astral_dice.target.GroundTargetActions.SYKES_ACTION.equals(action)) {
            if (!TargetSelectionClient.isGroundValid()) return;
            Vec3 center = TargetSelectionClient.groundMarkerPos();
            if (center == null) return;
            double ox = center.x - cam.x, oy = center.y - cam.y, oz = center.z - cam.z;
            TargetRangeFieldGeometry.Vertex shifted = (x, y, z, r, g, b, a) ->
                    sink.put((float) (x + ox), (float) (y + oy), (float) (z + oz), r, g, b, a);
            TargetRangeFieldGeometry.emitPulsingField(shifted, 0.0D,
                    com.merlinkitsune.astral_dice.entity.SykeTentacleEntity.ZONE_RADIUS,
                    TargetSelectionClient.COLOR_HOSTILE, timeSec, true);
            return;
        }
        if ("megas_orbital_bombardment".equals(action) && target != null) {
            Vec3 center = target.position();
            double ox = center.x - cam.x, oy = center.y - cam.y, oz = center.z - cam.z;
            TargetRangeFieldGeometry.Vertex shifted = (x, y, z, r, g, b, a) ->
                    sink.put((float) (x + ox), (float) (y + oy), (float) (z + oz), r, g, b, a);
            TargetRangeFieldGeometry.emitPulsingField(shifted, 0.0D,
                    com.merlinkitsune.astral_dice.combat.OrbitalBombardmentManager.RADIUS,
                    TargetSelectionClient.COLOR_HOSTILE, timeSec, true);
            return;
        }
        if ("gpt_breath".equals(action) && target != null) {
            net.minecraft.world.item.ItemStack sign = com.merlinkitsune.astral_dice.item.sign.SignEquipCheck.findActiveSign(
                    mc.player, com.merlinkitsune.astral_dice.item.ModItems.GPT_SIGN.get());
            double r = com.merlinkitsune.astral_dice.item.sign.DragonSkill.radius(sign);
            Vec3 center = target.position();
            double ox = center.x - cam.x, oy = center.y - cam.y, oz = center.z - cam.z;
            TargetRangeFieldGeometry.Vertex shifted = (x, y, z, cr, cg, cb, ca) ->
                    sink.put((float) (x + ox), (float) (y + oy), (float) (z + oz), cr, cg, cb, ca);
            TargetRangeFieldGeometry.emitPulsingField(shifted, 0.0D, r, TargetSelectionClient.COLOR_HOSTILE, timeSec, true);
            return;
        }
        if ("directional_blast".equals(action) && target != null) {
            Vec3 center = target.position();
            double ox = center.x - cam.x, oy = center.y - cam.y, oz = center.z - cam.z;
            TargetRangeFieldGeometry.Vertex shifted = (x, y, z, r, g, b, a) ->
                    sink.put((float) (x + ox), (float) (y + oy), (float) (z + oz), r, g, b, a);
            TargetRangeFieldGeometry.emitPulsingField(shifted, 0.0D,
                    com.merlinkitsune.astral_dice.combat.DamageCardFxScheduler.BLAST_RADIUS,
                    TargetSelectionClient.highlightColor(target), timeSec, true);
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
        float timeSec = effectTimeSeconds();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);
        PoseStack.Pose pose = poseStack.last();
        if (target != null || rejected != null || !nearby.isEmpty()) {
            VertexConsumer consumer = buffers.getBuffer(PRISM);
            if (target != null && isPresent(mc, target)) {
                TargetBoxGeometry.emitSolidCore((x, y, z, r, g, b, a) -> putVertex(consumer, pose, x, y, z, r, g, b, a),
                        borderBox(target, WIDTH_HIT), WIDTH_HIT, colorOf(target), timeSec, true);
            }
            if (rejected != null && rejected != target && isPresent(mc, rejected)) {
                TargetBoxGeometry.emitSolidCore((x, y, z, r, g, b, a) -> putVertex(consumer, pose, x, y, z, r, g, b, a),
                        borderBox(rejected, WIDTH_HIT_REJECTED), WIDTH_HIT_REJECTED, colorOf(rejected), timeSec, false);
            }
            for (LivingEntity other : nearby) {
                if (other == target || other == rejected) continue;
                if (!isPresent(mc, other)) continue;
                TargetBoxGeometry.emitSolidCore((x, y, z, r, g, b, a) -> putVertex(consumer, pose, x, y, z, r, g, b, a),
                        borderBox(other, WIDTH_NEARBY), WIDTH_NEARBY, colorOf(other), timeSec, false);
            }
            buffers.endBatch(PRISM);
        }
        poseStack.popPose();

        VertexConsumer fx = buffers.getBuffer(TRANSLUCENT_FX);
        PoseStack.Pose fxPose = poseStack.last();
        TargetBoxGeometry.QuadVertex fxWorld = (x, y, z, r, g, b, a) ->
                putVertex(fx, fxPose, (float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z), r, g, b, a);
        if (target != null && isPresent(mc, target)) {
            TargetBoxGeometry.emitGlowHalo(fxWorld, borderBox(target, WIDTH_HIT), WIDTH_HIT, colorOf(target), timeSec, true);
        }
        if (rejected != null && rejected != target && isPresent(mc, rejected)) {
            TargetBoxGeometry.emitGlowHalo(fxWorld, borderBox(rejected, WIDTH_HIT_REJECTED), WIDTH_HIT_REJECTED, colorOf(rejected), timeSec, false);
        }
        for (LivingEntity other : nearby) {
            if (other == target || other == rejected) continue;
            if (!isPresent(mc, other)) continue;
            TargetBoxGeometry.emitGlowHalo(fxWorld, borderBox(other, WIDTH_NEARBY), WIDTH_NEARBY, colorOf(other), timeSec, false);
        }
        emitActiveRangeFields((x, y, z, r, g, b, a) -> putVertex(fx, fxPose, x, y, z, r, g, b, a), mc, cam, target, timeSec);
        buffers.endBatch(TRANSLUCENT_FX);

        if (TargetSelectionClient.isGroundAiming() && TargetSelectionClient.groundMarkerPos() != null) {
            TargetMarkerRenderer.render(poseStack, buffers, cam,
                    TargetSelectionClient.groundMarkerPos(), TargetSelectionClient.groundMarkerTone());
        }
    }

    /**
     * 边框中心线所走的盒：**可见外框**（碰撞盒 ∪ 本帧实测模型外框，见 {@link TargetOutlineCapture}）
     * 再按半线宽外扩 —— 于是棱柱内表面正好贴在可见外框上（生物任何可见部位都不会穿过边框），
     * 外表面在可见外框之外半个线宽以上。**只外扩、绝不内缩**（旧实现直接用碰撞盒，导致
     * 僵尸双臂 / 蜘蛛八条腿 / 马颈头跑到边框之外，即 1.21.1 侧已修复的缺陷，本线同样不得继承）。
     *
     * <p><b>底面单独抬升（2026-09-18 用户要求「外框底部向上抬升，避免嵌入地面造成闪烁」）</b>：
     * 站在地面上的实体，其可见外框底面 ≈ 脚底 ≈ 地面方块顶面；若照旧按半线宽外扩，下棱柱占据
     * {@code [minY-h, minY+h]}，下半段会**嵌进地面方块顶面并与之共面** ⇒ 深度测试打架（画面闪烁）。
     * 故下棱中心改为 {@code minY + h + BOTTOM_LIFT}：下棱最低点 = {@code minY + BOTTOM_LIFT}，严格位于
     * 脚底平面之上，整根下棱柱离地；左右 / 前后 / 顶部仍按半线宽外扩，贴肉关系逐条不变。
     */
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

    /**
     * 沿 AABB 的 12 条边各画一个方形棱柱（半宽 = lineWidth / 2）。
     *
     * <p>棱柱沿边的两端各外扩半宽：相邻棱柱在角点处互相补全，避免 12 个角上留下缺口。
     */
    private static void emitPrismBorder(VertexConsumer vc, PoseStack.Pose pose, AABB box, float lineWidth, int color) {
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        double h = lineWidth / 2.0D;
        double minX = box.minX, minY = box.minY, minZ = box.minZ;
        double maxX = box.maxX, maxY = box.maxY, maxZ = box.maxZ;

        // 4 条 X 轴棱（y ∈ {minY,maxY} × z ∈ {minZ,maxZ}）：侧面为 ±Y / ±Z
        for (double y : new double[]{minY, maxY}) {
            for (double z : new double[]{minZ, maxZ}) {
                emitBoxSides(vc, pose, minX - h, maxX + h, y - h, y + h, z - h, z + h, Axis.X, r, g, b);
            }
        }
        // 4 条 Y 轴棱（x ∈ {minX,maxX} × z ∈ {minZ,maxZ}）：侧面为 ±X / ±Z
        for (double x : new double[]{minX, maxX}) {
            for (double z : new double[]{minZ, maxZ}) {
                emitBoxSides(vc, pose, x - h, x + h, minY - h, maxY + h, z - h, z + h, Axis.Y, r, g, b);
            }
        }
        // 4 条 Z 轴棱（x ∈ {minX,maxX} × y ∈ {minY,maxY}）：侧面为 ±X / ±Y
        for (double x : new double[]{minX, maxX}) {
            for (double y : new double[]{minY, maxY}) {
                emitBoxSides(vc, pose, x - h, x + h, y - h, y + h, minZ - h, maxZ + h, Axis.Z, r, g, b);
            }
        }
    }

    /** 棱柱的轴向（该轴上不发端面） */
    private enum Axis { X, Y, Z }

    /**
     * 发一个轴对齐盒子的 4 个侧面（不含垂直于 {@code axis} 的两个端面）。
     *
     * <p>每个四边形都用 {@link #emitQuad} 的朝外方向判据保证顶点顺序为「从外侧看逆时针」
     * —— RenderType 开了 {@code CULL}，顺序写反会被整面剔除（静默不可见的视觉回归），
     * 故这里不做人工推断，改由叉积符号自动纠正。
     */
    private static void emitBoxSides(VertexConsumer vc, PoseStack.Pose pose,
                                     double x0, double x1, double y0, double y1, double z0, double z1,
                                     Axis axis, float r, float g, float b) {
        float fx0 = (float) x0, fx1 = (float) x1;
        float fy0 = (float) y0, fy1 = (float) y1;
        float fz0 = (float) z0, fz1 = (float) z1;

        if (axis != Axis.X) {
            // ±X 两面
            emitQuad(vc, pose, fx1, fy0, fz0, fx1, fy0, fz1, fx1, fy1, fz1, fx1, fy1, fz0, 1, 0, 0, r, g, b);
            emitQuad(vc, pose, fx0, fy0, fz0, fx0, fy0, fz1, fx0, fy1, fz1, fx0, fy1, fz0, -1, 0, 0, r, g, b);
        }
        if (axis != Axis.Y) {
            // ±Y 两面
            emitQuad(vc, pose, fx0, fy1, fz0, fx1, fy1, fz0, fx1, fy1, fz1, fx0, fy1, fz1, 0, 1, 0, r, g, b);
            emitQuad(vc, pose, fx0, fy0, fz0, fx1, fy0, fz0, fx1, fy0, fz1, fx0, fy0, fz1, 0, -1, 0, r, g, b);
        }
        if (axis != Axis.Z) {
            // ±Z 两面
            emitQuad(vc, pose, fx0, fy0, fz1, fx1, fy0, fz1, fx1, fy1, fz1, fx0, fy1, fz1, 0, 0, 1, r, g, b);
            emitQuad(vc, pose, fx0, fy0, fz0, fx1, fy0, fz0, fx1, fy1, fz0, fx0, fy1, fz0, 0, 0, -1, r, g, b);
        }
    }

    /**
     * 发一个四边形；顶点按 (a,b,c,d) 给，顺序不作为前提 —— 用叉积 (b-a)×(c-a) 与朝外方向
     * {@code (ox,oy,oz)} 的符号判定，必要时反转顺序，保证正面朝向观察者（GL_CCW + CULL）。
     */
    private static void emitQuad(VertexConsumer vc, PoseStack.Pose pose,
                                 float ax, float ay, float az,
                                 float bx, float by, float bz,
                                 float cx, float cy, float cz,
                                 float dx, float dy, float dz,
                                 float ox, float oy, float oz,
                                 float r, float g, float b) {
        float e1x = bx - ax, e1y = by - ay, e1z = bz - az;
        float e2x = cx - ax, e2y = cy - ay, e2z = cz - az;
        float nx = e1y * e2z - e1z * e2y;
        float ny = e1z * e2x - e1x * e2z;
        float nz = e1x * e2y - e1y * e2x;
        if (nx * ox + ny * oy + nz * oz < 0.0F) {
            emitVertices(vc, pose, ax, ay, az, dx, dy, dz, cx, cy, cz, bx, by, bz, r, g, b);
        } else {
            emitVertices(vc, pose, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, r, g, b);
        }
    }

    private static void emitVertices(VertexConsumer vc, PoseStack.Pose pose,
                                     float ax, float ay, float az,
                                     float bx, float by, float bz,
                                     float cx, float cy, float cz,
                                     float dx, float dy, float dz,
                                     float r, float g, float b) {
        putVertex(vc, pose, ax, ay, az, r, g, b);
        putVertex(vc, pose, bx, by, bz, r, g, b);
        putVertex(vc, pose, cx, cy, cz, r, g, b);
        putVertex(vc, pose, dx, dy, dz, r, g, b);
    }

    /** 顶点写入（1.20.1 的顶点 API 形态：显式 {@code endVertex()} 收尾） */
    private static void putVertex(VertexConsumer vc, PoseStack.Pose pose,
                                  float x, float y, float z, float r, float g, float b) {
        putVertex(vc, pose, x, y, z, r, g, b, 1.0F);
    }

    private static void putVertex(VertexConsumer vc, PoseStack.Pose pose,
                                  float x, float y, float z, float r, float g, float b, float a) {
        vc.vertex(pose.pose(), x, y, z)
                .color(r, g, b, a)
                .uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
