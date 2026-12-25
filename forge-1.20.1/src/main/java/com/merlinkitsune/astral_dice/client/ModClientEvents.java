package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.init.ModParticles;
import com.merlinkitsune.astral_dice.screen.CardInventoryScreen;
import com.merlinkitsune.astral_dice.screen.CardChoiceScreen;
import com.merlinkitsune.astral_dice.screen.ShopCardChoiceScreen;
import com.merlinkitsune.astral_dice.screen.CardShopScreen;
import com.merlinkitsune.astral_dice.screen.ChipShopScreen;
import com.merlinkitsune.astral_dice.screen.AstralAnvilScreen;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import com.merlinkitsune.astral_dice.item.card.CardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import com.merlinkitsune.starengine.api.astral.client.AstralHudLayers;
import com.merlinkitsune.starengine.api.astral.client.AstralKeyBindings;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import com.merlinkitsune.starengine.client.ActionBarManager;
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModClientEvents {

    /**
     * 自发光「发光尘」的客户端 provider（飞星拖尾用）。贴图集合取原版 dust 的 {@code generic_0..generic_7}，
     * 见 {@code assets/astral_dice/particles/glowing_dust.json} —— {@code registerSpriteSet} 要求该 json 存在。
     */
    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.GLOWING_DUST.get(), GlowingDustParticle.Provider::new);
        event.registerSpriteSet(ModParticles.PARTICLE_LIBRARY.get(), LibraryParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        ActionBars.bindClient(ModClientEvents::showActionBar);
        // 事件效果卡：接在准星之上（瞬时动画，不遮准星本身）
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "event_card", EventCardOverlay.OVERLAY);
        // 1.20.1:registerAbove 的 id 参数是纯 path,Forge 自动拼 modid 前缀
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(),
                "damage_number", DamageNumberOverlay.INSTANCE);
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(),
                "target_select", TargetSelectOverlay.INSTANCE);
        // 锚在 RECORD_OVERLAY 之上，确保铁魔法书 mana_overlay / spell_bar 与战斗条均已完成渲染并更新 leftHeight/rightHeight。
        event.registerAbove(VanillaGuiOverlay.RECORD_OVERLAY.id(),
                "action_bar", ActionBarOverlay.INSTANCE);
        // 战斗数值 HUD（见 CombatPowerHud 类头）：
        //  防御条接在 ARMOR_LEVEL 之后 —— 原版护甲 overlay 已被 CombatPowerHud 取消，本 overlay 补位占那一行；
        //  攻击条接在 FOOD_LEVEL 之后 —— Forge 的 registerAbove 插到锚点后一位，故落在
        //  FOOD_LEVEL 与 AIR_LEVEL 之间，正好是饱食度正上方一行。
        event.registerAbove(VanillaGuiOverlay.ARMOR_LEVEL.id(),
                "defense_bar", CombatPowerHud.DEFENSE_OVERLAY);
        event.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(),
                "attack_bar", CombatPowerHud.ATTACK_OVERLAY);

        // 附属注册的 HUD 图层（B5）；1.20.1 的 overlay id 只接受 path。
        for (AstralHudLayers.Registration registration : AstralHudLayers.registered()) {
            event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), AstralHudLayers.pathOf(registration.id()),
                    (gui, graphics, partialTick, width, height) -> registration.layer().render(graphics, partialTick));
        }
    }

    /**
     * 自有实体渲染器注册（2026-10-17「路障」引入首个实体；2026-10-17 移植到本线；
     * 2026-10-18 追加「强化拒止」）。
     *
     * <p>1.20.1 的平台差异：事件类仍是 {@code net.minecraftforge.client.event.EntityRenderersEvent}，
     * 但本线订阅者是 {@code @Mod.EventBusSubscriber(…, value = Dist.CLIENT, bus = Bus.MOD)} ——
     * 专用服务端整体不加载本类，因此这里引用纯客户端的 {@link BarricadeRenderer} 是安全的
     * （与 registerGuiOverlays / onClientSetup 同一条纪律）。
     */
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.MOTORCYCLE.get(), MotorcycleRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.BARRICADE.get(), BarricadeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.REPULSION.get(), RepulsionRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SYKE_TENTACLE.get(), SykeTentacleRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SOURI_DRINK.get(), SouriDrinkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.LITTLE_SLIME.get(), LittleSlimeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.INKSHADOW_PORTAL.get(), InkShadowPortalRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GRAPPLING_HOOK.get(), GrapplingHookRenderer::new);
    }

    /** 模型层定义：`astral_dice:barricade#main` ⇒ {@link BarricadeModel#createBodyLayer()}。 */
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BarricadeModel.LAYER_LOCATION, BarricadeModel::createBodyLayer);
        event.registerLayerDefinition(RepulsionModel.LAYER_LOCATION, RepulsionModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        CardItem.setClientViewer(() -> {
            Minecraft mc = Minecraft.getInstance();
            return mc != null && mc.isSameThread() ? mc.player : null;
        });
        event.enqueueWork(() -> {
            // 卡牌商店模型的贴图含全透明像素（64×64，1030 个 alpha=0）⇒ 必须走 cutout 渲染层。
            // 该方块已在模型 JSON 里声明 "render_type": "minecraft:cutout" —— 1.20.1 的 Forge 用
            // net.minecraftforge.client.model.ExtendedBlockModelDeserializer 替换了原版解析器，它同样读取
            // render_type 并 setRenderTypeHint，最终由 ChunkRenderDispatcher#633 走 BakedModel#getRenderTypes
            // 取层 ⇒ **无需**（也**不再**）在此登记 ItemBlockRenderTypes（该 API 已弃用且对已声明 render_type
            // 的模型是 no-op）。若将来模型去掉 render_type，再考虑在此兜底。
            net.minecraft.client.gui.screens.MenuScreens.register(
                    ModMenuTypes.CARD_INVENTORY.get(), CardInventoryScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(
                    ModMenuTypes.ASTRAL_ANVIL.get(), AstralAnvilScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(
                    ModMenuTypes.PARTY_TERMINAL.get(), com.merlinkitsune.astral_dice.screen.PartyTerminalScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(
                    ModMenuTypes.CARD_SHOP.get(), CardShopScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(
                    ModMenuTypes.CHIP_SHOP.get(), ChipShopScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(
                    ModMenuTypes.CARD_CHOICE.get(), CardChoiceScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(
                    ModMenuTypes.SHOP_CARD_CHOICE.get(), ShopCardChoiceScreen::new);
        });
    }

    /** 记录并显示 ActionBar，供 HUD 避让逻辑获取当前文本宽度。 */
    public static void showActionBar(net.minecraft.network.chat.Component msg, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level != null ? mc.level.getGameTime() : 0L;
        ActionBarAvoidance.recordShow(msg, ticks, now);
        ActionBarManager.show(msg, ticks);
    }

    public static class ActionBarOverlay implements IGuiOverlay {
        public static final ActionBarOverlay INSTANCE = new ActionBarOverlay();
        private static final boolean IRONS_LOADED = net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks");

        @Override
        public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int width, int height) {
            // F1（隐藏 HUD）守卫:本线原版门槛是 `!hideGui || screen != null`,故同条件守卫是**逐例 no-op**;
            // 写成裸 `hideGui` 会在「F1 + 界面打开」时多隐藏一层（R2-04）。此处只求与 1.21.1 同形。
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui && mc.screen == null) return;
            if (mc.screen instanceof EventChoiceScreen) return;
            int offsetY = 0;
            if (IRONS_LOADED && mc.level != null && mc.font != null) {
                var msg = ActionBarAvoidance.currentMessage(mc.level.getGameTime());
                if (msg != null) {
                    int baseY = height - 68;
                    var obstacles = IronSpellbooksHudCompat.collectObstacles(mc, width, height, gui.leftHeight, gui.rightHeight);
                    offsetY = ActionBarAvoidance.computeOffsetY(width, height,
                            mc.font.width(msg), mc.font.lineHeight, baseY, obstacles);
                }
            }
            if (offsetY != 0) {
                var pose = guiGraphics.pose();
                pose.pushPose();
                try {
                    pose.translate(0, offsetY, 0);
                    ActionBarManager.render(guiGraphics, partialTick);
                } finally {
                    pose.popPose();
                }
            } else {
                ActionBarManager.render(guiGraphics, partialTick);
            }
        }
    }

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(SignAttributeTooltip.class, tooltip -> tooltip);
        event.register(SignAttributeTooltip.UpgradeRewardLine.class, tooltip -> tooltip);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KeyBindingSetup.ACTIVATE_SIGN_KEY);
        event.register(KeyBindingSetup.OPEN_CARD_INVENTORY_KEY);
        event.register(KeyBindingSetup.TARGET_SELECT_CONFIRM_KEY);
        event.register(KeyBindingSetup.TARGET_SELECT_SELF_KEY);
        event.register(KeyBindingSetup.TARGET_SELECT_CANCEL_KEY);
        // 目标选择器不注册键盘确认键：确认 = 鼠标左键、取消 = 右键+潜行 / ESC 菜单（强力胶式语义）

        // 附属注册的按键（B5）；翻译键 key.astral_dice.<id>，分类沿用本线既有分类。
        for (AstralKeyBindings.Request request : AstralKeyBindings.registered()) {
            event.register(new KeyMapping(request.translationKey(), InputConstants.Type.KEYSYM,
                    request.defaultKeyCode(), "key.categories.astral_dice"));
        }
    }

    public static class DamageNumberOverlay implements IGuiOverlay {
        public static final DamageNumberOverlay INSTANCE = new DamageNumberOverlay();

        /** 「移出扩散」的位移量(像素),与改造前一致(见本类 render 里的 ±30° 旋转)。 */
        private static final int RISE_PIXELS = 30;

        @Override
        public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int width, int height) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null || mc.level == null || mc.options.hideGui) return;

            var activeNumbers = DamageNumberStore.active();
            if (activeNumbers.isEmpty()) return;

            int screenWidth = guiGraphics.guiWidth();
            int screenHeight = guiGraphics.guiHeight();

            var poseStack = guiGraphics.pose();
            poseStack.pushPose();

            for (var number : activeNumbers) {
                if (number.entityId == player.getId()) continue;
                // 投影命中时的坐标，击杀后无须再查找实体。
                var camera = mc.gameRenderer.getMainCamera();
                var camPos = camera.getPosition();
                var clipPos = new Vector4f(
                    (float)(number.x - camPos.x),
                    (float)(number.y - camPos.y),
                    (float)(number.z - camPos.z),
                    1.0f
                );
                // 视矩阵必须与**本版本原版的世界渲染**同构(1.20.1 GameRenderer#renderLevel:1127-1128):
                //     poseStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
                //     poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
                // ⚠️ 禁止照搬 1.21.1 的写法 `new Matrix4f().rotation(camera.rotation().conjugate())`:
                //    1.21.1 原版确实用该式(neoforge 源 GameRenderer#renderLevel:1272-1273),
                //    但 1.20.1 原版的视图旋转与它**相差绕 Y 的 180° 与 pitch 符号**
                //    (1.20.1 相机四元数是 rotationYXZ(-yRot, xRot, 0),不等于该式的逆)。
                //    照搬的后果:正前方的目标算出 w<0,被下面的「相机背后」分支整段丢弃,
                //    伤害数字**永远**不绘制(生产环境实测:正前方 3 格目标 w=-3.0,1064 次 skip / 0 次 draw)。
                // 说明:ComputeCameraAngles 的 roll 只存在于事件对象里(相机不保存),正常为 0,故不参与;
                //      FOV 取 options.fov() 原值(原版 getFov(...,true) 为 private,冲刺激活时会有极小偏差)。
                var viewMatrix = new Matrix4f()
                        .rotate(Axis.XP.rotationDegrees(camera.getXRot()))
                        .rotate(Axis.YP.rotationDegrees(camera.getYRot() + 180.0F));
                double fov = mc.options.fov().get();
                var projMatrix = mc.gameRenderer.getProjectionMatrix(fov);
                var mvp = new Matrix4f(projMatrix);
                mvp.mul(viewMatrix);
                mvp.transform(clipPos);
                if (clipPos.w <= 0) continue;
                clipPos.div(clipPos.w);
                Vec3 screenPos = new Vec3(clipPos.x, clipPos.y, clipPos.z);

                double x = screenPos.x * (double) screenWidth / 2.0 + (double) screenWidth / 2.0;
                double y = -screenPos.y * (double) screenHeight / 2.0 + (double) screenHeight / 2.0;

                if (x < 0 || x > screenWidth || y < 0 || y > screenHeight) continue;

                float progress = 1.0f - (float) number.remaining / (float) DamageNumberStore.DURATION;
                int alpha = (int) ((1.0f - progress) * 255);
                int color = (alpha << 24) | (number.color & 0xFFFFFF);

                // 「移出扩散」保留原有 30 像素位移量,但方向不再是死板的竖直向上:
                // 每条数字在生成时抽到自己的 ±30° 扩散角(见 DamageNumberStore#randomSpreadRadians),
                // 按该角旋转位移向量 —— θ=0 时与改造前逐像素一致(纯向上),θ=±30° 时向左/右上方斜出。
                // 同一目标同 tick 会有红、绿两条数字(各属一个组别),加随机角后不再完全重叠。
                double rise = (double) progress * RISE_PIXELS;
                int offsetX = (int) Math.round(Math.sin(number.spreadRadians) * rise);
                int offsetY = -(int) Math.round(Math.cos(number.spreadRadians) * rise);

                // 数显只给数值、不加 "+" 前缀(2026-09-19 用户要求:攻击伤与法伤一并移除)
                String text = Integer.toString(number.damage);
                int textWidth = mc.font.width(text);
                poseStack.pushPose();
                poseStack.translate(x + offsetX - textWidth / 2.0f, y + offsetY, 0);
                poseStack.scale(1.2f, 1.2f, 1.2f);
                guiGraphics.drawString(mc.font, text, 0, 0, color, true);
                poseStack.popPose();
            }

            poseStack.popPose();
        }
    }
}
