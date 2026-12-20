package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 筹码商店的**玩家级存档**（判据正本 = {@code docs/chip-shop-logic-plan.md} §3）。
 *
 * <p><b>为什么要落盘</b>（用户裁决 Q9/R16）：菜单随界面关闭而销毁 —— 若候选只活在菜单字段里，
 * 「没买就退出再进店」就会换一批，而用户要求**未购买退出时候选逐字不变**。因此候选与全部
 * 运行态一律存进玩家附件 {@link ModAttachments#CHIP_SHOP_STATE}（随玩家存档持久化），
 * 菜单构造只做**只读载入**。
 *
 * <p><b>字段</b>：
 * <ul>
 *   <li>{@code offers} = 当前候选筹码 id 列表（长度 0..{@value ChipShopCatalog#OFFER_COUNT}）；
 *       <b>缺口只会出现在尾部</b>（抽不满时先缺第 3 格、再缺第 2 格）⇒ 尾部缺失即空槽，
 *       不需要额外的「空槽标记」；</li>
 *   <li>{@code lastPickCategory} = 上次**购买**筹码的类别（R10；空 ⇒ 无类别偏置）；</li>
 *   <li>{@code purchasedCount} = 累计星币购买次数 ⇒ 价格 {@link ChipShopCatalog#priceOf(int)}（永久持久化）；</li>
 *   <li>{@code refreshesLeft} = 剩余刷新次数（初值 {@value ChipShopCatalog#REFRESH_INITIAL}）。
 *       普通发放最多补到 {@value ChipShopCatalog#REFRESH_MAX}，立牌升级奖励可累加超过该值。
 *       次数保存在玩家数据中，死亡后保留；刷新需要在筹码商店界面主动使用。</li>
 *   <li>{@code regenAnchor} = 原「刷新恢复锚点」的**存档 / 冻结测试兼容字段**（世界 gameTime；
 *       <b>0 = 从未刷新过</b>）。2026-10-24 起**已无产品内的自动恢复消费者**（原时间驱动 ticker 已删除），
 *       写入点仅保留在 {@link ChipShopMenu#handleRefresh}，不再有任何读取方据此 +1；</li>
 *   <li>{@code cooldownUntil} = 购买后的**禁止使用**截止时刻（世界 gameTime）；<b>0 = 无冷却</b>；</li>
 *   <li>{@code lastBlankInsertAt} = 最近一次**空白筹码投入**的时刻（世界 gameTime）；<b>0 = 从未投入</b>；</li>
 *   <li>{@code rolledDiceKey} = 上次掷骰时的骰子签名（{@code <物品 id>|<星阶>}）。**仅作诊断留痕**：
 *       2026-10-24 起不再参与 {@link #needsReroll} 判定（旧行为「换骰/升星即作废批次」会让玩家
 *       靠换装备白嫖刷新），字段 / Codec / 写入一律保留以兼容旧存档与冻结测试资产。</li>
 * </ul>
 *
 * <p><b>重抽的唯一三个入口</b>（R16/R17/G19）：① {@link ChipShopOpener#ensureOffers} 的进店补抽
 * （仅在「无候选」「候选含已拥有项」或「候选含未知 id」时，免费）；② {@link ChipShopMenu#handleRefresh}；
 * ③ 购买成功分支。其余任何路径都**不得**掷骰。
 *
 * <p><b>Codec 容错</b>：全部字段 {@code optionalFieldOf} —— 旧存档 / 裁剪线缺少某个键时按默认值读入，
 * 不抛异常（与 {@link CardShopShelf} 同口径）。
 * <p><b>平台差异（forge-1.20.1）</b>：持久化不用 1.21.1 的 {@code AttachmentType.builder(...).serialize(CODEC)}
 * + {@code player.getData(...)/setData(...)}，而是本线自建的 {@code component/AttachedDataKey}
 * （{@code ModAttachments.CHIP_SHOP_STATE}，写法与卡牌商店的 {@code SHOP_SHELF} 完全同型：
 * {@code ModAttachments.CHIP_SHOP_STATE.get(player)} / {@code .set(player, state)}）。
 */
public record ChipShopState(List<String> offers, Optional<String> lastPickCategory, int purchasedCount,
                            int refreshesLeft, long regenAnchor, long cooldownUntil, long lastBlankInsertAt,
                            String rolledDiceKey, boolean clearanceDiscount, int vouchers, RecurrenceProgress recurrence) {

    /** 全新状态：无候选、无上次类别、0 次购买、{@value ChipShopCatalog#REFRESH_INITIAL} 次刷新、无锚点 */
    public static final ChipShopState EMPTY = new ChipShopState(
            List.of(), Optional.empty(), 0, ChipShopCatalog.REFRESH_INITIAL, 0L, 0L, 0L, "", false, 0, RecurrenceProgress.EMPTY);

    public static final Codec<ChipShopState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().optionalFieldOf("offers", List.of()).forGetter(ChipShopState::offers),
            Codec.STRING.optionalFieldOf("last_pick").forGetter(ChipShopState::lastPickCategory),
            Codec.INT.optionalFieldOf("purchased", 0).forGetter(ChipShopState::purchasedCount),
            Codec.INT.optionalFieldOf("refreshes", ChipShopCatalog.REFRESH_INITIAL)
                    .forGetter(ChipShopState::refreshesLeft),
            Codec.LONG.optionalFieldOf("regen_anchor", 0L).forGetter(ChipShopState::regenAnchor),
            Codec.LONG.optionalFieldOf("cooldown_until", 0L).forGetter(ChipShopState::cooldownUntil),
            Codec.LONG.optionalFieldOf("last_blank_insert", 0L).forGetter(ChipShopState::lastBlankInsertAt),
            Codec.STRING.optionalFieldOf("rolled_dice", "").forGetter(ChipShopState::rolledDiceKey),
            Codec.BOOL.optionalFieldOf("clearance_discount", false).forGetter(ChipShopState::clearanceDiscount),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("vouchers", 0).forGetter(ChipShopState::vouchers),
            RecurrenceProgress.CODEC.optionalFieldOf("recurrence", RecurrenceProgress.EMPTY)
                    .forGetter(ChipShopState::recurrence)
    ).apply(instance, ChipShopState::new));

    /** 玩家存档读取（客户端读到的是一份「服务端同步值」——{@code ModAttachments.CHIP_SHOP_STATE} 是
     *  {@code .sync()} 并进 {@code SYNCED_KEYS} 的同步键；客户端只消费 {@code cooldownUntil}
     *  （Jade 悬浮框倒计时），其余字段无客户端消费方） */
    public static ChipShopState get(net.minecraft.world.entity.LivingEntity holder) {
        return ModAttachments.CHIP_SHOP_STATE.get(holder);
    }

    public static void store(net.minecraft.world.entity.LivingEntity holder, ChipShopState state) {
        ModAttachments.CHIP_SHOP_STATE.set(holder, state);
    }

    /** 候选（解析成池内条目；未知 id 会被跳过 —— 对应「换过版本 / 条目被移除」的旧存档） */
    public List<ChipShopCatalog.Entry> entries() {
        List<ChipShopCatalog.Entry> list = new ArrayList<>(offers.size());
        for (String id : offers) {
            ChipShopCatalog.byId(id).ifPresent(list::add);
        }
        return list;
    }

    List<Optional<ChipShopCatalog.Entry>> visibleOffers(LivingEntity holder) {
        return ChipSchoolRules.visibleOffers(offers, CurioSlotUtil.equippedChipSchools(holder),
                ChipShopRoller.unavailableChipItems(holder), ChipResearch.permissions(holder));
    }

    Optional<ChipShopCatalog.Entry> visibleOffer(LivingEntity holder, int index) {
        if (index < 0 || index >= offers.size()) {
            return Optional.empty();
        }
        return visibleOffers(holder).get(index);
    }

    public Optional<ChipShopCatalog.Category> lastCategory() {
        return lastPickCategory.flatMap(ChipShopCatalog.Category::byKey);
    }

    /** 当前单价（三格同价，兑换券和折扣在实际报价时计算） */
    public int price() {
        return ChipShopCatalog.priceOf(purchasedCount);
    }

    /** 第 index 格候选（越界 / 空槽 ⇒ 空栈） */
    public ItemStack offerStack(int index) {
        return savedOffer(index).map(ChipShopCatalog.Entry::stack).orElse(ItemStack.EMPTY);
    }

    public int offerTier(int index) {
        return savedOffer(index).map(ChipShopCatalog.Entry::tier).orElse(0);
    }

    private Optional<ChipShopCatalog.Entry> savedOffer(int index) {
        return index < 0 || index >= offers.size() ? Optional.empty() : ChipShopCatalog.byId(offers.get(index));
    }

    public boolean initialized() {
        return !offers.isEmpty();
    }

    /**
     * 是否需要在开店时**免费补抽**（Q15 + G19 的唯一判定）：
     * ① 从未抽过 / 候选为空；② 候选里含**已拥有**筹码（含「收藏后又买到同款」的场景）；
     * ③ 候选引用了未知筹码 id（旧存档 / 条目被移除）。
     *
     * <p>⚠️ 只按「候选本身」判断，**不因池不够造成的尾部空槽重抽** —— 否则池少时每次进店都会重掷，
     * 与「未购买退出候选不变」冲突。
     *
     * <p>⚠️ **已删除「骰子签名变化即重抽」的比对** —— 换装备 / 换骰子 / 升星
     * 都不得再免费刷新（旧比对让换一次骰子就等于白送一批候选）。{@code rolledDiceKey} 仅作诊断留痕。
     */
    public boolean needsReroll(net.minecraft.world.entity.LivingEntity player) {
        List<ChipShopCatalog.Entry> list = entries();
        if (list.isEmpty()) {
            return true;
        }
        // An empty ID preserves a slot that could not be refilled. Unknown nonempty IDs invalidate the page.
        if (list.size() != offers.stream().filter(id -> !id.isEmpty()).count()) {
            return true;
        }
        var unavailable = ChipShopRoller.unavailableChipItems(player);
        int permissions = ChipResearch.permissions(player);
        return list.stream().anyMatch(entry -> unavailable.contains(entry.item())
                && !ChipResearch.locked(permissions, entry.item()));
    }

    /** 用新掷出的候选替换当前候选（长度可变：池不够时尾部留空） */
    public ChipShopState withOffers(List<ChipShopCatalog.Entry> picked, String diceKey) {
        List<String> ids = new ArrayList<>(picked.size());
        for (ChipShopCatalog.Entry entry : picked) {
            ids.add(entry.id());
        }
        return withOfferIds(ids, diceKey);
    }

    ChipShopState withOfferIds(List<String> ids, String diceKey) {
        return new ChipShopState(List.copyOf(ids), lastPickCategory, purchasedCount, refreshesLeft, regenAnchor,
                cooldownUntil, lastBlankInsertAt, diceKey, clearanceDiscount, vouchers, recurrence);
    }

    /** 成交时记录类别。兑换券优先使用，大甩卖折扣留到下一次星币购买。 */
    public ChipShopState withPurchased(ChipShopCatalog.Category category) {
        boolean useVoucher = vouchers > 0;
        return new ChipShopState(offers,
                category == null ? lastPickCategory : Optional.of(category.key()),
                useVoucher ? purchasedCount : purchasedCount + 1, refreshesLeft, regenAnchor, cooldownUntil,
                lastBlankInsertAt, rolledDiceKey, useVoucher && clearanceDiscount,
                useVoucher ? vouchers - 1 : 0, recurrence);
    }

    public ChipShopState withVouchersGranted(int count) {
        if (count <= 0) return this;
        int balance = (int) Math.min(Integer.MAX_VALUE, (long) vouchers + count);
        return new ChipShopState(offers, lastPickCategory, purchasedCount, refreshesLeft, regenAnchor,
                cooldownUntil, lastBlankInsertAt, rolledDiceKey, clearanceDiscount, balance, recurrence);
    }

    public ChipShopState withRecurrence(RecurrenceProgress progress) {
        return new ChipShopState(offers, lastPickCategory, purchasedCount, refreshesLeft, regenAnchor,
                cooldownUntil, lastBlankInsertAt, rolledDiceKey, clearanceDiscount, vouchers, progress);
    }

    /** 保存刷新余额与锚点。立牌奖励可能使余额超过普通发放上限。 */
    public ChipShopState withRefreshes(int left, long anchor) {
        return new ChipShopState(offers, lastPickCategory, purchasedCount,
                Math.max(0, left), anchor, cooldownUntil, lastBlankInsertAt, rolledDiceKey, clearanceDiscount, vouchers, recurrence);
    }

    /** 普通奖励发放一次刷新；达到上限时保留现有余额。 */
    public ChipShopState withRefreshGranted() {
        return withRefreshes(cappedGrantBalance(), regenAnchor);
    }

    public ChipShopState withDiceStarUpgradeRefreshes(Player player) {
        return withRefreshGranted().withUpgradeRefreshesGranted(SignLevelUpgrade.shopRefreshesForDiceUpgrade(player));
    }

    /** 立牌等级奖励直接加入余额，使用相同的存档字段。 */
    public ChipShopState withUpgradeRefreshesGranted(int count) {
        if (count <= 0) return this;
        return withRefreshes(bonusRefreshBalance(count), regenAnchor);
    }

    /** 大甩卖额外发放一次刷新，并保留下次成功购买时使用的折扣。 */
    public ChipShopState withClearanceReward() {
        return new ChipShopState(offers, lastPickCategory, purchasedCount, bonusRefreshBalance(1), regenAnchor,
                cooldownUntil, lastBlankInsertAt, rolledDiceKey, true, vouchers, recurrence);
    }

    private int bonusRefreshBalance(int count) {
        return (int) Math.min(Integer.MAX_VALUE, (long) Math.max(0, refreshesLeft) + count);
    }

    private int cappedGrantBalance() {
        return refreshesLeft >= ChipShopCatalog.REFRESH_MAX ? refreshesLeft : Math.max(0, refreshesLeft + 1);
    }

    /**
     * 写购买冷却截止时刻（世界 gameTime；<b>0 = 无冷却</b>）。
     *
     * <p>购买成功后由 {@link ChipShopMenu#handleBuy} 置为 {@code now + BUY_COOLDOWN_TICKS}（5:00）——
     * 冷却期内 {@link ChipShopOpener#open} 直接拒绝开店（需求 4）。
     */
    public ChipShopState withCooldown(long until) {
        return new ChipShopState(offers, lastPickCategory, purchasedCount, refreshesLeft, regenAnchor, until,
                lastBlankInsertAt, rolledDiceKey, clearanceDiscount, vouchers, recurrence);
    }

    /** 是否处于购买冷却中（{@code now} = 当前世界 gameTime；{@code cooldownUntil == 0} ⇒ 永不冷却） */
    public boolean inCooldown(long now) {
        return cooldownUntil > now;
    }

    /** 投入空白筹码时按普通上限发放一次刷新，同时清除购买冷却并记录投入时刻。 */
    public ChipShopState withBlankInsert(long now) {
        return new ChipShopState(offers, lastPickCategory, purchasedCount,
                cappedGrantBalance(), regenAnchor, 0L, now, rolledDiceKey, clearanceDiscount, vouchers, recurrence);
    }

    /** 机器行 / 取证用：候选的稳定摘要（同一批任意次读到相同值） */
    public String offersKey() {
        return offers.isEmpty() ? "-" : String.join("+", offers);
    }
}
