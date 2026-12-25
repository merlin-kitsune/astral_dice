package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.apiimpl.ActorTargets;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.HuguangEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.TeruDescentEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.astral_dice.network.ModNetwork;
import com.merlinkitsune.starengine.item.CuriosCompat;
import com.merlinkitsune.starengine.target.SelectorTargets;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.SlotContext;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 教主立牌(全局命名 {@code teru};史诗品质)。1.20.1 移植版,与 1.21.1 侧**功能逐条等价**
 * (差异只有平台写法:{@code Mod.EventBusSubscriber} / {@code CuriosCompat} / {@code ModNetwork}
 * / {@code ModEffects.X.get()} / 附件 {@code AttachedDataKey})。
 *
 * <h2>被动「狐光」</h2>
 * 层数资源(0..{@link #MAX_HUGUANG});持有者**(以及其降神目标)**合成 / 获得 / 装备**攻击牌**各 +1 层/张
 * (攻击牌 = {@code astral_dice:combat_cards} 标签中非防御的 7 张;判定统一走
 * {@link CardRegistry#itemToType} + {@link CardRegistry#isDefense});
 * 主动施放「降神」瞬间立即 {@link #HUGUANG_ON_ACTIVE} 层。
 *
 * <p><b>两条防刷守卫(2026-09-27 用户指令)</b>:
 * <ol>
 *   <li><b>拾取不计层</b> —— 本类**不订阅任何拾取事件**(1.20.1 侧对应
 *       {@code net.minecraftforge.event.entity.player.EntityItemPickupEvent} / {@code PlayerEvent.ItemPickupEvent})
 *       ⇒ 「丢弃 → 捡起」一层都刷不到(与 {@code item/chip/VitaminPillChipItem} 的既有注释口径一致);</li>
 *   <li><b>装备计层按「历史同时装备张数水位」去重</b> —— 见 {@link #onAttackCardsEquipped}:
 *       同一批战斗牌「插入 → 卸除 → 再插入」只计一次。
 *       ⚠️ 不能改用物品级标记:{@code screen/CardInventoryMenu#saveToDice} 只把卡牌写成
 *       {@code AppliedStone(type, uses)} 并销毁物品栈,再次打开卡牌栏由 {@code loadFromDice} 经
 *       {@code CardRegistry.typeToItem} **重建全新 ItemStack** ⇒ 物品标记必被抹掉。</li>
 * </ol>
 * 层数真值 = 附件 {@code ModAttachments#TERU_HUGUANG_LAYERS}(**跨死亡/重登保留**;
 * 1.20.1 侧经 {@code component/AstralData#onPlayerClone} 的死亡白名单实现),每 tick 镜像为
 * {@link HuguangEffect}(层数 = amplifier+1)。
 *
 * <h2>主动「降神」</h2>
 * 目标选择器类技能({@link TargetType#PLAYER_OR_REGISTERED} = 可选其他玩家或注册生物;
 * 本类**不**实现 {@code SelfTargetable}):
 * <ol>
 *   <li>锁定目标 50% 的攻击力与防御力给施法者(施法瞬间快照;攻击加成经镜像缓存进骰战攻击力,
 *       防御加成经 {@link DiceCombatModifiers#setDefenseArmorBonus} 折算真实护甲);</li>
 *   <li>目标身上留下「降神」效果(图标复用教主立牌贴图),并记录狐光攻击基数
 *       {@code B = 施加时的施法者攻击力(基础) + ⌈目标攻击力×0.5⌉}(= 获得目标 50% 加成后的快照攻击力);</li>
 *   <li>目标**每攻击一个新目标**(本次降神期内未攻击过的目标,按 UUID 记集合)消耗 1 层狐光,
 *       并触发「追击」= 本次攻击**额外造成** {@code B + 当前剩余层数} 的**伤害**(2026-09-28 用户裁决:
 *       走额外加伤通道,不进骰战攻击力);⚠️ **同一目标的后续攻击照常吃这份加成**(2026-09-25 用户裁决:旧实现「已攻击过的目标直接返回 0」使加伤只对每个目标第一击生效),而层数已为 0 时攻击新目标**不消耗、不追加**;</li>
 *   <li>**持续时间**:不再绑定「该目标自己的下一次骰神赐福结束」,
 *       改为**固定 2:00 时长**,且倒计时必须等**目标首次实施一次合格的近战攻击**后才启动 ——
 *       施加瞬间效果**立即生效**(50% 攻防加成、狐光基数、狐光追加全部照常)。机制详见下方
 *       「降神的时长与移除」。</li>
 * </ol>
 * <p><b>生效中不可重复施放</b>:按主动键时经
 * {@link BaseSignItem#canBeginSelectorSession} 拒绝 —— 只提示、不开选择会话、不进冷却、不发牌、不充能。
 *
 * <h2>「降神」的时长与移除(2026-09-27 用户裁决重写:不再绑定骰神赐福)</h2>
 * <b>需求</b>:降神**不再**以「骰神赐福结束」为移除时机;改为**固定 2:00 时长**,但计时必须
 * **等被施加者(降神目标)实施一次有效攻击(近战或远程,须命中)**之后才启动 —— 施加瞬间效果**立即生效**
 * (与 {@code ZhaoSignItem} 的「白泽赐福」逐字同构)。
 * <ul>
 *   <li><b>Phase 1 待启动</b>:施加时写 {@code teru_descent_timer_started=false},效果时长 =
 *       {@code TeruDescentEffect#PENDING_DURATION_TICKS}({@code -1} = 原版无限时长
 *       ⇒ {@code tickDownDuration} 跳过 ⇒ **不走动**)。效果完全生效,只是没有倒计时。</li>
 *   <li><b>启动</b>:{@link #onDescentTimerAttack} 由 {@code combat/DiceCombatEvents} 在
 *       **任意攻击行为(近战或远程)命中骰神赐福合法目标**(2026-09-28 用户裁决,不再要求近战武器)时调用 ⇒ 写
 *       {@code timer_started=true} 并把时长改写为 {@link TeruDescentEffect#DURATION_TICKS}(2400)。
 *       **只启动一次**:已启动后再攻击不重置、不回满。</li>
 *   <li><b>Phase 2 计时中</b>:原版每 tick 自行扣减;{@link #tickTargetSide} 只做自检与收尾。</li>
 *   <li><b>移除</b>:剩余时长 ≤ 0(自然到期)⇒ {@link #endDescent}。</li>
 * </ul>
 * <b>为什么不用 {@code MobEffectEvent.Expired}</b>:该事件在「效果被外力移除(ModEffectRemoval /
 * 其它 mod / 死亡 / 重连清场)」时**不触发**(先例:{@code item/HealingManager} 明确说明不可依赖),
 * 且原版对该事件的派发时机在 1.20.1 / 1.21.1 / 26.1.2 三线并不一致 ⇒ 本类**不**订阅它,
 * 一律以玩家级 tick 的**时长读数**为唯一收尾判据(自检天然覆盖"外力移除"与"自然到期"两条路径)。
 *
 * <h2>加成归属与生命周期(需求口径)</h2>
 * 降神的**状态真值全部在目标身上**;施法者侧只有「层数」「目标指针」「攻击加成镜像缓存」⇒
 * 施法者死亡/登出不影响目标身上的降神,回来后自动重建;只有「目标效果结束 / 目标死亡 / 目标登出 / 目标重登」
 * 才会真正移除({@link #endDescent} 是唯一收敛点);狐光层数与装备水位跨死亡保留;
 * 卸下立牌 ⇒ **清空狐光层数与 HUD 效果**(2026-09-25 用户裁决,见 {@link #clearSignData});生效中的降神链接**仍保留**(真值在目标身上)。
 *
 * <p>图标 = {@code images/教主立牌.png}(实装路径 {@code textures/item/teru_sign.png});
 * 降神效果图标复用同一张图;狐光效果图标 = {@code images/狐光.png}。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class TeruSignItem extends BaseSignItem {
    private static final Logger LOGGER = LoggerFactory.getLogger(TeruSignItem.class);

    public static final String ACTION_ID = "teru_descent";

    /** 立牌的物品注册 id(锁定态/调试读数用) */
    public static final String SIGN_ID = AstralDiceMod.MODID + ":teru_sign";

    /** 狐光层数上限(2026-09-27 用户裁决:上限 20;超出部分丢弃) */
    public static final int MAX_HUGUANG = 20;

    /** 主动施放瞬间立即获得的狐光层数 */
    public static final int HUGUANG_ON_ACTIVE = 3;

    /** 降神给施法者的攻/防加成比例(目标对应数值的 50%,向上取整) */
    public static final double DESCENT_RATIO = 0.5D;

    /** 施法者防御加成折算护甲时使用的属性修饰器 id 后缀(见 {@link DiceCombatModifiers#setDefenseArmorBonus}) */
    static final String DEF_ARMOR_KEY = "teru_descent_def";

    private static final Set<LivingEntity> ACTIVE_ENTITY_TERU_CASTERS =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<LivingEntity> ACTIVE_ENTITY_DESCENTS =
            Collections.newSetFromMap(new WeakHashMap<>());

    public static void trackEntityCaster(LivingEntity caster) {
        if (caster != null && !(caster instanceof Player) && !caster.level().isClientSide()) {
            ACTIVE_ENTITY_TERU_CASTERS.add(caster);
        }
    }

    public static void untrackEntityCaster(LivingEntity caster) {
        if (caster != null) {
            ACTIVE_ENTITY_TERU_CASTERS.remove(caster);
        }
    }

    public static void trackEntityDescent(LivingEntity target) {
        if (target != null && !(target instanceof Player) && !target.level().isClientSide()) {
            ACTIVE_ENTITY_DESCENTS.add(target);
        }
    }

    public static void untrackEntityDescent(LivingEntity target) {
        if (target != null) {
            ACTIVE_ENTITY_DESCENTS.remove(target);
        }
    }

    /**
     * 主动「降神」:选**其它玩家** ⇒ 锁定其 50% 攻防给自己,并在其身上留下降神状态。
     *
     * <p>必须用具名类:本动作只实现 {@link TargetSelectionAction}(**不**实现 {@code SelfTargetable}),
     * 因此右键不提供"对自身使用",且库内 {@code TargetType.PLAYER_OR_REGISTERED.matches} 已排除选择者自身。
     */
    private static final class TeruDescentAction implements TargetSelectionAction {
        @Override
        public String id() {
            return ACTION_ID;
        }

        @Override
        public TargetType targetType() {
            return TargetType.PLAYER_OR_REGISTERED;
        }

        @Override
        public void onStarted(ServerPlayer player) {
            sendSignActionBar(player, "msg.astral_dice.teru_ready");
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            if (!castDescent(player, target)) return;
            CurrentCoreChipItem.onActiveSkillUsed(player);
            LOGGER.debug("[Astral Dice][Teru] 降神 by {} -> {}",
                    player.getName().getString(), target.getName().getString());
        }
    }

    static {
        // 目标选择器动作注册(类加载即注册,与风水师/游戏大师等选择器类立牌同一写法)
        TargetSelectionRegistry.register(new TeruDescentAction());
    }

    public TeruSignItem(Properties properties) {
        super(properties);
    }

    // 目标选择器前置门控:按下主动键只开启选择会话并立即返回;确认合法目标后才由
    // resumeGatedActiveSkill 走「风扇筹码发牌 + 立牌主动响应事件」(冷却与充能由上面的 apply 写入)。
    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    /**
     * 「降神生效中不可重复施放」:已有有效降神链接时**只提示**,
     * 不开选择会话、不发牌、不进冷却/锁定、不充能(冷却与充能都在动作的 {@code apply} 里,故天然不触发)。
     */
    @Override
    protected boolean canBeginSelectorSession(Player player) {
        if (player == null) return false;
        if (!SignActiveTargetLocks.isActive(player, SIGN_ID) && resolveTarget(player) == null) return true;
        sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.teru_descent_in_effect");
        return false;
    }

    /** 玩家或类玩家实体是否佩戴教主立牌(被动增层/职业判定的佩戴口径) */
    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.TERU_SIGN.get());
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
        trackEntityCaster(holder);
        if (isEquipped(holder)) {
            HuguangEffect.mirror(holder, getLayers(holder));
        }
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide() || holder instanceof Player) return;
        trackEntityCaster(holder);
    }

    //  狐光层数(附件真值 0..MAX_HUGUANG)

    /** 当前狐光层数(0..{@link #MAX_HUGUANG}) */
    public static int getLayers(Player holder) {
        return getLayers((LivingEntity) holder);
    }

    public static int getLayers(LivingEntity holder) {
        if (holder == null) return 0;
        return ModAttachments.getTeruHuguangLayers(holder);
    }

    /** 直接写入层数(夹逼到 0..{@link #MAX_HUGUANG};同时刷新 HUD 镜像) */
    public static void setLayers(Player holder, int value) {
        setLayers((LivingEntity) holder, value);
    }

    public static void setLayers(LivingEntity holder, int value) {
        if (holder == null || holder.level().isClientSide()) return;
        int clamped = Math.max(0, Math.min(MAX_HUGUANG, value));
        ModAttachments.setTeruHuguangLayers(holder, clamped);
        HuguangEffect.mirror(holder, clamped);
    }

    /** 层数增减(负数为消耗;夹逼到 0..{@link #MAX_HUGUANG};同时刷新 HUD 镜像) */
    public static void addLayers(Player holder, int amount) {
        addLayers((LivingEntity) holder, amount);
    }

    public static void addLayers(LivingEntity holder, int amount) {
        if (holder == null || amount == 0) return;
        setLayers(holder, getLayers(holder) + amount);
    }

    //  主动「降神」的施效

    public static boolean canCastDescent(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || caster.level().isClientSide() || !isEquipped(caster)) return false;
        if (target == caster) return false;
        boolean validTarget = caster instanceof ServerPlayer serverCaster
                ? SelectorTargets.matches(TargetType.PLAYER_OR_REGISTERED, serverCaster, target)
                : ActorTargets.matches(TargetType.PLAYER_OR_REGISTERED, caster, target, false);
        return validTarget && !SignActiveTargetLocks.isActive(caster, SIGN_ID) && resolveTarget(caster, false) == null;
    }

    /**
     * 施放「降神」(服务端权威;目标选择器确认入口与调试/测试入口共用同一实现)。
     *
     * @return 是否成功(目标必须是**其它玩家或注册生物**,且施法者当前没有生效中的降神)
     */
    public static boolean castDescent(ServerPlayer caster, LivingEntity target) {
        return castDescent((LivingEntity) caster, target);
    }

    public static boolean castDescent(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || !isEquipped(caster)) return false;
        if (caster.level().isClientSide()) return false;
        boolean validTarget = caster instanceof ServerPlayer serverCaster
                ? SelectorTargets.matches(TargetType.PLAYER_OR_REGISTERED, serverCaster, target)
                : ActorTargets.matches(TargetType.PLAYER_OR_REGISTERED, caster, target, false);
        if (!validTarget) return false;
        LivingEntity receiver = target;
        // 生效中不可重复施放(门控已在 canBeginSelectorSession 拦下;此处为服务端二次校验)
        if (SignActiveTargetLocks.isActive(caster, SIGN_ID) || resolveTarget(caster, false) != null) {
            if (caster instanceof ServerPlayer serverCaster) {
                sendSignActionBarColored(serverCaster, net.minecraft.ChatFormatting.RED, "msg.astral_dice.teru_descent_in_effect");
            }
            return false;
        }

        if (ModAttachments.getTeruDescentCaster(receiver).isPresent()) endDescent(receiver);
        // ① 施法瞬间快照(两项加成分别向上取整):施法者施法前攻击力 / 目标攻击力 / 目标防御力
        int casterAttack = DiceCombatModifiers.attackPowerOf(caster);
        int targetAttack = DiceCombatModifiers.attackPowerOf(receiver);
        int targetDefense = DiceCombatModifiers.defensePowerOf(receiver);
        int bonusAtk = (int) Math.ceil(targetAttack * DESCENT_RATIO);
        int bonusDef = (int) Math.ceil(targetDefense * DESCENT_RATIO);
        // 狐光攻击基数 B = 施加时的施法者攻击力(基础攻击力) + ⌈目标攻击力×50%⌉
        // = 施法者「获得目标 50% 加成后」的快照攻击力(后续攻击力成长不计入;2026-09-21 用户口径)
        int attackBase = Math.max(0, casterAttack) + bonusAtk;

        // ② 状态机初始化:
        //    不再读骰神赐福;倒计时**未启动**(等目标首次有效攻击才启动,见 onDescentTimerAttack)。
        ModAttachments.setTeruDescentCaster(receiver, Optional.of(caster.getUUID()));
        ModAttachments.setTeruDescentAtkBonus(receiver, bonusAtk);
        ModAttachments.setTeruDescentDefBonus(receiver, bonusDef);
        ModAttachments.setTeruDescentAttackBase(receiver, attackBase);
        ModAttachments.setTeruDescentTimerStarted(receiver, false);
        ModAttachments.setTeruDescentNewTargets(receiver, "");

        // ③ 可见载体:若目标免疫效果被拦下,立即回滚目标状态且不触发狐光/攻防缓存副作用
        TeruDescentEffect.apply(receiver);
        boolean active = TeruDescentEffect.has(receiver);
        if (!active) {
            clearDescentState(receiver);
            return false;
        }
        if (receiver != caster) Attempt.begin(receiver, "chaseHits").source = caster.getUUID();
        ModAttachments.setTeruDescentTarget(caster, Optional.of(receiver.getUUID()));
        ModAttachments.setTeruAtkBonusCache(caster, bonusAtk);
        DiceCombatModifiers.setDefenseArmorBonus(caster, DEF_ARMOR_KEY, bonusDef);
        if (!(caster instanceof Player)) {
            trackEntityCaster(caster);
        }
        if (!(receiver instanceof Player)) {
            trackEntityDescent(receiver);
        }

        // ④ 主动施放瞬间:+3 层狐光(夹逼上限)
        addLayers(caster, SignSkillUpgrade.TERU_CAST_LAYERS.value(caster, HUGUANG_ON_ACTIVE));

        ChatNotices.sendToOther(caster, receiver, "msg.astral_dice.teru_descent_received",
                caster.getDisplayName(), bonusAtk, bonusDef);
        if (caster instanceof ServerPlayer serverCaster) {
            ChatNotices.send(serverCaster, "msg.astral_dice.teru_descent_applied",
                    receiver.getDisplayName(), bonusAtk, bonusDef);
            startTargetActiveCooldown(serverCaster, receiver, SIGN_ID, true);
        } else {
            SignActiveTargetLocks.begin(caster, receiver, SIGN_ID);
        }
        return true;
    }

    //  玩家级 tick(施法者侧派生 + 目标侧 2 分钟倒计时自检 + 狐光镜像)

    /**
     * 玩家级 tick(由 {@code event/PlayerTickEvents} **每 tick** 驱动;仅服务端)。
     *
     * <p>职责:
     * <ol>
     *   <li><b>施法者侧</b>{@link #tickCasterSide}:解析/自愈降神链接,把目标记录里的攻击加成镜像进缓存、
     *       防御加成折算进护甲;链接失效(目标效果结束/死亡/登出)则两者同 tick 归零;</li>
     *   <li><b>目标侧</b>{@link #tickTargetSide}:2 分钟倒计时的自检与到期收尾(效果实例被外力移除
     *       ⇒ {@code endDescent});</li>
     *   <li><b>狐光镜像</b>:把附件层数镜像为 HUD 效果(>0 显示层数,0 移除)。</li>
     * </ol>
     *
     * <p>⚠️ 1.20.1 的 {@code TickEvent.PlayerTickEvent} 每 tick 派发 **START + END 两次**:本方法
     * 对该重复调用**幂等**(全部走"读状态 → 条件不满足即返回",无消费型计数)。
     */
    public static void tick(Player player) {
        if (player == null || player.level().isClientSide()) return;
        tickCasterSide(player);
        tickTargetSide(player);
        HuguangEffect.mirror(player, getLayers(player));
    }

    /** 施法者侧:维护「我 → 目标」链接与两个派生值(攻击加成缓存 + 护甲折算) */
    private static void tickCasterSide(LivingEntity caster) {
        LivingEntity target = isEquipped(caster) ? resolveTarget(caster, true) : null;
        if (target == null) {
            // 链接失效:加成必须同 tick 清零,不留"效果结束仍吃加成"的残留
            if (ModAttachments.getTeruAtkBonusCache(caster) != 0) {
                ModAttachments.setTeruAtkBonusCache(caster, 0);
            }
            DiceCombatModifiers.setDefenseArmorBonus(caster, DEF_ARMOR_KEY, 0);
            return;
        }
        int bonusAtk = ModAttachments.getTeruDescentAtkBonus(target);
        int bonusDef = ModAttachments.getTeruDescentDefBonus(target);
        if (ModAttachments.getTeruAtkBonusCache(caster) != bonusAtk) {
            ModAttachments.setTeruAtkBonusCache(caster, bonusAtk);
        }
        DiceCombatModifiers.setDefenseArmorBonus(caster, DEF_ARMOR_KEY, bonusDef);
    }

    /**
     * **有效攻击 → 启动 2 分钟倒计时**(由 {@code combat/DiceCombatEvents} 在「**任意攻击行为(近战/远程)命中**
     * 骰神赐福合法目标」时调用;挂在被施加者即降神目标身上)。
     *
     * <p>幂等且**只启动一次**:已启动则直接返回 ⇒ 后续攻击不回满、不重置。
     * 未处于生效期(无 {@code teru_descent_caster} 真值)时无操作。
     */
    public static void onDescentTimerAttack(LivingEntity player) {
        if (player == null || player.level().isClientSide()) return;
        if (ModAttachments.getTeruDescentCaster(player).isEmpty()) return;
        if (!SignActiveTargetLocks.isTargetEffectEnabled(player, SIGN_ID)) {
            endDescent(player);
            return;
        }
        if (ModAttachments.isTeruDescentTimerStarted(player)) return;
        LivingEntity caster = descentCasterOf(player);
        if (caster != null && !isCurrentTarget(caster, player)) {
            endDescent(player);
            return;
        }
        ModAttachments.setTeruDescentTimerStarted(player, true);
        TeruDescentEffect.startTimer(player);
        if (!TeruDescentEffect.has(player)) {
            endDescent(player);
            return;
        }
        LOGGER.debug("[Astral Dice][Teru] 2 分钟倒计时启动(首次有效攻击): player={}",
                player.getName().getString());
    }

    /**
     * 目标侧:2 分钟倒计时的**自检与到期收尾**(语义与 {@code ZhaoSignItem#tickBlessing} 逐字相同)。
     *
     * <p>三条路径全部收敛到 {@link #endDescent}:
     * <ol>
     *   <li>效果实例被外力移除(如 {@code /effect clear})⇒ 自检发现实例不存在;</li>
     *   <li>倒计时已启动且剩余时长 ≤ 0(原版把时长走到 0 时通常已自行摘除实例 ⇒ 落入上一条;
     *       这里额外兜住"时长已 ≤ 0 但实例仍在"的一拍);</li>
     *   <li>真值仍在而效果实例没了 ⇒ 按「是否已启动」补齐(见 {@link TeruDescentEffect#refresh})。</li>
     * </ol>
     */
    private static void tickTargetSide(LivingEntity target) {
        if (ModAttachments.getTeruDescentCaster(target).isEmpty()) return;
        if (!SignActiveTargetLocks.isTargetEffectEnabled(target, SIGN_ID)) {
            endDescent(target);
            return;
        }
        net.minecraft.world.effect.MobEffectInstance inst =
                target.getEffect(ModEffects.TERU_DESCENT.get());
        if (inst == null) {
            // 自检:效果实例不存在(外力移除 / 自然到期后原版已自行摘除)⇒ 收尾
            endDescent(target);
            return;
        }
        boolean started = ModAttachments.isTeruDescentTimerStarted(target);
        if (started && !inst.isInfiniteDuration() && inst.getDuration() <= 0) {
            // 时长已耗尽但实例仍在(三线摘除时机不完全一致)⇒ 收尾
            endDescent(target);
            return;
        }
        // 兜住"实例在但状态未被标记"的旧存档:旧存档没有 timer_started 键 ⇒ 默认 false
        // ⇒ 视作未启动,等待目标攻击,与需求一致(无需额外处理)。
        TeruDescentEffect.refresh(target, started);
    }

    /**
     * **结束降神(唯一收敛点)**:清目标侧全部记录 + 移除效果实例;施法者在线则同步清零其派生值。
     *
     * <p>狐光层数与装备水位**不清**(层数跨死亡/重登保留;水位是防刷守卫,见
     * {@link #onAttackCardsEquipped})。
     */
    public static void endDescent(LivingEntity target) {
        if (target == null || target.level().isClientSide()) return;
        clearDescentState(target);
        if (TeruDescentEffect.has(target)) TeruDescentEffect.remove(target);
    }

    private static void clearDescentState(LivingEntity target) {
        untrackEntityDescent(target);
        SignActiveTargetLocks.endEffect(target, SIGN_ID);
        Optional<UUID> casterId = ModAttachments.getTeruDescentCaster(target);
        ModAttachments.setTeruDescentCaster(target, Optional.empty());
        ModAttachments.setTeruDescentAtkBonus(target, 0);
        ModAttachments.setTeruDescentDefBonus(target, 0);
        ModAttachments.setTeruDescentAttackBase(target, 0);
        ModAttachments.setTeruDescentTimerStarted(target, false);
        Attempt.take(target, "chaseHits");
        ModAttachments.setTeruDescentNewTargets(target, "");
        if (casterId.isPresent()) {
            LivingEntity caster = loadedEntity(target, casterId.get());
            if (caster != null && ModAttachments.getTeruDescentTarget(caster).filter(target.getUUID()::equals).isPresent()) {
                ModAttachments.setTeruAtkBonusCache(caster, 0);
                DiceCombatModifiers.setDefenseArmorBonus(caster, DEF_ARMOR_KEY, 0);
                ModAttachments.setTeruDescentTarget(caster, Optional.empty());
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var server = event.getServer();
        if (!ACTIVE_ENTITY_TERU_CASTERS.isEmpty()) {
            for (LivingEntity caster : List.copyOf(ACTIVE_ENTITY_TERU_CASTERS)) {
                if (caster == null || caster.isRemoved() || !caster.isAlive() || caster.level().isClientSide()) {
                    ACTIVE_ENTITY_TERU_CASTERS.remove(caster);
                    continue;
                }
                if (caster.level().getServer() != server) continue;
                tickCasterSide(caster);
                if (isEquipped(caster)) {
                    HuguangEffect.mirror(caster, getLayers(caster));
                } else {
                    HuguangEffect.clear(caster);
                    if (ModAttachments.getTeruDescentTarget(caster).isEmpty()
                            && ModAttachments.getTeruAtkBonusCache(caster) == 0) {
                        ACTIVE_ENTITY_TERU_CASTERS.remove(caster);
                    }
                }
            }
        }
        if (!ACTIVE_ENTITY_DESCENTS.isEmpty()) {
            for (LivingEntity target : List.copyOf(ACTIVE_ENTITY_DESCENTS)) {
                if (target == null || target.isRemoved() || !target.isAlive() || target.level().isClientSide()) {
                    ACTIVE_ENTITY_DESCENTS.remove(target);
                    continue;
                }
                if (target.level().getServer() != server) continue;
                tickTargetSide(target);
                if (ModAttachments.getTeruDescentCaster(target).isEmpty()) {
                    ACTIVE_ENTITY_DESCENTS.remove(target);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDescentRemoved(MobEffectEvent.Remove event) {
        if (event.isCanceled() || ModEffectRemoval.isInternal() || EffectTimerGuard.isForcedRemoval()) return;
        var instance = event.getEffectInstance();
        if (!event.getEntity().level().isClientSide() && SIGN_ID.equals(SignActiveTargetLocks.signIdForEffect(instance))) {
            clearDescentState(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onDescentExpired(MobEffectEvent.Expired event) {
        var instance = event.getEffectInstance();
        if (!event.getEntity().level().isClientSide() && SIGN_ID.equals(SignActiveTargetLocks.signIdForEffect(instance))) {
            clearDescentState(event.getEntity());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDescentTargetDeath(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (ModAttachments.getTeruDescentCaster(target).isPresent()) {
            endDescent(target);
        }
        if (!(target instanceof Player)) {
            ModAttachments.setTeruAtkBonusCache(target, 0);
            DiceCombatModifiers.setDefenseArmorBonus(target, DEF_ARMOR_KEY, 0);
            untrackEntityCaster(target);
        }
    }

    //  被动「狐光」增层(事件式 + 两条防刷守卫)

    // 守卫 ①:拾取不计层 —— 本类**刻意不订阅**任何拾取事件
    // (1.20.1 侧对应 EntityItemPickupEvent / PlayerEvent.ItemPickupEvent;此处不出现这些 import 即为"未挂")。
    // 理由:丢弃 → 捡起 可零成本循环,与 VitaminPillChipItem 的既有注释(拾取不触发)同一口径。

    /** 是否为**攻击牌**(combat_cards 标签中非防御的 7 张;判定真值 = {@link CardRegistry}) */
    public static boolean isAttackCard(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        String type = CardRegistry.itemToType(stack);
        return type != null && !CardRegistry.isDefense(type);
    }


    /**
     * 获得攻击牌(**两条**入口:①{@code item/chip/VitaminPillChipItem#giveCard} 的成功入包分支 —— 随机发牌/立牌奖励/筹码/事件系统等全部模组发牌路径;
     * ②{@code VitaminPillChipItem#notifyCardObtained} —— **购买即获得**,由卡牌商店购买与村民交易购得卡牌调用)。
     */
    public static void onAttackCardGained(Player actor, ItemStack card) {
        onAttackCardGained((LivingEntity) actor, card);
    }

    public static void onAttackCardGained(LivingEntity actor, ItemStack card) {
        if (actor == null || actor.level().isClientSide()) return;
        if (!isAttackCard(card)) return;
        onAttackCardCount(actor, card.getCount());
    }

    /** 按**张数**计层(调用方已完成"是攻击牌"判定) */
    public static void onAttackCardCount(Player actor, int count) {
        onAttackCardCount((LivingEntity) actor, count);
    }

    public static void onAttackCardCount(LivingEntity actor, int count) {
        if (actor == null || actor.level().isClientSide()) return;
        if (count <= 0) return;
        creditLayers(actor, count);
    }

    /**
     * 装备攻击牌计层(**守卫 ②:历史同时装备水位去重**)。
     */
    public static void onAttackCardsEquipped(Player actor, Map<String, Integer> equippedAttackCards) {
        onAttackCardsEquipped((LivingEntity) actor, equippedAttackCards);
    }

    public static void onAttackCardsEquipped(LivingEntity actor, Map<String, Integer> equippedAttackCards) {
        if (actor == null || actor.level().isClientSide()) return;
        if (equippedAttackCards == null || equippedAttackCards.isEmpty()) return;
        Map<String, Integer> watermark = parseWatermark(ModAttachments.getTeruEquipWatermark(actor));
        int delta = 0;
        boolean raised = false;
        for (Map.Entry<String, Integer> entry : equippedAttackCards.entrySet()) {
            int now = Math.max(0, entry.getValue());
            int previous = watermark.getOrDefault(entry.getKey(), 0);
            if (now > previous) {
                delta += now - previous;
                watermark.put(entry.getKey(), now);
                raised = true;
            }
        }
        if (raised) {
            ModAttachments.setTeruEquipWatermark(actor, formatWatermark(watermark));
        }
        if (delta > 0) {
            creditLayers(actor, delta);
        }
    }

    /**
     * 「行为者 → 狐光持有者」映射并计层:行为者佩戴教主立牌 ⇒ 本人 +N;
     * 行为者是某人的降神目标 ⇒ 该**施法者** +N(两者可同时成立,各自独立结算)。
     */
    private static void creditLayers(LivingEntity actor, int count) {
        if (isEquipped(actor)) {
            addLayers(actor, count);
        }
        LivingEntity caster = descentCasterOf(actor);
        if (caster != null && caster != actor) {
            FoxFireReserve.adjust(caster, count);
        }
    }

    /**
     * 降神目标的「**追击**」额外伤害(2026-09-28 用户裁决:由「追加攻击力」改为「额外伤害」)。
     */
    public static int descendChaseDamage(LivingEntity attacker, LivingEntity victim) {
        if (attacker == null || victim == null) return 0;
        if (attacker.level().isClientSide()) return 0;
        if (victim == attacker) return 0;
        if (!TeruDescentEffect.has(attacker) || ModAttachments.getTeruDescentCaster(attacker).isEmpty()) return 0;
        if (!com.merlinkitsune.astral_dice.combat.DiceCombatEvents.isBlessingTarget(victim, attacker)) return 0;
        // 施法者离线或未加载时无法写其数据 ⇒ 本次不加成、不消耗
        LivingEntity caster = descentCasterOf(attacker);
        if (caster == null) return 0;
        if (!isCurrentTarget(caster, attacker)) {
            endDescent(attacker);
            return 0;
        }
        String recorded = ModAttachments.getTeruDescentNewTargets(attacker);
        String victimId = victim.getUUID().toString();
        if (!containsTarget(recorded, victimId)) {
            // 攻击**新目标**:消耗 1 层「狐光」;层数已为 0 ⇒ 不消耗、本次不追加
            // (用户口径:「攻击新目标时若已经没有狐光,则不追加伤害」)。
            if (FoxFireReserve.layers(caster) <= 0) return 0;
            ModAttachments.setTeruDescentNewTargets(attacker, appendTarget(recorded, victimId));
            FoxFireReserve.adjust(caster, -1);
            var chaseRun = Attempt.find(attacker, "chaseHits");
            if (chaseRun != null) chaseRun.target = victim.getUUID();
        }
        // **维持**:同一目标的后续攻击照常触发追击(「攻击基数 B + 当前剩余层数」),且**不再消耗**。
        // 旧实现「已攻击过的目标直接 return 0」使加伤只对每个目标**第一击**生效。
        int chase = ModAttachments.getTeruDescentAttackBase(attacker) + FoxFireReserve.layers(caster);
        LOGGER.debug("[Astral Dice][Teru] 追击额外伤害: victim={} visited={} base={} remainLayers={} chase={}",
                victim.getName().getString(), containsTarget(recorded, victimId),
                ModAttachments.getTeruDescentAttackBase(attacker), FoxFireReserve.layers(caster), chase);
        return chase;
    }

    //  生命周期(死亡 / 重登 / 登出)

    /**
     * **死亡清场**(由 {@code event/PlayerLifecycleHandler} 的死亡处理在移除骰神赐福的同一段调用)。
     *
     * <p>① 本人是降神目标 ⇒ {@link #endDescent};② 本人是施法者 ⇒ 派生值就地清零
     * (层数与装备水位在 1.20.1 侧经 {@code AstralData#onPlayerClone} 白名单跨死亡保留)。
     */
    public static void onOwnerDeathCleanup(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (ModAttachments.getTeruDescentCaster(player).isPresent()) {
            endDescent(player);
        }
        ModAttachments.setTeruAtkBonusCache(player, 0);
        DiceCombatModifiers.setDefenseArmorBonus(player, DEF_ARMOR_KEY, 0);
        // 目标仍存活时保留链接，重生后根据目标记录恢复攻防加成。
    }

    /**
     * **重登处理**(由 {@code PlayerLifecycleHandler#onPlayerLoggedInClearDiceBlessing} 在同一段调用)。
     *
     * <p>口径(规格文档 A2):目标重登 ⇒ 降神**不跨会话残留**(与白泽赐福同口径,{@link #endDescent});
     * 施法者重登 ⇒ 降神**保留**,并就地重建指针与镜像缓存(目标记录是唯一真值)。
     */
    public static void onOwnerRelogin(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (ModAttachments.getTeruDescentCaster(player).isPresent()) {
            endDescent(player);
        } else if (ModAttachments.getTeruDescentTarget(player).isPresent()) {
            resolveTarget(player);
        }
        HuguangEffect.mirror(player, getLayers(player));
    }

    /**
     * **登出**:本人是降神目标 ⇒ 立即结束降神(需求:「被附身者离开 ⇒ 施法者加成立即清除」);
     * 施法者登出无需额外清理(其加成本就是每 tick 派生,离线即自然停止;目标身上的降神不受影响)。
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        // 1.20.1 的 PlayerEvent#getEntity() 静态类型就是 Player(直接取用,不用 instanceof 模式)
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide()) return;
        if (ModAttachments.getTeruDescentCaster(player).isPresent()) {
            endDescent(player);
        }

    }

    /** 卸牌只清施放者的收益。受术者消耗这次降神独立保留的狐光。 */
    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        FoxFireReserve.detach(player, getLayers(player));
        setLayers(player, 0);
        HuguangEffect.clear(player);
        ModAttachments.setTeruAtkBonusCache(player, 0);
        DiceCombatModifiers.setDefenseArmorBonus(player, DEF_ARMOR_KEY, 0);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        if (!holder.isDeadOrDying()) {
            FoxFireReserve.detach(holder, getLayers(holder));
            setLayers(holder, 0);
        }
        HuguangEffect.clear(holder);
        ModAttachments.setTeruAtkBonusCache(holder, 0);
        DiceCombatModifiers.setDefenseArmorBonus(holder, DEF_ARMOR_KEY, 0);
        untrackEntityCaster(holder);
    }

    //  内部工具

    private static LivingEntity resolveTarget(LivingEntity caster) {
        return resolveTarget(caster, true);
    }

    private static LivingEntity resolveTarget(LivingEntity caster, boolean repairCache) {
        if (caster == null || caster.level().isClientSide() || !CurioSlotUtil.hasDiceEquipped(caster)) return null;
        UUID casterId = caster.getUUID();
        Optional<UUID> pointer = ModAttachments.getTeruDescentTarget(caster);
        UUID targetId = pointer.orElseGet(() -> SignActiveTargetLocks.activeTargetId(caster, SIGN_ID));
        if (targetId != null) {
            LivingEntity target = loadedEntity(caster, targetId);
            if (target != null && target.isAlive() && TeruDescentEffect.has(target)
                    && ModAttachments.getTeruDescentCaster(target).filter(casterId::equals).isPresent()
                    && SignActiveTargetLocks.ownsActiveCast(caster, target, SIGN_ID)) {
                if (repairCache && pointer.filter(targetId::equals).isEmpty()) {
                    ModAttachments.setTeruDescentTarget(caster, Optional.of(targetId));
                    ModAttachments.setTeruAtkBonusCache(caster, ModAttachments.getTeruDescentAtkBonus(target));
                    DiceCombatModifiers.setDefenseArmorBonus(caster, DEF_ARMOR_KEY,
                            ModAttachments.getTeruDescentDefBonus(target));
                }
                return target;
            }
        }
        if (!isEquipped(caster) && ModAttachments.getTeruAtkBonusCache(caster) == 0) return null;
        var server = caster.level().getServer();
        if (server == null) return null;
        for (ServerPlayer candidate : server.getPlayerList().getPlayers()) {
            if (candidate.isAlive() && TeruDescentEffect.has(candidate)
                    && ModAttachments.getTeruDescentCaster(candidate).filter(casterId::equals).isPresent()
                    && SignActiveTargetLocks.ownsActiveCast(caster, candidate, SIGN_ID)) {
                if (repairCache) {
                    ModAttachments.setTeruDescentTarget(caster, Optional.of(candidate.getUUID()));
                    ModAttachments.setTeruAtkBonusCache(caster, ModAttachments.getTeruDescentAtkBonus(candidate));
                    DiceCombatModifiers.setDefenseArmorBonus(caster, DEF_ARMOR_KEY,
                            ModAttachments.getTeruDescentDefBonus(candidate));
                }
                return candidate;
            }
        }
        return null;
    }

    /** 跨维度解析在线玩家或已加载生物实体 */
    private static LivingEntity loadedEntity(LivingEntity context, UUID id) {
        if (context == null || id == null) return null;
        Player player = onlinePlayer(context, id);
        if (player != null) return player;
        if (!(context.level() instanceof ServerLevel current)) return null;
        if (current.getEntity(id) instanceof LivingEntity local) return local;
        for (ServerLevel level : current.getServer().getAllLevels()) {
            if (current != level && level.getEntity(id) instanceof LivingEntity entity) return entity;
        }
        return null;
    }

    private static boolean isCurrentTarget(LivingEntity caster, LivingEntity target) {
        return SignActiveTargetLocks.ownsActiveCast(caster, target, SIGN_ID);
    }

    private static LivingEntity descentCasterOf(LivingEntity target) {
        if (target == null) return null;
        Optional<UUID> casterId = ModAttachments.getTeruDescentCaster(target);
        if (casterId.isEmpty()) return null;
        return loadedEntity(target, casterId.get());
    }

    /** 跨维度解析在线玩家 */
    private static Player onlinePlayer(LivingEntity context, UUID id) {
        if (context == null || id == null || context.level().getServer() == null) return null;
        return context.level().getServer().getPlayerList().getPlayer(id);
    }

    // ---- 「已攻击目标集」的字符串集读写(逗号分隔;沿用 flashlight_granted_targets 的既有口径) ----

    private static boolean containsTarget(String set, String id) {
        if (set == null || set.isEmpty() || id == null) return false;
        for (String part : set.split(",")) {
            if (part.equals(id)) return true;
        }
        return false;
    }

    private static String appendTarget(String set, String id) {
        Set<String> ids = new LinkedHashSet<>();
        if (set != null && !set.isEmpty()) {
            for (String part : set.split(",")) {
                if (!part.isEmpty()) ids.add(part);
            }
        }
        ids.add(id);
        return String.join(",", ids);
    }

    // ---- 装备水位("type=count;type=count")的读写 ----

    private static Map<String, Integer> parseWatermark(String raw) {
        Map<String, Integer> map = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String part : raw.split(";")) {
            if (part.isEmpty()) continue;
            int eq = part.lastIndexOf('=');
            if (eq <= 0 || eq >= part.length() - 1) continue;
            try {
                map.put(part.substring(0, eq), Integer.parseInt(part.substring(eq + 1)));
            } catch (NumberFormatException ignored) {
                // 脏数据不致命:跳过该条(水位是"下限保护",缺失只会更保守地不再计层)
            }
        }
        return map;
    }

    private static String formatWatermark(Map<String, Integer> watermark) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : watermark.entrySet()) {
            if (sb.length() > 0) sb.append(';');
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return sb.toString();
    
}
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("teru", owner, "needs_player_session");
    }
}
