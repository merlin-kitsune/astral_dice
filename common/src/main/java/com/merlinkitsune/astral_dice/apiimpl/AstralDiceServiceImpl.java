package com.merlinkitsune.astral_dice.apiimpl;

import com.merlinkitsune.astral_dice.choice.CardChoiceManager;
import com.merlinkitsune.astral_dice.combat.DiceCombatParticipants;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.event.AstralEventRegistry;
import com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem;
import com.merlinkitsune.astral_dice.item.card.CardItem;
import com.merlinkitsune.astral_dice.item.card.CardUseService;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.dice.DiceTierRegistry;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.astral_dice.target.TargetSelectionManager;
import com.merlinkitsune.starengine.api.astral.choice.CardChoiceType;
import com.merlinkitsune.starengine.api.astral.combat.AttackPowerModifier;
import com.merlinkitsune.starengine.api.astral.combat.CombatResolutionListener;
import com.merlinkitsune.starengine.api.astral.combat.CombatResolutionListeners;
import com.merlinkitsune.starengine.api.astral.combat.CombatStat;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatHandle;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatHook;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatHooks;
import com.merlinkitsune.starengine.api.astral.combat.CombatStatStage;
import com.merlinkitsune.starengine.api.astral.combat.DamageCategory;
import com.merlinkitsune.starengine.api.astral.combat.DefensePowerModifier;
import com.merlinkitsune.starengine.api.astral.combat.DiceCombatFactor;
import com.merlinkitsune.starengine.api.astral.combat.ExtraDamageModifier;
import com.merlinkitsune.starengine.api.astral.combat.SpellDamageMatcher;
import com.merlinkitsune.starengine.api.astral.combat.SpellDamageModifier;
import com.merlinkitsune.starengine.api.astral.combat.VictimDamageModifier;
import com.merlinkitsune.starengine.api.astral.data.DiceLoadout;
import com.merlinkitsune.starengine.api.astral.data.DiceTierView;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatform;
import com.merlinkitsune.starengine.api.astral.playerlike.PlayerLikeCapability;
import com.merlinkitsune.starengine.api.astral.playerlike.PlayerLikeHandler;
import com.merlinkitsune.starengine.api.astral.playerlike.PlayerLikeWallet;
import com.merlinkitsune.starengine.api.astral.shop.ChipShopRollSettings;
import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.starengine.api.combat.damage.DamageHook;
import com.merlinkitsune.starengine.api.combat.damage.DamageHooks;
import com.merlinkitsune.starengine.api.combat.damage.DamagePhase;
import com.merlinkitsune.starengine.api.combat.damage.HookHandle;
import com.merlinkitsune.starengine.api.content.chip.ChipCategory;
import com.merlinkitsune.starengine.api.content.chip.ChipDescriptor;
import com.merlinkitsune.starengine.api.content.chip.ChipSchool;
import com.merlinkitsune.starengine.api.content.chip.Chips;
import com.merlinkitsune.starengine.api.content.sign.SignDescriptor;
import com.merlinkitsune.starengine.api.content.sign.Signs;
import com.merlinkitsune.starengine.api.economy.EntityWallet;
import com.merlinkitsune.starengine.api.economy.WalletRegistry;
import com.merlinkitsune.starengine.api.event.core.EventResult;
import com.merlinkitsune.starengine.api.target.TargetType;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.merlinkitsune.starengine.api.astral.AstralDiceService;
/**
 * Astral Dice 门面的唯一实现：原 `api.AstralDiceApi` 的方法体原样迁入，仅把静态方法改为实例方法。
 *
 * <p>由三线 `AstralDiceMod` 在平台安装之后调用 `AstralDiceApi.install`。
 **/
public final class AstralDiceServiceImpl implements AstralDiceService {


    private static final Logger LOGGER = LoggerFactory.getLogger(AstralDiceServiceImpl.class);
    private volatile ChipShopRollSettings chipShopRollSettings = ChipShopRollSettings.DEFAULT;

    @Override
    public com.merlinkitsune.starengine.api.astral.PackAccess pack() {
        return PackService.INSTANCE;
    }

    @Override
    public boolean supportsCompanionsAndResearch() { return true; }

    @Override
    public void registerResearchProject(com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Project project) {
        com.merlinkitsune.astral_dice.research.AddonResearch.INSTANCE.register(project);
    }

    @Override
    public com.merlinkitsune.starengine.api.astral.ResearchAccess research() {
        return com.merlinkitsune.astral_dice.research.ResearchService.INSTANCE;
    }

    @Override
    public com.merlinkitsune.starengine.api.astral.EntityActions entityActions() {
        return EntityActionService.INSTANCE;
    }

    @Override
    public com.merlinkitsune.starengine.api.astral.CompanionResources companionResources() {
        return CompanionResourceService.INSTANCE;
    }

    @Override
    public com.merlinkitsune.starengine.api.astral.GlobalEventAccess globalEvents() {
        return com.merlinkitsune.astral_dice.event.GlobalEventService.INSTANCE;
    }

    public AstralDiceServiceImpl() {
    }

    // ---------------------------------------------------------------- 骰面阶级

    /**
     * 注册一个骰子阶层并绑定实际物品，返回只读视图：这是附属新增可玩骰子的推荐入口。
     *
     * <p>同时写入主模组 {@link DiceTierRegistry}（筹码栏 / 卡牌栏 / 星愿铁砧识别）。
     * {@code chipSlots} 返回该星级下的**绝对筹码格数**，不是每级增量。
     */
    @Override
    public DiceTierView registerDiceTierView(
            String id, Supplier<Item> item, int cardSlots, IntUnaryOperator chipSlots) {
        var tier = new com.merlinkitsune.astral_dice.item.dice.DiceTier(
                id, Objects.requireNonNull(item, "item"), chipSlots, cardSlots);
        DiceTierView view = viewOf(tier);
        DiceTierRegistry.register(tier);
        return view;
    }

    private static DiceTierView viewOf(com.merlinkitsune.astral_dice.item.dice.DiceTier tier) {
        return new DiceTierView(tier.id(), tier.cardSlots(), PackParameters.slots(tier));
    }

    /** 按 id 取可玩骰子的只读视图;未注册返回 {@code null}。 */
    @Override
    public DiceTierView diceTierView(String id) {
        com.merlinkitsune.astral_dice.item.dice.DiceTier tier = DiceTierRegistry.get(id);
        return tier == null ? null : viewOf(tier);
    }

    /** 全部已注册可玩骰子的只读视图(快照,不受后续注册影响)。 */
    @Override
    public List<DiceTierView> diceTierViews() {
        return DiceTierRegistry.all().stream()
                .map(AstralDiceServiceImpl::viewOf)
                .toList();
    }

    // ------------------------------------------------------------------ 立牌

    /** 注册一个立牌描述符。库侧只接受已构造好的描述符,故这里代为构造。 */
    @Override
    public SignDescriptor registerSign(String id, String school, int activeCooldownTicks) {
        return Signs.register(new SignDescriptor(id, school, activeCooldownTicks));
    }

    /** 按 id 取立牌描述符;不存在返回 {@code null}。 */
    @Override
    public SignDescriptor sign(String id) {
        return PackParameters.sign(Signs.get(id));
    }

    // ------------------------------------------------------------------ 筹码

    /** 注册一个筹码描述符。库侧只接受已构造好的描述符,故这里代为构造。 */
    @Override
    public ChipDescriptor registerChip(String id, ChipSchool school, ChipCategory category,
                                              int price, int weight) {
        return Chips.register(new ChipDescriptor(id, school, category, price, weight));
    }

    /** 按 id 取筹码描述符;不存在返回 {@code null}。 */
    @Override
    public ChipDescriptor chip(String id) {
        return Chips.get(id);
    }

    // ------------------------------------------------------------------ 钱包

    @Override
    public ChipShopRollSettings chipShopRollSettings() {
        return chipShopRollSettings;
    }

    @Override
    public void setChipShopRollSettings(ChipShopRollSettings settings) {
        chipShopRollSettings = Objects.requireNonNull(settings, "settings");
    }

    // ------------------------------------------------------------------ 钱包
    /** 注册一个实体钱包:匹配谓词命中时由库侧钱包表解析到该钱包。 */
    @Override
    public void registerWallet(String id, Predicate<LivingEntity> matches, EntityWallet wallet) {
        WalletRegistry.register(id, matches, wallet);
    }

    // -------------------------------------------------------------- 伤害钩子

    /** 注册一个伤害钩子,返回的句柄可用于注销。 */
    @Override
    public HookHandle registerDamageHook(DamagePhase phase, int priority, DamageHook hook) {
        return DamageHooks.register(phase, priority, hook);
    }

    // ------------------------------------------------------------------ 查询

    /** 全部已注册立牌（库侧快照）。 */
    @Override
    public List<SignDescriptor> signs() {
        return Signs.all().stream().map(PackParameters::sign).toList();
    }

    /** 全部已注册筹码（库侧快照）。 */
    @Override
    public List<ChipDescriptor> chips() {
        return Chips.all();
    }

    /** 全部立牌 id。 */
    @Override
    public List<String> signIds() {
        return Signs.all().stream().map(SignDescriptor::id).toList();
    }

    /** 全部筹码 id。 */
    @Override
    public List<String> chipIds() {
        return Chips.all().stream().map(ChipDescriptor::id).toList();
    }

    /** 全部可玩骰面阶级 id（与 {@link #diceTierViews()} 同源）。 */
    @Override
    public List<String> diceTierIds() {
        return DiceTierRegistry.all().stream().map(tier -> tier.id()).toList();
    }

    /** 内容注册表是否已冻结。 */
    @Override
    public boolean isContentFrozen() {
        return Signs.isFrozen() && Chips.isFrozen() && DiceTierRegistry.isFrozen()
                && com.merlinkitsune.astral_dice.research.AddonResearch.INSTANCE.isFrozen()
                && com.merlinkitsune.astral_dice.shop.AddonChipRegistry.isFrozen()
                && com.merlinkitsune.astral_dice.shop.AddonCardShopRegistry.isFrozen()
                && com.merlinkitsune.astral_dice.item.card.AddonCardRegistry.isFrozen()
                && com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.isFrozen()
                && com.merlinkitsune.astral_dice.screen.AddonAnvilRegistry.isFrozen()
                && com.merlinkitsune.astral_dice.client.guide.AddonGuideRegistry.INSTANCE.isFrozen();
    }

    // ------------------------------------------------------------------ 钱包读写的便捷入口

    /** 该实体当前是否存在可用钱包。 */
    @Override
    public boolean walletAvailable(LivingEntity entity) {
        return resolveWallet(entity) != null;
    }

    /** 该实体钱包余额；没有钱包时返回 0。 */
    @Override
    public long walletBalance(LivingEntity entity) {
        EntityWallet wallet = resolveWallet(entity);
        return wallet == null ? 0L : wallet.balance(entity);
    }

    /** 该实体钱包余额是否不少于 {@code amount}（{@code amount < 0} 返回 false）。 */
    @Override
    public boolean walletHasBalance(LivingEntity entity, long amount) {
        if (amount < 0) {
            return false;
        }
        EntityWallet wallet = resolveWallet(entity);
        return wallet != null && wallet.balance(entity) >= amount;
    }

    /** 向该实体钱包存入（服务端）；金额必须为正，失败返回 false。 */
    @Override
    public boolean walletDeposit(LivingEntity entity, long amount) {
        requireServer("walletDeposit", entity);
        if (amount <= 0) {
            return false;
        }
        EntityWallet wallet = resolveWallet(entity);
        return wallet != null && wallet.deposit(entity, amount);
    }

    /** 从该实体钱包取出（服务端）；金额必须为正，失败返回 false。 */
    @Override
    public boolean walletWithdraw(LivingEntity entity, long amount) {
        requireServer("walletWithdraw", entity);
        if (amount <= 0) {
            return false;
        }
        EntityWallet wallet = resolveWallet(entity);
        return wallet != null && wallet.withdraw(entity, amount);
    }

    /**
     * 钱包转账：先取出、再存入，存入失败时尽力退回。
     *
     * <p>库侧没有原子转账原语，因此这是**尽力而为**的两步操作；退回也失败时只记录日志并返回 false。
     */
    @Override
    public boolean walletTransfer(LivingEntity from, LivingEntity to, long amount) {
        requireServer("walletTransfer", from);
        if (from == null || to == null || from.getUUID().equals(to.getUUID()) || amount <= 0) {
            return false;
        }
        requireServer("walletTransfer", to);
        EntityWallet fromWallet = resolveWallet(from);
        EntityWallet toWallet = resolveWallet(to);
        if (fromWallet == null || toWallet == null || !fromWallet.withdraw(from, amount)) {
            return false;
        }
        if (toWallet.deposit(to, amount)) {
            if (from instanceof ServerPlayer sender && to instanceof ServerPlayer recipient) {
                PackService.emit(com.merlinkitsune.starengine.api.astral.PackAccess.Kind.COIN_TRANSFERRED,
                        sender, recipient, "wallet", amount);
            }
            return true;
        }
        if (!fromWallet.deposit(from, amount)) {
            LOGGER.error("Wallet transfer refund failed: amount={}, from={}, to={}", amount, from, to);
        }
        return false;
    }

    private static EntityWallet resolveWallet(LivingEntity entity) {
        EntityWallet wallet = entity == null ? null : WalletRegistry.resolve(entity);
        return entity instanceof Player && wallet != null && !wallet.isAvailable(entity) ? null : wallet;
    }

    // -------------------------------------------------------------- 伤害分类

    @Override
    public DamageCategory damageCategory(DamageSource source) {
        return DamageRuleRegistry.sourceCategory(source).apiCategory();
    }

    @Override
    public DamageCategory damageCategory(DamageSource source, LivingEntity target) {
        return DamageRuleRegistry.hitCategory(source, target).apiCategory();
    }

    /**
     * 注册只对某个大类生效的伤害钩子。
     *
     * <p>底层仍使用 StarEngine 的 {@link DamageHooks}：类别不匹配时返回 {@link EventResult#PASS}，
     * 不打断同阶段其它钩子。
     */
    @Override
    public HookHandle registerDamageHook(DamageCategory category, DamagePhase phase, int priority,
                                                DamageHook hook) {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(hook, "hook");
        return DamageHooks.register(phase, priority, context -> {
            if (context == null) return EventResult.PASS;
            DamageCategory actual = DamageRuleRegistry.hitCategory(context.source(), context.entity()).apiCategory();
            return category == actual ? hook.onDamage(context) : EventResult.PASS;
        });
    }

    // -------------------------------------------------------------- 骰战属性

    /** 注册骰战属性钩子。 */
    @Override
    public CombatStatHandle registerCombatStatHook(CombatStat stat, CombatStatStage stage, int priority,
                                                         CombatStatHook hook) {
        return CombatStatHooks.register(stat, stage, priority, hook);
    }

    // ---------------------------------------------------------------- 类玩家生物

    /**
     * 注册一个类玩家生物处理器（`id` 形如 `namespace:path`）。
     *
     * <p>注册后选牌 / 发牌 / 立牌受赠等走 {@code PlayerLikeTargets} 的主流程都会把它当玩家对待。
     * 玩家本身恒为类玩家，不需要注册。
     */
    @Override
    public void registerPlayerLike(String id, PlayerLikeHandler handler) {
        Objects.requireNonNull(id, "id");
        int colon = id.indexOf(':');
        if (colon <= 0 || colon == id.length() - 1) {
            throw new IllegalArgumentException("Player-like id must be namespace:path, got: " + id);
        }
        registerPlayerLike(id.substring(0, colon), id.substring(colon + 1), handler);
    }

    /** 按 namespace / path 两段注册（26.1.2 线标识符类型已分家，故门面只收两段字符串）。 */
    @Override
    public void registerPlayerLike(String namespace, String path, PlayerLikeHandler handler) {
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(handler, "handler");
        requirePlatform("registerPlayerLike").registerPlayerLike(namespace, path, handler);
    }

    /** 该实体是否被当作类玩家（玩家恒为 {@code true}）。 */
    @Override
    public boolean isPlayerLike(LivingEntity entity) {
        return entity != null && PlayerLikeTargets.isPlayerLike(entity);
    }

    /** 选择器能否选中该目标（与游戏内选牌口径一致）。 */
    @Override
    public boolean matchesPlayerSelection(TargetType type, Player selector, LivingEntity target) {
        return type != null && selector != null && target != null
                && PlayerLikeTargets.matchesSelection(type, selector, target);
    }

    /**
     * 能力位查询。
     *
     * <p>{@code SIGNS} / {@code CHIPS} 走内部注册表；{@code WALLET} 看门面钱包表是否已注册且可用；
     * 玩家三项恒真。
     */
    @Override
    public boolean supportsPlayerLikeCapability(LivingEntity entity, PlayerLikeCapability capability) {
        if (entity == null || capability == null) {
            return false;
        }
        if (entity instanceof Player) {
            return true;
        }
        if (capability == PlayerLikeCapability.WALLET) {
            return isPlayerLikeWalletAvailable(entity);
        }
        PlayerLikeTargets.Capability internal = capability == PlayerLikeCapability.SIGNS
                ? PlayerLikeTargets.Capability.SIGNS
                : PlayerLikeTargets.Capability.CHIPS;
        return PlayerLikeTargets.supports(entity, internal);
    }

    /**
     * 把卡牌发给类玩家目标（玩家走原版发牌路径）。
     *
     * <p>{@code giver} 允许 {@code null}：类玩家实体（女仆 / 召唤物等）本身无法充当
     * {@link ServerPlayer}，它们发牌时按「发牌者未知」处理 —— 卡牌照常交付，只是不结算
     * 依赖发牌者身份的被动（蛟龙「湖沼之王」等）。这与
     * {@code VitaminPillChipItem#giveCard(Player, Player, ItemStack)} 对 {@code null}
     * 的既有约定一致，也是附属「女仆发牌给玩家」这条路的前提。
     */
    @Override
    public boolean giveCardTo(ServerPlayer giver, LivingEntity receiver, ItemStack card) {
        requireServer("giveCardTo", receiver);
        return receiver != null && card != null
                && PlayerLikeTargets.giveCard(giver, receiver, card);
    }

    /**
     * 给目标发一件物品（服务端）：玩家走中央漏斗（星币入钱包 → 进包 → 掉地），
     * 类玩家生物走其注册 handler。
     *
     * <p>两类接收方同口径：{@code true} = 已交付；{@code false} 只表示接收方不是类玩家目标
     * （或调用发生在客户端），此时调用方自行处理（掉落 / 提示）。玩家分支恒 {@code true}，
     * 背包满会在漏斗内就地掉地，不会静默丢失。
     */
    @Override
    public boolean giveItemTo(LivingEntity receiver, ItemStack stack) {
        requireServer("giveItemTo", receiver);
        return receiver != null && stack != null && PlayerLikeTargets.giveItem(receiver, stack);
    }

    // ---------------------------------------------------------------- 骰子与立牌查询

    @Override
    public java.util.OptionalInt defensePowerBeforeRolls(LivingEntity target) {
        if (target == null) return java.util.OptionalInt.empty();
        return java.util.OptionalInt.of(
                com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.defensePowerBeforeRolls(target));
    }

    @Override
    public boolean supportsEquipmentSources() { return true; }

    @Override
    public com.merlinkitsune.starengine.api.astral.EquipmentAccess equipment() {
        return com.merlinkitsune.astral_dice.item.CompanionEquipment.INSTANCE;
    }

    /** 是否是可装备的骰子物品。 */
    @Override
    public boolean isDiceItem(ItemStack stack) {
        return stack != null && DiceCurioItem.isDiceItem(stack);
    }

    /** 是否是卡牌（战斗牌 {@code CardItem} 或效果牌 {@code BaseEffectCardItem}）。 */
    @Override
    public boolean isCardItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.getItem() instanceof CardItem || stack.getItem() instanceof BaseEffectCardItem;
    }

    /** 骰子星级；非骰子返回 0。 */
    @Override
    public int diceStarLevel(ItemStack stack) {
        return stack == null ? 0 : DiceCurioItem.configStarLevel(stack);
    }

    /** 骰子提供的卡牌格数；非骰子返回 0。 */
    @Override
    public int diceCardSlots(ItemStack stack) {
        return stack == null ? 0 : DiceCurioItem.getCardSlots(stack);
    }

    /** 骰子提供的筹码格数（不含立牌加成）；非骰子或未登记骰子返回 0。 */
    @Override
    public int diceChipSlots(ItemStack stack) {
        return stack == null ? 0 : DiceCurioItem.chipSlots(stack);
    }

    /**
     * 该物品是否是**已登记骰阶**的骰子。
     *
     * <p>与 {@link #isDiceItem(ItemStack)} 的差别只在语义：本方法走骰阶注册表
     * （{@code DiceTierRegistry}），附属注册的骰子同样为 {@code true}。
     * 凡是「按骰子展示 tooltip / 判定骰子专属逻辑」的地方都应该用它，
     * 不要再硬编码自家骰子物品清单。
     */
    @Override
    public boolean hasDiceTier(ItemStack stack) {
        return stack != null && !stack.isEmpty() && DiceTierRegistry.isDice(stack);
    }

    // ---------------------------------------------------------------- 卡牌栏（骰子负载）

    /**
     * 读取一件骰子的卡牌栏快照（只读）。
     *
     * <p>装配会销毁卡牌物品栈，卡牌栏真值只在骰子的 {@code WeaponEnhancement} 组件里；
     * 想要物品请调用 {@link #unequipAllCards(ItemStack, LivingEntity)}。
     * 非骰子 / 空栈返回 {@link DiceLoadout#EMPTY}。
     */
    @Override
    public DiceLoadout diceLoadout(ItemStack dice) {
        return DiceCardLoadout.read(dice);
    }

    /**
     * 把一张卡牌装进骰子的卡牌栏（服务端；语义与卡牌界面逐行等价）。
     *
     * <p>成功时**不**扣卡牌栈 —— 门面只改骰子数据，由调用方自行扣减
     * （界面里就是「装了就没了」）。失败原因包括：不是骰子、不是战斗牌、
     * 该侧卡牌位已满、该侧费用超限。
     *
     * @param owner 费用折扣判定对象（护法立牌「名刀」等）；{@code null} = 无主宿主，
     *              按基础费用计算，且不推送教主立牌的装备钩子
     */
    @Override
    public boolean equipCard(ItemStack dice, ItemStack card, Player owner) {
        return DiceCardLoadout.equip(dice, card, owner);
    }

    /** 只判断装得下与否，不写入骰子。 */
    @Override
    public boolean canEquipCard(ItemStack dice, ItemStack card, Player owner) {
        return DiceCardLoadout.canEquip(dice, card, owner);
    }

    /**
     * 卸下骰子卡牌栏里的全部卡牌并还原成物品栈交还宿主（服务端）。
     *
     * <p>玩家走原版归还逻辑（进包，满包掉地）；其他类玩家宿主走 {@link #giveItemTo}，
     * 再退化为原地掉落。临时牌统一保留临时标记与原持有者（受女王特权时长与自毁巡查约束）。
     *
     * @return 实际归还张数
     */
    @Override
    public int unequipAllCards(ItemStack dice, LivingEntity holder) {
        return DiceCardLoadout.unequipAll(dice, holder);
    }

    /**
     * 让任意实体使用一张卡牌（服务端；玩家与原版 {@code ItemStack#use} 同一管线）。
     *
     * <p>实体请求默认自用。指定其他目标或方块面时使用 entityActions()。
     */
    @Override
    public boolean useCardOn(LivingEntity user, ItemStack card) {
        if (user == null || card == null || card.isEmpty()) return false;
        if (user.level().isClientSide()) return false;
        return CardUseService.useCardFor(user, card);
    }

    /**
     * 为玩家打开卡牌栏（服务端）；未佩戴骰子时推送 actionbar 提示并返回 false。
     *
     * <p>客户端调用会抛 {@link IllegalStateException}；界面 id / 骰子槽解析由平台层决定。
     */
    @Override
    public boolean openCardInventory(ServerPlayer player) {
        requireServer("openCardInventory", player);
        return player != null && requirePlatform("openCardInventory").openCardInventory(player);
    }

    /** 实体装备变化后刷新筹码格数（类玩家宿主必须由附属在换装时调用）。 */
    @Override
    public void refreshDiceChipSlots(LivingEntity holder) {
        requireServer("refreshDiceChipSlots", holder);
        if (holder != null) {
            DiceCurioItem.refreshChipSlotCountForEntity(holder);
        }
    }

    /** 是否是立牌物品。 */
    @Override
    public boolean isSignItem(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof BaseSignItem
                || com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.isAddonSign(stack));
    }

    /**
     * 激活一件立牌（非玩家宿主的主动技能入口）。
     *
     * <p>玩家宿主请直接走立牌自身的玩家流程；本方法对玩家恒返回 {@code false}（与三条线语义一致）。
     * 兼容无目标入口，按实际装备、目标和冷却重新检查。
     */
    @Override
    public boolean activateSign(ItemStack stack, LivingEntity holder) {
        return EntityActionService.INSTANCE.legacySign(holder, stack);
    }

    // ---------------------------------------------------------------- 骰子祝福

    /** 实体身上是否有"骰子祝福"（三线效果注册器类型不同，经平台层判定）。 */
    @Override
    public boolean hasDiceBlessing(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        AstralDicePlatform target = platform();
        return target != null && target.hasDiceBlessing(entity);
    }

    // ---------------------------------------------------------------- 骰战参与者

    /** 注册额外攻击方（骰战参与者）。`owner` 只用于日志溯源。 */
    @Override
    public void registerDiceCombatParticipant(String owner, Predicate<LivingEntity> predicate) {
        DiceCombatParticipants.registerExtraAttacker(owner, predicate);
    }

    /** 该实体是否已被登记为骰战参与者。 */
    @Override
    public boolean isDiceCombatParticipant(LivingEntity entity) {
        if (entity == null) return false;
        AstralDicePlatform platform = platform();
        return (platform != null && platform.isTaggedDiceCombatant(entity)) || DiceCombatParticipants.isParticipant(entity);
    }

    /** 清空参与者登记（仅测试用）。 */
    @Override
    public void clearDiceCombatParticipantsForTests() {
        DiceCombatParticipants.clearForTests();
    }

    // ---------------------------------------------------------------- 类玩家钱包

    /** 门面自持的类玩家钱包表；与 StarEngine 的玩家账户表是两回事。 */
    private static final List<PlayerLikeWalletBinding> PLAYER_LIKE_WALLETS = new CopyOnWriteArrayList<>();

    private record PlayerLikeWalletBinding(String id, Predicate<LivingEntity> matches, PlayerLikeWallet wallet) {
    }

    /**
     * 注册类玩家生物的钱包（同一 `id` 重复注册时后者覆盖）。
     *
     * <p>玩家不需要注册：玩家账户走 {@link #walletBalance} 一族。本表只影响非玩家宿主，
     * 游戏内的钱包解析在内部绑定未命中后会回落到这里（neo-1.21.1 / forge-1.20.1 / neo-26.1.2）。
     */
    @Override
    public void registerPlayerLikeWallet(String id, Predicate<LivingEntity> matches, PlayerLikeWallet wallet) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(matches, "matches");
        Objects.requireNonNull(wallet, "wallet");
        synchronized (PLAYER_LIKE_WALLETS) {
            PLAYER_LIKE_WALLETS.removeIf(binding -> binding.id().equals(id));
            PLAYER_LIKE_WALLETS.add(new PlayerLikeWalletBinding(id, matches, wallet));
        }
        LOGGER.info("AP_PLAYER_LIKE_WALLET_API: registered id={}", id);
    }

    /** 解析类玩家生物的钱包；没有注册返回 {@code null}（玩家请用 {@link #walletBalance}）。 */
    @Override
    public PlayerLikeWallet playerLikeWallet(LivingEntity holder) {
        if (holder == null) {
            return null;
        }
        for (PlayerLikeWalletBinding binding : PLAYER_LIKE_WALLETS) {
            try {
                if (binding.matches().test(holder)) {
                    return binding.wallet();
                }
            } catch (RuntimeException e) {
                LOGGER.debug("Player-like wallet matcher failed: id={}, error={}", binding.id(), e.toString());
            }
        }
        return null;
    }

    /** 类玩家钱包是否可用。 */
    @Override
    public boolean isPlayerLikeWalletAvailable(LivingEntity holder) {
        PlayerLikeWallet wallet = playerLikeWallet(holder);
        return wallet != null && wallet.isAvailable(holder);
    }

    /** 类玩家生物余额；无钱包返回 0。 */
    @Override
    public long playerLikeWalletBalance(LivingEntity holder) {
        PlayerLikeWallet wallet = playerLikeWallet(holder);
        return wallet == null ? 0L : Math.max(0L, wallet.balance(holder));
    }

    /** 类玩家生物扣款；余额不足 / 无钱包返回 {@code false} 且无副作用。 */
    @Override
    public boolean playerLikeWalletWithdraw(LivingEntity holder, int amount) {
        requireServer("playerLikeWalletWithdraw", holder);
        if (amount <= 0) {
            return false;
        }
        PlayerLikeWallet wallet = playerLikeWallet(holder);
        return wallet != null && wallet.isAvailable(holder) && wallet.withdraw(holder, amount);
    }

    /** 类玩家生物退款；默认钱包不支持时返回 {@code false}。 */
    @Override
    public boolean playerLikeWalletDeposit(LivingEntity holder, int amount) {
        requireServer("playerLikeWalletDeposit", holder);
        if (amount <= 0) {
            return false;
        }
        PlayerLikeWallet wallet = playerLikeWallet(holder);
        return wallet != null && wallet.deposit(holder, amount);
    }

    // ---------------------------------------------------------------- 敌对目标探针

    /** 门面持有的复合敌对探针表：库侧探针只允许一个，故由门面聚合后再一次性装给库。 */
    private static final List<Predicate<Entity>> HOSTILE_PROBES = new CopyOnWriteArrayList<>();
    private static volatile boolean hostileProbeInstalled;

    /**
     * 注册"额外敌对目标"探针（可多次注册，按注册顺序短路）。
     *
     * <p>直接调库的 {@code HostileTargets.installExtraHostileProbe} 是后装覆盖；本门面只装一次复合探针，
     * 之后所有注册都在复合探针内部聚合，互不顶掉。
     *
     * @return 复合探针是否已装到库上
     */
    @Override
    public boolean registerHostileProbe(Predicate<Entity> probe) {
        if (probe == null) {
            return false;
        }
        HOSTILE_PROBES.add(probe);
        return ensureHostileProbeInstalled();
    }

    /** 该目标是否敌对（含门面注册的额外探针）。 */
    @Override
    public boolean isHostileTarget(Entity target) {
        return target != null && HostileTargets.isHostile(target);
    }

    /** 该目标是否对指定观察者敌对（含"曾主动攻击观察者的玩家"口径）。 */
    @Override
    public boolean isHostileTarget(Entity viewer, Entity target) {
        return viewer != null && target != null && HostileTargets.isHostile(viewer, target);
    }

    private static boolean ensureHostileProbeInstalled() {
        if (hostileProbeInstalled) {
            return true;
        }
        synchronized (AstralDiceServiceImpl.class) {
            if (hostileProbeInstalled) {
                return true;
            }
            try {
                HostileTargets.installExtraHostileProbe(AstralDiceServiceImpl::anyHostileProbe);
                hostileProbeInstalled = true;
            } catch (RuntimeException e) {
                LOGGER.warn("Failed to install composite hostile probe", e);
            }
            return hostileProbeInstalled;
        }
    }

    private static boolean anyHostileProbe(Entity target) {
        for (Predicate<Entity> probe : HOSTILE_PROBES) {
            try {
                if (probe.test(target)) {
                    return true;
                }
            } catch (RuntimeException e) {
                LOGGER.debug("Hostile probe failed: {}", e.toString());
            }
        }
        return false;
    }

    private static void requireServer(String operation, Entity holder) {
        if (holder != null && holder.level().isClientSide()) {
            throw new IllegalStateException("AstralDiceApi." + operation + " is server-side only");
        }
    }

    private static AstralDicePlatform requirePlatform(String operation) {
        AstralDicePlatform target = AstralDicePlatforms.get();
        if (target == null) {
            throw new IllegalStateException(operation
                    + " requires the Astral Dice platform to be installed; call it after mod construction.");
        }
        return target;
    }

    // --------------------------------------------------------------- 战斗注册口（B2）

    /**
     * 注册骰战攻击力修饰器：按注册顺序依次作用于攻击力。
     *
     * <p>请只在初始化阶段调用（内容冻结 / 战斗开始之前）。内部注册表不是线程安全的，
     * 运行期注册可能被并发遍历而漏算。
     */
    @Override
    public void registerAttackModifier(AttackPowerModifier modifier) {
        if (modifier == null) {
            return;
        }
        requirePlatform("registerAttackModifier").registerAttackModifier(modifier);
        LOGGER.info("AP_COMBAT_API: registered={}", "attack_modifier");
    }

    /**
     * 注册骰战防御力修饰器：按注册顺序依次作用于防御力。
     *
     * <p>请只在初始化阶段调用（内容冻结 / 战斗开始之前）。内部注册表不是线程安全的，
     * 运行期注册可能被并发遍历而漏算。
     */
    @Override
    public void registerDefenseModifier(DefensePowerModifier modifier) {
        if (modifier == null) {
            return;
        }
        requirePlatform("registerDefenseModifier").registerDefenseModifier(modifier);
        LOGGER.info("AP_COMBAT_API: registered={}", "defense_modifier");
    }

    /**
     * 注册命中后的额外加伤修饰器：点数按独立伤害类型单独结算，不并入攻击力。
     *
     * <p>请只在初始化阶段调用（内容冻结 / 战斗开始之前）。内部注册表不是线程安全的，
     * 运行期注册可能被并发遍历而漏算。
     */
    @Override
    public void registerExtraDamageModifier(ExtraDamageModifier modifier) {
        if (modifier == null) {
            return;
        }
        requirePlatform("registerExtraDamageModifier").registerExtraDamageModifier(modifier);
        LOGGER.info("AP_COMBAT_API: registered={}", "extra_damage_modifier");
    }

    /**
     * 注册受击侧伤害倍率修饰器：按受伤方 + 伤害来源实时判定，作用于任何来源的伤害。
     *
     * <p>请只在初始化阶段调用（内容冻结 / 战斗开始之前）。内部注册表不是线程安全的，
     * 运行期注册可能被并发遍历而漏算。
     */
    @Override
    public void registerVictimDamageModifier(VictimDamageModifier modifier) {
        if (modifier == null) {
            return;
        }
        requirePlatform("registerVictimDamageModifier").registerVictimDamageModifier(modifier);
        LOGGER.info("AP_COMBAT_API: registered={}", "victim_damage_modifier");
    }

    /**
     * 注册骰战最终伤害因子：按注册顺序依次乘算最终伤害。
     *
     * <p>请只在初始化阶段调用（内容冻结 / 战斗开始之前）。内部注册表不是线程安全的，
     * 运行期注册可能被并发遍历而漏算。
     */
    @Override
    public void registerDiceCombatFactor(DiceCombatFactor modifier) {
        if (modifier == null) {
            return;
        }
        requirePlatform("registerDiceCombatFactor").registerDiceCombatFactor(modifier);
        LOGGER.info("AP_COMBAT_API: registered={}", "dice_combat_factor");
    }

    /**
     * 登记外部魔法判定，命中时归入 EXTERNAL_MAGIC。
     */
    @Override
    public void registerSpellDamageMatcher(SpellDamageMatcher modifier) {
        if (modifier == null) {
            return;
        }
        DamageRuleRegistry.registerSpellMatcher(modifier);
        LOGGER.info("AP_COMBAT_API: registered={}", "spell_damage_matcher");
    }

    /**
     * 注册法伤加成修饰器：isActive → apply（累积加算）→ onHit 三钩子。
     *
     * <p>请只在初始化阶段调用（内容冻结 / 战斗开始之前）。内部注册表不是线程安全的，
     * 运行期注册可能被并发遍历而漏算。
     */
    @Override
    public void registerSpellDamageModifier(SpellDamageModifier modifier) {
        if (modifier == null) {
            return;
        }
        requirePlatform("registerSpellDamageModifier").registerSpellDamageModifier(modifier);
        LOGGER.info("AP_COMBAT_API: registered={}", "spell_damage_modifier");
    }

    // ----------------------------------------------------- 选择器 / 选卡 / 效果（B3）

    /** 让玩家进入「选目标」状态；已有会话或参数非法返回 false。 */
    @Override
    public boolean startTargetSelection(ServerPlayer player, String actionId) {
        return player != null && actionId != null && TargetSelectionManager.start(player, actionId);
    }

    /** 该玩家是否正在选目标。 */
    @Override
    public boolean isSelectingTarget(Player player) {
        return player != null && TargetSelectionManager.isSelecting(player);
    }

    /** 当前选目标会话的 token（喂给 {@link #confirmTargetSelection}）；没有会话返回 -1。 */
    @Override
    public int targetSelectionToken(Player player) {
        return player == null ? -1 : TargetSelectionManager.sessionTokenForTests(player);
    }

    /**
     * 把玩家选中的实体回传给会话。
     *
     * <p>服务端会自己校验 token / 目标可见性 / 距离；不匹配的调用什么都不改。
     */
    @Override
    public void confirmTargetSelection(ServerPlayer player, int token, int targetId) {
        if (player != null) {
            TargetSelectionManager.confirm(player, token, targetId);
        }
    }

    /** 取消选目标会话（按 token）。 */
    @Override
    public void cancelTargetSelection(ServerPlayer player, int token) {
        if (player != null) {
            TargetSelectionManager.cancel(player, token);
        }
    }

    /** 打开「选卡」界面（槽位数 = 必须放满数）；返回会话 token，&lt;0 表示被拒。 */
    @Override
    public int startCardChoice(ServerPlayer player, int slotCount, CardChoiceType type,
                                      Consumer<List<ItemStack>> callback) {
        return startCardChoice(player, slotCount, slotCount, type, callback);
    }

    /** 打开「变长下限」选卡界面：{@code slotCount} 个槽、确认时至少放 {@code minSlots} 张。 */
    @Override
    public int startCardChoice(ServerPlayer player, int slotCount, int minSlots, CardChoiceType type,
                                      Consumer<List<ItemStack>> callback) {
        if (player == null || type == null || callback == null) {
            return -1;
        }
        return CardChoiceManager.start(player, slotCount, minSlots, type, callback);
    }

    /** 注册一条星界事件（内容冻结前调用；id 重复时以库侧校验结果为准）。 */
    @Override
    public void registerAstralEvent(AstralEvent event) {
        if (event == null) {
            return;
        }
        AstralEventRegistry.register(event);
        LOGGER.info("AP_EVENT_API: registered={}", event.id());
    }

    /** 按 id 查一条已登记的星界事件；未登记返回 {@code null}。 */
    @Override
    public AstralEvent astralEvent(String eventId) {
        if (eventId == null || eventId.isEmpty()) {
            return null;
        }
        return requirePlatform("astralEvent").findAstralEvent(eventId);
    }

    /** 按 id 触发一条星界事件（不带归因方）。 */
    @Override
    public boolean triggerAstralEvent(Player triggerer, String eventId, AstralEventTrigger source) {
        return triggerAstralEvent(triggerer, null, eventId, source);
    }

    /** 按 id 触发一条星界事件；{@code tierOwner} 可空。触发器不在事件允许集合内时返回 false。 */
    @Override
    public boolean triggerAstralEvent(Player triggerer, Player tierOwner, String eventId,
                                             AstralEventTrigger source) {
        if (triggerer == null || eventId == null || eventId.isEmpty()) {
            return false;
        }
        return requirePlatform("triggerAstralEvent").triggerAstralEvent(triggerer, tierOwner, eventId, source);
    }

    /** 注册骰战结算完成回调（玩家路径与注册生物近战路径各发一次）。 */
    @Override
    public void registerCombatResolutionListener(CombatResolutionListener listener) {
        if (listener == null) {
            return;
        }
        CombatResolutionListeners.register(listener);
        LOGGER.info("AP_COMBAT_API: registered={}", "combat_resolution_listener");
    }

    /** 读本模组效果的层数（amplifier + 1）；没有该效果返回 0。 */
    @Override
    public int effectLevel(LivingEntity entity, String effectId) {
        return entity == null || effectId == null || effectId.isEmpty()
                ? 0
                : requirePlatform("effectLevel").astralEffectLevel(entity, effectId);
    }

    /** 读本模组效果的剩余时长（tick）；没有该效果返回 0。 */
    @Override
    public int effectRemainingTicks(LivingEntity entity, String effectId) {
        return entity == null || effectId == null || effectId.isEmpty()
                ? 0
                : requirePlatform("effectRemainingTicks").astralEffectRemainingTicks(entity, effectId);
    }

    /** 施加本模组效果；id 不识别或 {@code durationTicks <= 0} 时返回 false。 */
    @Override
    public boolean applyAstralEffect(LivingEntity entity, String effectId, int durationTicks, int amplifier) {
        return entity != null && effectId != null && !effectId.isEmpty()
                && requirePlatform("applyAstralEffect").applyAstralEffect(entity, effectId, durationTicks, amplifier);
    }

    /** 当前登记的全部本模组效果 id（完整字符串）。 */
    @Override
    public Set<String> astralEffectIds() {
        return requirePlatform("astralEffectIds").astralEffectIds();
    }

    // ----------------------------------------------------- 经济识别 / 发放 / 配置（B4）

    /** 是否为可存入钱包的货币物品（星币 / 星币袋）。 */
    @Override
    public boolean isStarCoin(ItemStack stack) {
        return starCoinValue(stack) > 0L;
    }

    /**
     * 物品的星币面额：1 星币 = 1、1 星币袋 = 9，其它（含空栈）返回 0。
     *
     * <p>面额语义由各加载器线实现；若某线未接线会返回 0，与「不是货币」不可区分。
     */
    @Override
    public long starCoinValue(ItemStack stack) {
        return stack == null || stack.isEmpty() ? 0L : requirePlatform("starCoinValue").starCoinValue(stack);
    }

    /**
     * 玩家物品栏（36 格）与副手携带的星币面额合计，星币袋按 9 折算；**不是物品件数**。
     *
     * <p>只读物品，不动钱包，也不移除任何物品。
     */
    @Override
    public long countCarriedStarCoins(Player player) {
        if (player == null) {
            return 0L;
        }
        AstralDicePlatform platform = requirePlatform("countCarriedStarCoins");
        long total = 0L;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            long unit = platform.starCoinValue(stack);
            if (unit > 0L) {
                total += unit * stack.getCount();
            }
        }
        ItemStack offhand = player.getOffhandItem();
        long offUnit = platform.starCoinValue(offhand);
        if (offUnit > 0L) {
            total += offUnit * offhand.getCount();
        }
        return total;
    }

    /**
     * 把玩家物品栏与副手的全部星币/星币袋折算进钱包并移除物品；返回实际入账面额。
     *
     * <p>仅服务端有效，0 表示没有货币或钱包不可用。顺序是先入账、后清物，不会出现「东西没了钱也没到」。
     */
    @Override
    public long depositCarriedStarCoins(Player player) {
        return player == null ? 0L : requirePlatform("depositCarriedStarCoins").depositCarriedStarCoins(player);
    }

    /**
     * 用本模组的中央发放漏斗给玩家发一件物品。
     *
     * <p>星币/星币袋在钱包开关与「获得即入钱包」同时开启时直接入钱包，否则进物品栏，物品栏满则掉地。
     * 返回是否已交给漏斗处理；客户端 / 空栈返回 false。
     */
    @Override
    public boolean giveItemToPlayer(Player player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return false;
        }
        return requirePlatform("giveItemToPlayer").giveItemToPlayer(player, stack);
    }

    /** 星币钱包功能是否启用。 */
    @Override
    public boolean walletFeatureEnabled() {
        return requirePlatform("walletFeatureEnabled").walletFeatureEnabled();
    }

    /** 「获得星币时直接存入钱包」是否生效（钱包关闭时恒 false）。 */
    @Override
    public boolean autoDepositOnObtain() {
        return requirePlatform("autoDepositOnObtain").autoDepositOnObtain();
    }

    /** actionbar 消息显示总时长（tick）。 */
    @Override
    public int actionBarDurationTicks() {
        return requirePlatform("actionBarDurationTicks").actionBarDurationTicks();
    }

    /** actionbar 消息淡出时长（tick）。 */
    @Override
    public int actionBarFadeTicks() {
        return requirePlatform("actionBarFadeTicks").actionBarFadeTicks();
    }

    // ------------------------------------------------------------------ 收口

    /**
     * 冻结内容注册表(骰面阶级 / 立牌 / 筹码),冻结后再注册会被库侧拒绝。
     *
     * <p>由主模组在服务器启动后调用;可重复调用。附属模组应在此之前完成注册,
     * 不要自行提前冻结。
     */
    @Override
    public void freezeContent() {
        com.merlinkitsune.astral_dice.research.AddonResearch.INSTANCE.freeze();
        DiceTierRegistry.freeze();
        Signs.freeze();
        Chips.freeze();
        com.merlinkitsune.astral_dice.shop.AddonChipRegistry.freeze();
        com.merlinkitsune.astral_dice.shop.AddonCardShopRegistry.freeze();
        com.merlinkitsune.astral_dice.item.card.AddonCardRegistry.freeze();
        com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.freeze();
        com.merlinkitsune.astral_dice.screen.AddonAnvilRegistry.freeze();
        com.merlinkitsune.astral_dice.client.guide.AddonGuideRegistry.INSTANCE.freeze();
    }

    // --------------------------------------------------------- 附属内容扩展点

    @Override
    public com.merlinkitsune.starengine.api.astral.guide.MimiGuideApi guide() {
        return com.merlinkitsune.astral_dice.client.guide.AddonGuideRegistry.INSTANCE;
    }

    @Override
    public void registerAddonChip(com.merlinkitsune.starengine.api.astral.chip.AddonChipSpec spec) {
        com.merlinkitsune.astral_dice.shop.AddonChipRegistry.register(spec);
        if (!Chips.isFrozen() && Chips.get(spec.itemId()) == null) {
            Chips.register(new ChipDescriptor(
                    spec.itemId(), spec.school(), spec.category(), spec.price(), spec.weight()));
        }
    }

    @Override
    public List<com.merlinkitsune.starengine.api.astral.chip.AddonChipSpec> addonChips() {
        return com.merlinkitsune.astral_dice.shop.AddonChipRegistry.all();
    }

    @Override
    public com.merlinkitsune.starengine.api.astral.chip.ChipEquipScope chipEquipScope(ItemStack stack) {
        return com.merlinkitsune.astral_dice.shop.AddonChipRegistry.equipScope(stack);
    }

    @Override
    public boolean canEquipChip(LivingEntity holder, ItemStack stack) {
        return com.merlinkitsune.astral_dice.shop.AddonChipRegistry.canEquip(holder, stack);
    }

    @Override
    public void registerCardShopOffer(com.merlinkitsune.starengine.api.astral.shop.AddonCardShopSpec spec) {
        com.merlinkitsune.astral_dice.shop.AddonCardShopRegistry.register(spec);
    }

    @Override
    public List<com.merlinkitsune.starengine.api.astral.shop.AddonCardShopSpec> addonCardShopOffers() {
        return com.merlinkitsune.astral_dice.shop.AddonCardShopRegistry.all();
    }

    @Override
    public DiceTierView registerDiceTierView(
            String id, Supplier<Item> item, int cardSlots, IntUnaryOperator chipSlots, int tierLevel) {
        var tier = new com.merlinkitsune.astral_dice.item.dice.DiceTier(
                id, Objects.requireNonNull(item, "item"), chipSlots, cardSlots, tierLevel);
        DiceTierView view = viewOf(tier);
        DiceTierRegistry.register(tier);
        return view;
    }

    @Override
    public int diceTierLevel(ItemStack stack) {
        return DiceTierRegistry.tierLevel(stack);
    }

    @Override
    public void registerCombatCard(com.merlinkitsune.starengine.api.astral.card.AddonCombatCardSpec spec) {
        com.merlinkitsune.astral_dice.item.card.AddonCardRegistry.registerCombat(spec);
    }

    @Override
    public void registerEffectCard(com.merlinkitsune.starengine.api.astral.card.AddonEffectCardSpec spec) {
        com.merlinkitsune.astral_dice.item.card.AddonCardRegistry.registerEffect(spec);
    }

    @Override
    public List<com.merlinkitsune.starengine.api.astral.card.AddonCombatCardSpec> addonCombatCards() {
        return com.merlinkitsune.astral_dice.item.card.AddonCardRegistry.combatCards();
    }

    @Override
    public List<com.merlinkitsune.starengine.api.astral.card.AddonEffectCardSpec> addonEffectCards() {
        return com.merlinkitsune.astral_dice.item.card.AddonCardRegistry.effectCards();
    }

    @Override
    public void registerAddonSign(com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec spec) {
        com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.register(spec);
        if (!Signs.isFrozen() && Signs.get(spec.itemId()) == null) {
            Signs.register(new SignDescriptor(
                    spec.itemId(), spec.school(), spec.activeCooldownTicks()));
        }
    }

    @Override
    public List<com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec> addonSigns() {
        return com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.all();
    }

    @Override
    public boolean isAddonSign(ItemStack stack) {
        return com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.isAddonSign(stack);
    }

    @Override
    public void registerAnvilUpgrade(String id,
                                     com.merlinkitsune.starengine.api.astral.anvil.AnvilUpgradeHandler handler) {
        com.merlinkitsune.astral_dice.screen.AddonAnvilRegistry.register(id, handler);
    }

    @Override
    public java.util.Map<String, com.merlinkitsune.starengine.api.astral.anvil.AnvilUpgradeHandler> anvilUpgrades() {
        return com.merlinkitsune.astral_dice.screen.AddonAnvilRegistry.all();
    }

    @Override
    public net.minecraft.world.item.Rarity astralRarity(int tier) {
        return requirePlatform("astralRarity").astralRarity(tier);
    }

    @Override
    public Runnable observeSignActivation(java.util.function.BiConsumer<LivingEntity, ItemStack> listener) {
        return com.merlinkitsune.astral_dice.item.sign.SignActivationBus.register(listener);
    }

    @Override
    public boolean reduceSignCooldownByMaxFraction(LivingEntity holder, double fraction) {
        if (holder == null || holder.level().isClientSide() || !Double.isFinite(fraction) || fraction <= 0.0D) {
            return false;
        }
        double clamped = Math.min(1.0D, fraction);
        if (holder instanceof Player player) {
            return requirePlatform("reduceSignCooldownByMaxFraction").reducePlayerSignCooldown(player, clamped);
        }
        return com.merlinkitsune.astral_dice.item.sign.ActorSigns.reduceCooldownByMaxFraction(holder, clamped);
    }

    @Override
    public Runnable observeCounterGranted(java.util.function.ObjIntConsumer<LivingEntity> listener) {
        return com.merlinkitsune.astral_dice.item.CounterStateManager.observeGranted(listener);
    }

    @Override
    public boolean grantCounterCharges(LivingEntity target, int amount) {
        return com.merlinkitsune.astral_dice.item.CounterStateManager.grantQuiet(target, amount);
    }

    @Override
    public com.merlinkitsune.starengine.api.astral.combat.OwnerCombatSnapshot combatBonusSnapshot(Player owner) {
        if (owner == null) {
            return com.merlinkitsune.starengine.api.astral.combat.OwnerCombatSnapshot.EMPTY;
        }
        return requirePlatform("combatBonusSnapshot").combatBonusSnapshot(owner);
    }

    @Override
    public boolean isCombatSnapshotActive() {
        AstralDicePlatform target = platform();
        return target != null && target.isCombatSnapshotActive();
    }

    @Override
    public void setTransientAttackBonus(LivingEntity entity, String key, int points) {
        if (entity == null || entity.level().isClientSide() || key == null || key.isBlank()) {
            return;
        }
        requirePlatform("setTransientAttackBonus").setTransientAttackBonus(entity, sanitizeModifierKey(key), points);
    }

    @Override
    public void setTransientDefenseBonus(LivingEntity entity, String key, int points) {
        if (entity == null || entity.level().isClientSide() || key == null || key.isBlank()) {
            return;
        }
        requirePlatform("setTransientDefenseBonus").setTransientDefenseBonus(entity, sanitizeModifierKey(key), points);
    }

    @Override
    public void onAddonDiceEquip(LivingEntity holder, ItemStack prevStack, ItemStack stack) {
        if (holder == null) {
            return;
        }
        requirePlatform("onAddonDiceEquip").onAddonDiceEquip(holder, prevStack, stack);
    }

    @Override
    public void onAddonDiceUnequip(LivingEntity holder, ItemStack newStack, ItemStack stack) {
        if (holder == null) {
            return;
        }
        requirePlatform("onAddonDiceUnequip").onAddonDiceUnequip(holder, newStack, stack);
    }

    @Override
    public void onAddonDiceTick(LivingEntity holder, ItemStack stack) {
        if (holder == null) {
            return;
        }
        requirePlatform("onAddonDiceTick").onAddonDiceTick(holder, stack);
    }

    @Override
    public boolean tryAutoEquipDice(Player player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return false;
        }
        return requirePlatform("tryAutoEquipDice").tryAutoEquipDice(player, stack);
    }

    @Override
    public Runnable observeAllySkillOrCard(java.util.function.BiConsumer<LivingEntity, LivingEntity> listener) {
        return com.merlinkitsune.astral_dice.item.sign.AllyActionBus.register(listener);
    }

    @Override
    public boolean triggerCompanionWarp(LivingEntity companion, Player owner,
                                        boolean causedByOwnerFollow, boolean usesPortalCooldown) {
        if (companion == null) {
            return false;
        }
        return requirePlatform("triggerCompanionWarp").triggerCompanionWarp(
                companion, owner, causedByOwnerFollow, usesPortalCooldown);
    }

    private static String sanitizeModifierKey(String key) {
        String lower = key.trim().toLowerCase(java.util.Locale.ROOT);
        StringBuilder sb = new StringBuilder("addon_");
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        return sb.toString();
    }
    /** 选卡类型判定：COMBAT/EFFECT 走物品标签，ANY 走任意卡牌。原 {@code CardChoiceType.matches} 的实现。 */
    @Override
    public boolean matchesCardChoice(CardChoiceType type, ItemStack stack) {
        return switch (type) {
            case COMBAT -> com.merlinkitsune.astral_dice.item.ModItems.isCombatCard(stack);
            case EFFECT -> com.merlinkitsune.astral_dice.item.ModItems.isEffectCard(stack);
            case ANY -> com.merlinkitsune.astral_dice.item.ModItems.isCardItem(stack);
        };
    }
    /** 当前平台实现；未安装时返回 null（原门面 platform() 的内部版本，不对外暴露）。 */
    private static AstralDicePlatform platform() {
        return AstralDicePlatforms.get();
    }
}
