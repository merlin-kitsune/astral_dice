package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.init.ModParticles;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.client.BarricadeRenderer;
import com.merlinkitsune.astral_dice.client.RepulsionRenderer;
import com.merlinkitsune.astral_dice.client.BarricadeModel;
import com.merlinkitsune.astral_dice.client.RepulsionModel;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.merlinkitsune.astral_dice.screen.CardInventoryScreen;
import com.merlinkitsune.astral_dice.screen.CardChoiceScreen;
import com.merlinkitsune.astral_dice.screen.ShopCardChoiceScreen;
import com.merlinkitsune.astral_dice.screen.ChipShopScreen;
import com.merlinkitsune.astral_dice.screen.CardShopScreen;
import com.merlinkitsune.astral_dice.screen.AstralAnvilScreen;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import net.minecraft.client.DeltaTracker;
import com.merlinkitsune.astral_dice.item.card.CardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.player.LocalPlayer;
import com.merlinkitsune.starengine.api.astral.client.AstralHudLayers;
import com.merlinkitsune.starengine.api.astral.client.AstralKeyBindings;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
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
import org.joml.Vector4f;
import com.merlinkitsune.starengine.client.ActionBarManager;

// ⚠️ 26.1.2 的 @EventBusSubscriber **只剩 value()/modid()** —— FML 11.0.15 的该注解
//    (loader-11.0.15.jar, javap 实证)已删除 `bus()` 与内部枚举 `EventBusSubscriber$Bus`
//    (1.21.1 的 FML 4.0.42 仍有 `public abstract EventBusSubscriber$Bus bus()`)。
//    故此处**不得**照抄 1.21.1 的 `bus = EventBusSubscriber.Bus.MOD`(会报「找不到符号: 方法 bus()」)。
//    语义等价:26.1.2 下本类的 @SubscribeEvent 静态方法一律视为 mod 总线订阅
//    ——本类注册的正是 RegisterMenuScreensEvent / RegisterGuiLayersEvent / RegisterKeyMappingsEvent
//    三个 mod 总线事件,方向一致。
@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public class ModClientEvents {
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
    // ⚠️ 不要把这个注册挪回 AstralDiceMod(主入口类服务端也加载,运行时 dist 分支拦不住符号解析):
    //     AstralDiceMod 构造函数里的 `if (getDist() == Dist.CLIENT) addListener(this::registerScreens)`
    //     会在常量池留下 BootstrapMethods 项 `REF_newInvokeSpecial CardInventoryScreen.<init>`,
    //     该项由**类初始化时的每个 invokedynamic 解析**触发(§5.4.3.6)⇒ 专用服务端启动即
    //     NoClassDefFoundError: CardInventoryScreen(除非它是纯服务端 mod,才会被 strip 掉)。
    //     与 forge-1.20.1 侧 ModClientEvents#onClientSetup 的写法保持对等。

    /**
     * 自有实体渲染器注册。
     *
     * <p>路障 / 强化拒止（1.5.0 新增实体；合并时整块丢失，2026-11-01 补回），
     * 以及 GeckoLib 5 的 Syke 触手（26.4 dev 线新增）。
     */
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.MOTORCYCLE.get(), MotorcycleRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.BARRICADE.get(), BarricadeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.REPULSION.get(), RepulsionRenderer::new);
        // GeckoLib 的几何/贴图/动画来自 assets/astral_dice/{geo,textures/entity,animations}/，渲染器只需把模型实例交给 GeoEntityRenderer；
        // **不** 走 EntityRenderersEvent.RegisterLayerDefinitions（那是原版模型层的注册口，对本实体无效）。
        event.registerEntityRenderer(ModEntityTypes.SYKE_TENTACLE.get(), SykeTentacleRenderer::new);
        // 金鲤漂浮饮品：GeckoLib 5 渲染器，变体（葫芦饮/仙酿）由渲染态数据票切换几何与贴图。
        event.registerEntityRenderer(ModEntityTypes.SOURI_DRINK.get(), SouriDrinkRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.LITTLE_SLIME.get(), LittleSlimeRenderer::new);
        // 小猎手暗影之门：GeckoLib 5 渲染器 + 贴地门面（门面在 postRenderPass 里提交自定义几何）。
        event.registerEntityRenderer(ModEntityTypes.INKSHADOW_PORTAL.get(), InkShadowPortalRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.GRAPPLING_HOOK.get(), GrapplingHookRenderer::new);
    }

    /** 模型层定义：`astral_dice:barricade#main` / `astral_dice:repulsion#main`。 */
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BarricadeModel.LAYER_LOCATION, BarricadeModel::createBodyLayer);
        event.registerLayerDefinition(RepulsionModel.LAYER_LOCATION, RepulsionModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.CARD_INVENTORY.get(), CardInventoryScreen::new);
        event.register(ModMenuTypes.CARD_SHOP.get(), CardShopScreen::new);
        event.register(ModMenuTypes.CHIP_SHOP.get(), ChipShopScreen::new);
        event.register(ModMenuTypes.ASTRAL_ANVIL.get(), AstralAnvilScreen::new);
        event.register(ModMenuTypes.PARTY_TERMINAL.get(), com.merlinkitsune.astral_dice.screen.PartyTerminalScreen::new);
        event.register(ModMenuTypes.CARD_CHOICE.get(), CardChoiceScreen::new);
        event.register(ModMenuTypes.SHOP_CARD_CHOICE.get(), ShopCardChoiceScreen::new);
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
        ActionBars.bindClient(ActionBarManager::show);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR,
                Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "damage_number"),
                DamageNumberOverlay.INSTANCE);
        // 目标选择器中央 HUD:注册 id / 锚点与两发布线逐字对齐
        // （1.21.1 `client/ModClientEvents.java:33-35`,锚点 CROSSHAIR,id `target_select`）
        event.registerAbove(VanillaGuiLayers.CROSSHAIR,
                Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "target_select"),
                TargetSelectOverlay.INSTANCE);
        // 事件效果卡覆盖层（锚点 CROSSHAIR、id astral_dice:event_card，与 1.21.1 逐字对齐）
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, EventCardOverlay.LAYER_ID, EventCardOverlay.LAYER);
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL,
                Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "action_bar"),
                ActionBarOverlay.INSTANCE);
        // 战斗数值 HUD（见 CombatPowerHud 类头）：
        //  防御条接在 ARMOR_LEVEL 之后 —— 原版护甲层已被 CombatPowerHud 取消，本层补位占那一行；
        //  攻击条接在 FOOD_LEVEL 之后 —— 锚点 id 与两发布线逐字对齐（1.21.1 的 `attack_bar`），
        //  该锚点保证它落在饱食度正上方，且排在「锚 Hunger 再用 rightHeight 往上叠」的 bar 之下。
        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, CombatPowerHud.DEFENSE_LAYER_ID, CombatPowerHud.DEFENSE_LAYER);
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, CombatPowerHud.ATTACK_LAYER_ID, CombatPowerHud.ATTACK_LAYER);

        // 附属注册的 HUD 图层（B5）；统一锚在准星之上，具体前后顺序由注册顺序决定。
        for (AstralHudLayers.Registration registration : AstralHudLayers.registered()) {
            event.registerAbove(VanillaGuiLayers.CROSSHAIR,
                    Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, AstralHudLayers.pathOf(registration.id())),
                    (graphics, deltaTracker) -> registration.layer().render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false)));
        }
    }

    public static class ActionBarOverlay implements GuiLayer {
        public static final ActionBarOverlay INSTANCE = new ActionBarOverlay();

        @Override
        public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
            // F1（隐藏 HUD）守卫:与 TargetSelectOverlay 同源（条件与理由见该文件注释）——
            // 26.1.2 原版只把**原版层**包进 `guiVisible`、模组层不被包裹（GuiLayerManager.java:36-39）
            // ⇒ 必须自行守,否则按 F1 时本模组 actionbar 提示仍显示。
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui && mc.screen == null) return;
            // 事件选择界面在背景模糊后绘制动作栏，避免 Esc 警告随 HUD 一起模糊。
            if (mc.screen instanceof EventChoiceScreen) return;
            ActionBarManager.render(guiGraphics, deltaTracker);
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

        // 附属注册的按键（B5）；翻译键 key.astral_dice.<id>，分类复用 KeyBindingSetup.CATEGORY。
        for (AstralKeyBindings.Request request : AstralKeyBindings.registered()) {
            event.register(new KeyMapping(request.translationKey(), InputConstants.Type.KEYSYM,
                    request.defaultKeyCode(), KeyBindingSetup.CATEGORY));
        }
    }

    public static class DamageNumberOverlay implements GuiLayer {
        public static final DamageNumberOverlay INSTANCE = new DamageNumberOverlay();

        /** 「移出扩散」的位移量(像素),与改造前一致(见本类 render 里的 ±30° 旋转)。 */
        private static final int RISE_PIXELS = 30;

        @Override
        public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null || mc.level == null || mc.options.hideGui) return;

            var activeNumbers = DamageNumberStore.active();
            if (activeNumbers.isEmpty()) return;

            int screenWidth = guiGraphics.guiWidth();
            int screenHeight = guiGraphics.guiHeight();

            var poseStack = guiGraphics.pose();
            poseStack.pushMatrix();

            var camera = mc.gameRenderer.getMainCamera();
            var camPos = camera.position();

            boolean firstPersonSelf = mc.getCameraEntity() == player
                    && mc.options.getCameraType().isFirstPerson();
            for (var number : activeNumbers) {
                double x;
                double y;
                if (firstPersonSelf && number.entityId == player.getId()) {
                    // The local player's eye position has no usable projection depth in first person.
                    x = screenWidth / 2.0;
                    y = screenHeight / 2.0 - 16.0;
                } else {
                    // 坐标由服务端在**命中那一刻**冻结后随包下发(见 DamageNumberStore 类头):
                    // 不再每帧读实体位置 ⇒ 数字不再跟随敌对目标跳动;击杀那一下目标已被移除也照常显示。
                    var clipPos = new Vector4f(
                        (float)(number.x - camPos.x),
                        (float)(number.y - camPos.y),
                        (float)(number.z - camPos.z),
                        1.0f
                    );
                    // 视图×投影矩阵一律取**本版本原版**的相机实现,禁止跨版本抄公式:
                    //   MC 26.1.2 `Camera#getViewRotationProjectionMatrix`(Camera.java:409-419)
                    //   = projection × viewRotation,其中 viewRotation = rotation().conjugate()
                    //   (同文件 :399-407 `getViewRotationMatrix`);`LevelRenderer:583` 用同一个
                    //   `getViewRotationMatrix`,`GameRenderer:851` 用的就是本方法。
                    // ⇒ 26.1.2 侧不再手算 Quaternionf、也不再用 `GameRenderer#getProjectionMatrix(double)`
                    //   (该签名的 public 访问器在 26.1.2 已不存在);1.21.1 的 conjugate 写法与
                    //   1.20.1 的 `Axis.XP/Ry(yRot+180)` 写法都**不得**带进本版本。
                    var mvp = camera.getViewRotationProjectionMatrix(new Matrix4f());
                    mvp.transform(clipPos);
                    if (clipPos.w <= 0) continue;
                    clipPos.div(clipPos.w);
                    Vec3 screenPos = new Vec3(clipPos.x, clipPos.y, clipPos.z);

                    x = screenPos.x * (double) screenWidth / 2.0 + (double) screenWidth / 2.0;
                    y = -screenPos.y * (double) screenHeight / 2.0 + (double) screenHeight / 2.0;
                }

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
                poseStack.pushMatrix();
                // 26.1.2 的 pose() 是 JOML Matrix3x2fStack,translate/scale 只接受 float
                poseStack.translate((float)(x + offsetX - textWidth / 2.0), (float)(y + offsetY));
                poseStack.scale(1.2f, 1.2f);
                guiGraphics.text(mc.font, text, 0, 0, color, true);
                poseStack.popMatrix();
            }

            poseStack.popMatrix();
        }
    }
}
