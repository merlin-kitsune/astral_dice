package com.merlinkitsune.astral_dice.config;

import com.merlinkitsune.starengine.component.GameplayConfigValues;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 各加载器分别管理配置。配置加载或重载后，宿主通过 {@link #snapshot()} 更新共享常量。
 * 修改配置文件结构时递增 {@link #CONFIG_VERSION}，以便迁移前备份。
 */
public final class ModCommonConfig {
    public static final int CONFIG_VERSION = 13;

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue GIVE_GUIDE_BOOK_ON_FIRST_JOIN;
    public static final ForgeConfigSpec.BooleanValue GIVE_PARTY_TERMINAL_ON_FIRST_JOIN;
    public static final ForgeConfigSpec.DoubleValue MYSTERY_FLASH_CHEST_CHANCE;
    public static final ForgeConfigSpec.DoubleValue MYSTERY_FLASH_RARE_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<String> MYSTERY_FLASH_RARE_TABLES;

    public static final ForgeConfigSpec.BooleanValue PARTY_ALLOW_FTB_INVITES;
    public static final ForgeConfigSpec.BooleanValue PARTY_ALLOW_OPAC_INVITES;
    public static final ForgeConfigSpec.BooleanValue PARTY_ALLOW_VANILLA_INVITES;
    /** 动作栏消息的显示时长，单位为 tick。 */
    public static final int ACTIONBAR_DURATION_TICKS = 60;

    /** 动作栏消息末尾的淡出时长，单位为 tick。 */
    public static final int ACTIONBAR_FADE_TICKS = 10;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STAR_COIN_WALLET;
    public static final ForgeConfigSpec.BooleanValue DEPOSIT_STAR_COIN_ON_OBTAIN;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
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
        builder.pop();

        SPEC = builder.build();
    }

    private ModCommonConfig() {
    }

    /**
     * 把当前配置值打成平台无关快照,供库的
     * {@code GameplayConstants.applyConfig(GameplayConfigValues)} 使用。
     *
     * <p>调用前必须已完成配置注册(注册后 Forge 会在配置加载阶段填入真实值),
     * 否则各 {@code ConfigValue#get()} 会因配置尚未加载而抛异常。
     */
    public static GameplayConfigValues snapshot() {
        return new GameplayConfigValues(
                GIVE_GUIDE_BOOK_ON_FIRST_JOIN.get(),
                ACTIONBAR_DURATION_TICKS,
                ACTIONBAR_FADE_TICKS);
    }
}
