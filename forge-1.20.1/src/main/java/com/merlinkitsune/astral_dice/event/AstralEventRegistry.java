package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.ProblemDeliveryEffect;
import com.merlinkitsune.astral_dice.effect.ShopBonanzaEffect;
import com.merlinkitsune.astral_dice.item.InvestigationEventUtil;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventEffect;
import com.merlinkitsune.starengine.api.astral.event.AstralEventIcons;
import com.merlinkitsune.starengine.api.astral.event.AstralEventPolarity;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 事件注册表(2026-10-10 事件体系重写)。
 *
 * <p>内置 14 项全体事件及秘密侦探的隐匿调查。全体事件由内置注册入口标记。
 * 附属通过公开入口注册的事件使用其配置的半径和队伍规则。
 *
 * <p><b>启动自检</b>({@link #ensureInit()}):① id 唯一(注册时即校验);② 每条必须有非空 nameKey 与 icon;
 * ③ 图标材质文件存在 —— 默认只 <b>warn</b>(机器行),加 {@code -Dastral_dice.strictEventRegistry=true} 升级为致命错误;
 * ④ 打印机器行 {@code AP_EVENT_REG: count=…:pool=…} 供测试断言。三语 lang 键的齐全性由静态守门
 * {@code scripts/verify/verify_event_registry.py} 负责。
 */
public final class AstralEventRegistry {
    private static final Logger LOGGER = LoggerFactory.getLogger(AstralEventRegistry.class);

    private static final Map<ResourceLocation, AstralEvent> BY_ID = new LinkedHashMap<>();
    private static final List<AstralEvent> ORDER = new ArrayList<>();
    private static final Set<ResourceLocation> GLOBAL_EVENT_IDS = new HashSet<>();
    private static boolean initialized;

    private AstralEventRegistry() {
    }

    static {
        registerAll();
    }

    /** 注册一条事件(id 重复立即抛错,避免静默覆盖)。 */
    public static void register(AstralEvent event) {
        boolean validateNow;
        synchronized (AstralEventRegistry.class) {
            AstralEvent prev = BY_ID.putIfAbsent(event.id(), event);
            if (prev != null) {
                throw new IllegalStateException("[Astral Dice] 事件 id 重复注册: " + event.id());
            }
            ORDER.add(event);
            validateNow = initialized;
        }
        if (validateNow) {
            validateEvent(event, Boolean.getBoolean("astral_dice.strictEventRegistry"));
        }
    }

    /** The built-in Global Events entries opt in to server-wide dispatch. */
    public static boolean isGlobalEvent(ResourceLocation id) {
        return GLOBAL_EVENT_IDS.contains(id);
    }

    /** 按 id 取事件(未注册返回 empty)。 */
    public static Optional<AstralEvent> get(ResourceLocation id) {
        ensureInit();
        synchronized (AstralEventRegistry.class) {
            return Optional.ofNullable(BY_ID.get(id));
        }
    }

    /** 全部已注册事件(注册顺序)。 */
    public static Collection<AstralEvent> all() {
        ensureInit();
        synchronized (AstralEventRegistry.class) {
            return List.copyOf(ORDER);
        }
    }

    /** 只有本模组的公共事件受脚本开关控制。 */
    public static boolean enabled(AstralEvent event) {
        return !isGlobalEvent(event.id())
                || com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("event", event.id().getPath(), "enabled", 1) != 0;
    }

    public static List<AstralEvent> publicPool() {
        ensureInit();
        synchronized (AstralEventRegistry.class) {
            return ORDER.stream().filter(e -> e.inPublicPool() && enabled(e)).toList();
        }
    }

    /** 公共抽取池。附属注册项可以额外限制队内装备。 */
    public static List<AstralEvent> publicPool(Player triggerer) {
        ensureInit();
        synchronized (AstralEventRegistry.class) {
            return ORDER.stream()
                    .filter(e -> e.inPublicPool() && enabled(e))
                    // 2026-10-29 P1 修复:判据收敛到 InvestigationArbitration#canDispatchSecretOnly —— 与派发器同源。
                    .filter(e -> !e.secretOnly() || InvestigationArbitration.canDispatchSecretOnly(triggerer))
                    .toList();
        }
    }

    /**
     * 公共池中允许该来源触发、当前玩家满足条件的事件。
     *
     * <p>不变量:<b>候选集 ⊆ 该玩家、该来源的可派发集</b> —— 候选里不允许出现本次派发必然失败的事件。
     * 派发器 {@code AstralEventDispatcher#trigger} 的每条早退分支都有对应的候选侧判据:
     * 未注册 id 不可能来自本注册表;触发来源由 {@link AstralEvent#allows} 过滤;秘密侦探专属事件由
     * {@link InvestigationArbitration#canDispatchSecretOnly} 过滤。
     *
     * @param triggerer 打开选择界面的玩家(派发时仍是同一名玩家)
     * @param source    本次派发将使用的来源(选择界面固定 {@code ACTIVE_SKILL})
     */
    public static List<AstralEvent> publicPool(Player triggerer, AstralEventTrigger source) {
        ensureInit();
        synchronized (AstralEventRegistry.class) {
            return ORDER.stream()
                    .filter(e -> e.inPublicPool() && enabled(e))
                    .filter(e -> dispatchableFor(triggerer, e, source))
                    .toList();
        }
    }

    /** 大侦探从公共事件和有资格抽取的队伍专属隐匿调查中选择。 */
    static List<AstralEvent> choicePool(Player triggerer) {
        var source = AstralEventTrigger.ACTIVE_SKILL;
        var candidates = new ArrayList<>(publicPool(triggerer, source));
        get(AstralEventIds.INVESTIGATION_STAGE)
                .filter(event -> dispatchableFor(triggerer, event, source))
                .ifPresent(candidates::add);
        return candidates;
    }

    /**
     * 该事件对该玩家、该来源此刻是否<b>必然可派发</b>(= 派发器不会走
     * {@code AP_EVENT_UNKNOWN} / {@code AP_EVENT_SRC_DENIED} / {@code AP_EVENT_NO_DETECTIVE})。
     *
     * <p>这是候选构造与强制结算兜底({@code EventChoiceManager#forceFirst})的<b>唯一</b>判据来源,
     * 静态守门 {@code scripts/verify/verify_event_choice_first_event_dispatchable_forge.py} 据此断言
     * 「候选侧与派发侧同源」,而不是靠注释约定。
     */
    public static boolean dispatchableFor(Player triggerer, AstralEvent event, AstralEventTrigger source) {
        if (!enabled(event) || !event.allows(source)) return false;
        if (AstralEventIds.INVESTIGATION_STAGE.equals(event.id())) {
            var team = InvestigationArbitration.investigationTeam(triggerer);
            return team.contains(triggerer) && team.stream().anyMatch(InvestigationArbitration::holdsDetectiveSign);
        }
        return !event.secretOnly() || InvestigationArbitration.canDispatchSecretOnly(triggerer);
    }

    /** 奇怪的问号抽取池：公共池，队内有秘密侦探（含本人）时同时纳入隐匿调查。 */
    public static List<AstralEvent> drawPool(Player triggerer) {
        var source = AstralEventTrigger.ITEM_USE;
        var candidates = new ArrayList<>(publicPool(triggerer, source));
        get(AstralEventIds.INVESTIGATION_STAGE)
                .filter(event -> dispatchableFor(triggerer, event, source))
                .ifPresent(candidates::add);
        return candidates;
    }

    /**
     * 从抽取池随机抽一条(玩家条件版：队内有秘密侦探时含隐匿调查)。
     *
     * <p>Review Focus 1:池为空时必须<b>安全失败</b>(返回 empty,不抛异常),调用方记 warn 机器行。
     */
    public static Optional<AstralEvent> drawRandom(RandomSource random, Player triggerer) {
        List<AstralEvent> pool = drawPool(triggerer);
        if (pool.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(pick(pool, random));
    }

    static AstralEvent pick(List<AstralEvent> pool, RandomSource random) {
        int total = 0;
        int[] weights = new int[pool.size()];
        for (int i = 0; i < weights.length; i++) {
            var event = pool.get(i);
            weights[i] = isGlobalEvent(event.id())
                    ? com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("event", event.id().getPath(), "weight", 1)
                    : 1;
            total = Math.addExact(total, weights[i]);
        }
        int draw = random.nextInt(total);
        for (int i = 0; i < weights.length; i++) {
            draw -= weights[i];
            if (draw < 0) return pool.get(i);
        }
        throw new IllegalStateException("Empty event pool");
    }

    /** 自检 + 机器行(幂等,首次访问时执行)。 */
    public static synchronized void ensureInit() {
        if (initialized) {
            return;
        }
        initialized = true;
        validate();
        LOGGER.info("AP_EVENT_REG: count={}:pool={}", ORDER.size(), publicPool().size());
    }

    /** 校验每条事件的必填字段;图标缺失默认 warn(严格模式仅对本模组命名空间抛错)。 */
    private static void validate() {
        boolean strict = Boolean.getBoolean("astral_dice.strictEventRegistry");
        for (AstralEvent event : List.copyOf(ORDER)) {
            validateEvent(event, strict);
        }
    }

    private static void validateEvent(AstralEvent event, boolean strict) {
        if (event.nameKey() == null || event.nameKey().isBlank()) {
            throw new IllegalStateException("[Astral Dice] 事件缺少 nameKey: " + event.id());
        }
        if (event.icon() == null) {
            throw new IllegalStateException("[Astral Dice] 事件缺少 icon: " + event.id());
        }
        if (event.triggers().isEmpty()) {
            throw new IllegalStateException("[Astral Dice] 事件未声明任何触发器: " + event.id());
        }
        String normalized = AstralEventIcons.normalizeTexturePath(event.id().getNamespace(), event.icon().toString());
        int colon = normalized.indexOf(':');
        String ns = normalized.substring(0, colon);
        String texPath = normalized.substring(colon + 1);
        String classpathPath = "/assets/" + ns + "/" + texPath;
        String loaderPath = "assets/" + ns + "/" + texPath;
        ClassLoader tccl = Thread.currentThread().getContextClassLoader();
        boolean exists = AstralEventRegistry.class.getResource(classpathPath) != null
                || (tccl != null && tccl.getResource(loaderPath) != null);
        if (!exists) {
            String msg = "[Astral Dice] 事件图标缺失: " + event.id() + " -> " + normalized + " (" + classpathPath + ")";
            if (!AstralDiceMod.MODID.equals(ns)) {
                LOGGER.warn("AP_EVENT_ICON_MISSING: {}", event.id());
                LOGGER.warn("{} (external namespace; verify addon resource pack)", msg);
                return;
            }
            if (strict) {
                throw new IllegalStateException(msg);
            }
            LOGGER.warn("AP_EVENT_ICON_MISSING: {}", event.id());
            LOGGER.warn(msg);
        }
    }

    // ────────────────────────── 内置事件注册 ──────────────────────────
    private static void registerAll() {
        double r = AstralEventSystem.EVENT_TARGET_RADIUS;
        // 14 项全体事件。取长补短的效果由整组玩家结算。
        publicEvent(AstralEventIds.RED_HEAT_WARNING, AstralEventPolarity.POSITIVE, r, 3600, EventEffects::redHeatWarning);
        publicEvent(AstralEventIds.SWIFT_STRIDE, AstralEventPolarity.POSITIVE, r, 2400, EventEffects::swiftStride);
        publicEvent(AstralEventIds.STORM_APPROACHING, AstralEventPolarity.NEGATIVE, r, 2400, EventEffects::stormApproaching);
        publicEvent(AstralEventIds.LEARN_FROM_OTHERS, AstralEventPolarity.NEUTRAL, r, 0, AstralEventEffect.NOOP);
        publicEvent(AstralEventIds.SHOP_BONANZA, AstralEventPolarity.POSITIVE, r, ShopBonanzaEffect.DURATION_TICKS, EventEffects::shopBonanza);
        publicEvent(AstralEventIds.HAND_ERASURE, AstralEventPolarity.NEGATIVE, r, 0, EventEffects::handErasure);
        publicEvent(AstralEventIds.WORLD_COLLAPSE, AstralEventPolarity.NEGATIVE, r, 0, AstralEventEffect.fromEntity(EventEffects::worldCollapse));
        publicEvent(AstralEventIds.GIFT_FROM_SKY, AstralEventPolarity.POSITIVE, r, 0, EventEffects::giftFromSky);
        publicEvent(AstralEventIds.ANGEL_DESCENT, AstralEventPolarity.POSITIVE, r, 0, EventEffects::angelDescent);
        publicEvent(AstralEventIds.PROBLEM_DELIVERY, AstralEventPolarity.NEGATIVE, r, ProblemDeliveryEffect.DURATION_TICKS, AstralEventEffect.fromEntity(EventEffects::problemDelivery));
        publicEvent(AstralEventIds.CROWDED_PASSAGE, AstralEventPolarity.NEUTRAL, r, 0, AstralEventEffect.NOOP);
        publicEvent(AstralEventIds.BATTLE_FRENZY, AstralEventPolarity.POSITIVE, r, 0, EventEffects::battleFrenzy);
        publicEvent(AstralEventIds.MONEY_BOMB, AstralEventPolarity.NEGATIVE, r, 0, EventEffects::moneyBomb);
        publicEvent(AstralEventIds.CHIP_CLEARANCE, AstralEventPolarity.POSITIVE, r, 0, EventEffects::chipClearance);

        // 隐匿调查由队伍专属入口或击杀调查目标触发。
        register(new AstralEvent(
                AstralEventIds.INVESTIGATION_STAGE,
                "event.astral_dice.investigation_stage.name",
                AstralEventIds.id("investigation_stage"),
                AstralEventPolarity.POSITIVE,   // 该事件针对敌对目标 ⇒ 正面(用户 2026-10-10 裁定)
                true,
                false,
                Set.of(AstralEventTrigger.INVESTIGATION_KILL, AstralEventTrigger.ITEM_USE,
                        AstralEventTrigger.BLOCK_USE, AstralEventTrigger.CUSTOM,
                        // 大侦探立牌主动技能(事件选择界面)也能触发「隐匿调查」
                        AstralEventTrigger.ACTIVE_SKILL),
                0.0D,
                InvestigationEventUtil::applyStage,
                InvestigationEventUtil.CONCEALMENT_TICKS));
    }

    /** Registers a built-in Global Events event in the public pool. */
    private static void publicEvent(ResourceLocation id, AstralEventPolarity polarity, double radius,
                                    int durationTicks, AstralEventEffect effect) {
        register(new AstralEvent(
                id,
                "event." + id.getNamespace() + "." + id.getPath() + ".name",
                id,
                polarity,
                false,
                true,
                Set.of(AstralEventTrigger.ITEM_USE, AstralEventTrigger.BLOCK_USE, AstralEventTrigger.CUSTOM,
                        // 大侦探立牌主动技能(事件选择界面)从事件池抽选项并触发
                        AstralEventTrigger.ACTIVE_SKILL),
                radius,
                effect,
                durationTicks));
        GLOBAL_EVENT_IDS.add(id);
    }
}
