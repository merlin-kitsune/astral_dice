package com.merlinkitsune.astral_dice;

import com.merlinkitsune.astral_dice.loot.StarCoinDropCondition;
import com.merlinkitsune.astral_dice.config.ConfigMigration;
import com.merlinkitsune.astral_dice.config.ModClientConfig;
import com.merlinkitsune.astral_dice.config.ModCommonConfig;
import com.merlinkitsune.astral_dice.component.SignTimerSourceAdapter;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.combat.ApothicAttributesCompat;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.ModEnchantments;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.init.ModCompatibilityCheck;
import com.merlinkitsune.astral_dice.init.MixinRuntimeGate;
import com.merlinkitsune.astral_dice.init.ModCreativeTabs;
import com.merlinkitsune.astral_dice.init.ModParticles;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.network.ModNetwork;
import com.merlinkitsune.astral_dice.network.VersionGate;
import com.merlinkitsune.astral_dice.recipe.ModRecipeSerializers;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotTypeMessage;


@Mod(AstralDiceMod.MODID)
public class AstralDiceMod {
    public static final String MODID = "astral_dice";
    /** 必需前置库的 modId(见 templates/META-INF/mods.toml 的 mandatory 依赖项)。 */
    private static final String STARENGINE_MODID = "starengine";
    private static final Logger LOGGER = LoggerFactory.getLogger(AstralDiceMod.class);

    public AstralDiceMod() {
        // ⚠️ StarEngine(前置库)**必需且不内置**:元数据层已声明 mandatory + 版本区间,
        //    此处再做一道**加载期**断言 —— 元数据被整合包改写 / 依赖解析被跳过时,否则会落到
        //    NoClassDefFoundError 的半加载态,报错点远离真因。starengine 存在时本段只做一次 ModList 查询,
        //    不打日志、不改注册顺序(零行为变化)。
        if (!net.minecraftforge.fml.ModList.get().isLoaded(STARENGINE_MODID)) {
            LOGGER.error("StarEngine（starengine）为必需前置，未检测到该模组，加载终止。"
                    + "请把与 astral_dice 版本配对的 starengine-forge-1.20.1-<starengine_version>.jar 放入 mods/。"
                    + "（下载指引占位：<待填写 —— 发布页 / 整合包说明>）");
            throw new IllegalStateException("Missing required dependency: StarEngine (starengine)");
        }
        // 主项目 common 源码根:平台工厂先落位(StarEngine 缺失断言之后、任何内容注册之前),
        // 之后 common 里的 AstralDiceApi 才能取到正确的平台 id。仅 set + install,零行为变化。
        com.merlinkitsune.astral_dice.platform.AstralDicePlatforms.install(
                new com.merlinkitsune.astral_dice.platform.ForgeAstralDicePlatform());
        // 库侧门面 AstralDiceApi 的 SPI 实现落位(平台装好之后、任何内容注册之前)。
        com.merlinkitsune.starengine.api.astral.AstralDiceApi.install(
                new com.merlinkitsune.astral_dice.apiimpl.AstralDiceServiceImpl(),
                com.merlinkitsune.astral_dice.platform.ForgeAstralDicePlatform::signProgress);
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
                        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(player, ModEffects.INVESTIGATION_BONUS.get());
                    }
                    @Override public void clearTeamBonus(net.minecraft.server.level.ServerPlayer player) {
                        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(player, ModEffects.INVESTIGATION_BONUS.get());
                    }
                });
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        // ⚠️ 不兼容模组黑名单(Magic Coins / SG-Economy)的检查**不能放在这里**:它是否拒绝取决于
        //    「星币钱包」开关(config/ModCommonConfig 的 enable_star_coin_wallet),而配置要到**本阶段之后**
        //    才加载(装载状态机:CONSTRUCT -> CONFIG_LOAD -> COMMON_SETUP),此处读配置会抛「配置尚未加载」。
        //    ⇒ 检查已移到 onCommonSetup 的 ModCompatibilityCheck.verifyOrThrow()(详见该类类头)。
        ModItems.ITEMS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        StarCoinDropCondition.TYPES.register(modEventBus);
        ApothicAttributesCompat.register(modEventBus);
        com.merlinkitsune.astral_dice.audio.ModSounds.SOUNDS.register(modEventBus);
        ModEnchantments.ENCHANTMENTS.register(modEventBus);
        ModRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        // 方块注册(1.20.1 Forge 线首个方块:卡牌商店;见 block/ModBlocks)
        com.merlinkitsune.astral_dice.block.ModBlocks.BLOCKS.register(modEventBus);
        ModMenuTypes.MENU_TYPES.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        // 计时器守卫的存储 seam:库版 EffectTimerGuard 不持有 AttachmentType,计时表由本模组提供。
        // 必须在**任何效果施加之前**注入(构造器 = CONSTRUCT,早于 CONFIG_LOAD / COMMON_SETUP),
        // 否则守卫会用库内的退化实现(恒空表 ⇒ 不校正时长),且不报错、极难发现。
        EffectTimerGuard.setTimerSource(new SignTimerSourceAdapter());
        // 自有实体(2026-10-17「路障」,2026-10-17 移植到本线):实体类型由 ModEntityTypes 注册,属性由
        // event/ModEntityEvents 在 EntityAttributeCreationEvent 里补(1.20.1 Forge 的唯一入口,漏注册会在
        // 实体创建时直接抛异常 ⇒ 生成即崩)
        ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        // 全局战利品修饰符序列化器:1.20.1 的 Forge 自带注册表里**没有任何内置项**
        // (没有 forge:add_table),必须由本模组注册 astral_dice:add_table,
        // 否则 data/astral_dice/loot_modifiers/*.json 全部解码失败(详见 loot/AstralLootModifiers)
        com.merlinkitsune.astral_dice.loot.AstralLootModifiers.SERIALIZERS.register(modEventBus);
        modEventBus.register(this);
        // 内容注册表在服务器启动后冻结(KubeJS 服务器脚本此时已加载完成)
        MinecraftForge.EVENT_BUS.addListener(AstralDiceMod::onServerStarted);
        // 附属立牌卸除回调（不继承 BaseSignItem 的立牌经 CurioChangeEvent 触发）
        MinecraftForge.EVENT_BUS.addListener(AstralDiceMod::onCurioChange);
        // 在加载器按新配置规格校正文件之前迁移旧值。
        boolean physicalClient = FMLEnvironment.dist == Dist.CLIENT;
        ConfigMigration.prepare(FMLPaths.CONFIGDIR.get(),
                FMLPaths.GAMEDIR.get().resolve(FMLConfig.defaultConfigPath()), physicalClient);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModCommonConfig.SPEC, ConfigMigration.COMMON);
        if (physicalClient) {
            ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ModClientConfig.SPEC, ConfigMigration.CLIENT);
        }
        // 版本互通门槛(见 AGENTS.md):多人生服列表的「兼容」标记按 mod_version 的 major.minor 判定,
        // 与 SimpleChannel 的握手门槛同一判据。Forge 默认的 MATCH_VERSION 要求完整版本号完全相同,
        // 会把 1.2.0 ↔ 1.2.1 这类同二号位组合误标为不兼容,故显式注册本判据。
        // ⚠️ 47.1.x 没有 registerDisplayTest(...) 便捷方法(它是 47.3.x 才加的),
        //    必须走 IExtensionPoint.DisplayTest 扩展点原语:
        //    形参 = 本地声明的版本号 Supplier<String> + (远端版本号, 是否来自服务端) 谓词。
        ModLoadingContext.get().registerExtensionPoint(
                net.minecraftforge.fml.IExtensionPoint.DisplayTest.class,
                () -> new net.minecraftforge.fml.IExtensionPoint.DisplayTest(
                        VersionGate::interopVersion,
                        (remoteVersion, isFromServer) -> VersionGate.accepts(remoteVersion)));
        // Iron 的法术与魔法书联动:仅在模组加载时注册其事件处理器(类引用只在加载条件下触发)
        if (net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")) {
            MinecraftForge.EVENT_BUS.register(com.merlinkitsune.astral_dice.event.IronSpellbooksCompat.class);
        }
        // Waystones 传送联动:仅在模组加载时反射注册事件,未安装时静默跳过
        com.merlinkitsune.astral_dice.event.WaystoneWarpCompat.init();
    }

    @SubscribeEvent
    public void onCommonSetup(FMLCommonSetupEvent event) {
        // 不兼容模组黑名单(Magic Coins / SG-Economy):**永久不兼容,与「星币钱包」开关无关**
        // 命中即拒绝启动,不因关闭钱包而放行。
        // 命中即抛 ModLoadingException ⇒ 游戏停在加载错误界面并显示提示原文(链路见 ModCompatibilityCheck 类头)。
        // 放在 enqueueWork **之前**:同步执行,不与其它 mod 的延迟任务交错,失败得越干净越好。
        ModCompatibilityCheck.verifyOrThrow();
        // Mixin 运行时门控(Mixin Booster **或** Sinytra Connector 至少一个):mods.toml 里
        // mixinbooster 已改为 optional —— Connector 在场时 Booster 会自我禁用、该 mod 条目不注册,
        // 若仍写 mandatory 会让装了 Connector 的整合包(如 BMC4)直接硬拒启动。
        // 详见 MixinRuntimeGate 类头(含 2026-09-29 实机定位的日志原文)。
        MixinRuntimeGate.verifyOrThrow();
        event.enqueueWork(() -> {
            // 配置已加载:把配置值打成快照推给库的 GameplayConstants(库不读配置文件,见 config/ModCommonConfig)
            GameplayConstants.applyConfig(ModCommonConfig.snapshot());
            LOGGER.info("AP_PARTY: resolver={} authority=internal",
                    com.merlinkitsune.starengine.combat.PartyRelations.hasResolver());
            // 网络通道注册(1.20.1 SimpleChannel)
            ModNetwork.register();
            // Curios 槽位类型注册(1.20.1 经 IMC;对应 1.21 的 curios JSON 槽位注册)
            // dice=骰子(1)、stand=立牌(1)、chip=筹码(默认 0,按骰子星级动态增长)
            InterModComms.sendTo(CuriosApi.MODID, SlotTypeMessage.REGISTER_TYPE,
                    () -> new SlotTypeMessage.Builder("dice").size(1)
                            .icon(new net.minecraft.resources.ResourceLocation(AstralDiceMod.MODID, "slot/empty_dice_slot")).build());
            InterModComms.sendTo(CuriosApi.MODID, SlotTypeMessage.REGISTER_TYPE,
                    () -> new SlotTypeMessage.Builder("stand").size(1)
                            .icon(new net.minecraft.resources.ResourceLocation(AstralDiceMod.MODID, "slot/empty_stand_slot")).build());
            InterModComms.sendTo(CuriosApi.MODID, SlotTypeMessage.REGISTER_TYPE,
                    () -> new SlotTypeMessage.Builder("chip").size(0)
                            .icon(new net.minecraft.resources.ResourceLocation(AstralDiceMod.MODID, "slot/empty_chip_slot")).build());
            // 卡牌类型注册表初始化(战斗牌定义集中管理)
            com.merlinkitsune.astral_dice.combat.CardRegistry.init();
            // 把内置立牌 / 筹码接进 StarEngine 内容注册表(冻结在服务器启动后)。
            com.merlinkitsune.astral_dice.content.BuiltinContent.register();
            LOGGER.info("Astral Dice mod loaded.");
            LOGGER.info("May the god of the dice be with you!");
        });
    }

    /**
     * 服务器启动后冻结内容注册表。
     *
     * <p>⚠️ 不能放在 {@link #onCommonSetup}：KubeJS 服务器脚本在 common setup 之后才加载，
     * 提前冻结会让脚本侧的 {@code AstralDice.registerSign/registerChip} 直接抛
     * {@link IllegalStateException}。ServerStartedEvent 晚于脚本加载，届时注册已完成。
     */
    private static void onServerStarted(net.minecraftforge.event.server.ServerStartedEvent event) {
        com.merlinkitsune.starengine.api.astral.AstralDiceApi.freezeContent();
        com.merlinkitsune.astral_dice.compat.XaeroPartyCompat.register(event.getServer());
        LOGGER.info("[Astral Dice] 内容注册表已在服务器启动后冻结。");
    }

    private static void onCurioChange(top.theillusivec4.curios.api.event.CurioChangeEvent event) {
        if (!"stand".equals(event.getIdentifier())) return;
        net.minecraft.world.item.ItemStack from = event.getFrom();
        if (from.isEmpty() || from.getItem() instanceof com.merlinkitsune.astral_dice.item.sign.BaseSignItem
                || !com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.isAddonSign(from)) {
            return;
        }
        var context = new top.theillusivec4.curios.api.SlotContext(
                event.getIdentifier(), event.getEntity(), event.getSlotIndex(), false, true);
        com.merlinkitsune.astral_dice.item.sign.BaseSignItem.handleAddonUnequip(context, event.getTo(), from);
    }
}