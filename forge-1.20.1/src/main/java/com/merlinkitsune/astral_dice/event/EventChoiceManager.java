package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import com.merlinkitsune.astral_dice.network.EventChoiceCloseMessage;
import com.merlinkitsune.astral_dice.network.EventChoiceStartMessage;
import com.merlinkitsune.astral_dice.network.EventChoiceTickMessage;
import com.merlinkitsune.astral_dice.network.ModNetwork;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 大侦探立牌的服务端事件选择会话。候选保存在服务端，客户端只发送选择结果。
 * 确认后关闭界面并走事件分发流程。超时、死亡或下线时处理第一个候选。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class EventChoiceManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(EventChoiceManager.class);

    /** 选项个数（固定 2 个）。 */
    public static final int OPTION_COUNT = 2;

    /** 等待期 = 15 秒（用户裁决；**不复用**库里 {@code AstralGameplayConstants.SKILL_WAIT_SECONDS}=30，那是目标选择器的）。 */
    public static final int CHOICE_TIMEOUT_TICKS = 15 * 20;

    private static final Map<UUID, Session> SESSIONS = new ConcurrentHashMap<>();

    /** A shop must not replace a pending event choice and force the default option. */
    public static boolean isChoosing(ServerPlayer player) {
        return player != null && SESSIONS.containsKey(player.getUUID());
    }

    private EventChoiceManager() {
    }

    /** 一次未决的选择（每个玩家最多一个）。 */
    private static final class Session {
        final int token;
        final EventChoicePage page;
        final ResourceLocation firstEvent;
        final ResourceLocation secondEvent;
        /** 超时时刻（{@code level.getGameTime()} 口径）。 */
        final long expireTick;
        /** 已定选项索引：-1 = 未定；>=0 = 已确认/已被强制（此后不再接受新的确认与超时结算）。 */
        int resolving = -1;
        /**
         * 最近一次**已下发**给客户端的剩余秒数（-1 = 还没发过）。
         *
         * <p>只在「秒数变化」时下发倒计时包（15 秒等待期共约 16 包，而不是每 tick 一包）；
         * 首次 tick 时 remaining≈299 ⇒ seconds=15，客户端开局即显示 {@code 0:15}。
         */
        int syncedSecond = -1;

        Session(int token, ResourceLocation firstEvent, ResourceLocation secondEvent, long expireTick, EventChoicePage page) {
            this.page = page;
            this.token = token;
            this.firstEvent = firstEvent;
            this.secondEvent = secondEvent;
            this.expireTick = expireTick;
        }

        ResourceLocation chosen() {
            return resolving == 0 ? firstEvent : secondEvent;
        }
    }

    /**
     * 立牌主动技能入口：抽 2 个事件选项并打开选择界面。
     *
     * @return true = 已开会话并下发界面；false = 事件池为空，或同玩家已有**未结算**会话
     *         （后者不重复开会话、不重复结算）
     */
    public static boolean start(ServerPlayer player) {
        var sign = SignEquipCheck.findActiveSign(player, ModItems.FANNY_SIGN.get());
        if (sign.isEmpty()) return false;
        // 2026-10-29 用户裁决 D4（兜底）：事件卡动画窗口期内不得开选择界面 —— 否则界面会盖在弹卡动画之上，
        // 玩家在动画尚未结算时确认，等于让「事件的选择」抢在「事件的效果」之前生效。
        // 正常路径已由 BaseSignItem#performSkill 的同一判定拦下并提示，这里只兜「将来新增的调用方」。
        if (EventAnimationLock.isAnimating(player)) {
            LOGGER.info("AP_EVENT_ANIM: block:{}:{}", player.getGameProfile().getName(), "event_choice_start");
            ActionBars.deny(player, EventAnimationLock.NOTICE_KEY);
            return false;
        }
        // 闸门（2026-10-11 code_review 非阻塞项）：同玩家**已有未结算会话**时拒绝再次开启。
        // 否则二次按键会直接覆盖 SESSIONS 里的旧会话（旧会话的倒计时/强制结算从此失联），
        // 且客户端会连开两个选择界面。返回 false ⇒ 本次主动技能未开会话、不结算。
        Session existing = SESSIONS.get(player.getUUID());
        if (existing != null && existing.resolving < 0) {
            LOGGER.warn("AP_EVENT_CHOICE: already_open:player={}", player.getGameProfile().getName());
            return false;
        }
        List<AstralEvent> pool = AstralEventRegistry.choicePool(player);
        if (pool.isEmpty()) {
            LOGGER.warn("AP_EVENT_CHOICE: pool_empty:player={}", player.getGameProfile().getName());
            return false;
        }
        int token = ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
        EventChoicePage page = SignPotentialUpgrade.isActive(player, sign)
                ? EventChoicePage.REFRESHABLE : EventChoicePage.STANDARD;
        draw(player, pool, token, player.level().getGameTime() + CHOICE_TIMEOUT_TICKS, page);
        return true;
    }

    /** 两次独立抽取，允许重复。刷新只替换当前候选，沿用会话和绝对截止时间。 */
    private static void draw(ServerPlayer player, List<AstralEvent> pool, int token, long expireTick,
                             EventChoicePage page) {
        AstralEvent first = AstralEventRegistry.pick(pool, player.getRandom());
        AstralEvent second = AstralEventRegistry.pick(pool, player.getRandom());
        Session session = new Session(token, first.id(), second.id(), expireTick, page);
        SESSIONS.put(player.getUUID(), session);
        int remaining = (int) (expireTick - player.level().getGameTime());
        ModNetwork.sendToPlayer(player, new EventChoiceStartMessage(token, first.id(), second.id(),
                first.defaultDurationTicks(), second.defaultDurationTicks(), remaining, page));
        LOGGER.info("AP_EVENT_CHOICE: open:{}:opt0={}:opt1={}:expire={}:page={}",
                token, first.id(), second.id(), expireTick, page);
    }

    /** 同一会话仅接受当前页的确认或刷新请求。 */
    public static void confirm(ServerPlayer player, int token, int optionIndex, EventChoicePage page) {
        Session session = SESSIONS.get(player.getUUID());
        // 刷新前发出的旧确认和重复刷新都不能操作新的一组候选。
        if (session == null || session.token != token || session.page != page || session.resolving >= 0) return;
        var sign = SignEquipCheck.findActiveSign(player, ModItems.FANNY_SIGN.get());
        if (sign.isEmpty()) {
            cancelFor(player, "stand_unavailable");
            return;
        }
        if (player.level().getGameTime() >= session.expireTick) {
            forceFirst(player, session, "timeout");
            return;
        }
        if (optionIndex == EventChoicePage.REQUEST_REFRESH) {
            if (session.page != EventChoicePage.REFRESHABLE) return;
            if (!SignPotentialUpgrade.isActive(player, sign)) {
                forceFirst(player, session, "potential_unavailable");
                return;
            }
            // 队伍成员可能已经变化，重新检查隐匿调查等事件的抽取条件。
            List<AstralEvent> pool = AstralEventRegistry.choicePool(player);
            if (pool.isEmpty()) {
                forceFirst(player, session, "empty_pool");
                return;
            }
            draw(player, pool, token, session.expireTick, EventChoicePage.REFRESHED);
            return;
        }
        if (optionIndex < 0 || optionIndex >= OPTION_COUNT) return;
        // 2026-10-29 用户裁决 D1：此处**不再**查询全局事件闸门（原 canStart / notifyBlocked 预判已删除）。
        // 理由：选择会话是「选中即生效」的主动技能，若被上一个事件的窗口拒掉，玩家看到的是
        // 「界面已选、点了确认却毫无反应」，且会话还被保留 15 秒 —— 比直接拒绝更糟。
        // 可接受副作用：本主动技能触发的事件**不占用**全服事件窗口，可与一个计时中的事件重叠；
        // 占用窗口的只剩「事件卡」入口（见 AstralEventDispatcher ⑤ 段），这类主动技能的节流靠技能自身冷却。
        // OPTION_COUNT 固定为 2：索引 0/1 直接对应 firstEvent/secondEvent。
        session.resolving = optionIndex;
        // ① 主动技能音效**不在此处重复播放**：2026-10-11 用户裁决改回「按技能键（使用立牌）瞬间即播」，
        //    由 FannySignItem#handleUse 经 BaseSignItem#performSkill 播放；确认时再播会叠一次。
        LOGGER.info("AP_EVENT_CHOICE: confirm:{}:pick={}:event={}", token, optionIndex, session.chosen());

        // 确认后同 tick 先关闭界面，再触发事件。
        SESSIONS.remove(player.getUUID(), session);
        ModNetwork.sendToPlayer(player, new EventChoiceCloseMessage(token));
        AstralEventDispatcher.trigger(player, player, session.chosen(), AstralEventTrigger.ACTIVE_SKILL,
                session.page == EventChoicePage.REFRESHED && SignPotentialUpgrade.isActive(player, sign));
    }

    /**
     * 客户端退出意图（2026-10-29 用户裁决 D1/D2）：<b>退出即结算</b> —— 玩家没选就退出了界面
     * （ESC 两段式后的退出 / 被别的界面顶掉 / 换维度），一律按「强制第一个选项」结算，
     * 而不是把这次主动技能白丢掉。
     *
     * <p>2026-10-29 用户裁决：任何形式的退出都强制触发第一个事件，故本方法由 {@code cancel} 改名并
     * 改为结算语义（原名只清会话 + 发 Close、不触发事件）；实现上直接转发 {@link #forceFirst}。
     *
     * <p><b>关于冷却（2026-10-29 复核口径，与 neo 线同一措辞）</b>：技能冷却 / 锁定由
     * {@code BaseSignItem#performSkill} 在**按下技能键那一刻**已写入，不因退出而回退
     * （大侦探非选择器类，走的就是这条路径；选择器类技能的冷却则在确认后的 apply 里才写入）。
     *
     * <p>幂等：会话不存在 / token 不匹配 / 已结算（{@code resolving >= 0}）一律只记机器行后忽略 ——
     * 退出包与服务端超时 / 死亡 / 登出的强制结算可能在同一 tick 竞态，迟到的退出包到这里时会话已经不在；
     * 客户端在「已确认」或「服务端关屏」状态下关界面也不再发包（见 {@code EventChoiceScreen}）。
     *
     * @param player 退出者
     * @param token  会话 token（必须与当前会话一致）
     * @param reason 机器行用的原因（客户端 ESC = {@code "esc"}，换维度 = {@code "dimension"}；原样透传）
     */
    public static void exitWithoutChoice(ServerPlayer player, int token, String reason) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.token != token || session.resolving >= 0) {
            LOGGER.info("AP_EVENT_CHOICE: cancel_ignored:{}:player={}:reason={}",
                    token, player.getGameProfile().getName(), reason);
            return;
        }
        forceFirst(player, session, reason);
    }

    /**
     * 强制取消（不看 token；用户裁决 2026-10-29 D5：事件卡动画开始那一刻，玩家已开着的选择界面必须让位）。
     *
     * <p>与 {@link #exitWithoutChoice} 的区别只在入口：本方法由服务端内部场景（动画起锁）调用，那里只知道「该玩家」
     * 而不知道会话 token。已结算（resolving >= 0）的会话不碰 —— 它的收尾由确认路径负责。
     */
    public static void cancelFor(ServerPlayer player, String reason) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.resolving >= 0) return;
        SESSIONS.remove(player.getUUID(), session);
        ModNetwork.sendToPlayer(player, new EventChoiceCloseMessage(session.token));
        LOGGER.info("AP_EVENT_CHOICE: cancel:{}:{}", session.token, reason);
    }

    /** 强制触发第一个选项（超时 / 死亡 / 登出）：不播主动技能音效，直接关界面并走事件触发流程。 */
    private static void forceFirst(Player player, Session session, String reason) {
        if (session.resolving >= 0) return;   // 玩家已确认 ⇒ 尊重其选择（会话由确认路径收尾）
        // 2026-10-29 P2 修复：`instanceof ServerPlayer` 的类型判断提到 `SESSIONS.remove` **之前** ——
        // 早退时不删会话、不置 resolving。原顺序（先删会话、再判类型）一旦在类型判断处早退，
        // 会话已消失、resolving 已置 0，这次强制结算永久丢失且无法重试；幂等语义不变
        // （resolving >= 0 与 remove 的 CAS 仍是两道闸门，日志行逐字不变）。
        // ⚠️ 1.20.1 侧：`PlayerEvent.PlayerLoggedOutEvent#getEntity()` 返回的是 {@code Player}（不是
        // ServerPlayer），登出路径正是靠这一处 instanceof 在**删会话之前**分流，故顺序不可互换。
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (!SignEquipCheck.isEquipped(player, ModItems.FANNY_SIGN.get())) {
            cancelFor(serverPlayer, "stand_unavailable");
            return;
        }
        // 2026-10-29 用户裁决 D1：强制结算（超时 / 死亡 / 登出）同样**不再**看全局闸门（口径同 confirm）。
        // 旧实现会在闸门拒绝时保留会话，导致「已超时但会话仍活着」—— 玩家随后被 already_open 永久拦住。
        if (!SESSIONS.remove(player.getUUID(), session)) return;
        session.resolving = 0;
        ModNetwork.sendToPlayer(serverPlayer, new EventChoiceCloseMessage(session.token));
        // 2026-10-29 P1 修复：候选集是**打开界面那一刻**的快照，15 秒窗口内队内侦探可能已卸下立牌 /
        // 离队，于是首选项到派发时已稳定失败（AP_EVENT_NO_DETECTIVE）—— 结算就白丢了。这里按
        // **同一判据**（AstralEventRegistry#dispatchableFor）复核一次：首选项不可派发 ⇒ 改派屏上的
        // 另一个选项；两个都不可派发才交回派发器按既有口径拒绝。不放宽任何派发条件（不伪造 tier、
        // 不跨来源、不触发界面上没出现过的事件）。
        ResourceLocation forced = firstDispatchable(serverPlayer, session);
        LOGGER.info("AP_EVENT_CHOICE: force:{}:pick=0:reason={}:event={}",
                session.token, reason, forced);
        if (!forced.equals(session.firstEvent)) {
            LOGGER.info("AP_EVENT_CHOICE: force_fallback:{}:from={}:to={}",
                    session.token, session.firstEvent, forced);
        }
        AstralEventDispatcher.trigger(serverPlayer, forced, AstralEventTrigger.ACTIVE_SKILL);
    }

    /**
     * 强制结算实际派发的事件：优先首选项；首选项此刻已不可派发时退回**同一屏上的**第二个选项。
     * 两者都不可派发 ⇒ 仍返回首选项（由派发器打既有 {@code AP_EVENT_NO_DETECTIVE} 机器行）。
     */
    private static ResourceLocation firstDispatchable(ServerPlayer player, Session session) {
        if (isDispatchable(player, session.firstEvent)) return session.firstEvent;
        if (isDispatchable(player, session.secondEvent)) return session.secondEvent;
        return session.firstEvent;
    }

    /** 与候选池 / 派发器同源的可派发判定（来源固定为 {@link AstralEventTrigger#ACTIVE_SKILL}）。 */
    private static boolean isDispatchable(ServerPlayer player, ResourceLocation eventId) {
        return AstralEventRegistry.get(eventId)
                .map(e -> AstralEventRegistry.dispatchableFor(player, e, AstralEventTrigger.ACTIVE_SKILL))
                .orElse(false);
    }

    /**
     * 15 秒等待期：① 向客户端同步**服务端权威**剩余 tick（倒计时唯一同源）；② 到期强制第一个选项。
     *
     * <p>2026-10-11 用户裁决「倒计时必须与 {@link #CHOICE_TIMEOUT_TICKS} 同源（以服务端剩余 tick 为准，
     * 别各算一套）」：客户端不再自行递减，改由本方法在**剩余秒数变化**时下发
     * {@link EventChoiceTickMessage}（≤16 包/会话）；这样即使玩家卡顿/掉帧，显示的也是服务端真实剩余秒数。
     */
    static void tick(Player player) {
        if (player.level().isClientSide()) return;
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.resolving >= 0) return;
        if (!SignEquipCheck.isEquipped(player, ModItems.FANNY_SIGN.get())) {
            if (player instanceof ServerPlayer server) cancelFor(server, "stand_unavailable");
            return;
        }
        long remaining = session.expireTick - player.level().getGameTime();
        if (remaining <= 0L) {
            forceFirst(player, session, "timeout");
            // 兜底（2026-10-29 D2/D5 同批）：过期判据成立之后**不得**再让会话留在表里。
            // forceFirst 只在「已结算 / remove 竞态失败」两种情况不清会话，后者会让本分支每 tick 空转，
            // 且玩家再按技能键会被 already_open 永久拦住（旧实现的「已超时但会话仍在」正是这种死角）。
            if (SESSIONS.remove(player.getUUID(), session)) {
                session.resolving = 0;
                LOGGER.warn("AP_EVENT_CHOICE: expire_dropped:{}:reason=timeout", session.token);
            }
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        int seconds = (int) ((remaining + 19L) / 20L);   // 向上取整：开局 299t ⇒ 15s
        if (seconds == session.syncedSecond) return;
        session.syncedSecond = seconds;
        ModNetwork.sendToPlayer(serverPlayer, new EventChoiceTickMessage(session.token, (int) remaining));
        LOGGER.info("AP_EVENT_CHOICE: countdown:{}:remaining={}:sec={}",
                session.token, remaining, seconds);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // 平台差异：1.20.1 的 PlayerTickEvent 每 tick 派发 START 与 END 两次 ⇒ 只认 END，避免重复结算。
        if (event.phase != TickEvent.Phase.END) return;
        tick(event.player);
    }

    /** 玩家死亡 ⇒ 强制第一个选项。 */
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        forceFirst(player, session, "death");
    }

    /** 玩家登出（退出游戏/服务器）⇒ 强制第一个选项。 */
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Session session = SESSIONS.get(event.getEntity().getUUID());
        if (session == null) return;
        forceFirst(event.getEntity(), session, "logout");
    }

    /**
     * 玩家换维度（传送门 / 跨维度 {@code /tp}）⇒ 强制第一个选项（2026-10-29 用户裁决 D1：
     * 「任何形式的退出」包含换维度）。客户端被维度切换遮罩顶掉时不一定来得及发退出包，
     * 故服务端必须有这条钩子；与客户端 exit 意图靠 {@link #forceFirst} 的幂等去重。
     *
     * <p>平台差异（1.20.1）：本监听器与同类既有监听器同写法 —— 类上已有
     * {@code @Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)}（默认 FORGE 总线），
     * 换维度事件就在该总线上，故只加 {@link SubscribeEvent}，不加 {@code bus = ...}。
     */
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Session session = SESSIONS.get(player.getUUID());
        if (session == null) return;
        exitWithoutChoice(player, session.token, "dimension");
    }
}
