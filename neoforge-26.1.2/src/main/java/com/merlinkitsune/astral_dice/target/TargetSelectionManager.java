package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem;
import com.merlinkitsune.astral_dice.item.sign.AiTargetSignItem;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.starengine.target.SelfTargetable;

import com.merlinkitsune.starengine.target.HoldToSelect;

import com.merlinkitsune.astral_dice.event.EventAnimationLock;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.network.TargetSelectCancelPayload;
import com.merlinkitsune.astral_dice.network.TargetSelectClosePayload;
import com.merlinkitsune.astral_dice.network.TargetSelectConfirmPayload;
import com.merlinkitsune.astral_dice.network.TargetSelectStartPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.target.SelectorTargets;
import com.merlinkitsune.starengine.target.SignSelectionGate;
/**
 * 目标选择器服务端管理器（权威）。
 *
 * 每名玩家至多一个选择会话（token 随机、可被新会话替换）。流程：
 * 1. 触发方调用 {@link #start}（自身前置校验由调用方完成）→ 创建会话并下发
 *    {@link TargetSelectStartPayload} 给客户端进入选择模式；
 * 2. 客户端确认 → {@link TargetSelectConfirmPayload} → {@link #confirm}：
 *    token/时效/目标类型/距离全部通过后**先发通用「已确认」提示**
 *    （{@code msg.astral_dice.target_select.applied}），再调用 {@link TargetSelectionAction#apply}
 *    施加效果 —— 客户端 actionbar 只有一槽位、同 tick 内后发者覆盖先发者，故动作自带的专属提示
 *    才是玩家实际看到的那条（无专属提示的动作仍显示通用提示；顺序说明见 {@link #confirm} 内注释）；
 *    距离/类型失败保留会话允许重新瞄准，token 失效/目标消失则清除会话；
 * 3. 客户端取消 → {@link TargetSelectCancelPayload} → {@link #cancel} 立即清除（便于重触发）；
 * 4. 会话收尾：**手持即选择**的动作（{@link HoldToSelect}，四张效果牌）每 tick 校验物品是否仍在主手、
 *    移出即取消且**无倒计时**；其余动作（立牌主动）按选择窗口超时取消（{@link PlayerTickEvent.Post}）。
 *    玩家登出 / 死亡一律自动清除。
 *
 * 距离上限:动作可通过 {@link TargetSelectionAction#radius()} 声明自己的锁定范围,未声明者取配置
 * {@link GameplayConstants#TARGET_SELECT_RADIUS}（默认 16，配置范围 1..32）;两者一律按前置库契约的
 * **32 格上限**夹取（配置上限不可突破），且**含垂直高度差**（用 {@link ServerPlayer#distanceToSqr} 的三维距离）。
 * 客户端射线半径仅用于 UX，服务端确认时按**本会话实际授予的半径**二次校验。
 *
 * <h2>26.1.2 移植说明（相对 {@code neoforge-1.21.1} 基准的平台改写点）</h2>
 * <ul>
 *   <li>{@code @EventBusSubscriber(modid = …)}：26.1.2 的该注解只剩 {@code value()/modid()}
 *       （{@code bus = Bus.MOD} 已删除），本类在 1.21.1 侧本来也没有写 {@code bus=}，故**无需改**；</li>
 *   <li>服务端 → 客户端发包仍走 {@code net.neoforged.neoforge.network.PacketDistributor#sendToPlayer}
 *       （26.1.2 只把「客户端 → 服务端」拆到了 {@code ClientPacketDistributor}，服务端方向 API 不变）；</li>
 *   <li>{@code TargetType} / {@code TargetSelectionRegistry} / {@code GameplayConstants} 取自前置库
 *       common 源集，26.1.2 侧逐字可用；</li>
 *   <li>{@code PlayerTickEvent.Post} / {@code PlayerEvent.PlayerLoggedOutEvent} /
 *       {@code LivingDeathEvent} / {@code Level#getEntity(int)} / {@code Level#getGameTime()} /
 *       {@code Level#isClientSide()} 在 26.1.2 签名与 1.21.1 相同，逐字可用
 *       （已对 {@code minecraft-patched-26.1.2.109-sources.jar} 核对：
 *       {@code Level.java: public abstract @Nullable Entity getEntity(int id)}、
 *       {@code Level#getGameTime()} 见该类 "Level time" 诊断行、{@code Level#isClientSide()} 同名同形）。</li>
 * </ul>
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class TargetSelectionManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(TargetSelectionManager.class);

    /**
     * 选择半径的**契约上限**（格）。前置库 {@code TargetSelectionAction#radius()} 的契约写明
     * 「配置上限 32 不可突破」，故显式声明更大范围的动作用本值夹取；配置值仍是**缺省**范围。
     */
    private static final double MAX_SELECT_RADIUS = 32.0D;

    /**
     * **加成后**会话半径的硬上限(格)= {@link SelectorRangeModifiers#MAX_ENHANCED_RADIUS}
     * (2026-10-03 用户裁决「两处 +50% 相加」⇒ LV5 活体书页 24 × 2.0 = 48)。
     * ⚠️ 与上面那个**声明值**契约上限分开:声明值仍不得越 32,加成只放大会话半径。
     */
    private static final double MAX_ENHANCED_RADIUS = SelectorRangeModifiers.MAX_ENHANCED_RADIUS;

    /** 选择会话（纯内存，瞬态） */
    public static final class Session {
        public final int token;
        public final String actionId;
        public final TargetType targetType;
        public final double radius;
        public final long expireTick;
        /**
         * 本次会话是否允许对自身使用（{@link SelfTargetable#allowSelf()} 的取值，启动时快照）。
         *
         * <p>随 {@link TargetSelectStartPayload} 一起下发，客户端据此决定 actionbar 口径与右键行为；
         * 服务端在 {@link #confirm} 里把它交给
         * {@link SelectorTargets#matches(TargetType, Player, LivingEntity, boolean)} —— 该重载只在
         * 「会话允许自身 + 目标就是选择者」时放行（前置库 {@link TargetType#matches} 始终排除自身，
         * 故放行必须发生在消费方；当前实现者为三张可自用的效果牌动作（`express_delivery` / `luxury_feast` / `berserk`，2026-09-25 起）与史莱姆立牌 lulu 的「治愈粘液」（`lulu_healing_slime`）；1.21.1 侧另有 `ren_privilege`，但游戏大师立牌 ren 尚未迁移到 26.1.2 线）。
         */
        public final boolean allowSelf;

        /**
         * 本会话是否由「主手手持物品」驱动（{@link HoldToSelect}，2026-09-25 用户裁决「手持即选择」）。
         *
         * <p>为真时**没有倒计时**：{@code expireTick} 固定 0 且不参与任何判定，改为每 tick 校验物品是否
         * 仍在主手（见 {@link #tick}）；客户端据此不显示「（剩余 N 秒）」并使用「移出手持退出」的提示口径。
         * 当前为真的动作 = 四张效果牌 {@code express_delivery} / {@code luxury_feast} /
         * {@code you_have_i_have} / {@code berserk}。
         */
        public final boolean holdToSelect;
        private final boolean requiresDice;
        private int[] eligibleTargetIds;

        Session(int token, String actionId, TargetType targetType, double radius, long expireTick,
                boolean allowSelf, boolean holdToSelect, boolean requiresDice) {
            this.token = token;
            this.actionId = actionId;
            this.targetType = targetType;
            this.radius = radius;
            this.expireTick = expireTick;
            this.allowSelf = allowSelf;
            this.holdToSelect = holdToSelect;
            this.requiresDice = requiresDice;
        }
    }

    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();

    /**
     * 「手持即选择」的抑制闩：玩家 → 被显式取消过的动作 id。
     *
     * <p>手持语义下会话会自动重开，若不管，按 J / 下蹲+右键取消只会在下一 tick 原样弹回来（形同虚设）。
     * 故显式取消后记一条闩：**同一动作在牌被移出主手之前不再自动开局**；玩家把牌移出主手
     * （`tick` 里检测到主手不再持有该动作对应的牌）即解除，再握回来就能重新开局。
     */
    private static final Map<UUID, String> HOLD_SUPPRESSED = new ConcurrentHashMap<>();

    private TargetSelectionManager() {
    }

    /** 玩家当前是否处于目标选择会话中（供立牌触发守卫 / 测试断言使用） */
    public static boolean isSelecting(Player player) {
        return player != null && SESSIONS.containsKey(player.getUUID());
    }
    /**
     * 玩家当前是否处于**由按键开启的**选择会话中（= 有会话且**不是**「手持即选择」类）。
     *
     * <p>供 {@code BaseSignItem.performSkill} 的第 2 / 6 步使用，用途是把「手持即选择」会话排除在外：
     * ① 第 2 步 —— 主手握着选择器类效果牌（活体书页等）时，该自持会话不应拦住立牌主动技能键；
     * ② 第 6 步 —— 若仍按 {@link #isSelecting} 判定，握着效果牌放出的技能会被误判成
     *    「本次主动开了选择会话 ⇒ 冷却等确认后再起」⇒ **技能不进冷却**。
     */
    public static boolean isSelectingByKey(Player player) {
        if (player == null) return false;
        Session session = SESSIONS.get(player.getUUID());
        return session != null && !session.holdToSelect;
    }

    /**
     * 该「手持即选择」动作此刻是否被抑制（玩家显式取消过、且还没把牌移出主手）。
     *
     * <p>由 {@code BaseEffectCardItem#tickHeldSelector} 在自动开局前查询；解除时机见 {@link #tick}。
     */
    public static boolean isHoldSuppressed(Player player, String actionId) {
        return player != null && actionId != null
                && actionId.equals(HOLD_SUPPRESSED.get(player.getUUID()));
    }

    /** 清除玩家的会话与抑制闩（登出 / 死亡 / 测试脚手架共用） */
    private static void clearSessionState(Player player) {
        clearPendingSelection(player);
        HOLD_SUPPRESSED.remove(player.getUUID());
    }

    /** 选中的目标失效时，只结束本次选择，保留玩家此前对手持牌的取消。 */
    private static void clearPendingSelection(Player player) {
        SESSIONS.remove(player.getUUID());
        SignSelectionGate.clear(player);
    }

    /** 测试辅助:直接清除玩家选择会话（仅 SignSkillTests 等测试使用） */
    public static void cancelSessionForTests(Player player) {
        if (player != null) {
            clearSessionState(player);
        }
    }

    /**
     * 测试辅助:当前会话 token（无会话返回 {@code -1}）。
     *
     * <p>供自动化测试/探针在服务端直接驱动确认路径 —— {@link #confirm} 必须携带与会话一致的 token，
     * 而 token 只存在于 {@code SESSIONS} 内部；本方法只把它读出来，**不做任何状态变更**。
     */
    public static int sessionTokenForTests(Player player) {
        Session session = (player == null) ? null : SESSIONS.get(player.getUUID());
        return session == null ? -1 : session.token;
    }

    /**
     * 触发目标选择模式（服务端）。
     *
     * @return 是否成功进入选择模式（动作未注册/目标不可用返回 false）
     */
    public static boolean start(ServerPlayer player, String actionId) {
        return start(player, actionId, false);
    }

    public static boolean start(ServerPlayer player, String actionId, boolean requiresDice) {
        if (player.isSpectator()) return false;
        if (requiresDice && !CurioSlotUtil.hasDiceEquipped(player)) return false;
        // 2026-10-29 用户裁决 D4（兜底）：事件动画窗内一律不许开目标选择会话 ——
        // 立牌 performSkill 与效果牌三处入口都各自先拦了，这里再兜一次，避免将来新增调用方绕过。
        if (EventAnimationLock.isAnimating(player)) {
            EventAnimationLock.notifyBlocked(player, "target_select_start");
            return false;
        }
        TargetSelectionAction action = TargetSelectionRegistry.get(actionId);
        if (action == null) {
            notifyActionBar(player, "msg.astral_dice.target_select.no_valid_action", ChatFormatting.RED);
            return false;
        }
        int token = ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
        // 该会话的锁定范围 = 动作声明的范围(缺省 = 配置值),按契约上限 {@value #MAX_SELECT_RADIUS} 格夹取。
        double declaredRadius = Math.max(1.0, Math.min(action.radius(), MAX_SELECT_RADIUS));
        // 玩家侧加成:探天卫星筹码常驻 +50%(仅效果牌)与「书页射程」状态
        // +50%(仅活体书页)按**相加**合并,再按 MAX_ENHANCED_RADIUS(64)夹取 —— 声明值的契约上限
        // 仍是 32,加成只放大**会话**半径;客户端射线/高亮与服务端确认都读这个夹取后的值。
        double radius = Math.min(SelectorRangeModifiers.apply(player, actionId, declaredRadius),
                MAX_ENHANCED_RADIUS);
        // 对自身使用的唯一来源（消费方侧接口，不改前置库）：实现 SelfTargetable 的动作才为 true
        // （当前 allowSelf=true 的动作 = 三张可自用效果牌 express_delivery / luxury_feast / berserk
        //  与 lulu_healing_slime；⚠️ 1.21.1 侧的 ren_privilege 因「游戏大师立牌 ren」尚未迁移到 26.1.2 线而未注册）。
        boolean allowSelf = action instanceof SelfTargetable selfTargetable && selfTargetable.allowSelf();
        // 「手持即选择」：实现 HoldToSelect 的动作**没有倒计时** —— expireTick 写 0，
        // 结算一律走 Session.holdToSelect 分支（每 tick 校验物品是否仍在主手）。
        boolean holdToSelect = action instanceof HoldToSelect;
        long expireTick = holdToSelect ? 0L
                : player.level().getGameTime() + (long) AstralGameplayConstants.SKILL_WAIT_SECONDS * 20L;
        Session session = new Session(token, actionId, action.targetType(), radius, expireTick, allowSelf, holdToSelect, requiresDice);
        SESSIONS.put(player.getUUID(), session);
        // 会话被替换:旧会话可能留下的「立牌门控待执行记录」必须一并清除(防跨会话误触发);
        // 新记录由调用方(立牌 performSkill / 效果牌 tickHeldSelector)在 start 成功后 arm。
        SignSelectionGate.clear(player);
        action.onStarted(player);

        LOGGER.debug("[Astral Dice][TargetSelection] start player={} action={} token={} type={} radius={} expire={} allowSelf={} hold={}",
                player.getName().getString(), actionId, token, action.targetType(), radius, expireTick, allowSelf,
                holdToSelect);
        PacketDistributor.sendToPlayer(player, new TargetSelectStartPayload(
                token, action.targetType().ordinal(), radius,
                holdToSelect ? 0 : (int) Math.max(1, expireTick - player.level().getGameTime()), actionId, allowSelf,
                holdToSelect));
        syncEligibleTargets(player, session);
        return true;
    }

    /** 客户端确认目标（由 {@link TargetSelectConfirmPayload} 调用） */
    public static void confirm(ServerPlayer player, int token, int targetId) {
        // The client closes on submit. Rejecting a matching token must also release the
        // server session so a held card can reopen if party relations changed in flight.
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.token != token) {
            LOGGER.warn("[Astral Dice][TargetSelection] confirm FAIL: token_mismatch player={} token={}",
                    player.getName().getString(), token);
            notifyActionBar(player, "msg.astral_dice.target_select.action_missing", ChatFormatting.RED);
            return;
        }
        if (!session.holdToSelect && player.level().getGameTime() >= session.expireTick) {
            SESSIONS.remove(player.getUUID());
            // 确认时已过期 ⇒ 该次主动等同未使用:门控记录一并清除
            SignSelectionGate.clear(player);
            LOGGER.warn("[Astral Dice][TargetSelection] confirm FAIL: expired player={} token={}",
                    player.getName().getString(), token);
            notifyActionBar(player, "msg.astral_dice.target_select.action_missing", ChatFormatting.RED);
            return;
        }
        if (!(player.level().getEntity(targetId) instanceof LivingEntity target) || !target.isAlive()) {
            LOGGER.warn("[Astral Dice][TargetSelection] confirm FAIL: target_invalid player={} token={} targetId={}",
                    player.getName().getString(), token, targetId);
            notifyActionBar(player, "msg.astral_dice.target_select.invalid_target", ChatFormatting.RED);
            clearPendingSelection(player);
            return;
        }
        // 类玩家生物放行（附属注册面）：前置库原判据 或 「会话要玩家 + 目标是类玩家生物」
        if (!matchesTarget(session, player, target)) {
            LOGGER.warn("[Astral Dice][TargetSelection] confirm FAIL: target_type_mismatch player={} token={} target={}({})",
                    player.getName().getString(), token, targetId, target.getName().getString());
            notifyActionBar(player, "msg.astral_dice.target_select.invalid_target", ChatFormatting.RED);
            clearPendingSelection(player);
            return;
        }
        double distSq = player.distanceToSqr(target);
        // 服务端确认校验按**本会话实际授予的半径**（= 动作声明值夹取后的结果）执行；
        // 2026-10-08 用户裁决引入小于配置值的声明半径（各牌初始射程 16 / 24 / 32），故此处不再
        // 取 max(配置, 会话半径)：会话半径即唯一判据 ⇒ 服务端确认与客户端 UX（准星射线 / 半径高亮）
        // 同源；高于配置默认值的有效射程也不会被配置默认值 16 拦下。
        double maxDist = com.merlinkitsune.astral_dice.target.TargetRangeRules.usesVisualRangeFor(session.targetType, player, target)
                ? com.merlinkitsune.astral_dice.target.TargetRangeRules.ALLY_VISUAL_RANGE
                : session.radius;
        if (!com.merlinkitsune.astral_dice.target.TargetRangeRules.withinRange(session.targetType, session.radius, player, target)) {
            LOGGER.warn("[Astral Dice][TargetSelection] confirm FAIL: target_too_far player={} token={} target={}({}) dist={} max={}",
                    player.getName().getString(), token, targetId, target.getName().getString(),
                    Math.sqrt(distSq), maxDist);
            notifyActionBar(player, "msg.astral_dice.target_select.target_too_far", ChatFormatting.RED);
            clearPendingSelection(player);
            return;
        }

        if (session.requiresDice && !CurioSlotUtil.hasDiceEquipped(player)) {
            cancel(player, "no_dice");
            return;
        }
        SESSIONS.remove(player.getUUID());
        TargetSelectionAction action = TargetSelectionRegistry.get(session.actionId);
        if (action == null) {
            // 动作不可用 ⇒ 该次主动无法恢复:丢弃门控记录(等同未使用)
            SignSelectionGate.clear(player);
            LOGGER.warn("[Astral Dice][TargetSelection] confirm FAIL: action_missing player={} token={} action={}",
                    player.getName().getString(), token, session.actionId);
            notifyActionBar(player, "msg.astral_dice.target_select.no_valid_action", ChatFormatting.RED);
            return;
        }

        LOGGER.debug("[Astral Dice][TargetSelection] confirm token={} target={}({}) dist={} action={} -> SUCCESS",
                token, targetId, target.getName().getString(), Math.sqrt(distSq), session.actionId);
        // 通用「已确认」提示**必须**在施效之前发出(2026-09-25 F8 修复):客户端 actionbar 只有一格
        // (starengine 的 ActionBarManager 为单槽位,show() 直接覆盖),同一 tick 内**后发者覆盖先发者**;
        // 而各动作的专属提示(bonnie_undercover_applied / haiqing_weak_mark_applied / ren_privilege_applied 等)
        // 都在 apply 里发出 ⇒ 只有让通用提示先发,玩家才看得到专属提示;无专属提示的动作照旧显示通用提示。
        notifyActionBar(player, "msg.astral_dice.target_select.applied", ChatFormatting.YELLOW, target.getDisplayName());
        action.apply(player, target);
        // 立牌主动技能前置门控:由立牌登记的会话在**确认成功**后才恢复原流程剩余步骤
        // (风扇筹码发牌 + 立牌主动响应事件/默认提示);非立牌会话无记录 ⇒ 空操作。
        com.merlinkitsune.astral_dice.item.sign.BaseSignItem.resumeGatedActiveSkill(player, session.actionId);
    }

    /** 客户端确认地面 3D 定位标选点（R2）。 */
    public static void confirmGround(ServerPlayer player, int token, net.minecraft.world.phys.Vec3 hitPos,
                                     net.minecraft.core.BlockPos blockPos, net.minecraft.core.Direction face) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.token != token) {
            notifyActionBar(player, "msg.astral_dice.target_select.action_missing", ChatFormatting.RED);
            return;
        }
        if (!session.holdToSelect && player.level().getGameTime() >= session.expireTick) {
            SESSIONS.remove(player.getUUID());
            SignSelectionGate.clear(player);
            notifyActionBar(player, "msg.astral_dice.target_select.action_missing", ChatFormatting.RED);
            return;
        }
        if (!com.merlinkitsune.astral_dice.target.GroundTargetActions.isGroundAction(session.actionId)) {
            return;
        }
        if (session.requiresDice && !CurioSlotUtil.hasDiceEquipped(player)) {
            cancel(player, "no_dice");
            return;
        }
        boolean ok = switch (session.actionId) {
            case com.merlinkitsune.astral_dice.target.GroundTargetActions.SOURI_ACTION ->
                    com.merlinkitsune.astral_dice.item.sign.SouriSignItem.confirmGroundPlace(player, blockPos);
            case com.merlinkitsune.astral_dice.target.GroundTargetActions.SHERRY_ACTION ->
                    com.merlinkitsune.astral_dice.item.sign.SherrySignItem.confirmGroundThrow(player, hitPos);
            case com.merlinkitsune.astral_dice.target.GroundTargetActions.SYKES_ACTION ->
                    com.merlinkitsune.astral_dice.item.sign.SykesSignItem.confirmGroundSummon(player, blockPos);
            default -> false;
        };
        if (ok) {
            SESSIONS.remove(player.getUUID());
            com.merlinkitsune.astral_dice.item.sign.BaseSignItem.resumeGatedActiveSkill(player, session.actionId);
        } else {
            // 服务端复核失败（如目标瞬间离开或方块变更）：结束会话并通知客户端退出，防止客户端卡死。
            SESSIONS.remove(player.getUUID());
            SignSelectionGate.clear(player);
            PacketDistributor.sendToPlayer(player, new TargetSelectClosePayload(session.token));
        }
    }

    /** 客户端取消（由 {@link TargetSelectCancelPayload} 调用；token 不匹配时忽略） */
    public static void cancel(ServerPlayer player, int token) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        if (session.token != token) {
            LOGGER.warn("[Astral Dice][TargetSelection] cancel ignored: token_mismatch player={} token={}",
                    player.getName().getString(), token);
            return;
        }
        SESSIONS.remove(player.getUUID());
        // 取消 ⇒ 该次主动等同未使用:门控记录一并清除
        SignSelectionGate.clear(player);
        // 手持即选择类会话被**显式取消**(J / 下蹲+右键)后加抑制闩:牌还在手里,下一 tick 会立刻自动重开,
        // 那样「取消」就形同虚设 ⇒ 先记下「本次持握不再自动开局」,等玩家把牌移出主手再解除(见 tick)。
        if (session.holdToSelect) {
            HOLD_SUPPRESSED.put(player.getUUID(), session.actionId);
            LOGGER.debug("[Astral Dice][TargetSelection] hold suppressed player={} action={} (release the card to re-arm)",
                    player.getName().getString(), session.actionId);
        }
        LOGGER.debug("[Astral Dice][TargetSelection] cancel token={} player={}", token, player.getName().getString());
    }

    /**
     * 服务端强制清场（2026-10-29 用户裁决 D5）：忽略 token，把该玩家**已打开**的会话直接作废 ——
     * 不 {@code apply}、不恢复立牌门控流程（{@link SignSelectionGate#clear}）。
     *
     * <p>与 {@link #cancel(ServerPlayer, int)} 的区别：那条是「玩家主动取消」，对「手持即选择」会话会
     * 落手持抑制闩；这里是动画窗强拆，**不落**抑制闩 —— 窗结束后 {@code tickHeldSelector} 自然重新开局，
     * 否则玩家得先把牌移出主手才能再用（用户裁决 D4「窗结束即可用」）。
     *
     * <p>服务端清场后**必须**给该玩家回一个 {@link TargetSelectClosePayload}：否则
     * 客户端 {@code TargetSelectionClient} 仍自认在选择模式、继续吞鼠标（攻击键被接管），直到玩家自己
     * 点击或本地超时。带会话 token 下发，客户端只在 token 仍匹配时退出。
     */
    public static void cancel(ServerPlayer player, String reason) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null) return;
        SignSelectionGate.clear(player);
        PacketDistributor.sendToPlayer(player, new TargetSelectClosePayload(session.token));
        LOGGER.debug("[Astral Dice][TargetSelection] force-clear player={} action={} reason={}",
                player.getName().getString(), session.actionId, reason);
    }

    /**
     * 会话维持/清理（由 {@link PlayerTickEvent.Post} 驱动）。
     *
     * <p>两条互斥的收官口径：
     * <ul>
     *   <li><b>手持即选择</b>（{@code session.holdToSelect}，四张效果牌）—— **没有倒计时**，每 tick 只校验
     *       {@link HoldToSelect#stillHeld}：物品离开主手即取消会话并丢弃门控记录（日志 reason=released）；</li>
     *   <li>其余（立牌主动技能）—— 仍是选择窗口超时（{@code expireTick}）到期即取消。</li>
     * </ul>
     */
    static void tick(Player player) {
        if (player.level().isClientSide()) return;
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.isSpectator()) {
            cancel(serverPlayer, "spectator");
            return;
        }
        // 抑制闩:只有当主手**不再**持有那条被取消的动作对应的牌时才解除(移出手持 = 玩家明确放手)
        String suppressed = HOLD_SUPPRESSED.get(player.getUUID());
        if (suppressed != null) {
            TargetSelectionAction suppressedAction = TargetSelectionRegistry.get(suppressed);
            if (!(suppressedAction instanceof HoldToSelect hold) || !hold.stillHeld(player)) {
                HOLD_SUPPRESSED.remove(player.getUUID());
                LOGGER.debug("[Astral Dice][TargetSelection] hold suppression cleared player={} action={}",
                        player.getName().getString(), suppressed);
            }
        }
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        if (session.holdToSelect) {
            TargetSelectionAction action = TargetSelectionRegistry.get(session.actionId);
            if (action instanceof HoldToSelect hold && !hold.stillHeld(player)) {
                // 移出手持 ⇒ 该次出牌等同未使用:门控记录一并清除,卡牌不消耗
                SESSIONS.remove(player.getUUID());
                SignSelectionGate.clear(player);
                LOGGER.debug("[Astral Dice][TargetSelection] cleared player={} token={} reason=released",
                        player.getName().getString(), session.token);
                return;
            }
        } else if (player.level().getGameTime() >= session.expireTick) {
            SESSIONS.remove(player.getUUID());
            // 超时(选择窗口内未确认)⇒ 该次主动等同未使用:门控记录一并清除
            SignSelectionGate.clear(player);
            LOGGER.debug("[Astral Dice][TargetSelection] expired token={} player={}", session.token, player.getName().getString());
            return;
        }
        if (usesServerEligibility(session) && player instanceof ServerPlayer serverPlayer
                && player.tickCount % 5 == 0) {
            syncEligibleTargets(serverPlayer, session);
        }
    }

    private static boolean isHackerSession(Session session) {
        return com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.ACTION_ID.equals(session.actionId);
    }

    private static boolean isEmaSession(Session session) {
        return com.merlinkitsune.astral_dice.item.sign.EmaSignItem.ACTION_ID.equals(session.actionId);
    }

    private static boolean isMisakiSession(Session session) {
        return com.merlinkitsune.astral_dice.item.sign.MisakiSignItem.ACTION_ID.equals(session.actionId);
    }

    private static boolean syncsPlayerTargets(Session session) {
        return isHackerSession(session) || isEmaSession(session) || isMisakiSession(session)
                || AiTargetSignItem.supports(session.actionId)
                || BaseEffectCardItem.selectorFilter(session.actionId) != null;
    }

    private static boolean usesServerEligibility(Session session) {
        return session.targetType == TargetType.PLAYER_OR_REGISTERED || syncsPlayerTargets(session);
    }

    private static boolean matchesTarget(Session session, Player selector, LivingEntity target) {
        if (selector.isSpectator() || target.isSpectator()) return false;
        if (AiTargetSignItem.supports(session.actionId)) {
            return AiTargetSignItem.canSelect(session.actionId, selector, target);
        }
        if (isMisakiSession(session)) {
            return com.merlinkitsune.astral_dice.item.sign.MisakiSignItem.canTarget(selector, target);
        }
        if (isEmaSession(session)) {
            return com.merlinkitsune.astral_dice.item.sign.EmaSignItem.canTarget(selector, target);
        }
        if (isHackerSession(session)) {
            return com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.isTeleportTarget(selector, target);
        }
        var filter = BaseEffectCardItem.selectorFilter(session.actionId);
        if (filter != null) {
            return (target != selector || session.allowSelf) && !target.isSpectator() && filter.test(selector, target);
        }
        return SelectorTargets.matches(session.targetType, selector, target, session.allowSelf)
                || PlayerLikeTargets.matchesSelection(session.targetType, selector, target);
    }

    private static void syncEligibleTargets(ServerPlayer player, Session session) {
        if (!usesServerEligibility(session) || player.connection == null
                || !player.connection.hasChannel(com.merlinkitsune.astral_dice.network.TargetSelectEligibilityPayload.TYPE)) return;
        boolean includePlayers = syncsPlayerTargets(session);
        double searchRadius = com.merlinkitsune.astral_dice.target.TargetRangeRules.supportsAllyVisualRange(session.targetType)
                ? Math.max(session.radius, com.merlinkitsune.astral_dice.target.TargetRangeRules.ALLY_VISUAL_RANGE)
                : session.radius;
        int[] ids = RadiusTargets.find(player.level(), LivingEntity.class, player.position(), searchRadius,
                target -> (includePlayers || !(target instanceof Player))
                        && target.isAlive() && !target.isSpectator()
                        && matchesTarget(session, player, target)
                        && com.merlinkitsune.astral_dice.target.TargetRangeRules.withinRange(session.targetType, session.radius, player, target))
                .stream().mapToInt(LivingEntity::getId).sorted().toArray();
        if (java.util.Arrays.equals(session.eligibleTargetIds, ids)) return;
        session.eligibleTargetIds = ids;
        PacketDistributor.sendToPlayer(player, new com.merlinkitsune.astral_dice.network.TargetSelectEligibilityPayload(session.token, ids));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        tick(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide()) return;
        Session session = SESSIONS.get(player.getUUID());
        clearSessionState(player);
        if (session != null) {
            LOGGER.debug("[Astral Dice][TargetSelection] cleared player={} token={} reason=logout",
                    player.getName().getString(), session.token);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        Session session = SESSIONS.get(player.getUUID());
        clearSessionState(player);
        if (session != null) {
            LOGGER.debug("[Astral Dice][TargetSelection] cleared player={} token={} reason=death",
                    player.getName().getString(), session.token);
        }
    }

    // 服务端 ActionBar 反馈统一入口（黄色；错误红色）
    private static void notifyActionBar(Player player, String langKey, ChatFormatting color, Object... args) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        Component msg = Component.translatable(langKey, args).withStyle(color);
        ActionBars.send(serverPlayer, msg);
    }
}
