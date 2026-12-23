package com.merlinkitsune.astral_dice;

import com.merlinkitsune.astral_dice.loot.StarCoinDropCondition;
import com.merlinkitsune.astral_dice.block.ModBlocks;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.SignTimerSourceAdapter;
import com.merlinkitsune.astral_dice.config.ModCommonConfig;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.combat.ApothicAttributesCompat;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.init.ModCompatibilityCheck;
import com.merlinkitsune.astral_dice.init.ModCreativeTabs;
import com.merlinkitsune.astral_dice.init.ModParticles;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.recipe.ModRecipeSerializers;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

@Mod(AstralDiceMod.MODID)
public class AstralDiceMod {
    public static final String MODID = "astral_dice";
    /** 必需前置库的 modId(见 templates/META-INF/neoforge.mods.toml 的 required 依赖项)。 */
    private static final String STARENGINE_MODID = "starengine";
    private static final Logger LOGGER = LoggerFactory.getLogger(AstralDiceMod.class);

    public AstralDiceMod(IEventBus modEventBus, ModContainer modContainer) {
        // ⚠️ StarEngine(前置库)**必需且不内置**:元数据层已声明 required + 版本区间,
        //    此处再做一道**加载期**断言 —— 元数据被整合包改写 / 依赖解析被跳过时,否则会落到
        //    NoClassDefFoundError 的半加载态,报错点远离真因。starengine 存在时本段只做一次 ModList 查询,
        //    不打日志、不改注册顺序(零行为变化)。
        if (!net.neoforged.fml.ModList.get().isLoaded(STARENGINE_MODID)) {
            LOGGER.error("StarEngine（starengine）为必需前置，未检测到该模组，加载终止。"
                    + "请把与 astral_dice 版本配对的 starengine-neoforge-1.21.1-<starengine_version>.jar 放入 mods/。"
                    + "（下载指引占位：<待填写 —— 发布页 / 整合包说明>）");
            throw new IllegalStateException("Missing required dependency: StarEngine (starengine)");
        }
        // 主项目 common 源码根:平台工厂先落位(StarEngine 缺失断言之后、任何内容注册之前),
        // 之后 common 里的 AstralDiceApi 才能取到正确的平台 id。仅 set + install,零行为变化。
        com.merlinkitsune.astral_dice.platform.AstralDicePlatforms.install(
                new com.merlinkitsune.astral_dice.platform.NeoForgeAstralDicePlatform());
        // 库侧门面 AstralDiceApi 的 SPI 实现落位(平台装好之后、任何内容注册之前)。
        com.merlinkitsune.starengine.api.astral.AstralDiceApi.install(
                new com.merlinkitsune.astral_dice.apiimpl.AstralDiceServiceImpl(),
                com.merlinkitsune.astral_dice.platform.NeoForgeAstralDicePlatform::signProgress);
        com.merlinkitsune.astral_dice.party.PartyManager.install();
        com.merlinkitsune.astral_dice.party.PartyManager.installInvestigationHooks(
                new com.merlinkitsune.astral_dice.party.PartyManager.InvestigationHooks() {
                    @Override public boolean holdsDetectiveSign(net.minecraft.server.level.ServerPlayer player) {
                        return com.merlinkitsune.astral_dice.item.sign.SignEquipCheck.isEquipped(player, ModItems.BONNIE_SIGN.get());
                    }
                    @Override public int getPersonalStage(net.minecraft.server.level.ServerPlayer player) {
                        return com.merlinkitsune.astral_dice.component.ModAttachments.getInvestigationStage(player);
                    }
                    @Override public void resetPersonalStage(net.minecraft.server.level.ServerPlayer player) {
                        com.merlinkitsune.astral_dice.component.ModAttachments.setInvestigationStage(player, 1);
                        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(player, ModEffects.INVESTIGATION_BONUS);
                    }
                    @Override public void clearTeamBonus(net.minecraft.server.level.ServerPlayer player) {
                        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(player, ModEffects.INVESTIGATION_BONUS);
                    }
                });
        // ⚠️ 不兼容模组黑名单(Magic Coins / SG-Economy)的检查放在 common setup:
        //    那里走平台统一的 ModLoadingException 链路,能把本类文案原样显示在加载错误界面。
        //    该黑名单始终生效,不再依赖「星币钱包」开关,也不需要读配置。
        //    ⇒ 调用点见 onCommonSetup 的 ModCompatibilityCheck.verifyOrThrow()(详见该类类头)。
        ModItems.ITEMS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        StarCoinDropCondition.TYPES.register(modEventBus);
        ApothicAttributesCompat.register(modEventBus);
        com.merlinkitsune.astral_dice.audio.ModSounds.SOUNDS.register(modEventBus);
        ModRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
        // 计时器守卫的存储 seam:库版 EffectTimerGuard 不持有 AttachmentType,计时表由本模组提供。
        // 必须在**任何效果施加之前**注入(构造器 = CONSTRUCT,早于 CONFIG_LOAD / COMMON_SETUP),
        // 否则守卫会用库内的退化实现(恒空表 ⇒ 不校正时长),且不报错、极难发现。
        EffectTimerGuard.setTimerSource(new SignTimerSourceAdapter());
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        // 自有实体:实体类型由 ModEntityTypes 注册,属性由 event/ModEntityEvents
        // 在 EntityAttributeCreationEvent 里补(1.21.1 唯一入口,漏注册会在实体创建时直接抛异常)
        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        // 配置版本检查:旧版本配置文件先备份,再由 NeoForge 继承旧值写入新配置(仅公共配置;client 配置已移除)
        backupOldConfigIfNeeded("astral_dice-common.toml", ModCommonConfig.CONFIG_VERSION);
        modContainer.registerConfig(ModConfig.Type.COMMON, ModCommonConfig.SPEC);
        modEventBus.register(this);
        modEventBus.register(com.merlinkitsune.astral_dice.network.ModPayloads.class);
        modEventBus.register(com.merlinkitsune.astral_dice.event.ModEntityEvents.class);
        modEventBus.register(com.merlinkitsune.astral_dice.event.HiddenCurseEnchantment.class);
        modEventBus.register(com.merlinkitsune.astral_dice.datagen.DataGenerators.class);
        // 内容注册表在服务器启动后冻结(KubeJS 服务器脚本此时已加载完成)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(AstralDiceMod::onServerStarted);
        // Iron 的法术与魔法书联动:仅在模组加载时注册其事件处理器(类引用只在加载条件下触发)
        if (net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks")) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS
                    .register(com.merlinkitsune.astral_dice.event.IronSpellbooksCompat.class);
        }
        // Waystones 传送联动:仅在模组加载时反射注册事件,未安装时静默跳过
        com.merlinkitsune.astral_dice.event.WaystoneWarpCompat.init();
        // ⚠️ 客户端菜单界面(ModMenuTypes.CARD_INVENTORY → CardInventoryScreen)的注册**不在这里**。
        // CardInventoryScreen 继承 AbstractContainerScreen、签名里带 net.minecraft.client.gui.GuiGraphics,
        // 属纯客户端类;而本类是**主模组入口,专用服务端同样会加载**。
        // 在此处用 `FMLEnvironment.dist == Dist.CLIENT` 分支守卫只能拦住**执行**,拦不住**符号解析**:
        // 只要本方法被调用(JIT/解释器进入且未内联),`CardInventoryScreen::new` 所在的方法引用常量
        // 就会要求解析其声明类型 ⇒ NoClassDefFoundError。故注册点必须整体搬到**永不加载于服务端**的类:
        // 见 client/ModClientEvents（@Mod(dist = Dist.CLIENT) 显式注册至 modEventBus）。
        // (forge-1.20.1 侧从一开始就是这个写法,此处为对齐修正)
    }

    // 若配置文件版本号低于当前版本(新增了配置项):备份旧文件,由 NeoForge 加载时继承旧值并补齐新项
    private static void backupOldConfigIfNeeded(String fileName, int currentVersion) {
        try {
            java.nio.file.Path configPath = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve(fileName);
            if (!java.nio.file.Files.exists(configPath))
                return;
            int fileVersion = readConfigVersion(configPath);
            if (fileVersion >= currentVersion)
                return;
            java.nio.file.Path backup = configPath.resolveSibling(fileName + ".bak");
            java.nio.file.Files.copy(configPath, backup, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            rewriteConfigVersion(configPath, currentVersion);
            LOGGER.info("[Astral Dice] 配置 {} 版本过旧(v{} < v{}),已备份至 {}", fileName, fileVersion, currentVersion, backup);
        } catch (Exception e) {
            LOGGER.warn("[Astral Dice] 备份旧配置 {} 失败: {}", fileName, e.toString());
        }
    }

    private static int readConfigVersion(java.nio.file.Path configPath) {
        try {
            String content = java.nio.file.Files.readString(configPath, java.nio.charset.StandardCharsets.UTF_8);
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("config_version\\s*=\\s*(\\d+)").matcher(content);
            return m.find() ? Integer.parseInt(m.group(1)) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /** 框架保留校验通过的旧值。备份后只写回版本号，避免下次启动重复备份。 */
    private static void rewriteConfigVersion(java.nio.file.Path configPath, int version) {
        try {
            String content = java.nio.file.Files.readString(configPath, java.nio.charset.StandardCharsets.UTF_8);
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("config_version\\s*=\\s*\\d+").matcher(content);
            if (!m.find()) {
                LOGGER.warn("[Astral Dice] 配置 {} 中未找到 config_version 键,跳过版本号写回", configPath.getFileName());
                return;
            }
            String updated = m.replaceFirst("config_version = " + version);
            if (!updated.equals(content)) {
                java.nio.file.Files.writeString(configPath, updated, java.nio.charset.StandardCharsets.UTF_8);
                LOGGER.info("[Astral Dice] 配置 {} 版本号已更新为 v{}", configPath.getFileName(), version);
            }
        } catch (Exception e) {
            LOGGER.warn("[Astral Dice] 写回配置版本号失败: {}", e.toString());
        }
    }

    @SubscribeEvent
    private void onCommonSetup(FMLCommonSetupEvent event) {
        // 不兼容模组黑名单(Magic Coins / SG-Economy):**永久不兼容,与「星币钱包」开关无关**
        // 命中即拒绝启动,不因关闭钱包而放行。
        // 命中即抛 ModLoadingException ⇒ 游戏停在加载错误界面并显示提示原文(链路见 ModCompatibilityCheck 类头)。
        // 放在 enqueueWork **之前**:同步执行,不与其它 mod 的延迟任务交错,失败得越干净越好。
        ModCompatibilityCheck.verifyOrThrow();
        event.enqueueWork(() -> {
            // 配置已加载:把配置值打成快照推给库的 GameplayConstants(库不读配置文件,见 config/ModCommonConfig)
            GameplayConstants.applyConfig(ModCommonConfig.snapshot());
            LOGGER.info("AP_PARTY: resolver={} authority=internal",
                    com.merlinkitsune.starengine.combat.PartyRelations.hasResolver());
            // 卡牌类型注册表初始化(战斗牌定义集中管理)
            com.merlinkitsune.astral_dice.combat.CardRegistry.init();
            // 把内置立牌 / 筹码接进 StarEngine 内容注册表(冻结在服务器启动后)。
            com.merlinkitsune.astral_dice.content.BuiltinContent.register();
            LOGGER.info("Astral Dice mod loaded.");
            LOGGER.info("May the god of the dice be with you!");
            CuriosApi.registerCurio(ModItems.DICE.get(), (ICurioItem) ModItems.DICE.get());
            CuriosApi.registerCurio(ModItems.GOLDEN_DICE.get(), (ICurioItem) ModItems.GOLDEN_DICE.get());
            CuriosApi.registerCurio(ModItems.GLASS_DICE.get(), (ICurioItem) ModItems.GLASS_DICE.get());
            CuriosApi.registerCurio(ModItems.DIAMOND_DICE.get(), (ICurioItem) ModItems.DIAMOND_DICE.get());
            CuriosApi.registerCurio(ModItems.NETHERITE_DICE.get(), (ICurioItem) ModItems.NETHERITE_DICE.get());
            CuriosApi.registerCurio(ModItems.EMERALD_DICE.get(), (ICurioItem) ModItems.EMERALD_DICE.get());
            CuriosApi.registerCurio(ModItems.PARUNAN_SIGN.get(), (ICurioItem) ModItems.PARUNAN_SIGN.get());
            CuriosApi.registerCurio(ModItems.JASMINE_SIGN.get(), (ICurioItem) ModItems.JASMINE_SIGN.get());
            CuriosApi.registerCurio(ModItems.MISAKI_SIGN.get(), (ICurioItem) ModItems.MISAKI_SIGN.get());
            CuriosApi.registerCurio(ModItems.MIMI_SIGN.get(), (ICurioItem) ModItems.MIMI_SIGN.get());
            CuriosApi.registerCurio(ModItems.LULU_SIGN.get(), (ICurioItem) ModItems.LULU_SIGN.get());
            CuriosApi.registerCurio(ModItems.KOMACHI_SIGN.get(), (ICurioItem) ModItems.KOMACHI_SIGN.get());
            CuriosApi.registerCurio(ModItems.FLASHLIGHT_CHIP.get(), (ICurioItem) ModItems.FLASHLIGHT_CHIP.get());
            CuriosApi.registerCurio(ModItems.CUTTER_CHIP.get(), (ICurioItem) ModItems.CUTTER_CHIP.get());
            CuriosApi.registerCurio(ModItems.SCOPE_CHIP.get(), (ICurioItem) ModItems.SCOPE_CHIP.get());
            CuriosApi.registerCurio(ModItems.EAGLE_SCOPE_CHIP.get(), (ICurioItem) ModItems.EAGLE_SCOPE_CHIP.get());
            CuriosApi.registerCurio(ModItems.MEDKIT_EMERGENCY_CHIP.get(),
                    (ICurioItem) ModItems.MEDKIT_EMERGENCY_CHIP.get());
            CuriosApi.registerCurio(ModItems.MEDKIT_COMPLETE_CHIP.get(),
                    (ICurioItem) ModItems.MEDKIT_COMPLETE_CHIP.get());
            CuriosApi.registerCurio(ModItems.TARGET_CHIP.get(), (ICurioItem) ModItems.TARGET_CHIP.get());
            CuriosApi.registerCurio(ModItems.EIGHT_SIDED_DICE.get(), (ICurioItem) ModItems.EIGHT_SIDED_DICE.get());
            CuriosApi.registerCurio(ModItems.PADMAN_SIGN.get(), (ICurioItem) ModItems.PADMAN_SIGN.get());
            CuriosApi.registerCurio(ModItems.FANNY_SIGN.get(), (ICurioItem) ModItems.FANNY_SIGN.get());
            CuriosApi.registerCurio(ModItems.RIN_SIGN.get(), (ICurioItem) ModItems.RIN_SIGN.get());
        });
    }

    /**
     * 服务器启动后冻结内容注册表。
     *
     * <p>⚠️ 不能放在 {@link #onCommonSetup}：KubeJS 服务器脚本在 common setup 之后才加载，
     * 提前冻结会让脚本侧的 {@code AstralDice.registerSign/registerChip} 直接抛
     * {@link IllegalStateException}。ServerStartedEvent 晚于脚本加载，届时注册已完成。
     */
    private static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
        com.merlinkitsune.starengine.api.astral.AstralDiceApi.freezeContent();
        com.merlinkitsune.astral_dice.compat.XaeroPartyCompat.register(event.getServer());
        LOGGER.info("[Astral Dice] 内容注册表已在服务器启动后冻结。");
    }
}