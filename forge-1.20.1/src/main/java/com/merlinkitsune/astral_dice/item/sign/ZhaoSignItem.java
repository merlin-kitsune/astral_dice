package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.apiimpl.ActorTargets;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.MisfortuneEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.ZhaoBlessingEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.FuCardItem;
import com.merlinkitsune.astral_dice.item.card.HuoCardItem;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.starengine.target.SelfTargetable;
import com.merlinkitsune.starengine.item.CuriosCompat;
import com.merlinkitsune.starengine.target.SelectorTargets;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.SlotContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 风水师立牌(全局命名 {@code zhao};传奇品质)。
 *
 * <h2>被动「福祸相倚」</h2>
 * 骰战掷出的最终骰点:结果为 <b>1</b> ⇒ 佩戴者获得 1 张**符卡-祸**;结果为 <b>6</b> ⇒ 获得 1 张**符卡-福**。
 * 两张牌在发放那一刻就绑定获得者({@code ModDataComponents.OWNER_UUID}),他人无法使用。
 * 挂点 = {@code combat/DiceCombatEvents} 在攻击方骰点**定稿之后**(含上班族立牌的强制 6 等修正)
 * 调用 {@link #onDiceRollResult}(见该文件内的调用点注释)。
 *
 * <h2>被动「完美帮手」</h2>
 * 对**装备大当家立牌**({@code fen_sign})的玩家施加「白泽赐福」时,该玩家的「养精蓄锐」**直接全满**({@code MAX_RECHARGE} = 5 层)
 * —— 复用既有附件计数({@code ModAttachments#FEN_RECHARGE},与「使用治疗类效果牌 +1 层」同一条
 * {@link FenSignItem#addRecharge} 入口),**不新建任何效果**。
 *
 * <h2>主动「白泽赐福」</h2>
 * 目标选择器类技能({@link TargetType#PLAYER_OR_REGISTERED},可选玩家、注册生物或**自身**;按下主动键只开启选择会话,
 * 确认后才施效并起玩家级冷却):
 * <ol>
 *   <li>对目标施加「白泽赐福」({@code astral_dice:zhao_blessing};时长见下方「2 分钟延迟计时」);</li>
 *   <li>**同时**施法者获得 1 张符卡-福,并把自身持有的**全部**符卡-祸转换为等量符卡-福;</li>
 *   <li>目标装备大当家立牌 ⇒ 「养精蓄锐」全满(完美帮手)。</li>
 * </ol>
 *
 * <h2>「白泽赐福」的时长与移除</h2>
 * <b>需求</b>:白泽赐福**不再**以「骰神赐福结束」为移除时机;改为**固定 2:00 时长**,但计时必须
 * **等被施加者实施一次有效攻击(近战或远程,须命中)**之后才启动 —— 施加瞬间效果**立即生效**(溢出治疗转攻击力照常)。
 * <ul>
 *   <li><b>Phase 1 待启动</b>:施加时写 {@code zhao_blessing_timer_started=false},效果时长 =
 *       {@code ZhaoBlessingEffect#PENDING_DURATION_TICKS}({@code -1} = 原版无限时长
 *       ⇒ {@code tickDownDuration} 跳过 ⇒ **不走动**)。效果完全生效,只是没有倒计时。</li>
 *   <li><b>启动</b>:{@link #onBlessingTimerAttack} 由 {@code combat/DiceCombatEvents} 在
 *       **近战武器攻击 + 目标是骰神赐福合法目标**(与骰神赐福触发同一道闸门)时调用 ⇒ 写
 *       {@code timer_started=true} 并把时长改写为 {@link ZhaoBlessingEffect#DURATION_TICKS}(2400)。
 *       **只启动一次**:已启动后再攻击不重置、不回满。</li>
 *   <li><b>Phase 2 计时中</b>:原版每 tick 自行扣减;{@link #tickBlessing} 只做自检与收尾。</li>
 *   <li><b>移除</b>:剩余时长 ≤ 0(自然到期)⇒ {@link #endBlessing}。</li>
 * </ul>
 * <b>为什么不用 {@code MobEffectEvent.Expired}</b>:该事件在「效果被外力移除({@code ModEffectRemoval} /
 * 死亡 / 重连清场)」时**不触发**(先例:{@code item/HealingManager} 明确说明不可依赖),且原版对该事件的
 * 派发时机在 1.20.1 / 1.21.1 / 26.1.2 三线并不一致 ⇒ 本类**不**订阅它,一律以玩家级 tick 的
 * **时长读数**为唯一收尾判据(自检天然覆盖"外力移除"与"自然到期"两条路径)。
 *
 * <h2>溢出治疗 → 攻击力</h2>
 * 赐福期间该玩家的一切 {@code LivingEntity#heal} 治疗,只要请求量超过"离满血的缺口",
 * 溢出部分立即**等量**累加为玩家附件 {@code ModAttachments#ZHAO_OVERFLOW_BONUS}(整数)与
 * {@code #ZHAO_OVERFLOW_REMAINDER}(取整余数;{@link #onLivingHeal} → {@code addZhaoOverflowBonus};
 * 溢出 ≤ 0 什么都不做),由 {@code combat/DiceCombatModifiers} 的攻击力修饰器
 * 计入骰战攻击力;**效果被移除时**由 {@link #onZhaoBlessingRemoved} / {@link #tickBlessing} 自检
 * 幂等回收(唯一回收动作 = {@code clearOverflowBonus})。
 * ⚠️ 直接 {@code setHealth(...)} 的"绕过 heal()"路径不经过 {@link LivingHealEvent},不在覆盖范围内
 * (本线全部"加血"入口都走 {@code heal()},见 HealingManager / 瞬间治疗效果 / 生命恢复效果)。
 *
 * <h2>「心意相连」(由大当家立牌调用)</h2>
 * {@link #onAllyActiveSkill}:大当家立牌使用主动技能时,**同队**中装备风水师立牌的玩家各获得
 * 1 张符卡-福;**未组队时不生效**。仅收集在线的星之骰戏队员。
 *
 * <p>图标 = {@code images/风水师立牌.png}(实装路径 {@code textures/item/zhao_sign.png});
 * 主动效果图标复用同一张图({@code textures/mob_effect/zhao_blessing.png})。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class ZhaoSignItem extends BaseSignItem implements SignHooks.DiceJudgmentRoll {
    private static final Logger LOGGER = LoggerFactory.getLogger(ZhaoSignItem.class);

    /** 主动技能的动作 id（注册表键） */
    public static final String ACTION_ID = "zhao_blessing";

    /** 立牌的物品注册 id(锁定态/调试读数用) */
    public static final String SIGN_ID = AstralDiceMod.MODID + ":zhao_sign";

    /**
     * 「一次结算一次判定」的**实例内**标记(骰点 1/6 发牌去重)。
     *
     * <p>同一挥击命中多目标会多次进入伤害事件(见 {@code DiceCombatEvents} 的既有注释),故必须防重;
     * **禁止**把标记写进附件(会跨实例残留)。
     * 纯静态槽位、只在服务端主线程单次结算内有效、不持久化。
     * 同一 tick 内同一玩家的第二次判定视为同一次结算(不再发牌)。
     */
    private static final Set<LivingEntity> ACTIVE_COMPANION_ZHAO =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<LivingEntity> ACTIVE_ENTITY_BLESSINGS =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static LivingEntity lastJudgedEntity;
    private static long lastJudgedTick = Long.MIN_VALUE;

    /**
     * 「一次结算一次判定」的实例内占位。
     *
     * @return true = 本实例由本调用者判定(可以发牌);false = 同一结算已判定过(跳过,防重复发牌)
     */
    public static boolean tryClaimDiceJudgment(Player player) {
        return tryClaimDiceJudgment((LivingEntity) player);
    }

    public static boolean tryClaimDiceJudgment(LivingEntity entity) {
        if (entity == null) return false;
        long now = entity.level().getGameTime();
        if (entity == lastJudgedEntity && now == lastJudgedTick) return false;
        lastJudgedEntity = entity;
        lastJudgedTick = now;
        return true;
    }

    public static void trackCompanion(LivingEntity holder) {
        if (holder != null && !(holder instanceof Player) && !holder.level().isClientSide()) {
            ACTIVE_COMPANION_ZHAO.add(holder);
        }
    }

    public static void untrackCompanion(LivingEntity holder) {
        if (holder != null) {
            ACTIVE_COMPANION_ZHAO.remove(holder);
        }
    }

    public static void trackEntityBlessing(LivingEntity target) {
        if (target != null && !(target instanceof Player) && !target.level().isClientSide()) {
            ACTIVE_ENTITY_BLESSINGS.add(target);
        }
    }

    public static void untrackEntityBlessing(LivingEntity target) {
        if (target != null) {
            ACTIVE_ENTITY_BLESSINGS.remove(target);
        }
    }

    /**
     * 主动「白泽赐福」:选任意玩家(或对自身使用)⇒ 施加「白泽赐福」;施法者得 1 张符卡-福
     * 并把自身全部符卡-祸转为符卡-福。
     *
     * <p>必须用具名类:本动作要同时实现 {@link TargetSelectionAction} 与 {@link SelfTargetable}(自选目标)。
     */
    private static final class ZhaoBlessingAction implements TargetSelectionAction, SelfTargetable {
        @Override
        public String id() {
            return ACTION_ID;
        }

        @Override
        public TargetType targetType() {
            return TargetType.PLAYER_OR_REGISTERED;
        }

        @Override
        public boolean allowSelf() {
            return true;
        }

        @Override
        public void onStarted(ServerPlayer player) {
            // 进入选择模式瞬间的「请选择目标」提示(门控后提示点 = 会话开始,而非确认之后)
            sendSignActionBar(player, "msg.astral_dice.zhao_blessing_ready");
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            if (!applyBlessing(player, target)) return;
            CurrentCoreChipItem.onActiveSkillUsed(player);
            LOGGER.debug("[Astral Dice][TargetSelection] {} applied to {}({}) by {} self={}",
                    ACTION_ID, target.getId(), target.getName().getString(), player.getName().getString(),
                    target == player);
        }
    }

    static {
        // 目标选择器动作注册(类加载即注册,与枪匠/游戏大师等选择器类立牌同一写法)
        TargetSelectionRegistry.register(new ZhaoBlessingAction());
    }

    public ZhaoSignItem(Properties properties) {
        super(properties);
    }

    // 目标选择器前置门控:按下主动键只开启选择会话并立即返回;确认合法目标后才由
    // resumeGatedActiveSkill 走「风扇筹码发牌 + 立牌主动响应事件」(冷却与充能由上面的 apply 写入)。
    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    /** 玩家或类玩家实体是否佩戴风水师立牌(被动"福祸相倚"/"完美帮手"/"心意相连"的佩戴判定) */
    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.ZHAO_SIGN.get());
    }

    @Override
    protected int actorLockTicks(LivingEntity actor) {
        return SignActiveTargetLocks.actorLockTicks(actor, SIGN_ID);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide() || holder instanceof Player
                || slotContext.cosmetic() || !"stand".equals(slotContext.identifier())) return;
        if (isEquipped(holder)) {
            trackCompanion(holder);
        }
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide() || holder instanceof Player) return;
        if (isEquipped(holder)) {
            trackCompanion(holder);
        }
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        untrackCompanion(holder);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  主动「白泽赐福」的施效
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * 施放「白泽赐福」(服务端权威;目标选择器确认与调试/测试入口共用同一实现)。
     *
     * @return 是否成功(目标必须是玩家或注册生物)
     */
    public static boolean applyBlessing(ServerPlayer caster, LivingEntity target) {
        return applyBlessing((LivingEntity) caster, target);
    }

    public static boolean applyBlessing(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || !isEquipped(caster)) return false;
        if (caster.level().isClientSide()) return false;
        boolean validTarget = caster instanceof ServerPlayer serverCaster
                ? SelectorTargets.matches(TargetType.PLAYER_OR_REGISTERED, serverCaster, target, true)
                : ActorTargets.matches(TargetType.PLAYER_OR_REGISTERED, caster, target, true);
        if (!validTarget) return false;
        LivingEntity receiver = target;

        // ① 状态机初始化:
        //    不再读骰神赐福;倒计时**未启动**(等被施加者首次有效攻击才启动,见 onBlessingTimerAttack)。
        if (ZhaoBlessingEffect.has(receiver)) endBlessing(receiver);
        ModAttachments.setZhaoBlessingActive(receiver, true);
        ModAttachments.setZhaoBlessingTimerStarted(receiver, false);
        // 新一轮赐福:溢出治疗加成从 0 起算(避免上一轮的残留被继承)
        clearOverflowBonus(receiver);
        // ② 施加「白泽赐福」(时长 = 未启动占位值;首次攻击时由状态机改写为 2400)
        // 若目标免疫效果被拦下,立即回滚状态且不发放符卡/不补大当家充能
        ZhaoBlessingEffect.apply(receiver);
        boolean active = ZhaoBlessingEffect.has(receiver);
        if (!active) {
            clearBlessingState(receiver);
            return false;
        }
        if (!(receiver instanceof Player)) {
            trackEntityBlessing(receiver);
        }
        // ③ 完美帮手:目标装备大当家立牌 ⇒ 养精蓄锐**直接全满**(5 层)。
        //    复用既有附件计数(ModAttachments#FEN_RECHARGE),不新建效果。
        if (FenSignItem.isEquipped(receiver)) {
            FenSignItem.fillRecharge(receiver);
        }
        // ④ 施法者:1 张符卡-福 + 自身全部符卡-祸 → 符卡-福
        FuCardItem.give(caster, caster, SignSkillUpgrade.ZHAO_CAST_FU_CARDS.value(caster, 1));
        int converted = HuoCardItem.convertAllToFu(caster);
        ChatNotices.sendToOther(caster, receiver, "msg.astral_dice.zhao_blessing_received",
                caster.getDisplayName());
        if (caster instanceof ServerPlayer serverCaster) {
            if (converted > 0 && serverCaster == receiver) Attempt.begin(serverCaster, "curse");
            ChatNotices.send(serverCaster, "msg.astral_dice.zhao_blessing_applied",
                    target.getDisplayName(), converted);
            startTargetActiveCooldown(serverCaster, receiver, SIGN_ID, true);
        } else {
            SignActiveTargetLocks.begin(caster, receiver, SIGN_ID);
        }
        return true;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  「白泽赐福」的玩家级状态机(2 分钟延迟计时)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * **有效攻击 → 启动 2 分钟倒计时**(由 {@code combat/DiceCombatEvents} 在「**任意攻击行为(近战/远程)命中**
     * 骰神赐福合法目标」时调用;挂在被施加者身上)。
     *
     * <p>幂等且**只启动一次**:已启动则直接返回 ⇒ 后续攻击不回满、不重置。
     * 未处于生效期(无 {@code active} 真值)时无操作。
     */
    public static void onBlessingTimerAttack(LivingEntity player) {
        if (player == null || player.level().isClientSide()) return;
        if (!ModAttachments.isZhaoBlessingActive(player)) return;
        if (!SignActiveTargetLocks.isTargetEffectEnabled(player, SIGN_ID)) {
            endBlessing(player);
            return;
        }
        if (ModAttachments.isZhaoBlessingTimerStarted(player)) return;
        ModAttachments.setZhaoBlessingTimerStarted(player, true);
        ZhaoBlessingEffect.startTimer(player);
        if (!ZhaoBlessingEffect.has(player)) {
            endBlessing(player);
            return;
        }
        LOGGER.debug("[Astral Dice][Zhao] 2 分钟倒计时启动(首次有效攻击): player={}",
                player.getName().getString());
    }

    /**
     * 玩家级 tick(由 {@code event/PlayerTickEvents} **每 tick** 驱动;仅服务端)。
     *
     * <p>职责(全部收敛在这里,保证"结束路径唯一"):
     * <ol>
     *   <li><b>自检</b>:生效期内发现「白泽赐福」效果**自身**被外力移除(如 {@code /effect clear})
     *       ⇒ 复位真值并回收溢出加成;</li>
     *   <li><b>到期收尾</b>:倒计时已启动、且剩余时长 ≤ 0 ⇒ {@link #endBlessing}
     *       (原版把时长走到 0 时会自行移除实例,本拍读到的会是"实例已不在" ⇒ 落入上一条自检;
     *        这里额外兜住"时长已 ≤ 0 但实例仍在"的一拍,两条路径都收敛到 {@code endBlessing});</li>
     *   <li><b>补齐</b>:真值仍在而效果实例没了 ⇒ 按「是否已启动」重新施加(见
     *       {@link ZhaoBlessingEffect#refresh})。</li>
     * </ol>
     * ⚠️ 本方法**不刷新**已存在效果的剩余时长 —— 那会让 2:00 永远走不完。
     *
     * <p>⚠️ 1.20.1 的 {@code TickEvent.PlayerTickEvent} 每 tick 派发 **START + END 两次**:本方法
     * 对该重复调用**幂等**(全部走"读状态 → 条件不满足即返回",无消费型计数)。
     */
    public static void tickBlessing(LivingEntity player) {
        if (player == null || player.level().isClientSide()) return;
        if (!ModAttachments.isZhaoBlessingActive(player)) return;
        if (!SignActiveTargetLocks.isTargetEffectEnabled(player, SIGN_ID)) {
            endBlessing(player);
            return;
        }

        MobEffectInstance inst = player.getEffect(ModEffects.ZHAO_BLESSING.get());
        if (inst == null) {
            // 自检:效果实例不存在(外力移除 / 自然到期后原版已自行摘除)⇒ 收尾
            endBlessing(player);
            return;
        }
        boolean started = ModAttachments.isZhaoBlessingTimerStarted(player);
        if (started && !inst.isInfiniteDuration() && inst.getDuration() <= 0) {
            // 时长已耗尽但实例仍在(1.20.1 / 26.1.2 的摘除时机与 1.21.1 不完全一致)⇒ 收尾
            endBlessing(player);
            return;
        }
        // 补齐:真值仍在而效果实例没了的情形已在上面 return;此处仅兜住"实例在但状态未被标记"的旧存档
        // (旧存档没有 timer_started 键 ⇒ 默认 false ⇒ 视作未启动,等待玩家攻击,与需求一致)。
        ZhaoBlessingEffect.refresh(player, started);
    }

    /**
     * 结束「白泽赐福」(移除时不留任何残留):溢出治疗加成归零 → 状态真值复位 → 移除效果实例。
     *
     * <p>回收动作**单一**({@link #clearOverflowBonus}),被本方法 / tick 的自检 /
     * {@link #onZhaoBlessingRemoved} 三处调用,三处均**幂等**。
     */
    static void endBlessing(LivingEntity player) {
        clearBlessingState(player);
        if (player.hasEffect(ModEffects.ZHAO_BLESSING.get())) {
            // 走本模组统一内部移除通道(不会被"外部清除拦截器"拦下)
            ZhaoBlessingEffect.remove(player);
        }
    }

    /** 溢出治疗加成的**唯一回收动作**(整数部分 + 余数累加器一并归零;幂等) */
    private static void clearBlessingState(LivingEntity receiver) {
        untrackEntityBlessing(receiver);
        SignActiveTargetLocks.endEffect(receiver, SIGN_ID);
        clearOverflowBonus(receiver);
        ModAttachments.setZhaoBlessingTimerStarted(receiver, false);
        ModAttachments.setZhaoBlessingActive(receiver, false);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var server = event.getServer();
        if (!ACTIVE_ENTITY_BLESSINGS.isEmpty()) {
            for (LivingEntity target : List.copyOf(ACTIVE_ENTITY_BLESSINGS)) {
                if (target == null || target.isRemoved() || !target.isAlive() || target.level().isClientSide()) {
                    ACTIVE_ENTITY_BLESSINGS.remove(target);
                    continue;
                }
                if (target.level().getServer() != server) continue;
                tickBlessing(target);
                if (!ModAttachments.isZhaoBlessingActive(target)) {
                    ACTIVE_ENTITY_BLESSINGS.remove(target);
                }
            }
        }
        HuoCardItem.tickTrackedEntities(server);
    }

    @SubscribeEvent
    public static void onZhaoBlessingExpired(MobEffectEvent.Expired event) {
        LivingEntity receiver = event.getEntity();
        var instance = event.getEffectInstance();
        if (!receiver.level().isClientSide() && SIGN_ID.equals(SignActiveTargetLocks.signIdForEffect(instance))) {
            clearBlessingState(receiver);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlessingTargetDeath(LivingDeathEvent event) {
        LivingEntity receiver = event.getEntity();
        if (receiver.level().isClientSide()) return;
        if (ModAttachments.isZhaoBlessingActive(receiver)) {
            endBlessing(receiver);
        }
        if (!(receiver instanceof Player)) {
            ModAttachments.setHuoCardNextDamageTick(receiver, 0L);
            MisfortuneEffect.clear(receiver);
            HuoCardItem.untrackEntity(receiver);
            untrackCompanion(receiver);
        }
    }

    private static void clearOverflowBonus(LivingEntity player) {
        Attempt.take(player, "curse");
        ModAttachments.clearZhaoOverflowBonus(player);
    }

    /**
     * **死亡清场**(由 {@code event/PlayerLifecycleHandler#onPlayerDeathClearEffects} 在移除骰神赐福的
     * **同一段**调用;规格 §4.6②)。
     *
     * <p>职责(全部是有真实副作用的清理,不是"逐项写默认值"):① 移除「白泽赐福」与「厄运」效果实例;
     * ② 溢出治疗加成归零(整数 + 余数);③ 状态机两键与「厄运」计时器复位。
     */
    public static void onOwnerDeathCleanup(Player player) {
        if (player == null || player.level().isClientSide()) return;
        clearBlessingState(player);
        ModAttachments.setHuoCardNextDamageTick(player, 0L);
        if (player.hasEffect(ModEffects.ZHAO_BLESSING.get())) {
            ZhaoBlessingEffect.remove(player);
        }
        MisfortuneEffect.clear(player);
    }

    /**
     * **重登复位**(由 {@code PlayerLifecycleHandler#onPlayerLoggedInClearDiceBlessing} 在清除骰神赐福的
     * **同一段**调用;规格 §4.7)。
     *
     * <p>「白泽赐福不跨会话残留」与骰神赐福同口径:移除效果 + 复位 {@code active}/{@code timer_started}。
     * 附件本身随玩家数据保留,但**溢出攻击力加成必须回收**
     * —— 否则重登后明明没有赐福却仍吃这份加成(玩家可见残留)。
     * 「厄运」效果保留:其真值是"持有张数",张数还在,由玩家级 tick 重新镜像。
     */
    public static void onOwnerRelogin(Player player) {
        if (player == null || player.level().isClientSide()) return;
        clearBlessingState(player);
        if (player.hasEffect(ModEffects.ZHAO_BLESSING.get())) {
            ZhaoBlessingEffect.remove(player);
        }
    }

    /**
     * 「白泽赐福」被移除(**任意路径**)时的即时回收:溢出加成归零 + 真值复位。
     *
     * <p>与 {@link #tickBlessing} 的自检互为双保险(事件即时、tick 兜底),两者都幂等 ⇒
     * "效果移除后攻击力加成留残留"这一失败模式在两条路径上都被关掉。
     */
    @SubscribeEvent
    public static void onZhaoBlessingRemoved(MobEffectEvent.Remove event) {
        if (event.isCanceled() || ModEffectRemoval.isInternal() || EffectTimerGuard.isForcedRemoval()) return;
        LivingEntity player = event.getEntity();
        if (player.level().isClientSide()) return;
        MobEffectInstance instance = event.getEffectInstance();
        if (!SIGN_ID.equals(SignActiveTargetLocks.signIdForEffect(instance))) {
            return;
        }
        clearBlessingState(player);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  溢出治疗 → 攻击力
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * 赐福期间的治疗:请求量与"离满血的缺口"之差(溢出)立即等量转为攻击力。
     *
     * <p>溢出 = {@link LivingHealEvent#getAmount() 请求治疗量} − {@code min(请求量, 最大生命 − 当前生命)}。
     * 溢出 ≤ 0(**包括刚好回满**)时不写入 ⇒ 攻击力不增加。加成值的回收见
     * {@link #onZhaoBlessingRemoved}。
     *
     * <p>1.20.1 侧映射:Forge 的 {@code LivingHealEvent} 在 {@code LivingEntity#heal(float)} 内
     * 于**钳制到最大生命值之前**派发,故 {@code getAmount()} 即本次请求治疗量。
     *
     * <p>生效前置(与 1.21.1 逐字同形):状态真值 {@code zhao_blessing_active} **且**「白泽赐福」
     * 效果实例存在 —— 两处同时满足才累计,避免"真值已复位但效果残留"的中间态把加成写进去。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.isCanceled()) return;
        LivingEntity player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!ModAttachments.isZhaoBlessingActive(player)) return;
        if (!player.hasEffect(ModEffects.ZHAO_BLESSING.get())) return;
        if (!SignActiveTargetLocks.isTargetEffectEnabled(player, SIGN_ID)) return;
        float amount = event.getAmount();
        if (amount <= 0.0F) return;
        float missing = player.getMaxHealth() - player.getHealth();
        float actual = Math.min(amount, Math.max(0.0F, missing));
        float overflow = amount - actual;
        if (overflow <= 0.0F) return;
        ModAttachments.addZhaoOverflowBonus(player, overflow);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  被动「福祸相倚」
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * 骰点结果处理(由 {@code combat/DiceCombatEvents} 在攻击方骰点定稿后调用):
     * 1 ⇒ 该玩家获得 1 张符卡-祸;6 ⇒ 获得 1 张符卡-福。卡牌在发放时即绑定获得者。
     *
     * @return 本次发放的卡牌类型("huo"/"fu"/null)
     */
    public static String onDiceRollResult(Player player, int dice) {
        return onDiceRollResult((LivingEntity) player, dice);
    }

    public static String onDiceRollResult(LivingEntity holder, int dice) {
        if (holder == null || holder.level().isClientSide()) return null;
        if (!isEquipped(holder)) return null;
        if (dice == 1) {
            HuoCardItem.give(holder, holder, 1);
            // 厄运层数立即跟上(每 20 tick 的镜像也会兜底;计时器仍只由 HuoCardItem#tick 起算)
            HuoCardItem.refreshCurseState(holder);
            if (holder instanceof Player player) notifyDiceGift(player, "msg.astral_dice.zhao_dice_huo");
            return "huo";
        }
        if (dice == 6) {
            FuCardItem.give(holder, holder, 1);
            if (holder instanceof Player player) notifyDiceGift(player, "msg.astral_dice.zhao_dice_fu");
            return "fu";
        }
        return null;
    }

    // === B1 注册式钩子分发入口（实例转发；静态方法保留以兼容 KubeJS 探针等外部直调） ===

    @Override
    public String handleDiceRollResult(Player player, int dice) {
        return onDiceRollResult(player, dice);
    }

    @Override
    public String handleDiceRollResult(LivingEntity actor, int dice) {
        return onDiceRollResult(actor, dice);
    }

    private static void notifyDiceGift(Player player, String langKey) {
        ChatNotices.send(player, langKey);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  被动「心意相连」(大当家立牌使用主动技能时调用)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * 「心意相连」:大当家立牌使用主动技能时,**同队**中装备风水师立牌的玩家与随从各获得 1 张符卡-福。
     *
     * @return 实际收到符卡-福的队友数量(自己不在发放集合内:立牌栏只有一个槽位,佩戴大当家者不可能同时佩戴风水师)
     */
    public static int onAllyActiveSkill(Player fenOwner) {
        return onAllyActiveSkill((LivingEntity) fenOwner);
    }

    public static int onAllyActiveSkill(LivingEntity fenOwner) {
        if (fenOwner == null || fenOwner.level().isClientSide()) return 0;
        int granted = 0;
        for (Player other : TeamTargets.collectTeamPlayers(fenOwner)) {
            if (other == null || other == fenOwner) continue;
            if (!isEquipped(other)) continue;
            FuCardItem.give(other, other, 1);
            if (other instanceof ServerPlayer serverOther) {
                ChatNotices.send(serverOther, "msg.astral_dice.xinyi_linked_granted");
            }
            granted++;
        }
        for (LivingEntity companion : List.copyOf(ACTIVE_COMPANION_ZHAO)) {
            if (companion == null || companion.isRemoved() || !companion.isAlive() || companion.level().isClientSide()) {
                ACTIVE_COMPANION_ZHAO.remove(companion);
                continue;
            }
            if (companion == fenOwner) continue;
            if (!isEquipped(companion)) continue;
            if (!TeamTargets.isFriendly(fenOwner, companion)) continue;
            FuCardItem.give(companion, companion, 1);
            granted++;
        }
        return granted;
    }

    /**
     * 只读读数辅助(探针/调试用):当前"心意相连"会命中的接收者 UUID 列表。
     * **不写任何状态**,便于在单人环境里把"未组队 ⇒ 空集"这一事实留成证据。
     */
    public static List<String> linkedReceiverIds(Player fenOwner) {
        List<String> ids = new ArrayList<>();
        if (fenOwner == null || fenOwner.level().isClientSide()) return ids;
        if (!PartyRelations.hasTeam(fenOwner)) return ids;
        for (Player other : PartyRelations.collectTeamPlayers(fenOwner)) {
            if (other == null || other == fenOwner) continue;
            if (!isEquipped(other)) continue;
            ids.add(other.getUUID().toString());
        }
        return ids;
    }

    /** 只读读数辅助(探针/调试用):当前是否满足"组队"这一前置(未组队 ⇒ 心意相连整体不生效) */
    public static boolean teamGateOpen(Player player) {
        return player != null && PartyRelations.hasTeam(player);
    
}
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("zhao", owner, "needs_player_session");
    }

    public static int activeOverflowAttackBonus(LivingEntity target) {
        if (!target.hasEffect(ModEffects.ZHAO_BLESSING.get()) || !ModAttachments.isZhaoBlessingActive(target)) return 0;
        if (!target.level().isClientSide() && !SignActiveTargetLocks.isTargetEffectEnabled(target, SIGN_ID)) return 0;
        return ModAttachments.getZhaoOverflowBonus(target);
    }
}
