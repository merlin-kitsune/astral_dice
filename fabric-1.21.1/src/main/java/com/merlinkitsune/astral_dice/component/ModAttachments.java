package com.merlinkitsune.astral_dice.component;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.CombatPowerSnapshot;
import com.merlinkitsune.astral_dice.shop.CardShopShelf;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 玩家附件注册中心(1.20.1 Forge 移植版):常量名与静态包装器签名与 1.21 分支保持一致,
 * 内部由 {@link AttachedDataKey}(AstralData Capability / ForgeData)承载,
 * synced 键经 {@link com.merlinkitsune.astral_dice.network.ModNetwork} 同步到客户端。
 */
public class ModAttachments {

    /** 需要客户端同步的键(登录/重生/切维度时发送完整快照)。 */
    private static final List<AttachedDataKey<?>> SYNCED_KEYS = new ArrayList<>();

    /** 已注册的附件键总数(仅用于启动日志/诊断)。 */
    private static int registeredCount = 0;

    private static <T> AttachedDataKey<T> register(AttachedDataKey<T> key) {
        registeredCount++;
        return key;
    }

    /**
     * <b>强制本类的静态初始化</b>(= 把全部附件键注册进 Fabric 的附件注册表)。
     *
     * <h2>⚠️ 必须在 mod 初始化期调用,而且要早于任何实体/玩家数据加载</h2>
     * <p><b>为什么必须有这个方法(2026-09-29 实测缺陷,症状=「帕秋莉手册每次登录都补发一本」)</b>:
     * Java 的静态初始化是<b>惰性</b>的 —— 本类的 {@code <clinit>} 只在**第一次真正使用**时才跑。
     * 而 mod 初始化路径上原本**没有任何代码触碰 {@code ModAttachments}**,于是它的静态初始化被推迟到
     * 「第一次有代码读写附件」的那一刻 —— 也就是<b>玩家登录处理器里</b>,而那时玩家的 NBT
     * <b>已经反序列化完了</b>。
     *
     * <p>Fabric 的附件反序列化按 id 查注册表:查不到就打一条
     * {@code Unknown attachment type astral_dice:xxx found when deserializing, skipping}
     * 并<b>静默丢弃该键</b> ⇒ 该次登录里所有本模组的持久化值**全部回默认值**。
     * 实测(整合包玩家):一次登录里被丢弃 **33 个键**,含 {@code guide_book_given}
     * ⇒ 发放守卫永远读到 {@code false} ⇒ **每次登录都补发一本手册**(NBT 里标记一直是 1,
     * 但读不出来);其余被丢弃的是治愈点数、立牌锁定/冷却、白泽赐福、教主降神、怪力侦探层数等
     * <b>玩家可感知的战斗状态</b>。见 KNOWN-ISSUES <b>KI-F17</b>。
     *
     * <p>修复方式就是在 {@code AstralDiceMod#onInitialize()} 里调用本方法(空实现,只为触发 {@code <clinit>})。
     * <b>不要再删除这个调用</b>:删掉它不会编译报错、也不会在测试世界暴露(测试世界玩家数据少),
     * 只会让线上玩家每次重开游戏丢掉一次战斗状态。
     */
    public static void ensureRegistered() {
        AstralDiceMod.LOGGER.info("AP_FAB_ATTACHMENTS: 附件键已注册 {} 个(必须先于任何玩家数据反序列化)",
                registeredCount);
    }

    private static final AttachedDataKey<CombatPowerSnapshot> COMBAT_POWER_SNAPSHOT =
            register(AttachedDataKey.builder("combat_power_snapshot", CombatPowerSnapshot.CODEC,
                    () -> CombatPowerSnapshot.UNAVAILABLE).inMemory().sync().build());

    public static CombatPowerSnapshot getCombatPowerSnapshot(Player player) {
        return COMBAT_POWER_SNAPSHOT.get(player);
    }

    public static void setCombatPowerSnapshot(ServerPlayer player, CombatPowerSnapshot snapshot) {
        COMBAT_POWER_SNAPSHOT.set(player, snapshot);
    }

    public static final AttachedDataKey<Integer> PLAYER_STARLIGHT =
            register(AttachedDataKey.builder("player_starlight", Codec.INT, () -> 0).sync().build());

    // 八面骰筹码:骰神赐福触发时累计的骰点总和(每满 8 点 +1 星光,达到 32 星光后归 0)
    public static final AttachedDataKey<Integer> EIGHT_SIDED_ROLL_ACCUM =
            register(AttachedDataKey.builder("eight_sided_roll_accum", Codec.INT, () -> 0).build());

    // 伤害效果牌:当前生效的远程/魔法攻击追加伤害数值(由伤害效果牌使用后设置)
    public static final AttachedDataKey<Integer> DAMAGE_EFFECT_BONUS =
            register(AttachedDataKey.builder("damage_effect_bonus", Codec.INT, () -> 0).sync().build());

    // 效果牌:当前周期内已连续出牌数
    public static final AttachedDataKey<Integer> EFFECT_CARD_PLAY_COUNT =
            register(AttachedDataKey.builder("effect_card_play_count", Codec.INT, () -> 0).sync().build());

    // 出牌轮一次性追加的出牌数(0/1):由立牌主动技能(忍者「忍术连击」)授予,**仅当前出牌轮有效**——
    // 不是可累积、可跨轮保留的"出牌银行";周期结束时由 EffectCardPeriod 统一清除,
    // 立牌装卸不影响(授予即已消耗)。授予入口见 EffectCardPeriod#grantBonusPlay。
    public static final AttachedDataKey<Integer> EFFECT_CARD_BONUS_PLAYS =
            register(AttachedDataKey.builder("effect_card_bonus_plays", Codec.INT, () -> 0).sync().build());

    public static int getEffectCardBonusPlays(net.minecraft.world.entity.player.Player player) {
        return EFFECT_CARD_BONUS_PLAYS.get(player);
    }

    public static void setEffectCardBonusPlays(net.minecraft.world.entity.player.Player player, int value) {
        EFFECT_CARD_BONUS_PLAYS.set(player, Math.max(0, value));
    }

    // 活体书页(effect_card_living_page):本周期活体书页累计的出牌数加成(0,1,2,…)。
    // 每次使用活体书页 +1(可累计;不是"效果存在即 +1"的开关式),周期归零时由 EffectCardPeriod 清除。
    // 注意:与"调查员已用页数"(rin_pages,永久累计;作为加成生效时静默上限 120)无关,不可复用后者做本周期计数。
    public static final AttachedDataKey<Integer> LIVING_PAGE_CYCLE_BONUS =
            register(AttachedDataKey.builder("living_page_cycle_bonus", Codec.INT, () -> 0).sync().build());

    public static int getLivingPageCycleBonus(net.minecraft.world.entity.player.Player player) {
        return LIVING_PAGE_CYCLE_BONUS.get(player);
    }

    // 计数器只增不减(归零由周期清理负责),此处仅钳制非负
    public static void setLivingPageCycleBonus(net.minecraft.world.entity.player.Player player, int value) {
        LIVING_PAGE_CYCLE_BONUS.set(player, Math.max(0, value));
    }

    // 效果牌公共冷却结束时刻(-1 表示待定冷却=伤害效果牌效果等待中;0 表示无)
    public static final AttachedDataKey<Long> EFFECT_CARD_COOLDOWN_END =
            register(AttachedDataKey.builder("effect_card_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    // 史莱姆立牌:上次受击获得治愈的游戏时刻(限制受击 +1 的频率,防止围攻时点数暴涨)
    public static final AttachedDataKey<Long> LULU_LAST_HURT_TICK =
            register(AttachedDataKey.builder("lulu_last_hurt_tick", Codec.LONG, () -> 0L).build());

    public static long getLuluLastHurtTick(net.minecraft.world.entity.player.Player player) {
        return LULU_LAST_HURT_TICK.get(player);
    }

    public static void setLuluLastHurtTick(net.minecraft.world.entity.player.Player player, long value) {
        LULU_LAST_HURT_TICK.set(player, value);
    }

    // 抽奖盒(event_drawer):上次购买后的冷却结束时刻(level.getGameTime() + 6000,即 5:00;
    // now < until 表示冷却中,0 = 无冷却)。写入与判定都在服务端;.sync() 只为与 1.21.1 的
    // .sync(ByteBufCodecs.VAR_LONG) 等价(本仓对 EFFECT_CARD_COOLDOWN_END 亦两线同口径地同步)。
    public static final AttachedDataKey<Long> EVENT_DRAWER_COOLDOWN_UNTIL =
            register(AttachedDataKey.builder("event_drawer_cooldown_until", Codec.LONG, () -> 0L).sync().copyOnDeath().build());

    public static long getEventDrawerCooldownUntil(net.minecraft.world.entity.player.Player player) {
        return EVENT_DRAWER_COOLDOWN_UNTIL.get(player);
    }

    public static void setEventDrawerCooldownUntil(net.minecraft.world.entity.player.Player player, long value) {
        EVENT_DRAWER_COOLDOWN_UNTIL.set(player, value);
    }

    // 抽奖盒(event_drawer):上次**投入空白筹码**的时刻(level.getGameTime();0 = 从未投入)。
    // 用途 = 投入间隔(2400t = 2:00,与筹码商店 ChipShopBlock#BLANK_INSERT_COOLDOWN_TICKS 同口径),
    // 0 兼作「从未投入」哨兵 ⇒ 首次投入不参与冷却判定。判定只在服务端 ⇒ **不 .sync()**、
    // 也不进 SYNCED_KEYS 登录快照(客户端不需要读它)。
    public static final AttachedDataKey<Long> EVENT_DRAWER_BLANK_INSERT_AT =
            register(AttachedDataKey.builder("event_drawer_blank_insert_at", Codec.LONG, () -> 0L).copyOnDeath().build());

    public static long getEventDrawerBlankInsertAt(net.minecraft.world.entity.player.Player player) {
        return EVENT_DRAWER_BLANK_INSERT_AT.get(player);
    }

    public static void setEventDrawerBlankInsertAt(net.minecraft.world.entity.player.Player player, long value) {
        EVENT_DRAWER_BLANK_INSERT_AT.set(player, value);
    }

    // 治愈点数(玩家级共享资源的单一数值池):由医疗箱(赐福触发时加点)/史莱姆立牌被动/主动/
    // 缓冲盾牌等获取,由 HealingManager 统一管理。治愈体系已无独立计时器:
    // 触发骰神赐福时按当前治愈点×2 回血,赐福结束时治愈点减半(向下取整)。
    public static final AttachedDataKey<Integer> HEALING_POINTS =
            register(AttachedDataKey.builder("healing_points", Codec.INT, () -> 0).sync().build());

    public static int getHealingPoints(net.minecraft.world.entity.player.Player player) {
        return HEALING_POINTS.get(player);
    }

    public static void setHealingPoints(net.minecraft.world.entity.player.Player player, int value) {
        HEALING_POINTS.set(player, Math.max(0, value));
    }

    // 治愈:独立 30 秒计时器结束 tick(服务端使用;0 表示无计时器)
    public static final AttachedDataKey<Long> HEALING_TIMER_END =
            register(AttachedDataKey.builder("healing_timer_end", Codec.LONG, () -> 0L).build());

    public static long getHealingTimerEnd(net.minecraft.world.entity.player.Player player) {
        return HEALING_TIMER_END.get(player);
    }

    public static void setHealingTimerEnd(net.minecraft.world.entity.player.Player player, long value) {
        HEALING_TIMER_END.set(player, Math.max(0, value));
    }


    // 魔法秘典筹码:效果牌使用计数(每使用 3 张复制最后一张)
    public static final AttachedDataKey<Integer> MAGIC_TOME_USE_COUNT =
            register(AttachedDataKey.builder("magic_tome_use_count", Codec.INT, () -> 0).sync().build());

    // 魔法秘典筹码:最后一张使用的效果牌类型(king_power/berserk/unwavering)
    public static final AttachedDataKey<String> MAGIC_TOME_LAST_CARD =
            register(AttachedDataKey.builder("magic_tome_last_card", Codec.STRING, () -> "").build());

    // 忍者立牌(komachi):效果牌使用计数(独立于魔法秘典与周期计数,每使用 3 张复制最后一张)
    public static final AttachedDataKey<Integer> KOMACHI_USE_COUNT =
            register(AttachedDataKey.builder("komachi_use_count", Codec.INT, () -> 0).sync().build());

    // 忍者立牌(komachi):最后一张使用的效果牌类型
    public static final AttachedDataKey<String> KOMACHI_LAST_CARD =
            register(AttachedDataKey.builder("komachi_last_card", Codec.STRING, () -> "").build());

    // 忍者立牌(komachi):效果牌伤害增益(每使用 3 张效果牌 +1,累计无上限;作为加成生效时静默上限 120,卸下立牌重置;死亡重生保留)
    // 「死亡重生保留」由 AstralData.onPlayerClone 的死亡分支复制本键实现(对应 1.21.1 的 .copyOnDeath())
    public static final AttachedDataKey<Integer> KOMACHI_DAMAGE_BONUS =
            register(AttachedDataKey.builder("komachi_damage_bonus", Codec.INT, () -> 0).sync().copyOnDeath().build());

    // 小猪存钱罐筹码:效果牌使用计数(每使用 2 张获得 3 星币;卸下筹码重置)
    public static final AttachedDataKey<Integer> PIGGY_BANK_USE_COUNT =
            register(AttachedDataKey.builder("piggy_bank_use_count", Codec.INT, () -> 0).build());

    public static int getPiggyBankUseCount(net.minecraft.world.entity.player.Player player) {
        return PIGGY_BANK_USE_COUNT.get(player);
    }

    public static void setPiggyBankUseCount(net.minecraft.world.entity.player.Player player, int value) {
        PIGGY_BANK_USE_COUNT.set(player, Math.max(0, value));
    }

    // 手电筒-强光筹码:已发放过星光的敌对目标 UUID(逗号分隔;同一目标仅 +1 层星光)
    public static final AttachedDataKey<String> FLASHLIGHT_GRANTED_TARGETS =
            register(AttachedDataKey.builder("flashlight_granted_targets", Codec.STRING, () -> "").build());

    public static String getFlashlightGrantedTargets(net.minecraft.world.entity.player.Player player) {
        return FLASHLIGHT_GRANTED_TARGETS.get(player);
    }

    public static void setFlashlightGrantedTargets(net.minecraft.world.entity.player.Player player, String value) {
        FLASHLIGHT_GRANTED_TARGETS.set(player, value == null ? "" : value);
    }

    public static int getMagicTomeUseCount(net.minecraft.world.entity.player.Player player) {
        return MAGIC_TOME_USE_COUNT.get(player);
    }

    public static void setMagicTomeUseCount(net.minecraft.world.entity.player.Player player, int value) {
        MAGIC_TOME_USE_COUNT.set(player, Math.max(0, value));
    }

    public static String getMagicTomeLastCard(net.minecraft.world.entity.player.Player player) {
        return MAGIC_TOME_LAST_CARD.get(player);
    }

    public static void setMagicTomeLastCard(net.minecraft.world.entity.player.Player player, String value) {
        MAGIC_TOME_LAST_CARD.set(player, value);
    }

    public static int getKomachiUseCount(net.minecraft.world.entity.player.Player player) {
        return KOMACHI_USE_COUNT.get(player);
    }
    public static void setKomachiUseCount(net.minecraft.world.entity.player.Player player, int value) {
        KOMACHI_USE_COUNT.set(player, Math.max(0, value));
    }

    public static String getKomachiLastCard(net.minecraft.world.entity.player.Player player) {
        return KOMACHI_LAST_CARD.get(player);
    }

    public static void setKomachiLastCard(net.minecraft.world.entity.player.Player player, String value) {
        KOMACHI_LAST_CARD.set(player, value);
    }

    public static int getKomachiDamageBonus(net.minecraft.world.entity.player.Player player) {
        return KOMACHI_DAMAGE_BONUS.get(player);
    }

    public static void setKomachiDamageBonus(net.minecraft.world.entity.player.Player player, int value) {
        KOMACHI_DAMAGE_BONUS.set(player, Math.max(0, value));
    }

    // 命运的指引激活截止时刻(gameTime 毫秒? 否:tick)。使用后写入 now+6000;功能检查用 now < until
    public static final AttachedDataKey<Long> FATE_ACTIVE_UNTIL =
            register(AttachedDataKey.builder("fate_active_until", Codec.LONG, () -> 0L).build());

    public static long getFateActiveUntil(net.minecraft.world.entity.player.Player player) {
        return FATE_ACTIVE_UNTIL.get(player);
    }

    public static void setFateActiveUntil(net.minecraft.world.entity.player.Player player, long value) {
        FATE_ACTIVE_UNTIL.set(player, value);
    }

    // 骰战七咒倍率捕获:神秘遗物 模组在 LivingIncomingDamageEvent 应用第一诅咒倍率(含其配置 painMultiplier
    // 与修正物品,如大地誓约)后,由本模组 LOWEST 处理器捕获实际倍率供骰战最终伤害使用;
    // 仅内存态(不序列化),骰战结算使用后清零;非骰战攻击不使用。
    public static final AttachedDataKey<Float> DICE_CURSE_RATIO =
            register(AttachedDataKey.builder("dice_curse_ratio", Codec.FLOAT, () -> 1.0f).inMemory().build());

    public static float getDiceCurseRatio(net.minecraft.world.entity.player.Player player) {
        return DICE_CURSE_RATIO.get(player);
    }

    public static void setDiceCurseRatio(net.minecraft.world.entity.player.Player player, float value) {
        DICE_CURSE_RATIO.set(player, value);
    }

    // 七咒原始伤害捕获(仅 1.20.1 线的旧链路)在 fabric 线**不存在**:
    // 本线没有神秘遗物+(该模组无 fabric 构建),原来的 `curse_original_amount` 附件写入后
    // 全仓无人读取 ⇒ 2026-11-08 连同写入点一起删除,不再保留死键。

    // 调查员立牌(rin):已使用的活体书页数量(活体书页伤害永久+1 的来源,移除立牌后重置;死亡重生保留)
    // 「死亡重生保留」由 AstralData.onPlayerClone 的死亡分支复制本键实现(对应 1.21.1 的 .copyOnDeath())
    public static final AttachedDataKey<Integer> RIN_PAGES =
            register(AttachedDataKey.builder("rin_pages", Codec.INT, () -> 0).sync().copyOnDeath().build());

    // 调查员立牌(rin):最近一次获得活体书页的事件签名(触发者 UUID + "|" + 事件 ID)。
    // 用于同一事件在极短窗口(2 tick)内被重复分发时去重(如多立牌槽重复调用 onKill),
    // 保证"同一玩家发出的同一 ID 事件"只给一次牌。
    public static final AttachedDataKey<String> RIN_GIFT_SIGNATURE =
            register(AttachedDataKey.builder("rin_gift_signature", Codec.STRING, () -> "").build());

    public static String getRinGiftSignature(net.minecraft.world.entity.player.Player player) {
        return RIN_GIFT_SIGNATURE.get(player);
    }

    public static void setRinGiftSignature(net.minecraft.world.entity.player.Player player, String value) {
        RIN_GIFT_SIGNATURE.set(player, value);
    }

    // 调查员立牌(rin):记录 RIN_GIFT_SIGNATURE 对应的游戏时刻(去重窗口判定用)
    public static final AttachedDataKey<Long> RIN_GIFT_TICK =
            register(AttachedDataKey.builder("rin_gift_tick", Codec.LONG, () -> 0L).build());

    public static long getRinGiftTick(net.minecraft.world.entity.player.Player player) {
        return RIN_GIFT_TICK.get(player);
    }

    public static void setRinGiftTick(net.minecraft.world.entity.player.Player player, long value) {
        RIN_GIFT_TICK.set(player, value);
    }

    // 虚弱印记来源:施加该印记的玩家 UUID(仅该玩家获得击杀后奖励,印记结束/目标死亡后清除)
    public static final AttachedDataKey<Optional<UUID>> WEAK_MARK_SOURCE =
            register(AttachedDataKey.builder("weak_mark_source",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getWeakMarkSource(net.minecraft.world.entity.LivingEntity entity) {
        return WEAK_MARK_SOURCE.get(entity);
    }

    public static void setWeakMarkSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        WEAK_MARK_SOURCE.set(entity, value);
    }

    // 隐匿调查来源:施加"隐匿调查"的玩家 UUID(击杀该目标触发调查阶段事件时,奖励归属施加者)
    public static final AttachedDataKey<Optional<UUID>> UNDERCOVER_SOURCE =
            register(AttachedDataKey.builder("undercover_source",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    // 调查阶段进度:1=调查阶段I 2=II 3=III 4=真相揭露(进度归属施加"隐匿调查"的玩家)
    public static final AttachedDataKey<Integer> INVESTIGATION_STAGE =
            register(AttachedDataKey.builder("investigation_stage", Codec.INT, () -> 1).build());

    // 破绽(枪匠立牌 Moses)期间,目标是否已被攻击方获得过弱点识破(每段破绽一次)
    public static final AttachedDataKey<Boolean> MOSES_BROKEN_ATTACK_REWARDED =
            register(AttachedDataKey.builder("moses_broken_attack_rewarded", Codec.BOOL, () -> false).build());

    // 枪匠立牌 Moses:目标是否已因闪避/反击获得过弱点识破(每个目标一次,不依赖破绽)
    public static final AttachedDataKey<Boolean> MOSES_DODGE_COUNTER_REWARDED =
            register(AttachedDataKey.builder("moses_dodge_counter_rewarded", Codec.BOOL, () -> false).build());

    public static boolean isMosesBrokenAttackRewarded(net.minecraft.world.entity.LivingEntity entity) {
        return MOSES_BROKEN_ATTACK_REWARDED.get(entity);
    }

    public static void setMosesBrokenAttackRewarded(net.minecraft.world.entity.LivingEntity entity, boolean value) {
        MOSES_BROKEN_ATTACK_REWARDED.set(entity, value);
    }

    public static boolean isMosesDodgeCounterRewarded(net.minecraft.world.entity.LivingEntity entity) {
        return MOSES_DODGE_COUNTER_REWARDED.get(entity);
    }

    public static void setMosesDodgeCounterRewarded(net.minecraft.world.entity.LivingEntity entity, boolean value) {
        MOSES_DODGE_COUNTER_REWARDED.set(entity, value);
    }

    // 手电筒-爆闪筹码:**该玩家**已发放过星光的**目标 UUID 集**(逗号分隔;**玩家级**附件)。
    // 判重粒度 = **玩家 × 目标**:同一目标对不同佩戴者各可发放一次。
    // 读写方 = FlashlightBurstChipItem#onAttack,记录上限见该类 MAX_TRACKED_TARGETS(满则不再发放)。
    public static final AttachedDataKey<String> FLASHLIGHT_BURST_TARGETS =
            register(AttachedDataKey.builder("flashlight_burst_targets", Codec.STRING, () -> "").build());

    public static String getFlashlightBurstTargets(net.minecraft.world.entity.player.Player player) {
        return FLASHLIGHT_BURST_TARGETS.get(player);
    }

    public static void setFlashlightBurstTargets(net.minecraft.world.entity.player.Player player, String value) {
        FLASHLIGHT_BURST_TARGETS.set(player, value == null ? "" : value);
    }

    // 财运签筹码:当前骰神赐福周期是否已发放过(玩家级,每个赐福周期一次)。
    // 由 DiceCombatEvents 在**骰神赐福新周期开始处**复位,由 FortuneStickChipItem#onHostileKill 置位。
    public static final AttachedDataKey<Boolean> FORTUNE_STICK_BLESSING_CLAIMED =
            register(AttachedDataKey.builder("fortune_stick_blessing_claimed", Codec.BOOL, () -> false).build());

    public static boolean isFortuneStickBlessingClaimed(net.minecraft.world.entity.player.Player player) {
        return FORTUNE_STICK_BLESSING_CLAIMED.get(player);
    }

    public static void setFortuneStickBlessingClaimed(net.minecraft.world.entity.player.Player player, boolean value) {
        FORTUNE_STICK_BLESSING_CLAIMED.set(player, value);
    }

    // 深渊试剂筹码:「装备时 +2 治愈点」的装备会话闸门(玩家级,持久化)。
    // ⚠️ 为什么必须持久化:Curios 只持久化 stacks、**不持久化 previousStacks** ⇒ 登录 / 重生 / 切维度后
    //    首 tick 的 prevStack 恒为空栈而槽里有物品,Curios 把这判成一次装备变化并**重放 onEquip**
    //    (与医疗箱 GRANT_BIT / StarLightManager GRANT_BIT 同一根因)⇒ "空槽守卫"挡不住,会重复加分。
    // 申领 = 真的新装上;释放 = 卸下 / 死亡。
    public static final AttachedDataKey<Boolean> ABYSS_REAGENT_GRANTED =
            register(AttachedDataKey.builder("abyss_reagent_granted", Codec.BOOL, () -> false).build());

    public static boolean hasAbyssReagentGrant(net.minecraft.world.entity.player.Player player) {
        return ABYSS_REAGENT_GRANTED.get(player);
    }

    /** 申领装备闸门:未申领过则置位并返回 true,已申领过(重复 onEquip / Curios 重放)返回 false。 */
    public static boolean claimAbyssReagentGrant(net.minecraft.world.entity.player.Player player) {
        if (hasAbyssReagentGrant(player)) return false;
        ABYSS_REAGENT_GRANTED.set(player, true);
        return true;
    }

    /** 释放装备闸门(卸下 / 死亡时调用,与 {@link #claimAbyssReagentGrant} 配对)。 */
    public static void releaseAbyssReagentGrant(net.minecraft.world.entity.player.Player player) {
        if (hasAbyssReagentGrant(player)) {
            ABYSS_REAGENT_GRANTED.set(player, false);
        }
    }

    public static Optional<UUID> getUndercoverSource(net.minecraft.world.entity.LivingEntity entity) {
        return UNDERCOVER_SOURCE.get(entity);
    }

    public static void setUndercoverSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        UNDERCOVER_SOURCE.set(entity, value);
    }

    public static int getInvestigationStage(net.minecraft.world.entity.player.Player player) {
        return INVESTIGATION_STAGE.get(player);
    }

    public static void setInvestigationStage(net.minecraft.world.entity.player.Player player, int value) {
        INVESTIGATION_STAGE.set(player, Math.max(1, value));
    }

    public static int getStarlight(net.minecraft.world.entity.LivingEntity living) {
        return PLAYER_STARLIGHT.get(living);
    }

    public static void setStarlight(net.minecraft.world.entity.LivingEntity living, int value) {
        PLAYER_STARLIGHT.set(living, value);
    }

    public static int getEightSidedAccum(net.minecraft.world.entity.player.Player player) {
        return EIGHT_SIDED_ROLL_ACCUM.get(player);
    }

    public static void setEightSidedAccum(net.minecraft.world.entity.player.Player player, int value) {
        EIGHT_SIDED_ROLL_ACCUM.set(player, value);
    }

    public static int getDamageEffectBonus(net.minecraft.world.entity.player.Player player) {
        return DAMAGE_EFFECT_BONUS.get(player);
    }

    public static void setDamageEffectBonus(net.minecraft.world.entity.player.Player player, int value) {
        DAMAGE_EFFECT_BONUS.set(player, value);
    }

    // 立牌主动技能冷却结束时刻(玩家级,不受立牌装卸影响;0 表示无冷却)
    public static final AttachedDataKey<Long> SIGN_ACTIVE_COOLDOWN_END =
            register(AttachedDataKey.builder("sign_active_cooldown_end", Codec.LONG, () -> 0L).sync().copyOnDeath().build());

    public static long getSignActiveCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_COOLDOWN_END.get(player);
    }

    public static void setSignActiveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_ACTIVE_COOLDOWN_END.set(player, value);
    }

    // 立牌主动技能"本次冷却实际使用的最大冷却 tick"(路线 A:所有减免方一律读它作基准,不再各自重算;
    // 0 表示缺失/无冷却,减免方回退旧行为;仅服务端使用,故不 .sync()、不加入 SYNCED_KEYS)。
    // 写入时机(第二批「立牌主动技能三态化」):① 直接起冷却时与 SIGN_ACTIVE_COOLDOWN_END 成对写入;
    // ② 进入"锁定(生效中)"态时先写入基准(锁定期间减免方照旧读它并累加进 SIGN_ACTIVE_REDUCTION_POOL),
    //    冷却起点火时再改写为扣池后的实际冷却 effective = max(0, 基准 − 池)。
    public static final AttachedDataKey<Long> SIGN_ACTIVE_MAX_COOLDOWN =
            register(AttachedDataKey.builder("sign_active_max_cooldown", Codec.LONG, () -> 0L).copyOnDeath().build());

    public static long getSignActiveMaxCooldown(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_MAX_COOLDOWN.get(player);
    }

    public static void setSignActiveMaxCooldown(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_ACTIVE_MAX_COOLDOWN.set(player, value);
    }

    // ===== 立牌主动技能"三态化"(可用 / 锁定-生效中 / 冷却)的玩家级状态 =====
    // 2026-09-25 用户裁决(第二批):主动技能施加的"带时长效果/自身计时器"跑完之前处于**锁定(生效中)**态,
    // 期间按键无效;锁定结束**必起冷却**(无空档)。全部键仅服务端使用(判定只在服务端 performSkill /
    // 各减免方 / 玩家级 tick),故一律不 .sync()、不加入 SYNCED_KEYS(客户端 tooltip 不显示"生效中")。

    // 锁定态标记:正在生效中的主动所属立牌的**物品注册 id**("" = 未锁定)。判定见 BaseSignItem#isSignActiveLocked
    public static final AttachedDataKey<String> SIGN_ACTIVE_LOCK_SIGN =
            register(AttachedDataKey.builder("sign_active_lock_sign", Codec.STRING, () -> "").copyOnDeath().build());

    // 锁定态的硬上界:触发时刻算定的"本技能施加的全部计时器到期刻取 max"
    // (0 = 无自身计时器,仅忍者使用——其锁定跟随出牌周期,由周期完全重置结束)
    public static final AttachedDataKey<Long> SIGN_ACTIVE_LOCK_END =
            register(AttachedDataKey.builder("sign_active_lock_end", Codec.LONG, () -> 0L).copyOnDeath().build());

    // 锁定期间累计的冷却减免池(tick):锁定结束起冷却时一次性抵扣并归零
    public static final AttachedDataKey<Long> SIGN_ACTIVE_REDUCTION_POOL =
            register(AttachedDataKey.builder("sign_active_reduction_pool", Codec.LONG, () -> 0L).copyOnDeath().build());

    // 忍者立牌专用:宽限到期刻(触发主动时刻 + 1:00;0 = 宽限已失效/不适用)
    public static final AttachedDataKey<Long> SIGN_ACTIVE_LOCK_GRACE_END =
            register(AttachedDataKey.builder("sign_active_lock_grace_end", Codec.LONG, () -> 0L).copyOnDeath().build());

    // 忍者立牌专用:本次锁定/宽限期内是否已出过任何效果牌(true = 宽限保险失效,遵循出牌周期)
    public static final AttachedDataKey<Boolean> SIGN_ACTIVE_LOCK_PLAYED =
            register(AttachedDataKey.builder("sign_active_lock_played", Codec.BOOL, () -> false).copyOnDeath().build());

    public static String getSignActiveLockSign(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_LOCK_SIGN.get(player);
    }

    public static void setSignActiveLockSign(net.minecraft.world.entity.player.Player player, String value) {
        SIGN_ACTIVE_LOCK_SIGN.set(player, value == null ? "" : value);
    }

    public static long getSignActiveLockEnd(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_LOCK_END.get(player);
    }

    public static void setSignActiveLockEnd(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_ACTIVE_LOCK_END.set(player, value);
    }

    public static long getSignActiveReductionPool(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_REDUCTION_POOL.get(player);
    }

    public static void setSignActiveReductionPool(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_ACTIVE_REDUCTION_POOL.set(player, Math.max(0L, value));
    }

    public static void addSignActiveReductionPool(net.minecraft.world.entity.player.Player player, long delta) {
        setSignActiveReductionPool(player, SIGN_ACTIVE_REDUCTION_POOL.get(player) + delta);
    }

    public static long getSignActiveLockGraceEnd(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_LOCK_GRACE_END.get(player);
    }

    public static void setSignActiveLockGraceEnd(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_ACTIVE_LOCK_GRACE_END.set(player, value);
    }

    public static boolean getSignActiveLockPlayed(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_LOCK_PLAYED.get(player);
    }

    public static void setSignActiveLockPlayed(net.minecraft.world.entity.player.Player player, boolean value) {
        SIGN_ACTIVE_LOCK_PLAYED.set(player, value);
    }

    // 锁定态的"离线补偿基准":本方法最后一次见到该玩家的 gameTime(0 = 无锁定/宽限计时,不参与补偿)。
    // 为什么需要它:两个时钟在多人服务器上不同步 —— 门控效果的剩余时长只在 LivingEntity#tickEffects
    // 里递减(玩家离线期间**冻结**),而 SIGN_ACTIVE_LOCK_END / SIGN_ACTIVE_LOCK_GRACE_END 是**绝对
    // gameTime**(服务器只要在跑就照常推进)⇒ 「离线时长 > 上界剩余」后重登会看到"上界已过而效果仍在",
    // BaseSignItem#isSignActiveLocked 一过界即判未锁定 ⇒ 锁定被墙钟单方面提前结束。
    // BaseSignItem#tickSignActiveLock 用本键算出两次结算之间错过的间隔 gap,把锁定自己的两个截止刻
    // **整体后移** gap,使两个时钟对称(等效"离线期间锁定不走"),**不读任何效果实例**。
    // 仅服务端使用(与上面 5 个锁定键同性质),故一律不 .sync()、不加入 SYNCED_KEYS;
    // 未 .inMemory() ⇒ 落 AstralData 的 persistent compound,随玩家 NBT(players/<uuid>.dat)保存。
    public static final AttachedDataKey<Long> SIGN_ACTIVE_LOCK_LAST_SEEN =
            register(AttachedDataKey.builder("sign_active_lock_last_seen", Codec.LONG, () -> 0L).copyOnDeath().build());

    public static long getSignActiveLockLastSeen(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_LOCK_LAST_SEEN.get(player);
    }

    public static void setSignActiveLockLastSeen(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_ACTIVE_LOCK_LAST_SEEN.set(player, value);
    }

    // 末影骰子:不死图腾效果冷却结束时刻(玩家级,0 表示未进入冷却)
    public static final AttachedDataKey<Long> ENDER_DIE_TOTEM_COOLDOWN_END =
            register(AttachedDataKey.builder("ender_die_totem_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    public static long getEnderDieTotemCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return ENDER_DIE_TOTEM_COOLDOWN_END.get(player);
    }

    public static void setEnderDieTotemCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        ENDER_DIE_TOTEM_COOLDOWN_END.set(player, value);
    }

    // 跃迁引擎:传送门/Waystone 传送获得充能的共享冷却结束时刻(玩家级,0 表示无冷却;仅服务端使用)
    public static final AttachedDataKey<Long> WARP_ENGINE_PORTAL_COOLDOWN_END =
            register(AttachedDataKey.builder("warp_engine_portal_cooldown_end", Codec.LONG, () -> 0L).build());

    public static long getWarpEnginePortalCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return WARP_ENGINE_PORTAL_COOLDOWN_END.get(player);
    }

    public static void setWarpEnginePortalCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        WARP_ENGINE_PORTAL_COOLDOWN_END.set(player, value);
    }

    // @Deprecated 已废弃:立牌主动技能"等待目标释放"机制已被目标选择器(TargetSelectionManager 会话)替代,
    // 占星师/秘密侦探不再读写本附件。定义保留(已持久化)以避免旧存档附件数据异常,禁止新代码使用。
    // 立牌主动技能"等待目标释放"状态类型:1=占星师(虚弱印记) 2=秘密侦探(隐匿调查);0=无等待
    public static final AttachedDataKey<Integer> SIGN_READY_TYPE =
            register(AttachedDataKey.builder("sign_ready_type", Codec.INT, () -> 0).sync().build());

    // @Deprecated 已废弃:见 SIGN_READY_TYPE
    // 立牌主动技能等待到期时刻(0 表示无等待)
    public static final AttachedDataKey<Long> SIGN_READY_EXPIRE =
            register(AttachedDataKey.builder("sign_ready_expire", Codec.LONG, () -> 0L).sync().build());

    /** @deprecated 已废弃,由目标选择器会话替代;禁止新代码使用 */
    @Deprecated
    public static int getSignReadyType(net.minecraft.world.entity.player.Player player) {
        return SIGN_READY_TYPE.get(player);
    }

    /** @deprecated 已废弃,由目标选择器会话替代;禁止新代码使用 */
    @Deprecated
    public static void setSignReadyType(net.minecraft.world.entity.player.Player player, int value) {
        SIGN_READY_TYPE.set(player, value);
    }

    /** @deprecated 已废弃,由目标选择器会话替代;禁止新代码使用 */
    @Deprecated
    public static long getSignReadyExpire(net.minecraft.world.entity.player.Player player) {
        return SIGN_READY_EXPIRE.get(player);
    }

    /** @deprecated 已废弃,由目标选择器会话替代;禁止新代码使用 */
    @Deprecated
    public static void setSignReadyExpire(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_READY_EXPIRE.set(player, value);
    }

    // 效果牌出牌周期计时相关
    public static int getEffectCardPlayCount(net.minecraft.world.entity.player.Player player) {
        return EFFECT_CARD_PLAY_COUNT.get(player);
    }

    public static void setEffectCardPlayCount(net.minecraft.world.entity.player.Player player, int value) {
        EFFECT_CARD_PLAY_COUNT.set(player, value);
    }

    public static long getEffectCardCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return EFFECT_CARD_COOLDOWN_END.get(player);
    }

    public static void setEffectCardCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        EFFECT_CARD_COOLDOWN_END.set(player, value);
    }

    public static int getRinPages(net.minecraft.world.entity.player.Player player) {
        return RIN_PAGES.get(player);
    }

    public static void setRinPages(net.minecraft.world.entity.player.Player player, int value) {
        RIN_PAGES.set(player, value);
    }

    // === 新筹码附件(魔法箭袋/缓冲盾牌/星币锤) ===

    // 魔法箭袋筹码:是否已记录"第一张使用的效果牌"(一次触发周期内)
    public static final AttachedDataKey<Boolean> MAGIC_QUIVER_TRACKING =
            register(AttachedDataKey.builder("magic_quiver_tracking", Codec.BOOL, () -> false).build());

    // 魔法箭袋筹码:记录的第一张使用的效果牌类型(king_power/berserk/unwavering)
    public static final AttachedDataKey<String> MAGIC_QUIVER_FIRST_CARD =
            register(AttachedDataKey.builder("magic_quiver_first_card", Codec.STRING, () -> "").build());

    // 魔法箭袋筹码:触发冷却结束时刻(1 分钟;0 表示无冷却)
    public static final AttachedDataKey<Long> MAGIC_QUIVER_COOLDOWN_END =
            register(AttachedDataKey.builder("magic_quiver_cooldown_end", Codec.LONG, () -> 0L).build());

    // 缓冲盾牌筹码:触发冷却结束时刻(1 分钟;0 表示无冷却)
    public static final AttachedDataKey<Long> BUFFER_SHIELD_COOLDOWN_END =
            register(AttachedDataKey.builder("buffer_shield_cooldown_end", Codec.LONG, () -> 0L).build());

    // 星币锤筹码:本次骰神赐福的攻击力加成(进入赐福时设置,赐福结束/卸下清除)
    public static final AttachedDataKey<Integer> STAR_COIN_HAMMER_BONUS =
            register(AttachedDataKey.builder("star_coin_hammer_bonus", Codec.INT, () -> 0).build());

    // 「装备时获得 N 层星光」类筹码/立牌的**发放闸门**(位掩码;位含义见 StarLightManager.GRANT_BIT_*)。
    // 为什么需要:Curios 只持久化 stacks、**不持久化 previousStacks** ⇒ 登录 / 重生 / 切维度后
    // 首 tick 的 prevStack 恒为空栈而槽里有物品,Curios 会把这判成一次装备变化并**重放 onEquip**
    // (1.20.1 curios 5.14.1;1.21.1 9.5.1 同构)。所以"空槽守卫"挡不住这条路径
    // (重放时它恰好就是空栈),只有玩家级、持久化的闸门能区分"真的新装上"与"登录重放"。
    // 必须持久化(随附件存档),且**不 `.sync()`、不进 SYNCED_KEYS**(仅服务端判定,客户端不读)。
    public static final AttachedDataKey<Integer> STARLIGHT_EQUIP_GRANT_FLAGS =
            register(AttachedDataKey.builder("starlight_equip_grant_flags", Codec.INT, () -> 0).build());

    // 「装备时获得 N 层星光」的**发放账本**:每枚 4 bit 存「本次装备**实际**获得的星光量」(0..15),
    // 槽位顺序 = `StarLightManager.GRANT_BIT_*` 的位号(bit0 → 最低 4 bit)。
    // 为什么必须记账:「卸除即扣除」这条**全筹码底线**要按实际值扣 —— 星光已到上限时装备**一点没涨**,
    // 照名义值扣就是白扣玩家自己攒的星光。必须持久化且**不 `.sync()`/不进 `SYNCED_KEYS`**(仅服务端判定)。
    public static final AttachedDataKey<Integer> STARLIGHT_EQUIP_GRANT_AMOUNTS =
            register(AttachedDataKey.builder("starlight_equip_grant_amounts", Codec.INT, () -> 0).build());

    // 医疗箱筹码「装备触发」的**发放闸门**(位掩码;位含义见 HealingManager.GRANT_BIT_MEDKIT_*)。
    // 为什么需要:Curios 只持久化 stacks、**不持久化 previousStacks** ⇒ 登录 / 重生 / 切维度后首 tick 的
    // prevStack 恒为空栈而槽里有物品,Curios 会把这判成一次装备变化并**重放 onEquip** ⇒ "空槽守卫"挡不住。
    // 闸门的作用是把「Curios 重放」与「我们自己发起的生命周期触发」**二选一**(否则同一时点会触发两次)。
    // 必须持久化(随附件存档)且**不 `.sync()`/不进 SYNCED_KEYS**(仅服务端判定,客户端不读)。
    public static final AttachedDataKey<Integer> MEDKIT_EQUIP_GRANT_FLAGS =
            register(AttachedDataKey.builder("medkit_equip_grant_flags", Codec.INT, () -> 0).build());

    // 医疗箱筹码「装备触发」的**发放账本**:每件 4 bit 存「本次装备会话**实际**获得的治愈层数」(0..15),
    // 槽位顺序 = `HealingManager.GRANT_BIT_MEDKIT_*` 的位号(bit0 → 最低 4 bit)。
    // 为什么必须记账:层数已到上限(32)时装备**一点没涨**,照名义值回撤就是白扣玩家自己攒的层数。
    // 必须持久化且**不 `.sync()`/不进 SYNCED_KEYS**(仅服务端判定)。
    public static final AttachedDataKey<Integer> MEDKIT_EQUIP_GRANT_AMOUNTS =
            register(AttachedDataKey.builder("medkit_equip_grant_amounts", Codec.INT, () -> 0).build());

    // 诅咒之剑筹码:累计击杀不少于 20 血的敌对目标获得的攻击力加成(只有真正卸下筹码才清除;死亡不清)
    public static final AttachedDataKey<Integer> CURSED_SWORD_BONUS =
            register(AttachedDataKey.builder("cursed_sword_bonus", Codec.INT, () -> 0).sync().copyOnDeath().build());

    // 诅咒之剑筹码:当前骰神赐福期间是否已触发过击杀加成(每个赐福周期最多一次)
    public static final AttachedDataKey<Boolean> CURSED_SWORD_BLESSING_TRIGGERED =
            register(AttachedDataKey.builder("cursed_sword_blessing_triggered", Codec.BOOL, () -> false).build());

    // 可口糖果筹码:当前效果牌出牌轮次是否已触发过"满血时出牌数+1"(每个轮次最多一次)
    public static final AttachedDataKey<Boolean> CANDY_CHIP_PLAY_BONUS =
            register(AttachedDataKey.builder("candy_chip_play_bonus", Codec.BOOL, () -> false).sync().build());

    // 探天卫星筹码:补充轨道炮冷却结束时刻
    public static final AttachedDataKey<Long> SATELLITE_GIVE_COOLDOWN_END =
            register(AttachedDataKey.builder("satellite_give_cooldown_end", Codec.LONG, () -> 0L).build());

    // 探天卫星筹码:当前效果牌出牌轮次是否已触发过"使用轨道炮后出牌数+1"(每轮最多一次;
    // 触发时机受 SATELLITE_PLAY_BONUS_COOLDOWN_END 限制,每 1:00 至多触发一次)
    public static final AttachedDataKey<Boolean> SATELLITE_PLAY_BONUS =
            register(AttachedDataKey.builder("satellite_play_bonus", Codec.BOOL, () -> false).sync().build());

    // 探天卫星筹码:"使用轨道炮后出牌数+1"的触发冷却结束时刻(每 1:00 至多触发一次;0 表示无冷却)
    public static final AttachedDataKey<Long> SATELLITE_PLAY_BONUS_COOLDOWN_END =
            register(AttachedDataKey.builder("satellite_play_bonus_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    // 骇客立牌:被动类型(0=无,1=攻击,2=防御)
    public static final AttachedDataKey<Integer> NANCY_LU_PASSIVE_TYPE =
            register(AttachedDataKey.builder("nancy_lu_passive_type", Codec.INT, () -> 0).sync().build());

    // 骇客立牌:主动"远程骇入"攻击力加成数值
    public static final AttachedDataKey<Integer> NANCY_LU_ACTIVE_BONUS =
            register(AttachedDataKey.builder("nancy_lu_active_bonus", Codec.INT, () -> 0).sync().build());

    // 骇客立牌:主动攻击力加成结束时刻
    public static final AttachedDataKey<Long> NANCY_LU_ACTIVE_BONUS_UNTIL =
            register(AttachedDataKey.builder("nancy_lu_active_bonus_until", Codec.LONG, () -> 0L).build());

    // 骇客立牌:主动"完全隐身"结束时刻
    // (同步到客户端:client/NancyLuClientEvents 据此在隐身期间取消自身渲染)
    public static final AttachedDataKey<Long> NANCY_LU_HIDDEN_UNTIL =
            register(AttachedDataKey.builder("nancy_lu_hidden_until", Codec.LONG, () -> 0L).sync().build());

    // 看板娘立牌:被动"主动技能返还"累计的战斗牌数量(每累计 25 张返还战斗牌获得一个随机筹码)
    public static final AttachedDataKey<Integer> MIMI_RETURNED_CARD_COUNT =
            register(AttachedDataKey.builder("mimi_returned_card_count", Codec.INT, () -> 0).build());

    // 骇客立牌:末影珍珠传送伤害免疫结束时刻
    public static final AttachedDataKey<Long> NANCY_LU_ENDER_PEARL_IMMUNE_UNTIL =
            register(AttachedDataKey.builder("nancy_lu_ender_pearl_immune_until", Codec.LONG, () -> 0L).build());

    public static boolean getMagicQuiverTracking(net.minecraft.world.entity.player.Player player) {
        return MAGIC_QUIVER_TRACKING.get(player);
    }

    public static void setMagicQuiverTracking(net.minecraft.world.entity.player.Player player, boolean value) {
        MAGIC_QUIVER_TRACKING.set(player, value);
    }

    public static String getMagicQuiverFirstCard(net.minecraft.world.entity.player.Player player) {
        return MAGIC_QUIVER_FIRST_CARD.get(player);
    }

    public static void setMagicQuiverFirstCard(net.minecraft.world.entity.player.Player player, String value) {
        MAGIC_QUIVER_FIRST_CARD.set(player, value);
    }

    public static long getMagicQuiverCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return MAGIC_QUIVER_COOLDOWN_END.get(player);
    }

    public static void setMagicQuiverCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        MAGIC_QUIVER_COOLDOWN_END.set(player, value);
    }

    public static long getBufferShieldCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return BUFFER_SHIELD_COOLDOWN_END.get(player);
    }

    public static void setBufferShieldCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        BUFFER_SHIELD_COOLDOWN_END.set(player, value);
    }

    public static int getStarCoinHammerBonus(net.minecraft.world.entity.player.Player player) {
        return STAR_COIN_HAMMER_BONUS.get(player);
    }

    public static void setStarCoinHammerBonus(net.minecraft.world.entity.player.Player player, int value) {
        STAR_COIN_HAMMER_BONUS.set(player, Math.max(0, value));
    }

    public static int getStarlightEquipGrantFlags(net.minecraft.world.entity.player.Player player) {
        return STARLIGHT_EQUIP_GRANT_FLAGS.get(player);
    }

    public static void setStarlightEquipGrantFlags(net.minecraft.world.entity.player.Player player, int value) {
        STARLIGHT_EQUIP_GRANT_FLAGS.set(player, value);
    }

    public static int getStarlightEquipGrantAmounts(net.minecraft.world.entity.player.Player player) {
        return STARLIGHT_EQUIP_GRANT_AMOUNTS.get(player);
    }

    public static void setStarlightEquipGrantAmounts(net.minecraft.world.entity.player.Player player, int value) {
        STARLIGHT_EQUIP_GRANT_AMOUNTS.set(player, value);
    }

    public static int getMedkitEquipGrantFlags(net.minecraft.world.entity.player.Player player) {
        return MEDKIT_EQUIP_GRANT_FLAGS.get(player);
    }

    public static void setMedkitEquipGrantFlags(net.minecraft.world.entity.player.Player player, int value) {
        MEDKIT_EQUIP_GRANT_FLAGS.set(player, value);
    }

    public static int getMedkitEquipGrantAmounts(net.minecraft.world.entity.player.Player player) {
        return MEDKIT_EQUIP_GRANT_AMOUNTS.get(player);
    }

    public static void setMedkitEquipGrantAmounts(net.minecraft.world.entity.player.Player player, int value) {
        MEDKIT_EQUIP_GRANT_AMOUNTS.set(player, value);
    }

    public static int getCursedSwordBonus(net.minecraft.world.entity.player.Player player) {
        return CURSED_SWORD_BONUS.get(player);
    }

    public static void setCursedSwordBonus(net.minecraft.world.entity.player.Player player, int value) {
        CURSED_SWORD_BONUS.set(player, Math.max(0, value));
    }

    public static boolean getCursedSwordBlessingTriggered(net.minecraft.world.entity.player.Player player) {
        return CURSED_SWORD_BLESSING_TRIGGERED.get(player);
    }

    public static void setCursedSwordBlessingTriggered(net.minecraft.world.entity.player.Player player, boolean value) {
        CURSED_SWORD_BLESSING_TRIGGERED.set(player, value);
    }

    public static boolean isCandyChipPlayBonusActive(net.minecraft.world.entity.player.Player player) {
        return CANDY_CHIP_PLAY_BONUS.get(player);
    }

    public static void setCandyChipPlayBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        CANDY_CHIP_PLAY_BONUS.set(player, value);
    }

    public static long getSatelliteGiveCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return SATELLITE_GIVE_COOLDOWN_END.get(player);
    }

    public static void setSatelliteGiveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        SATELLITE_GIVE_COOLDOWN_END.set(player, Math.max(0, value));
    }

    public static boolean isSatellitePlayBonusActive(net.minecraft.world.entity.player.Player player) {
        return SATELLITE_PLAY_BONUS.get(player);
    }

    public static void setSatellitePlayBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        SATELLITE_PLAY_BONUS.set(player, value);
    }

    public static long getSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return SATELLITE_PLAY_BONUS_COOLDOWN_END.get(player);
    }

    public static void setSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        SATELLITE_PLAY_BONUS_COOLDOWN_END.set(player, Math.max(0, value));
    }

    public static int getNancyLuPassiveType(net.minecraft.world.entity.player.Player player) {
        return NANCY_LU_PASSIVE_TYPE.get(player);
    }

    public static void setNancyLuPassiveType(net.minecraft.world.entity.player.Player player, int value) {
        NANCY_LU_PASSIVE_TYPE.set(player, Math.max(0, value));
    }

    public static int getNancyLuActiveBonus(net.minecraft.world.entity.player.Player player) {
        return NANCY_LU_ACTIVE_BONUS.get(player);
    }

    public static void setNancyLuActiveBonus(net.minecraft.world.entity.player.Player player, int value) {
        NANCY_LU_ACTIVE_BONUS.set(player, Math.max(0, value));
    }

    public static long getNancyLuActiveBonusUntil(net.minecraft.world.entity.player.Player player) {
        return NANCY_LU_ACTIVE_BONUS_UNTIL.get(player);
    }

    public static void setNancyLuActiveBonusUntil(net.minecraft.world.entity.player.Player player, long value) {
        NANCY_LU_ACTIVE_BONUS_UNTIL.set(player, Math.max(0, value));
    }

    public static long getNancyLuHiddenUntil(net.minecraft.world.entity.player.Player player) {
        return NANCY_LU_HIDDEN_UNTIL.get(player);
    }

    public static void setNancyLuHiddenUntil(net.minecraft.world.entity.player.Player player, long value) {
        NANCY_LU_HIDDEN_UNTIL.set(player, Math.max(0, value));
    }

    public static int getMimiReturnedCardCount(net.minecraft.world.entity.player.Player player) {
        return MIMI_RETURNED_CARD_COUNT.get(player);
    }

    public static void setMimiReturnedCardCount(net.minecraft.world.entity.player.Player player, int value) {
        MIMI_RETURNED_CARD_COUNT.set(player, Math.max(0, value));
    }

    public static long getNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.player.Player player) {
        return NANCY_LU_ENDER_PEARL_IMMUNE_UNTIL.get(player);
    }

    public static void setNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.player.Player player, long value) {
        NANCY_LU_ENDER_PEARL_IMMUNE_UNTIL.set(player, Math.max(0, value));
    }

    // === 大当家立牌(fen)附件 ===

    // 养精蓄锐层数(玩家级,上限见 FenSignItem.MAX_RECHARGE)
    public static final AttachedDataKey<Integer> FEN_RECHARGE =
            register(AttachedDataKey.builder("fen_recharge", Codec.INT, () -> 0).sync().build());

    // 上次触发骰神赐福的时刻(用于"1 分钟未触发赐福 → 养精蓄锐 +1 层")
    public static final AttachedDataKey<Long> FEN_LAST_BLESSING_TICK =
            register(AttachedDataKey.builder("fen_last_blessing_tick", Codec.LONG, () -> 0L).build());

    // 注:"战斗爽·溅射"已改为被动单次效果,由 DiceCombatEvents 的局部变量承载,不再需要附件

    public static int getFenRecharge(net.minecraft.world.entity.player.Player player) {
        return FEN_RECHARGE.get(player);
    }

    public static void setFenRecharge(net.minecraft.world.entity.player.Player player, int value) {
        FEN_RECHARGE.set(player, Math.max(0, value));
    }

    public static long getFenLastBlessingTick(net.minecraft.world.entity.player.Player player) {
        return FEN_LAST_BLESSING_TICK.get(player);
    }

    public static void setFenLastBlessingTick(net.minecraft.world.entity.player.Player player, long value) {
        FEN_LAST_BLESSING_TICK.set(player, value);
    }

    // 以毒攻毒:记录生命恢复 II 的触发时刻(中毒 8 秒后)
    public static final AttachedDataKey<Long> FIGHT_POISON_WITH_POISON_REGEN_AT =
            register(AttachedDataKey.builder("fight_poison_with_poison_regen_at", Codec.LONG, () -> 0L).build());

    public static long getFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.player.Player player) {
        return FIGHT_POISON_WITH_POISON_REGEN_AT.get(player);
    }

    public static void setFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.player.Player player, long value) {
        FIGHT_POISON_WITH_POISON_REGEN_AT.set(player, value);
    }

    // 防御牌是否已在当前骰神赐福期间消耗过耐久(怪物近战攻击触发,每个赐福期间最多一次)
    public static final AttachedDataKey<Boolean> DEFENSE_CARD_CONSUMED_BLESSING =
            register(AttachedDataKey.builder("defense_card_consumed_blessing", Codec.BOOL, () -> false).build());

    public static boolean isDefenseCardConsumedThisBlessing(net.minecraft.world.entity.player.Player player) {
        return DEFENSE_CARD_CONSUMED_BLESSING.get(player);
    }

    public static void setDefenseCardConsumedThisBlessing(net.minecraft.world.entity.player.Player player, boolean value) {
        DEFENSE_CARD_CONSUMED_BLESSING.set(player, value);
    }

    // 蓄力卡:在骰神赐福进行中放入骰子时置位。置位期间蓄力不提供 +5 固定攻击,
    // 且本次赐福结束时不转换为"全力攻击";下次触发骰神赐福时正常生效并在其结束时转换。

    // 肉弹战车立牌(pandaman)被动:吃汉堡累计的生命值上限加成(卸下立牌时清除)
    public static final AttachedDataKey<Integer> PANDAMAN_MAX_HEALTH_BONUS =
            register(AttachedDataKey.builder("pandaman_max_health_bonus", Codec.INT, () -> 0).sync().build());

    public static int getPandamanMaxHealthBonus(net.minecraft.world.entity.player.Player player) {
        return PANDAMAN_MAX_HEALTH_BONUS.get(player);
    }

    public static void setPandamanMaxHealthBonus(net.minecraft.world.entity.player.Player player, int value) {
        PANDAMAN_MAX_HEALTH_BONUS.set(player, Math.max(0, value));
    }

    // 嘲讽来源:肉弹战车立牌(pandaman)主动施加"嘲讽"的玩家 UUID
    public static final AttachedDataKey<Optional<UUID>> PANDAMAN_TAUNT_SOURCE =
            register(AttachedDataKey.builder("pandaman_taunt_source",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getPandamanTauntSource(net.minecraft.world.entity.LivingEntity entity) {
        return PANDAMAN_TAUNT_SOURCE.get(entity);
    }

    public static void setPandamanTauntSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        PANDAMAN_TAUNT_SOURCE.set(entity, value);
    }

    // 恋的规则书:是否已在当前世界为玩家发放过首次加入的规则书(仅服务端持久化,无需同步)
    // 「死亡重生保留」(2026-09-15 用户裁决,必须遵守):口径是「仅在玩家第一次进入世界发放一次,
    // 此后任何情况下都不再自动发放」⇒ 本键必须出现在 AstralData.onPlayerClone 的死亡保留白名单里
    // (对应 1.21.1 的 .copyOnDeath());否则死亡后回默认 false,下次登录会再发一本。
    public static final AttachedDataKey<Boolean> GUIDE_BOOK_GIVEN =
            register(AttachedDataKey.builder("guide_book_given", Codec.BOOL, () -> false).copyOnDeath().build());

    /**
     * 「本存档第一个战利品箱的赠礼已发放」标记。
     *
     * <p>⚠️ **移植说明**:Forge 侧 {@code event/FirstLootChestHandler} 用
     * {@code Player#getPersistentData()} 存这个 flag —— 那是 Forge/NeoForge 的补丁
     * (javap 实证:1.20.1 原版 {@code Entity} 没有该方法)。Fabric 侧改用本附件键,
     * 与另 107 个键走同一条持久化通道。
     */
    public static final AttachedDataKey<Boolean> FIRST_LOOT_CHEST_GIVEN =
            register(AttachedDataKey.builder("first_loot_chest_given", Codec.BOOL, () -> false).copyOnDeath().build());

    public static boolean isGuideBookGiven(net.minecraft.world.entity.player.Player player) {
        return GUIDE_BOOK_GIVEN.get(player);
    }

    public static void setGuideBookGiven(net.minecraft.world.entity.player.Player player, boolean value) {
        GUIDE_BOOK_GIVEN.set(player, value);
    }

    // 计时器守卫:本模组有时长效果的结束时刻记录(效果注册名 → 结束 tick + 重施加参数)。
    // 仅服务端使用,序列化持久化;由 EffectTimerGuard 维护,保证效果严格按 20t/s 流动。
    public static final AttachedDataKey<Map<String,
            com.merlinkitsune.starengine.event.EffectTimerGuard.TimerEntry>> EFFECT_TIMER_ENDS =
            register(AttachedDataKey.builder("effect_timer_ends",
                    Codec.unboundedMap(Codec.STRING,
                            com.merlinkitsune.starengine.event.EffectTimerGuard.TimerEntry.CODEC),
                    HashMap::new).build());

    // === 新筹码:原初核心 / 电击手套 / 安全气囊 ===

    /** 赋能:下一层递减的到期时刻(gameTime;0 表示无计时器) */
    public static final AttachedDataKey<Long> EMPOWER_DECAY_AT =
            register(AttachedDataKey.builder("empower_decay_at", Codec.LONG, () -> 0L).sync().build());

    // ⚠️ 电击手套的「本周期已武装」附件键 `electric_glove_aoe` 已于 2026-10-05 **整个移除**:
    //    扩散改为绑定「该牌本次造成的那一次伤害」(见 item/chip/ElectricGloveChipItem 类头),
    //    不再存在任何玩家级武装状态 ⇒ 既不需要附件、也不需要跨线同步键。
    //    旧存档里残留的同名 NBT 不会被读取(Fabric 只按**已注册**的键反序列化)⇒ 无副作用。

    /** 安全气囊:触发冷却结束时刻(1:00;0 表示无冷却) */
    public static final AttachedDataKey<Long> AIRBAG_COOLDOWN_END =
            register(AttachedDataKey.builder("airbag_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    /**
     * 安全气囊:**受击充能**冷却结束时刻(15 秒;0 表示无冷却;2026-10-15 用户裁决追加能力)。
     *
     * <p>⚠️ 与「保命无效化」的 {@link #AIRBAG_COOLDOWN_END}(1:00)**完全独立**:两条能力各自计时,
     * 互不干扰(保命冷却中照样能靠受击攒充能,反之亦然)。仅服务端使用,不 {@code .sync()}、
     * 不进 {@code SYNCED_KEYS}。
     */
    public static final AttachedDataKey<Long> AIRBAG_HIT_CHARGE_COOLDOWN_END =
            register(AttachedDataKey.builder("airbag_hit_charge_cooldown_end", Codec.LONG, () -> 0L).build());

    /**
     * 磨刀石「保留 1 血」（不可被一次伤害击倒）的**触发冷却结束时刻**（1:00；0 表示无冷却）。
     *
     * <p>2026-09-24 用户裁决：该保命能力此前**无冷却**，而它的生效条件与安全气囊的「致命伤害」完全
     * 重叠 ⇒ 戴着磨刀石几乎不会被单次伤害打死，气囊的资源优势被抹平。现改为**一次保命耗一次冷却**
     * （1:00，与安全气囊同档）；保命优先级明确为 **安全气囊 &gt; 磨刀石**（见 {@code event/ChipDamageHandler}）。
     *
     * <p>只在 cap **实际削减了伤害**时写入（不致命的攻击不耗冷却）；低血量减伤（-2）不受本冷却影响。
     * **仅服务端使用** ⇒ 不 {@code .sync()}。
     */
    public static final AttachedDataKey<Long> WHETSTONE_GUARD_COOLDOWN_END =
            register(AttachedDataKey.builder("whetstone_guard_cooldown_end", Codec.LONG, () -> 0L).build());
    /** 电磁炮:雷击触发冷却结束时刻(1:00;0 表示无冷却;仅第二能力雷击,不影响充能攻击力加成) */
    public static final AttachedDataKey<Long> RAILGUN_COOLDOWN_END =
            register(AttachedDataKey.builder("railgun_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    /**
     * 游戏大师立牌(ren):最后一次「持有鼠鼠护盾」的世界时刻 —— 被动「鼠鼠救我」的 5 分钟计时基准。
     * 玩家级、**非同步**(仅服务端使用);跨重登继续累加(persisted 于 level.dat 的 Time)。
     */
    public static final AttachedDataKey<Long> REN_SHIELD_LAST_SEEN_TICK =
            register(AttachedDataKey.builder("ren_shield_last_seen_tick", Codec.LONG, () -> 0L).build());

    /**
     * 游戏大师立牌(ren):授予护盾时玩家已有的吸收值(基线)。护盾只在此基础上 +20(10 黄心),
     * 清空时也只回收这 20 ⇒ 不吞掉金苹果/不死图腾等外部来源的吸收。
     */
    public static final AttachedDataKey<Float> REN_SHIELD_BASELINE_ABSORPTION =
            register(AttachedDataKey.builder("ren_shield_baseline_absorption", Codec.FLOAT, () -> 0.0f).build());

    /**
     * 游戏大师立牌(ren):当前那份「抗性提升」是否由本护盾施加(放大器 0 且带此标记才在清空时移除,
     * 玩家的药水或更高等级一律保留)。玩家级、非同步。
     */
    public static final AttachedDataKey<Boolean> REN_SHIELD_OWN_RESISTANCE =
            register(AttachedDataKey.builder("ren_shield_own_resistance", Codec.BOOL, () -> false).build());

    /**
     * 游戏大师立牌(ren):一次性反击层数(0/1)。获得鼠鼠护盾时 +1,被攻击时消耗 1 层并对攻击者
     * 注入一次现有反击伤害;护盾清空时归零。
     */
    public static final AttachedDataKey<Integer> REN_COUNTER_CHARGES =
            register(AttachedDataKey.builder("ren_counter_charges", Codec.INT, () -> 0).build());

    public static long getEmpowerDecayAt(net.minecraft.world.entity.player.Player player) {
        return EMPOWER_DECAY_AT.get(player);
    }

    public static void setEmpowerDecayAt(net.minecraft.world.entity.player.Player player, long value) {
        EMPOWER_DECAY_AT.set(player, Math.max(0, value));
    }

    public static long getAirbagCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return AIRBAG_COOLDOWN_END.get(player);
    }

    public static void setAirbagCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        AIRBAG_COOLDOWN_END.set(player, Math.max(0, value));
    }

    public static long getAirbagHitChargeCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return AIRBAG_HIT_CHARGE_COOLDOWN_END.get(player);
    }

    public static void setAirbagHitChargeCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        AIRBAG_HIT_CHARGE_COOLDOWN_END.set(player, Math.max(0, value));
    }

    public static long getWhetstoneGuardCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return WHETSTONE_GUARD_COOLDOWN_END.get(player);
    }

    public static void setWhetstoneGuardCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        WHETSTONE_GUARD_COOLDOWN_END.set(player, Math.max(0, value));
    }

    public static long getRailgunCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return RAILGUN_COOLDOWN_END.get(player);
    }

    public static void setRailgunCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        RAILGUN_COOLDOWN_END.set(player, Math.max(0, value));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 蛟龙立牌(mamushi):觉醒层数 / 撕咬加成锁存 / 强制冷却硬闸门(2026-09-27)
    //
    // 与 1.21.1 侧**同名同型、同语义**(先例见上方「白泽赐福」「教主立牌」两段):
    // 只有 mamushi_awakening 是 Tooltip 需要读取的显示值 ⇒ 唯一登记进 SYNCED_KEYS 的键;
    // 另两键纯服务端判定,一律不 .sync()。三个键都**不** .inMemory()(随玩家 NBT 持久化)。
    // ⚠️ mamushi_awakening 需**跨死亡保留**,1.20.1 没有 copyOnDeath():必须加入
    // component/AstralData#onPlayerClone 死亡分支白名单(对应 1.21.1 的 .copyOnDeath()),
    // 并且作为第 3 槽位进入 component/DeathPreservedBonuses(立牌掉落导致的卸载会先清零)。
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * 蛟龙立牌(mamushi)「觉醒」层数(0..{@code MamushiSignItem.AWAKEN_MAX} 之后继续累加,不回落)。
     *
     * <p>**同步**:立牌 tooltip 的计数行({@code tooltip.astral_dice.sign.mamushi_awaken})要读它,
     * 与 {@code fen_recharge} 同一口径 ⇒ 必须进 {@code SYNCED_KEYS}。
     * **跨死亡保留** ⇒ 同时进 {@link AstralData#onPlayerClone} 白名单与
     * {@link DeathPreservedBonuses} 第 3 槽位(两层缺一不可,理由同 {@code rin_pages})。
     */
    public static final AttachedDataKey<Integer> MAMUSHI_AWAKENING =
            register(AttachedDataKey.builder("mamushi_awakening", Codec.INT, () -> 0).sync().copyOnDeath().build());

    /**
     * 撕咬加成**锁存**(纯服务端):触发骰神赐福当刻装备了撕咬 ⇒ 置 true;赐福结束时清除。
     *
     * <p>为什么必须锁存:撕咬耐久 1,同一击稍后就会被消耗掉;若不锁存,"加成需要撕咬仍在装备中"
     * 会在加成本该生效的那一刻立即失效(规格 §2.6)。
     * 不 {@code .sync()}、不加入 {@code SYNCED_KEYS}(客户端不参与该判定)。
     */
    public static final AttachedDataKey<Boolean> MAMUSHI_BITE_BONUS_ACTIVE =
            register(AttachedDataKey.builder("mamushi_bite_bonus_active", Codec.BOOL, () -> false).build());

    /**
     * 强制冷却**硬闸门**(纯服务端):释放当刻写 {@code now + MamushiSignItem.ACTIVE_FORCED_COOLDOWN_TICKS}。
     *
     * <p>与 {@code sign_active_cooldown_end} 并存但语义不同:后者可被电流核心等减免,
     * 前者**不接受任何减免**(规格 §3.4)。不 {@code .sync()}、不加入 {@code SYNCED_KEYS}。
     */
    public static final AttachedDataKey<Long> MAMUSHI_FORCED_COOLDOWN_UNTIL =
            register(AttachedDataKey.builder("mamushi_forced_cooldown_until", Codec.LONG, () -> 0L).copyOnDeath().build());

    /**
     * 金鲤立牌(souri)「觉醒」层数(服务端权威;本立牌不产出觉醒,仅卸下时归零)。
     *
     * <p>**同步** + **跨死亡保留**:与 {@link #MAMUSHI_AWAKENING} 同口径。
     */
    public static final AttachedDataKey<Integer> SOURI_AWAKENING =
            register(AttachedDataKey.builder("souri_awakening", Codec.INT, () -> 0).sync().copyOnDeath().build());

    /**
     * 金鲤立牌(souri)「金鳞」层数(0..{@code SouriSignManager.GOLD_SCALE_MAX} = 4),状态真值。
     *
     * <p>HUD 只读镜像在 {@code souri_gold_scale} 效果上(amplifier = 层数 - 1);
     * tooltip 计数行直接读本附件 ⇒ 必须同步;跨死亡保留(死亡掉落不算主动卸下)。
     */
    public static final AttachedDataKey<Integer> SOURI_GOLD_SCALES =
            register(AttachedDataKey.builder("souri_gold_scales", Codec.INT, () -> 0).sync().copyOnDeath().build());

    /**
     * 筹码商店「限时折扣」额度（筹码）——少主立牌(al)主动「强者怜悯」B 面授予。
     *
     * <p>宿主是**任意** {@link net.minecraft.world.entity.LivingEntity}（类玩家生物同样持有折扣，
     * 见 {@code target/PlayerLikeTargets}）；成交价在 {@code ChipShopMenu} 的 DataSlot / price() /
     * handleBuy 三处同源现算，故必须 {@code .sync()}（客户端要显示折后价）。
     * 折扣**刻意不进** {@code ChipShopState}（后者是玩家存档运行态）。
     */
    public static final AttachedDataKey<Integer> CHIP_DISCOUNT_AMOUNT =
            register(AttachedDataKey.builder("chip_discount_amount", Codec.INT, () -> 0).sync().build());

    /** 筹码商店折扣到期刻（绝对 gameTime，long）；≤0 或已过期 ⇒ 无折扣。 */
    public static final AttachedDataKey<Long> CHIP_DISCOUNT_UNTIL =
            register(AttachedDataKey.builder("chip_discount_until", Codec.LONG, () -> 0L).sync().build());

    /**
     * 少主立牌(al)主动「强者怜悯」**待结算目标**（玩家 UUID 字符串；空串 = 无）。
     *
     * <p>会话态：选卡界面打开前写入、{@code resolve} 里读取并清空（取消路径也清空）。
     * 纯服务端（选卡结算在服务端完成，客户端不读），故 **不** {@code .sync()}、
     * 不加入 {@code SYNCED_KEYS}。
     */
    public static final AttachedDataKey<String> AL_PENDING_TARGET =
            register(AttachedDataKey.builder("al_pending_target", Codec.STRING, () -> "").build());

    // ══════════════════════════════════════════════════════════════════════════
    //  小猎手立牌「暗影之门」放置窗口 + 被动「双生之影」
    //  与 P0(neoforge-1.21.1 component/ModAttachments.java:856-951)同口径:
    //  **全部不 .sync()、不进 SYNCED_KEYS** —— P0 只 serialize(纯服务端状态),
    //  tooltip 与 HUD 都不读这些附件(层数走 inkshadow_stack 效果的 amplifier)。
    // ══════════════════════════════════════════════════════════════════════════

    /** 起始门实体 UUID 字符串(空串 = 没有进行中的放置窗口)。 */
    public static final AttachedDataKey<String> INKSHADOW_PENDING_UUID =
            register(AttachedDataKey.builder("inkshadow_pending_uuid", Codec.STRING, () -> "").build());

    /** 起始门所在维度 id 字符串(如 {@code minecraft:overworld})。 */
    public static final AttachedDataKey<String> INKSHADOW_PENDING_DIM =
            register(AttachedDataKey.builder("inkshadow_pending_dim", Codec.STRING, () -> "").build());

    /** 放置窗口截止刻(绝对 gameTime,long;0 = 无窗口)。 */
    public static final AttachedDataKey<Long> INKSHADOW_PENDING_DEADLINE =
            register(AttachedDataKey.builder("inkshadow_pending_deadline", Codec.LONG, () -> 0L).build());
    // 起始门坐标(BlockPos.asLong;Long.MIN_VALUE = 无)。起点门区块卸载后按此坐标强制加载再解析实体。
    public static final AttachedDataKey<Long> INKSHADOW_PENDING_POS =
            register(AttachedDataKey.builder("inkshadow_pending_pos", Codec.LONG, () -> Long.MIN_VALUE).build());

    /** 窗口内被强制锁定的快捷栏槽位(-1 = 未锁)。 */
    public static final AttachedDataKey<Integer> INKSHADOW_LOCKED_SLOT =
            register(AttachedDataKey.builder("inkshadow_locked_slot", Codec.INT, () -> -1).build());

    /** 被动「双生之影」层数(真值;HUD 镜像在 {@code inkshadow_stack} 效果的 amplifier)。 */
    public static final AttachedDataKey<Integer> INKSHADOW_STACKS =
            register(AttachedDataKey.builder("inkshadow_stacks", Codec.INT, () -> 0).build());

    /**
     * 层数到期刻 —— **已停用**：层数改为「只要名下还有存活门对就持续生效」，
     * 本键仅为旧存档兼容保留声明（与 P0 同处置），新代码禁止读写。
     */
    public static final AttachedDataKey<Long> INKSHADOW_STACKS_EXPIRE =
            register(AttachedDataKey.builder("inkshadow_stacks_expire", Codec.LONG, () -> 0L).build());

    /**
     * 属于佩戴者的存活门对到期刻列表(逗号分隔 tick,由 {@code InkShadowSignManager} 维护)。
     *
     * <p>门对建立时追加一条、每次刷新被动时剪掉已过期项；列表清空 ⇒ 被动失效并清零层数。
     */
    public static final AttachedDataKey<String> INKSHADOW_PAIR_EXPIRIES =
            register(AttachedDataKey.builder("inkshadow_pair_expiries", Codec.STRING, () -> "").build());

    public static int getMamushiAwakening(net.minecraft.world.entity.player.Player player) {
        return MAMUSHI_AWAKENING.get(player);
    }

    public static void setMamushiAwakening(net.minecraft.world.entity.player.Player player, int value) {
        MAMUSHI_AWAKENING.set(player, Math.max(0, value));
    }

    public static boolean getMamushiBiteBonusActive(net.minecraft.world.entity.player.Player player) {
        return MAMUSHI_BITE_BONUS_ACTIVE.get(player);
    }

    public static void setMamushiBiteBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        MAMUSHI_BITE_BONUS_ACTIVE.set(player, value);
    }

    public static int getSouriAwakening(net.minecraft.world.entity.player.Player player) {
        return SOURI_AWAKENING.get(player);
    }

    public static void setSouriAwakening(net.minecraft.world.entity.player.Player player, int value) {
        SOURI_AWAKENING.set(player, Math.max(0, value));
    }

    public static int getSouriGoldScales(net.minecraft.world.entity.player.Player player) {
        return SOURI_GOLD_SCALES.get(player);
    }

    public static void setSouriGoldScales(net.minecraft.world.entity.player.Player player, int value) {
        SOURI_GOLD_SCALES.set(player, Math.max(0, value));
    }

    public static int getChipDiscountAmount(net.minecraft.world.entity.LivingEntity living) {
        return CHIP_DISCOUNT_AMOUNT.get(living);
    }

    public static void setChipDiscountAmount(net.minecraft.world.entity.LivingEntity living, int value) {
        CHIP_DISCOUNT_AMOUNT.set(living, Math.max(0, value));
    }

    public static long getChipDiscountUntil(net.minecraft.world.entity.LivingEntity living) {
        return CHIP_DISCOUNT_UNTIL.get(living);
    }

    public static void setChipDiscountUntil(net.minecraft.world.entity.LivingEntity living, long value) {
        CHIP_DISCOUNT_UNTIL.set(living, value);
    }

    public static String getAlPendingTarget(net.minecraft.world.entity.player.Player player) {
        return AL_PENDING_TARGET.get(player);
    }

    public static void setAlPendingTarget(net.minecraft.world.entity.player.Player player, String value) {
        AL_PENDING_TARGET.set(player, value == null ? "" : value);
    }

    public static String getInkShadowPendingUuid(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_PENDING_UUID.get(player);
    }

    public static void setInkShadowPendingUuid(net.minecraft.world.entity.player.Player player, String value) {
        INKSHADOW_PENDING_UUID.set(player, value == null ? "" : value);
    }

    public static String getInkShadowPendingDim(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_PENDING_DIM.get(player);
    }

    public static void setInkShadowPendingDim(net.minecraft.world.entity.player.Player player, String value) {
        INKSHADOW_PENDING_DIM.set(player, value == null ? "" : value);
    }

    public static long getInkShadowPendingDeadline(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_PENDING_DEADLINE.get(player);
    }

    public static void setInkShadowPendingDeadline(net.minecraft.world.entity.player.Player player, long value) {
        INKSHADOW_PENDING_DEADLINE.set(player, value);
    }
    public static long getInkShadowPendingPos(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_PENDING_POS.get(player);
    }

    public static void setInkShadowPendingPos(net.minecraft.world.entity.player.Player player, long value) {
        INKSHADOW_PENDING_POS.set(player, value);
    }

    public static int getInkShadowLockedSlot(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_LOCKED_SLOT.get(player);
    }

    public static void setInkShadowLockedSlot(net.minecraft.world.entity.player.Player player, int value) {
        INKSHADOW_LOCKED_SLOT.set(player, value);
    }

    public static int getInkShadowStacks(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_STACKS.get(player);
    }

    public static void setInkShadowStacks(net.minecraft.world.entity.player.Player player, int value) {
        INKSHADOW_STACKS.set(player, Math.max(0, value));
    }

    /** @deprecated 层数到期机制已停用（门对寿命即层数寿命），仅为旧存档兼容保留。 */
    @Deprecated
    public static long getInkShadowStacksExpire(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_STACKS_EXPIRE.get(player);
    }

    /** @deprecated 同 {@link #getInkShadowStacksExpire}。 */
    @Deprecated
    public static void setInkShadowStacksExpire(net.minecraft.world.entity.player.Player player, long value) {
        INKSHADOW_STACKS_EXPIRE.set(player, value);
    }

    public static String getInkShadowPairExpiries(net.minecraft.world.entity.player.Player player) {
        return INKSHADOW_PAIR_EXPIRIES.get(player);
    }

    public static void setInkShadowPairExpiries(net.minecraft.world.entity.player.Player player, String value) {
        INKSHADOW_PAIR_EXPIRIES.set(player, value == null ? "" : value);
    }

    public static long getMamushiForcedCooldownUntil(net.minecraft.world.entity.player.Player player) {
        return MAMUSHI_FORCED_COOLDOWN_UNTIL.get(player);
    }

    public static void setMamushiForcedCooldownUntil(net.minecraft.world.entity.player.Player player, long value) {
        MAMUSHI_FORCED_COOLDOWN_UNTIL.set(player, Math.max(0L, value));
    }

    /**
     * 怪力侦探立牌(sherry)「推理时间」**层数真值**(0..5)。
     *
     * <p><b>为什么必须进死亡保留名单</b>:用户要求「玩家**死亡不清**推理时间」——
     * 1.21.1 侧是 {@code AttachmentType.Builder#copyOnDeath()} 键;本线对应
     * {@link AstralData#onPlayerClone} 死亡分支白名单 **+** {@link DeathPreservedBonuses}
     * 第 4 槽位(立牌掉落触发的 {@code onUnequip → clearSignData} 会抢先清零,两层缺一不可,
     * 与 {@code mamushi_awakening} 同构)。层数的 HUD 显示走
     * {@code effect/SherryReasoningEffect} 的镜像效果(该效果在死亡时被清空,重生后由
     * {@code SherrySignItem#onCurioTick} 按本键重建)。
     *
     * <p>不 {@code .sync()}、不加入 {@code SYNCED_KEYS}:客户端 tooltip 的层数计数器读的是
     * **已同步的效果实例**(SherryReasoningEffect.getStacks),不读本键。
     */
    public static final AttachedDataKey<Integer> SHERRY_REASONING_LAYERS =
            register(AttachedDataKey.builder("sherry_reasoning_layers", Codec.INT, () -> 0).build());

    public static int getSherryReasoningLayers(net.minecraft.world.entity.player.Player player) {
        return SHERRY_REASONING_LAYERS.get(player);
    }

    public static void setSherryReasoningLayers(net.minecraft.world.entity.player.Player player, int value) {
        SHERRY_REASONING_LAYERS.set(player, Math.max(0, value));
    }

    /**
     * **已推理目标 UUID 集**(逗号分隔) —— 「侦探出击」被动「每个目标只提供 1 层」的唯一判据。
     *
     * <p>「攻击一个**新**目标」= 该 UUID 不在本集中;首次命中即登记,已登记的直接跳过(不再 +1 层)。
     * 写法与寿命都沿用 {@link #FLASHLIGHT_GRANTED_TARGETS} 的字符串集口径:**卸下立牌即清空**。
     * ⚠️ 层数 {@link #SHERRY_REASONING_LAYERS} 本身**跨死亡保留**({@code .copyOnDeath()} / 1.20.1 白名单),
     * 而本记录**有意不跨死亡**(不加 {@code .copyOnDeath()})—— 死亡属重置类事件,重生后同一目标可重新
     * 提供 1 层;口径与手电筒筹码一致(理由见 {@code SherrySignItem#MAX_TRACKED_TARGETS})。
     *
     * <p>不 {@code .sync()}:仅服务端判定,客户端不读。
     */
    public static final AttachedDataKey<String> SHERRY_REASONING_TARGETS =
            register(AttachedDataKey.builder("sherry_reasoning_targets", Codec.STRING, () -> "").build());

    public static String getSherryReasoningTargets(net.minecraft.world.entity.player.Player player) {
        return SHERRY_REASONING_TARGETS.get(player);
    }

    public static void setSherryReasoningTargets(net.minecraft.world.entity.player.Player player, String value) {
        SHERRY_REASONING_TARGETS.set(player, value == null ? "" : value);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  人偶师立牌(hanna,2026-09-21)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * 人偶师立牌(hanna)「人偶制作」**层数真值**(0..{@code HannaSignItem.MAX_CRAFT − 1} = 0..6;
     * 达到 7 时由立牌**归零并转为「人偶完成」**,故本键**永不为 7**)。
     *
     * <p>层数的 HUD 显示走 {@code effect/HannaDollCraftEffect} 的镜像效果(层数 = {@code amplifier + 1})。
     * <b>不 {@code .sync()}</b> —— 客户端 tooltip 的层数计数器读的是**已同步的效果实例**,不读本键。
     *
     * <p><b>不跨死亡保留</b>:技能原文未声明死亡保留 ⇒ 按"未声明即不保留"的既定口径处理
     * (照「剑气」「弱点识破」),故**不**进 {@code AstralData#onPlayerClone} 白名单、
     * 也**不**占 {@code DeathPreservedBonuses} 槽位。
     */
    public static final AttachedDataKey<Integer> HANNA_DOLL_CRAFT_LAYERS =
            register(AttachedDataKey.builder("hanna_doll_craft_layers", Codec.INT, () -> 0).build());

    /** 人偶师立牌(hanna)「人偶完成」状态(「人偶制作」满 7 层归零转换而来;卸下立牌时清除)。不 {@code .sync()}。 */
    public static final AttachedDataKey<Boolean> HANNA_DOLL_COMPLETE =
            register(AttachedDataKey.builder("hanna_doll_complete", Codec.BOOL, () -> false).build());

    /** 人偶师立牌(hanna)被动「幻想千金」的 1:00 触发冷却截止刻(绝对 gameTime;骰点 6 与路过共享)。仅服务端。 */
    public static final AttachedDataKey<Long> HANNA_FANTASY_COOLDOWN_END =
            register(AttachedDataKey.builder("hanna_fantasy_cooldown_end", Codec.LONG, () -> 0L).build());

    /** 人偶师立牌(hanna)被动「挚友祝福」的 1:00 触发冷却截止刻(与「幻想千金」各自独立)。仅服务端。 */
    public static final AttachedDataKey<Long> HANNA_BLESSING_COOLDOWN_END =
            register(AttachedDataKey.builder("hanna_blessing_cooldown_end", Codec.LONG, () -> 0L).build());

    public static int getHannaDollCraftLayers(net.minecraft.world.entity.player.Player player) {
        return HANNA_DOLL_CRAFT_LAYERS.get(player);
    }

    public static void setHannaDollCraftLayers(net.minecraft.world.entity.player.Player player, int value) {
        HANNA_DOLL_CRAFT_LAYERS.set(player, Math.max(0, value));
    }

    public static boolean getHannaDollComplete(net.minecraft.world.entity.player.Player player) {
        return HANNA_DOLL_COMPLETE.get(player);
    }

    public static void setHannaDollComplete(net.minecraft.world.entity.player.Player player, boolean value) {
        HANNA_DOLL_COMPLETE.set(player, value);
    }

    public static long getHannaFantasyCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return HANNA_FANTASY_COOLDOWN_END.get(player);
    }

    public static void setHannaFantasyCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        HANNA_FANTASY_COOLDOWN_END.set(player, Math.max(0L, value));
    }

    public static long getHannaBlessingCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return HANNA_BLESSING_COOLDOWN_END.get(player);
    }

    public static void setHannaBlessingCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        HANNA_BLESSING_COOLDOWN_END.set(player, Math.max(0L, value));
    }

    /**
     * 「飞星」筹码(紫色飞星 / 金色飞星)的 **共享**触发冷却截止刻(绝对 gameTime)。
     * <p>用户裁决:两枚筹码同时装备时共用同一计时器 ⇒ 只此一键。该计时器**不创建任何效果**,
     * 仅在 tooltip 中显示剩余秒数。仅服务端。
     */
    public static final AttachedDataKey<Long> SHOOTING_STAR_COOLDOWN_END =
            register(AttachedDataKey.builder("shooting_star_cooldown_end", Codec.LONG, () -> 0L).build());

    public static long getShootingStarCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return SHOOTING_STAR_COOLDOWN_END.get(player);
    }

    public static void setShootingStarCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        SHOOTING_STAR_COOLDOWN_END.set(player, Math.max(0L, value));
    }

    /**
     * 机械师立牌 megas 被动「物资补充」的下一次发放基准刻（绝对 gameTime，long）。
     *
     * <p>手牌 &lt; 6 张时每 1:00（1200 tick）自动获得 1 张随机卡牌；本键记录「下一次允许发放」的
     * 绝对刻，由 {@code MegasSignItem#onCurioTick} 每 tick 判定到期并推进。仅服务端使用，
     * <b>不 sync</b>（客户端无需预检，tooltip 不读它）。
     */
    public static final AttachedDataKey<Long> MEGAS_RESUPPLY_NEXT_TICK =
            register(AttachedDataKey.builder("megas_resupply_next_tick", Codec.LONG, () -> 0L).build());

    public static long getMegasResupplyNextTick(net.minecraft.world.entity.player.Player player) {
        return MEGAS_RESUPPLY_NEXT_TICK.get(player);
    }

    public static void setMegasResupplyNextTick(net.minecraft.world.entity.player.Player player, long value) {
        MEGAS_RESUPPLY_NEXT_TICK.set(player, Math.max(0L, value));
    }

    /** synced 键快照发送(登录/重生/切维度时)。 */
    public static void sendSyncSnapshot(ServerPlayer player) {
        com.merlinkitsune.astral_dice.network.ModNetwork.syncSnapshot(player, syncedKeys());
    }

    static List<AttachedDataKey<?>> syncedKeys() {
        if (SYNCED_KEYS.isEmpty()) {
            SYNCED_KEYS.add(PLAYER_STARLIGHT);
            SYNCED_KEYS.add(COMBAT_POWER_SNAPSHOT);
            SYNCED_KEYS.add(DAMAGE_EFFECT_BONUS);
            SYNCED_KEYS.add(EFFECT_CARD_PLAY_COUNT);
            SYNCED_KEYS.add(EFFECT_CARD_BONUS_PLAYS);
            SYNCED_KEYS.add(LIVING_PAGE_CYCLE_BONUS);
            SYNCED_KEYS.add(FU_CARD_CYCLE_BONUS);
            SYNCED_KEYS.add(EFFECT_CARD_COOLDOWN_END);
            SYNCED_KEYS.add(HEALING_POINTS);
            SYNCED_KEYS.add(KOMACHI_DAMAGE_BONUS);
            SYNCED_KEYS.add(KOMACHI_USE_COUNT);
            SYNCED_KEYS.add(MAGIC_TOME_USE_COUNT);
            SYNCED_KEYS.add(SIGN_ACTIVE_COOLDOWN_END);
            SYNCED_KEYS.add(SIGN_READY_TYPE);
            SYNCED_KEYS.add(SIGN_READY_EXPIRE);
            SYNCED_KEYS.add(ENDER_DIE_TOTEM_COOLDOWN_END);
            SYNCED_KEYS.add(CURSED_SWORD_BONUS);
            SYNCED_KEYS.add(CANDY_CHIP_PLAY_BONUS);
            SYNCED_KEYS.add(SATELLITE_PLAY_BONUS);
            SYNCED_KEYS.add(SATELLITE_PLAY_BONUS_COOLDOWN_END);
            SYNCED_KEYS.add(NANCY_LU_ACTIVE_BONUS);
            SYNCED_KEYS.add(NANCY_LU_HIDDEN_UNTIL);
            SYNCED_KEYS.add(FEN_RECHARGE);
            SYNCED_KEYS.add(EMPOWER_DECAY_AT);
            SYNCED_KEYS.add(AIRBAG_COOLDOWN_END);
            SYNCED_KEYS.add(RAILGUN_COOLDOWN_END);
            SYNCED_KEYS.add(RIN_PAGES);
            SYNCED_KEYS.add(PANDAMAN_MAX_HEALTH_BONUS);
            SYNCED_KEYS.add(NANCY_LU_PASSIVE_TYPE);
            // 蛟龙立牌(mamushi):仅觉醒层数需客户端可见(tooltip 计数行);另两键纯服务端
            SYNCED_KEYS.add(MAMUSHI_AWAKENING);
            // 卡牌商店:二级转账冷却(客户端 Jade 悬浮框读补货倒计时,必须同步)
            SYNCED_KEYS.add(SHOP_TRANSFER_COOLDOWN_END);
            SYNCED_KEYS.add(com.merlinkitsune.astral_dice.shop.ChipShopState.CHIP_SHOP_STATE);
            // 抽奖盒:购买后冷却(客户端 Jade 悬浮框读可进入倒计时,必须同步)
            SYNCED_KEYS.add(EVENT_DRAWER_COOLDOWN_UNTIL);
            // 垃圾桶立牌(z3000):叠层与击杀进度在 tooltip 上显示,必须同步
            SYNCED_KEYS.add(Z3000_ATTACK_STACKS);
            SYNCED_KEYS.add(Z3000_HEALTHY_KILLS);
            // 金鲤立牌(souri):金鳞层数需客户端可见(tooltip 计数行);觉醒仅服务端口径,一并同步
            SYNCED_KEYS.add(SOURI_GOLD_SCALES);
            SYNCED_KEYS.add(SOURI_AWAKENING);
            SYNCED_KEYS.add(CHIP_DISCOUNT_AMOUNT);
            SYNCED_KEYS.add(CHIP_DISCOUNT_UNTIL);
        }
        return SYNCED_KEYS;
    }

    public static long getRenShieldLastSeenTick(net.minecraft.world.entity.player.Player player) {
        return REN_SHIELD_LAST_SEEN_TICK.get(player);
    }

    public static void setRenShieldLastSeenTick(net.minecraft.world.entity.player.Player player, long value) {
        REN_SHIELD_LAST_SEEN_TICK.set(player, Math.max(0L, value));
    }

    public static float getRenShieldBaselineAbsorption(net.minecraft.world.entity.player.Player player) {
        return REN_SHIELD_BASELINE_ABSORPTION.get(player);
    }

    public static void setRenShieldBaselineAbsorption(net.minecraft.world.entity.player.Player player, float value) {
        REN_SHIELD_BASELINE_ABSORPTION.set(player, Math.max(0.0F, value));
    }

    public static boolean isRenShieldOwnResistance(net.minecraft.world.entity.player.Player player) {
        return REN_SHIELD_OWN_RESISTANCE.get(player);
    }

    public static void setRenShieldOwnResistance(net.minecraft.world.entity.player.Player player, boolean value) {
        REN_SHIELD_OWN_RESISTANCE.set(player, value);
    }

    public static int getRenCounterCharges(net.minecraft.world.entity.player.Player player) {
        return REN_COUNTER_CHARGES.get(player);
    }

    public static void setRenCounterCharges(net.minecraft.world.entity.player.Player player, int value) {
        REN_COUNTER_CHARGES.set(player, Math.max(0, value));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 垃圾桶立牌(z3000):攻击叠层 / 最大生命≥20 击杀进度 / 上次冷却缩短时刻
    // ═══════════════════════════════════════════════════════════════════════════

    public static final AttachedDataKey<Integer> Z3000_ATTACK_STACKS =
            register(AttachedDataKey.builder("z3000_attack_stacks", Codec.INT, () -> 0).sync().build());

    public static int getZ3000AttackStacks(net.minecraft.world.entity.player.Player player) {
        return Z3000_ATTACK_STACKS.get(player);
    }

    public static void setZ3000AttackStacks(net.minecraft.world.entity.player.Player player, int value) {
        Z3000_ATTACK_STACKS.set(player, Math.max(0, value));
    }

    public static final AttachedDataKey<Integer> Z3000_HEALTHY_KILLS =
            register(AttachedDataKey.builder("z3000_healthy_kills", Codec.INT, () -> 0).sync().build());

    public static int getZ3000HealthyKills(net.minecraft.world.entity.player.Player player) {
        return Z3000_HEALTHY_KILLS.get(player);
    }

    public static void setZ3000HealthyKills(net.minecraft.world.entity.player.Player player, int value) {
        Z3000_HEALTHY_KILLS.set(player, Math.max(0, value));
    }

    public static final AttachedDataKey<Long> Z3000_LAST_COOLDOWN_REDUCTION =
            register(AttachedDataKey.builder("z3000_last_cooldown_reduction", Codec.LONG, () -> 0L).build());

    public static long getZ3000LastCooldownReduction(net.minecraft.world.entity.player.Player player) {
        return Z3000_LAST_COOLDOWN_REDUCTION.get(player);
    }

    public static void setZ3000LastCooldownReduction(net.minecraft.world.entity.player.Player player, long value) {
        Z3000_LAST_COOLDOWN_REDUCTION.set(player, Math.max(0L, value));
    }
    // ═══════════════════════════════════════════════════════════════════════════
    // 风水师立牌(zhao)+ 两张符卡(fu_card / huo_card)
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * 「白泽赐福」状态机**真值**:是否处于生效期(附件与效果实例两处一致,由玩家级 tick 维持)。
     *
     * <p>与 1.21.1 侧同名同型(规格 §9.1 冻结名)。仅服务端使用(可见载体是效果实例,客户端由原生效果同步),
     * 故不 {@code .sync()}、不加入 {@code SYNCED_KEYS}。
     */
    public static final AttachedDataKey<Boolean> ZHAO_BLESSING_ACTIVE =
            register(AttachedDataKey.builder("zhao_blessing_active", Codec.BOOL, () -> false).build());

    public static boolean isZhaoBlessingActive(net.minecraft.world.entity.player.Player player) {
        return ZHAO_BLESSING_ACTIVE.get(player);
    }

    public static void setZhaoBlessingActive(net.minecraft.world.entity.player.Player player, boolean value) {
        ZHAO_BLESSING_ACTIVE.set(player, value);
    }

    /**
     * 「白泽赐福」的 **2 分钟倒计时是否已启动**(2026-09-27 用户裁决新增)。
     *
     * <p><b>需求</b>:白泽赐福/降神不再绑定骰神赐福;改为固定时长 <b>2:00</b>,但**计时必须等
     * 「被施加者实施一次合格的近战攻击」之后才启动** —— 施加瞬间效果**立即生效**(溢出治疗转攻击力等
     * 全部照常)，只是**还没开始倒计时**。
     *
     * <p><b>为什么单独用本键而不是读效果剩余时长</b>:未启动期间效果的时长被写成
     * {@code -1}(原版 {@code isInfiniteDuration()} 的判据，见 {@code MobEffectInstance}：
     * 该值下 {@code tickDownDuration} 直接跳过 ⇒ 永不走动)，而"已启动但刚好被 tick 走到 0"也会是
     * 0/负数 —— 两种状态在时长字段上无法区分，故必须有一个显式真值。
     *
     * <p>写入时机:施加时置 {@code false}；被施加者首次满足条件(主手近战武器 + 目标是骰神赐福合法目标)
     * 的近战攻击那一刻置 {@code true}，并**只置一次**(之后不再重置 ⇒ 计时不因再次攻击而回满)。
     * 仅服务端使用,故不 {@code .sync()}(与 1.21.1 侧同名同型)。
     */
    public static final AttachedDataKey<Boolean> ZHAO_BLESSING_TIMER_STARTED =
            register(AttachedDataKey.builder("zhao_blessing_timer_started", Codec.BOOL, () -> false).build());

    public static boolean isZhaoBlessingTimerStarted(net.minecraft.world.entity.player.Player player) {
        return ZHAO_BLESSING_TIMER_STARTED.get(player);
    }

    public static void setZhaoBlessingTimerStarted(net.minecraft.world.entity.player.Player player, boolean value) {
        ZHAO_BLESSING_TIMER_STARTED.set(player, value);
    }

    /**
     * 「白泽赐福」的时序计数器:**仍需跳过的「骰神赐福结束」次数**(0 或 1)。
     *
     * <p>两种分支(与 1.21.1 逐条等价,规格 §4.5):
     * <ul>
     *   <li>施放时<b>不在</b>骰神赐福中 ⇒ 写 0 ⇒ **下一次**赐福结束即移除「白泽赐福」;</li>
     *   <li>施放时<b>已在</b>骰神赐福中 ⇒ 写 1 ⇒ **跳过当前这次**赐福结束,下一次赐福结束后移除。</li>
     * </ul>
     * 仅由玩家级 tick 的下降沿消费({@code ZhaoSignItem#tickBlessing});仅服务端使用,故不 {@code .sync()}。
     */
    public static final AttachedDataKey<Integer> ZHAO_BLESSING_SKIP_CYCLES =
            register(AttachedDataKey.builder("zhao_blessing_skip_cycles", Codec.INT, () -> 0).build());

    public static int getZhaoBlessingSkipCycles(net.minecraft.world.entity.player.Player player) {
        return ZHAO_BLESSING_SKIP_CYCLES.get(player);
    }

    public static void setZhaoBlessingSkipCycles(net.minecraft.world.entity.player.Player player, int value) {
        ZHAO_BLESSING_SKIP_CYCLES.set(player, Math.max(0, value));
    }

    /**
     * 上一拍的「骰神赐福存在性」(下降沿检测的**基准**;仅服务端,每 tick 读取)。
     *
     * <p>不 {@code .sync()}:同步会让每 tick 都写包(同口径先例见下方 {@code zhao_prev_blessing})。
     */
    public static final AttachedDataKey<Boolean> ZHAO_PREV_BLESSING =
            register(AttachedDataKey.builder("zhao_prev_blessing", Codec.BOOL, () -> false).build());

    public static boolean isZhaoPrevBlessing(net.minecraft.world.entity.player.Player player) {
        return ZHAO_PREV_BLESSING.get(player);
    }

    public static void setZhaoPrevBlessing(net.minecraft.world.entity.player.Player player, boolean value) {
        ZHAO_PREV_BLESSING.set(player, value);
    }

    /**
     * 风水师立牌「白泽赐福」期间**溢出治疗等量转化的攻击力加成**(整数部分)。
     *
     * <p>写入方 = {@code item/sign/ZhaoSignItem#onLivingHeal} 经 {@link #addZhaoOverflowBonus}(整数化 +
     * 余数留档,禁止无声丢数);读取方 = {@code combat/DiceCombatModifiers} 的攻击力修饰器;
     * **唯一回收动作** = {@link #clearZhaoOverflowBonus}(整数 + 余数一并归零,幂等)。
     * 仅服务端使用,故不 {@code .sync()}(与 1.21.1 侧同名同型)。
     */
    public static final AttachedDataKey<Integer> ZHAO_OVERFLOW_BONUS =
            register(AttachedDataKey.builder("zhao_overflow_bonus", Codec.INT, () -> 0).build());

    /** 溢出治疗取整后的**余数累加器**(< 1 的尾数;见 {@link #ZHAO_OVERFLOW_BONUS}) */
    public static final AttachedDataKey<Float> ZHAO_OVERFLOW_REMAINDER =
            register(AttachedDataKey.builder("zhao_overflow_remainder", Codec.FLOAT, () -> 0.0F).build());

    public static int getZhaoOverflowBonus(net.minecraft.world.entity.player.Player player) {
        return ZHAO_OVERFLOW_BONUS.get(player);
    }

    public static void setZhaoOverflowBonus(net.minecraft.world.entity.player.Player player, int value) {
        ZHAO_OVERFLOW_BONUS.set(player, Math.max(0, value));
    }

    public static float getZhaoOverflowRemainder(net.minecraft.world.entity.player.Player player) {
        return ZHAO_OVERFLOW_REMAINDER.get(player);
    }

    public static void setZhaoOverflowRemainder(net.minecraft.world.entity.player.Player player, float value) {
        ZHAO_OVERFLOW_REMAINDER.set(player, Math.max(0.0F, value));
    }

    /**
     * 把一次**溢出治疗量**累加进攻击力加成:整数部分进 {@link #ZHAO_OVERFLOW_BONUS},
     * 小数部分留在 {@link #ZHAO_OVERFLOW_REMAINDER}(下一次溢出可能与余数凑成新的整数点)
     * —— 规格 §5.2「禁止无声丢数」的选项一(余数也存进附件),与 1.21.1 逐字同形。
     */
    public static void addZhaoOverflowBonus(net.minecraft.world.entity.player.Player player, float overflow) {
        if (overflow <= 0.0F) return;
        float total = getZhaoOverflowRemainder(player) + overflow;
        int whole = (int) Math.floor(total);
        setZhaoOverflowRemainder(player, total - whole);
        if (whole > 0) {
            setZhaoOverflowBonus(player, getZhaoOverflowBonus(player) + whole);
        }
    }

    /** 溢出加成的**唯一回收动作**(整数 + 余数一并归零;幂等) */
    public static void clearZhaoOverflowBonus(net.minecraft.world.entity.player.Player player) {
        setZhaoOverflowBonus(player, 0);
        setZhaoOverflowRemainder(player, 0.0F);
    }

    /**
     * 「厄运」(符卡-祸 的镜像效果)下一次周期伤害的**绝对结算刻**(gameTime;0 = 未起算)。
     *
     * <p><b>计时器与结算分离</b>:该键只在「持有张数 0 → &gt;0」时起算一次,此后**只由结算推进**
     * (每次结算后 += 2:00),持卡张数的增减**一律不写本键** ⇒ 张数变化不会重置/推迟计时器,
     * 而每次结算造成的伤害取「**结算时刻**的当前张数」。仅服务端使用,故不 {@code .sync()}。
     */
    public static final AttachedDataKey<Long> HUO_CARD_NEXT_DAMAGE_TICK =
            register(AttachedDataKey.builder("huo_card_next_damage_tick", Codec.LONG, () -> 0L).build());

    public static long getHuoCardNextDamageTick(net.minecraft.world.entity.player.Player player) {
        return HUO_CARD_NEXT_DAMAGE_TICK.get(player);
    }

    public static void setHuoCardNextDamageTick(net.minecraft.world.entity.player.Player player, long value) {
        HUO_CARD_NEXT_DAMAGE_TICK.set(player, Math.max(0L, value));
    }

    /**
     * 「符卡-福」本出牌周期累计的出牌数加成(0,1,2,…):**每打出一次 +1**(可累计,不是"每轮一次"的开关)。
     *
     * <p>与活体书页的 {@link #LIVING_PAGE_CYCLE_BONUS} 同级、同址清理:
     * 计入 {@code EffectCardPeriod#getMaxAllowed} 的 extra(受 {@code min(9, 1+extra)} 全局封顶),
     * 由 {@code EffectCardPeriod#clearRoundBonuses} 在周期归零时清除。
     *
     * <p><b>必须同步</b>:客户端预检 {@code BaseEffectCardItem#isBlockedOnClient} →
     * {@code EffectCardPeriod#isBurstFull} → {@code getMaxAllowed} 会在客户端读本键;
     * 不同步会让客户端按较低的上限误判"本轮已打满"(与 {@code living_page_cycle_bonus} 的处理一致)。
     */
    public static final AttachedDataKey<Integer> FU_CARD_CYCLE_BONUS =
            register(AttachedDataKey.builder("fu_card_cycle_bonus", Codec.INT, () -> 0).sync().build());

    public static int getFuCardCycleBonus(net.minecraft.world.entity.player.Player player) {
        return FU_CARD_CYCLE_BONUS.get(player);
    }

    // 计数器只增不减(归零由周期清理负责),此处仅钳制非负
    public static void setFuCardCycleBonus(net.minecraft.world.entity.player.Player player, int value) {
        FU_CARD_CYCLE_BONUS.set(player, Math.max(0, value));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // 教主立牌(teru):主动「降神」+ 被动「狐光」(2026-09-27)
    //
    // 与 1.21.1 侧**同名同型、同语义**(先例见上方「白泽赐福」段):真值全部在**被指定目标**身上,
    // 施法者侧只有「狐光层数」「当前目标指针」「攻击加成镜像缓存」三个派生/持有值。
    // 全部键仅服务端使用(可见载体是效果实例,客户端由原生效果同步)⇒ 一律不 {@code .sync()}、
    // 不加入 {@link #SYNCED_KEYS}。
    // ⚠️ {@code teru_huguang_layers} 与 {@code teru_equip_watermark} 需**跨死亡保留**,1.20.1 侧
    // 没有 {@code copyOnDeath()}:必须加入 {@code component/AstralData#onPlayerClone} 死亡分支的白名单
    // (对应 1.21.1 的 {@code .copyOnDeath()})。
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * 降神**施加者**的 UUID(挂在被指定目标身上)= 降神是否生效的**唯一真值**(非空即生效中)。
     * 目标死亡/登出/重登一律走 {@code TeruSignItem#endDescent} 收敛。
     */
    public static final AttachedDataKey<Optional<UUID>> TERU_DESCENT_CASTER =
            register(AttachedDataKey.builder("teru_descent_caster",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getTeruDescentCaster(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_CASTER.get(player);
    }

    public static void setTeruDescentCaster(net.minecraft.world.entity.player.Player player, Optional<UUID> value) {
        TERU_DESCENT_CASTER.set(player, value);
    }

    /** 降神给施法者的攻击力加成快照 = ⌊目标攻击力 × 50%⌋(施法瞬间锁定) */
    public static final AttachedDataKey<Integer> TERU_DESCENT_ATK_BONUS =
            register(AttachedDataKey.builder("teru_descent_atk_bonus", Codec.INT, () -> 0).build());

    public static int getTeruDescentAtkBonus(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_ATK_BONUS.get(player);
    }

    public static void setTeruDescentAtkBonus(net.minecraft.world.entity.player.Player player, int value) {
        TERU_DESCENT_ATK_BONUS.set(player, Math.max(0, value));
    }

    /** 降神给施法者的防御力加成快照 = ⌊目标防御力 × 50%⌋(消费点 = setDefenseArmorBonus,1 防御 = 2 护甲) */
    public static final AttachedDataKey<Integer> TERU_DESCENT_DEF_BONUS =
            register(AttachedDataKey.builder("teru_descent_def_bonus", Codec.INT, () -> 0).build());

    public static int getTeruDescentDefBonus(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_DEF_BONUS.get(player);
    }

    public static void setTeruDescentDefBonus(net.minecraft.world.entity.player.Player player, int value) {
        TERU_DESCENT_DEF_BONUS.set(player, Math.max(0, value));
    }

    /**
     * **狐光攻击基数** {@code B = 施加时的施法者攻击力(基础) + ⌊目标攻击力 × 50%⌋}（= 施法者「获得目标 50% 加成后」的快照攻击力;施法瞬间快照）。
     * 目标攻击新目标时的额外攻击 = {@code B + 消耗 1 层后剩余狐光层数}(计入骰战攻击力)。
     */
    public static final AttachedDataKey<Integer> TERU_DESCENT_ATTACK_BASE =
            register(AttachedDataKey.builder("teru_descent_attack_base", Codec.INT, () -> 0).build());

    public static int getTeruDescentAttackBase(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_ATTACK_BASE.get(player);
    }

    public static void setTeruDescentAttackBase(net.minecraft.world.entity.player.Player player, int value) {
        TERU_DESCENT_ATTACK_BASE.set(player, Math.max(0, value));
    }

    /** 降神待跳过的骰神赐福结束次数(0/1;语义与 {@link #ZHAO_BLESSING_SKIP_CYCLES} 逐字相同) */
    public static final AttachedDataKey<Integer> TERU_DESCENT_SKIP_CYCLES =
            register(AttachedDataKey.builder("teru_descent_skip_cycles", Codec.INT, () -> 0).build());

    public static int getTeruDescentSkipCycles(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_SKIP_CYCLES.get(player);
    }

    public static void setTeruDescentSkipCycles(net.minecraft.world.entity.player.Player player, int value) {
        TERU_DESCENT_SKIP_CYCLES.set(player, Math.max(0, value));
    }

    /** 上一 tick 被指定目标是否处于骰神赐福(下降沿检测专用;仅服务端,每 tick 读写) */
    public static final AttachedDataKey<Boolean> TERU_PREV_BLESSING =
            register(AttachedDataKey.builder("teru_prev_blessing", Codec.BOOL, () -> false).build());

    public static boolean isTeruPrevBlessing(net.minecraft.world.entity.player.Player player) {
        return TERU_PREV_BLESSING.get(player);
    }

    public static void setTeruPrevBlessing(net.minecraft.world.entity.player.Player player, boolean value) {
        TERU_PREV_BLESSING.set(player, value);
    }

    /**
     * 「降神」的 **2 分钟倒计时是否已启动**(2026-09-27 用户裁决新增;挂在**被指定目标**身上)。
     *
     * <p>语义与 {@link #ZHAO_BLESSING_TIMER_STARTED} 逐字相同(同一批裁决):效果施加瞬间即生效,
     * 但倒计时必须等**被施加者首次实施合格近战攻击**后才启动，且**只启动一次**。
     * 仅服务端使用,故不 {@code .sync()}。
     */
    public static final AttachedDataKey<Boolean> TERU_DESCENT_TIMER_STARTED =
            register(AttachedDataKey.builder("teru_descent_timer_started", Codec.BOOL, () -> false).build());

    public static boolean isTeruDescentTimerStarted(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_TIMER_STARTED.get(player);
    }

    public static void setTeruDescentTimerStarted(net.minecraft.world.entity.player.Player player, boolean value) {
        TERU_DESCENT_TIMER_STARTED.set(player, value);
    }

    /** 本次降神期间已被该目标攻击过的目标 UUID 集(逗号分隔;效果结束时清空) */
    public static final AttachedDataKey<String> TERU_DESCENT_NEW_TARGETS =
            register(AttachedDataKey.builder("teru_descent_new_targets", Codec.STRING, () -> "").build());

    public static String getTeruDescentNewTargets(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_NEW_TARGETS.get(player);
    }

    public static void setTeruDescentNewTargets(net.minecraft.world.entity.player.Player player, String value) {
        TERU_DESCENT_NEW_TARGETS.set(player, value == null ? "" : value);
    }

    /**
     * 狐光层数(0..{@code TeruSignItem.MAX_HUGUANG} = 20;持有者 = 施法者自身)。
     * **跨死亡保留** ⇒ 必须进 {@code AstralData#onPlayerClone} 死亡白名单。
     */
    public static final AttachedDataKey<Integer> TERU_HUGUANG_LAYERS =
            register(AttachedDataKey.builder("teru_huguang_layers", Codec.INT, () -> 0).copyOnDeath().build());

    public static int getTeruHuguangLayers(net.minecraft.world.entity.player.Player player) {
        return TERU_HUGUANG_LAYERS.get(player);
    }

    public static void setTeruHuguangLayers(net.minecraft.world.entity.player.Player player, int value) {
        TERU_HUGUANG_LAYERS.set(player, Math.max(0, value));
    }

    /** 施法者侧当前降神目标指针(拒绝重复施放的判据;失效可由玩家级 tick 扫描在线玩家自愈重建) */
    public static final AttachedDataKey<Optional<UUID>> TERU_DESCENT_TARGET =
            register(AttachedDataKey.builder("teru_descent_target",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getTeruDescentTarget(net.minecraft.world.entity.player.Player player) {
        return TERU_DESCENT_TARGET.get(player);
    }

    public static void setTeruDescentTarget(net.minecraft.world.entity.player.Player player, Optional<UUID> value) {
        TERU_DESCENT_TARGET.set(player, value);
    }

    /** 施法者侧攻击力加成**镜像缓存**(每 tick 由目标记录派生写入;攻击修饰器唯一读取方) */
    public static final AttachedDataKey<Integer> TERU_ATK_BONUS_CACHE =
            register(AttachedDataKey.builder("teru_atk_bonus_cache", Codec.INT, () -> 0).build());

    public static int getTeruAtkBonusCache(net.minecraft.world.entity.player.Player player) {
        return TERU_ATK_BONUS_CACHE.get(player);
    }

    public static void setTeruAtkBonusCache(net.minecraft.world.entity.player.Player player, int value) {
        TERU_ATK_BONUS_CACHE.set(player, Math.max(0, value));
    }

    /**
     * **装备计层防刷水位**(挂在行为者身上):`类型=历史最大同时装备张数;…`(只升不降)。
     *
     * <p>为什么去重落在玩家侧:{@code screen/CardInventoryMenu#saveToDice} 只把卡牌写成
     * {@code AppliedStone(type, uses)} 并销毁物品栈,卸除时由 {@code loadFromDice} 经
     * {@code CardRegistry.typeToItem} **重建全新 ItemStack** ⇒ 任何物品级标记都会被抹掉。
     * **跨死亡保留**(否则"死一次再装备一次"可刷层)⇒ 同样进 {@code AstralData#onPlayerClone} 白名单。
     */
    public static final AttachedDataKey<String> TERU_EQUIP_WATERMARK =
            register(AttachedDataKey.builder("teru_equip_watermark", Codec.STRING, () -> "").copyOnDeath().build());

    public static String getTeruEquipWatermark(net.minecraft.world.entity.player.Player player) {
        return TERU_EQUIP_WATERMARK.get(player);
    }

    public static void setTeruEquipWatermark(net.minecraft.world.entity.player.Player player, String value) {
        TERU_EQUIP_WATERMARK.set(player, value == null ? "" : value);
    }

    // ===== 卡牌商店(1.20.1 移植,对应 forge-1.20.1 同名键;纯增量追加,不改既有键) =====

    // 卡牌商店「商店大酬宾」窗口的结束时刻(玩家级;0 = 未生效)。仅服务端使用(开店抽池时读一次),
    // 故**不 .sync()、不加入 SYNCED_KEYS**。
    public static final AttachedDataKey<Long> SHOP_PROMOTION_UNTIL =
            register(AttachedDataKey.builder("shop_promotion_until", Codec.LONG, () -> 0L).copyOnDeath().build());

    public static long getShopPromotionUntil(Player player) {
        return SHOP_PROMOTION_UNTIL.get(player);
    }

    public static void setShopPromotionUntil(Player player, long value) {
        SHOP_PROMOTION_UNTIL.set(player, value);
    }

    // 卡牌商店「二级转账」的玩家级冷却结束时刻(gameTime;0 = 无冷却)。
    // 客户端除菜单 DataSlot 外,还要在 **Jade 悬浮框**显示「补货倒计时」(方块无 BlockEntity ⇒
    // 1.20.1 的 Jade 不收服务端数据,只能读同步值)⇒ 本条 **.sync()** 并进 SYNCED_KEYS
    // (登录/重生/切维度时补发快照)。只同步一个 long,开销可忽略。
    public static final AttachedDataKey<Long> SHOP_TRANSFER_COOLDOWN_END =
            register(AttachedDataKey.builder("shop_transfer_cooldown_end", Codec.LONG, () -> 0L).sync().copyOnDeath().build());

    public static long getShopTransferCooldownEnd(Player player) {
        return SHOP_TRANSFER_COOLDOWN_END.get(player);
    }

    public static void setShopTransferCooldownEnd(Player player, long value) {
        SHOP_TRANSFER_COOLDOWN_END.set(player, value);
    }

    // 卡牌商店「本轮已经转账过」:买牌 / 星光兑换不锁转账,只有本轮真的转过账才锁,到点换架时清零。
    // 只服务端权威 + 菜单 DataSlot[9] 同步 ⇒ **不** .sync()、不进 SYNCED_KEYS。
    public static final AttachedDataKey<Boolean> SHOP_TRANSFER_USED =
            register(AttachedDataKey.builder("shop_transfer_used", Codec.BOOL, () -> Boolean.FALSE).copyOnDeath().build());

    public static boolean isShopTransferUsed(Player player) {
        return SHOP_TRANSFER_USED.get(player);
    }

    public static void setShopTransferUsed(Player player, boolean value) {
        SHOP_TRANSFER_USED.set(player, value);
    }

    // 卡牌商店:货架存档。货架随玩家存档持久化,只有「沙漏归 0」那一刻(shop/CardShopCycleTicker)
    // 或大酬宾事件才会重抽覆写,开店只读(shop/CardShopShelf)。仅服务端使用,不同步客户端
    // ⇒ 不 .sync()、不加入 SYNCED_KEYS。
    public static final AttachedDataKey<CardShopShelf> SHOP_SHELF =
            register(AttachedDataKey.builder("shop_shelf", CardShopShelf.CODEC, () -> CardShopShelf.EMPTY).copyOnDeath().build());

    // 魔渊幼体立牌(sykes)被动:上次给目标施「渊蚀印记」的游戏时刻(10 秒冷却 = 200 tick)。
    // P0(neoforge-1.21.1)写的是 Entity#getPersistentData()(Forge/NeoForge 补丁,fabric 没有该 API)
    // ⇒ 本线改用持久附件承载同一语义:服务端权威、跨死亡/重登保留、默认 0 = 从未施印。
    // 只有服务端读写(客户端不需要它画任何东西)⇒ 不 .sync()、不进 SYNCED_KEYS。
    public static final AttachedDataKey<Long> ABYSS_MARK_LAST_APPLY =
            register(AttachedDataKey.builder("abyss_mark_last_apply", Codec.LONG, () -> 0L).build());

    public static long getAbyssMarkLastApplyTick(Player player) {
        return ABYSS_MARK_LAST_APPLY.get(player);
    }

    public static void setAbyssMarkLastApplyTick(Player player, long value) {
        ABYSS_MARK_LAST_APPLY.set(player, value);
    }

    private ModAttachments() {
    }
}
