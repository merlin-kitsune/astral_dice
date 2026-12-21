package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;

import com.merlinkitsune.astral_dice.item.sign.SignDiceState;
import java.util.Optional;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.RenShieldVisibility;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.item.sign.RenSignItem;
import com.merlinkitsune.astral_dice.network.RenShieldStatePayload;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

/**
 * 鼠鼠护盾(游戏大师立牌 ren)的服务端权威管理。
 *
 * <h2>语义(逐条)</h2>
 * <ul>
 *   <li><b>护盾</b> = 3 黄心({@link #SHIELD_ABSORPTION} = 6 点吸收)+ 抗性提升 +
 *       1 层反击。由 {@link com.merlinkitsune.astral_dice.effect.RenShieldEffect}
 *       的效果实例作为「是否持有护盾」的唯一真值;</li>
 *   <li>护盾生命独立保存。再授予只补至上限，普通伤害吸收不为护盾续命。</li>
 *   <li>破盾一击最多消耗护盾剩余生命。平台扣除黄心后立即结算，保留其他来源的吸收和已触发的反击。</li>
 *   <li><b>无时限</b>:{@link #SHIELD_EFFECT_DURATION_TICKS}(20:00)只是刷新窗口,
 *       剩余低于 {@link #SHIELD_REFRESH_THRESHOLD_TICKS}(5:00)时自动延长回 20:00 ⇒ HUD 上的倒计时
 *       **不代表护盾到期**(护盾由自身生命耗尽、死亡或效果移除结束);</li>
 *   <li><b>被动「鼠鼠救我」只作用于佩戴者本人</b>:佩戴 ren 立牌且超过 {@link #PASSIVE_INTERVAL_TICKS}
 *       (5:00)没有护盾时自动获得 **1 张随机卡牌 + 鼠鼠护盾**(发奖在
 *       {@link RenSignItem#onPassiveTriggered},与主动同口径)。计时基准是**玩家级附件**(非同步 long)+
 *       {@code level.getGameTime()},该时钟存于 level.dat ⇒ 跨重登继续累加(关服期间不推进);</li>
 *   <li><b>卸下立牌不清盾</b>:护盾也可以来自别人的主动技能,其生命周期只由「被打空」等终结条件决定;</li>
 *   <li><b>HUD 图标口径</b>:护盾效果本身**保留图标**;我们施加的**抗性提升隐藏图标**
 *       ({@code showIcon=false},玩家可见的只有护盾与激活中的反击两个图标);可激活次数不显示图标,
 *       反击状态由 {@code CounterStateManager} 独立施加,图标 = images/反击.png。</li>
 * </ul>
 *
 * <p>驱动:自带 {@code PlayerTickEvent.Post} 订阅(不改动热点文件 {@code event/PlayerTickEvents})。
 * 每 tick 兜底检查护盾生命,被动计时/效果刷新每 20 tick 做一次。
 *
 * <h2>26.1.2 平台差异（相对 1.21.1 基准，语义零差异）</h2>
 * <ol>
 *   <li><b>药水效果常量改名</b>:1.21.1 的 {@code MobEffects.RESISTANCE} 在 26.1.2 名为
 *       {@code MobEffects.RESISTANCE}(见 26.1.2 既有 {@code item/card/UnwaveringCardItem.java:42}、
 *       {@code item/sign/JasmineSignItem.java:66});时长/放大器口径不变。</li>
 *   <li>其余逐字同形:{@code setAbsorptionAmount} 的 {@code [0, getMaxAbsorption()]} 钳制、
 *       六参 {@code MobEffectInstance(Holder,int,int,boolean,boolean,boolean)}
 *       ({@code world/effect/MobEffectInstance.java:65})、{@code hasEffect/getEffect(Holder<MobEffect>)}
 *       ({@code world/entity/LivingEntity.java:1005,1009})、{@code EffectTimerGuard.apply/record}、
 *       {@code ModEffectRemoval.remove}、{@code PacketDistributor.sendToPlayer} 在 26.1.2 均同签名。
 *       <b>注</b>:{@code PlayerTickEvent.Post} 的 {@code event.getEntity()} 见 26.1.2 既有
 *       {@code event/PlayerTickEvents.java:128-129}。</li>
 * </ol>
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class RenShieldManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(RenShieldManager.class);

    /** 护盾提供的吸收量:3 黄心 = 6 点 */
    public static final float SHIELD_ABSORPTION = RenShieldHealth.MAX;
    /** 护盾效果时长(仅作刷新窗口;护盾没有真实时限) */
    public static final int SHIELD_EFFECT_DURATION_TICKS = 20 * 60 * 20;
    /** 护盾效果剩余低于该值时延长回满 */
    public static final int SHIELD_REFRESH_THRESHOLD_TICKS = 20 * 60 * 5;
    /** 我们施加的抗性提升时长与刷新阈值 */
    public static final int RESISTANCE_DURATION_TICKS = 20 * 60 * 20;
    public static final int RESISTANCE_REFRESH_THRESHOLD_TICKS = 20 * 60 * 5;
    /** 被动「鼠鼠救我」:超过 5 分钟没有护盾则自动补一个(仅佩戴者本人) */
    public static final int PASSIVE_INTERVAL_TICKS = 20 * 60 * 5;
    /** 被动/刷新类检查的间隔(tick) */
    private static final int SLOW_INTERVAL_TICKS = 20;
    private static final Set<LivingEntity> ACTIVE_ENTITY_SHIELDS = Collections.newSetFromMap(new WeakHashMap<>());

    private RenShieldManager() {
    }

    public static void trackEntity(LivingEntity entity) {
        if (entity != null && !(entity instanceof Player) && !entity.level().isClientSide()
                && ACTIVE_ENTITY_SHIELDS.add(entity) && isShielded(entity)) {
            broadcastShieldStates(entity);
        }
    }

    /** 玩家当前是否持有鼠鼠护盾(效果实例是唯一真值) */
    public static boolean isShielded(Player player) {
        return isShielded((LivingEntity) player);
    }

    public static boolean isShielded(LivingEntity holder) {
        return holder != null && holder.hasEffect(ModEffects.REN_SHIELD);
    }

    /** 护盾发放后独立结算，普通吸收不参与护盾额度。 */
    public static float remainingShieldAbsorption(Player player) {
        return remainingShieldAbsorption((LivingEntity) player);
    }

    public static float remainingShieldAbsorption(LivingEntity holder) {
        if (!isShielded(holder)) return 0.0F;
        return RenShieldHealth.remaining(holder);
    }

    public static void grantShield(Player player) {
        grantShield((LivingEntity) player, true);
    }

    public static void grantShield(LivingEntity target) {
        grantShield(target, true);
    }

    /**
     * 主动与被动共用同一份护盾。再授予时保留普通吸收，补满护盾。
     *
     * @param notify 是否给获得者发 actionbar「鼠鼠护盾已生效」提示(主动技能会另发一条汇总提示,
     *               故由调用方决定,避免同 tick 两条 actionbar 互相覆盖)
     */
    public static void grantShield(Player player, boolean notify) {
        grantShield((LivingEntity) player, (LivingEntity) player, notify);
    }

    public static void grantShield(LivingEntity target, boolean notify) {
        grantShield(target, target, notify);
    }

    public static void grantShield(Player player, Player caster, boolean notify) {
        grantShield((LivingEntity) player, (LivingEntity) caster, notify);
    }

    public static void grantShield(LivingEntity target, LivingEntity caster, boolean notify) {
        if (caster == null || !CurioSlotUtil.hasDiceEquipped(caster)) return;
        if (target == null || target.level().isClientSide() || !target.isAlive()) return;
        if (caster instanceof Player playerCaster) SignDiceState.reconcile(playerCaster, true);
        boolean already = isShielded(target);
        float ordinary = RenShieldHealth.ordinary(target);

        // 顺序要紧:先施加护盾效果(由它提供 +6 的 MAX_ABSORPTION 上限),再写吸收值
        // —— 否则 setAbsorptionAmount 会把 10 钳回 0(属性基础值为 0)。
        // 六参构造 = (效果, 时长, 等级, ambient, visible, showIcon) ⇒ 关粒子、**保留 HUD 图标**(模组强制口径)
        MobEffectInstance shield = shieldInstance();
        target.addEffect(shield);
        if (!isShielded(target)) return;
        ModAttachments.setRenShieldCaster(target, Optional.of(caster.getUUID()));
        RenShieldHealth.refill(target, ordinary);
        // 显式记一次计时守卫的结束刻(守卫按 max 取,延长语义不受影响)
        if (target instanceof Player playerTarget) {
            EffectTimerGuard.record(playerTarget, shield);
        }

        applyOrRefreshResistance(target, true);

        if (target instanceof Player playerTarget) {
            CounterStateManager.grant(playerTarget, 1);
        } else {
            CounterStateManager.grantEntity(target, 1);
            ACTIVE_ENTITY_SHIELDS.add(target);
        }
        ModAttachments.setRenShieldLastSeenTick(target, target.level().getGameTime());

        if (notify && target instanceof Player playerTarget) {
            notifyShieldGained(playerTarget);
        }
        // 护盾状态变化 ⇒ 广播可见性(原版不同步 mob effect 给他人,见 broadcastShieldStates)
        broadcastShieldStates(target);
        LOGGER.debug("[Astral Dice][RenShield] granted target={} absorb={} ordinary={} already={} notify={}",
                target.getName().getString(), target.getAbsorptionAmount(), ordinary, already, notify);
    }

    /** 给获得者发 actionbar「鼠鼠护盾已生效」(主动技能对他人施放时由动作单独调用) */
    public static void notifyShieldGained(Player player) {
        sendActionBar(player, "msg.astral_dice.ren_shield_gained");
    }

    /**
     * 清空护盾(唯一清空入口):回收我们那份吸收、移除护盾效果与我们施加的抗性提升。
     *
     * @param reason 仅用于日志(吸收打空 / 效果缺失清理等)
     */
    public static void voidShield(Player player, String reason) {
        voidShield((LivingEntity) player, reason);
    }

    public static void voidShield(LivingEntity holder, String reason) {
        if (holder == null || holder.level().isClientSide()) return;
        float before = holder.getAbsorptionAmount();
        RenShieldHealth.release(holder);
        if (holder.hasEffect(ModEffects.REN_SHIELD)) {
            ModEffectRemoval.remove(holder, ModEffects.REN_SHIELD);
        }
        // 护盾效果移除后 MAX_ABSORPTION 回落,再钳一次避免留下无来源的隐形黄心
        // (1.20.1 的 setter 只把负值钳到 0,这一行在两线都是安全空操作)
        holder.setAbsorptionAmount(holder.getAbsorptionAmount());
        removeOwnResistance(holder);
        ModAttachments.setRenShieldCaster(holder, Optional.empty());
        if (!(holder instanceof Player)) ACTIVE_ENTITY_SHIELDS.remove(holder);
        // 护盾清空 ⇒ 广播可见性(重复广播同一状态幂等)
        broadcastShieldStates(holder);
        LOGGER.debug("[Astral Dice][RenShield] voided holder={} reason={} absorb={} -> {}",
                holder.getName().getString(), reason, before, holder.getAbsorptionAmount());
    }

    /** 效果已经消失时只收回未消耗的护盾，保留其他吸收。 */
    private static void cleanupStale(LivingEntity holder) {
        removeOwnResistance(holder);
        RenShieldHealth.release(holder);
        ModAttachments.setRenShieldCaster(holder, Optional.empty());
        if (!(holder instanceof Player)) ACTIVE_ENTITY_SHIELDS.remove(holder);
        // 效果被外部路径移除(/effect clear、牛奶、死亡等)时**不会**经过 voidShield
        // ⇒ 客户端镜像会残留「他有护盾」,故这里必须补一次广播。
        broadcastShieldStates(holder);
    }

    /**
     * 把「当前全服护盾持有者」的**全量**列表广播给所有玩家。
     *
     * <p><b>为什么必须另开通道</b>:原版从不同步 {@code MobEffectInstance} 给「本人 + 自己乘客」
     * 以外的玩家 —— 全 jar 构造 {@code ClientboundUpdateMobEffectPacket} 只有 4 处,全部只发本人
     * 或乘客;{@code ServerEntity} 内不含任何效果同步代码;原版为「他人可见」单开的发光轮廓与
     * 效果粒子两条通道都走 {@code SynchedEntityData}。⇒ 他人客户端 {@code hasEffect(REN_SHIELD)}
     * **恒为 false**,护盾球会只在持有者自己(第三人称)可见。详见 {@link RenShieldVisibility} 类头。
     *
     * <p><b>为什么是全量 + 全服广播</b>:① 全量天然幂等,且天然覆盖「清除」(不在列表即失效),
     * 不会因丢包或漏发而残留;② entityId 在**全服**唯一,列表落在别的维度不会命中任何已加载玩家
     * ⇒ 无需按维度/追踪范围裁剪;而按追踪范围裁剪反而会在「登录时目标在视野外」漏发。
     * 开销可忽略:本方法只在护盾授予/清空/清理时调用(低频),列表长度 = 当前持有者人数。
     */
    private static void broadcastShieldStates(LivingEntity trigger) {
        if (trigger == null || trigger.level().isClientSide()) return;
        MinecraftServer server = trigger.level().getServer();
        if (server == null) return;
        PacketDistributor.sendToAllPlayers(collectShieldedPayload(server));
    }

    /** 构造「当前全服护盾持有者」的全量载荷 */
    private static RenShieldStatePayload collectShieldedPayload(MinecraftServer server) {
        List<Integer> ids = new ArrayList<>();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (isShielded(other)) {
                ids.add(other.getId());
            }
        }
        for (LivingEntity entity : List.copyOf(ACTIVE_ENTITY_SHIELDS)) {
            if (entity != null && !entity.isRemoved() && entity.isAlive() && isShielded(entity)) {
                ids.add(entity.getId());
            }
        }
        return new RenShieldStatePayload(List.copyOf(ids));
    }

    /**
     * 玩家登录时单独补发一份全量:让每个新会话的**第一份包**就把客户端镜像整体刷新。
     * entityId 只在单个服务端会话内唯一(跨服务器/重启会撞号),全量替换是唯一的清理时机,
     * 因此这一步不是优化而是正确性所需。
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CounterStateManager.migrate(player);
        MinecraftServer server = player.level().getServer();
        if (server == null) return;
        PacketDistributor.sendToPlayer(player, collectShieldedPayload(server));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        tick(event.getEntity());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE_ENTITY_SHIELDS.isEmpty()) return;
        boolean pruned = false;
        for (LivingEntity entity : List.copyOf(ACTIVE_ENTITY_SHIELDS)) {
            if (entity == null || entity.isRemoved() || !entity.isAlive()) {
                ACTIVE_ENTITY_SHIELDS.remove(entity);
                pruned = true;
                continue;
            }
            tickEntityShield(entity);
        }
        if (pruned && event.getServer() != null) {
            PacketDistributor.sendToAllPlayers(collectShieldedPayload(event.getServer()));
        }
    }

    public static void tickPassive(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide() || holder instanceof Player) return;
        if (holder.isSpectator() || !holder.isAlive()) return;
        if (isShielded(holder)) {
            trackEntity(holder);
            return;
        }
        if (holder.tickCount % SLOW_INTERVAL_TICKS != 0) return;
        if (!RenSignItem.isEquipped(holder)) return;
        long now = holder.level().getGameTime();
        long last = ModAttachments.getRenShieldLastSeenTick(holder);
        if (last <= 0L) {
            ModAttachments.setRenShieldLastSeenTick(holder, now);
            return;
        }
        int waitTicks = SignSkillUpgrade.REN_SHIELD_WAIT_TICKS.value(holder, PASSIVE_INTERVAL_TICKS);
        if (now - last < waitTicks) return;
        ModAttachments.setRenShieldLastSeenTick(holder, now);
        RenSignItem.onPassiveTriggered(holder);
    }

    private static void tickEntityShield(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        CounterStateManager.reconcile(holder);
        if (isShielded(holder)) {
            if (RenShieldHealth.remaining(holder) <= 0.0F) {
                voidShield(holder, "absorption_empty");
                return;
            }
            if (holder.tickCount % SLOW_INTERVAL_TICKS != 0) return;
            ModAttachments.setRenShieldLastSeenTick(holder, holder.level().getGameTime());
            refreshShieldEffects(holder);
            return;
        }
        if (ModAttachments.isRenShieldOwnResistance(holder)
                || ModAttachments.getRenShieldCaster(holder).isPresent()
                || ModAttachments.getRenShieldHealth(holder) > 0.0F
                || ModAttachments.getRenShieldBaselineAbsorption(holder) != 0.0F) {
            cleanupStale(holder);
        } else if (ACTIVE_ENTITY_SHIELDS.remove(holder)) {
            broadcastShieldStates(holder);
        }
    }

    /** 每 tick 维护(服务端) */
    public static void tick(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (player.isSpectator() || !player.isAlive()) return;

        CounterStateManager.reconcile(player);
        if (isShielded(player)) {
            // 已耗尽的旧存档兜底，正常受击在当次结算中清盾。
            if (RenShieldHealth.remaining(player) <= 0.0F) {
                voidShield(player, "absorption_empty");
                return;
            }
            if (player.tickCount % SLOW_INTERVAL_TICKS != 0) return;
            // ② 记录「最后一次持有护盾」的时刻(被动计时基准)并刷新效果时长
            ModAttachments.setRenShieldLastSeenTick(player, player.level().getGameTime());
            refreshShieldEffects(player);
            return;
        }

        // 无护盾:清理残留簿记(效果被移除/离线期间异常等)+ 回收我们那份黄心
        if (ModAttachments.isRenShieldOwnResistance(player)
                || ModAttachments.getRenShieldCaster(player).isPresent()
                || ModAttachments.getRenShieldHealth(player) > 0.0F
                || ModAttachments.getRenShieldBaselineAbsorption(player) != 0.0F) {
            cleanupStale(player);
        }
        if (player.tickCount % SLOW_INTERVAL_TICKS != 0) return;
        // ③ 被动「鼠鼠救我」:仅佩戴者本人;首次观察记为起点(装备后 5 分钟首次补盾)
        if (!RenSignItem.isEquipped(player)) return;
        long now = player.level().getGameTime();
        long last = ModAttachments.getRenShieldLastSeenTick(player);
        if (last <= 0L) {
            ModAttachments.setRenShieldLastSeenTick(player, now);
            return;
        }
        int waitTicks = SignSkillUpgrade.REN_SHIELD_WAIT_TICKS.value(player, PASSIVE_INTERVAL_TICKS);
        if (now - last < waitTicks) return;
        ModAttachments.setRenShieldLastSeenTick(player, now);
        // 被动与主动口径一致 = 1 张随机卡牌 + 鼠鼠护盾
        RenSignItem.onPassiveTriggered(player);
    }

    /** 护盾存续期间维持护盾/抗性时长(剩余低于阈值时延长回满) */
    private static void refreshShieldEffects(LivingEntity holder) {
        MobEffectInstance shield = holder.getEffect(ModEffects.REN_SHIELD);
        if (shield != null && shield.getDuration() <= SHIELD_REFRESH_THRESHOLD_TICKS) {
            MobEffectInstance extended = shieldInstance();
            holder.addEffect(extended);
            if (holder instanceof Player player) EffectTimerGuard.record(player, extended);
        }
        applyOrRefreshResistance(holder, false);
    }

    private static MobEffectInstance shieldInstance() {
        return new MobEffectInstance(ModEffects.REN_SHIELD,
                SHIELD_EFFECT_DURATION_TICKS, 0, false, false, true);
    }

    /**
     * 施加或延长抗性提升。
     *
     * <p><b>图标口径(2026-09-25 用户裁决)</b>:我们施加的这份抗性提升 {@code showIcon=false}
     * —— 玩家可见的只有「鼠鼠护盾」与「反击」两个图标,抗性只作为数值生效。
     *
     * <p>只在玩家**当前没有**抗性提升时才由我们施加(并记 {@code ren_shield_own_resistance}),
     * 这样清空护盾时就能确定「这份抗性是我们给的」而不是玩家自己的药水;外部药水(或更高等级)
     * 覆盖我们时,放大器不再为 0,清空判据会据此放行、不误删。
     *
     * @param force 护盾刚获得时无条件检查一次(与 refresh 共用)
     */
    private static void applyOrRefreshResistance(LivingEntity holder, boolean force) {
        MobEffectInstance resistance = holder.getEffect(MobEffects.RESISTANCE);
        if (resistance == null) {
            PlayerEffectProtection.apply(holder, new MobEffectInstance(MobEffects.RESISTANCE,
                    RESISTANCE_DURATION_TICKS, 0, false, false, false));
            ModAttachments.setRenShieldOwnResistance(holder, true);
            return;
        }
        if (force) return;
        if (ModAttachments.isRenShieldOwnResistance(holder)
                && resistance.getDuration() <= RESISTANCE_REFRESH_THRESHOLD_TICKS) {
            PlayerEffectProtection.apply(holder, new MobEffectInstance(MobEffects.RESISTANCE,
                    RESISTANCE_DURATION_TICKS, 0, false, false, false));
        }
    }

    /** 只移除「我们施加的那份」抗性提升(放大器 0 且带我方标记),玩家的药水/更高等级一律保留 */
    private static void removeOwnResistance(LivingEntity holder) {
        if (!ModAttachments.isRenShieldOwnResistance(holder)) return;
        MobEffectInstance resistance = holder.getEffect(MobEffects.RESISTANCE);
        if (resistance != null && resistance.getAmplifier() == 0) {
            PlayerEffectProtection.removeNow(holder, MobEffects.RESISTANCE);
        }
        ModAttachments.setRenShieldOwnResistance(holder, false);
    }

    /** 最终伤害仅扣护盾剩余生命，超额部分不消耗普通吸收。实际抵扣由受击桥记录。 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenShieldAbsorb(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target == null || target.level().isClientSide()) return;
        float remaining = remainingShieldAbsorption(target);
        if (remaining <= 0.0F) return;
        if (!(target instanceof Player)) trackEntity(target);
        float damage = event.getNewDamage();
        if (damage <= remaining) return;
        var hit = DamageRuleRegistry.currentHit(event.getSource(), target);
        if (hit != null && remaining <= 2) hit.goals().shieldBreak = true;
        event.setNewDamage(remaining);
    }

    private static void sendActionBar(Player player, String langKey, Object... args) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        ActionBars.notice(serverPlayer, langKey, args);
    }
}