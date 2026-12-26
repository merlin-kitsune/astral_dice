package com.merlinkitsune.astral_dice.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** 仅在物理客户端注册，选项保留原有键名、默认值和取值范围。 */
public final class ModClientConfig {
    public static final ModConfigSpec SPEC;

    /** 客户端边框兼容。系统属性 {@code -Dastral_dice.modernUITooltipCompat=false} 优先。 */
    public static final ModConfigSpec.BooleanValue MODERNUI_TOOLTIP_FRAME_COMPAT;
    public static final ModConfigSpec.IntValue STAR_COIN_WALLET_OFFSET_X;
    public static final ModConfigSpec.IntValue STAR_COIN_WALLET_OFFSET_Y;
    public static final ModConfigSpec.IntValue STAR_COIN_CONVERT_OFFSET_X;
    public static final ModConfigSpec.IntValue STAR_COIN_CONVERT_OFFSET_Y;
    public static final ModConfigSpec.IntValue STAR_COIN_BAG_CONVERT_OFFSET_X;
    public static final ModConfigSpec.IntValue STAR_COIN_BAG_CONVERT_OFFSET_Y;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        // Modern UI 提示框边框兼容(仅客户端渲染,实现见 client/ModernUITooltipCompat)。
        // 背景:Modern UI 开启『现代提示框』后由它自己绘制整个提示框并在 RenderTooltipEvent.Pre 里取消原版渲染
        // ⇒ 任何「按原版路径写色」的方案都不会执行到;本线(26.1.2)平台只提供 RenderTooltipEvent.Texture(贴图 id)、
        // 没有颜色事件 ⇒ **本层是该线唯一的档位边框染色途径**(2026-10-04 取证 Modern UI 有 26.1.2 构建)。
        MODERNUI_TOOLTIP_FRAME_COMPAT = builder.comment("是否启用 Modern UI 提示框边框兼容(默认：true; 仅客户端渲染)",
                        "true = 悬停本模组物品时按稀有度档位写入边框描边色(临时借用 Modern UI 的描边配置,该次渲染结束立即还原);",
                        "false = 不介入,本模组物品在 Modern UI 下沿用其自身的边框配色;",
                        "多个第三方提示框模组同时存在时,本项只对 Modern UI 生效")
                .define("modernui_tooltip_frame_compat", true);

        builder.push("star_coin_wallet");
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

    private ModClientConfig() {}
}
