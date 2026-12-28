package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.network.ActionBars;
import net.minecraft.client.renderer.RenderPipelines;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.client.CardShopClientState;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.item.sign.LinglingSignManager;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import com.merlinkitsune.astral_dice.item.sign.ParunanSignItem;
import com.merlinkitsune.astral_dice.network.CardShopBuyPayload;
import com.merlinkitsune.astral_dice.network.CardShopTransferListPayload;
import com.merlinkitsune.astral_dice.network.CardShopTransferPayload;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.astral_dice.shop.CardShopMenu;
import com.merlinkitsune.starengine.economy.StarCoinWalletState;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 卡牌商店的购买和转账界面。
 * 单击只选中卡牌，双击请求快速购买，拖到有效物品栏格也会发送购买请求。由服务端确认并结算。
 * 转账视图保留服务端候选排序，以 UUID 识别收款人。搜索框及滚动条在面板底图之后绘制。
 */
public class CardShopScreen extends AbstractContainerScreen<CardShopMenu> {

    // ── 主面板 ────────────────────────────────────────────────
    private static final int GUI_WIDTH = 288;
    private static final int GUI_HEIGHT = 187;

    private static final int FRAME_X0 = 7;
    private static final int FRAME_PITCH = 46;
    private static final int FRAME_Y = 28;
    private static final int FRAME_W = 44;
    private static final int FRAME_H = 61;
    /** 卡面安全区 38x38（框内偏移 +3,+3 ⇒ bg (10+46i,31)-(47+46i,68)） */
    private static final int FACE_SIZE = 38;
    private static final int FACE_X_OFF = 3;
    private static final int FACE_Y_OFF = 3;
    /** 卡名在名称区内居中。超过可用宽度时按原字号滚动。 */
    private static final int NAME_BOX_X0 = 3;
    private static final int NAME_BOX_W = 38;
    /** 名称框纵向裁剪区（scissor 用）：实测填充行 y∈[43,58] ⇒ 高 16 */
    private static final int NAME_BOX_Y0 = 43;
    private static final int NAME_BOX_H = 16;
    /** 名称水平锚点 = 名称框内区中心：内区中心 21.5，取 22 传入可得到 21.5 的真实居中 */
    private static final int NAME_CENTER_X_OFF = 22;
    /** 卡名绘制基线，相对于卡牌边框。 */
    private static final int NAME_Y_OFF = 47;
    private static final int PROMO_W = 17;
    private static final int PROMO_H = 14;

    private static final int EXCHANGE_X = 11;
    private static final int EXCHANGE_Y = 109;
    private static final int BUTTON_SIZE = 32;
    private static final int TRANSFER_X = 48;
    private static final int TRANSFER_Y = 109;
    private static final int HOURGLASS_X = 86;
    private static final int HOURGLASS_Y = 109;
    private static final int HOURGLASS_W = 20;
    private static final int HOURGLASS_H = 32;

    private static final int BALANCE_X = 11;
    private static final int BALANCE_Y = 145;
    private static final int BALANCE_W = 96;
    private static final int BALANCE_H = 24;
    /**
     * 余额显示沿用玩家物品栏钱包锚点。按钮坐标加 2 像素边距即为底图坐标。
     * 星币图标已绘制在钱包底图中。
     */
    private static final int BALANCE_TEXT_RIGHT = 90;
    private static final int BALANCE_TEXT_DY = 9;

    private static final int GRID_X = 114;
    private static final int GRID_Y = 99;
    private static final int GRID_W = 166;
    private static final int GRID_H = 80;
    /** 物品格 pitch / 格内边长（槽位坐标一律由 CardShopMenu 的常量派生，保证「物品落在实测内格」） */
    private static final int GRID_PITCH = 18;
    private static final int CELL_SIZE = 16;

    private static final int TITLE_X = 7;
    private static final int TITLE_Y = 3;
    private static final int TITLE_W = 274;
    private static final int TITLE_H = 19;
    /** 标题文字锚点 = 整张面板中心 x=144（品红区中心 143.5，差 0.5px 可忽略） */
    private static final int TITLE_CENTER_X = GUI_WIDTH / 2;
    /** 标题文字顶边 = 品红区垂直中心 12(bg) 上移 4px ⇒ TITLE_Y+6 */
    private static final int TITLE_TEXT_Y = TITLE_Y + 6;
    /** 大酬宾流光换帧速率：8 tick/帧（用户口径「按照 8t 的速率循环播放」） */
    private static final int TITLE_FRAME_TICKS = 8;

    // 转账面板常量使用局部坐标。绘制、控件和命中判定共用同一套换算。
    private static final int TP_SCALE = 1;
    /** 转账面板总宽包括左侧底板与右侧按钮列，居中计算使用总尺寸。 */
    private static final int TP_PANEL_W = 141;
    private static final int TP_PANEL_H = 183;
    /** 面板原点（居中）：(288-141*1)/2 = 73；(187-183*1)/2 = 2 */
    private static final int TP_X = (GUI_WIDTH - TP_PANEL_W * TP_SCALE) / 2;
    private static final int TP_Y = (GUI_HEIGHT - TP_PANEL_H * TP_SCALE) / 2;
    /** 转账面板左侧底图宽度。 */
    private static final int TP_BG_W = 107;
    private static final int TP_BG_H = 183;
    // 搜索框：素材自带放大镜 ⇒ 右端是「刷新名单」热区，左侧才是输入框本体（原版 EditBox）。
    // ⚠️ TP_SEARCH_FIELD_* / TP_SEARCH_REFRESH_X 都是**相对 TP_SEARCH_X/Y 的素材内偏移**，
    //    控件构造时必须写成 panelX + TP_SEARCH_X + TP_SEARCH_FIELD_X（漏掉素材原点会把框画到面板左上角）。
    // 新搜索条 99x14（旧 82x12）⇒ 底图宽 107 下 x = (107-99)/2 = 4 居中、y = 4；
    //   条内输入凹槽 = (1,1)-(97,12)，放大镜白像素实测 bbox = 条内 x88..95 ⇒ 输入框右界取条内 88。
    private static final int TP_SEARCH_X = 4;
    private static final int TP_SEARCH_Y = 4;
    private static final int TP_SEARCH_W = 99;
    private static final int TP_SEARCH_H = 14;
    private static final int TP_SEARCH_FIELD_X = 3;
    /** 搜索框在面板中的坐标。 */
    private static final int TP_SEARCH_FIELD_Y = 2;
    /** 搜索框实际输入宽度，为底图上的放大镜留出空间。 */
    private static final int TP_SEARCH_FIELD_W = 65;
    private static final int TP_SEARCH_FIELD_H = 10;
    /** 放大镜热区左缘（**面板内坐标**）= 条内 86 ⇒ 4+86 = 90（放大镜白像素起于条内 x88，留 2px 余量） */
    private static final int TP_SEARCH_REFRESH_X = TP_SEARCH_X + 88;
    /** 右侧按钮列紧邻底图并留出 2 像素间距。 */
    private static final int TP_BACK_X = 109;
    /** 返回按钮纵向对齐搜索栏。 */
    private static final int TP_BACK_Y = 3;
    private static final int TP_BACK_W = 16;
    private static final int TP_BACK_H = 16;
    private static final int TP_CONFIRM_X = 109;
    private static final int TP_CONFIRM_Y = 24;
    private static final int TP_CONFIRM_W = 32;
    private static final int TP_CONFIRM_H = 22;
    // 只读显示当前选择的转账金额。
    private static final int TP_AMOUNT_X = 109;
    private static final int TP_AMOUNT_Y = 46;
    private static final int TP_AMOUNT_W = 32;
    private static final int TP_AMOUNT_H = 14;
    // 四档 5/10/15/20（尺寸 24x15、间距 15 均**不变**，只随底图宽度右移 15px）
    private static final int TP_LIMIT_X = 109;
    private static final int TP_LIMIT_Y0 = 60;
    private static final int TP_LIMIT_PITCH = 15;
    private static final int TP_LIMIT_W = 24;
    private static final int TP_LIMIT_H = 15;
    /** 滑轨的绘制坐标。滚动条的可点击范围比贴图更宽。 */
    private static final int TP_RAIL_X = 96;
    private static final int TP_RAIL_Y = 25;
    private static final int TP_RAIL_W = 6;
    private static final int TP_RAIL_H = 154;
    private static final int TP_SLIDE_X = 93;
    private static final int TP_SLIDE_W = 12;
    private static final int TP_SLIDE_H = 17;
    /** 玩家列表的横向范围，不包含滚动条。 */
    private static final int TP_ROW_X = 2;
    private static final int TP_ROW_RIGHT = 93;
    private static final int TP_ROW_Y0 = 29;
    private static final int TP_ROW_H = 18;
    private static final int TP_ROWS = 8;
    // 行内布局：头像 / 玩家名 / 星币标 / 余额 / 选中指示
    private static final int TP_FACE_X = 6;
    /** 玩家头像在列表行内的垂直偏移。 */
    private static final int TP_FACE_Y_OFF = 0;
    private static final int TP_FACE_SIZE = 16;
    private static final int TP_NAME_X = 24;
    private static final int TP_NAME_MAX_W = 52;
    private static final int TP_COIN_X = 24;
    /** 星币标 Y 偏移：与余额文本**顶边对齐**（增补二 §2 口径 coinY = balanceTextY + 0） */
    private static final int TP_COIN_Y_OFF = 9;
    private static final int TP_COIN_SIZE = 7;
    /** star_coin_small.png 是 13x13，取 (3,3) 处的 7x7 子区 */
    private static final int TP_COIN_U = 3;
    private static final int TP_COIN_SRC = 13;
    private static final int TP_BALANCE_X = 33;
    private static final int TP_BALANCE_Y_OFF = 9;
    /** 收款人选中标记在列表行内的位置。 */
    private static final int TP_SELECT_X = 78;
    private static final int TP_SELECT_Y_OFF = 1;
    private static final int TP_SELECT_W = 13;
    private static final int TP_SELECT_H = 12;
    /** 玩家名 marquee（增补 §1）：起始停 20 tick → 每 2 tick 移 1px → 到尾反向（纯视觉，不影响命中区） */
    private static final int TP_NAME_HOLD_TICKS = 20;
    private static final int TP_NAME_STEP_TICKS = 2;
    /** 悬停行的半透明灰底（设计文档 (170,170,170,α≈0x66)） */
    private static final int COLOR_ROW_HOVER = 0x66AAAAAA;
    /** 四档固定金额 */
    private static final int[] LIMITS = {5, 10, 15, 20};

    private static final int COLOR_GOLD = 0xFFFFD700;
    private static final int COLOR_GREEN = 0xFF55FF55;
    /** 拒绝信号（§4）闪烁用的红相颜色（与白字交替 ⇒ 红白闪） */
    private static final int COLOR_RED = 0xFFFF5555;
    private static final int COLOR_GRAY = 0xFFB0B0B0;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_YELLOW = 0xFFFFFF55;

    // ── 随从星光兑换确认弹窗（主视图原生按钮在自身星光不足时触发） ──
    private static final int CM_W = 228;
    private static final int CM_H = 148;
    private static final int CM_BTN_W = 86;
    private static final int CM_BTN_H = 18;
    private static final int CM_BTN_GAP = 16;
    private static final int CM_VISIBLE_ROWS = 4;
    private static final int CM_ROW_H = 15;
    private static final int CM_LIST_TOP = 40;
    private static final int CM_LIST_BOTTOM = 112;
    private static final int CM_ROW_Y0 = 45;
    private static final int CM_CB_SIZE = 9;
    private long companionSelectionQuoteId = 0L;
    private final java.util.Set<UUID> companionUnchecked = new java.util.HashSet<>();
    private int companionScroll = 0;

    private record CompanionPreview(int selectedCompanions, int baseCoins, int bonusCoins,
                                    boolean canConfirm, int[] debits, int[] remainings) {
    }

    private boolean transferView = false;
    /** 记录最近一帧是否绘制主视图，供界面测试读取。 */
    private boolean lastMainViewPainted = true;
    private UUID transferSelectedPlayer;
    /** 列表窗口顶端在搜索结果中的行号。 */
    private int transferScroll = 0;
    /** 金额权威值（恒 5..20；金额框只是它的一个视图） */
    private int transferAmount = LIMITS[0];
    private final List<CardShopTransferListPayload.Entry> transferFiltered = new ArrayList<>();
    /** 上次过滤的完整名单，用于检测服务端刷新。 */
    private List<CardShopTransferListPayload.Entry> transferFilteredFrom = List.of();
    private String transferFilteredQuery = "";
    /** 搜索框（原版 EditBox；手工 render，不进 renderables） */
    private EditBox transferSearchBox;
    // 金额**输入框**已整体删除 —— 金额只由 4 个档位按钮决定，
    //   面板上的金额框（shop_transfer_limit.png + 居中白字）从此是**只读显示**。
    /** 滚动条（原版 AbstractSliderButton 子类；滑轨 6px ⇒ 控件矩形 12px 宽） */
    private TransferScrollBar transferScrollBar;
    /**
     * 名称 marquee 的**共享相位**（卡名与转账面板玩家名共用）：{@code containerTick} 里无条件 +1，
     * 切换视图（{@link #openTransferView()}/{@link #closeTransferView()}）时归零 ⇒ 同一界面内的所有
     * 滚动共用同一时钟，且每次进入视图都从「停顿」相位起步。
     */
    private int nameMarqueeTick = 0;
    /** 确认转账按钮按下反馈剩余 tick（画 shop_transfer_export_push.png） */
    private int transferConfirmPressTicks = 0;
    /** 四档金额按钮按下反馈剩余 tick 与其下标（-1 = 无；画 shop_transfer_button_limit_{i+1}_1.png） */
    private int transferLimitPressTicks = 0;
    private int transferLimitPressIndex = -1;
    /** 左按钮（星光兑换）按下反馈剩余 tick */
    private int exchangePressTicks = 0;
    /** 中按钮（进入转账界面）按下反馈剩余 tick（不可用时也置位 ⇒ 画 _push_1） */
    private int transferPressTicks = 0;

    // ── 拖拽购买状态（纯客户端；服务端无感知，故「未拖到物品栏 ⇒ 卡牌移回」天然成立） ──
    /** 正在被拖动的货架格索引（-1 = 未拖动） */
    private int dragIndex = -1;
    /** 跟手幽灵中心（界面坐标系，未加 leftPos/topPos） */
    private double dragCenterX = 0.0D;
    private double dragCenterY = 0.0D;
    /** 同一卡框两次点击的最大间隔（毫秒）。 */
    private static final long DOUBLE_CLICK_MS = 280L;
    /** 拖拽升格阈值（像素）：按下后位移超过它才算拖拽，否则只当「单击选中」 */
    private static final double DRAG_THRESHOLD = 4.0D;

    // 卡牌点击与拖拽状态。
    /** 单击选中的卡框（-1 = 无）：边框画 shop_card_select.png；空 / 已售牌位点击不改变它 */
    private int selectedIndex = -1;
    /** 双击判定：上一次落在卡框上的按下（框索引 + 毫秒时刻；-1 = 无双击相位） */
    private int lastClickIndex = -1;
    private long lastClickMillis = 0L;
    /** 本次按下的卡框与按下点（-1 = 没按在卡框上）—— 位移超过阈值才升级成拖拽 */
    private int pressedIndex = -1;
    private double pressX = 0.0D;
    private double pressY = 0.0D;
    /** 本次按下是否已经就「余额不足」提示过一次（拖拽升格失败时只提示一次，避免逐帧刷屏） */
    private boolean dragGateWarned = false;

    // 界面测试读数，在绘制处更新。
    /** 货架底图种类（{@link #shelfTexKind} 的取值）：售罄 / 选中 / 悬停 / 普通 */
    private static final String SHELF_TEX_SOLDOUT = "soldout";
    private static final String SHELF_TEX_SELECT = "select";
    private static final String SHELF_TEX_CURSOR = "cursor";
    private static final String SHELF_TEX_NORMAL = "normal";
    /** 每个卡框最近一帧实际画的底图种类（见 {@link #renderShelf} 的赋值点）；null = 还没渲染过 */
    private final String[] shelfTexKind = new String[CardShopMenu.SHELF_SIZE];
    /** 最近一帧实际画的两个主视图图标贴图名（见 {@link #renderMainButtons} 的赋值点） */
    private String lastExchangeTex = "starlight_exchange.png";
    private String lastTransferTex = "shop_transfer_button.png";
    /** 记录最近一帧的悬停状态，供界面测试读取。 */
    private boolean lastHoverExchange = false;
    private boolean lastHoverTransfer = false;
    // 记录本帧 GUI 鼠标坐标，供界面测试读取。
    private int lastMouseX = -1;
    private int lastMouseY = -1;
    private int lastHoverCard = -1;
    /** 记录本帧转账面板绘制的翻译键，供界面测试读取。 */
    private final List<String> transferTextKeys = new ArrayList<>();
    /** 记录被客户端拒绝的兑换点击次数，供界面测试读取。 */
    private int exchangeRejectClicks = 0;

    // 记录本帧转账视图绘制结果，供界面测试读取。
    /** 本帧 renderBg 是否画了商店底图（转账视图下必须为 false）。 */
    private boolean lastBgPainted = false;
    /** 本帧容器槽位物品的绘制 / 跳过次数（转账视图下 draw 必须为 0 且 skip > 0）。 */
    private int lastSlotDraws = 0;
    private int lastSlotSkips = 0;
    /** 本帧是否走了「允许画幽灵卡」的分支（转账视图下必须为 false）。 */
    private boolean lastGhostAllowed = false;
    /** 占位文案「搜索玩家名」本帧的居中锚点与文本宽（未画时 = -1 / 0）。 */
    private int lastPlaceholderX = -1;
    private int lastPlaceholderW = 0;
    /** 空名单提示本帧的居中锚点与文本宽（未画时 = -1 / 0）。 */
    private int lastEmptyX = -1;
    private int lastEmptyW = 0;

    /** 左键按住时允许拖动。释放时清除，防止拖拽状态残留。 */
    private boolean leftDragHeld = false;

    /** 卡面素材存在性缓存（避免每帧对资源管理器做最多 7 次查询；界面重建时清空） */
    private final Map<Identifier, Boolean> faceCache = new HashMap<>();

    public CardShopScreen(CardShopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
        this.titleLabelX = -10000;
        this.titleLabelY = -10000;
        this.inventoryLabelX = -10000;
        this.inventoryLabelY = -10000;
        CardShopClientState.clear();
    }

    @Override
    protected void init() {
        super.init();
        faceCache.clear();
        // 控件坐标依赖 leftPos/topPos ⇒ 必须在 super.init() 之后建
        buildTransferWidgets();
    }

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/shop/" + name);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 背景暗化（2026-11-06 用户裁决，各线统一）：本类整体覆写了 extractBackground 且不调 super，
        //   原版容器屏那条「只压透明暗化渐变」的路径不会发生 ⇒ 这里显式补一次；模糊按裁决不做。
        this.extractTransparentBackground(guiGraphics);
        // 每帧重新统计槽位绘制与跳过次数。
        this.lastSlotDraws = 0;
        this.lastSlotSkips = 0;
        if (transferView) {
            this.lastBgPainted = false;
            return;
        }
        this.lastBgPainted = true;
        blit(guiGraphics, tex("card_shop_inventory_bg.png"), 0, 0, GUI_WIDTH, GUI_HEIGHT);
        // 物品格底纹（槽位坐标 = 实测内格起点，见 CardShopMenu.INVENTORY_X/Y/HOTBAR_Y）
        blit(guiGraphics, tex("shop_item_inventory.png"), GRID_X, GRID_Y, GRID_W, GRID_H);
    }

    /**
     * 任务Q §3 覆写：转账视图下**容器槽位物品一律不画**。
     * <p>原版 {@link AbstractContainerScreen#render} 的槽位循环跑在 renderLabels 之前、也就是本类 render 的
     * 面板绘制之前 ⇒ 面板底图只有 107px 宽，其右列 34px 与下方物品栏区域原本会把卡牌/物品图标透出来
     * （用户实报的「图标透传依旧存在」）。这里连物品栏一起跳过：转账面板是**完全独立**的一页。
     */
    @Override
    protected void extractSlot(GuiGraphicsExtractor guiGraphics, Slot slot, int mouseX, int mouseY) {
        if (transferView) {
            this.lastSlotSkips++;
            return;
        }
        this.lastSlotDraws++;
        super.extractSlot(guiGraphics, slot, mouseX, mouseY);
    }

    /** 任务Q §3 覆写：转账视图下**不画槽位悬停高亮**（否则半透明白块会浮在暗化后的世界上）。 */
    // 26.1.2 平台差异：原版把槽高亮改为私有 extractSlotHighlightBack/Front，无法再按槽屏蔽，
    // 故卡片槽会显示原版悬停高亮（纯视觉差异，不影响交互与数据）。

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        // 原版标签一律不画（标题与物品栏标签坐标已挪到屏幕外）
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (exchangePressTicks > 0) {
            exchangePressTicks--;
        }
        if (transferPressTicks > 0) {
            transferPressTicks--;
        }
        if (transferConfirmPressTicks > 0) {
            transferConfirmPressTicks--;
        }
        if (transferLimitPressTicks > 0) {
            transferLimitPressTicks--;
        }
        // 名称 marquee 共享相位：主视图（卡名）与二级视图（玩家名）都靠它推进（见 nameMarqueeTick）
        nameMarqueeTick++;
        // 拒绝信号（§4）倒计时：由服务端的 CardShopDenyPayload 置位 ⇒ 每 tick 递减，渲染层据此染红数字
        CardShopClientState.tickDeny();
        if (transferView) {
            // 转账成功后返回商店主视图。
            if (this.menu.isTransferUsedThisSession()) {
                closeTransferView();
            }
        }
        if (isCompanionConfirmOpen()) {
            dragIndex = -1;
            pressedIndex = -1;
            if (canExchange() || this.menu.transferCooldownSeconds() > 0) {
                cancelCompanionConfirm();
            }
        }
        // 按界面收到的左键状态判断拖拽。窗口失焦时也取消拖拽。
        if (dragIndex >= 0 && !leftDragHeld) {
            dragIndex = -1;
        }
        if (dragIndex >= 0 && this.minecraft != null && !this.minecraft.isWindowActive()) {
            dragIndex = -1;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        // 转账界面单独绘制，避免底层商店内容透出。
        this.lastMainViewPainted = !transferView;
        if (!transferView) {
            renderTitle(guiGraphics);
            renderShelf(guiGraphics, mouseX, mouseY);
            renderBalance(guiGraphics);
            renderMainButtons(guiGraphics, mouseX, mouseY);
        } else {
            renderTransferPanel(guiGraphics, mouseX, mouseY);
        }
        // 幽灵卡牌画在最上层（在物品栏、余额条、按钮之上；tooltip 的 z 更高）
        // 转账视图下不画幽灵卡（完全独立的一页；拖拽状态在打开面板的那次点击里就已清掉，
        //   这里把「不画」写死，堵住任何残留路径把卡面透到面板上）。
        boolean confirmOpen = isCompanionConfirmOpen();
        this.lastGhostAllowed = !transferView && !confirmOpen;
        if (!transferView && !confirmOpen) {
            renderDragGhost(guiGraphics);
        }
        if (!transferView && !confirmOpen) {
            // 转账视图下也不再画容器槽位的悬停 tooltip（否则会浮到转账面板之上）
            this.extractTooltip(guiGraphics, mouseX, mouseY);
        }
        if (!confirmOpen) {
            renderShopTooltips(guiGraphics, mouseX, mouseY);
        } else {
            renderCompanionConfirmModal(guiGraphics, mouseX, mouseY);
        }
    }

    @Override
    public void removed() {
        super.removed();
        dragIndex = -1;
        leftDragHeld = false;
        CardShopClientState.clear();
    }

    // ────────────────────────────── 主视图绘制 ──────────────────────────────

    private void renderTitle(GuiGraphicsExtractor guiGraphics) {
        if (this.menu.isPromotionActive()) {
            int frame = titleLightFrame() + 1;
            blit(guiGraphics, tex("shop_title_light_" + frame + ".png"), TITLE_X, TITLE_Y, TITLE_W, TITLE_H);
        } else {
            blit(guiGraphics, tex("shop_title.png"), TITLE_X, TITLE_Y, TITLE_W, TITLE_H);
        }
        guiGraphics.centeredText(this.font, Component.translatable("gui.astral_dice.card_shop"),
                this.leftPos + TITLE_CENTER_X, this.topPos + TITLE_TEXT_Y, COLOR_WHITE);
    }

    /** 流光帧 = 全局 gameTick / 8 mod 3（全局刻 ⇒ 同服两人看到的配色一致）；播不播由 DataSlot[7] 决定 */
    private int titleLightFrame() {
        long tick = this.minecraft != null && this.minecraft.level != null ? this.minecraft.level.getGameTime() : 0L;
        return (int) ((tick / TITLE_FRAME_TICKS) % 3L);
    }

    private void renderShelf(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        this.lastHoverCard = -1; // 每帧重算悬停卡框（售罄牌位不算悬停目标）
        for (int i = 0; i < CardShopMenu.SHELF_SIZE; i++) {
            int x = this.leftPos + FRAME_X0 + FRAME_PITCH * i;
            int y = this.topPos + FRAME_Y;
            ItemStack stack = this.menu.getSlot(i).getItem();
            // **槽内无卡一律用售罄底图**：已售出、正被拖动（卡已离开货架）、
            // 以及本次开店本就空着的槽，底框全部画 shop_card_soldout.png，且不叠卡面与名称；
            // 有卡才画底图（选中 / 悬停 / 普通三种，见下）。卡框恒为 6 个，不随上架数量增减。
            if (this.menu.isSold(i) || i == dragIndex || stack.isEmpty()) {
                blitAbs(guiGraphics, tex("shop_card_soldout.png"), x, y, FRAME_W, FRAME_H);
                this.shelfTexKind[i] = SHELF_TEX_SOLDOUT;
                continue;
            }
            // 「鼠标指向（悬停）」与「点击/选中」拆成两张底图，
            //   优先级 **选中 > 悬停 > 普通** ⇒ 已选中的卡框恒画 shop_card_select.png（点击/选中的
            //   视觉承诺不变），仅「未选中但鼠标指向」画 shop_card_cursor.png，两者都不满足画 shop_card.png。
            //   拖动中的跟手幽灵**不属于这里**（见 renderDragGhost）：它仍是原版 16×16 小图标。
            boolean hovered = isHoveringAbs(mouseX, mouseY, x, y, FRAME_W, FRAME_H);
            if (hovered) {
                this.lastHoverCard = i;
            }
            String cardTex;
            if (i == selectedIndex) {
                cardTex = "shop_card_select.png";
                this.shelfTexKind[i] = SHELF_TEX_SELECT;
            } else if (hovered) {
                cardTex = "shop_card_cursor.png";
                this.shelfTexKind[i] = SHELF_TEX_CURSOR;
            } else {
                cardTex = "shop_card.png";
                this.shelfTexKind[i] = SHELF_TEX_NORMAL;
            }
            blitAbs(guiGraphics, tex(cardTex), x, y, FRAME_W, FRAME_H);
            drawCardFace(guiGraphics, stack, x + FACE_X_OFF, y + FACE_Y_OFF);
            drawCardName(guiGraphics, stack, x, y);
            if (this.menu.isDiscounted(i)) {
                // 「经商被动图标」= 折扣角标，由**卡面右下角**改贴**卡面右上角**。
                //   原位置正好压住卡面自带的「费用点数」（卡面素材 64x64 的右下角画着红/蓝费用点，渲染时按
                //   FACE_SIZE/64.0F 缩到 38x38 ⇒ 17x14 的角标把费用点数完全盖住）⇒ 用户报「遮挡费用」。
                //   新位置只改 y（横向仍右对齐），角标贴卡面内区**顶边**，不再压住任何费用信息。
                blitAbs(guiGraphics, tex("shop_promotion.png"),
                        x + FACE_X_OFF + FACE_SIZE - PROMO_W, y + FACE_Y_OFF, PROMO_W, PROMO_H);
            }
        }
    }

    /** 拖动时在光标位置绘制物品图标。 */
    private void renderDragGhost(GuiGraphicsExtractor guiGraphics) {
        if (dragIndex < 0 || dragIndex >= CardShopMenu.SHELF_SIZE) {
            return;
        }
        ItemStack stack = this.menu.getSlot(dragIndex).getItem();
        stack = displayStack(stack);
        if (stack.isEmpty()) {
            return;
        }
        int x = (int) Math.round(dragCenterX) - 8;
        int y = (int) Math.round(dragCenterY) - 8;
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(0.0F, 0.0F);
        guiGraphics.item(stack, x, y);
        guiGraphics.itemDecorations(this.font, stack, x, y);
        guiGraphics.pose().popMatrix();
    }

    /**
     * 「怪力乱神」佩戴时，货架上的路障**视觉上**显示为强化拒止（真实购买落地的仍是路障，转换由服务端 {@code CardShopMenu} 负责）。
     * <p>纯客户端只读：{@link LinglingSignManager#isEquipped} 只读 Curios **双端同步**缓存（同本类 {@code ParunanSignItem.isEquipped}
     * 的既有先例），不写任何状态、不伪造物品 ⇒ 拖拽 / 购买 / 扣费的既有链路完全不变。
     */
    private ItemStack displayStack(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(ModItems.EFFECT_CARD_BARRICADE.get())) return stack;
        if (this.minecraft == null || this.minecraft.player == null) return stack;
        if (!LinglingSignManager.isEquipped(this.minecraft.player)) return stack;
        return LinglingSignManager.displayAsRepulsion(stack);
    }

    /**
     * 卡面贴图：默认 {@code textures/gui/shop/card/(物品注册名).png}。
     * <p><b>护法立牌（{@code misaki_sign}）佩戴时换「减费版」卡面</b>：该立牌被动把「名刀·嘎呜切」的战斗费用
     * 从 4 点降到 3 点（服务端 {@code MisakiSignItem#getMeitoCost}），而卡面 64×64 素材右下角**画着费用点**，
     * 照原样显示会让玩家看到 4 点、与真实结算不符 ⇒ 佩戴时改画减费素材
     * {@code attack_card_meito_discount.png}（源素材 {@code images/shop/card+event/嘎呜切减费.png}）。
     * <p>纯客户端只读：{@link MisakiSignItem#hasMisakiEquipped} 只读 Curios **双端同步**缓存（同本类
     * {@code LinglingSignManager.isEquipped} 的既有先例），不写状态、不伪造物品 ⇒ 拖拽 / 购买 / 扣费链路不变。
     * 减费素材缺失（资源包覆盖等）时自动回退原卡面，不崩。
     */
    private Identifier cardFaceTexture(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        Identifier base = Identifier.fromNamespaceAndPath(id.getNamespace(),
                "textures/gui/shop/card/" + id.getPath() + ".png");
        if (!stack.is(ModItems.ATTACK_CARD_MEITO.get())) {
            return base;
        }
        if (this.minecraft == null || this.minecraft.player == null
                || !MisakiSignItem.hasMisakiEquipped(this.minecraft.player)) {
            return base;
        }
        Identifier discount = Identifier.fromNamespaceAndPath(id.getNamespace(),
                "textures/gui/shop/card/" + id.getPath() + "_discount.png");
        return faceExists(discount) ? discount : base;
    }

    /** 卡面图标：astral_dice:textures/gui/shop/card/(物品注册名).png（64x64 整体等比缩放到 38x38） */
    private void drawCardFace(GuiGraphicsExtractor guiGraphics, ItemStack stack, int x, int y) {
        stack = displayStack(stack);
        Identifier face = cardFaceTexture(stack);
        if (!faceExists(face)) {
            // 缺素材 ⇒ 画占位（半透明底 + 问号），不崩
            guiGraphics.fill(x, y, x + FACE_SIZE, y + FACE_SIZE, 0x66000000);
            guiGraphics.centeredText(this.font, "?", x + FACE_SIZE / 2, y + FACE_SIZE / 2 - 4, COLOR_GRAY);
            return;
        }
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(x, y);
        float scale = FACE_SIZE / 64.0F;
        guiGraphics.pose().scale(scale, scale);
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, face, 0, 0, 0.0F, 0.0F, 64, 64, 64, 64);
        guiGraphics.pose().popMatrix();
    }

    private boolean faceExists(Identifier face) {
        return faceCache.computeIfAbsent(face, key ->
                this.minecraft != null && this.minecraft.getResourceManager().getResource(key).isPresent());
    }


    /** 卡名宽度超过绘制区域时以原字号左右滚动。 */
    private void drawCardName(GuiGraphicsExtractor guiGraphics, ItemStack stack, int frameX, int frameY) {
        stack = displayStack(stack);
        String name = cardDisplayName(stack);
        int textWidth = this.font.width(name);
        int overflow = textWidth - NAME_BOX_W;
        guiGraphics.enableScissor(frameX + NAME_BOX_X0, frameY + NAME_BOX_Y0,
                frameX + NAME_BOX_X0 + NAME_BOX_W, frameY + NAME_BOX_Y0 + NAME_BOX_H);
        int drawX = overflow > 0
                ? frameX + NAME_BOX_X0 - marqueeOffset(overflow)   // 超宽：左对齐 + 共享相位滚动
                : frameX + NAME_CENTER_X_OFF - textWidth / 2;      // 不超宽：居中（保持原样）
        guiGraphics.text(this.font, name, drawX, frameY + NAME_Y_OFF, COLOR_WHITE, false);
        guiGraphics.disableScissor();
    }

    /** 返回完整卡名。超宽文本由 {@link #drawCardName} 滚动绘制。 */
    private String cardDisplayName(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String shortKey = "item." + id.getNamespace() + "." + id.getPath() + ".short";
        Language language = Language.getInstance();
        if (language.has(shortKey)) {
            String shortName = language.getOrDefault(shortKey);
            if (!shortName.isEmpty()) {
                return shortName;
            }
        }
        return stack.getHoverName().getString();
    }


    private void renderBalance(GuiGraphicsExtractor guiGraphics) {
        blit(guiGraphics, tex("shop_wallet.png"), BALANCE_X, BALANCE_Y, BALANCE_W, BALANCE_H);
        String text = String.valueOf(StarCoinWalletState.balance());
        // 与玩家物品栏余额栏同口径（换算到条坐标）：右对齐锚点 +90、top +9、白字、无阴影（StarCoinWalletButtons#drawBalance）
        // 服务端下发「余额不足 / 背包已满」被拒信号后，数字红白交替闪 3 次（5t 一相，共 30t）
        int color = CardShopClientState.denyBlinkRed() ? COLOR_RED : COLOR_WHITE;
        guiGraphics.text(this.font, text,
                this.leftPos + BALANCE_X + BALANCE_TEXT_RIGHT - this.font.width(text),
                this.topPos + BALANCE_Y + BALANCE_TEXT_DY, color, false);
    }

    /**
     * 当前选中（单击选中的卡框索引；-1 = 无）。**仅供测试探针读取**：真实交互一律走
     * {@link #mouseClicked} → {@link #onCardFramePressed}，本方法不改变任何状态。
     */
    public int selectedCardIndex() {
        return selectedIndex;
    }

    /** 当前是否正在拖拽（-1 = 否）；仅供测试探针读取 */
    public int draggingCardIndex() {
        return dragIndex;
    }

    /** 当前是否处于二级转账面板；仅供测试探针读取 */
    public boolean transferViewVisible() {
        return transferView;
    }

    /** 最近一帧是否绘制主视图。 */
    public boolean mainViewPainted() {
        return this.lastMainViewPainted;
    }

    /** 返回最近一帧主视图底图、槽位和拖拽图标的实际绘制状态。 */
    public String transferIsolationProbe() {
        return "bg=" + (this.lastBgPainted ? 1 : 0)
                + ":slotDraw=" + this.lastSlotDraws
                + ":slotSkip=" + this.lastSlotSkips
                + ":ghost=" + (this.lastGhostAllowed ? 1 : 0);
    }

    /** 返回供界面测试读取的按钮、头像与卡名偏移。 */
    public String transferLayoutProbe() {
        return "backY=" + TP_BACK_Y
                + ":backCenterY=" + (TP_BACK_Y + TP_BACK_H / 2)
                + ":searchCenterY=" + (TP_SEARCH_Y + TP_SEARCH_H / 2)
                + ":phX=" + this.lastPlaceholderX
                + ":phW=" + this.lastPlaceholderW
                + ":emptyX=" + this.lastEmptyX
                + ":emptyW=" + this.lastEmptyW
                + ":rowL=" + TP_ROW_X
                + ":rowR=" + TP_ROW_RIGHT
                + ":nameY=" + NAME_Y_OFF;
    }

    /** 返回折扣角标相对于卡框的偏移。无角标时返回 {@code none}。 */
    public String promotionOffset(int index) {
        if (index < 0 || index >= CardShopMenu.SHELF_SIZE || !this.menu.isDiscounted(index)) {
            return "none";
        }
        return (FACE_X_OFF + FACE_SIZE - PROMO_W) + "," + FACE_Y_OFF;
    }

    /** 当前中按钮是否可用（余额够 + 本轮轮询就绪）；仅供测试探针读取，与渲染同源 */
    public boolean transferReady() {
        return canOpenTransfer();
    }

    /**
     * 当前沙漏帧号（0 = 就绪并保持、4..1 = 倒序冷却）；仅供测试探针读取。
     * 与 {@link #renderMainButtons} 走同一个 {@link #hourglassFrameOf(int)} ⇒ 探针读到的就是画出来的。
     */
    public int hourglassFrame() {
        return hourglassFrameOf(this.menu.transferCooldownSeconds());
    }

    /** 换架过程中依次显示第 4 至 1 帧。就绪时显示第 0 帧。 */
    private static int hourglassFrameOf(int remainSeconds) {
        int frame = 0;
        if (remainSeconds > 0) {
            frame = Math.max(1, Math.min(4, (int) Math.ceil(remainSeconds / 15.0D)));
        }
        return frame;
    }

    /**
     * 指定卡框**最近一帧实际画到屏幕上**的底图种类：soldout / select / cursor / normal；仅供测试探针读取。
     * 与 {@link #renderShelf} 的赋值点同源 ⇒ 截图证据与探针读数必然一致（「画出来的」就是「读到的」）。
     */
    public String shelfTextureKind(int index) {
        if (index < 0 || index >= this.shelfTexKind.length || this.shelfTexKind[index] == null) {
            return SHELF_TEX_NORMAL;
        }
        return this.shelfTexKind[index];
    }

    /**
     * 最近一帧实际画的两个主视图图标贴图名 + 沙漏帧号；仅供测试探针读取。
     * 格式：exchange=xxx.png:transfer=yyy.png:hourglass=N（与 {@link #renderMainButtons} 同源）。
     */
    public String mainIconTextures() {
        return "exchange=" + this.lastExchangeTex
                + ":transfer=" + this.lastTransferTex
                + ":hourglass=" + hourglassFrame();
    }

    /**
     * 左按钮（星光兑换）当前是否可用（可支配星光 ≥ 2 **且**本轮 60 秒周期已到点）；
     * 仅供测试探针读取，与渲染/hit-test 的 {@link #canExchangeNow()} **同源**。
     */
    public boolean exchangeReady() {
        return canExchangeNow();
    }

    /**
     * 最近一帧**真实悬停**命中的控件（1 = 命中 / 0 = 未命中）：{@code ex=..:tp=..:card=..}；仅供测试探针读取。
     * <p>来源是 {@link #renderShelf}/{@link #renderMainButtons} 的赋值点 ⇒ 与「画出来的悬停态贴图」同源；
     * 外部 OS 驱动脚本据此判定「真实光标已停到目标控件上」。
     */
    public String hoverState() {
        return "ex=" + (this.lastHoverExchange ? 1 : 0)
                + ":tp=" + (this.lastHoverTransfer ? 1 : 0)
                + ":card=" + this.lastHoverCard;
    }

    /** 最近一帧收到的鼠标坐标，使用 GUI 坐标系。 */
    public String mouseArgs() {
        return this.lastMouseX + "," + this.lastMouseY;
    }

    /** 返回兑换数量、可支配星光、换架冷却和按钮可用状态。 */
    public String starlightState() {
        if (this.minecraft == null || this.minecraft.player == null) {
            return "get=-1:base=-1:spendable=-1:cd=-1:ready=-1";
        }
        int get = StarLightManager.get(this.minecraft.player);
        return "get=" + get + ":base=0:spendable=" + get
                + ":cd=" + this.menu.transferCooldownSeconds()
                + ":ready=" + (canExchangeNow() ? 1 : 0);
    }

    /** 返回本帧转账面板绘制的翻译键。未绘制时返回 {@code none}。 */
    public String transferTextKeysCsv() {
        return this.transferTextKeys.isEmpty() ? "none" : String.join(",", this.transferTextKeys);
    }

    /** 记录被客户端拒绝的兑换点击次数，供界面测试读取。 */
    public int exchangeRejectClicks() {
        return this.exchangeRejectClicks;
    }

    /** 供测试探针读取所选玩家在完整名单中的位置，未选中时返回 -1。 */
    public int transferSelectedIndex() {
        if (transferSelectedPlayer == null) {
            return -1;
        }
        for (int index = 0; index < transferFilteredFrom.size(); index++) {
            if (transferFilteredFrom.get(index).id().equals(transferSelectedPlayer)) {
                return index;
            }
        }
        return -1;
    }

    /** 返回当前聚焦的控件类型。 */
    public String transferFocusKind() {
        var focused = this.getFocused();
        if (focused == null) {
            return "none";
        }
        if (focused == this.transferSearchBox) {
            return "search";
        }
        return "other:" + focused.getClass().getSimpleName();
    }

    /** 当前选择的转账金额档位。 */
    public int transferAmountValue() {
        return transferAmount;
    }

    /** 返回屏幕绝对坐标和相对 GUI 原点的转账界面矩形，供界面测试检查。 */
    public String transferGeometry() {
        // mod 段 = **屏幕绝对坐标**（含 GUI 原点，供人读/报告）；rel 段 = **GUI 相对坐标**（与探针自算的
        // calc 段逐字符可比）⇒ 两侧独立复算后相等，才算证明「画/点同一套换算」。
        return transferGeometryAt(0, 0) + ":rel=" + transferGeometryAt(-this.leftPos, -this.topPos);
    }

    /** {@link #transferGeometry()} 的实现：把 tpX/tpY 的结果再平移 (ox, oy)。 */
    private String transferGeometryAt(int ox, int oy) {
        StringBuilder sb = new StringBuilder();
        sb.append("scale=").append(TP_SCALE);
        sb.append(":panel=").append(TP_X).append(',').append(TP_Y);
        sb.append(":back=").append(tpX(TP_BACK_X + TP_BACK_W / 2) + ox).append(',')
                .append(tpY(TP_BACK_Y + TP_BACK_H / 2) + oy);
        sb.append(":confirm=").append(tpX(TP_CONFIRM_X + TP_CONFIRM_W / 2) + ox).append(',')
                .append(tpY(TP_CONFIRM_Y + TP_CONFIRM_H / 2) + oy);
        sb.append(":limit0=").append(tpX(TP_LIMIT_X + TP_LIMIT_W / 2) + ox).append(',')
                .append(tpY(TP_LIMIT_Y0 + TP_LIMIT_H / 2) + oy);
        sb.append(":limit3=").append(tpX(TP_LIMIT_X + TP_LIMIT_W / 2) + ox).append(',')
                .append(tpY(TP_LIMIT_Y0 + 3 * TP_LIMIT_PITCH + TP_LIMIT_H / 2) + oy);
        sb.append(":row0=").append(tpX(TP_ROW_X + (TP_ROW_RIGHT - TP_ROW_X) / 2) + ox).append(',')
                .append(tpY(TP_ROW_Y0 + TP_ROW_H / 2) + oy);
        sb.append(":search=").append(tpX(TP_SEARCH_X + TP_SEARCH_FIELD_X + TP_SEARCH_FIELD_W / 2) + ox).append(',')
                .append(tpY(TP_SEARCH_Y + TP_SEARCH_FIELD_Y + TP_SEARCH_FIELD_H / 2) + oy);
        sb.append(":refresh=").append(tpX(TP_SEARCH_REFRESH_X) + ox).append(',')
                .append(tpY(TP_SEARCH_Y + TP_SEARCH_H / 2) + oy);
        // 金额输入框已删 ⇒ amount 段报的是**只读金额显示框**的中心（= 底图矩形中心）
        sb.append(":amount=").append(tpX(TP_AMOUNT_X + TP_AMOUNT_W / 2) + ox).append(',')
                .append(tpY(TP_AMOUNT_Y + TP_AMOUNT_H / 2) + oy);
        sb.append(":slide=").append(tpX(TP_SLIDE_X + TP_SLIDE_W / 2) + ox).append(',')
                .append(tpY(TP_RAIL_Y + TP_SLIDE_H / 2) + oy);
        sb.append(":bg=").append(TP_BG_W * TP_SCALE).append('x').append(TP_BG_H * TP_SCALE);
        return sb.toString();
    }

    /** 余额满足最低额度、且本轮尚未转账时可打开转账视图。 */
    private boolean canOpenTransfer() {
        return StarCoinWalletState.balance() >= CardShopMenu.MIN_TRANSFER
                && !this.menu.isTransferUsedThisSession();
    }

    /** 检查本次兑换所需的星光。 */
    private boolean canExchange() {
        if (this.minecraft == null || this.minecraft.player == null) {
            return true;
        }
        int spendable = StarLightManager.get(this.minecraft.player);
        return spendable >= ResourceConversion.STARLIGHT_PER_COIN;
    }

    /** 自身星光不足时，是否可经确认弹窗一次性兑换已加载自家随从星光。 */
    private boolean canExchangeCompanions() {
        if (canExchange() || this.minecraft == null || this.minecraft.player == null) {
            return false;
        }
        int own = StarLightManager.get(this.minecraft.player);
        return this.menu.companionStarlightCount() > 0
                && (own + this.menu.companionStarlightTotal()) >= ResourceConversion.STARLIGHT_PER_COIN;
    }

    /** 星光足够（自身或兜底随从）且换架周期就绪时允许兑换。 */
    private boolean canExchangeNow() {
        return (canExchange() || canExchangeCompanions()) && this.menu.transferCooldownSeconds() <= 0;
    }

    private boolean isCompanionConfirmOpen() {
        var q = CardShopClientState.companionQuote();
        return !transferView && q != null && q.containerId() == this.menu.containerId && q.quoteId() > 0L;
    }

    private int companionModalX() {
        return Math.max(4, (this.width - CM_W) / 2);
    }

    private int companionModalY() {
        return Math.max(4, (this.height - CM_H) / 2);
    }

    private void cancelCompanionConfirm() {
        companionUnchecked.clear();
        companionScroll = 0;
        companionSelectionQuoteId = 0L;
        CardShopClientState.clearCompanionQuote();
        this.sendButton(CardShopMenu.BUTTON_EXCHANGE_COMPANIONS_CANCEL);
    }

    private void syncCompanionSelection(com.merlinkitsune.astral_dice.network.CardShopCompanionQuotePayload quote) {
        if (quote == null || quote.quoteId() <= 0L) {
            companionUnchecked.clear();
            companionScroll = 0;
            companionSelectionQuoteId = 0L;
            return;
        }
        if (quote.quoteId() != companionSelectionQuoteId) {
            companionSelectionQuoteId = quote.quoteId();
            companionUnchecked.clear();
            companionScroll = 0;
        }
        int maxScroll = Math.max(0, quote.entries().size() - CM_VISIBLE_ROWS);
        companionScroll = Mth.clamp(companionScroll, 0, maxScroll);
    }

    private CompanionPreview computeCompanionPreview(com.merlinkitsune.astral_dice.network.CardShopCompanionQuotePayload quote) {
        var entries = quote.entries();
        int n = entries.size();
        int[] debits = new int[n];
        int[] remainings = new int[n];
        int selectedCompanions = 0;
        long total = 0L;
        for (int i = 0; i < n; i++) {
            var entry = entries.get(i);
            boolean included = entry.owner() || !companionUnchecked.contains(entry.id());
            if (included) {
                total += entry.balance();
                if (!entry.owner()) {
                    selectedCompanions++;
                }
            }
        }
        boolean canConfirm = selectedCompanions > 0 && total >= ResourceConversion.STARLIGHT_PER_COIN
                && total <= Integer.MAX_VALUE;
        int baseCoins = canConfirm ? (int) (total / ResourceConversion.STARLIGHT_PER_COIN) : 0;
        int bonusCoins = (canConfirm && quote.bonusCoins() > 0)
                ? Math.max(1, (int) (baseCoins * 0.50F))
                : 0;
        int toDebit = baseCoins * ResourceConversion.STARLIGHT_PER_COIN;
        for (int i = 0; i < n; i++) {
            var entry = entries.get(i);
            boolean included = entry.owner() || !companionUnchecked.contains(entry.id());
            if (included && canConfirm) {
                int debit = Math.min(toDebit, entry.balance());
                debits[i] = debit;
                remainings[i] = Math.max(0, entry.balance() - debit);
                toDebit -= debit;
            } else {
                debits[i] = 0;
                remainings[i] = entry.balance();
            }
        }
        return new CompanionPreview(selectedCompanions, baseCoins, bonusCoins, canConfirm, debits, remainings);
    }

    public boolean companionConfirmVisible() {
        return isCompanionConfirmOpen();
    }

    public String companionExchangeProbe() {
        int own = this.minecraft != null && this.minecraft.player != null
                ? StarLightManager.get(this.minecraft.player) : -1;
        var q = CardShopClientState.companionQuote();
        return "own=" + own
                + ":compTotal=" + this.menu.companionStarlightTotal()
                + ":compCount=" + this.menu.companionStarlightCount()
                + ":canOwn=" + (canExchange() ? 1 : 0)
                + ":canComp=" + (canExchangeCompanions() ? 1 : 0)
                + ":cd=" + this.menu.transferCooldownSeconds()
                + ":modal=" + (isCompanionConfirmOpen() ? 1 : 0)
                + ":quoteId=" + (q == null ? 0L : q.quoteId());
    }

    public String companionModalGeometry() {
        int mx = companionModalX();
        int my = companionModalY();
        int totalBtnW = CM_BTN_W * 2 + CM_BTN_GAP;
        int cancelX = mx + (CM_W - totalBtnW) / 2;
        int confirmX = cancelX + CM_BTN_W + CM_BTN_GAP;
        int btnY = my + CM_H - 28;
        var q = CardShopClientState.companionQuote();
        syncCompanionSelection(q);
        int maxScroll = q == null ? 0 : Math.max(0, q.entries().size() - CM_VISIBLE_ROWS);
        CompanionPreview preview = q == null
                ? new CompanionPreview(0, 0, 0, false, new int[0], new int[0])
                : computeCompanionPreview(q);
        StringBuilder sb = new StringBuilder();
        sb.append("x=").append(mx).append(":y=").append(my).append(":w=").append(CM_W).append(":h=").append(CM_H);
        sb.append(":cancel=").append(cancelX + CM_BTN_W / 2).append(',').append(btnY + CM_BTN_H / 2);
        sb.append(":confirm=").append(confirmX + CM_BTN_W / 2).append(',').append(btnY + CM_BTN_H / 2);
        sb.append(":scroll=").append(companionScroll).append(":maxScroll=").append(maxScroll);
        sb.append(":canConfirm=").append(preview.canConfirm() ? 1 : 0);
        sb.append(":checkedCount=").append(preview.selectedCompanions());
        sb.append(":previewBase=").append(preview.baseCoins());
        sb.append(":previewBonus=").append(preview.bonusCoins());
        int cbCenterX = mx + 15 + CM_CB_SIZE / 2;
        for (int v = 0; v < CM_VISIBLE_ROWS; v++) {
            int rowY = my + CM_ROW_Y0 + v * CM_ROW_H;
            sb.append(":row").append(v).append('=').append(cbCenterX).append(',').append(rowY + 1 + CM_CB_SIZE / 2);
        }
        return sb.toString();
    }

    private void renderCompanionConfirmModal(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        var quote = CardShopClientState.companionQuote();
        if (quote == null) {
            return;
        }
        syncCompanionSelection(quote);
        CompanionPreview preview = computeCompanionPreview(quote);
        int mx = companionModalX();
        int my = companionModalY();
        int cx = mx + CM_W / 2;
        int totalBtnW = CM_BTN_W * 2 + CM_BTN_GAP;
        int cancelX = mx + (CM_W - totalBtnW) / 2;
        int confirmX = cancelX + CM_BTN_W + CM_BTN_GAP;
        int btnY = my + CM_H - 28;

        guiGraphics.fill(0, 0, this.width, this.height, 0xAA0C0A18);
        guiGraphics.fill(mx, my, mx + CM_W, my + CM_H, 0xFF9789BF);
        guiGraphics.fill(mx + 1, my + 1, mx + CM_W - 1, my + CM_H - 1, 0xF2211E39);
        guiGraphics.fill(mx + 10, my + CM_LIST_TOP, mx + CM_W - 10, my + CM_LIST_BOTTOM, 0xFF15142A);

        String titleText = this.font.plainSubstrByWidth(
                Component.translatable("gui.astral_dice.card_shop.companion_exchange_title").getString(),
                CM_W - 16);
        guiGraphics.centeredText(this.font, titleText, cx, my + 10, 0xFFFFDA87);

        int totalCoins = preview.baseCoins() + preview.bonusCoins();
        Component summaryComp = preview.bonusCoins() > 0
                ? Component.translatable("gui.astral_dice.card_shop.companion_exchange_summary_bonus",
                        totalCoins, preview.bonusCoins())
                : Component.translatable("gui.astral_dice.card_shop.companion_exchange_summary",
                        preview.baseCoins());
        String summaryText = this.font.plainSubstrByWidth(summaryComp.getString(), CM_W - 16);
        guiGraphics.centeredText(this.font, summaryText, cx, my + 25,
                preview.canConfirm() ? 0xFFEEE8FF : 0xFFB8B3CE);

        var entries = quote.entries();
        boolean hasScroll = entries.size() > CM_VISIBLE_ROWS;
        int listRight = mx + CM_W - (hasScroll ? 19 : 14);
        int visible = Math.min(CM_VISIBLE_ROWS, Math.max(0, entries.size() - companionScroll));
        for (int v = 0; v < visible; v++) {
            int idx = companionScroll + v;
            var entry = entries.get(idx);
            int rowY = my + CM_ROW_Y0 + v * CM_ROW_H;
            boolean checked = entry.owner() || !companionUnchecked.contains(entry.id());
            boolean rowHover = !entry.owner() && isHoveringAbs(mouseX, mouseY, mx + 12, rowY - 2, listRight - (mx + 12), CM_ROW_H);
            if (rowHover) {
                guiGraphics.fill(mx + 12, rowY - 2, listRight, rowY + CM_ROW_H - 3, 0x22FFFFFF);
            }
            int nameX;
            int nameColor;
            int rightColor;
            String right;
            if (entry.owner()) {
                nameX = mx + 15;
                nameColor = 0xFFFFE29A;
                rightColor = 0xFFD8D4EA;
                right = Component.translatable("gui.astral_dice.card_shop.companion_exchange_row",
                        preview.debits()[idx], preview.remainings()[idx]).getString();
            } else {
                int cbX = mx + 15;
                int cbY = rowY + 1;
                int cbBorder = checked
                        ? (rowHover ? 0xFFFFEA9E : 0xFFE6C873)
                        : (rowHover ? 0xFFA59DC7 : 0xFF7A739C);
                int cbFill = checked ? 0xFF3E3563 : 0xFF1A1830;
                guiGraphics.fill(cbX, cbY, cbX + CM_CB_SIZE, cbY + CM_CB_SIZE, cbBorder);
                guiGraphics.fill(cbX + 1, cbY + 1, cbX + CM_CB_SIZE - 1, cbY + CM_CB_SIZE - 1, cbFill);
                if (checked) {
                    guiGraphics.fill(cbX + 2, cbY + 4, cbX + 3, cbY + 6, 0xFFFFE58F);
                    guiGraphics.fill(cbX + 3, cbY + 5, cbX + 4, cbY + 7, 0xFFFFE58F);
                    guiGraphics.fill(cbX + 4, cbY + 4, cbX + 5, cbY + 6, 0xFFFFE58F);
                    guiGraphics.fill(cbX + 5, cbY + 3, cbX + 6, cbY + 5, 0xFFFFE58F);
                    guiGraphics.fill(cbX + 6, cbY + 2, cbX + 7, cbY + 4, 0xFFFFE58F);
                }
                nameX = mx + 28;
                nameColor = checked ? COLOR_WHITE : 0xFF8884A0;
                rightColor = checked ? 0xFFD8D4EA : 0xFF8884A0;
                right = checked
                        ? Component.translatable("gui.astral_dice.card_shop.companion_exchange_row",
                                preview.debits()[idx], preview.remainings()[idx]).getString()
                        : Component.translatable("gui.astral_dice.card_shop.companion_exchange_skipped",
                                entry.balance()).getString();
            }
            int rightW = this.font.width(right);
            int maxNameW = Math.max(20, (listRight - 2 - nameX) - rightW);
            String left = this.font.plainSubstrByWidth(entry.name(), maxNameW);
            guiGraphics.text(this.font, left, nameX, rowY, nameColor, false);
            guiGraphics.text(this.font, right, listRight - 2 - rightW, rowY, rightColor, false);
        }
        if (hasScroll) {
            int trackX = mx + CM_W - 15;
            int trackTop = my + 44;
            int trackBottom = my + 108;
            int trackH = trackBottom - trackTop;
            guiGraphics.fill(trackX, trackTop, trackX + 3, trackBottom, 0xFF282542);
            int maxScroll = Math.max(1, entries.size() - CM_VISIBLE_ROWS);
            int thumbH = Math.max(14, trackH * CM_VISIBLE_ROWS / entries.size());
            int thumbY = trackTop + (trackH - thumbH) * companionScroll / maxScroll;
            guiGraphics.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, 0xFF9789BF);
        }

        boolean cancelHover = isHoveringAbs(mouseX, mouseY, cancelX, btnY, CM_BTN_W, CM_BTN_H);
        guiGraphics.fill(cancelX, btnY, cancelX + CM_BTN_W, btnY + CM_BTN_H,
                cancelHover ? 0xFFE1DAFA : 0xFF655E8F);
        guiGraphics.fill(cancelX + 1, btnY + 1, cancelX + CM_BTN_W - 1, btnY + CM_BTN_H - 1,
                cancelHover ? 0xFF453F6A : 0xFF302B4B);
        guiGraphics.centeredText(this.font,
                Component.translatable("gui.astral_dice.card_shop.companion_exchange_cancel"),
                cancelX + CM_BTN_W / 2, btnY + 5, COLOR_WHITE);

        boolean canConfirm = preview.canConfirm();
        boolean confirmHover = canConfirm && isHoveringAbs(mouseX, mouseY, confirmX, btnY, CM_BTN_W, CM_BTN_H);
        guiGraphics.fill(confirmX, btnY, confirmX + CM_BTN_W, btnY + CM_BTN_H,
                !canConfirm ? 0xFF54506B : (confirmHover ? 0xFFFFE29A : 0xFFD4A74A));
        guiGraphics.fill(confirmX + 1, btnY + 1, confirmX + CM_BTN_W - 1, btnY + CM_BTN_H - 1,
                !canConfirm ? 0xFF28253A : (confirmHover ? 0xFF7B5A2C : 0xFF5A4224));
        guiGraphics.centeredText(this.font,
                Component.translatable("gui.astral_dice.card_shop.companion_exchange_confirm"),
                confirmX + CM_BTN_W / 2, btnY + 5, canConfirm ? 0xFFFFF3C4 : 0xFF8A86A0);
    }

    private void renderMainButtons(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        boolean modalOpen = isCompanionConfirmOpen();
        boolean exchangeHover = !modalOpen && isHovering(mouseX, mouseY, EXCHANGE_X, EXCHANGE_Y, BUTTON_SIZE, BUTTON_SIZE);
        boolean transferHover = !modalOpen && isHovering(mouseX, mouseY, TRANSFER_X, TRANSFER_Y, BUTTON_SIZE, BUTTON_SIZE);
        this.lastHoverExchange = exchangeHover; // 记录本帧真实悬停（供外部真光标驱动脚本回读）
        this.lastHoverTransfer = transferHover;
        // 左按钮兑换星光，中按钮打开转账视图。
        boolean parunan = this.minecraft != null && this.minecraft.player != null
                && ParunanSignItem.isEquipped(this.minecraft.player);
        boolean exchangePressed = exchangeHover && exchangePressTicks > 0;
        boolean exchangeReady = canExchangeNow();
        String exchangeTex;
        if (!exchangeReady) {
            // **不可用态换图**（不再用灰调），按下态与 hit-test 同源。
            //   任务O §1.4 起「不可用」有两种原因，且都与服务端拒绝口径同源：
            //     ① 可支配星光 < ResourceConversion.STARLIGHT_PER_COIN(2)（换了也等于没换）；
            //     ② 本轮 60 秒周期进行中（CardShopMenu#tryExchange 已加同一份冷却闸门）。
            //   ⇒ 「画不可用」与「点了不发包」严格一致。
            exchangeTex = exchangePressed
                    ? "starlight_exchange_unavailable_push.png"
                    : "starlight_exchange_unavailable.png";
        } else {
            exchangeTex = exchangePressed
                    ? (parunan ? "starlight_exchange_push_2.png" : "starlight_exchange_push.png")
                    : "starlight_exchange.png";
        }
        this.lastExchangeTex = exchangeTex;
        blit(guiGraphics, tex(exchangeTex), EXCHANGE_X, EXCHANGE_Y, BUTTON_SIZE, BUTTON_SIZE);
        // 中（48,109）= 进入二级转账界面：可用 / 不可用 × 按下（任务N′ §2.3：不可用态换图，不再灰调）
        boolean ready = canOpenTransfer();
        boolean pressed = transferHover && transferPressTicks > 0;
        String transferTex = ready
                ? (pressed ? "shop_transfer_button_push.png" : "shop_transfer_button.png")
                : (pressed ? "shop_transfer_button_unavailable_push.png" : "shop_transfer_button_unavailable.png");
        this.lastTransferTex = transferTex;
        blit(guiGraphics, tex(transferTex), TRANSFER_X, TRANSFER_Y, BUTTON_SIZE, BUTTON_SIZE);

        int remain = this.menu.transferCooldownSeconds();
        int frame = hourglassFrameOf(remain);
        blit(guiGraphics, tex("transfer_cooling_" + frame + ".png"),
                HOURGLASS_X, HOURGLASS_Y, HOURGLASS_W, HOURGLASS_H);
        // 沙漏贴图显示换架进度。
    }

    // ────────────────── 二级转账面板（v4 定稿；控件手工 render/转发） ──────────────────

    /**
     * 转账面板整体绘制。**绘制顺序 = 控件必须手工 render 的原因**：
     * {@link AbstractContainerScreen#render} 的顺序是「底图 → renderables（原版控件都在这）→ renderLabels →
     * 本类 render 的其余部分」，而本面板在主面板之后才画 ⇒ 控件若进 renderables 会被面板底图盖住。
     */
    private void renderTransferPanel(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        // 名单可能刚被服务端重发（打开视图 / 点放大镜 / 转账落定）⇒ 先按最新名单重建过滤结果
        refreshTransferFilterIfNeeded();
        this.transferTextKeys.clear();
        // 绘制使用面板局部坐标。裁剪矩形要用屏幕坐标，因为 enableScissor 不受变换影响。
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float) (this.leftPos + TP_X), (float) (this.topPos + TP_Y));
        guiGraphics.pose().scale((float) TP_SCALE, (float) TP_SCALE);
        blitAbs(guiGraphics, tex("shop_transfer_bg.png"), 0, 0, TP_BG_W, TP_BG_H);
        // 搜索框 = 素材底图（右侧放大镜是刷新热区）+ 原版 EditBox 本体（无边框，只画文本与光标；
        //   控件本身在 popPose 之后统一单独绘制，见本方法末尾）
        blitAbs(guiGraphics, tex("shop_transfer_search.png"), TP_SEARCH_X, TP_SEARCH_Y, TP_SEARCH_W, TP_SEARCH_H);
        // 「搜索玩家名」占位必须与**输入框左对齐**——
        //   上一轮的「按可见搜索框中轴居中」被用户明确否定（「我从来没让你把文本和文本框居中，所以你还是改回去吧」）⇒ 恢复左对齐。
        //   锚点 = 输入文本自身的起点 TP_SEARCH_X + TP_SEARCH_FIELD_X = 4 + 3 = 7：
        //   EditBox 就建在这个点上（buildTransferWidgets 里 tpX(TP_SEARCH_X + TP_SEARCH_FIELD_X)），
        //   且 setBordered(false) ⇒ 文本原点即控件原点，占位与玩家输入的字符左端严格重合，输入后文字不跳动。
        //   原版 EditBox 自身的 hint 不会被画（本类从不调用 setHint，EditBox#renderWidget:459 只在 hint != null 时才画），
        //   所以这里自绘的是屏幕上唯一的一份占位文本。
        //   纵坐标保持 TP_SEARCH_Y + TP_SEARCH_FIELD_Y = 6 不动。
        //   用 drawString（5 参带阴影重载）绘制，与 EditBox 画文本的方式一致。
        if (this.transferSearchBox != null && this.transferSearchBox.getValue().isEmpty()) {
            Component hint = Component.translatable("gui.astral_dice.card_shop.transfer_search_hint");
            this.lastPlaceholderX = TP_SEARCH_X + TP_SEARCH_FIELD_X;
            this.lastPlaceholderW = this.font.width(hint);
            guiGraphics.text(this.font, hint, this.lastPlaceholderX,
                    TP_SEARCH_Y + TP_SEARCH_FIELD_Y, COLOR_WHITE);
        } else {
            this.lastPlaceholderX = -1;
            this.lastPlaceholderW = 0;
        }
        // 返回按钮仅切换界面。箭头由贴图提供。
        boolean backHover = tpHover(mouseX, mouseY, TP_BACK_X, TP_BACK_Y, TP_BACK_W, TP_BACK_H);
        blitAbs(guiGraphics, tex("shop_transfer_button_back.png"), TP_BACK_X, TP_BACK_Y, TP_BACK_W, TP_BACK_H);
        if (backHover) {
            guiGraphics.fill(TP_BACK_X, TP_BACK_Y, TP_BACK_X + TP_BACK_W, TP_BACK_Y + TP_BACK_H, 0x33FFFFFF);
        }
        // 名单：空 ⇒ 列表区**居中**提示（整份名单为空 与 搜索无匹配 用不同键）
        if (transferFiltered.isEmpty()) {
            boolean noMatch = !transferFilteredFrom.isEmpty();
            Component empty = Component.translatable(noMatch
                    ? "gui.astral_dice.card_shop.transfer_no_match"
                    : "gui.astral_dice.card_shop.transfer_empty");
            this.transferTextKeys.add(noMatch
                    ? "gui.astral_dice.card_shop.transfer_no_match"
                    : "gui.astral_dice.card_shop.transfer_empty");
            // 改锚到**列表行区中轴**（行区 = [TP_ROW_X, TP_ROW_RIGHT] ⇒ (2+93)/2 = 47）。
            //   原来锚在 TP_BG_W/2 = 53（= 底图中轴），可底图右半 34px 全是按钮列 ⇒ 视觉上明显偏右，
            //   也正是用户报的「不居中」。锚 47 后该文案恰好占满行区（宽 90 ⇒ 2..92）。
            this.lastEmptyX = (TP_ROW_X + TP_ROW_RIGHT) / 2;
            this.lastEmptyW = this.font.width(empty);
            guiGraphics.centeredText(this.font, empty, this.lastEmptyX,
                    TP_ROW_Y0 + (TP_ROWS * TP_ROW_H) / 2 - 4, COLOR_GRAY);
        }
        for (int row = 0; row < TP_ROWS; row++) {
            int filteredRow = transferScroll + row;
            if (filteredRow >= transferFiltered.size()) {
                break;
            }
            renderTransferRow(guiGraphics, row, transferFiltered.get(filteredRow), mouseX, mouseY);
        }
        // 滚动条（AbstractSliderButton 子类）与搜索框的渲染统一挪到本方法末尾（popPose 之后），
        //   原因见末尾注释：它们在屏幕坐标系里画，不能吃面板的缩放 pose（TP_SCALE）。
        // 确认转账：不可用（未选目标 / 金额 > 余额 / 冷却中）⇒ 压暗 + 灰字，点击只给 actionbar 说明
        boolean confirmable = canConfirmTransfer();
        boolean confirmHover = tpHover(mouseX, mouseY, TP_CONFIRM_X, TP_CONFIRM_Y, TP_CONFIRM_W, TP_CONFIRM_H);
        // 按下态素材 shop_transfer_export_push.png（增补 §3）：命中 + 刚点过 ⇒ 画按下图
        String confirmTex = confirmHover && transferConfirmPressTicks > 0
                ? "shop_transfer_export_push.png"
                : "shop_transfer_export.png";
        blitAbs(guiGraphics, tex(confirmTex), TP_CONFIRM_X, TP_CONFIRM_Y, TP_CONFIRM_W, TP_CONFIRM_H);
        if (!confirmable) {
            guiGraphics.fill(TP_CONFIRM_X, TP_CONFIRM_Y, TP_CONFIRM_X + TP_CONFIRM_W,
                    TP_CONFIRM_Y + TP_CONFIRM_H, 0x99000000);
        }
        // 按钮贴图包含图案，按键提示通过悬停文本显示。
        blitAbs(guiGraphics, tex("shop_transfer_limit.png"), TP_AMOUNT_X, TP_AMOUNT_Y, TP_AMOUNT_W, TP_AMOUNT_H);
        guiGraphics.centeredText(this.font, String.valueOf(this.transferAmount),
                TP_AMOUNT_X + TP_AMOUNT_W / 2, TP_AMOUNT_Y + 3, COLOR_WHITE);
        // 四档 5/10/15/20：点击直接**决定**金额（当前档位金色；这 4 个按钮是唯一的金额来源）
        for (int i = 0; i < LIMITS.length; i++) {
            int y = TP_LIMIT_Y0 + i * TP_LIMIT_PITCH;
            boolean hover = tpHover(mouseX, mouseY, TP_LIMIT_X, y, TP_LIMIT_W, TP_LIMIT_H);
            // 按下态素材 shop_transfer_button_limit_{i+1}_1.png（增补 §3；_1 后缀 = 按下，**不是**禁用态）
            boolean pressed = hover && transferLimitPressTicks > 0 && transferLimitPressIndex == i;
            blitAbs(guiGraphics, tex("shop_transfer_button_limit_" + (i + 1) + (pressed ? "_1" : "") + ".png"),
                    TP_LIMIT_X, y, TP_LIMIT_W, TP_LIMIT_H);
            // 档位数字也不再自绘 —— 四张素材 shop_transfer_button_limit_{1..4}.png **每张自带**
            //   数字 5/10/15/20（_1 后缀 = 同数字的按下态）⇒ 自绘数字是重复 HUD。当前档位仍可从右列
            //   金额显示框（只读白字，见上）读到。
        }
        guiGraphics.pose().popMatrix();
        // 两个原版控件在**屏幕坐标系**里绘制（各自绕自身原点按 TP_SCALE 缩放：控件矩形已在
        //   buildTransferWidgets 里按 tpX/tpY/tpS 换算成屏幕坐标，其内部文本/光标/贴图再缩放一次才对得上）。
        //   原先它们夹在面板绘制序列中间，现统一放到末尾 —— 两者都在各自的底图内，且与确认键(x≥109)、
        //   四档(x≥109)、列表(x≤93) 不重叠 ⇒ 层次与修前一致。
        //   金额 EditBox 已删除 ⇒ 这里只剩搜索框与滚动条两个控件。
        renderWidgetScaled(guiGraphics, transferSearchBox, mouseX, mouseY);
        if (transferScrollBar != null) {
            // 滚动条自身内部已带 TP_SCALE 缩放（见 TransferScrollBar#renderWidget）⇒ 这里不再套
            //   renderWidgetScaled，否则会放大 4 倍
            transferScrollBar.extractRenderState(guiGraphics, mouseX, mouseY, 0.0F);
        }
    }

    /**
     * 名单单行（设计文档「行内布局」）：
     * 皮肤头像 16x16 @ (+6,+1)（脸 (8,8,8,8) + 帽子层 (40,8,8,8) 合成 — 即原版
     * {@link PlayerFaceExtractor#draw}）· 玩家名白色 @ (+24,+0)（宽 52px：**禁止缩小字号**，超宽时左右滚动
     * marquee，见 {@link #marqueeOffset(int)}）· 星币标 7x7 @ (+24,+9)（{@code star_coin_small.png} 的
     * (3,3) 子区，与余额文本顶边对齐）· 余额金色 @ (+33,+9)（千分位）。
     * 悬停行画半透明灰底 (2,+0)-(78,+18)；选中行画 {@code shop_transfer_select.png}(13x12) @ (+78,+1)
     * ——箭头指向**玩家名那一行**（增补二 §1）。
     */
    private void renderTransferRow(GuiGraphicsExtractor guiGraphics, int row,
            CardShopTransferListPayload.Entry entry, int mouseX, int mouseY) {
        // 行坐标相对于面板原点。
        int rowY = TP_ROW_Y0 + row * TP_ROW_H;
        boolean selected = entry.id().equals(transferSelectedPlayer);
        if (!selected && tpHover(mouseX, mouseY, TP_ROW_X, rowY, TP_ROW_RIGHT - TP_ROW_X, TP_ROW_H)) {
            guiGraphics.fill(TP_ROW_X, rowY, TP_ROW_RIGHT, rowY + TP_ROW_H, COLOR_ROW_HOVER);
        }
        PlayerFaceExtractor.extractRenderState(guiGraphics, transferSkin(entry.id()),
                TP_FACE_X, rowY + TP_FACE_Y_OFF, TP_FACE_SIZE);
        // 玩家名：**不缩字号、不截断**，超 42px ⇒ 按共享相位左右滚动（marquee，增补 §1）；用 scissor
        // 裁到名称列（面板内 x 24..66）⇒ 文字不会溢出到箭头/金额列，命中区与点击不受影响
        Component name = Component.literal(entry.name());
        int nameWidth = this.font.width(name);
        int nameOffset = marqueeOffset(Math.max(0, nameWidth - TP_NAME_MAX_W));
        // ⚠️ enableScissor **不吃 pose**（走原始屏幕坐标）⇒ 这里必须用 tpX()/tpY() 换回屏幕坐标
        guiGraphics.enableScissor(tpX(TP_NAME_X), tpY(rowY),
                tpX(TP_NAME_X + TP_NAME_MAX_W), tpY(rowY + TP_ROW_H));
        guiGraphics.text(this.font, name, TP_NAME_X - nameOffset,
                rowY, entry.teammate() ? COLOR_YELLOW : COLOR_WHITE, false);
        guiGraphics.disableScissor();
        blitSubAbs(guiGraphics, tex("star_coin_small.png"), TP_COIN_X, rowY + TP_COIN_Y_OFF,
                TP_COIN_U, TP_COIN_U, TP_COIN_SIZE, TP_COIN_SIZE, TP_COIN_SRC);
        guiGraphics.text(this.font, String.format(Locale.ROOT, "%,d", entry.balance()),
                TP_BALANCE_X, rowY + TP_BALANCE_Y_OFF, COLOR_GOLD, false);
        if (selected) {
            // 选中指示 = shop_transfer_select.png **原生 13x12** @ (66, rowY+1)：指向玩家名那一行
            // （增补二 §1；已删除的 shop_transfer_select_small.png 与旧 16x14 回落逻辑一并作废）
            blitAbs(guiGraphics, tex("shop_transfer_select.png"), TP_SELECT_X, rowY + TP_SELECT_Y_OFF,
                    TP_SELECT_W, TP_SELECT_H);
        }
    }

    /**
     * 行头像用的皮肤：优先**真实皮肤**（{@code Minecraft#getConnection()#getPlayerInfo(uuid)#getSkin()}），
     * 离线 / 查无此人（PlayerInfo 为 null，例如刚进服的玩家）⇒ 原版 {@link DefaultPlayerSkin#get(UUID)}。
     */
    private PlayerSkin transferSkin(UUID id) {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            PlayerInfo info = this.minecraft.getConnection().getPlayerInfo(id);
            if (info != null) {
                return info.getSkin();
            }
        }
        return DefaultPlayerSkin.get(id);
    }

    // ────────────────────────────── 提示 ──────────────────────────────

    private void renderShopTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (!transferView) {
            for (int i = 0; i < CardShopMenu.SHELF_SIZE; i++) {
                ItemStack stack = this.menu.getSlot(i).getItem();
                int x = this.leftPos + FRAME_X0 + FRAME_PITCH * i;
                int y = this.topPos + FRAME_Y;
                if (!isHoveringAbs(mouseX, mouseY, x, y, FRAME_W, FRAME_H)) {
                    continue;
                }
                if (this.menu.isSold(i)) {
                    return;
                }
                if (!stack.isEmpty()) {
                    // 原有物品信息全保留，另补「折扣 / 售价 / 拖拽购买」三行
                    // （完整卡名 = 物品名，不受名称框截断影响）
                    stack = displayStack(stack);
                    List<Component> lines = new ArrayList<>(this.getTooltipFromContainerItem(stack));
                    boolean discounted = this.menu.isDiscounted(i);
                    if (discounted) {
                        lines.add(Component.translatable("gui.astral_dice.card_shop.discount")
                                .withStyle(ChatFormatting.GOLD));
                    }
                    lines.add(Component.translatable("gui.astral_dice.card_shop.price", this.menu.priceOf(i))
                            .withStyle(discounted ? ChatFormatting.GREEN : ChatFormatting.GOLD));
                    guiGraphics.setTooltipForNextFrame(this.font, lines, java.util.Optional.empty(), mouseX, mouseY);
                }
                return;
            }
            if (isHovering(mouseX, mouseY, EXCHANGE_X, EXCHANGE_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                if (canExchangeCompanions()) {
                    List<Component> lines = List.of(
                            Component.translatable("gui.astral_dice.card_shop.exchange_companion_hint",
                                    this.menu.companionStarlightCount(), this.menu.companionStarlightTotal()),
                            Component.translatable("gui.astral_dice.card_shop.exchange_companion_hint_sub")
                                    .withStyle(ChatFormatting.GRAY)
                    );
                    guiGraphics.setTooltipForNextFrame(this.font, lines, java.util.Optional.empty(), mouseX, mouseY);
                } else {
                    guiGraphics.setTooltipForNextFrame(this.font,
                            Component.translatable("gui.astral_dice.card_shop.exchange_hint"), mouseX, mouseY);
                }
            } else if (isHovering(mouseX, mouseY, TRANSFER_X, TRANSFER_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                guiGraphics.setTooltipForNextFrame(this.font,
                        Component.translatable("gui.astral_dice.card_shop.transfer_hint"), mouseX, mouseY);
            }
            return;
        }
        // 面板内命中判定一律走 tpHover（= 面板局部设计坐标 ⇒ 屏幕矩形），
        //   与 mouseClicked/mouseScrolled 同源，绝不出现「画在这、点在那」。
        // 任务P §2.4 + BRIEF-P §0.2-1：金额框已是**只读显示**、不再是可交互控件 ⇒ 删掉它的
        //   「输入金额」提示（连同三语里已无引用的 transfer_amount_field_hint 键一并清理），
        //   只保留「按钮类」tooltip（下方搜索/返回/确认三个照旧）。
        if (tpHover(mouseX, mouseY, TP_SEARCH_X, TP_SEARCH_Y, TP_SEARCH_W, TP_SEARCH_H)) {
            // 搜索框素材右侧自带的放大镜 = 刷新名单热区；左侧才是搜索输入区
            boolean refreshZone = (mouseX - tpX(0)) >= (double) (TP_SEARCH_REFRESH_X * TP_SCALE);
            guiGraphics.setTooltipForNextFrame(this.font, Component.translatable(refreshZone
                    ? "gui.astral_dice.card_shop.transfer_refresh"
                    : "gui.astral_dice.card_shop.transfer_search_hint"), mouseX, mouseY);
        } else if (tpHover(mouseX, mouseY, TP_BACK_X, TP_BACK_Y, TP_BACK_W, TP_BACK_H)) {
            guiGraphics.setTooltipForNextFrame(this.font,
                    Component.translatable("gui.astral_dice.card_shop.transfer_back"), mouseX, mouseY);
        } else if (tpHover(mouseX, mouseY, TP_CONFIRM_X, TP_CONFIRM_Y, TP_CONFIRM_W, TP_CONFIRM_H)) {
            guiGraphics.setTooltipForNextFrame(this.font,
                    Component.translatable("gui.astral_dice.card_shop.transfer_confirm_hint"), mouseX, mouseY);
        }
    }

    // ────────────────────────────── 输入 ──────────────────────────────

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
    double mouseX = event.x();
    double mouseY = event.y();
    int button = event.buttonInfo().button();
        final int mx = (int) mouseX;
        final int my = (int) mouseY;
        if (isCompanionConfirmOpen()) {
            if (button == 0) {
                var quote = CardShopClientState.companionQuote();
                if (quote != null && quote.quoteId() > 0L) {
                    syncCompanionSelection(quote);
                    CompanionPreview preview = computeCompanionPreview(quote);
                    int modalX = companionModalX();
                    int modalY = companionModalY();
                    int totalBtnW = CM_BTN_W * 2 + CM_BTN_GAP;
                    int cancelX = modalX + (CM_W - totalBtnW) / 2;
                    int confirmX = cancelX + CM_BTN_W + CM_BTN_GAP;
                    int btnY = modalY + CM_H - 28;
                    if (isHoveringAbs(mx, my, cancelX, btnY, CM_BTN_W, CM_BTN_H)) {
                        cancelCompanionConfirm();
                    } else if (isHoveringAbs(mx, my, confirmX, btnY, CM_BTN_W, CM_BTN_H)) {
                        if (preview.canConfirm()) {
                            List<UUID> selectedIds = new ArrayList<>();
                            for (var entry : quote.entries()) {
                                if (!entry.owner() && !companionUnchecked.contains(entry.id())) {
                                    selectedIds.add(entry.id());
                                }
                            }
                            long quoteId = quote.quoteId();
                            companionUnchecked.clear();
                            companionScroll = 0;
                            companionSelectionQuoteId = 0L;
                            CardShopClientState.clearCompanionQuote();
                            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                                    new com.merlinkitsune.astral_dice.network.CardShopCompanionConfirmPayload(
                                            this.menu.containerId, quoteId, selectedIds));
                        }
                    } else {
                        var entries = quote.entries();
                        boolean hasScroll = entries.size() > CM_VISIBLE_ROWS;
                        int listRight = modalX + CM_W - (hasScroll ? 19 : 14);
                        int visible = Math.min(CM_VISIBLE_ROWS, Math.max(0, entries.size() - companionScroll));
                        for (int v = 0; v < visible; v++) {
                            int idx = companionScroll + v;
                            var entry = entries.get(idx);
                            if (entry.owner()) {
                                continue;
                            }
                            int rowY = modalY + CM_ROW_Y0 + v * CM_ROW_H;
                            if (isHoveringAbs(mx, my, modalX + 12, rowY - 2, listRight - (modalX + 12), CM_ROW_H)) {
                                if (!companionUnchecked.remove(entry.id())) {
                                    companionUnchecked.add(entry.id());
                                }
                                break;
                            }
                        }
                    }
                }
            }
            return true;
        }
        if (button != 0) {
            return super.mouseClicked(event, doubleClick);
        }
        leftDragHeld = true;      // 左键真实按下（真人鼠标与真实屏幕事件派发都走这里）
        if (transferView) {
            // ⚠️ 本类覆写了 mouseClicked/Dragged/Released/Scrolled ⇒ 默认的子控件派发**不会**发生，
            // 两个 EditBox 与滚动条都得在这里手工转发（keyPressed/charTyped 例外，见 keyPressed）。
            if (tpHover(mx, my, TP_BACK_X, TP_BACK_Y, TP_BACK_W, TP_BACK_H)) {
                closeTransferView();
                return true;
            }
            if (tpHover(mx, my, TP_SEARCH_X, TP_SEARCH_Y, TP_SEARCH_W, TP_SEARCH_H)) {
                if (mx >= tpX(TP_SEARCH_REFRESH_X)) {
                    this.sendButton(CardShopMenu.BUTTON_REFRESH_TRANSFER);
                } else if (transferSearchBox != null) {
                    this.setFocused(transferSearchBox);
                    transferSearchBox.mouseClicked(event, doubleClick);
                }
                return true;
            }
            if (transferScrollBar != null && transferScrollBar.mouseClicked(event, doubleClick)) {
                // 滚动条不抢输入焦点（否则 EditBox 的光标会消失）
                this.setFocused(null);
                return true;
            }
            if (tpHover(mx, my, TP_CONFIRM_X, TP_CONFIRM_Y, TP_CONFIRM_W, TP_CONFIRM_H)) {
                transferConfirmPressTicks = 6;
                confirmTransfer();
                return true;
            }
            for (int i = 0; i < LIMITS.length; i++) {
                if (tpHover(mx, my, TP_LIMIT_X, TP_LIMIT_Y0 + i * TP_LIMIT_PITCH,
                        TP_LIMIT_W, TP_LIMIT_H)) {
                    setTransferAmount(LIMITS[i]);
                    transferLimitPressIndex = i;
                    transferLimitPressTicks = 6;
                    return true;
                }
            }
            // 点击使用当前显示的名单，新名单在下一次绘制时应用。
            for (int row = 0; row < TP_ROWS; row++) {
                int filteredRow = transferScroll + row;
                if (filteredRow >= transferFiltered.size()) {
                    break;
                }
                if (tpHover(mx, my, TP_ROW_X, TP_ROW_Y0 + row * TP_ROW_H,
                        TP_ROW_RIGHT - TP_ROW_X, TP_ROW_H)) {
                    transferSelectedPlayer = transferFiltered.get(filteredRow).id();
                    return true;
                }
            }
            // 点空白：收起输入焦点（金额框文本在此落定），不改选中项
            blurTransferWidgets();
            return true;
        }
        // 卡框点击优先处理。
        int cardIndex = cardFrameIndexAt(mx, my);
        if (cardIndex >= 0) {
            onCardFramePressed(cardIndex, mouseX, mouseY);
            return true;
        }
        if (isHovering(mx, my, EXCHANGE_X, EXCHANGE_Y, BUTTON_SIZE, BUTTON_SIZE)) {
            exchangePressTicks = 6;
            if (!canExchangeNow()) {
                this.exchangeRejectClicks++;
                // **画不可用 = 点了不发包**（与中按钮同一口径）。
                //   这里**不再**弹任何说明文本（showExchangeDisabledHint 已删除），
                //   只保留「按下反馈 + 不发包」——按钮自身的不可用贴图已足够说明。
                //   冷却中同样走这一条（两种不可用原因共用同一处理，且都不发包）。
                return true;
            }
            if (canExchange()) {
                this.sendButton(CardShopMenu.BUTTON_EXCHANGE);
            } else {
                this.sendButton(CardShopMenu.BUTTON_EXCHANGE_COMPANIONS_PREVIEW);
            }
            return true;
        }
        if (isHovering(mx, my, TRANSFER_X, TRANSFER_Y, BUTTON_SIZE, BUTTON_SIZE)) {
            if (!canOpenTransfer()) {
                // 不可用：不进入转账视图，只给按压反馈 + actionbar 说明原因
                transferPressTicks = 6;
                showTransferDisabledHint();
                return true;
            }
            openTransferView();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    /**
     * 单击选中卡牌，同一卡框在双击窗口内再次按下时请求快速购买。
     * 拖拽在鼠标位移超过阈值之后开始。
     */
    private void onCardFramePressed(int frame, double mouseX, double mouseY) {
        if (this.menu.isSold(frame) || this.menu.getSlot(frame).getItem().isEmpty()) {
            return;
        }
        dragGateWarned = false;
        long now = Util.getMillis();
        if (frame == lastClickIndex && now - lastClickMillis <= DOUBLE_CLICK_MS) {
            // 双击：快速移入（复位双击相位，避免三连击被当成第二组双击）
            lastClickIndex = -1;
            lastClickMillis = 0L;
            pressedIndex = -1;
            selectedIndex = frame;
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                    new CardShopBuyPayload(frame, CardShopMenu.QUICK_MOVE_SLOT));
            return;
        }
        lastClickIndex = frame;
        lastClickMillis = now;
        selectedIndex = frame;
        pressedIndex = frame;
        pressX = mouseX;
        pressY = mouseY;
    }

    /**
     * 拖拽升格门槛（UI-DESIGN 4.2.1 原口径不变）：该槽有货、未售出、且余额 &gt;= 售价；
     * 余额不足 ⇒ 拒绝起拖 + actionbar 提示（同一次按下只提示一次，避免逐帧刷屏）。
     */
    private void elevateToDrag(double mouseX, double mouseY) {
        int index = pressedIndex;
        if (index < 0 || this.menu.isSold(index) || this.menu.getSlot(index).getItem().isEmpty()) {
            return;
        }
        int price = this.menu.priceOf(index);
        if (StarCoinWalletState.balance() < price) {
            if (!dragGateWarned) {
                dragGateWarned = true;
                ActionBars.localDeny("msg.astral_dice.card_shop_no_coin", price);
            }
            return;
        }
        dragIndex = index;
        pressedIndex = -1;
        dragCenterX = mouseX;
        dragCenterY = mouseY;
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
    if (isCompanionConfirmOpen()) {
        return true;
    }
    double mouseX = event.x();
    double mouseY = event.y();
    int button = event.buttonInfo().button();
        if (transferView && transferScrollBar != null && transferScrollBar.isHandleDragging()) {
            return transferScrollBar.mouseDragged(event, dragX, dragY);
        }
        // 单击 → 拖拽的升格判定：位移超过阈值才起拖，否则保持「单击选中」语义
        if (button == 0 && !transferView && dragIndex < 0 && pressedIndex >= 0) {
            double dx = mouseX - pressX;
            double dy = mouseY - pressY;
            if (dx * dx + dy * dy >= DRAG_THRESHOLD * DRAG_THRESHOLD) {
                elevateToDrag(mouseX, mouseY);
            }
        }
        if (dragIndex >= 0 && button == 0) {
            dragCenterX = mouseX;
            dragCenterY = mouseY;
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
    double mouseX = event.x();
    double mouseY = event.y();
    int button = event.buttonInfo().button();
        if (isCompanionConfirmOpen()) {
            if (button == 0) {
                pressedIndex = -1;
                dragIndex = -1;
                dragGateWarned = false;
                leftDragHeld = false;
            }
            return true;
        }
        if (transferView && transferScrollBar != null && transferScrollBar.isHandleDragging()) {
            return transferScrollBar.mouseReleased(event);
        }
        if (button == 0) {
            // 松开即结束本次「单击/双击/拖拽」手势（§3）：清按下态与一次性提示标记
            pressedIndex = -1;
            dragGateWarned = false;
            leftDragHeld = false;   // 左键真实抬起（与 mouseClicked 的置位成对）
        }
        if (button == 0 && dragIndex >= 0) {
            int index = dragIndex;
            dragIndex = -1;
            if (!transferView) {
                int invIndex = inventoryCellIndexAt((int) mouseX, (int) mouseY);
                if (invIndex >= 0) {
                    if (canAcceptDrop(index, invIndex)) {
                        // 合法落点（空 / 同类卡 / 背包有可并入的同类栈）：只发购买意图，扣款与发货由服务端 handleBuy 决定
                        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                                new CardShopBuyPayload(index, invIndex));
                    } else {
                        ActionBars.localDeny("msg.astral_dice.card_shop_slot_occupied");
                    }
                }
                // 落点不在玩家物品栏格内 ⇒ 什么都不发，卡牌原地移回（服务端全程无感知）
            }
            return true;
        }
        return super.mouseReleased(event);
    }

    /** 检查目标格是否能接收购买转换后的卡牌。实际入包仍由服务端判断。 */
    private boolean canAcceptDrop(int shelfIndex, int invIndex) {
        // 按购买转换后的物品检查能否合并，与服务端使用相同的转换逻辑。
        ItemStack incoming = LinglingSignManager.resolvePlacedItem(
                this.menu.getSlot(shelfIndex).getItem(),
                this.minecraft == null ? null : this.minecraft.player);
        if (incoming.isEmpty()) {
            // 货架格已空（客户端视图滞后）⇒ 交给服务端幂等拒绝，这里不拦
            return true;
        }
        ItemStack target = this.menu.getSlot(CardShopMenu.SHELF_SIZE
                + CardShopMenu.playerSlotOffset(invIndex)).getItem();
        if (target.isEmpty() || sameCard(target, incoming)) {
            return true;
        }
        return hasMergeableStack(incoming);
    }

    /** 玩家物品栏里是否存在可并入 {@code incoming} 的同类未满栈（服务端「先并栈」落位的前置条件） */
    private boolean hasMergeableStack(ItemStack incoming) {
        for (int inv = 0; inv < 36; inv++) {
            ItemStack candidate = this.menu.getSlot(CardShopMenu.SHELF_SIZE
                    + CardShopMenu.playerSlotOffset(inv)).getItem();
            if (!candidate.isEmpty() && sameCard(candidate, incoming)
                    && candidate.getCount() < candidate.getItem().getMaxStackSize(candidate)) {
                return true;
            }
        }
        return false;
    }

    /** 同类判定（1.21.1：同一物品 + 同一组件；卡牌按 CARD_USES 等组件区分栈） */
    private static boolean sameCard(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && ItemStack.isSameItemSameComponents(a, b);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isCompanionConfirmOpen()) {
            var quote = CardShopClientState.companionQuote();
            if (quote != null && quote.entries().size() > CM_VISIBLE_ROWS) {
                syncCompanionSelection(quote);
                int maxScroll = Math.max(0, quote.entries().size() - CM_VISIBLE_ROWS);
                companionScroll = Mth.clamp(companionScroll + (verticalAmount > 0 ? -1 : 1), 0, maxScroll);
            }
            return true;
        }
        final int mx = (int) mouseX;
        final int my = (int) mouseY;
        if (transferView) {
            // 金额框上滚轮 ⇒ 金额 ±1（夹在 5..20）；其余位置 ⇒ 列表逐行滚动（与原版滑条滚轮一致）
            if (tpHover(mx, my, TP_AMOUNT_X, TP_AMOUNT_Y, TP_AMOUNT_W, TP_AMOUNT_H)) {
                setTransferAmount(transferAmount + (verticalAmount > 0 ? 1 : -1));
                return true;
            }
            scrollTransferBy(verticalAmount > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    /** 确认选中的收款人及金额，交由服务端结算。 */
    private void confirmTransfer() {
        if (transferSelectedPlayer == null) {
            ActionBars.localDeny("gui.astral_dice.card_shop.transfer_select_hint");
            return;
        }
        if (!canConfirmTransfer()) {
            if (!this.menu.isTransferUsedThisSession() && transferAmount > StarCoinWalletState.balance()) {
                ActionBars.localDeny("msg.astral_dice.card_shop_no_coin", transferAmount);
            } else {
                showTransferDisabledHint();
            }
            return;
        }
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                new CardShopTransferPayload(this.menu.containerId, transferSelectedPlayer, transferAmount));
    }

    private void sendButton(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    /** 按余额和本轮转账额度显示禁止转账的原因。 */
    private void showTransferDisabledHint() {
        if (this.menu.isTransferUsedThisSession()) {
            ActionBars.localDeny("msg.astral_dice.card_shop_transfer_used");
        } else {
            ActionBars.localDeny("msg.astral_dice.card_shop_no_coin", CardShopMenu.MIN_TRANSFER);
        }
    }

    // ────────────────────────────── 坐标工具 ──────────────────────────────

    private boolean isHovering(int mouseX, int mouseY, int x, int y, int w, int h) {
        return isHoveringAbs(mouseX, mouseY, this.leftPos + x, this.topPos + y, w, h);
    }

    private boolean isHoveringAbs(int mouseX, int mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    // 转账面板的局部与屏幕坐标换算。

    /** 面板局部设计坐标 x ⇒ 屏幕 x */
    private int tpX(int designX) {
        return this.leftPos + TP_X + designX * TP_SCALE;
    }

    /** 面板局部设计坐标 y ⇒ 屏幕 y */
    private int tpY(int designY) {
        return this.topPos + TP_Y + designY * TP_SCALE;
    }

    /** 设计尺寸 ⇒ 屏幕尺寸 */
    private int tpS(int designSize) {
        return designSize * TP_SCALE;
    }

    /** 面板内命中判定：鼠标（屏幕坐标）+ 设计坐标矩形 ⇒ 是否命中 */
    private boolean tpHover(double mouseX, double mouseY, int designX, int designY, int designW, int designH) {
        return isHoveringAbs((int) mouseX, (int) mouseY, tpX(designX), tpY(designY), tpS(designW), tpS(designH));
    }

    /**
     * 画一个**原版控件**（EditBox）：它自己的矩形已按 TP_SCALE 换算成屏幕坐标，但内部文字/光标/背景仍按 1× 画 ⇒
     * 这里绕控件左上角再按 TP_SCALE 缩放一次，文字与光标才和同比例的底图对齐（当前 TP_SCALE=1 ⇒ 恒等）。
     */
    private void renderWidgetScaled(GuiGraphicsExtractor guiGraphics, AbstractWidget widget, int mouseX, int mouseY) {
        if (widget == null || !widget.visible) {
            return;
        }
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate((float) widget.getX(), (float) widget.getY());
        guiGraphics.pose().scale((float) TP_SCALE, (float) TP_SCALE);
        guiGraphics.pose().translate((float) (-widget.getX()), (float) (-widget.getY()));
        widget.extractRenderState(guiGraphics, mouseX, mouseY, 0.0F);
        guiGraphics.pose().popMatrix();
    }

    /** 命中的卡框索引（-1 = 没命中）；判定区 = 整个卡框 44x61（UI-DESIGN U4 建议口径） */
    private int cardFrameIndexAt(int mouseX, int mouseY) {
        for (int i = 0; i < CardShopMenu.SHELF_SIZE; i++) {
            if (isHovering(mouseX, mouseY, FRAME_X0 + FRAME_PITCH * i, FRAME_Y, FRAME_W, FRAME_H)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 命中的玩家物品栏格 ⇒ 物品栏索引（0..8 快捷栏、9..35 主物品栏）；没命中返回 -1。
     * 格内矩形口径 = 槽位坐标的 16x16 内格（x = INVENTORY_X+18j；主物品栏 y = INVENTORY_Y+18r、
     * 快捷栏 y = INVENTORY_HOTBAR_Y），与 CardShopMenu 的槽位坐标严格同源。
     */
    private int inventoryCellIndexAt(int mouseX, int mouseY) {
        int guiX = mouseX - this.leftPos;
        int guiY = mouseY - this.topPos;
        for (int row = 0; row < 4; row++) {
            int cellY = row == 3
                    ? CardShopMenu.INVENTORY_HOTBAR_Y
                    : CardShopMenu.INVENTORY_Y + row * GRID_PITCH;
            if (guiY < cellY || guiY > cellY + CELL_SIZE - 1) {
                continue;
            }
            for (int col = 0; col < 9; col++) {
                int cellX = CardShopMenu.INVENTORY_X + col * GRID_PITCH;
                if (guiX >= cellX && guiX <= cellX + CELL_SIZE - 1) {
                    return row == 3 ? col : 9 + row * 9 + col;
                }
            }
        }
        return -1;
    }

    // ───────────────── 二级转账面板：控件构建 / 过滤 / 状态机 ─────────────────

    /**
     * 建三个**原版控件**（坐标依赖 leftPos/topPos ⇒ 只在 {@link #init()} 里调一次）：
     * 搜索框（{@link EditBox}）· 金额框（{@link EditBox}）· 滚动条（{@link TransferScrollBar}）。
     * 它们都**不进 renderables**（会被本面板底图盖住），改由 {@link #renderTransferPanel} 手工 render。
     */
    private void buildTransferWidgets() {
        // 三个原版控件的**屏幕坐标**一律由 tpX/tpY/tpS 换算（面板局部设计坐标 × TP_SCALE + 面板原点），
        //   尺寸同样 ×TP_SCALE；渲染时各自再绕自身原点放大一次（renderWidgetScaled / TransferScrollBar 内部）。
        //   鼠标事件依旧传原始屏幕坐标 ⇒ 原版命中判定天然与绘制对齐。
        // 搜索框无边框，搜索词变化时重新筛选候选名单。
        this.transferSearchBox = new EditBox(this.font, tpX(TP_SEARCH_X + TP_SEARCH_FIELD_X),
                tpY(TP_SEARCH_Y + TP_SEARCH_FIELD_Y),
                tpS(TP_SEARCH_FIELD_W), tpS(TP_SEARCH_FIELD_H),
                Component.translatable("gui.astral_dice.card_shop.transfer_search_hint"));
        this.transferSearchBox.setBordered(false);
        this.transferSearchBox.setMaxLength(16);
        // 搜索提示由面板统一绘制。
        this.transferScrollBar = new TransferScrollBar(this, tpX(TP_SLIDE_X), tpY(TP_RAIL_Y));
        setTransferAmount(this.transferAmount);
        this.transferSearchBox.setValue("");
        refreshTransferFilter();
        updateTransferWidgets();
    }

    /** 打开二级视图：只在本地切状态 + 请求服务端下发候选名单，不发转账包 */
    private void openTransferView() {
        if (isCompanionConfirmOpen()) {
            cancelCompanionConfirm();
        }
        this.transferView = true;
        this.transferSelectedPlayer = null;
        this.transferScroll = 0;
        this.nameMarqueeTick = 0;
        this.setFocused(null);
        if (this.transferSearchBox != null) {
            this.transferSearchBox.setValue("");
            this.transferSearchBox.setFocused(false);
        }
        setTransferAmount(LIMITS[0]);
        refreshTransferFilter();
        updateTransferWidgets();
        this.sendButton(CardShopMenu.BUTTON_TRANSFER);
    }

    /** 返回商店主界面：只切视图（面板内不留任何服务端副作用） */
    private void closeTransferView() {
        this.transferView = false;
        // 回主视图：marquee 相位归零 ⇒ 卡名从「停顿」相位起步（与进入二级视图同口径）
        this.nameMarqueeTick = 0;
        blurTransferWidgets();
        updateTransferWidgets();
    }

    /** 控件的 visible/active 随 transferView 走；滚动条额外要求「确实有可滚动的行」 */
    private void updateTransferWidgets() {
        if (this.transferSearchBox == null || this.transferScrollBar == null) {
            return;
        }
        // 1.21.1 的 AbstractWidget 把 active/visible 暴露为 public 字段（没有 setter）⇒ 直接赋值
        this.transferSearchBox.visible = this.transferView;
        this.transferSearchBox.active = this.transferView;
        this.transferScrollBar.visible = this.transferView;
        this.transferScrollBar.active = this.transferView && transferMaxScroll() > 0;
        if (!this.transferView) {
            this.transferSearchBox.setFocused(false);
            this.transferScrollBar.setFocused(false);
        }
        syncTransferScrollBar();
    }

    /** 绘制前同步最新名单和搜索词。 */
    private void refreshTransferFilterIfNeeded() {
        String query = this.transferSearchBox == null ? "" : this.transferSearchBox.getValue();
        if (CardShopClientState.transferCandidates() != this.transferFilteredFrom
                || !query.equals(this.transferFilteredQuery)) {
            refreshTransferFilter();
        }
    }

    /** 搜索或刷新后，让仍在结果里的选中玩家留在可见行内。 */
    private void refreshTransferFilter() {
        List<CardShopTransferListPayload.Entry> candidates = CardShopClientState.transferCandidates();
        this.transferFilteredQuery = this.transferSearchBox == null ? "" : this.transferSearchBox.getValue();
        String query = this.transferFilteredQuery.trim().toLowerCase(Locale.ROOT);
        this.transferFiltered.clear();
        int selectedRow = -1;
        for (CardShopTransferListPayload.Entry candidate : candidates) {
            if (query.isEmpty() || candidate.name().toLowerCase(Locale.ROOT).contains(query)) {
                if (candidate.id().equals(this.transferSelectedPlayer)) {
                    selectedRow = this.transferFiltered.size();
                }
                this.transferFiltered.add(candidate);
            }
        }
        this.transferFilteredFrom = candidates;
        if (selectedRow >= 0) {
            this.transferScroll = Mth.clamp(this.transferScroll, selectedRow - TP_ROWS + 1, selectedRow);
        } else if (this.transferSelectedPlayer != null) {
            this.transferSelectedPlayer = null;
            this.transferScroll = 0;
        }
        setTransferScroll(this.transferScroll);
        updateTransferWidgets();
    }

    /**
     * 名称 marquee 的横向滚动偏移（**卡名与转账面板玩家名共用**）：可绘制宽 W，超宽部分
     * overflow = 文本宽 - W（卡名 W = {@link #NAME_BOX_W}，玩家名 W = {@link #TP_NAME_MAX_W}）。
     * 轨迹 = 停 {@link #TP_NAME_HOLD_TICKS} tick → 每 {@link #TP_NAME_STEP_TICKS} tick 移 1px 到尾
     * → 再停同样 tick → 反向移回 → 循环；相位取 {@link #nameMarqueeTick}（**同一界面内所有滚动共享**，
     * 各自按自身 overflow 映射，故同时起步、不会各自错乱）。
     */
    private int marqueeOffset(int overflow) {
        if (overflow <= 0) {
            return 0;
        }
        int travel = overflow * TP_NAME_STEP_TICKS;
        int cycle = 2 * (TP_NAME_HOLD_TICKS + travel);
        int t = this.nameMarqueeTick % cycle;
        if (t < TP_NAME_HOLD_TICKS) {
            return 0;
        }
        t -= TP_NAME_HOLD_TICKS;
        if (t < travel) {
            return t / TP_NAME_STEP_TICKS;
        }
        t -= travel;
        if (t < TP_NAME_HOLD_TICKS) {
            return overflow;
        }
        t -= TP_NAME_HOLD_TICKS;
        return overflow - t / TP_NAME_STEP_TICKS;
    }

    private int transferMaxScroll() {
        return Math.max(0, this.transferFiltered.size() - TP_ROWS);
    }

    private void setTransferScroll(int row) {
        this.transferScroll = Math.max(0, Math.min(transferMaxScroll(), row));
        syncTransferScrollBar();
    }

    private void scrollTransferBy(int delta) {
        setTransferScroll(this.transferScroll + delta);
    }

    private void syncTransferScrollBar() {
        if (this.transferScrollBar != null) {
            this.transferScrollBar.syncFromScreen(this.transferScroll, transferMaxScroll());
        }
    }

    /** 更新只读金额显示使用的档位，实际汇款前仍由服务端核验。 */
    private void setTransferAmount(int amount) {
        this.transferAmount = Math.max(CardShopMenu.MIN_TRANSFER, Math.min(CardShopMenu.MAX_TRANSFER, amount));
    }

    /** 清除转账面板搜索框的焦点。 */
    private void blurTransferWidgets() {
        if (this.transferSearchBox != null) {
            this.transferSearchBox.setFocused(false);
        }
        this.setFocused(null);
    }

    /** 确认可用条件：已选中合法目标 且 金额 5..20 且 ≤ 持有余额 且 冷却结束（设计文档 ⑥） */
    private boolean canConfirmTransfer() {
        if (transferSelectedPlayer == null) {
            return false;
        }
        if (this.menu.isTransferUsedThisSession()) {
            return false;
        }
        return this.transferAmount >= CardShopMenu.MIN_TRANSFER
                && this.transferAmount <= CardShopMenu.MAX_TRANSFER
                && this.transferAmount <= StarCoinWalletState.balance();
    }

    /** 键盘输入交给父类处理。 */
    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
    int keyCode = event.key();
    int scanCode = event.scancode();
    int modifiers = event.modifiers();
        if (isCompanionConfirmOpen()) {
            if (keyCode == 256) {
                cancelCompanionConfirm();
            }
            return true;
        }
        boolean textFocused = this.transferView
                && (this.transferSearchBox != null && this.transferSearchBox.isFocused());
        // 输入框聚焦时按键**只交给 EditBox**、不再冒泡：AbstractContainerScreen.keyPressed 会在 super 返回 false
        // 之后把同一个按键当容器热键处理 —— 于是输入 "e" 会直接关掉商店、输入 1..9 会给鼠标下的槽位换快捷栏、
        // 输入 Q 会丢物品。ESC(256) 与 Tab(258) 例外，保持原版「关屏 / 焦点导航」。charTyped 本类不覆写，
        // 走 ContainerEventHandler 默认派发给焦点控件，所以字符照常输入。
        if (textFocused && keyCode != 256 && keyCode != 258) {
            if (this.getFocused() != null) {
                this.getFocused().keyPressed(event);
            }
            return true;
        }
        return super.keyPressed(event);
    }

    private void blit(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int w, int h) {
        blitAbs(guiGraphics, texture, this.leftPos + x, this.topPos + y, w, h);
    }

    /** 贴图子区绘制（u/v/w/h + 源图边长 src；坐标为面板内相对坐标） */
    private void blitSub(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y,
            int u, int v, int w, int h, int src) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + x, this.topPos + y, (float) u, (float) v, w, h, src, src);
    }

    private static void blitAbs(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y, int w, int h) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, w, h, w, h);
    }

    /** 贴图子区绘制的**绝对坐标**版本（不加 leftPos/topPos）：供已 pushPose 的面板局部坐标系使用 */
    private static void blitSubAbs(GuiGraphicsExtractor guiGraphics, Identifier texture, int x, int y,
            int u, int v, int w, int h, int src) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, w, h, src, src);
    }
    /**
     * 转账列表沿用原版滑块逻辑。点击范围比滑轨贴图宽。
     * 通过 {@link #syncFromScreen} 将滚动值同步给滑块。拖动和释放事件由宿主界面转发。
     */
    private static final class TransferScrollBar extends AbstractSliderButton {

        /** 宿主界面：applyValue / 点轨道翻页都要回调它 */
        private final CardShopScreen screen;
        /** 可滚动的行数（= 过滤后名单条数 − TP_ROWS；0 ⇒ 不可滚动） */
        private int maxRow;
        /** 是否正拖着手柄（宿主据此转发拖动/释放事件） */
        private boolean handleDragging;

        private TransferScrollBar(CardShopScreen screen, int x, int y) {
            // x/y 已是**屏幕坐标**（宿主用 tpX/tpY 算好），控件矩形尺寸同样 × TP_SCALE
            super(x, y, TP_SLIDE_W * TP_SCALE, TP_RAIL_H * TP_SCALE, Component.empty(), 0.0D);
            this.screen = screen;
        }

        /** 由宿主同步显示状态：直接写 value（绕开原版 setValue）⇒ 不会回调 applyValue，避免回环 */
        private void syncFromScreen(int row, int maxRow) {
            this.maxRow = maxRow;
            this.value = maxRow <= 0 ? 0.0D : Math.max(0.0D, Math.min(1.0D, row / (double) maxRow));
            this.active = maxRow > 0;
            this.visible = screen.transferView;
        }

        private boolean isHandleDragging() {
            return this.handleDragging;
        }

        @Override
        protected void updateMessage() {
            // 列表滚动条不显示数值
        }

        @Override
        protected void applyValue() {
            if (this.maxRow > 0) {
                this.screen.setTransferScroll((int) Math.round(this.value * this.maxRow));
            }
        }

        // AbstractSliderButton 在 1.21.1 把 renderWidget 提升为 public ⇒ 覆写也必须 public
        @Override
        public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (!this.visible) {
                return;
            }
            // 绕控件左上角缩放 TP_SCALE 倍，内部一律用**面板局部设计坐标**绘制
            //   （TP_* 常量保持设计值）⇒ 宿主**不要**再对本控件套 renderWidgetScaled（会变 4 倍）。
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate((float) this.getX(), (float) this.getY());
            guiGraphics.pose().scale((float) TP_SCALE, (float) TP_SCALE);
            blitAbs(guiGraphics, tex("shop_transfer_slide_rail.png"),
                    (TP_SLIDE_W - TP_RAIL_W) / 2, 0, TP_RAIL_W, TP_RAIL_H);
            int travel = TP_RAIL_H - TP_SLIDE_H;
            blitAbs(guiGraphics, tex("shop_transfer_slide_button.png"), 0,
                    (int) Math.round(travel * this.value), TP_SLIDE_W, TP_SLIDE_H);
            guiGraphics.pose().popMatrix();
        }

        /** 按在手柄上 ⇒ 进入拖拽；按在轨道上 ⇒ 与 MC 默认滑条同款「按页翻」（一次一屏 = TP_ROWS 行） */
        @Override
        public void onClick(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
            double mouseX = event.x();
            double mouseY = event.y();
            // 手柄命中一律按**屏幕像素**算（控件矩形已按 TP_SCALE 换算，不能再用设计值）
            final int handleH = TP_SLIDE_H * TP_SCALE;
            int handleY = this.getY() + (int) Math.round((this.getHeight() - handleH) * this.value);
            if (mouseY >= handleY && mouseY < handleY + handleH) {
                this.handleDragging = true;
                return;
            }
            this.screen.scrollTransferBy(mouseY < handleY ? -TP_ROWS : TP_ROWS);
        }

        @Override
        protected void onDrag(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
            double mouseX = event.x();
            double mouseY = event.y();
            if (!this.handleDragging) {
                return;
            }
            final double handleH = TP_SLIDE_H * (double) TP_SCALE;
            double ratio = (mouseY - (this.getY() + handleH / 2.0D)) / (this.getHeight() - handleH);
            this.value = Math.max(0.0D, Math.min(1.0D, ratio));
            applyValue();
            updateMessage();
        }

        @Override
        public void onRelease(net.minecraft.client.input.MouseButtonEvent event) {
            this.handleDragging = false;
        }
    }
}

