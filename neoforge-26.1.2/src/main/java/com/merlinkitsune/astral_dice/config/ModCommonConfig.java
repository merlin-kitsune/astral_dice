package com.merlinkitsune.astral_dice.config;

import com.merlinkitsune.starengine.component.GameplayConfigValues;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 各加载器分别管理配置。配置加载或重载后，宿主通过 {@link #snapshot()} 更新共享常量。
 * 修改配置文件结构时递增 {@link #CONFIG_VERSION}，以便迁移前备份。
 */
public final class ModCommonConfig {
    public static final int CONFIG_VERSION = 11;

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue GIVE_GUIDE_BOOK_ON_FIRST_JOIN;
    public static final ModConfigSpec.BooleanValue GIVE_PARTY_TERMINAL_ON_FIRST_JOIN;
    public static final ModConfigSpec.DoubleValue MYSTERY_FLASH_CHEST_CHANCE;
    public static final ModConfigSpec.DoubleValue MYSTERY_FLASH_RARE_CHANCE;
    public static final ModConfigSpec.ConfigValue<String> MYSTERY_FLASH_RARE_TABLES;
    /** 客户端边框兼容。系统属性 {@code -Dastral_dice.modernUITooltipCompat=false} 优先。 */
    public static final ModConfigSpec.BooleanValue MODERNUI_TOOLTIP_FRAME_COMPAT;
    public static final ModConfigSpec.BooleanValue PARTY_ALLOW_FTB_INVITES;
    public static final ModConfigSpec.BooleanValue PARTY_ALLOW_OPAC_INVITES;
    public static final ModConfigSpec.BooleanValue PARTY_ALLOW_VANILLA_INVITES;
    /** 动作栏消息的显示时长，单位为 tick。 */
    public static final int ACTIONBAR_DURATION_TICKS = 60;

    /** 动作栏消息末尾的淡出时长，单位为 tick。 */
    public static final int ACTIONBAR_FADE_TICKS = 10;
    public static final ModConfigSpec.BooleanValue ENABLE_STAR_COIN_WALLET;
    /** 实验性升星开关的**权威默认值**(与 {@link #EXPERIMENTAL_STAR_UPGRADE} 对应)。 */
    public static final boolean EXPERIMENTAL_STAR_UPGRADE_DEFAULT = false;

    /** 控制骰子升阶重置和升星分级经验，实际消耗见 DiceStarUpgrade。 */
    public static final ModConfigSpec.BooleanValue EXPERIMENTAL_STAR_UPGRADE;
    public static final ModConfigSpec.BooleanValue DEPOSIT_STAR_COIN_ON_OBTAIN;
    public static final ModConfigSpec.IntValue STAR_COIN_WALLET_OFFSET_X;
    public static final ModConfigSpec.IntValue STAR_COIN_WALLET_OFFSET_Y;
    public static final ModConfigSpec.IntValue STAR_COIN_CONVERT_OFFSET_X;
    public static final ModConfigSpec.IntValue STAR_COIN_CONVERT_OFFSET_Y;
    public static final ModConfigSpec.IntValue STAR_COIN_BAG_CONVERT_OFFSET_X;
    public static final ModConfigSpec.IntValue STAR_COIN_BAG_CONVERT_OFFSET_Y;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("配置文件版本号:用于旧配置自动备份(CONFIG_VERSION),请勿手改")
                .define("config_version", CONFIG_VERSION);

        GIVE_GUIDE_BOOK_ON_FIRST_JOIN = builder.comment("是否在玩家第一次加入世界时给予《恋的规则书》(默认：true; 每个玩家每个世界只发放一次)")
                .define("give_guide_book_on_first_join", true);

        GIVE_PARTY_TERMINAL_ON_FIRST_JOIN = builder.comment("首次进入存档时发放 1 台派对社区终端。关闭后仍可合成。")
                .define("give_party_terminal_on_first_join", true);
        MYSTERY_FLASH_CHEST_CHANCE = builder.comment("普通战利品箱生成 1 枚普通谜之闪存的概率。四种等权。")
                .defineInRange("mystery_flash_chest_chance", 0.08D, 0.0D, 1.0D);
        MYSTERY_FLASH_RARE_CHANCE = builder.comment("稀有战利品箱生成 1 枚谜之闪存的概率。命中后 10% 为霓虹，其余四种等权。")
                .defineInRange("mystery_flash_rare_chest_chance", 0.15D, 0.0D, 1.0D);
        MYSTERY_FLASH_RARE_TABLES = builder.comment("额外稀有箱战利品表，使用半角逗号分隔完整 ID。如 example:chests/treasure")
                .define("mystery_flash_extra_rare_tables", "");

        // Modern UI 提示框边框兼容(仅客户端渲染,实现见 client/ModernUITooltipCompat)。
        // 背景:Modern UI 开启『现代提示框』后由它自己绘制整个提示框并在 RenderTooltipEvent.Pre 里取消原版渲染
        // ⇒ 任何「按原版路径写色」的方案都不会执行到;本线(26.1.2)平台只提供 RenderTooltipEvent.Texture(贴图 id)、
        // 没有颜色事件 ⇒ **本层是该线唯一的档位边框染色途径**(2026-10-04 取证 Modern UI 有 26.1.2 构建)。
        MODERNUI_TOOLTIP_FRAME_COMPAT = builder.comment("是否启用 Modern UI 提示框边框兼容(默认：true; 仅客户端渲染)",
                        "true = 悬停本模组物品时按稀有度档位写入边框描边色(临时借用 Modern UI 的描边配置,该次渲染结束立即还原);",
                        "false = 不介入,本模组物品在 Modern UI 下沿用其自身的边框配色;",
                        "多个第三方提示框模组同时存在时,本项只对 Modern UI 生效")
                .define("modernui_tooltip_frame_compat", true);

        builder.push("party").comment("=== 星之骰戏队伍 ===");
        PARTY_ALLOW_FTB_INVITES = builder.comment("允许队长批量邀请自己在 FTB Teams 的正式队员")
                .define("allow_ftb_invites", true);
        PARTY_ALLOW_OPAC_INVITES = builder.comment("允许队长批量邀请自己在 Open Parties and Claims 的正式队员")
                .define("allow_opac_invites", true);
        PARTY_ALLOW_VANILLA_INVITES = builder.comment("允许队长批量邀请自己所在的原版计分板队伍中的在线玩家")
                .define("allow_vanilla_invites", true);
        builder.pop();


        // === 星币钱包 ===
        // 面额口径固定为「1 星币 = 1、1 星币袋 = 9」(常量在 item/StarCoinCurrency,不开放配置)。
        // 余额本体由前置库 starengine 的 economy 账本承载(玩家持久化数据,不受死亡掉落影响)。
        builder.push("star_coin_wallet").comment("=== 星币钱包 ===");
        // 实验性升星开关(默认 false;关闭时行为与改动前完全一致:升阶合成继承母体、铁砧固定 10 级、星级 +1 —— 权威默认值见 EXPERIMENTAL_STAR_UPGRADE_DEFAULT)。
        EXPERIMENTAL_STAR_UPGRADE = builder.comment("实验性升星(默认：false)",
                        "false = 升阶合成继承母体星阶/卡牌/费用,铁砧升星固定 10 级经验、星级 +1;",
                        "true = 升阶合成产物重置为 0★、清空卡牌与费用并归还母体卡牌(费用不退),铁砧经验按输入骰子的分级标签取 5 / 10 / 15 / 20 / 30 级")
                .define("experimental_star_upgrade", false);

        ENABLE_STAR_COIN_WALLET = builder.comment("是否启用星币钱包(默认：true)",
                        "false = 物品栏不出现钱包按钮,星币/星币袋维持普通物品行为(与改动前一致);",
                        "true = 物品栏(生存/创造)左上角出现星币钱包按钮,点击可把物品栏与副手持有的",
                        "       星币/星币袋全部折算存入钱包")
                .define("enable_star_coin_wallet", true);
        DEPOSIT_STAR_COIN_ON_OBTAIN = builder.comment("获得星币时是否直接存入钱包(默认：true)",
                        "**仅在 enable_star_coin_wallet = true 时生效**(钱包关闭时该选项无意义);",
                        "true = 新获得的星币/星币袋(发放、拾取)直接折算入钱包,不进物品栏;",
                        "false = 新获得的星币/星币袋照常进物品栏")
                .define("deposit_star_coin_on_obtain", true);
        STAR_COIN_WALLET_OFFSET_X = builder.comment("星币钱包按钮位置偏移 X(像素,默认：0; 基座坐标由客户端按生存/创造分别取,见 StarCoinWalletButtons)")
                .defineInRange("star_coin_wallet_offset_x", 0, -2000, 2000);
        STAR_COIN_WALLET_OFFSET_Y = builder.comment("星币钱包按钮位置偏移 Y(像素,默认：0)")
                .defineInRange("star_coin_wallet_offset_y", 0, -2000, 2000);
        STAR_COIN_CONVERT_OFFSET_X = builder.comment("星币兑换(取出)按钮位置偏移 X(像素,默认：0)")
                .defineInRange("star_coin_convert_offset_x", 0, -2000, 2000);
        STAR_COIN_CONVERT_OFFSET_Y = builder.comment("星币兑换(取出)按钮位置偏移 Y(像素,默认：0)")
                .defineInRange("star_coin_convert_offset_y", 0, -2000, 2000);
        STAR_COIN_BAG_CONVERT_OFFSET_X = builder.comment("星币袋兑换(取出)按钮位置偏移 X(像素,默认：0)")
                .defineInRange("star_coin_bag_convert_offset_x", 0, -2000, 2000);
        STAR_COIN_BAG_CONVERT_OFFSET_Y = builder.comment("星币袋兑换(取出)按钮位置偏移 Y(像素,默认：0)")
                .defineInRange("star_coin_bag_convert_offset_y", 0, -2000, 2000);
        builder.pop();

        SPEC = builder.build();
    }

    private ModCommonConfig() {
    }

    /**
     * 把当前配置值打成平台无关快照,供库的
     * {@code GameplayConstants.applyConfig(GameplayConfigValues)} 使用。
     *
     * <p>调用前必须已完成配置注册({@code modContainer.registerConfig(...)}),
     * 否则各 {@code ConfigValue#get()} 会因配置尚未加载而抛异常。
     */
    public static GameplayConfigValues snapshot() {
        return new GameplayConfigValues(
                GIVE_GUIDE_BOOK_ON_FIRST_JOIN.get(),
                ACTIONBAR_DURATION_TICKS,
                ACTIONBAR_FADE_TICKS);
    }
}
