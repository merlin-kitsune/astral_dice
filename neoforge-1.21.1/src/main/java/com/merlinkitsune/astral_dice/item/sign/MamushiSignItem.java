package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.DragonRoarBreakEffect;
import com.merlinkitsune.astral_dice.effect.MamushiDragonEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.DragonCardUtil;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 蛟龙立牌(mamushi,传奇 UNCOMMON)。
 *
 * <h2>被动「湖沼之王」</h2>
 * 佩戴者**使其他角色获得卡牌**时累计「觉醒」(0 起,封顶 {@link #AWAKEN_MAX}):同一发牌事件内按**受益人去重**,
 * 每名新受益人 +1 层,单次事件封顶 {@link #AWAKEN_GRANT_CAP_PER_EVENT} 层(裁决 1)。
 * 事件边界 = **同一游戏刻内由同一佩戴者连续发放的多次发牌**(规格 §2.1.2 冻结口径)⇒ 用服务端静态
 * 批次表 {@link #GIVE_BATCH} 表达;唯一挂点是发牌漏斗
 * {@code item/chip/VitaminPillChipItem#giveCard(giver, receiver, card)}。
 *
 * <h2>真龙形态(锁存态)</h2>
 * 判据 {@link #isDragonForm}:{@code 佩戴立牌 && 觉醒 >= }{@link #AWAKEN_MAX};效果
 * {@link ModEffects#MAMUSHI_DRAGON}(图标 = 立牌贴图)由 {@link #onCurioTick} 每 tick 续期/移除。
 * 收益:攻击力 {@code +5}(骰战攻击修饰器实时谓词)、主动技取消范围限制、撕咬转龙之咆哮。
 * 觉醒**不消耗、不回落**(D4),只有**卸下立牌**才归零;死亡由
 * {@code .copyOnDeath()} + {@code DeathPreservedBonuses} 第 3 槽位两层机制保留。
 *
 * <h2>主动「连锁反应」(非选择器类,D5)</h2>
 * 直接生效:自身获得 1 张专属战斗牌(真龙形态给龙之咆哮,否则给撕咬),随后向
 * {@link #ACTIVE_RANGE} 格内的友方队友(无队伍 ⇒ 同维度其他玩家;真龙形态 ⇒ 同维度全体,裁决 3)
 * 各发 1 张随机牌,目标原本没有本模组卡牌时(判据见 {@link #hasAnyCard})追加 1 张;
 * 距离升序取最近 {@link #ACTIVE_MAX_TARGETS} 人，施放成功后立即开始冷却。
 *
 * <h2>专属战斗牌「撕咬 / 龙之咆哮」</h2>
 * 撕咬:费用 2 / 耐久 1 / 定值攻击 +3,装备且触发骰神赐福时每张 <b>+1 层觉醒</b>并**锁存**撕咬加成
 * (耐久 1 ⇒ 同一击稍后就被消耗,不锁存则加成当拍失效,见 {@link #onDiceBlessingTriggered});
 * 加成 = {@code min(当前觉醒, 4)} 实时取值(裁决 4),赐福结束即清。
 * 龙之咆哮:费用 3 / 耐久 5 / 定值攻击 +3,命中对受击者施加 缓慢 III 1:00 + 破防(护甲 −8 = 减 4 防御)
 * 1:00({@link #applyRoarDebuff},重复命中只刷新时长)。
 * 两张牌均为专属牌(不进随机池、无配方),只能由本立牌发放/转换获得。
 *
 * <p>常量与键名 = {@code docs/features/mamushi-sign-spec.md} §1(冻结,不得改名改值)。
 * 图标 = {@code images/蛟龙立牌.png}(实装路径 {@code textures/item/mamushi_sign.png});
 * 真龙形态图标 = 同一张图({@code textures/mob_effect/mamushi_dragon.png},逐字节相同)。
 */
public class MamushiSignItem extends BaseSignItem
        implements SignHooks.BiteBlessingTrigger, SignHooks.BlessingEnded, SignHooks.DragonRoar {

    //  常量(规格 §1 冻结表;两线同名同值)

    /** 立牌的物品注册 id(调试读数用;两线同名同值) */
    public static final String SIGN_ID = "astral_dice:mamushi_sign";

    /** 真龙形态阈值(觉醒层数) */
    public static final int AWAKEN_MAX = 8;
    /** 单次发牌事件的觉醒封顶层数(按受益人去重后计数) */
    public static final int AWAKEN_GRANT_CAP_PER_EVENT = 3;
    /** 撕咬加成的攻击力上限(加成 = {@code min(当前觉醒, 本值)},实时) */
    public static final int BITE_BONUS_CAP = 4;
    /** 真龙形态的攻击力加成 */
    public static final int DRAGON_FORM_ATTACK_BONUS = 5;
    /** 主动「连锁反应」的连锁范围(格);真龙形态取消该限制(裁决 3) */
    public static final double ACTIVE_RANGE = 12.0;
    /** 主动「连锁反应」的目标人数安全上限 */
    public static final int ACTIVE_MAX_TARGETS = 32;

    /** 撕咬:费用(真值 = {@code CardRegistry} 的 {@code "bite"} 注册项,此处为规格冻结常量) */
    public static final int BITE_COST = 2;
    /** 撕咬:耐久 */
    public static final int BITE_USES = 1;
    /** 撕咬:定值攻击贡献 */
    public static final int BITE_ATTACK = 3;

    /** 龙之咆哮:费用(真值 = {@code CardRegistry} 的 {@code "dragon_roar"} 注册项) */
    public static final int ROAR_COST = 3;
    /** 龙之咆哮:耐久 */
    public static final int ROAR_USES = 5;
    /** 龙之咆哮:定值攻击贡献 */
    public static final int ROAR_ATTACK = 3;
    /** 龙之咆哮命中施加的减益时长(1:00) */
    public static final int ROAR_DEBUFF_TICKS = DragonRoarBreakEffect.DURATION_TICKS;
    /** 龙之咆哮命中施加的缓慢等级(amplifier 2 = 缓慢 III) */
    public static final int ROAR_SLOW_AMPLIFIER = 2;
    /** 龙之咆哮的破防护甲变化量(−8 护甲 ⇒ 按阵营系数折算:怪物 −3.2 点防御 / 玩家 −2.4 点防御;单一真值在 {@link DragonRoarBreakEffect#ARMOR_DELTA}) */
    public static final double ROAR_ARMOR_DELTA = DragonRoarBreakEffect.ARMOR_DELTA;

    /** 静态批次表的惰性清理窗口(tick):超过该时长的批次只可能是残留(每批次只在一个 gameTime 内有效) */
    private static final long MAMUSHI_BATCH_EXPIRE_TICKS = 200L;

    /**
     * 「同一发牌事件」的服务端批次表:佩戴者 UUID → 本 tick 的发放批次。
     *
     * <p>只记"本 tick 已收到牌的受益人集合":同一 gameTime 内再次发放沿用同一批次(按受益人去重),
     * 进入下一 tick 立即开新批次(事件边界 = 同一游戏刻,规格 §2.1.2)。表项按
     * {@link #MAMUSHI_BATCH_EXPIRE_TICKS} 惰性清理;卸下立牌时显式清掉本人的项(规格 §2.5)。
     */
    private static final Map<UUID, Batch> GIVE_BATCH = new ConcurrentHashMap<>();

    /** 一次发牌事件内已收到牌的受益人(单次封顶判定见 {@link #AWAKEN_GRANT_CAP_PER_EVENT}) */
    private static final class Batch {
        private final long tick;
        private final Set<UUID> receivers = ConcurrentHashMap.newKeySet();

        private Batch(long tick) {
            this.tick = tick;
        }
    }

    public MamushiSignItem(Properties properties) {
        super(properties);
    }

    //  觉醒层数(附件真值)

    /** 玩家或类玩家实体是否佩戴蛟龙立牌(被动/真龙形态/撕咬加成的佩戴判定) */
    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.MAMUSHI_SIGN.get());
    }

    /** 当前觉醒层数(0 起,封顶 {@link #AWAKEN_MAX};缺省 0) */
    public static int getAwakening(Player player) {
        return getAwakening((LivingEntity) player);
    }

    public static int getAwakening(LivingEntity holder) {
        if (holder == null) return 0;
        return ModAttachments.getMamushiAwakening(holder);
    }

    public static void setAwakening(Player player, int value) {
        setAwakening((LivingEntity) player, value);
    }

    public static void setAwakening(LivingEntity holder, int value) {
        if (holder == null || holder.level().isClientSide()) return;
        ModAttachments.setMamushiAwakening(holder, value);
    }

    /** 真龙形态判据(锁存态):{@code 佩戴立牌 && 觉醒 >= }{@link #AWAKEN_MAX} */
    public static boolean isDragonForm(Player player) {
        return isDragonForm((LivingEntity) player);
    }

    public static boolean isDragonForm(LivingEntity holder) {
        return isEquipped(holder) && getAwakening(holder) >= AWAKEN_MAX;
    }

    public static void onCardGivenToOther(Player giver, Player receiver) {
        onCardGivenToOther((LivingEntity) giver, (LivingEntity) receiver);
    }

    public static void onCardGivenToOther(Player giver, LivingEntity receiver) {
        onCardGivenToOther((LivingEntity) giver, receiver);
    }

    public static void onCardGivenToOther(LivingEntity giver, LivingEntity receiver) {
        if (giver == null || receiver == null) return;
        if (giver.level().isClientSide() || receiver.level().isClientSide()) return;
        if (giver == receiver) return;
        if (!isEquipped(giver)) return;
        long now = giver.level().getGameTime();
        cleanupBatches(now);
        Batch batch = GIVE_BATCH.compute(giver.getUUID(),
                (id, previous) -> (previous == null || previous.tick != now) ? new Batch(now) : previous);
        if (!batch.receivers.add(receiver.getUUID())) return;
        if (batch.receivers.size() > AWAKEN_GRANT_CAP_PER_EVENT) return;
        addAwakening(giver, 1);
    }

    public static void addAwakening(Player player, int delta) {
        addAwakening((LivingEntity) player, delta);
    }

    public static void addAwakening(LivingEntity holder, int delta) {
        if (holder == null || delta <= 0) return;
        // 真龙形态是锁存态:形态成立即表示「觉醒」计数器**已失效** ⇒ 不再累计(值恒为 AWAKEN_MAX)。
        if (isDragonForm(holder)) return;
        setAwakening(holder, Math.min(getAwakening(holder) + delta, AWAKEN_MAX));
        // 走到这里此前必不在形态(上方已早退)⇒ 加层后达阈值即为「首次进入」
        if (isDragonForm(holder)) {
            if (holder instanceof Player player) {
                ChatNotices.send(player, "msg.astral_dice.mamushi_dragon_form");
            }
            transformToDragon(holder);
        }
    }

    // 惰性清理过旧批次(表只服务"同一游戏刻"的事件边界,旧批次不清理就会按玩家 UUID 无限积累)
    private static void cleanupBatches(long now) {
        if (GIVE_BATCH.isEmpty()) return;
        GIVE_BATCH.entrySet().removeIf(entry -> now - entry.getValue().tick > MAMUSHI_BATCH_EXPIRE_TICKS);
    }

    //  真龙形态:牌转换(§2.3,幂等)

    public static void transformToDragon(Player player) {
        transformToDragon((LivingEntity) player);
    }

    public static void transformToDragon(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        DragonCardUtil.convertBiteToRoar(holder);
        MamushiDragonEffect.refresh(holder);
    }

    //  专属战斗牌:计数 / 持有判据 / 发放(纯工具在 item/card/DragonCardUtil)

    /** 骰子卡牌栏中指定 typeId({@code bite} / {@code dragon_roar})的装配张数 */
    public static int countEquippedType(Player player, String typeId) {
        return DragonCardUtil.countEquippedType(player, typeId);
    }

    public static int countEquippedType(LivingEntity holder, String typeId) {
        return DragonCardUtil.countEquippedType(holder, typeId);
    }

    /** D1 判据:主物品栏 + 双手 + 骰子卡牌栏内是否持有本模组卡牌 */
    public static boolean hasAnyCard(Player player) {
        return DragonCardUtil.hasAnyCard(player);
    }

    public static boolean hasAnyCard(LivingEntity holder) {
        return DragonCardUtil.hasAnyCard(holder);
    }

    public static void giveExclusiveCard(Player giver, Player receiver, boolean roar, int count) {
        DragonCardUtil.giveExclusiveCard(giver, receiver, roar, count);
    }

    public static void giveExclusiveCard(LivingEntity giver, LivingEntity receiver, boolean roar, int count) {
        DragonCardUtil.giveExclusiveCard(giver, receiver, roar, count);
    }

    //  撕咬(§2.6:赐福触发计层 + 锁存加成)

    public static void onDiceBlessingTriggered(Player player) {
        onDiceBlessingTriggered((LivingEntity) player);
    }

    public static void onDiceBlessingTriggered(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        if (!isEquipped(holder)) return;
        int bites = countEquippedType(holder, DragonCardUtil.TYPE_BITE);
        if (bites <= 0) return;
        setBiteBonusActive(holder, true);
        addAwakening(holder, bites);
    }

    /** 骰神赐福结束时调用(挂点 = {@code DiceCombatEvents} 的赐福结束块):清除撕咬加成锁存 */
    public static void onDiceBlessingEnded(Player player) {
        onDiceBlessingEnded((LivingEntity) player);
    }

    public static void onDiceBlessingEnded(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        setBiteBonusActive(holder, false);
    }

    /** 撕咬加成是否处于锁存态(真值 = 附件 {@code mamushi_bite_bonus_active});由骰战攻击修饰器读取 */
    public static boolean getBiteBonusActive(Player player) {
        return getBiteBonusActive((LivingEntity) player);
    }

    public static boolean getBiteBonusActive(LivingEntity holder) {
        if (holder == null) return false;
        return ModAttachments.isMamushiBiteBonusActive(holder);
    }

    /** 写入撕咬加成锁存位 */
    public static void setBiteBonusActive(Player player, boolean value) {
        setBiteBonusActive((LivingEntity) player, value);
    }

    public static void setBiteBonusActive(LivingEntity holder, boolean value) {
        if (holder == null || holder.level().isClientSide()) return;
        ModAttachments.setMamushiBiteBonusActive(holder, value);
    }

    //  龙之咆哮(§2.7:命中施加 缓慢 III + 破防)

    /**
     * 对**被攻击的目标**施加减益(挂点 = {@code CombatEvents} 的伤害定稿处,条件 = 攻击方骰子卡牌栏
     * 装备了任意张龙之咆哮):缓慢 III {@link #ROAR_DEBUFF_TICKS} +
     * {@link ModEffects#DRAGON_ROAR_BREAK}(护甲 {@link #ROAR_ARMOR_DELTA} = 怪物减 3.2 / 玩家减 2.4 点防御)同时长。
     *
     * <p>六参构造 = 关粒子、留图标(仓库统一口径);D8:重复命中只**刷新时长**、不叠层(amplifier 恒 0,
     * 原版 {@code addEffect} 对同等级效果只续期)。两效果均经
     * {@link EffectTimerGuard#apply} 施加以纳入"严格 20 t/s"守卫(破防首加由
     * {@code MobEffectEvent.Added} 自动登记,apply 负责重复命中刷新时长时补记)。
     */
    public static void applyRoarDebuff(LivingEntity victim) {
        if (victim == null || victim.level().isClientSide()) return;
        PlayerEffectProtection.apply(victim, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                ROAR_DEBUFF_TICKS, ROAR_SLOW_AMPLIFIER, false, false, true));
        PlayerEffectProtection.apply(victim, new MobEffectInstance(ModEffects.DRAGON_ROAR_BREAK,
                ROAR_DEBUFF_TICKS, 0, false, false, true));
    }

    // === B1 注册式钩子分发入口（实例转发；静态方法保留兼容外部直调） ===

    @Override
    public void handleDiceBlessingTriggered(Player player) {
        onDiceBlessingTriggered(player);
    }

    @Override
    public void handleDiceBlessingTriggered(LivingEntity actor) {
        onDiceBlessingTriggered(actor);
    }

    @Override
    public void handleDiceBlessingEnded(Player player) {
        onDiceBlessingEnded(player);
    }

    @Override
    public void handleDiceBlessingEnded(LivingEntity actor) {
        onDiceBlessingEnded(actor);
    }

    /** 龙之咆哮：原直调前的「攻击方骰子卡牌栏装备了 dragon_roar」闸门原样保留在此。 */
    @Override
    public void handleDragonRoar(Player attacker, LivingEntity victim) {
        handleDragonRoar((LivingEntity) attacker, victim);
    }

    @Override
    public void handleDragonRoar(LivingEntity attacker, LivingEntity victim) {
        if (attacker == null || attacker.level().isClientSide()) return;
        if (countEquippedType(attacker, DragonCardUtil.TYPE_DRAGON_ROAR) <= 0) return;
        applyRoarDebuff(victim);
    }

    //  主动「连锁反应」(非选择器类:D5;锁定复用通用 beginActiveLock 机制)

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        activateChainReaction(player);
        return InteractionResultHolder.success(stack);
    }

    private static void activateChainReaction(LivingEntity wearer) {
        // D6:形态与目标集在发放开始前判定一次
        boolean dragon = isDragonForm(wearer);
        // ① 自身 1 张专属战斗牌(自己给自己不计觉醒,由漏斗侧的 giver != receiver 判定)
        giveExclusiveCard(wearer, wearer, dragon, 1);
        // ② 其他目标:每人 1 张随机牌;原先没有任何本模组卡牌者追加 1 张
        for (LivingEntity target : collectActiveTargets(wearer, dragon)) {
            boolean hadNoCards = !hasAnyCard(target);
            RandomCardHandler.giveCardTo(wearer, target, RandomCardHandler.CardCategory.ALL);
            if (hadNoCards) {
                RandomCardHandler.giveCardTo(wearer, target, RandomCardHandler.CardCategory.ALL);
            }
            ChatNotices.sendToOther(wearer, target, "msg.astral_dice.mamushi_cards_received",
                    wearer.getDisplayName(), hadNoCards ? 2 : 1);
            // 小心思：目标佩戴金鲤立牌时，本次主动发牌使其 +1 层金鳞
            if (SouriSignItem.isEquipped(target)) {
                int scales = SouriSignManager.getGoldScales(target);
                SouriSignManager.addGoldScale(target);
                if (wearer instanceof Player player && target instanceof Player targetPlayer
                        && SouriSignManager.getGoldScales(target) > scales && Adv.teammates(player, targetPlayer)) {
                    Attempt.current(player, "scales").targets.add(target.getUUID());
                }
            }
        }
    }

    /** 同维度在线队友与已注册友方随从按距离及 UUID 排序，真龙形态只解除距离限制。 */
    private static List<LivingEntity> collectActiveTargets(LivingEntity wearer, boolean dragon) {
        LinkedHashMap<UUID, LivingEntity> candidates = new LinkedHashMap<>();
        for (Player p : TeamTargets.collectTeamPlayers(wearer)) {
            if (p != null && p != wearer && p.isAlive() && p.level() == wearer.level()) {
                candidates.putIfAbsent(p.getUUID(), p);
            }
        }
        if (wearer.level() instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof LivingEntity living && !(living instanceof Player)
                        && living != wearer && living.isAlive()
                        && PlayerLikeTargets.isPlayerLike(living)
                        && TeamTargets.isFriendly(wearer, living)) {
                    candidates.putIfAbsent(living.getUUID(), living);
                }
            }
        }
        double range = SignSkillUpgrade.MAMUSHI_MORTAL_RANGE.value(wearer, (int) ACTIVE_RANGE);
        double rangeSqr = range * range;
        List<LivingEntity> sorted = candidates.values().stream()
                .filter(e -> dragon || e.distanceToSqr(wearer) <= rangeSqr)
                .sorted(Comparator.comparingDouble((LivingEntity e) -> e.distanceToSqr(wearer))
                        .thenComparing((LivingEntity e) -> e.getUUID().toString()))
                .toList();
        return sorted.size() > ACTIVE_MAX_TARGETS
                ? new ArrayList<>(sorted.subList(0, ACTIVE_MAX_TARGETS))
                : sorted;
    }

    //  立牌 tick(形态效果维护 + 锁存兜底 + 批次清理)

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        long now = holder.level().getGameTime();
        if (isDragonForm(holder)) {
            MamushiDragonEffect.refresh(holder);
            if (now % 20L == 0L) transformToDragon(holder);
        } else {
            MamushiDragonEffect.remove(holder);
        }
        if (!holder.hasEffect(ModEffects.DICE_BLESSING) && getBiteBonusActive(holder)) {
            setBiteBonusActive(holder, false);
        }
        cleanupBatches(now);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        setAwakening(player, 0);
        setBiteBonusActive(player, false);
        MamushiDragonEffect.remove(player);
        GIVE_BATCH.remove(player.getUUID());
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        if (!holder.isDeadOrDying()) {
            setAwakening(holder, 0);
        }
        setBiteBonusActive(holder, false);
        MamushiDragonEffect.remove(holder);
        GIVE_BATCH.remove(holder.getUUID());
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide() || !isEquipped(owner)) return false;
        activateChainReaction(owner);
        return SignEntitySkills.ok("mamushi", owner, 0);
    }
}
