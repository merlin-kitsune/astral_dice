package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.item.chip.TransferRewards;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.item.sign.Outsourcing;

import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.MoneyBombEffect;
import com.merlinkitsune.astral_dice.economy.StarCoinBalanceSync;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.MemberRecommendationChipItem;
import com.merlinkitsune.astral_dice.item.sign.ParunanSignItem;
import com.merlinkitsune.astral_dice.network.CardShopDenyPayload;
import com.merlinkitsune.astral_dice.network.CardShopTransferListPayload;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.astral_dice.screen.ModMenuTypes;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.economy.StarEngineEconomy;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 服务端负责货架、购买、星光兑换与转账。主界面和转账界面共享此菜单。
 * 货架、已售状态和进店奖励标记保存在玩家数据中，重新打开界面不会重新抽牌。
 * 买牌、兑换或转账成功会启动同一个货架周期。转账成功会用掉该周期的转账额度。
 * 经商立牌和大酬宾可追加缺口卡位，已有货架和换架时刻保持原状。
 */
public class CardShopMenu extends AbstractContainerMenu {

    public static final int SHELF_SIZE = CardShopCatalog.MAX_SLOTS;

    private static final int HIDDEN_X = -10000;
    private static final int HIDDEN_Y = -10000;

    /** 物品栏首个槽位的界面坐标，需与卡牌商店底图的格子对齐。 */
    public static final int INVENTORY_X = 117;
    public static final int INVENTORY_Y = 102;
    /** 快捷栏（物品格第 4 行）y：实测第 3 行与快捷栏之间有 5px 间隙（138+16 → 160），故单独给常量 */
    public static final int INVENTORY_HOTBAR_Y = 160;
    /** 货架格内卡面的绘制坐标（屏幕层用，菜单层只作常量声明；bg 绝对 (10+46i, 31) 的 i=0 即 (10,31)） */
    public static final int SHELF_ITEM_X = 10;
    public static final int SHELF_ITEM_Y = 31;

    public static final int BUTTON_TRANSFER = 16;             // 打开二级转账视图
    public static final int BUTTON_EXCHANGE = 17;             // 星光兑换星币（原经商立牌主动技能）
    public static final int BUTTON_REFRESH_TRANSFER = 18;     // 刷新候选玩家名单
    public static final int BUTTON_EXCHANGE_COMPANIONS_PREVIEW = 19; // 请求随从星光兑换确认报价
    public static final int BUTTON_EXCHANGE_COMPANIONS_CANCEL = 20;  // 取消随从星光兑换确认报价

    public static final int MIN_TRANSFER = 5;
    public static final int MAX_TRANSFER = 20;
    /** 本轮 60 秒轮询的长度（秒）：到 0 时 转账解锁 + 重新抽架 */
    public static final int TRANSFER_COOLDOWN_SECONDS = 60;

    /** 双击「快速移入物品栏」哨兵：{@code CardShopBuyPayload#targetSlot} 取它 ⇒ 服务端先并同类未满栈、再自动挑第一个空物品栏格 */
    public static final int QUICK_MOVE_SLOT = -1;
    /** {@code CardShopDenyPayload#reason}：余额不足（买牌 / 转账被拒 ⇒ 客户端数字红白闪 3 次） */
    public static final int DENY_NO_COIN = 0;
    /** {@code CardShopDenyPayload#reason}：物品栏已满（双击快速移入失败） */
    public static final int DENY_INVENTORY_FULL = 1;

    private static final Logger LOGGER = LoggerFactory.getLogger(CardShopMenu.class);
    /** 经商立牌进店奖励。主动技能开店每次领取，方块开店每批货架只能领取一次。 */
    private static final int PARUNAN_ENTER_COIN = 1;
    /** 经商立牌的星光兑换奖励比例。奖励至少为 1 枚星币。 */
    private static final float PARUNAN_EXCHANGE_BONUS_RATE = 0.50F;

    /** 服务端对应菜单持有者。余额、换架倒计时和本轮转账标记由服务端同步。 */

    private final Player player;
    /** 经商主动技能打开的菜单。进店奖励同时记为该批货架已领取。 */
    private final boolean[] transferred = new boolean[SHELF_SIZE];
    private final boolean viaActiveSkill;
    private final Inventory playerInventory;
    private final SimpleContainer shelfContainer = new SimpleContainer(SHELF_SIZE);
    private final int[] prices = new int[SHELF_SIZE];
    private final boolean[] discounted = new boolean[SHELF_SIZE];
    private final boolean[] sold = new boolean[SHELF_SIZE];
    private int shelfSize = 0;
    /** 客户端读到的本轮剩余秒数（服务端在 {@link #computeTransferCooldownSeconds()} 现算；0 = 就绪） */
    private int transferCooldownSeconds = 0;
    /** 客户端读到的「商店大酬宾」窗口状态（决定标题带是否播 8t 流光；服务端 DataSlot[7] 同步） */
    private boolean promotionActive = false;
    /** 货架周期是否运行。转账额度使用独立的标记。 */
    private boolean cycleRunning = false;

    /** 本轮转账额度是否用完。换架时清零。 */
    private boolean transferUsedThisCycle = false;
    private int companionStarlightTotal = 0;
    private int companionStarlightCount = 0;
    private static final java.util.concurrent.atomic.AtomicLong COMPANION_QUOTE_SEQ =
            new java.util.concurrent.atomic.AtomicLong();
    private record PendingCompanionQuote(long quoteId, int ownerBalance,
                                         List<UUID> companionIds,
                                         java.util.Map<UUID, Integer> companionBalances,
                                         long cycle) {
    }
    private PendingCompanionQuote pendingCompanionQuote = null;

    /** 2 参构造 = {@link ModMenuTypes#CARD_SHOP} 的工厂入口（客户端实例的 viaActiveSkill 无意义：initShelf 只在服务端执行） */
    public CardShopMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, false);
    }

    /**
     * @param viaActiveSkill true = 由经商立牌主动技能「网络购物」打开（任务T §3）
     */
    public CardShopMenu(int containerId, Inventory playerInventory, boolean viaActiveSkill) {
        super(ModMenuTypes.CARD_SHOP.get(), containerId);
        this.player = playerInventory.player;
        this.playerInventory = playerInventory;
        this.viaActiveSkill = viaActiveSkill;

        // 货架格（隐藏坐标；贴图与卡面位置由屏幕层负责绘制）
        for (int i = 0; i < SHELF_SIZE; i++) {
            addSlot(new ShelfSlot(shelfContainer, i, HIDDEN_X, HIDDEN_Y));
        }
        // 玩家物品格 9x4：r = 0..2 主物品栏（槽 9..35）、r = 3 快捷栏（槽 0..8）
        // 添加顺序 = 主物品栏 3 行 → 快捷栏 1 行；物品栏索引 ↔ 菜单槽序号的换算见 {@link #playerSlotOffset(int)}
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 9; col++) {
                int x = INVENTORY_X + col * 18;
                int y = row == 3 ? INVENTORY_HOTBAR_Y : INVENTORY_Y + row * 18;
                int index = row == 3 ? col : 9 + row * 9 + col;
                addSlot(new Slot(playerInventory, index, x, y));
            }
        }
        // 同步：货架显示码 6 个 + 冷却秒数 1 个
        for (int i = 0; i < SHELF_SIZE; i++) {
            final int index = i;
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return encodeShelf(index);
                }

                @Override
                public void set(int value) {
                    sold[index] = (value & 1) != 0;
                    discounted[index] = (value & 2) != 0;
                    prices[index] = (value >> 8) & 0xFF;
                }
            });
        }
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return computeTransferCooldownSeconds();
            }

            @Override
            public void set(int value) {
                transferCooldownSeconds = value;
            }
        });
        // 同步大酬宾是否激活，供客户端绘制商店标题效果。
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return computePromotionActive();
            }

            @Override
            public void set(int value) {
                promotionActive = value != 0;
            }
        });
        // 同步换架周期。沙漏和星光兑换使用此状态。
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return computeCycleRunning() ? 1 : 0;
            }

            @Override
            public void set(int value) {
                cycleRunning = value != 0;
            }
        });
        // 第 10 个 DataSlot：本轮是否已经转账过（= 转账锁；0 = 还没转过（可转）、1 = 已转（本轮剩余时间锁定））
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return computeTransferUsed() ? 1 : 0;
            }

            @Override
            public void set(int value) {
                transferUsedThisCycle = value != 0;
            }
        });
        // 第 11/12 个 DataSlot：当前已加载自家随从星光合计与人数（short 同步，由服务端刷新）
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return companionStarlightTotal;
            }

            @Override
            public void set(int value) {
                companionStarlightTotal = value;
            }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return companionStarlightCount;
            }

            @Override
            public void set(int value) {
                companionStarlightCount = value;
            }
        });

        if (!player.level().isClientSide()) {
            if (player instanceof ServerPlayer serverPlayer) {
                StarCoinBalanceSync.forceResend(serverPlayer);
            }
            initShelf();
        }
    }

    // ────────────────────────────── 开店抽池 / 轮询上新 ──────────────────────────────

    /** 加载货架并补齐缺位，随后结算进店奖励。仅首次开店时整批抽取。 */
    private void initShelf() {
        CardShopShelf shelf = CardShopShelf.get(player);
        if (!shelf.initialized()) {
            shelf = CardShopShelf.roll(player);
            CardShopShelf.store(player, shelf);
        } else {
            shelf = topUpShelf(shelf, "open");
        }
        applyShelf(shelf);
        // 进店奖励按货架批次持久化。主动技能发放的奖励也会置位，避免随后重复领取。
        if (ParunanSignItem.isEquipped(player)) {
            String name = player.getName().getString();
            if (viaActiveSkill) {
                ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), PARUNAN_ENTER_COIN));
                ChatNotices.send(player, "msg.astral_dice.card_shop_parunan_enter", PARUNAN_ENTER_COIN);
                CardShopShelf.store(player, shelf.withEnterRewardPaid(true));
                LOGGER.info("[astral_dice] CARD_SHOP_ENTER_REWARD player={} granted={} reason=active_skill"
                        + " batch={} balance={}", name, PARUNAN_ENTER_COIN, shelf.batchId(),
                        StarEngineEconomy.getBalance(player));
            } else if (shelf.enterRewardPaid()) {
                LOGGER.info("[astral_dice] CARD_SHOP_ENTER_REWARD player={} granted=0 reason=already_paid_this_batch"
                        + " batch={} balance={}", name, shelf.batchId(), StarEngineEconomy.getBalance(player));
            } else {
                ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), PARUNAN_ENTER_COIN));
                ChatNotices.send(player, "msg.astral_dice.card_shop_parunan_enter", PARUNAN_ENTER_COIN);
                CardShopShelf.store(player, shelf.withEnterRewardPaid(true));
                LOGGER.info("[astral_dice] CARD_SHOP_ENTER_REWARD player={} granted={} reason=first_of_batch"
                        + " batch={} balance={}", name, PARUNAN_ENTER_COIN, shelf.batchId(),
                        StarEngineEconomy.getBalance(player));
            }
        }
        refreshCompanionStarlight();
    }

    /**
     * 把货架存档载入本菜单视图（**只读**：不改存档、不动随机数）。
     * 存档格数可能少于 {@link #SHELF_SIZE}（大酬宾/队伍加成的格数是动态的）⇒ 其余格一律清空。
     */
    private void applyShelf(CardShopShelf shelf) {
        shelfSize = shelf.size();
        for (int i = 0; i < SHELF_SIZE; i++) {
            shelfContainer.setItem(i, shelf.stackAt(i));
            sold[i] = shelf.soldAt(i);
            discounted[i] = shelf.discountedAt(i);
            prices[i] = i < shelfSize ? shelf.priceAt(i) : 0;
        }
    }

    /** 重新抽取整批货架，保存后同步显示。 */
    public void rerollShelf() {
        CardShopShelf shelf = CardShopShelf.roll(player);
        CardShopShelf.store(player, shelf);
        applyShelf(shelf);
    }

    /**
     * 服务端 ticker 在「沙漏归 0」重抽并落盘之后调用：把本菜单视图切到新货架（**不重抽**）。
     * 界面开着时客户端会在下一次槽位广播后看到新牌；界面关着时不影响任何事。
     */
    public void reloadShelf() {
        exchangeCycle = StarlightExchange.nextCycle();
        clearPendingCompanionQuote();
        CardShopShelf shelf = CardShopShelf.get(player);
        if (shelf.initialized()) {
            applyShelf(shelf);
        }
        refreshCompanionStarlight();
    }

    // ────────────────────────── 补差额牌 ──────────────────────────

    /**
     * 把货架补足到当前口径应有的格数（装备经商立牌 +1 / 大酬宾窗口 +2）并落盘。
     *
     * <p><b>与已被推翻的「强制刷新」的区别</b>（用户原话「原本牌和计时器不动，改为立即补差额牌
     * （即补上牌缺口）。其他逻辑照旧」）：不重抽、不换批 ⇒ 已有卡牌、售价、已售标记与「本批进店奖励已发」
     * 标记全部原样保留，60 秒计时器**完全不动**；立牌取下 / 窗口过期也不缩架，要等下一次重抽（沙漏归 0，
     * {@link CardShopCycleTicker}）才按当时口径重排。
     *
     * @param reason 机器行里的来源标记（{@code open} = 开店 / {@code promotion} = 大酬宾事件触发）
     * @return 补过差额的货架；没有缺口时原样返回（同一实例）
     */
    private CardShopShelf topUpShelf(CardShopShelf shelf, String reason) {
        CardShopShelf topped = CardShopShelf.topUp(player, shelf);
        if (topped == shelf) {
            return shelf;
        }
        CardShopShelf.store(player, topped);
        LOGGER.info("[astral_dice] CARD_SHOP_SHELF_TOPUP player={} reason={} tick={} slots_before={} slots_after={}"
                        + " target={} batch={} prices={}",
                player.getName().getString(), reason, player.level().getGameTime(), shelf.size(), topped.size(),
                CardShopShelf.targetSize(player), topped.batchId(), topped.prices());
        return topped;
    }

    /**
     * 任务V §1.2（2026-10-10 用户裁决）：**界面已经开着**时也要立即补差额牌。
     *
     * <p>用户原话「当然要覆盖，因为『你不可能开商店的同时去装备会拆下立牌』。但是要注意，你开商店的状态下
     * 是极有可能获得大酬宾事件的。所以全做成立即补差也无妨（代码层面更统一，避免 2 种不同判定）」——
     * 因此这里**复用**开店 / 大酬宾那条 {@link #topUpShelf} 路径：全代码只有一种「补差」判定
     * （{@link CardShopShelf#targetSize} 与当前格数的缺口），不存在「开店才补 / 界面开着不补」的分支。
     *
     * <p>幂等：没有缺口时 {@link CardShopShelf#topUp} 返回同一实例 ⇒ 不落盘、不打机器行；有缺口时才落盘
     * （机器行 reason = {@code tick}）并把本菜单视图切到新货架。调用点只有服务端 tick
     * （{@link CardShopCycleTicker}，每 {@code TOPUP_CHECK_INTERVAL_TICKS} tick 复检）⇒ 自己或队友在界面开着时
     * 装备 / 卸下经商立牌、或大酬宾窗口到来，都会在半秒内补齐；卸下立牌 / 窗口过期**不缩架**（无缺口即不动）。
     *
     * @param reason 机器行里的来源标记（见 {@link #topUpShelf}）
     */
    public void topUpIfNeeded(String reason) {
        if (player.containerMenu != this) {
            return; // 本菜单已不是该玩家的当前菜单（正在关闭 / 已切换）⇒ 什么都不做
        }
        CardShopShelf shelf = CardShopShelf.get(player);
        if (!shelf.initialized()) {
            return; // 还没抽过（首次使用）：交给开店流程抽整批并落盘
        }
        CardShopShelf topped = topUpShelf(shelf, reason);
        if (topped != shelf) {
            applyShelf(topped);
        }
        refreshCompanionStarlight();
    }

    // ────────────────────────────── 按钮入口 ──────────────────────────────

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player != this.player) {
            return false;
        }
        if (id == BUTTON_EXCHANGE) {
            if (player instanceof ServerPlayer serverPlayer) {
                tryExchange(serverPlayer);
            }
            return true;
        }
        if (id == BUTTON_TRANSFER || id == BUTTON_REFRESH_TRANSFER) {
            if (player instanceof ServerPlayer serverPlayer) {
                sendTransferCandidates(serverPlayer);
            }
            return true;
        }
        if (id == BUTTON_EXCHANGE_COMPANIONS_PREVIEW) {
            if (player instanceof ServerPlayer serverPlayer) {
                requestCompanionExchangePreview(serverPlayer);
            }
            return true;
        }
        if (id == BUTTON_EXCHANGE_COMPANIONS_CANCEL) {
            pendingCompanionQuote = null;
            if (player instanceof ServerPlayer serverPlayer) {
                sendCompanionQuoteClear(serverPlayer);
            }
            return true;
        }
        return false;
    }

    /**
     * 服务端确认货架格与玩家身份后，先规划卡牌落位，再扣款和发货。
     * 快速购买先合并同类未满栈，再查找空格。成功后保存已售状态并开启换架周期。
     */
    public void handleBuy(ServerPlayer buyer, int shelfIndex, int targetSlot) {
        if (buyer != this.player || buyer.level().isClientSide()) {
            return;
        }
        if (shelfIndex < 0 || shelfIndex >= SHELF_SIZE || shelfIndex >= shelfSize || sold[shelfIndex]) {
            return;
        }
        boolean quickMove = targetSlot == QUICK_MOVE_SLOT;
        if (!quickMove && (targetSlot < 0 || targetSlot >= 36)) {
            return;
        }
        ItemStack card = shelfContainer.getItem(shelfIndex);
        if (card.isEmpty()) {
            return;
        }
        // 转换必须早于容量检查，使客户端和服务端用相同物品判断能否合并。
        ItemStack bought = com.merlinkitsune.astral_dice.item.sign.LinglingSignManager
                .resolvePlacedItem(card, buyer).copy();
        if (quickMove) {
            targetSlot = findQuickMoveSlot(bought);
            if (targetSlot < 0) {
                notifyDeny(buyer, DENY_INVENTORY_FULL);
                return;
            }
        }
        List<int[]> plan = planPlacement(bought, targetSlot, bought.getCount());
        if (plan == null) {
            // 目标格被不同物品占用时，显示占用提示。其余容量不足用物品栏已满提示。
            if (quickMove || !isTargetSlotOccupied(bought, targetSlot)) {
                notifyDeny(buyer, DENY_INVENTORY_FULL);
            } else {
                ActionBars.deny(buyer, "msg.astral_dice.card_shop_slot_occupied");
            }
            return;
        }
        int price = Outsourcing.price(buyer, prices[shelfIndex]);
        if (price < 0) {
            return;
        }
        // 零价交易不需要钱包扣款。
        if (price > 0) {
            if (!StarEngineEconomy.isAvailable() || !StarEngineEconomy.hasBalance(buyer, price)) {
                ActionBars.deny(buyer, "msg.astral_dice.card_shop_no_coin", price);
                notifyDeny(buyer, DENY_NO_COIN);
                return;
            }
            if (!StarEngineEconomy.withdraw(buyer, price)) {
                ActionBars.deny(buyer, "msg.astral_dice.card_shop_no_coin", price);
                notifyDeny(buyer, DENY_NO_COIN);
                return;
            }
        }
        if (price < prices[shelfIndex] && !Outsourcing.redeem(buyer)) {
            // A third-party wallet callback can alter the party during withdrawal.
            StarEngineEconomy.deposit(buyer, price);
            StarCoinBalanceSync.notifyChanged(buyer);
            return;
        }
        ItemStack boughtForNotify = bought.copy();
        applyPlacement(plan, bought);
        Adv.award(buyer, "n03");
        if (viaActiveSkill && transferred[shelfIndex] && price == 1) Adv.award(buyer, "h31");
        // 购买成功后触发获得卡牌的联动。
        com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem.notifyCardObtained(buyer, boughtForNotify);
        shelfContainer.setItem(shelfIndex, ItemStack.EMPTY);
        sold[shelfIndex] = true;
        CardShopShelf.store(buyer, CardShopShelf.get(buyer).withSold(shelfIndex));
        startCycleIfReady();
        StarCoinBalanceSync.notifyChanged(buyer);
        ChatNotices.send(buyer, "msg.astral_dice.card_shop_bought", bought.getHoverName(), price);
        SoundPlayback.playTo(buyer, ModSounds.WALLET_DEPOSIT.get());
    }

    /**
     * 玩家物品栏索引（0..8 = 快捷栏、9..35 = 主物品栏）→ 本菜单玩家区相对槽序号（0..35）。
     * 菜单按「主物品栏 3 行 → 快捷栏 1 行」添加槽位 ⇒ 0..26 ↔ 主物品栏、27..35 ↔ 快捷栏；
     * 屏幕层的拖拽落点判定与 {@code CardShopBuyPayload#targetSlot} 一律用**物品栏索引**口径。
     */
    public static int playerSlotOffset(int inventoryIndex) {
        return inventoryIndex < 9 ? 27 + inventoryIndex : inventoryIndex - 9;
    }

    /** 星光兑换成功后开启换架周期。周期运行期间无法再次兑换。 */
    private long exchangeCycle = StarlightExchange.nextCycle();

    long exchangeCycle() { return exchangeCycle; }

    public boolean exchangeSelected(ServerPlayer exchanger, java.util.List<? extends net.minecraft.world.entity.LivingEntity> actors,
                                    com.merlinkitsune.starengine.api.astral.CompanionResources.Quote expected) {
        if (player != exchanger || exchanger.containerMenu != this || !stillValid(exchanger)) return false;
        return StarlightExchange.settle(exchanger, () -> {
            int gained = StarlightExchange.redeem(exchanger, actors, expected);
            if (gained <= 0) return false;
            completeExchange(exchanger, gained);
            return true;
        });
    }

    private void tryExchange(ServerPlayer exchanger) {
        clearPendingCompanionQuote();
        if (exchanger.level().getGameTime() < ModAttachments.getShopTransferCooldownEnd(exchanger)) return;
        var quote = StarlightExchange.quote(exchanger, java.util.List.of());
        if (quote.isEmpty()) {
            ActionBars.deny(exchanger, "msg.astral_dice.card_shop_no_starlight");
            return;
        }
        exchangeSelected(exchanger, java.util.List.of(), quote.get());
    }

    public int companionStarlightTotal() {
        return companionStarlightTotal;
    }

    public int companionStarlightCount() {
        return companionStarlightCount;
    }

    public void refreshCompanionStarlight() {
        if (player instanceof ServerPlayer serverPlayer && !player.level().isClientSide()) {
            int[] summary = StarlightExchange.companionStarlightSummary(serverPlayer);
            this.companionStarlightTotal = summary[0];
            this.companionStarlightCount = summary[1];
        }
    }

    private void clearPendingCompanionQuote() {
        if (pendingCompanionQuote != null) {
            pendingCompanionQuote = null;
            if (player instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu == this) {
                sendCompanionQuoteClear(serverPlayer);
            }
        }
    }

    private void sendCompanionQuoteClear(ServerPlayer target) {
        PacketDistributor.sendToPlayer(target, new com.merlinkitsune.astral_dice.network.CardShopCompanionQuotePayload(
                this.containerId, 0L, 0, 0, List.of()));
    }

    private void requestCompanionExchangePreview(ServerPlayer exchanger) {
        pendingCompanionQuote = null;
        if (computeCycleRunning()
                || com.merlinkitsune.astral_dice.item.StarLightManager.get(exchanger) >= ResourceConversion.STARLIGHT_PER_COIN) {
            sendCompanionQuoteClear(exchanger);
            refreshCompanionStarlight();
            return;
        }
        List<net.minecraft.world.entity.LivingEntity> companions =
                StarlightExchange.loadedCompanionsWithStarlight(exchanger);
        if (companions.isEmpty()) {
            sendCompanionQuoteClear(exchanger);
            refreshCompanionStarlight();
            ActionBars.deny(exchanger, "msg.astral_dice.card_shop_no_starlight");
            return;
        }
        var quoteOpt = StarlightExchange.quote(exchanger, companions);
        if (quoteOpt.isEmpty()) {
            sendCompanionQuoteClear(exchanger);
            refreshCompanionStarlight();
            ActionBars.deny(exchanger, "msg.astral_dice.card_shop_no_starlight");
            return;
        }
        var quote = quoteOpt.get();
        long quoteId = COMPANION_QUOTE_SEQ.incrementAndGet();
        int baseCoins = quote.coins();
        int bonusCoins = ParunanSignItem.isEquipped(exchanger)
                ? Math.max(1, (int) (baseCoins * PARUNAN_EXCHANGE_BONUS_RATE))
                : 0;
        List<com.merlinkitsune.astral_dice.network.CardShopCompanionQuotePayload.Entry> entries = new ArrayList<>();
        java.util.Map<UUID, Integer> companionBalances = new java.util.LinkedHashMap<>();
        for (int i = 0; i < quote.sources().size(); i++) {
            var source = quote.sources().get(i);
            boolean isOwner = i == 0;
            if (isOwner) {
                if (source.balance() <= 0) {
                    continue;
                }
                int remaining = Math.max(0, source.balance() - source.debit());
                entries.add(new com.merlinkitsune.astral_dice.network.CardShopCompanionQuotePayload.Entry(
                        exchanger.getUUID(), exchanger.getDisplayName().getString(),
                        true, source.balance(), source.debit(), remaining));
            } else {
                var companion = companions.get(i - 1);
                companionBalances.put(companion.getUUID(), source.balance());
                int remaining = Math.max(0, source.balance() - source.debit());
                entries.add(new com.merlinkitsune.astral_dice.network.CardShopCompanionQuotePayload.Entry(
                        companion.getUUID(), companion.getDisplayName().getString(),
                        false, source.balance(), source.debit(), remaining));
            }
        }
        List<UUID> companionIds = companions.stream().map(net.minecraft.world.entity.LivingEntity::getUUID).toList();
        pendingCompanionQuote = new PendingCompanionQuote(
                quoteId, quote.sources().get(0).balance(), companionIds,
                java.util.Map.copyOf(companionBalances), quote.cycle());
        refreshCompanionStarlight();
        PacketDistributor.sendToPlayer(exchanger, new com.merlinkitsune.astral_dice.network.CardShopCompanionQuotePayload(
                this.containerId, quoteId, baseCoins, bonusCoins, entries));
    }

    public void handleConfirmCompanionExchange(ServerPlayer exchanger, long quoteId, List<UUID> selectedCompanionIds) {
        if (exchanger != this.player || exchanger.level().isClientSide()
                || exchanger.containerMenu != this || !stillValid(exchanger)) {
            return;
        }
        PendingCompanionQuote pending = this.pendingCompanionQuote;
        this.pendingCompanionQuote = null;
        if (pending == null || pending.quoteId() != quoteId || computeCycleRunning()
                || this.exchangeCycle != pending.cycle()
                || com.merlinkitsune.astral_dice.item.StarLightManager.get(exchanger) >= ResourceConversion.STARLIGHT_PER_COIN
                || com.merlinkitsune.astral_dice.item.StarLightManager.get(exchanger) != pending.ownerBalance()
                || selectedCompanionIds == null || selectedCompanionIds.isEmpty()) {
            refreshCompanionStarlight();
            sendCompanionQuoteClear(exchanger);
            ActionBars.deny(exchanger, "msg.astral_dice.card_shop_companion_quote_stale");
            return;
        }
        java.util.Set<UUID> requested = new java.util.HashSet<>();
        for (UUID id : selectedCompanionIds) {
            if (id == null || !requested.add(id) || !pending.companionBalances().containsKey(id)) {
                refreshCompanionStarlight();
                sendCompanionQuoteClear(exchanger);
                ActionBars.deny(exchanger, "msg.astral_dice.card_shop_companion_quote_stale");
                return;
            }
        }
        List<UUID> orderedSelected = pending.companionIds().stream().filter(requested::contains).toList();
        List<net.minecraft.world.entity.LivingEntity> resolved =
                StarlightExchange.resolveLiveOwnedCompanions(exchanger, orderedSelected);
        if (resolved == null) {
            refreshCompanionStarlight();
            sendCompanionQuoteClear(exchanger);
            ActionBars.deny(exchanger, "msg.astral_dice.card_shop_companion_quote_stale");
            return;
        }
        for (var companion : resolved) {
            Integer expectedBalance = pending.companionBalances().get(companion.getUUID());
            if (expectedBalance == null
                    || com.merlinkitsune.astral_dice.item.StarLightManager.get(companion) != expectedBalance) {
                refreshCompanionStarlight();
                sendCompanionQuoteClear(exchanger);
                ActionBars.deny(exchanger, "msg.astral_dice.card_shop_companion_quote_stale");
                return;
            }
        }
        var fresh = StarlightExchange.quote(exchanger, resolved);
        if (fresh.isEmpty()) {
            refreshCompanionStarlight();
            sendCompanionQuoteClear(exchanger);
            ActionBars.deny(exchanger, "msg.astral_dice.card_shop_companion_quote_stale");
            return;
        }
        boolean ok = exchangeSelected(exchanger, resolved, fresh.get());
        if (!ok) {
            ActionBars.deny(exchanger, "msg.astral_dice.card_shop_companion_quote_stale");
        }
        refreshCompanionStarlight();
        sendCompanionQuoteClear(exchanger);
    }

    private void completeExchange(ServerPlayer exchanger, int gained) {
        // 经商加成只结算给佩戴者。
        Adv.award(exchanger, "n11");
        int bonus = 0;
        if (ParunanSignItem.isEquipped(exchanger)) {
            bonus = Math.max(1, (int) (gained * PARUNAN_EXCHANGE_BONUS_RATE));
            ResourceConversion.giveStarCoins(exchanger, bonus);
        }
        StarCoinBalanceSync.notifyChanged(exchanger);
        // 兑换成功即进入/开启同一 60 秒周期（就绪态下开新一轮；进行中不重开）
        startCycleIfReady();
        refreshCompanionStarlight();
        ChatNotices.send(exchanger, "msg.astral_dice.card_shop_exchange_done", gained + bonus);
    }

    // ────────────────────────────── 二级转账 ──────────────────────────────

    /** 打开转账界面、手动刷新或所选玩家已下线时，发送全服在线候选名单。 */
    public void sendTransferCandidates(ServerPlayer owner) {
        MinecraftServer server = owner.level().getServer();
        if (server == null) {
            return;
        }
        List<CardShopTransferListPayload.Entry> entries = new ArrayList<>();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (other == owner) {
                continue;
            }
            entries.add(new CardShopTransferListPayload.Entry(other.getUUID(), other.getName().getString(),
                    StarEngineEconomy.getBalance(other), PartyRelations.isSameTeam(owner, other)));
        }
        entries.sort(Comparator.comparing(CardShopTransferListPayload.Entry::teammate).reversed());
        PacketDistributor.sendToPlayer(owner, new CardShopTransferListPayload(List.copyOf(entries)));
    }

    /** 服务端按 UUID 检查收款人与星币额度。每轮货架周期只接受一次成功转账。 */
    public void handleTransfer(ServerPlayer owner, UUID targetId, int amount) {
        if (owner != this.player || owner.level().isClientSide() || owner.isSpectator()) {
            return;
        }
        if (amount < MIN_TRANSFER || amount > MAX_TRANSFER) {
            return;
        }
        if (computeTransferUsed()) {
            ActionBars.deny(owner, "msg.astral_dice.card_shop_transfer_used");
            return;
        }
        MinecraftServer server = owner.level().getServer();
        ServerPlayer target = server == null ? null : server.getPlayerList().getPlayer(targetId);
        if (target == null || target == owner) {
            ActionBars.deny(owner, "msg.astral_dice.card_shop_transfer_target_lost");
            sendTransferCandidates(owner);
            return;
        }
        if (!StarEngineEconomy.transfer(owner, target, amount)) {
            ActionBars.deny(owner, "msg.astral_dice.card_shop_no_coin", amount);
            notifyDeny(owner, DENY_NO_COIN);
            return;
        }
        SoundPlayback.playTo(owner, ModSounds.WALLET_DEPOSIT.get());
        // 成功 ⇒ 开启本轮 60 秒轮询（此刻必为就绪态：上面只挡「本轮已转账」）；本轮内不可再转账。
        startCycleIfReady();
        // 本轮额度用掉：周期进行中 ⇒ 本轮剩余时间内转账锁定，到点换架（CardShopCycleTicker）自动清零。
        ModAttachments.setShopTransferUsed(owner, true);
        TransferRewards.onTransfer(owner, target, amount);
        forceDiscountOnOwnShelf();
        StarCoinBalanceSync.notifyChanged(owner);
        StarCoinBalanceSync.notifyChanged(target);
        ChatNotices.send(owner, "msg.astral_dice.card_shop_transfer_done",
                target.getName().getString(), amount);
        ChatNotices.send(target, "msg.astral_dice.card_shop_transfer_received",
                owner.getName().getString(), amount);
        MoneyBombEffect.transfer(owner, target);
    }

    /** 经商立牌转账后，将本人货架上的降价写回持久状态。 */
    private void forceDiscountOnOwnShelf() {
        if (!ParunanSignItem.isEquipped(player)) {
            return;
        }
        int memberReduction = MemberRecommendationChipItem.shopPriceReduction(player);
        for (int i = 0; i < shelfSize; i++) {
            if (!sold[i] && !discounted[i]) {
                transferred[i] = prices[i] > 1;
                discounted[i] = true;
                prices[i] = CardShopShelf.priceOf(true, memberReduction);
                CardShopShelf.store(player, CardShopShelf.get(player).withDiscounted(i, prices[i]));
                return;
            }
        }
    }

    // ────────────────────────────── 菜单基类实现 ──────────────────────────────

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (slot instanceof ShelfSlot || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int playerStart = SHELF_SIZE;
        int playerEnd = SHELF_SIZE + 36;
        // 玩家区布局 = 主物品栏 27 格(playerStart..playerStart+27) + 快捷栏 9 格(playerStart+27..playerEnd)
        // ⚠️ 原判据 index < playerStart + 9 实际指的是**主物品栏第一行**,
        //    会把「主物品栏→快捷栏」的 shift-click 路由反着做(快捷栏物品反而被送进主物品栏第一行)。
        boolean fromHotbar = index >= playerStart + 27;
        boolean moved = fromHotbar
                ? moveItemStackTo(stack, playerStart, playerStart + 27, false)
                : moveItemStackTo(stack, playerStart + 27, playerEnd, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    /**
     * 恒 true:本菜单有**两个来源**(方块右键 / 经商立牌主动技能),立牌来源没有可判距的方块坐标,
     * 故不设方块型菜单的距离契约;余额/冷却/目标/限购的二次校验全部在
     * {@link #clickMenuButton}、{@link #handleBuy} 与 {@link #handleTransfer} 内完成(服务端权威)。
     */
    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    // ────────────────────────────── 客户端读取 ──────────────────────────────

    private int encodeShelf(int index) {
        int code = 0;
        if (sold[index]) {
            code |= 1;
        }
        if (discounted[index]) {
            code |= 2;
        }
        int offer = player instanceof ServerPlayer buyer ? Outsourcing.price(buyer, prices[index]) : prices[index];
        if (offer < prices[index]) code |= 2;
        return code | ((offer & 0xFF) << 8);
    }

    /** 大酬宾窗口是否激活（服务端现算，客户端读 DataSlot 同步值） */
    private int computePromotionActive() {
        if (player.level().isClientSide()) {
            return promotionActive ? 1 : 0;
        }
        return player.level().getGameTime() < ModAttachments.getShopPromotionUntil(player) ? 1 : 0;
    }

    private int computeTransferCooldownSeconds() {
        if (player.level().isClientSide()) {
            return transferCooldownSeconds;
        }
        long now = player.level().getGameTime();
        long end = ModAttachments.getShopTransferCooldownEnd(player);
        if (end <= now) {
            return 0;
        }
        return (int) ((end - now + 19L) / 20L);
    }

    /** 货架已上架格数（客户端按货架槽位物品是否为空推断；原注释指向的 CardShopScreen#shelfFilled 并不存在） */
    public int shelfSize() {
        return shelfSize;
    }

    public boolean isSold(int index) {
        return index >= 0 && index < SHELF_SIZE && sold[index];
    }

    public boolean isDiscounted(int index) {
        return index >= 0 && index < SHELF_SIZE && discounted[index];
    }

    public int priceOf(int index) {
        return index >= 0 && index < SHELF_SIZE ? prices[index] : 0;
    }

    /** 本轮剩余秒数（0 = 就绪；客户端读 DataSlot[6] 同步值）——沙漏倒序 5→1→0 的**唯一**数据源 */
    public int transferCooldownSeconds() {
        return transferCooldownSeconds;
    }

    /** 本轮换架周期是否进行中（客户端读 DataSlot[8]）：只驱动沙漏 / 星光兑换闸门，**不**锁转账 */
    public boolean isCycleRunning() {
        return computeCycleRunning();
    }

    /** 本次货架周期内是否已转账。 */
    public boolean isTransferUsedThisSession() {
        return computeTransferUsed();
    }

    /** 「商店大酬宾」窗口是否激活（客户端读 DataSlot[7]；标题带 8t 流光仅在此为 true 时播放） */
    public boolean isPromotionActive() {
        return promotionActive;
    }

    /** 换架由服务端计时，关闭菜单后继续运行。 */
    @Override
    public void removed(Player player) {
        pendingCompanionQuote = null;
        super.removed(player);
    }

    // ────────────────────────── 60 秒轮询（服务端权威） ──────────────────────────

    /**
     * 本轮是否进行中：客户端读 DataSlot[8] 同步值；服务端按附件终点**现算**
     * （{@code getGameTime() < shop_transfer_cooldown_end}）。
     */
    private boolean computeCycleRunning() {
        if (player.level().isClientSide()) {
            return cycleRunning;
        }
        return player.level().getGameTime() < ModAttachments.getShopTransferCooldownEnd(player);
    }

    /**
     * 本轮是否**已经转账过**（转账锁的唯一真值）：客户端读 DataSlot[9] 同步值；服务端 =
     * 周期进行中 &amp;&amp; 附件 {@code shop_transfer_used}。周期不在进行中 ⇒ 一律视为没转过账
     * （到点换架时附件会被清零，这一层兜底让陈旧标记永远不会误锁）。
     */
    private boolean computeTransferUsed() {
        if (player.level().isClientSide()) {
            return transferUsedThisCycle;
        }
        return computeCycleRunning() && ModAttachments.isShopTransferUsed(player);
    }

    /**
     * 就绪态下开启新一轮 60 秒轮询（购买成功 / 转账成功调用）；**进行中不重开**。
     * 真值写在玩家附件 {@code shop_transfer_cooldown_end} 上 ⇒ 客户端无法伪造、掉线后依然计时。
     */
    private void startCycleIfReady() {
        if (player.level().isClientSide()) {
            return;
        }
        long now = player.level().getGameTime();
        if (now < ModAttachments.getShopTransferCooldownEnd(player)) {
            return;
        }
        exchangeCycle = StarlightExchange.nextCycle();
        clearPendingCompanionQuote();
        ModAttachments.setShopTransferCooldownEnd(player, now + TRANSFER_COOLDOWN_SECONDS * 20L);
        // 新一轮 ⇒ 转账额度恢复：清掉上一轮（或掉线前）残留的「已转账」标记，
        // 否则新一轮一开就被自己的旧标记锁住（2026-10-26 用户裁决后转账锁与周期互相独立）。
        ModAttachments.setShopTransferUsed(player, false);
    }

    /** 快速购买优先选择同类未满栈，其次选择空格。 */
    private int findQuickMoveSlot(ItemStack incoming) {
        for (int inv = 0; inv < 36; inv++) {
            Slot slot = invSlot(inv);
            if (slot.hasItem() && sameCard(slot.getItem(), incoming)
                    && slot.getItem().getCount() < maxStackSize(slot.getItem())) {
                return inv;
            }
        }
        for (int inv = 0; inv < 36; inv++) {
            if (!invSlot(inv).hasItem()) {
                return inv;
            }
        }
        return -1;
    }

    /**
     * 目标格是否被**不同物品**占着 —— 即 {@code planPlacement} 里**唯一**仍回报「目标格被占用」的情形;
     * 其余装不下(目标格是已满同类栈、空格用尽)一律按「背包已满」走 {@link #DENY_INVENTORY_FULL}。
     */
    private boolean isTargetSlotOccupied(ItemStack incoming, int targetSlot) {
        return targetSlot >= 0 && invSlot(targetSlot).hasItem()
                && !sameCard(invSlot(targetSlot).getItem(), incoming);
    }

    /**
     * 先向目标格及同类栈合并，再使用空格。返回每格应写入的数量。
     * 容量不足时返回 {@code null}。库存由调用者按计划写入。
     */
    private List<int[]> planPlacement(ItemStack incoming, int targetSlot, int amount) {
        List<int[]> plan = new ArrayList<>();
        int remaining = amount;
        if (targetSlot >= 0) {
            remaining -= mergeInto(plan, targetSlot, incoming, remaining);
        }
        for (int inv = 0; inv < 36 && remaining > 0; inv++) {
            if (inv == targetSlot) {
                continue;
            }
            remaining -= mergeInto(plan, inv, incoming, remaining);
        }
        if (remaining <= 0) {
            return plan;
        }
        if (targetSlot >= 0 && plan.isEmpty() && invSlot(targetSlot).hasItem()
                && !sameCard(invSlot(targetSlot).getItem(), incoming)) {
            // 目标格是别的东西、且**一处都并不进去** ⇒ 维持既有拒绝（不静默换格）
            return null;
        }
        if (targetSlot >= 0 && !invSlot(targetSlot).hasItem()) {
            int n = Math.min(maxStackSize(incoming), remaining);
            plan.add(new int[]{targetSlot, n});
            remaining -= n;
        }
        for (int inv = 0; inv < 36 && remaining > 0; inv++) {
            if (inv == targetSlot || invSlot(inv).hasItem()) {
                continue;
            }
            int n = Math.min(maxStackSize(incoming), remaining);
            plan.add(new int[]{inv, n});
            remaining -= n;
        }
        return remaining > 0 ? null : plan;
    }

    /** 把至多 {@code amount} 张同类卡补进第 {@code inventoryIndex} 格；不同类 / 已满 ⇒ 返回 0 且不写计划 */
    private int mergeInto(List<int[]> plan, int inventoryIndex, ItemStack incoming, int amount) {
        Slot slot = invSlot(inventoryIndex);
        if (!slot.hasItem() || !sameCard(slot.getItem(), incoming)) {
            return 0;
        }
        int space = maxStackSize(slot.getItem()) - slot.getItem().getCount();
        if (space <= 0) {
            return 0;
        }
        int n = Math.min(space, amount);
        plan.add(new int[]{inventoryIndex, n});
        return n;
    }

    /** 按 {@link #planPlacement} 的计划写入：已有同类栈用 {@code grow} 补满，空格用 {@code set} 开新栈 */
    private void applyPlacement(List<int[]> plan, ItemStack bought) {
        for (int[] entry : plan) {
            Slot slot = invSlot(entry[0]);
            if (slot.hasItem()) {
                slot.getItem().grow(entry[1]);
                slot.setChanged();
            } else {
                ItemStack fresh = bought.copy();
                fresh.setCount(entry[1]);
                slot.set(fresh);
                slot.setChanged();
            }
        }
    }

    /** 物品栏索引（0..8 快捷栏 / 9..35 主物品栏）→ 菜单里对应的玩家物品栏槽 */
    private Slot invSlot(int inventoryIndex) {
        return this.slots.get(SHELF_SIZE + playerSlotOffset(inventoryIndex));
    }

    /** 同类判定（1.21.1：同一物品 + 同一组件；卡牌按 CARD_USES 等组件区分栈） */
    private static boolean sameCard(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && ItemStack.isSameItemSameComponents(a, b);
    }

    /** 该栈上限（卡牌按剩余次数覆写：满次数 16、已消耗 1） */
    private static int maxStackSize(ItemStack stack) {
        return stack.getItem().getMaxStackSize(stack);
    }

    /** 通知客户端按拒绝原因闪烁对应显示。 */
    private void notifyDeny(ServerPlayer target, int reason) {
        PacketDistributor.sendToPlayer(target, new CardShopDenyPayload(reason));
    }

    /**
     * 商店大酬宾立即补齐促销格，保留本轮货架、已售记录和刷新计时。
     * 已打开的商店同步显示新增卡牌。
     *
     * @param windowTicks 大酬宾窗口长度（tick）；≤0 ⇒ 只补差额、不开启窗口
     */
    public static void triggerPromotion(ServerPlayer player, long windowTicks) {
        long now = player.level().getGameTime();
        long window = Math.max(0L, windowTicks);
        ModAttachments.setShopPromotionUntil(player, now + window);
        CardShopShelf before = CardShopShelf.get(player);
        CardShopShelf topped = CardShopShelf.topUp(player, before);
        boolean changed = topped != before;
        if (changed) {
            CardShopShelf.store(player, topped);
        }
        CardShopMenu open = player.containerMenu instanceof CardShopMenu menu && menu.player == player ? menu : null;
        if (open != null) {
            open.reloadShelf();
        }
        LOGGER.info("[astral_dice] CARD_SHOP_PROMOTION player={} tick={} window={} menu={} slots_before={}"
                        + " slots_after={} topped={} prices={}",
                player.getName().getString(), now, window, open != null ? 1 : 0, before.size(), topped.size(),
                changed ? 1 : 0, topped.prices());
    }

    /** 货架格：只读展示（不可拿取、不可放置、单格 1 张） */
    private static class ShelfSlot extends Slot {

        ShelfSlot(SimpleContainer container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
