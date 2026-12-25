package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.init.ModParticles;
import com.merlinkitsune.astral_dice.screen.AstralAnvilScreen;
import com.merlinkitsune.astral_dice.screen.CardInventoryScreen;
import com.merlinkitsune.astral_dice.screen.CardChoiceScreen;
import com.merlinkitsune.astral_dice.screen.ShopCardChoiceScreen;
import com.merlinkitsune.astral_dice.screen.CardShopScreen;
import com.merlinkitsune.astral_dice.screen.ChipShopScreen;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import net.minecraft.client.DeltaTracker;
import com.merlinkitsune.astral_dice.item.card.CardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import com.merlinkitsune.starengine.api.astral.client.AstralHudLayers;
import com.merlinkitsune.starengine.api.astral.client.AstralKeyBindings;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import com.merlinkitsune.starengine.client.ActionBarManager;
@Mod(value = AstralDiceMod.MODID, dist = Dist.CLIENT)
public class ModClientEvents {
    public ModClientEvents(IEventBus modEventBus) {
        modEventBus.register(ModClientEvents.class);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        CardItem.setClientViewer(() -> {
            Minecraft mc = Minecraft.getInstance();
            return mc != null && mc.isSameThread() ? mc.player : null;
        });
    }

    @SubscribeEvent
    public static void hideInternalSignEffects(RegisterClientExtensionsEvent event) {
        // 旧存档中的迅捷可能仍带有显示标记。
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) {
                return false;
            }

            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) {
                return false;
            }
        }, ModEffects.FEN_SWIFTNESS, ModEffects.JILL_SWIFTNESS, ModEffects.INKSHADOW_PLACING);
    }

    // 菜单界面注册:本类带 @EventBusSubscriber(Dist.CLIENT),**在专用服务端整体不会被加载**,
    // 故此处引用纯客户端的 CardInventoryScreen 是安全的。
    // ⚠️ 不要把这个注册挪回 AstralDiceMod(主入口类服务端也加载,运行时 dist 分支拦不住符号解析),
    // 与 forge-1.20.1 侧 ModClientEvents#onClientSetup 的写法保持对等。
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.CARD_INVENTORY.get(), CardInventoryScreen::new);
        event.register(ModMenuTypes.CARD_SHOP.get(), CardShopScreen::new);
        event.register(ModMenuTypes.CHIP_SHOP.get(), ChipShopScreen::new);
        event.register(ModMenuTypes.CARD_CHOICE.get(), CardChoiceScreen::new);
        event.register(ModMenuTypes.SHOP_CARD_CHOICE.get(), ShopCardChoiceScreen::new);
        event.register(ModMenuTypes.ASTRAL_ANVIL.get(), AstralAnvilScreen::new);
        event.register(ModMenuTypes.PARTY_TERMINAL.get(), com.merlinkitsune.astral_dice.screen.PartyTerminalScreen::new);
    }

    /**
     * 自有实体渲染器注册（2026-10-17「路障」引入首个实体；2026-10-18 追加「强化拒止」）。
     *
     * <p>本类带 `@EventBusSubscriber(Dist.CLIENT)` ⇒ 专用服务端整体不加载，
     * 因此这里引用纯客户端的 {@link BarricadeRenderer} 是安全的（与 registerScreens 同一条纪律）。
     */
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.MOTORCYCLE.get(), MotorcycleRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.BARRICADE.get(), BarricadeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.REPULSION.get(), RepulsionRenderer::new);
        // 几何来自 assets/astral_dice/geo/sykestentacle.geo.json,没有原版 LayerDefinition 可注册。
        event.registerEntityRenderer(ModEntityTypes.SOURI_DRINK.get(), SouriDrinkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.LITTLE_SLIME.get(), LittleSlimeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SYKE_TENTACLE.get(), SykeTentacleRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.INKSHADOW_PORTAL.get(), InkShadowPortalRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GRAPPLING_HOOK.get(), GrapplingHookRenderer::new);
    }

    /** 模型层定义：`astral_dice:barricade#main` ⇒ {@link BarricadeModel#createBodyLayer()}。 */
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BarricadeModel.LAYER_LOCATION, BarricadeModel::createBodyLayer);
        event.registerLayerDefinition(RepulsionModel.LAYER_LOCATION, RepulsionModel::createBodyLayer);
    }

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
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        ActionBars.bindClient(ModClientEvents::showActionBar);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR,
                ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "damage_number"),
                DamageNumberOverlay.INSTANCE);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR,
                ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "target_select"),
                TargetSelectOverlay.INSTANCE);
        // 锚在 OVERLAY_MESSAGE 之上，确保铁魔法书 mana_overlay / spell_bar 与战斗条均已完成渲染并更新 leftHeight/rightHeight。
        event.registerAbove(VanillaGuiLayers.OVERLAY_MESSAGE,
                ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "action_bar"),
                ActionBarOverlay.INSTANCE);
        // 战斗数值 HUD（见 CombatPowerHud 类头）：
        //  防御条接在 ARMOR_LEVEL 之后 —— 原版护甲层已被 CombatPowerHud 取消，本层补位占那一行；
        //  攻击条接在 FOOD_LEVEL 之后 —— 此锚点保证它落在饱食度**正上方**、
        //  且排在 Iron's 法术书 mana bar 等「锚 Hunger 再用 rightHeight 往上叠」的 bar 之下。
        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, CombatPowerHud.DEFENSE_LAYER_ID, CombatPowerHud.DEFENSE_LAYER);
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, CombatPowerHud.ATTACK_LAYER_ID, CombatPowerHud.ATTACK_LAYER);

        // 事件效果卡：接在准星之上（瞬时动画，不遮准星本身）
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, EventCardOverlay.LAYER_ID, EventCardOverlay.LAYER);

        // 附属注册的 HUD 图层（B5）；统一锚在准星之上，具体前后顺序由注册顺序决定。
        for (AstralHudLayers.Registration registration : AstralHudLayers.registered()) {
            event.registerAbove(VanillaGuiLayers.CROSSHAIR,
                    ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, AstralHudLayers.pathOf(registration.id())),
                    (graphics, deltaTracker) -> registration.layer().render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false)));
        }
    }

    /** 记录并显示 ActionBar，供 HUD 避让逻辑获取当前文本宽度。 */
    public static void showActionBar(net.minecraft.network.chat.Component msg, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level != null ? mc.level.getGameTime() : 0L;
        ActionBarAvoidance.recordShow(msg, ticks, now);
        ActionBarManager.show(msg, ticks);
    }

    public static class ActionBarOverlay implements LayeredDraw.Layer {
        public static final ActionBarOverlay INSTANCE = new ActionBarOverlay();
        private static final boolean IRONS_LOADED = net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks");

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
            // F1（隐藏 HUD）守卫:与 TargetSelectOverlay 同源（条件与理由见该文件注释）——
            // 1.21.1 原版不整体跳过 gui.render、模组层也不被 `!hideGui` 包裹 ⇒ 必须自行守。
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui && mc.screen == null) return;
            // 事件选择界面在背景模糊后绘制动作栏，避免 Esc 警告随 HUD 一起模糊。
            if (mc.screen instanceof EventChoiceScreen) return;
            int offsetY = 0;
            if (IRONS_LOADED && mc.level != null && mc.font != null) {
                var msg = ActionBarAvoidance.currentMessage(mc.level.getGameTime());
                if (msg != null) {
                    int guiWidth = guiGraphics.guiWidth();
                    int guiHeight = guiGraphics.guiHeight();
                    int leftHeight = mc.gui.leftHeight;
                    int rightHeight = mc.gui.rightHeight;
                    int baseY = guiHeight - Math.max(Math.max(leftHeight, rightHeight) + (68 - 59), 68);
                    var obstacles = IronSpellbooksHudCompat.collectObstacles(mc, guiWidth, guiHeight, leftHeight, rightHeight);
                    offsetY = ActionBarAvoidance.computeOffsetY(guiWidth, guiHeight,
                            mc.font.width(msg), mc.font.lineHeight, baseY, obstacles);
                }
            }
            if (offsetY != 0) {
                var pose = guiGraphics.pose();
                pose.pushPose();
                try {
                    pose.translate(0, offsetY, 0);
                    ActionBarManager.render(guiGraphics, deltaTracker);
                } finally {
                    pose.popPose();
                }
            } else {
                ActionBarManager.render(guiGraphics, deltaTracker);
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

    public static class DamageNumberOverlay implements LayeredDraw.Layer {
        public static final DamageNumberOverlay INSTANCE = new DamageNumberOverlay();

        /** 「移出扩散」的位移量(像素),与改造前一致(见本类 render 里的 ±30° 旋转)。 */
        private static final int RISE_PIXELS = 30;

        @Override
        public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null || mc.level == null || mc.options.hideGui) return;

            var activeNumbers = DamageNumberStore.active();
            if (activeNumbers.isEmpty()) return;

            int screenWidth = guiGraphics.guiWidth();
            int screenHeight = guiGraphics.guiHeight();

            var poseStack = guiGraphics.pose();
            poseStack.pushPose();

            var camera = mc.gameRenderer.getMainCamera();
            var camPos = camera.getPosition();
            // 视矩阵必须与**本版本原版的世界渲染**同构:1.21.1 的 GameRenderer#renderLevel 正是
            //     Quaternionf q = camera.rotation().conjugate(new Quaternionf());
            //     Matrix4f view = new Matrix4f().rotation(q);
            // (neoforge 源 GameRenderer#renderLevel:1272-1273),故此处写法正确。
            // ⚠️ **禁止**把 1.20.1 侧的写法(`Axis.XP/Ry(yRot+180)`)「同步」到这里,也禁止把本式
            //    复制到 1.20.1:1.20.1 原版的视图旋转与此式相差绕 Y 的 180° 与 pitch 符号,
            //    照搬会让正前方目标的 w<0、被当作「相机背后」丢弃(伤害数字永不显示)。
            var rot = new Quaternionf(camera.rotation()).conjugate();
            var viewMatrix = new Matrix4f().rotation(rot);
            double fov = mc.options.fov().get();
            var projMatrix = mc.gameRenderer.getProjectionMatrix(fov);

            for (var number : activeNumbers) {
                if (number.entityId == player.getId()) continue;
                // 投影命中时的坐标，击杀后无须再查找实体。
                var clipPos = new Vector4f(
                    (float)(number.x - camPos.x),
                    (float)(number.y - camPos.y),
                    (float)(number.z - camPos.z),
                    1.0f
                );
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
