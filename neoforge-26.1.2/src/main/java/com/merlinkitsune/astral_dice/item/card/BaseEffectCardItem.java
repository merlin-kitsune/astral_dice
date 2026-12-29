package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.advancement.CardGoals;

import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;
import java.util.function.BiPredicate;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.event.EventAnimationLock;
import com.merlinkitsune.astral_dice.item.chip.MagicTomeChipItem;
import com.merlinkitsune.astral_dice.item.chip.CandyChipItem;
import com.merlinkitsune.astral_dice.item.chip.SatelliteChipItem;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.FenSignItem;
import com.merlinkitsune.astral_dice.item.sign.PandamanSignItem;
import com.merlinkitsune.astral_dice.item.sign.JasmineSignItem;
import com.merlinkitsune.astral_dice.item.chip.PiggyBankChipItem;
import com.merlinkitsune.astral_dice.item.sign.KomachiSignItem;
import com.merlinkitsune.starengine.target.HoldToSelect;
import com.merlinkitsune.starengine.target.SelfTargetable;
import com.merlinkitsune.starengine.target.SignSelectionGate;
import com.merlinkitsune.astral_dice.target.TargetSelectionManager;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.neoforged.neoforge.network.PacketDistributor;
import com.merlinkitsune.starengine.target.SelectorTargets;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

/**
 * 效果牌统一基类(不再区分"功能效果牌/伤害效果牌")。
 *
 * 全部效果牌共用同一套使用流程,由本基类统一处理(use 与 interactLivingEntity
 * 共用私有方法 {@link #tryUseCard},避免双入口逻辑漂移):
 * 1. 客户端预检(专属校验 + 出牌锁,出牌状态附件已同步到客户端,判定与服务端一致;
 *    被阻止时直接失败——不消耗、不播放动画,杜绝"消耗了却没效果"的错位);
 * 2. 服务端权威判定(专属校验 → 出牌锁,见 {@link EffectCardPeriod#isBlocked});
 * 3. 调用子类的 {@link #applyEffect}(服务端,施加实际效果);
 * 4. 登记出牌次数并重置公共冷却，见 {@link EffectCardPeriod#registerPlay}。
 * 5. 复制计数钩子(忍者立牌/魔法秘典:全部效果牌);
 * 6. 消耗一张。
 *
 * <p><b>释放方式二选一</b>:
 * <ul>
 *   <li><b>目标选择器类</b>(覆写 {@link #selectorActionId()} 返回非 null;加急加快 / 奢华大餐 / 你有我有 / 狂暴 / 活体书页):
 *       **主手手持该牌即自动进入目标选择会话**(2026-09-25 用户裁决「变更效果牌触发方式:
 *       当玩家手持该卡牌时(仅限主手),自动打开目标选择器,玩家移出手持则关闭目标选择器」,
 *       由 {@link #tickHeldSelector} 每 tick 驱动;**仅主手**,物品一离开主手立即退出选择),
 *       此类会话**没有倒计时**(见 {@code target/HoldToSelect});前置校验先判一次,而
 *       <b>效果 / 出牌登记 / 各类使用钩子 / 卡牌消耗全部推迟到确认目标之后</b>
 *       ({@link SelectorAction#apply} → {@link #playFromSelector});取消 / 移出手持 / 会话被替换 /
 *       登出 / 死亡 ⇒ 待执行记录被清除,该次出牌等同「未使用」(卡牌不消耗);</li>
 *   <li><b>自身牌</b>(缺省 {@code null}):按下即对自己施加效果,流程与旧实现逐字相同。</li>
 * </ul>
 * ⚠️ 2026-09-25 起**不再有**「下蹲右键对其他玩家使用」的路径,也不再需要「按下使用键才进入选择」:
 * 四张原可对他人使用的效果牌全部由**手持**触发选择器,旧的 {@code canUseOnOtherPlayers()} /
 * {@code findPlayerInFront()} 与对应分支随之删除(立牌侧同款门控见 {@code BaseSignItem#performSkill} 的第 2.5 步)。
 *
 * 子类二选一实现效果:
 * - 简单状态牌:覆写 {@link #getEffect()} 返回效果引用(基类自动施加 {@link #getEffectDuration()} 时长);
 * - 复杂逻辑牌:覆写 {@link #applyEffect()}(使用后对玩家/目标施加的效果)。
 * 按需覆写 {@link #cardTypeId()} / {@link #isExclusive()} / {@link #selectorActionId()}。
 * 忍者立牌 / 魔法秘典的复制计数覆盖**全部效果牌**(通过 {@link #cardTypeId()} 与
 * {@link #cardByTypeId(String)} 映射,无排除项);**魔法箭袋例外** —— 只统计
 * {@link #isDamageEffectCard 伤害效果牌}(2026-09-24 用户裁决第二版)。
 *
 * <h2>26.1.2 平台改写点（相对 {@code neoforge-1.21.1} 基准，语义零差异）</h2>
 * <ol>
 *   <li>{@code Item#use} 在 26.1.2 返回 {@link InteractionResult}（1.21.1 为
 *       {@code InteractionResult}）⇒ {@code use}/{@code useViaSelector} 的返回类型与
 *       「客户端成功 = {@code SUCCESS} / 服务端成功 = {@code SUCCESS_SERVER}」写法按本线既有形态书写；</li>
 *   <li>{@code Level#isClientSide} 是**方法**（{@code isClientSide()}），不再是字段；</li>
 *   <li>背包遍历用 {@code Inventory#getNonEquipmentItems()}（1.21.1 的 {@code Inventory#items} 字段已删），
 *       见 {@link #findHeldCard};</li>
 *   <li>服务端 → 客户端发包仍走 {@code PacketDistributor.sendToPlayer}（26.1.2 只拆了 clientbound 方向）；</li>
 *   <li>其余（{@code ItemStack#consume(int, LivingEntity)} / {@code ItemStack#isSameItemSameComponents} /
 *       {@code ItemStack#getItem()} / {@code Player#getMainHandItem()} / {@code Component.translatable} /
 *       {@code TargetSelectionRegistry#register} / {@code GameplayConstants.ACTIONBAR_DURATION_TICKS}）
 *       在 26.1.2 逐字可用。</li>
 * </ol>
 */
public abstract class BaseEffectCardItem extends Item {
    private static final String EFFECT_LEVEL_LIMIT_MESSAGE = "msg.astral_dice.effect_card_max_level";

    public BaseEffectCardItem(Properties properties) {
        super(properties);
    }

    // 是否为专属效果牌(绑定获得者,他人不可用),默认否
    protected boolean isExclusive() {
        return false;
    }

    // 参与复制计数时的卡牌类型 id(与计数钩子的 cardByTypeId 映射对应)
    protected abstract String cardTypeId();

    /**
     * 该效果牌是否属于「**伤害效果牌**」(对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破 / 活体书页)。
     *
     * <p><b>单一事实源</b>:电击手套(充能武装法伤扩散)与魔法箭袋(「第一张使用的效果牌」追踪)
     * 共用本判定 —— 任一处都不得自建清单。活体书页**计入**(它是一次命中法伤的打击牌)。
     */
    public static boolean isQuiverRefund(ItemStack stack) {
        return stack != null && !stack.isEmpty()
                && stack.getOrDefault(com.merlinkitsune.astral_dice.component.ModDataComponents.QUIVER_REFUND.get(), false);
    }

    public static boolean isDamageEffectCard(ItemStack cardStack) {
        if (cardStack == null || cardStack.isEmpty()) return false;
        return cardStack.is(ModItems.LIVING_PAGE.get())
                || cardStack.is(ModItems.MONSTER_LASER_CARD.get())
                || cardStack.is(ModItems.MONSTER_BRICK_CARD.get())
                || cardStack.is(ModItems.ORBITAL_STRIKE_CARD.get())
                || cardStack.is(ModItems.DIRECTIONAL_BLAST_CARD.get());
    }

    /**
     * 效果牌类型 id → 对应物品(忍者立牌复制/魔法秘典返还/魔法箭袋返还共用,
     * 与各牌 {@link #cardTypeId()} 保持单一实现;未识别的类型回退为王之力)。
     */
    public static ItemStack cardByTypeId(String cardTypeId) {
        return switch (cardTypeId) {
            case "berserk" -> new ItemStack(ModItems.EFFECT_CARD_BERSERK.get());
            case "unwavering" -> new ItemStack(ModItems.EFFECT_CARD_UNWAVERING.get());
            case "living_page" -> new ItemStack(ModItems.LIVING_PAGE.get());
            case "fight_poison_with_poison" -> new ItemStack(ModItems.EFFECT_CARD_FIGHT_POISON_WITH_POISON.get());
            case "king_power" -> new ItemStack(ModItems.EFFECT_CARD_KING_POWER.get());
            case "monster_laser" -> new ItemStack(ModItems.MONSTER_LASER_CARD.get());
            case "monster_brick" -> new ItemStack(ModItems.MONSTER_BRICK_CARD.get());
            case "orbital_strike" -> new ItemStack(ModItems.ORBITAL_STRIKE_CARD.get());
            case "directional_blast" -> new ItemStack(ModItems.DIRECTIONAL_BLAST_CARD.get());
            case "chocolate_cake" -> new ItemStack(ModItems.CHOCOLATE_CAKE.get());
            case "hamburger" -> new ItemStack(ModItems.HAMBURGER.get());
            case DonutCardItem.TYPE_ID -> new ItemStack(ModItems.EFFECT_CARD_DONUT.get());
            case RallyCardItem.TYPE_ID -> new ItemStack(ModItems.EFFECT_CARD_RALLY.get());
            case AssaultChallengeCardItem.TYPE_ID -> new ItemStack(ModItems.EFFECT_CARD_ASSAULT_CHALLENGE.get());
            case "luxury_feast" -> new ItemStack(ModItems.LUXURY_FEAST.get());
            case "you_have_i_have" -> new ItemStack(ModItems.YOU_HAVE_I_HAVE.get());
            case "express_delivery" -> new ItemStack(ModItems.EXPRESS_DELIVERY.get());
            case "fate_guidance" -> new ItemStack(ModItems.FATE_GUIDANCE_CARD.get());
            case BarricadeCardItem.CARD_TYPE_ID -> new ItemStack(ModItems.EFFECT_CARD_BARRICADE.get());
            case RepulsionCardItem.CARD_TYPE_ID -> new ItemStack(ModItems.EFFECT_CARD_REPULSION.get());
            case "fu_card" -> new ItemStack(ModItems.FU_CARD.get());
            case "huo_card" -> new ItemStack(ModItems.HUO_CARD.get());
            default -> new ItemStack(ModItems.EFFECT_CARD_KING_POWER.get());
        };
    }

    /**
     * 「复制 / 返还最后一张效果牌」的**统一入口**:按类型 id 造牌,并**在专属牌上绑定获得者**。
     *
     * <p>⚠️ 2026-10-03 修复:忍者立牌复制 / 魔法秘典返还 / 魔法箭袋返还三条路径此前各自
     * 手写 {@code if (isExclusive(card)) setOwner(card, player)}(魔法箭袋那条**漏写**)。
     * 漏绑会让同一个物品出现两种组件形态 ⇒ 不可堆叠(用户实报活体书页)。改为统一入口后,
     * 新增调用方**不可能**再漏 —— 这是「完全统一 NBT」的落点。
     *
     * @param cardTypeId 效果牌类型 id(见 {@link #cardByTypeId(String)})
     * @param owner      获得者(专属牌绑定其 UUID;非专属牌不受影响)
     */
    public static ItemStack createCopyFor(String cardTypeId, net.minecraft.world.entity.player.Player owner) {
        return createCopyFor(cardTypeId, (net.minecraft.world.entity.LivingEntity) owner);
    }

    public static ItemStack createCopyFor(String cardTypeId, net.minecraft.world.entity.LivingEntity owner) {
        ItemStack card = cardByTypeId(cardTypeId);
        if (owner != null && ExclusiveCardUtil.isExclusive(card)) {
            if (owner instanceof Player player) {
                ExclusiveCardUtil.setOwner(card, player);
            } else {
                ExclusiveCardUtil.setActorOwner(card, owner);
            }
        }
        return card;
    }

    public boolean isHealingEffectCard() {
        return isHealingCard();
    }

    /**
     * 是否为治疗类效果牌(恢复生命值;大当家立牌被动:使用治疗类效果牌时"养精蓄锐"+1 层)。
     * 治疗类:巧克力蛋糕/汉堡/奢华大餐。
     */
    protected boolean isHealingCard() {
        return false;
    }

    /**
     * 简单状态牌:返回使用后施加的状态效果引用;返回 null 时基类不自动施加,
     * 需覆写 {@link #applyEffect} 实现复杂逻辑。默认返回 null。
     */
    protected Holder<MobEffect> getEffect() {
        return null;
    }

    // 简单状态牌的效果时长(tick):默认 60 秒
    protected int getEffectDuration() {
        return 1200;
    }

    /**
     * 施加效果(仅服务端调用;出牌锁已校验通过)。
     * 默认实现:若 {@link #getEffect()} 非 null 则向目标施加该效果指定时长;
     * 复杂效果牌覆写本方法。
     *
     * @param applyTo 实际受益目标 —— 目标选择器类效果牌为**确认的玩家**(可能是自己);自身牌恒为自己
     */
    protected void applyEffect(Level level, Player user, LivingEntity applyTo, ItemStack stack) {
        Holder<MobEffect> effect = getEffect();
        if (effect != null) {
            PlayerEffectProtection.apply(applyTo, new MobEffectInstance(effect, getEffectDuration(), 0, false, true));
        }
    }

    protected boolean isEffectAtLimit(LivingEntity target) {
        return false;
    }

    /** Returns false when applying the card should leave its stack and play count untouched. */
    protected boolean tryApplyEffect(Level level, Player user, LivingEntity applyTo, ItemStack stack) {
        applyEffect(level, user, applyTo, stack);
        return true;
    }

    // ── 目标选择器释放(2026-09-25 用户裁决:四张「可对他人使用」的效果牌全部改走选择器,且**手持即选择**)──
    /**
     * 「目标选择器类」效果牌的动作 id(缺省 {@code null} = 自身牌,按下即对自己生效)。
     *
     * <p>返回非 null 时:主手手持该牌即**自动开启目标选择会话**(见 {@link #tickHeldSelector}),
     * 移出主手立即关闭;{@link #use} 只作为客户端/服务端**状态不同步时的兜底入口**
     * (会话已存在时直接失败,不会重复开局)。专属校验与出牌锁先判一次,**效果、出牌登记、
     * 各类使用钩子与卡牌消耗全部推迟到确认目标之后**(见 {@link SelectorAction#apply});
     * 取消 / 移出手持 / 会话被替换 / 登出 / 死亡 ⇒ 待执行记录被清除,该次出牌等同「未使用」
     * (卡牌不消耗)。**目标类型由注册时传入**(见 {@link #registerSelectorAction(String, TargetType, boolean)},
     * 缺省 {@link TargetType#PLAYER});半径缺省取配置统一值
     * ({@link GameplayConstants#TARGET_SELECT_RADIUS}),亦可由注册时显式声明(见
     * {@link #registerSelectorAction(String, TargetType, boolean, double)});是否允许对自身使用由
     * {@code allowSelf} 决定。
     */
    public String selectorActionId() {
        return null;
    }

    /**
     * 目标选择器动作注册入口(由各选择器类效果牌的静态块调用,保证类加载即注册)。
     *
     * <p>历史遗留的便捷重载({@code TargetType.PLAYER} 固定):当前**无调用者** —— 加急加快 /
     * 奢华大餐 / 狂暴 走三参重载(显式 {@code NON_HOSTILE}),你有我有自 2026-10-08 起改走四参重载
     * 显式声明半径 16 格。保留仅为源码兼容,新牌请直接用四参重载。
     */
    protected static void registerSelectorAction(String actionId, boolean allowSelf) {
        registerSelectorAction(actionId, TargetType.PLAYER, allowSelf);
    }

    /**
     * 目标选择器动作注册入口(显式目标类型;2026-09-25「活体书页」改敌对目标选择器时新增)。
     *
     * <p>可选中判定统一走 {@code target/SelectorTargets#matches} ⇒ 传 {@link TargetType#ENEMY}
     * 即本模组全局的「敌对目标」口径(敌对生物 ∪ 中立生物(宠物除外),**不含玩家**),
     * 客户端准星过滤 / 半径高亮 / 服务端确认三处同一判据。
     *
     * <p>半径缺省 = 配置统一值({@link GameplayConstants#TARGET_SELECT_RADIUS});需要**更大**锁定范围
     * 的牌用四参重载显式声明(上限 = 前置库契约的 32 格,见
     * {@link #registerSelectorAction(String, TargetType, boolean, double)})。
     */
    protected static void registerSelectorAction(String actionId, TargetType targetType, boolean allowSelf) {
        registerSelectorAction(actionId, targetType, allowSelf, -1.0D);
    }

    /**
     * 目标选择器动作注册入口(显式目标类型 + 显式锁定范围)。
     *
     * @param radius 该动作的锁定范围(格),{@code <= 0} = 用配置统一值。**该值同时决定**
     *               客户端准星射线长度 / 半径高亮范围 / 「距目标多远还能确认」,且是**三维距离**
     *               (含垂直高度差);服务端 {@code target/TargetSelectionManager} 会把它夹到
     *               前置库契约的上限 32 格(见该类 start/confirm 的注释)。
     */
    protected static void registerSelectorAction(String actionId, TargetType targetType, boolean allowSelf,
                                                 double radius) {
        registerSelectorAction(actionId, targetType, allowSelf, radius, null);
    }

    protected static void registerSelectorAction(String actionId, TargetType targetType, boolean allowSelf,
                                                 double radius, BiPredicate<Player, LivingEntity> targetFilter) {
        TargetSelectionRegistry.register(new SelectorAction(actionId, targetType, allowSelf, radius, targetFilter));
    }

    /** A non-null rule opts the action into authoritative target eligibility sync. */
    public static BiPredicate<Player, LivingEntity> selectorFilter(String actionId) {
        return actionId != null && TargetSelectionRegistry.get(actionId) instanceof SelectorAction action
                ? action.targetFilter : null;
    }

    /**
     * 目标选择器确认路径的出牌入口:走完与 {@link #use} 完全相同的服务端流程
     * (专属校验 → 出牌锁 → 施加效果 → 出牌登记 → 各使用钩子),**不含消耗** ——
     * 消耗由 {@link SelectorAction#apply} 在成功返回后执行。
     *
     * @return 是否成功出牌;false 时调用方不得消耗卡牌
     */
    public boolean playFromSelector(ServerPlayer player, LivingEntity target, ItemStack stack) {
        CardPlayResult result = tryUseCard(player.level(), player, target, stack);
        if (result == CardPlayResult.BLOCKED) {
            ActionBars.deny(player, "msg.astral_dice.effect_card_selector_blocked");
        } else if (result == CardPlayResult.EFFECT_REJECTED) {
            ActionBars.deny(player, effectRejectionMessage());
        }
        return result == CardPlayResult.PLAYED;
    }

    /**
     * 该 actionId 是否由**效果牌**注册(= {@link SelectorAction};立牌动作返回 false)。
     *
     * <p>供 {@code target/SelectorRangeModifiers} 判定「效果牌目标选择距离」这类**只作用于效果牌**的
     * 加成。判定走**注册表实例**,不维护第二份 actionId 清单(单一事实源)。
     */
    public static boolean isEffectCardAction(String actionId) {
        return actionId != null && TargetSelectionRegistry.get(actionId) instanceof SelectorAction;
    }

    /**
     * 目标选择器动作:目标类型取注册时传入的值(缺省 {@link TargetType#PLAYER},选择者自身由
     * {@code allowSelf} 决定),确认后取回按下时登记的待执行记录、按物品找回仍在身上的那张牌并出牌,最后消耗一张。
     *
     * <p>同时实现 {@link HoldToSelect}:该动作由**主手手持卡牌**触发、**无倒计时** —— 服务端每 tick
     * 用 {@link #stillHeld} 判定,物品离开主手即关闭会话。
     */
    private static final class SelectorAction implements TargetSelectionAction, SelfTargetable, HoldToSelect {
        private final String actionId;
        private final TargetType targetType;
        private final boolean allowSelf;
        /** 显式声明的锁定范围(格);{@code <= 0} = 用前置库配置统一值 */
        private final double declaredRadius;

        private final BiPredicate<Player, LivingEntity> targetFilter;

        private SelectorAction(String actionId, TargetType targetType, boolean allowSelf, double declaredRadius,
                               BiPredicate<Player, LivingEntity> targetFilter) {
            this.actionId = actionId;
            this.targetType = targetType == null ? TargetType.PLAYER : targetType;
            this.allowSelf = allowSelf;
            this.declaredRadius = declaredRadius;
            this.targetFilter = targetFilter;
        }

        @Override
        public String id() {
            return actionId;
        }

        @Override
        public TargetType targetType() {
            return targetType;
        }

        @Override
        public double radius() {
            // 缺省（未显式声明）沿用前置库接口默认值 = 配置 TARGET_SELECT_RADIUS；
            // 显式声明者原样返回，由 TargetSelectionManager 按契约上限 32 夹取。
            return declaredRadius > 0.0D ? declaredRadius : TargetSelectionAction.super.radius();
        }

        @Override
        public boolean allowSelf() {
            return allowSelf;
        }

        @Override
        public boolean stillHeld(Player player) {
            return player != null && heldCardMatches(player.getMainHandItem(), actionId);
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            // 取走按使用键时登记的待执行记录(同一次会话只会走到这里一次);
            // 取走后 sign 侧恢复点 resumeGatedActiveSkill 自然空转,不会误触发立牌逻辑。
            SignSelectionGate.Pending pending = SignSelectionGate.take(player, actionId);
            if (pending == null) return;
            if (!(pending.stack().getItem() instanceof BaseEffectCardItem card)) return;
            ItemStack live = findHeldCard(player, pending.stack());
            if (live.isEmpty()) {
                ActionBars.deny(player, "msg.astral_dice.effect_card_selector_no_card");
                return;
            }
            if (!card.playFromSelector(player, target, live)) return;
            if (target != null && target != player && com.merlinkitsune.astral_dice.combat.TeamTargets.isFriendly(player, target)) {
                com.merlinkitsune.astral_dice.item.sign.AllyActionBus.fire(player, target);
            }
            live.consume(1, player);
        }
    }

    /** 在玩家背包(含快捷栏/副手/盔甲槽)里找出与快照同一物品、同一数据组件的那个非空栈 */
    private static ItemStack findHeldCard(Player player, ItemStack snapshot) {
        // 26.1.2 平台差异:Inventory#items 字段已删,改用 getNonEquipmentItems()
        for (ItemStack candidate : player.getInventory().getNonEquipmentItems()) {
            if (!candidate.isEmpty() && ItemStack.isSameItemSameComponents(candidate, snapshot)) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
    }

    /** 该栈是否是 {@code actionId} 对应的选择器类效果牌(**仅判定物品与动作 id**,不看槽位) */
    private static boolean heldCardMatches(ItemStack stack, String actionId) {
        return !stack.isEmpty() && stack.getItem() instanceof BaseEffectCardItem card
                && actionId.equals(card.selectorActionId());
    }

    /**
     * 持有选择器类效果牌时，服务端按专属条件、剩余出牌次数和当前选择会话决定是否启动选择器。
     * 本轮次数用尽后逐 tick 重试，恢复可用次数即可重新选择目标。
     */
    public static void tickHeldSelector(ServerPlayer player) {
        if (player.isSpectator()) return;
        // 2026-10-29 用户裁决 D4:事件动画窗内不自动开局 —— 静默跳过即可(留待下一 tick 重试),
        // 窗结束那一 tick 自然重开,正好就是「窗结束即可用」;不落手持抑制闩,玩家无需换手。
        if (EventAnimationLock.isAnimating(player)) return;
        if (TargetSelectionManager.isSelecting(player)) return;
        if (com.merlinkitsune.astral_dice.target.ListTargetSelectionManager.isSelecting(player)) return;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof BaseEffectCardItem card) || card.selectorActionId() == null) return;
        // 显式取消过的动作:牌还在手里时不自动重开(要先把牌移出主手再握回来,见 TargetSelectionManager 的抑制闩)
        if (TargetSelectionManager.isHoldSuppressed(player, card.selectorActionId())) return;
        if (!tryStartSelector(card, player, stack, card.selectorActionId())) return;
        // 待执行记录:确认后 apply 取走它 → 效果 / 出牌登记 / 各钩子 / 消耗全部推迟到确认之后
        SignSelectionGate.arm(player, card.selectorActionId(), stack);
    }

    /**
     * 服务端选择器开局三连(专属校验 → 出牌锁 → 未在选择中)+ 真正 {@code start};
     * 成功时只开会话,**不**消耗、不施效(消耗与施效见 {@link SelectorAction#apply})。
     */
    private static boolean tryStartSelector(BaseEffectCardItem card, ServerPlayer serverPlayer, ItemStack stack,
                                            String actionId) {
        // 2026-10-29 用户裁决 D4:事件动画窗内不许开选择界面(按键兜底与手持即选择都收敛到这里)。
        if (EventAnimationLock.isAnimating(serverPlayer)) {
            EventAnimationLock.notifyBlocked(serverPlayer, "effect_card_selector");
            return false;
        }
        if (card.isExclusive() && !ExclusiveCardUtil.canUse(serverPlayer, stack)) {
            return false;
        }
        // 临时牌(绿洲女王 nardis):只能由获得者出牌
        if (TemporaryCardUtil.isIllegalHold(stack, serverPlayer)
                || (TemporaryCardUtil.isTemporary(stack) && !CurioSlotUtil.hasDiceEquipped(serverPlayer))) {
            return false;
        }
        if (EffectCardPeriod.isBlocked(serverPlayer)) {
            return false;
        }
        if (TargetSelectionManager.isSelecting(serverPlayer)) {
            return false;
        }
        return TargetSelectionManager.start(serverPlayer, actionId, TemporaryCardUtil.isTemporary(stack));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // 目标选择器类:正常路径是「主手手持即自动开局」(tickHeldSelector);这里只是兜底 ——
        // 仍**不消耗、不施效**,效果与消耗都推迟到确认之后
        if (selectorActionId() != null) {
            return useViaSelector(level, player, stack);
        }

        if (level.isClientSide()) {
            // 客户端预检:出牌状态附件已同步到客户端,判定与服务端一致;
            // 被阻止时直接失败——不消耗、不播放使用动画,避免"消耗了却没效果"的错位
            if (isBlockedOnClient(player, stack)) {
                return InteractionResult.FAIL;
            }
        } else if (tryUseCard(level, player, player, stack) != CardPlayResult.PLAYED) {
            // 自身牌:实际受益目标恒为自己
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        // 选择器类效果牌:对实体右键不立即生效 —— 会话正常由「手持即选择」驱动,
        // 这里只做与 use 同一入口的兜底(会话已存在则失败),避免出现「右键实体直接对目标生效」的旁路
        if (selectorActionId() != null) {
            return useViaSelector(player.level(), player, stack).consumesAction()
                    ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        // 其余效果牌不响应实体交互(维持旧行为:对实体右键直接落到 use 的自身牌路径)
        return InteractionResult.PASS;
    }

    /**
     * 选择器类效果牌的按键兜底入口(正常路径由 {@link #tickHeldSelector} 的「手持即选择」驱动):
     * 客户端只做预检(被阻止时失败),服务端先做权威前置校验再开启选择会话并登记待执行记录。
     *
     * <p>**两个方向都不消耗卡牌**:真正的消耗发生在确认目标之后(见 {@link SelectorAction#apply})。
     * 会话已存在时一律失败(客户端在选择期间会吞掉使用键,故这只覆盖状态不同步的兜底场景)。
     */
    private InteractionResult useViaSelector(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) {
            return isBlockedOnClient(player, stack) ? InteractionResult.FAIL : InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.FAIL;
        }
        // 2026-10-29 用户裁决 D4:事件动画窗内按键兜底入口同样拦下(不消耗、不施效、不开会话)。
        if (EventAnimationLock.isAnimating(serverPlayer)) {
            EventAnimationLock.notifyBlocked(serverPlayer, "effect_card_selector");
            return InteractionResult.FAIL;
        }
        String actionId = selectorActionId();
        if (TargetSelectionManager.isSelecting(player) || !tryStartSelector(this, serverPlayer, stack, actionId)) {
            return InteractionResult.FAIL;
        }
        SignSelectionGate.arm(player, actionId, stack);
        return InteractionResult.SUCCESS_SERVER;
    }

    // 客户端预检:与服务端 tryUseCard 的判定保持一致(专属校验 + 出牌锁)。
    // 出牌数/冷却/忍者临时出牌附件均已 .sync() 到客户端,客户端可实时判定。
    private boolean isBlockedOnClient(Player player, ItemStack stack) {
        boolean exclusiveBlocked = isExclusive() && !ExclusiveCardUtil.canUse(player, stack);
        if (exclusiveBlocked) return true;
        if (selectorActionId() == null && isEffectAtLimit(player)) {
            ActionBars.localDeny(EFFECT_LEVEL_LIMIT_MESSAGE);
            return true;
        }
        if (EffectCardPeriod.isBurstFull(player)) {
            int seconds = EffectCardPeriod.getRemainingBlockSeconds(player);
            ActionBars.localDeny("msg.astral_dice.effect_card_burst_full", seconds);
            return true;
        }
        return EffectCardPeriod.isBlocked(player);
    }

    /**
     * 服务端完整出牌流程(use 与 interactLivingEntity 共用,避免逻辑漂移):
     * 专属校验 → 出牌锁 → 施加效果 → 出牌登记 → 治疗类钩子 → 复制计数钩子。
     *
     * @return 是否成功出牌;false 时调用方不得消耗卡片
     */
    protected String effectRejectionMessage() {
        return "msg.astral_dice.effect_card_selector_blocked";
    }

    private enum CardPlayResult {
        PLAYED, BLOCKED, AT_EFFECT_LIMIT, EFFECT_REJECTED
    }

    private CardPlayResult tryUseCard(Level level, Player player, LivingEntity applyTo, ItemStack stack) {
        // 专属牌:仅允许获得者使用
        if (isExclusive() && !ExclusiveCardUtil.canUse(player, stack)) {
            return CardPlayResult.BLOCKED;
        }
        // 临时牌(绿洲女王 nardis):只能由获得者使用
        if (TemporaryCardUtil.isIllegalHold(stack, player)
                || (TemporaryCardUtil.isTemporary(stack) && !CurioSlotUtil.hasDiceEquipped(player))) {
            return CardPlayResult.BLOCKED;
        }
        if (isEffectAtLimit(applyTo)) {
            if (player instanceof ServerPlayer serverPlayer) ActionBars.deny(serverPlayer, EFFECT_LEVEL_LIMIT_MESSAGE);
            return CardPlayResult.AT_EFFECT_LIMIT;
        }
        // 本轮仍有可用次数时，冷却期间也可继续出牌。
        if (EffectCardPeriod.isBlocked(player)) {
            return CardPlayResult.BLOCKED;
        }

        // 施加效果(子类实现)
        EffectCardPeriod.tick(player);
        int playNumber = EffectCardPeriod.getPlayCount(player) + 1;
        int allowance = CardGoals.allowance(player);
        int growth = EmaSignItem.extraPlaysThisRound(player);
        boolean temporaryPlay = TemporaryCardUtil.isTemporary(stack);
        boolean emaExtraPlay = EmaSignItem.qualifiesForExtraPlay(player);
        boolean regular = !isExclusive() && !TemporaryCardUtil.isTemporary(stack)
                && !stack.getOrDefault(com.merlinkitsune.astral_dice.component.ModDataComponents.QUIVER_REFUND.get(), false);
        if (!com.merlinkitsune.astral_dice.item.sign.AiCardActions.play(player, cardTypeId(),
                EffectCardPeriod.getPlayCount(player), EffectCardPeriod.ordinaryPlays(player), regular,
                isDamageEffectCard(stack), () -> tryApplyEffect(level, player, applyTo, stack))) {
            return CardPlayResult.EFFECT_REJECTED;
        }

        // 出牌音效:狂暴/王之力/岿然不动 三张增益牌走专属音效;
        // 其余按**实际受益目标**分流(作用于自身 / 作用于其他人或目标)
        CardGoals.played(player, cardTypeId(), playNumber, allowance, growth, emaExtraPlay, temporaryPlay);
        playUseSound(level, player, applyTo);

        // 出牌登记:立即开始/重置冷却倒计时(冷却与效果分离计算)
        if (emaExtraPlay) EffectCardPeriod.grantEmaCycleBonus(player);
        EffectCardPeriod.registerPlay(player);

        // 可口糖果:每使用一张效果牌触发(治愈+1、回血+1、满血时本轮出牌数+1)
        com.merlinkitsune.astral_dice.research.ResearchCombat.effectUsed(player);
        CandyChipItem.onEffectCardUsed(player);

        // 探天卫星:使用"轨道炮"后本轮出牌数+1(每 1:00 一次)
        if (stack.is(ModItems.ORBITAL_STRIKE_CARD.get())) {
            SatelliteChipItem.onOrbitalStrikeUsed(player);
        }

        // 扫地机立牌被动:使用「加急加快」后,主动技能冷却立即减少最大冷却的 50%
        if (stack.is(ModItems.EXPRESS_DELIVERY.get())) {
            JasmineSignItem.onExpressDeliveryUsed(player);
        }

        // 治疗类效果牌:大当家立牌被动"养精蓄锐 +1 层"
        if (isHealingCard()) {
            FenSignItem.onHealingCardUsed(player);
        }
        // 肉弹战车立牌被动:使用汉堡/巧克力蛋糕后触发治疗与生命上限效果
        if (stack.is(ModItems.HAMBURGER.get()) || stack.is(ModItems.CHOCOLATE_CAKE.get())) {
            PandamanSignItem.onHealingFoodUsed(player, stack.is(ModItems.HAMBURGER.get()));
        }

        // 复制计数钩子(忍者立牌/魔法秘典):全部效果牌均参与,无排除项
        KomachiSignItem.onEffectCardUsed(player, cardTypeId());
        MagicTomeChipItem.onEffectCardUsed(player, cardTypeId());
        // 小猪存钱罐筹码:每使用 2 张效果牌获得 3 星币(独立计数)
        PiggyBankChipItem.onEffectCardUsed(player);
        return CardPlayResult.PLAYED;
    }

    /**
     * 出牌音效(仅服务端;在 {@link #applyEffect} 之后调用,失败路径不会走到)。
     *
     * <p>优先级:**狂暴 / 王之力 / 岿然不动** 三张增益牌 → {@link ModSounds#BOOST_EFFECT_CARD_USE};
     * 其余**所有**效果牌 → {@link ModSounds#EFFECT_CARD_USE}(不再按对自身 / 对他人分流)。
     *
     * <p>判据用 {@link #cardTypeId()} 而不是物品实例:选择器类效果牌(狂暴)可对他人使用,
     * 与自身牌共用同一条 {@link #tryUseCard} 路径,必须按**同一份**类型 id 判定,
     * 否则会随"这次指定了谁当目标"而漂移。
     */
    private void playUseSound(Level level, Player user, LivingEntity applyTo) {
        // 四张「有 FX 的伤害效果牌」（对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破）改用
        // **专属释放音效**（源素材 effect_card_use1.wav），由 combat/DamageCardFxScheduler#launch 在
        // FX 起手时播放 ⇒ 此处不再重复播通用出牌音。
        if (isDamageFxCard(cardTypeId())) return;
        // 三张增益牌（狂暴 / 王之力 / 岿然不动）之外，**所有效果牌统一**播
        // effect_card_use —— 不再按「对自身 / 对他人」分流（旧 target/self 两条素材已废弃）。
        SoundEvent sound = isBoostCard(cardTypeId())
                ? ModSounds.BOOST_EFFECT_CARD_USE.get()
                : ModSounds.EFFECT_CARD_USE.get();
        SoundPlayback.playAt(level, user.getX(), user.getY(), user.getZ(), sound);
    }

    /** 是否为「使用后播增益专属音效」的三张牌(狂暴 / 王之力 / 岿然不动)。 */
    private static boolean isBoostCard(String cardTypeId) {
        return "berserk".equals(cardTypeId)
                || "king_power".equals(cardTypeId)
                || "unwavering".equals(cardTypeId);
    }

    /**
     * 是否为**带 FX 的四张伤害效果牌**（对怪激光 / 对怪板砖 / 轨道炮 / 定向爆破）。
     *
     * <p>2026-10-04 起这四张牌改为「目标选择器 + 命中时点结算」，其释放音效由
     * {@code combat/DamageCardFxScheduler#launch} 播放 ⇒ 基类的通用出牌音对其**静默**。
     */
    public static boolean isDamageFxCard(String cardTypeId) {
        return "monster_laser".equals(cardTypeId)
                || "monster_brick".equals(cardTypeId)
                || "orbital_strike".equals(cardTypeId)
                || "directional_blast".equals(cardTypeId);
    }

    /**
     * 附魔光效:临时效果牌同样常亮(需求「临时牌全部添加附魔光效」)。
     *
     * <p>为什么必须在这里也没收一份:临时牌池是 {@link RandomCardHandler.CardCategory#ALL},
     * **包含效果牌**(实测该池由攻击牌 + 防御牌 + 效果牌三段拼成),而效果牌走本类
     * ({@code extends Item}),不经过 {@link CardItem} 的覆写。
     */
    @Override
    public boolean isFoil(ItemStack stack) {
        return TemporaryCardUtil.glint(stack, super.isFoil(stack));
    }

    /**
     * 不可丢弃:Q 键 / {@code ServerPlayer#drop(boolean)} 路径直接拒绝(与 {@link CardItem} 同款)。
     *
     * <p>临时牌规则要求「不可丢弃」,而本类此前**只**覆写了光效与容器拦截 ⇒ 服务端
     * {@code ServerPlayer#drop(boolean)} 里 {@code selected.onDroppedByPlayer(this)} 对本类的
     * 临时效果牌**恒真** ⇒ 会走完丢弃流程,之后才被 {@code event/TemporaryCardEvents} 的
     * {@code ItemTossEvent} 兜住(取消实体 + 尽力退还进物品栏):牌不会落地,却会**从原槽跳到
     * 物品栏的其它格子**;退还失败(物品栏满)时更会被**直接销毁**(该处理器明写「绝不落地 ⇒
     * 放不下即销毁」)⇒ 既不符合「不可丢弃」的语义,也与战斗牌根类 {@link CardItem} 不对称。
     * 覆写后两个牌根类走**同一份**判据({@link TemporaryCardUtil#isTemporary}),
     * 与「覆写体只允许委托共用判据」的既有约定一致(见类内临时牌段注释)。
     */
    @Override
    public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        if (TemporaryCardUtil.isTemporary(stack)) return false;
        return super.onDroppedByPlayer(stack, player);
    }

    /**
     * 不可放进「物品内的容器」:临时效果牌同样一律拒绝。
     *
     * <p>1.21.1 的栈级钩子 {@code canFitInsideContainerItems(ItemStack)} 是潜影盒 GUI 槽
     * ({@code ShulkerBoxSlot#mayPlace},它**覆写** {@code Slot#mayPlace} 且不调 super ⇒ 槽位 mixin
     * 对它无效)、潜影盒自动化面({@code ShulkerBoxBlockEntity#canPlaceItemThroughFace})、
     * 收纳袋({@code BundleItem} / {@code BundleContents})与 NeoForge 组件容器
     * ({@code ComponentItemHandler#isItemValid})的**唯一**判据 —— 本类未覆写它时,
     * 临时效果牌可从这四条路径进入容器并长期留存(到期清理只扫主物品栏 + 副手)。
     * 覆写后与 {@link CardItem} 走**同一份**判据,两线入口清零。
     */
    @Override
    public boolean canFitInsideContainerItems(ItemStack stack) {
        return TemporaryCardUtil.fitsInsideContainer(stack, super.canFitInsideContainerItems(stack));
    }
}
