package com.merlinkitsune.astral_dice.component;

import com.merlinkitsune.astral_dice.item.sign.SignReequipState;
import com.merlinkitsune.astral_dice.item.sign.HiroRevival;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.CombatPowerSnapshot;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.shop.CardShopShelf;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * 玩家附件注册中心(1.20.1 Forge 移植版):常量名与静态包装器签名与 1.21 分支保持一致,
 * 内部由 {@link AttachedDataKey}(AstralData Capability / ForgeData)承载,
 * synced 键经 {@link com.merlinkitsune.astral_dice.network.ModNetwork} 同步到客户端。
 */
public class ModAttachments {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModAttachments.class);

    /** 需要客户端同步的键(登录/重生/切维度时发送完整快照)。 */
    private static final List<AttachedDataKey<?>> SYNCED_KEYS = new ArrayList<>();

    private static <T> AttachedDataKey<T> register(AttachedDataKey<T> key) {
        return key;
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

    static final AttachedDataKey<Integer> CHIP_RESEARCH =
            register(AttachedDataKey.builder("chip_research", Codec.INT, () -> 0).sync().build());

    public static int chipResearch(Player player) {
        return CHIP_RESEARCH.get(player);
    }

    public static void setChipResearch(ServerPlayer player, int mask) {
        CHIP_RESEARCH.set(player, mask);
    }

    static final AttachedDataKey<Integer> PACK_RESEARCH =
            register(AttachedDataKey.builder("pack_research", Codec.INT, () -> 0).sync().build());

    public static int packResearch(Player player) {
        return PACK_RESEARCH.get(player);
    }

    public static void setPackResearch(ServerPlayer player, int mask) {
        PACK_RESEARCH.set(player, mask);
    }

    static final AttachedDataKey<String> PACK_VALUES =
            register(AttachedDataKey.builder("pack_values", Codec.STRING, () -> "").sync().build());

    public static String packValues(Player player) {
        return PACK_VALUES.get(player);
    }

    public static void setPackValues(ServerPlayer player, String mask) {
        PACK_VALUES.set(player, mask);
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
        return getEffectCardBonusPlays((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getEffectCardBonusPlays(net.minecraft.world.entity.LivingEntity player) {
        return EFFECT_CARD_BONUS_PLAYS.get(player);
    }

    public static void setEffectCardBonusPlays(net.minecraft.world.entity.player.Player player, int value) {
        setEffectCardBonusPlays((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setEffectCardBonusPlays(net.minecraft.world.entity.LivingEntity player, int value) {
        EFFECT_CARD_BONUS_PLAYS.set(player, Math.max(0, value));
    }

    // 活体书页(effect_card_living_page):本周期活体书页累计的出牌数加成(0,1,2,…)。
    // 每次使用活体书页 +1(可累计;不是"效果存在即 +1"的开关式),周期归零时由 EffectCardPeriod 清除。
    // 注意:与"调查员已用页数"(rin_pages,永久累计;作为加成生效时静默上限 120)无关,不可复用后者做本周期计数。
    public static final AttachedDataKey<Integer> LIVING_PAGE_CYCLE_BONUS =
            register(AttachedDataKey.builder("living_page_cycle_bonus", Codec.INT, () -> 0).sync().build());

    public static int getLivingPageCycleBonus(net.minecraft.world.entity.player.Player player) {
        return getLivingPageCycleBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getLivingPageCycleBonus(net.minecraft.world.entity.LivingEntity player) {
        return LIVING_PAGE_CYCLE_BONUS.get(player);
    }

    // 计数器只增不减(归零由周期清理负责),此处仅钳制非负
    public static void setLivingPageCycleBonus(net.minecraft.world.entity.player.Player player, int value) {
        setLivingPageCycleBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setLivingPageCycleBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        LIVING_PAGE_CYCLE_BONUS.set(player, Math.max(0, value));
    }

    // 效果牌公共冷却的到期游戏刻。每次成功出牌时更新，重置轮次时清零。
    public static final AttachedDataKey<Long> EFFECT_CARD_COOLDOWN_END =
            register(AttachedDataKey.builder("effect_card_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    // 记录本次实际时长，仅供冷却遮罩使用。途中增减充能不改变本轮进度比例。
    private static final AttachedDataKey<Long> EFFECT_CARD_COOLDOWN_DURATION =
            register(AttachedDataKey.builder("effect_card_cooldown_duration", Codec.LONG, () -> 0L).sync().build());

    // 史莱姆立牌:上次受击触发被动的游戏刻，-1 表示从未触发。
    public static final AttachedDataKey<Long> LULU_LAST_HURT_TICK =
            register(AttachedDataKey.builder("lulu_last_hurt_tick", Codec.LONG, () -> -1L).build());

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
            register(AttachedDataKey.builder("event_drawer_cooldown_until", Codec.LONG, () -> 0L).sync().build());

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
            register(AttachedDataKey.builder("event_drawer_blank_insert_at", Codec.LONG, () -> 0L).build());

    public static long getEventDrawerBlankInsertAt(net.minecraft.world.entity.player.Player player) {
        return EVENT_DRAWER_BLANK_INSERT_AT.get(player);
    }

    public static void setEventDrawerBlankInsertAt(net.minecraft.world.entity.player.Player player, long value) {
        EVENT_DRAWER_BLANK_INSERT_AT.set(player, value);
    }

    // 玩家和女仆各自保存治愈层数，装备补给只结算给玩家。
    public static final AttachedDataKey<Integer> HEALING_POINTS =
            register(AttachedDataKey.builder("healing_points", Codec.INT, () -> 0).sync().build());

    public static int getHealingPoints(net.minecraft.world.entity.LivingEntity holder) {
        return Math.max(0, Math.min(AstralGameplayConstants.MAX_HEALING, HEALING_POINTS.get(holder)));
    }

    public static void setHealingPoints(net.minecraft.world.entity.LivingEntity holder, int value) {
        HEALING_POINTS.set(holder, Math.max(0, Math.min(AstralGameplayConstants.MAX_HEALING, value)));
    }

    // 治愈周期的服务端截止刻，0 表示未开始。
    public static final AttachedDataKey<Long> HEALING_TIMER_END =
            register(AttachedDataKey.builder("healing_timer_end", Codec.LONG, () -> 0L).build());

    public static long getHealingTimerEnd(net.minecraft.world.entity.LivingEntity holder) {
        return HEALING_TIMER_END.get(holder);
    }

    public static void setHealingTimerEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        HEALING_TIMER_END.set(holder, Math.max(0, value));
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
            register(AttachedDataKey.builder("komachi_damage_bonus", Codec.INT, () -> 0).sync().build());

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
        return getKomachiUseCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getKomachiUseCount(net.minecraft.world.entity.LivingEntity player) {
        return KOMACHI_USE_COUNT.get(player);
    }
    public static void setKomachiUseCount(net.minecraft.world.entity.player.Player player, int value) {
        setKomachiUseCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKomachiUseCount(net.minecraft.world.entity.LivingEntity player, int value) {
        KOMACHI_USE_COUNT.set(player, Math.max(0, value));
    }

    public static String getKomachiLastCard(net.minecraft.world.entity.player.Player player) {
        return getKomachiLastCard((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getKomachiLastCard(net.minecraft.world.entity.LivingEntity player) {
        return KOMACHI_LAST_CARD.get(player);
    }

    public static void setKomachiLastCard(net.minecraft.world.entity.player.Player player, String value) {
        setKomachiLastCard((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKomachiLastCard(net.minecraft.world.entity.LivingEntity player, String value) {
        KOMACHI_LAST_CARD.set(player, value);
    }

    public static int getKomachiDamageBonus(net.minecraft.world.entity.player.Player player) {
        return getKomachiDamageBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getKomachiDamageBonus(net.minecraft.world.entity.LivingEntity player) {
        return KOMACHI_DAMAGE_BONUS.get(player);
    }

    public static void setKomachiDamageBonus(net.minecraft.world.entity.player.Player player, int value) {
        setKomachiDamageBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKomachiDamageBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        KOMACHI_DAMAGE_BONUS.set(player, Math.max(0, value));
    }

    // 命运的指引激活截止时刻(gameTime 毫秒? 否:tick)。使用后写入 now+6000;功能检查用 now < until
    public static final AttachedDataKey<Long> FATE_ACTIVE_UNTIL =
            register(AttachedDataKey.builder("fate_active_until", Codec.LONG, () -> 0L).build());

    public static long getFateActiveUntil(net.minecraft.world.entity.player.Player player) {
        return getFateActiveUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getFateActiveUntil(net.minecraft.world.entity.LivingEntity player) {
        return FATE_ACTIVE_UNTIL.get(player);
    }

    public static void setFateActiveUntil(net.minecraft.world.entity.player.Player player, long value) {
        setFateActiveUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFateActiveUntil(net.minecraft.world.entity.LivingEntity player, long value) {
        FATE_ACTIVE_UNTIL.set(player, value);
    }

    // 调查员立牌(rin):已使用的活体书页数量(活体书页伤害永久+1 的来源,移除立牌后重置;死亡重生保留)
    // 「死亡重生保留」由 AstralData.onPlayerClone 的死亡分支复制本键实现(对应 1.21.1 的 .copyOnDeath())
    public static final AttachedDataKey<Integer> RIN_PAGES =
            register(AttachedDataKey.builder("rin_pages", Codec.INT, () -> 0).sync().build());

    // 虚弱印记来源:施加该印记的玩家 UUID(仅该玩家获得击杀后奖励,印记结束/目标死亡后清除)
    public static final AttachedDataKey<Optional<UUID>> WEAK_MARK_SOURCE =
            register(AttachedDataKey.builder("weak_mark_source",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    /** Owner of the ongoing shield. Older shields have no recorded caster. */
    public static final AttachedDataKey<Optional<UUID>> REN_SHIELD_CASTER =
            register(AttachedDataKey.builder("ren_shield_caster",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static final AttachedDataKey<Optional<UUID>> JILL_SWIFTNESS_CASTER =
            register(AttachedDataKey.builder("jill_swiftness_caster",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getJillSwiftnessCaster(net.minecraft.world.entity.LivingEntity holder) {
        return JILL_SWIFTNESS_CASTER.get(holder);
    }

    public static void setJillSwiftnessCaster(net.minecraft.world.entity.LivingEntity holder, Optional<UUID> value) {
        JILL_SWIFTNESS_CASTER.set(holder, value);
    }

    public static final AttachedDataKey<Optional<UUID>> JILL_SWIFTNESS_TARGET =
            register(AttachedDataKey.builder("jill_swiftness_target",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getJillSwiftnessTarget(net.minecraft.world.entity.LivingEntity holder) {
        return JILL_SWIFTNESS_TARGET.get(holder);
    }

    public static void setJillSwiftnessTarget(net.minecraft.world.entity.LivingEntity holder, Optional<UUID> value) {
        JILL_SWIFTNESS_TARGET.set(holder, value);
    }

    // 保留旧存档的反击来源和护盾分项注册，避免加载时丢失已注册的附件类型。
    public static final AttachedDataKey<Optional<UUID>> REN_COUNTER_CASTER =
            register(AttachedDataKey.builder("ren_counter_caster",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());
    public static final AttachedDataKey<Integer> REN_SHIELD_COUNTER_CHARGES =
            register(AttachedDataKey.builder("ren_shield_counter_charges", Codec.INT, () -> 0).build());

    public static Optional<UUID> getRenShieldCaster(net.minecraft.world.entity.player.Player player) {
        return getRenShieldCaster((net.minecraft.world.entity.LivingEntity) player);
    }

    public static Optional<UUID> getRenShieldCaster(net.minecraft.world.entity.LivingEntity holder) {
        return REN_SHIELD_CASTER.get(holder);
    }

    public static void setRenShieldCaster(net.minecraft.world.entity.player.Player player, Optional<UUID> caster) {
        setRenShieldCaster((net.minecraft.world.entity.LivingEntity) player, caster);
    }

    public static void setRenShieldCaster(net.minecraft.world.entity.LivingEntity holder, Optional<UUID> caster) {
        REN_SHIELD_CASTER.set(holder, caster);
    }


    public static Optional<UUID> getWeakMarkSource(net.minecraft.world.entity.LivingEntity entity) {
        return WEAK_MARK_SOURCE.get(entity);
    }

    public static void setWeakMarkSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        WEAK_MARK_SOURCE.set(entity, value);
    }

    // 调查目标的施加者 UUID，用于归属击杀事件进度。
    public static final AttachedDataKey<Optional<UUID>> UNDERCOVER_SOURCE =
            register(AttachedDataKey.builder("undercover_source",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    // 隐匿调查个人进度为 1..4，摘牌或离队时回到 1。
    public static final AttachedDataKey<Integer> INVESTIGATION_STAGE =
            register(AttachedDataKey.builder("investigation_stage", Codec.INT, () -> 1).build());

    // 枪匠破绽的施加者，随目标存档。
    public static final AttachedDataKey<Optional<UUID>> MOSES_BROKEN_SOURCE =
            register(AttachedDataKey.builder("moses_broken_source",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getMosesBrokenSource(net.minecraft.world.entity.LivingEntity entity) {
        return MOSES_BROKEN_SOURCE.get(entity);
    }

    public static void setMosesBrokenSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        MOSES_BROKEN_SOURCE.set(entity, value);
    }

    // 手电筒-爆闪筹码:**该玩家**已发放过星光的**目标 UUID 集**(逗号分隔;**玩家级**附件)。
    // 判重粒度 = **玩家 × 目标**:同一目标对不同佩戴者各可发放一次(旧口径的**目标实体级**附件
    // 已随本次改动删除 —— 它让目标被**任何**玩家首次攻击后即置位,后出手的佩戴者拿不到)。
    // 写法沿用同族的玩家级字符串集口径(见 {@link #FLASHLIGHT_GRANTED_TARGETS} / {@link #SHERRY_REASONING_TARGETS});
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
    // 由 DiceCombatEvents 在**骰神赐福新周期开始处**复位(与 cursed_sword_blessing_triggered 同批同处复位),
    // 由 FortuneStickChipItem#onHostileKill 置位(照 CursedSwordChipItem 的「每赐福周期一次」先例)。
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
    // 仅记录本次装备实际发放过层数。重生保留的装备由 HealingManager 阻止重放。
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
        return getInvestigationStage((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getInvestigationStage(net.minecraft.world.entity.LivingEntity holder) {
        return Math.max(1, Math.min(4, INVESTIGATION_STAGE.get(holder)));
    }

    public static void setInvestigationStage(net.minecraft.world.entity.player.Player player, int value) {
        setInvestigationStage((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setInvestigationStage(net.minecraft.world.entity.LivingEntity holder, int value) {
        INVESTIGATION_STAGE.set(holder, Math.max(1, Math.min(4, value)));
    }

    public static int getStarlight(net.minecraft.world.entity.LivingEntity living) {
        int raw = PLAYER_STARLIGHT.get(living);
        int value = Math.max(0, Math.min(AstralGameplayConstants.STARLIGHT_CAP, raw));
        if (raw > value && !living.level().isClientSide()) {
            migrateStarlightGrants(living, raw);
            PLAYER_STARLIGHT.set(living, value);
        }
        return value;
    }

    public static void setStarlight(net.minecraft.world.entity.LivingEntity living, int value) {
        if (living instanceof ServerPlayer) migrateStarlightGrants(living, PLAYER_STARLIGHT.get(living));
        value = Math.max(0, Math.min(AstralGameplayConstants.STARLIGHT_CAP, value));
        PLAYER_STARLIGHT.set(living, value);
    }

    private static void migrateStarlightGrants(net.minecraft.world.entity.LivingEntity living, int previousValue) {
        if (previousValue > AstralGameplayConstants.STARLIGHT_CAP && living instanceof ServerPlayer player) {
            StarLightManager.trimEquipGrantsForCap(player, previousValue - AstralGameplayConstants.STARLIGHT_CAP);
        }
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

    public static final AttachedDataKey<SignReequipState> SIGN_REEQUIP =
            register(AttachedDataKey.builder("sign_reequip", SignReequipState.CODEC, () -> SignReequipState.EMPTY).build());

    public static SignReequipState getSignReequip(Player player) {
        return SIGN_REEQUIP.get(player);
    }

    public static void setSignReequip(Player player, SignReequipState state) {
        SIGN_REEQUIP.set(player, state);
    }

    // 冷却和生效期统一保存到 sign_state，登录时迁移仍有意义的旧字段。
    public static final AttachedDataKey<SignState> SIGN_STATE =
            register(AttachedDataKey.builder("sign_state", SignState.CODEC, () -> SignState.EMPTY).sync().build());

    private static SignState signState(net.minecraft.world.entity.player.Player player) {
        SignState state = SIGN_STATE.get(player);
        return state == null ? SignState.EMPTY : state;
    }

    private static void updateSignState(net.minecraft.world.entity.player.Player player,
                                        java.util.function.UnaryOperator<SignState> update) {
        SignState current = signState(player);
        SignState next = update.apply(current);
        // 值未变则不写(等价于旧实现"写同一个值",但省掉无谓的存档/同步开销)
        if (!next.equals(current)) {
            SIGN_STATE.set(player, next);
        }
    }

    /**
     * 登录迁移(幂等):旧 8 键 → {@code sign_state}。
     *
     * <p>判据 = 「{@code sign_state} 仍是默认值」且「旧 8 键中至少一个非默认」。
     * 迁移后旧键**不删除、不清写**(旧存档仍可读;且值保持原样作为历史留痕),
     * 幂等由「{@code sign_state} 非默认即早退」保证 —— 重复登录不会用旧值覆盖新值。
     *
     * <p>只在服务端执行;日志格式固定 {@code AP_SIGN_STATE_MIGRATED:player=<名字>:from=legacy}。
     */
    public static void migrateSignStateFromLegacy(net.minecraft.world.entity.player.Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (!SignState.EMPTY.equals(signState(player))) return;
        // 注意:这里必须**直接读旧键**(不能走上面的 get* 包装器,它们已改为读 sign_state)
        String legacyLockSign = SIGN_ACTIVE_LOCK_SIGN.get(player);
        SignState legacy = new SignState(
                SIGN_ACTIVE_COOLDOWN_END.get(player),
                SIGN_ACTIVE_MAX_COOLDOWN.get(player),
                legacyLockSign == null ? "" : legacyLockSign,
                SIGN_ACTIVE_LOCK_END.get(player),
                SIGN_ACTIVE_REDUCTION_POOL.get(player),
                SIGN_ACTIVE_LOCK_GRACE_END.get(player),
                SIGN_ACTIVE_LOCK_PLAYED.get(player),
                SIGN_ACTIVE_LOCK_LAST_SEEN.get(player));
        if (SignState.EMPTY.equals(legacy)) return;
        SIGN_STATE.set(player, legacy);
        LOGGER.info("AP_SIGN_STATE_MIGRATED:player={}:from=legacy", player.getGameProfile().getName());
    }

    // 立牌主动技能冷却结束时刻(玩家级,不受立牌装卸影响;0 表示无冷却)。
    // 注册保留(旧存档可读 + 迁移来源);读写一律走 sign_state。
    private static final AttachedDataKey<Long> SIGN_ACTIVE_COOLDOWN_END =
            register(AttachedDataKey.builder("sign_active_cooldown_end", Codec.LONG, () -> 0L).build());

    public static long getSignActiveCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_cooldown_end();
    }

    public static void setSignActiveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveCooldownEnd(value));
    }

    // 怪力乱神立牌(lingling)被动「拦截者」:首次装备赠 2 张强化拒止的**一生一次**标记(玩家级;
    // 跨死亡保留、卸下不清 —— 刻意不走基类 claimEquipGrant(那条通道卸下即释放 ⇒ 卸下再装能刷牌)。
    // 1.21.1 侧是同名键的 .copyOnDeath();本线无 DataAttachmentType ⇒ 用玩家 NBT 键 + AstralData 白名单。
    public static final AttachedDataKey<Boolean> LINGLING_GRANTED =
            register(AttachedDataKey.builder("lingling_granted", Codec.BOOL, () -> false).build());

    public static boolean isLinglingGranted(net.minecraft.world.entity.player.Player player) {
        return isLinglingGranted((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isLinglingGranted(net.minecraft.world.entity.LivingEntity holder) {
        return LINGLING_GRANTED.get(holder);
    }

    public static void setLinglingGranted(net.minecraft.world.entity.player.Player player, boolean value) {
        setLinglingGranted((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setLinglingGranted(net.minecraft.world.entity.LivingEntity holder, boolean value) {
        LINGLING_GRANTED.set(holder, value);
    }

    // 卡牌商店「商店大酬宾」窗口的结束时刻(玩家级;0 = 未生效)。
    // 仅服务端使用(开店抽池时读一次),故**不 .sync()、不加入 SYNCED_KEYS**(与 1.21.1 同口径)。
    public static final AttachedDataKey<Long> SHOP_PROMOTION_UNTIL =
            register(AttachedDataKey.builder("shop_promotion_until", Codec.LONG, () -> 0L).build());

    public static long getShopPromotionUntil(net.minecraft.world.entity.player.Player player) {
        return SHOP_PROMOTION_UNTIL.get(player);
    }

    public static void setShopPromotionUntil(net.minecraft.world.entity.player.Player player, long value) {
        SHOP_PROMOTION_UNTIL.set(player, value);
    }

    // 卡牌商店「二级转账」的玩家级冷却结束时刻(gameTime;0 = 无冷却)。
    // 服务端写入与判定;客户端除菜单 DataSlot 外,还要在 **Jade 悬浮框**显示「补货倒计时」
    // (方块无 BlockEntity ⇒ 1.20.1 的 Jade 不收服务端数据,只能读同步值)⇒ 本条 **.sync()**
    // 并进 SYNCED_KEYS(登录/重生/切维度时补发快照)。只同步一个 long,开销可忽略。
    public static final AttachedDataKey<Long> SHOP_TRANSFER_COOLDOWN_END =
            register(AttachedDataKey.builder("shop_transfer_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    public static long getShopTransferCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return SHOP_TRANSFER_COOLDOWN_END.get(player);
    }

    public static void setShopTransferCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        SHOP_TRANSFER_COOLDOWN_END.set(player, value);
    }

    // 卡牌商店「本轮已经转账过」(2026-10-26 用户裁决:买牌 / 星光兑换只开换架周期,**不**锁转账;
    // 转账锁独立成这一位 —— 只有本轮真的转过账才锁,到点换架时随周期一起清零)。
    // 只服务端权威 + 菜单 DataSlot[9] 同步 ⇒ **不** .sync()、不进 SYNCED_KEYS。
    public static final AttachedDataKey<Boolean> SHOP_TRANSFER_USED =
            register(AttachedDataKey.builder("shop_transfer_used", Codec.BOOL, () -> Boolean.FALSE).build());

    public static boolean isShopTransferUsed(net.minecraft.world.entity.player.Player player) {
        return SHOP_TRANSFER_USED.get(player);
    }

    public static void setShopTransferUsed(net.minecraft.world.entity.player.Player player, boolean value) {
        SHOP_TRANSFER_USED.set(player, value);
    }

    // 卡牌商店:货架存档(1.20.1 移植,对应 1.21.1 的 ModAttachments.SHOP_SHELF)。
    // 改造前货架只活在菜单字段里,开店时无条件重抽 ⇒ 关店再开店就换一批;现在货架落在这里(随玩家存档持久化),
    // 只有「沙漏归 0」那一刻(服务端 tick: shop/CardShopCycleTicker)或大酬宾事件才会重抽覆写,开店只读(shop/CardShopShelf)。
    // 仅服务端使用,不同步客户端(客户端照旧靠货架槽位同步读同一批卡) ⇒ 不 .sync()、不加入 SYNCED_KEYS。
    public static final AttachedDataKey<CardShopShelf> SHOP_SHELF =
            register(AttachedDataKey.builder("shop_shelf", CardShopShelf.CODEC, () -> CardShopShelf.EMPTY).build());

    // 筹码商店:候选存档(2026-10-12 移植,对应 1.21.1 的 ModAttachments.CHIP_SHOP_STATE)。
    // 与 SHOP_SHELF 完全同型:菜单只读、重抽入口只有三处(shop/ChipShopOpener#ensureOffers 的进店补抽、
    // ChipShopMenu#handleRefresh、购买成功)。
    // 刷新次数**不再随时间自动恢复**(2026-10-24 用户裁决,原时间驱动的自动恢复 ticker 已整个删除);
    // 现有两条来源 = 铁砧取走升星成品(event/AnvilUpgradeHandler#onAnvilRepair 授予 1 次)
    // + 方块投入空白筹码(ChipShopBlock)。
    // 死亡保留见 AstralData#onPlayerClone 的 kept 白名单(1.21.1 侧 = 同名键的 .copyOnDeath())。
    // 客户端菜单靠隐藏槽位读同一批候选 + DataSlot 读价格/次数/品质码;另需在 **Jade 悬浮框**显示
    // 「可进入倒计时」——方块无 BlockEntity ⇒ 1.20.1 的 Jade 不收服务端数据,只能读同步值,
    // 故本条 **.sync()** 并进 SYNCED_KEYS(整条记录含 3 个候选 id,体积很小)。
    // 注意:客户端只读其中的 {@code cooldownUntil},其余字段在客户端没有消费方。
    public static final AttachedDataKey<ChipShopState> CHIP_SHOP_STATE =
            register(AttachedDataKey.builder("chip_shop_state", ChipShopState.CODEC, () -> ChipShopState.EMPTY)
                    .sync().build());

    // 筹码商店限时折扣（2026-11-08 少主立牌「双赢」，1.20.1 移植）：对目标使用主动技能后，
    // 双方各得「单价 -5（下限 5）+ 一次刷新」。刻意不并进 CHIP_SHOP_STATE：
    // 那是商店运行态（候选/次数/冷却），折扣是短时段 buff，且要能挂在注册生物身上；
    // 非玩家实体由 AttachedDataKey 的 ForgeData 分支持久化（不 .sync()：客户端只通过菜单 DataSlot 读价格）。
    public static final AttachedDataKey<Integer> CHIP_DISCOUNT_AMOUNT =
            register(AttachedDataKey.builder("chip_discount_amount", Codec.INT, () -> 0).build());

    public static final AttachedDataKey<Long> CHIP_DISCOUNT_UNTIL =
            register(AttachedDataKey.builder("chip_discount_until", Codec.LONG, () -> 0L).build());

    public static int getChipDiscountAmount(net.minecraft.world.entity.LivingEntity holder) {
        return CHIP_DISCOUNT_AMOUNT.get(holder);
    }

    public static void setChipDiscountAmount(net.minecraft.world.entity.LivingEntity holder, int value) {
        CHIP_DISCOUNT_AMOUNT.set(holder, value);
    }

    public static long getChipDiscountUntil(net.minecraft.world.entity.LivingEntity holder) {
        return CHIP_DISCOUNT_UNTIL.get(holder);
    }

    public static void setChipDiscountUntil(net.minecraft.world.entity.LivingEntity holder, long value) {
        CHIP_DISCOUNT_UNTIL.set(holder, value);
    }

    // 立牌主动技能"本次冷却实际使用的最大冷却 tick"(路线 A:所有减免方一律读它作基准,不再各自重算;
    // 0 表示缺失/无冷却,减免方回退旧行为;仅服务端使用,故不 .sync()、不加入 SYNCED_KEYS)。
    // ① 直接开始冷却时，与 SignState 中的冷却结束时间一起写入。
    // ② 进入"锁定(生效中)"态时先写入基准(锁定期间减免方照旧读它并累加进 SIGN_ACTIVE_REDUCTION_POOL),
    //    冷却起点火时再改写为扣池后的实际冷却 effective = max(0, 基准 − 池)。
    private static final AttachedDataKey<Long> SIGN_ACTIVE_MAX_COOLDOWN =
            register(AttachedDataKey.builder("sign_active_max_cooldown", Codec.LONG, () -> 0L).build());

    public static long getSignActiveMaxCooldown(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_max_cooldown();
    }

    public static void setSignActiveMaxCooldown(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveMaxCooldown(value));
    }

    // 立牌主动技能「本次冷却基准的**未折电池**版本」:与 SIGN_ACTIVE_MAX_COOLDOWN 在同一处写入,
    // 记录施放时立牌的基础冷却，跳过额外电池的减免。
    // 用途 = 命运指引卡把「最大冷却」减半时的基准 —— 电池只作用于立牌主动冷却本身,
    // 不得连带砍掉本卡的减半收益。仅服务端使用,故不 .sync()、也不进 SYNCED_KEYS
    // (0 = 缺失,读取方按老存档回退)。
    public static final AttachedDataKey<Long> SIGN_ACTIVE_MAX_COOLDOWN_BASE =
            register(AttachedDataKey.builder("sign_active_max_cooldown_base", Codec.LONG, () -> 0L).build());

    public static long getSignActiveMaxCooldownBase(net.minecraft.world.entity.player.Player player) {
        return SIGN_ACTIVE_MAX_COOLDOWN_BASE.get(player);
    }

    public static void setSignActiveMaxCooldownBase(net.minecraft.world.entity.player.Player player, long value) {
        SIGN_ACTIVE_MAX_COOLDOWN_BASE.set(player, value);
    }

    // ===== 立牌主动技能"三态化"(可用 / 锁定-生效中 / 冷却)的玩家级状态 =====
    // 2026-09-25 用户裁决(第二批):主动技能施加的"带时长效果/自身计时器"跑完之前处于**锁定(生效中)**态,
    // 期间按键无效;锁定结束**必起冷却**(无空档)。全部键仅服务端使用(判定只在服务端 performSkill /
    // 各减免方 / 玩家级 tick),故一律不 .sync()、不加入 SYNCED_KEYS(客户端 tooltip 不显示"生效中")。

    // 锁定态标记:正在生效中的主动所属立牌的**物品注册 id**("" = 未锁定)。判定见 BaseSignItem#isSignActiveLocked
    private static final AttachedDataKey<String> SIGN_ACTIVE_LOCK_SIGN =
            register(AttachedDataKey.builder("sign_active_lock_sign", Codec.STRING, () -> "").build());

    // 锁定态的硬上界:触发时刻算定的"本技能施加的全部计时器到期刻取 max"
    // (0 = 无自身计时器,仅忍者使用——其锁定跟随出牌周期,由周期完全重置结束)
    private static final AttachedDataKey<Long> SIGN_ACTIVE_LOCK_END =
            register(AttachedDataKey.builder("sign_active_lock_end", Codec.LONG, () -> 0L).build());

    // 锁定期间累计的冷却减免池(tick):锁定结束起冷却时一次性抵扣并归零
    private static final AttachedDataKey<Long> SIGN_ACTIVE_REDUCTION_POOL =
            register(AttachedDataKey.builder("sign_active_reduction_pool", Codec.LONG, () -> 0L).build());

    // 忍者立牌专用:宽限到期刻(触发主动时刻 + 1:00;0 = 宽限已失效/不适用)
    private static final AttachedDataKey<Long> SIGN_ACTIVE_LOCK_GRACE_END =
            register(AttachedDataKey.builder("sign_active_lock_grace_end", Codec.LONG, () -> 0L).build());

    // 忍者立牌专用:本次锁定/宽限期内是否已出过任何效果牌(true = 宽限保险失效,遵循出牌周期)
    private static final AttachedDataKey<Boolean> SIGN_ACTIVE_LOCK_PLAYED =
            register(AttachedDataKey.builder("sign_active_lock_played", Codec.BOOL, () -> false).build());

    public static String getSignActiveLockSign(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_lock_sign();
    }

    public static void setSignActiveLockSign(net.minecraft.world.entity.player.Player player, String value) {
        updateSignState(player, state -> state.withSignActiveLockSign(value == null ? "" : value));
    }

    public static long getSignActiveLockEnd(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_lock_end();
    }

    public static void setSignActiveLockEnd(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveLockEnd(value));
    }

    public static long getSignActiveReductionPool(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_reduction_pool();
    }

    public static void setSignActiveReductionPool(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveReductionPool(Math.max(0L, value)));
    }

    public static void addSignActiveReductionPool(net.minecraft.world.entity.player.Player player, long delta) {
        updateSignState(player, state -> state.withSignActiveReductionPool(
                Math.max(0L, state.sign_active_reduction_pool() + delta)));
    }

    public static long getSignActiveLockGraceEnd(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_lock_grace_end();
    }

    public static void setSignActiveLockGraceEnd(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveLockGraceEnd(value));
    }

    public static boolean getSignActiveLockPlayed(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_lock_played();
    }

    public static void setSignActiveLockPlayed(net.minecraft.world.entity.player.Player player, boolean value) {
        updateSignState(player, state -> state.withSignActiveLockPlayed(value));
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
    private static final AttachedDataKey<Long> SIGN_ACTIVE_LOCK_LAST_SEEN =
            register(AttachedDataKey.builder("sign_active_lock_last_seen", Codec.LONG, () -> 0L).build());

    public static long getSignActiveLockLastSeen(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_lock_last_seen();
    }

    public static void setSignActiveLockLastSeen(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveLockLastSeen(value));
    }

    public static void clearLegacySignLockInterruption(Player player) {
        player.getCapability(ModCapabilities.ASTRAL_DATA)
                .ifPresent(data -> data.persistentStore().remove("sign_active_lock_interrupted"));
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

    // ==== 小猎手立牌(inkshadow,2026-11-10) ====
    // 放置窗口状态:全部为原始类型、不 sync、仅服务端读写(客户端渲染只看实体的 state 同步字段)。
    // 起始门 UUID(空串 = 无待配对起始门)。
    public static final AttachedDataKey<String> INKSHADOW_PENDING_UUID =
            register(AttachedDataKey.builder("inkshadow_pending_uuid", Codec.STRING, () -> "").build());
    // 起始门所在维度 id(如 minecraft:overworld);终点门允许跨维度,仅作记录/诊断。
    public static final AttachedDataKey<String> INKSHADOW_PENDING_DIM =
            register(AttachedDataKey.builder("inkshadow_pending_dim", Codec.STRING, () -> "").build());
    // 放置窗口截止 gameTime(0 = 无窗口)。
    public static final AttachedDataKey<Long> INKSHADOW_PENDING_DEADLINE =
            register(AttachedDataKey.builder("inkshadow_pending_deadline", Codec.LONG, () -> 0L).build());
    // 起始门坐标(BlockPos.asLong;Long.MIN_VALUE = 无)。起点门区块卸载后按此坐标强制加载再解析实体。
    public static final AttachedDataKey<Long> INKSHADOW_PENDING_POS =
            register(AttachedDataKey.builder("inkshadow_pending_pos", Codec.LONG, () -> Long.MIN_VALUE).build());
    // 放置期间被锁定的快捷栏槽位(-1 = 未锁定)。
    public static final AttachedDataKey<Integer> INKSHADOW_LOCKED_SLOT =
            register(AttachedDataKey.builder("inkshadow_locked_slot", Codec.INT, () -> -1).build());
    // 被动「双生之影」当前层数。
    public static final AttachedDataKey<Integer> INKSHADOW_STACKS =
            register(AttachedDataKey.builder("inkshadow_stacks", Codec.INT, () -> 0).build());
    // 被动层数到期时刻(0 = 无到期;刷新不累加,只后移)。
    public static final AttachedDataKey<Long> INKSHADOW_STACKS_EXPIRE =
            register(AttachedDataKey.builder("inkshadow_stacks_expire", Codec.LONG, () -> 0L).build());

    public static String getInkShadowPendingUuid(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_PENDING_UUID.get(holder);
    }

    public static void setInkShadowPendingUuid(net.minecraft.world.entity.LivingEntity holder, String value) {
        INKSHADOW_PENDING_UUID.set(holder, value == null ? "" : value);
    }

    public static String getInkShadowPendingDim(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_PENDING_DIM.get(holder);
    }

    public static void setInkShadowPendingDim(net.minecraft.world.entity.LivingEntity holder, String value) {
        INKSHADOW_PENDING_DIM.set(holder, value == null ? "" : value);
    }

    public static long getInkShadowPendingDeadline(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_PENDING_DEADLINE.get(holder);
    }

    public static void setInkShadowPendingDeadline(net.minecraft.world.entity.LivingEntity holder, long value) {
        INKSHADOW_PENDING_DEADLINE.set(holder, value);
    }
    public static long getInkShadowPendingPos(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_PENDING_POS.get(holder);
    }

    public static void setInkShadowPendingPos(net.minecraft.world.entity.LivingEntity holder, long value) {
        INKSHADOW_PENDING_POS.set(holder, value);
    }

    public static int getInkShadowLockedSlot(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_LOCKED_SLOT.get(holder);
    }

    public static void setInkShadowLockedSlot(net.minecraft.world.entity.LivingEntity holder, int value) {
        INKSHADOW_LOCKED_SLOT.set(holder, value);
    }

    public static int getInkShadowStacks(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_STACKS.get(holder);
    }

    public static void setInkShadowStacks(net.minecraft.world.entity.LivingEntity holder, int value) {
        INKSHADOW_STACKS.set(holder, value);
    }

    public static long getInkShadowStacksExpire(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_STACKS_EXPIRE.get(holder);
    }

    public static void setInkShadowStacksExpire(net.minecraft.world.entity.LivingEntity holder, long value) {
        INKSHADOW_STACKS_EXPIRE.set(holder, value);
    }

    // 被动「双生之影」当前仍存活的门对到期刻列表(逗号分隔的 gameTime;无固定总时限,每对门各自 3600t)。
    // 由 InkShadowSignManager.registerLivePair 追加、livePairDeadline 剪掉过期项;空串 = 无存活门对。
    public static final AttachedDataKey<String> INKSHADOW_PAIR_EXPIRIES =
            register(AttachedDataKey.builder("inkshadow_pair_expiries", Codec.STRING, () -> "").build());

    public static String getInkShadowPairExpiries(net.minecraft.world.entity.LivingEntity holder) {
        return INKSHADOW_PAIR_EXPIRIES.get(holder);
    }

    public static void setInkShadowPairExpiries(net.minecraft.world.entity.LivingEntity holder, String value) {
        INKSHADOW_PAIR_EXPIRIES.set(holder, value == null ? "" : value);
    }

    // 效果牌出牌周期计时相关
    public static int getEffectCardPlayCount(net.minecraft.world.entity.player.Player player) {
        return getEffectCardPlayCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getEffectCardPlayCount(net.minecraft.world.entity.LivingEntity player) {
        return EFFECT_CARD_PLAY_COUNT.get(player);
    }

    public static void setEffectCardPlayCount(net.minecraft.world.entity.player.Player player, int value) {
        setEffectCardPlayCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setEffectCardPlayCount(net.minecraft.world.entity.LivingEntity player, int value) {
        EFFECT_CARD_PLAY_COUNT.set(player, value);
    }

    public static long getEffectCardCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getEffectCardCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getEffectCardCooldownEnd(net.minecraft.world.entity.LivingEntity player) {
        return EFFECT_CARD_COOLDOWN_END.get(player);
    }

    public static void setEffectCardCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setEffectCardCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static long getEffectCardCooldownDuration(net.minecraft.world.entity.player.Player player) {
        return EFFECT_CARD_COOLDOWN_DURATION.get(player);
    }

    public static void setEffectCardCooldownEnd(net.minecraft.world.entity.LivingEntity player, long value) {
        if (player instanceof net.minecraft.server.level.ServerPlayer) {
            long duration = value > 0 ? Math.max(0L, value - player.level().getGameTime()) : 0L;
            EFFECT_CARD_COOLDOWN_DURATION.set(player, duration);
        }
        EFFECT_CARD_COOLDOWN_END.set(player, value);
    }

    public static int getRinPages(net.minecraft.world.entity.player.Player player) {
        return getRinPages((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getRinPages(net.minecraft.world.entity.LivingEntity player) {
        return RIN_PAGES.get(player);
    }

    public static void setRinPages(net.minecraft.world.entity.player.Player player, int value) {
        setRinPages((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRinPages(net.minecraft.world.entity.LivingEntity player, int value) {
        RIN_PAGES.set(player, value);
    }

    // === 新筹码附件(魔法箭袋/缓冲盾牌/星币锤) ===

    // 魔法箭袋筹码:是否已记录"本次使用的效果牌"(一次触发周期内)
    public static final AttachedDataKey<Boolean> MAGIC_QUIVER_TRACKING =
            register(AttachedDataKey.builder("magic_quiver_tracking", Codec.BOOL, () -> false).build());

    // 魔法箭袋筹码:记录的**本次使用**的效果牌类型(living_page/railgun/... 由 cardTypeId 给出)
    // ⚠️ 附件注册 id 仍为历史名 `magic_quiver_first_card`(2026-10-15 语义由「第一张」改为
    //    「本次使用的那张」,刻意**不改 key** 以保留既有存档中的值)。
    public static final AttachedDataKey<String> MAGIC_QUIVER_LAST_CARD =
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
            register(AttachedDataKey.builder("cursed_sword_bonus", Codec.INT, () -> 0).sync().build());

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
        return getStarlightEquipGrantFlags((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getStarlightEquipGrantFlags(net.minecraft.world.entity.LivingEntity player) {
        return STARLIGHT_EQUIP_GRANT_FLAGS.get(player);
    }

    public static void setStarlightEquipGrantFlags(net.minecraft.world.entity.player.Player player, int value) {
        setStarlightEquipGrantFlags((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setStarlightEquipGrantFlags(net.minecraft.world.entity.LivingEntity player, int value) {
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
        return Math.max(0, Math.min(AstralGameplayConstants.CURSED_SWORD_CAP, CURSED_SWORD_BONUS.get(player)));
    }

    public static void setCursedSwordBonus(net.minecraft.world.entity.player.Player player, int value) {
        CURSED_SWORD_BONUS.set(player, Math.max(0, Math.min(AstralGameplayConstants.CURSED_SWORD_CAP, value)));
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
        return getSatelliteGiveCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getSatelliteGiveCooldownEnd(net.minecraft.world.entity.LivingEntity entity) {
        return SATELLITE_GIVE_COOLDOWN_END.get(entity);
    }

    public static void setSatelliteGiveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setSatelliteGiveCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSatelliteGiveCooldownEnd(net.minecraft.world.entity.LivingEntity entity, long value) {
        SATELLITE_GIVE_COOLDOWN_END.set(entity, Math.max(0, value));
    }

    public static boolean isSatellitePlayBonusActive(net.minecraft.world.entity.player.Player player) {
        return isSatellitePlayBonusActive((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isSatellitePlayBonusActive(net.minecraft.world.entity.LivingEntity entity) {
        return SATELLITE_PLAY_BONUS.get(entity);
    }

    public static void setSatellitePlayBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        setSatellitePlayBonusActive((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSatellitePlayBonusActive(net.minecraft.world.entity.LivingEntity entity, boolean value) {
        SATELLITE_PLAY_BONUS.set(entity, value);
    }

    public static long getSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getSatellitePlayBonusCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.LivingEntity entity) {
        return SATELLITE_PLAY_BONUS_COOLDOWN_END.get(entity);
    }

    public static void setSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setSatellitePlayBonusCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.LivingEntity entity, long value) {
        SATELLITE_PLAY_BONUS_COOLDOWN_END.set(entity, Math.max(0, value));
    }

    public static int getNancyLuPassiveType(net.minecraft.world.entity.player.Player player) {
        return getNancyLuPassiveType((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getNancyLuPassiveType(net.minecraft.world.entity.LivingEntity player) {
        return NANCY_LU_PASSIVE_TYPE.get(player);
    }

    public static void setNancyLuPassiveType(net.minecraft.world.entity.player.Player player, int value) {
        setNancyLuPassiveType((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuPassiveType(net.minecraft.world.entity.LivingEntity player, int value) {
        NANCY_LU_PASSIVE_TYPE.set(player, Math.max(0, value));
    }

    public static int getNancyLuActiveBonus(net.minecraft.world.entity.player.Player player) {
        return getNancyLuActiveBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getNancyLuActiveBonus(net.minecraft.world.entity.LivingEntity player) {
        return NANCY_LU_ACTIVE_BONUS.get(player);
    }

    public static void setNancyLuActiveBonus(net.minecraft.world.entity.player.Player player, int value) {
        setNancyLuActiveBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuActiveBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        NANCY_LU_ACTIVE_BONUS.set(player, Math.max(0, value));
    }

    public static long getNancyLuActiveBonusUntil(net.minecraft.world.entity.player.Player player) {
        return getNancyLuActiveBonusUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getNancyLuActiveBonusUntil(net.minecraft.world.entity.LivingEntity player) {
        return NANCY_LU_ACTIVE_BONUS_UNTIL.get(player);
    }

    public static void setNancyLuActiveBonusUntil(net.minecraft.world.entity.player.Player player, long value) {
        setNancyLuActiveBonusUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuActiveBonusUntil(net.minecraft.world.entity.LivingEntity player, long value) {
        NANCY_LU_ACTIVE_BONUS_UNTIL.set(player, Math.max(0, value));
    }

    public static long getNancyLuHiddenUntil(net.minecraft.world.entity.player.Player player) {
        return getNancyLuHiddenUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getNancyLuHiddenUntil(net.minecraft.world.entity.LivingEntity player) {
        return NANCY_LU_HIDDEN_UNTIL.get(player);
    }

    public static void setNancyLuHiddenUntil(net.minecraft.world.entity.player.Player player, long value) {
        setNancyLuHiddenUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuHiddenUntil(net.minecraft.world.entity.LivingEntity player, long value) {
        NANCY_LU_HIDDEN_UNTIL.set(player, Math.max(0, value));
    }

    public static int getMimiReturnedCardCount(net.minecraft.world.entity.player.Player player) {
        return getMimiReturnedCardCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getMimiReturnedCardCount(net.minecraft.world.entity.LivingEntity holder) {
        return MIMI_RETURNED_CARD_COUNT.get(holder);
    }

    public static void setMimiReturnedCardCount(net.minecraft.world.entity.player.Player player, int value) {
        setMimiReturnedCardCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMimiReturnedCardCount(net.minecraft.world.entity.LivingEntity holder, int value) {
        MIMI_RETURNED_CARD_COUNT.set(holder, Math.max(0, value));
    }

    public static long getNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.player.Player player) {
        return getNancyLuEnderPearlImmuneUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.LivingEntity player) {
        return NANCY_LU_ENDER_PEARL_IMMUNE_UNTIL.get(player);
    }

    public static void setNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.player.Player player, long value) {
        setNancyLuEnderPearlImmuneUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.LivingEntity player, long value) {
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
        return getFenRecharge((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getFenRecharge(net.minecraft.world.entity.LivingEntity player) {
        return FEN_RECHARGE.get(player);
    }

    public static void setFenRecharge(net.minecraft.world.entity.player.Player player, int value) {
        setFenRecharge((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFenRecharge(net.minecraft.world.entity.LivingEntity player, int value) {
        FEN_RECHARGE.set(player, Math.max(0, value));
    }

    public static long getFenLastBlessingTick(net.minecraft.world.entity.player.Player player) {
        return getFenLastBlessingTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getFenLastBlessingTick(net.minecraft.world.entity.LivingEntity player) {
        return FEN_LAST_BLESSING_TICK.get(player);
    }

    public static void setFenLastBlessingTick(net.minecraft.world.entity.player.Player player, long value) {
        setFenLastBlessingTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFenLastBlessingTick(net.minecraft.world.entity.LivingEntity player, long value) {
        FEN_LAST_BLESSING_TICK.set(player, value);
    }

    // 以毒攻毒:记录生命恢复 II 的触发时刻(中毒 8 秒后)
    public static final AttachedDataKey<Long> FIGHT_POISON_WITH_POISON_REGEN_AT =
            register(AttachedDataKey.builder("fight_poison_with_poison_regen_at", Codec.LONG, () -> 0L).build());

    public static long getFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.player.Player player) {
        return getFightPoisonWithPoisonRegenAt((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.LivingEntity player) {
        return FIGHT_POISON_WITH_POISON_REGEN_AT.get(player);
    }

    public static void setFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.player.Player player, long value) {
        setFightPoisonWithPoisonRegenAt((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.LivingEntity player, long value) {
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
        return getPandamanMaxHealthBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getPandamanMaxHealthBonus(net.minecraft.world.entity.LivingEntity player) {
        return PANDAMAN_MAX_HEALTH_BONUS.get(player);
    }

    public static void setPandamanMaxHealthBonus(net.minecraft.world.entity.player.Player player, int value) {
        setPandamanMaxHealthBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setPandamanMaxHealthBonus(net.minecraft.world.entity.LivingEntity player, int value) {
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
            register(AttachedDataKey.builder("guide_book_given", Codec.BOOL, () -> false).build());

    public static final AttachedDataKey<List<String>> UNLOCKED_SIGN_POTENTIALS =
            register(AttachedDataKey.builder("unlocked_sign_potentials",
                    Codec.STRING.listOf(), () -> List.<String>of()).build());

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

    // ⚠️ 电击手套的「本周期已武装」键 `electric_glove_aoe` 已于 2026-10-05 **整个移除**:
    //    扩散改为绑定「该牌本次造成的那一次伤害」(见 item/chip/ElectricGloveChipItem 类头),
    //    不再存在任何玩家级武装状态 ⇒ 既不需要附件键、也不需要跨线同步键。
    //    旧存档里残留的同名 NBT 不会被读取(本线 Capability 只按本类**已注册**的键读写)⇒ 无副作用。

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

    /** 电磁炮雷击的冷却结束时刻。 */
    public static final AttachedDataKey<Long> RAILGUN_COOLDOWN_END =
            register(AttachedDataKey.builder("railgun_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    public static final AttachedDataKey<Long> ELECTRIC_GLOVE_COOLDOWN_END =
            register(AttachedDataKey.builder("electric_glove_cooldown_end", Codec.LONG, () -> 0L).sync().build());

    /**
     * 游戏大师立牌(ren):最后一次「持有鼠鼠护盾」的世界时刻 —— 被动「鼠鼠救我」的 5 分钟计时基准。
     * 玩家级、**非同步**(仅服务端使用);跨重登继续累加(persisted 于 level.dat 的 Time)。
     */
    public static final AttachedDataKey<Long> REN_SHIELD_LAST_SEEN_TICK =
            register(AttachedDataKey.builder("ren_shield_last_seen_tick", Codec.LONG, () -> 0L).build());

    /**
     * 旧版鼠鼠护盾的普通吸收基线，仅在首次读取旧存档时使用。
     */
    public static final AttachedDataKey<Float> REN_SHIELD_BASELINE_ABSORPTION =
            register(AttachedDataKey.builder("ren_shield_baseline_absorption", Codec.FLOAT, () -> 0.0f).build());

    /** 独立保存护盾剩余生命。负数只用于标记尚未迁移的旧数据。 */
    public static final AttachedDataKey<Float> REN_SHIELD_HEALTH =
            register(AttachedDataKey.builder("ren_shield_health", Codec.FLOAT, () -> -1.0f).build());

    /**
     * 游戏大师立牌(ren):当前那份「抗性提升」是否由本护盾施加(放大器 0 且带此标记才在清空时移除,
     * 玩家的药水或更高等级一律保留)。玩家级、非同步。
     */
    public static final AttachedDataKey<Boolean> REN_SHIELD_OWN_RESISTANCE =
            register(AttachedDataKey.builder("ren_shield_own_resistance", Codec.BOOL, () -> false).build());

    /** 玩家共享的反击层数。保留旧存档键，死亡不继承。 */
    public static final AttachedDataKey<Integer> REN_COUNTER_CHARGES =
            register(AttachedDataKey.builder("ren_counter_charges", Codec.INT, () -> 0).build());

    public static final AttachedDataKey<Integer> FEATHER_ATTACK =
            register(AttachedDataKey.builder("feather_attack", Codec.INT, () -> 0).build());

    public static final AttachedDataKey<Integer> SNAKE_STACKS =
            register(AttachedDataKey.builder("snake_stacks", Codec.INT, () -> 0).build());

    public static final AttachedDataKey<Integer> SPENT_COUNTER_EXTRAS =
            register(AttachedDataKey.builder("spent_counter_extras", Codec.INT, () -> 0).build());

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

    public static long getRailgunCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return RAILGUN_COOLDOWN_END.get(player);
    }

    public static void setRailgunCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        RAILGUN_COOLDOWN_END.set(player, Math.max(0, value));
    }

    public static long getElectricGloveCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return ELECTRIC_GLOVE_COOLDOWN_END.get(player);
    }

    public static void setElectricGloveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        ELECTRIC_GLOVE_COOLDOWN_END.set(player, Math.max(0, value));
    }

    // 蛟龙立牌(mamushi):觉醒层数 / 撕咬加成锁存
    //
    // 与 1.21.1 侧**同名同型、同语义**(先例见上方「白泽赐福」「教主立牌」两段):
    // 只有 mamushi_awakening 是 Tooltip 需要读取的显示值 ⇒ 唯一登记进 SYNCED_KEYS 的键;
    // 另两键纯服务端判定,一律不 .sync()。三个键都**不** .inMemory()(随玩家 NBT 持久化)。
    // ⚠️ mamushi_awakening 需**跨死亡保留**,1.20.1 没有 copyOnDeath():必须加入
    // component/AstralData#onPlayerClone 死亡分支白名单(对应 1.21.1 的 .copyOnDeath()),
    // 并且作为第 3 槽位进入 component/DeathPreservedBonuses(立牌掉落导致的卸载会先清零)。

    /**
     * 蛟龙立牌(mamushi)「觉醒」层数(0..{@code MamushiSignItem.AWAKEN_MAX} 之后继续累加,不回落)。
     *
     * <p>**同步**:立牌 tooltip 的计数行({@code tooltip.astral_dice.sign.mamushi_awaken})要读它,
     * 与 {@code fen_recharge} 同一口径 ⇒ 必须进 {@code SYNCED_KEYS}。
     * **跨死亡保留** ⇒ 同时进 {@link AstralData#onPlayerClone} 白名单与
     * {@link DeathPreservedBonuses} 第 3 槽位(两层缺一不可,理由同 {@code rin_pages})。
     */
    public static final AttachedDataKey<Integer> MAMUSHI_AWAKENING =
            register(AttachedDataKey.builder("mamushi_awakening", Codec.INT, () -> 0).sync().build());

    /**
     * 撕咬加成**锁存**(纯服务端):触发骰神赐福当刻装备了撕咬 ⇒ 置 true;赐福结束时清除。
     *
     * <p>为什么必须锁存:撕咬耐久 1,同一击稍后就会被消耗掉;若不锁存,"加成需要撕咬仍在装备中"
     * 会在加成本该生效的那一刻立即失效(规格 §2.6)。
     * 不 {@code .sync()}、不加入 {@code SYNCED_KEYS}(客户端不参与该判定)。
     */
    public static final AttachedDataKey<Boolean> MAMUSHI_BITE_BONUS_ACTIVE =
            register(AttachedDataKey.builder("mamushi_bite_bonus_active", Codec.BOOL, () -> false).build());

    public static int getMamushiAwakening(net.minecraft.world.entity.player.Player player) {
        return getMamushiAwakening((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getMamushiAwakening(net.minecraft.world.entity.LivingEntity entity) {
        return MAMUSHI_AWAKENING.get(entity);
    }

    public static void setMamushiAwakening(net.minecraft.world.entity.player.Player player, int value) {
        setMamushiAwakening((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMamushiAwakening(net.minecraft.world.entity.LivingEntity entity, int value) {
        MAMUSHI_AWAKENING.set(entity, Math.max(0, value));
    }

    /**
     * 金鲤立牌(souri)「觉醒」层数(0..{@code SouriSignManager.AWAKENING_MAX})。
     *
     * <p>**同步**:立牌 tooltip 的计数行({@code tooltip.astral_dice.sign.souri_awakening})要读它
     * ⇒ 与 {@code mamushi_awakening} 同一口径,必须进 {@code SYNCED_KEYS}。
     * **跨死亡保留** ⇒ 同时进 {@link AstralData#onPlayerClone} 白名单与
     * {@link DeathPreservedBonuses} 第 9 槽位(两层缺一不可,理由同 {@code rin_pages})。
     */
    public static final AttachedDataKey<Integer> SOURI_AWAKENING =
            register(AttachedDataKey.builder("souri_awakening", Codec.INT, () -> 0).sync().build());

    /**
     * 金鲤立牌(souri)「金鳞」层数(0..{@code SouriGoldScaleEffect.MAX_STACKS})。
     *
     * <p>**同步**:tooltip 计数行({@code tooltip.astral_dice.sign.souri_gold_scale})与
     * 客户端 HUD 镜像都要读它 ⇒ 必须进 {@code SYNCED_KEYS}。
     * **跨死亡保留** ⇒ 同 {@code rin_pages},白名单 + 第 10 槽位两层都要。
     */
    public static final AttachedDataKey<Integer> SOURI_GOLD_SCALES =
            register(AttachedDataKey.builder("souri_gold_scales", Codec.INT, () -> 0).sync().build());

    public static int getSouriAwakening(net.minecraft.world.entity.player.Player player) {
        return SOURI_AWAKENING.get(player);
    }

    public static void setSouriAwakening(net.minecraft.world.entity.player.Player player, int value) {
        SOURI_AWAKENING.set(player, Math.max(0, value));
    }

    public static int getSouriGoldScales(net.minecraft.world.entity.player.Player player) {
        return getSouriGoldScales((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSouriGoldScales(net.minecraft.world.entity.LivingEntity player) {
        return SOURI_GOLD_SCALES.get(player);
    }

    public static void setSouriGoldScales(net.minecraft.world.entity.player.Player player, int value) {
        setSouriGoldScales((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSouriGoldScales(net.minecraft.world.entity.LivingEntity player, int value) {
        SOURI_GOLD_SCALES.set(player, Math.max(0, value));
    }

    public static boolean getMamushiBiteBonusActive(net.minecraft.world.entity.player.Player player) {
        return getMamushiBiteBonusActive((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean getMamushiBiteBonusActive(net.minecraft.world.entity.LivingEntity entity) {
        return MAMUSHI_BITE_BONUS_ACTIVE.get(entity);
    }

    public static void setMamushiBiteBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        setMamushiBiteBonusActive((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMamushiBiteBonusActive(net.minecraft.world.entity.LivingEntity entity, boolean value) {
        MAMUSHI_BITE_BONUS_ACTIVE.set(entity, value);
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
        return getSherryReasoningLayers((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSherryReasoningLayers(net.minecraft.world.entity.LivingEntity player) {
        return SHERRY_REASONING_LAYERS.get(player);
    }

    public static void setSherryReasoningLayers(net.minecraft.world.entity.player.Player player, int value) {
        setSherryReasoningLayers((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSherryReasoningLayers(net.minecraft.world.entity.LivingEntity player, int value) {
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
        return getSherryReasoningTargets((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getSherryReasoningTargets(net.minecraft.world.entity.LivingEntity player) {
        return SHERRY_REASONING_TARGETS.get(player);
    }

    public static void setSherryReasoningTargets(net.minecraft.world.entity.player.Player player, String value) {
        setSherryReasoningTargets((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSherryReasoningTargets(net.minecraft.world.entity.LivingEntity player, String value) {
        SHERRY_REASONING_TARGETS.set(player, value == null ? "" : value);
    }

    //  人偶师立牌(hanna,2026-09-21)

    /**
     * 人偶师立牌(hanna)「人偶制作」**层数真值**(0..{@code HannaSignItem.MAX_CRAFT − 1} = 0..6;
     * 达到 7 时由立牌**归零并转为「人偶完成」**,故本键**永不为 7**)。
     *
     * <p>层数的 HUD 显示走 {@code effect/HannaDollCraftEffect} 的镜像效果(层数 = {@code amplifier + 1})。
     * <b>不 {@code .sync()}</b> —— 客户端 tooltip 的层数计数器读的是**已同步的效果实例**,不读本键。
     *
     * <p><b>不跨死亡保留</b>:技能原文未声明死亡保留 ⇒ 按"未声明即不保留"的既定口径处理
     * (同「精密技巧」等未声明死亡保留的附件),故**不**进 {@code AstralData#onPlayerClone} 白名单、
     * 也**不**占 {@code DeathPreservedBonuses} 槽位。
     */
    public static final AttachedDataKey<Integer> HANNA_DOLL_CRAFT_LAYERS =
            register(AttachedDataKey.builder("hanna_doll_craft_layers", Codec.INT, () -> 0).build());

    /** 人偶师立牌(hanna)「人偶完成」状态(「人偶制作」满 7 层归零转换而来;卸下立牌时清除)。不 {@code .sync()}。 */
    public static final AttachedDataKey<Boolean> HANNA_DOLL_COMPLETE =
            register(AttachedDataKey.builder("hanna_doll_complete", Codec.BOOL, () -> false).build());

    /** 人偶师立牌(hanna)被动「幻想千金」的 1:00 触发冷却截止刻(绝对 gameTime;只用于掷出 6 点)。仅服务端。 */
    public static final AttachedDataKey<Long> HANNA_FANTASY_COOLDOWN_END =
            register(AttachedDataKey.builder("hanna_fantasy_cooldown_end", Codec.LONG, () -> 0L).build());

    /** 路过友方发币与制作人偶共用此间隔，掷 6 单独计时。 */
    public static final AttachedDataKey<Long> HANNA_PASS_COOLDOWN_END =
            register(AttachedDataKey.builder("hanna_pass_cooldown_end", Codec.LONG, () -> 0L).build());

    /** 人偶师立牌(hanna)被动「挚友祝福」的 1:00 触发冷却截止刻(与「幻想千金」各自独立)。仅服务端。 */
    public static final AttachedDataKey<Long> HANNA_BLESSING_COOLDOWN_END =
            register(AttachedDataKey.builder("hanna_blessing_cooldown_end", Codec.LONG, () -> 0L).build());

    public static int getHannaDollCraftLayers(net.minecraft.world.entity.player.Player player) {
        return getHannaDollCraftLayers((LivingEntity) player);
    }

    public static int getHannaDollCraftLayers(LivingEntity holder) {
        return HANNA_DOLL_CRAFT_LAYERS.get(holder);
    }

    public static void setHannaDollCraftLayers(net.minecraft.world.entity.player.Player player, int value) {
        setHannaDollCraftLayers((LivingEntity) player, value);
    }

    public static void setHannaDollCraftLayers(LivingEntity holder, int value) {
        HANNA_DOLL_CRAFT_LAYERS.set(holder, Math.max(0, value));
    }

    public static boolean getHannaDollComplete(net.minecraft.world.entity.player.Player player) {
        return getHannaDollComplete((LivingEntity) player);
    }

    public static boolean getHannaDollComplete(LivingEntity holder) {
        return HANNA_DOLL_COMPLETE.get(holder);
    }

    public static void setHannaDollComplete(net.minecraft.world.entity.player.Player player, boolean value) {
        setHannaDollComplete((LivingEntity) player, value);
    }

    public static void setHannaDollComplete(LivingEntity holder, boolean value) {
        HANNA_DOLL_COMPLETE.set(holder, value);
    }

    public static long getHannaFantasyCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getHannaFantasyCooldownEnd((LivingEntity) player);
    }

    public static long getHannaFantasyCooldownEnd(LivingEntity holder) {
        return HANNA_FANTASY_COOLDOWN_END.get(holder);
    }

    public static void setHannaFantasyCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setHannaFantasyCooldownEnd((LivingEntity) player, value);
    }

    public static void setHannaFantasyCooldownEnd(LivingEntity holder, long value) {
        HANNA_FANTASY_COOLDOWN_END.set(holder, Math.max(0L, value));
    }

    public static long getHannaPassCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getHannaPassCooldownEnd((LivingEntity) player);
    }

    public static long getHannaPassCooldownEnd(LivingEntity holder) {
        return HANNA_PASS_COOLDOWN_END.get(holder);
    }

    public static void setHannaPassCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setHannaPassCooldownEnd((LivingEntity) player, value);
    }

    public static void setHannaPassCooldownEnd(LivingEntity holder, long value) {
        HANNA_PASS_COOLDOWN_END.set(holder, Math.max(0L, value));
    }

    public static long getHannaBlessingCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getHannaBlessingCooldownEnd((LivingEntity) player);
    }

    public static long getHannaBlessingCooldownEnd(LivingEntity holder) {
        return HANNA_BLESSING_COOLDOWN_END.get(holder);
    }

    public static void setHannaBlessingCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setHannaBlessingCooldownEnd((LivingEntity) player, value);
    }

    public static void setHannaBlessingCooldownEnd(LivingEntity holder, long value) {
        HANNA_BLESSING_COOLDOWN_END.set(holder, Math.max(0L, value));
    }

    /**
     * 「飞星」筹码(紫色飞星 / 金色飞星)的 **共享**触发冷却截止刻(绝对 gameTime)。
     * <p>两枚筹码同时装备时共用同一计时器 ⇒ 只此一键。该计时器**不创建任何效果**,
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
        return getMegasResupplyNextTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getMegasResupplyNextTick(net.minecraft.world.entity.LivingEntity holder) {
        return MEGAS_RESUPPLY_NEXT_TICK.get(holder);
    }

    public static void setMegasResupplyNextTick(net.minecraft.world.entity.player.Player player, long value) {
        setMegasResupplyNextTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMegasResupplyNextTick(net.minecraft.world.entity.LivingEntity holder, long value) {
        MEGAS_RESUPPLY_NEXT_TICK.set(holder, Math.max(0L, value));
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
            SYNCED_KEYS.add(REPULSION_CYCLE_BONUS);
            SYNCED_KEYS.add(EMA_CYCLE_BONUS);
            SYNCED_KEYS.add(EFFECT_CARD_COOLDOWN_END);
            SYNCED_KEYS.add(EFFECT_CARD_COOLDOWN_DURATION);
            SYNCED_KEYS.add(HEALING_POINTS);
            SYNCED_KEYS.add(KOMACHI_DAMAGE_BONUS);
            SYNCED_KEYS.add(KOMACHI_USE_COUNT);
            SYNCED_KEYS.add(MAGIC_TOME_USE_COUNT);
            // 立牌玩家级状态复合键(B2):客户端要读的 cooldown_end 已折叠进它 ⇒ 必须进登录快照。
            SYNCED_KEYS.add(SIGN_STATE);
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
            SYNCED_KEYS.add(ELECTRIC_GLOVE_COOLDOWN_END);
            SYNCED_KEYS.add(RIN_PAGES);
            SYNCED_KEYS.add(PANDAMAN_MAX_HEALTH_BONUS);
            SYNCED_KEYS.add(NANCY_LU_PASSIVE_TYPE);
            // 蛟龙立牌(mamushi):仅觉醒层数需客户端可见(tooltip 计数行);另两键纯服务端
            SYNCED_KEYS.add(MAMUSHI_AWAKENING);
            // 超天酱/地雷女立牌(kangel/ame,2026-10-16):三个计数器行真值需客户端可见;
            // 另两键(kangel_fan_targets / ame_love_gain_cd_end)纯服务端,不登记。
            SYNCED_KEYS.add(KANGEL_FAN_COUNT);
            SYNCED_KEYS.add(AME_LOVE_LAYERS);
            SYNCED_KEYS.add(AME_LOVE_CAP);
            // 商店冷却 / 抽奖盒冷却(Jade 悬浮框倒计时):方块无 BlockEntity ⇒ 1.20.1 的 Jade
            // 只能读同步值,故这三个键必须进登录快照(否则重登后冷却中也不显示该行)。
            SYNCED_KEYS.add(SHOP_TRANSFER_COOLDOWN_END);
            SYNCED_KEYS.add(CHIP_SHOP_STATE);
            SYNCED_KEYS.add(CHIP_RESEARCH);
            SYNCED_KEYS.add(PACK_RESEARCH);
            SYNCED_KEYS.add(PACK_VALUES);
            SYNCED_KEYS.add(EVENT_DRAWER_COOLDOWN_UNTIL);
            // 金鲤立牌(souri,2026-11-09):两个计数器行的真值都要客户端可见(tooltip + HUD 镜像)
            SYNCED_KEYS.add(SOURI_AWAKENING);
            SYNCED_KEYS.add(SOURI_GOLD_SCALES);
            SYNCED_KEYS.add(HIRO_GROWTH);
            SYNCED_KEYS.add(ALANA_PASSIVE_BONUS);
            SYNCED_KEYS.add(Z3000_ATTACK_STACKS);
            SYNCED_KEYS.add(SYKES_ATTACK_BONUS);
        }
        return SYNCED_KEYS;
    }

    public static long getRenShieldLastSeenTick(net.minecraft.world.entity.player.Player player) {
        return getRenShieldLastSeenTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getRenShieldLastSeenTick(net.minecraft.world.entity.LivingEntity holder) {
        return REN_SHIELD_LAST_SEEN_TICK.get(holder);
    }

    public static void setRenShieldLastSeenTick(net.minecraft.world.entity.player.Player player, long value) {
        setRenShieldLastSeenTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldLastSeenTick(net.minecraft.world.entity.LivingEntity holder, long value) {
        REN_SHIELD_LAST_SEEN_TICK.set(holder, Math.max(0L, value));
    }

    public static float getRenShieldBaselineAbsorption(net.minecraft.world.entity.player.Player player) {
        return getRenShieldBaselineAbsorption((net.minecraft.world.entity.LivingEntity) player);
    }

    public static float getRenShieldBaselineAbsorption(net.minecraft.world.entity.LivingEntity holder) {
        return REN_SHIELD_BASELINE_ABSORPTION.get(holder);
    }

    public static void setRenShieldBaselineAbsorption(net.minecraft.world.entity.player.Player player, float value) {
        setRenShieldBaselineAbsorption((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldBaselineAbsorption(net.minecraft.world.entity.LivingEntity holder, float value) {
        REN_SHIELD_BASELINE_ABSORPTION.set(holder, Math.max(0.0F, value));
    }

    public static float getRenShieldHealth(net.minecraft.world.entity.player.Player player) {
        return getRenShieldHealth((net.minecraft.world.entity.LivingEntity) player);
    }

    public static float getRenShieldHealth(net.minecraft.world.entity.LivingEntity holder) {
        return REN_SHIELD_HEALTH.get(holder);
    }

    public static void setRenShieldHealth(net.minecraft.world.entity.player.Player player, float value) {
        setRenShieldHealth((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldHealth(net.minecraft.world.entity.LivingEntity holder, float value) {
        REN_SHIELD_HEALTH.set(holder, Math.max(0.0F, value));
    }

    public static boolean isRenShieldOwnResistance(net.minecraft.world.entity.player.Player player) {
        return isRenShieldOwnResistance((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isRenShieldOwnResistance(net.minecraft.world.entity.LivingEntity holder) {
        return REN_SHIELD_OWN_RESISTANCE.get(holder);
    }

    public static void setRenShieldOwnResistance(net.minecraft.world.entity.player.Player player, boolean value) {
        setRenShieldOwnResistance((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldOwnResistance(net.minecraft.world.entity.LivingEntity holder, boolean value) {
        REN_SHIELD_OWN_RESISTANCE.set(holder, value);
    }

    // 登录时合并旧版闪避反击牌的余额。新授予的层数统一写入 REN_COUNTER_CHARGES。
    public static final AttachedDataKey<Integer> DODGE_COUNTER_CHARGES =
            register(AttachedDataKey.builder("dodge_counter_charges", Codec.INT, () -> 0).build());

    public static int getDodgeCounterCharges(Player player) {
        return DODGE_COUNTER_CHARGES.get(player);
    }

    public static void setDodgeCounterCharges(Player player, int value) {
        DODGE_COUNTER_CHARGES.set(player, value);
    }

    public static int getRenCounterCharges(net.minecraft.world.entity.player.Player player) {
        return getRenCounterCharges((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getRenCounterCharges(net.minecraft.world.entity.LivingEntity player) {
        return REN_COUNTER_CHARGES.get(player);
    }

    public static void setRenCounterCharges(net.minecraft.world.entity.player.Player player, int value) {
        setRenCounterCharges((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenCounterCharges(net.minecraft.world.entity.LivingEntity player, int value) {
        REN_COUNTER_CHARGES.set(player, Math.max(0, value));
    }

    public static int getFeatherAttack(net.minecraft.world.entity.player.Player player) {
        return getFeatherAttack((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getFeatherAttack(net.minecraft.world.entity.LivingEntity player) {
        return FEATHER_ATTACK.get(player);
    }

    public static void setFeatherAttack(net.minecraft.world.entity.player.Player player, int value) {
        setFeatherAttack((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFeatherAttack(net.minecraft.world.entity.LivingEntity player, int value) {
        FEATHER_ATTACK.set(player, Math.max(0, value));
    }

    public static int getSnakeStacks(net.minecraft.world.entity.player.Player player) {
        return getSnakeStacks((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSnakeStacks(net.minecraft.world.entity.LivingEntity player) {
        return SNAKE_STACKS.get(player);
    }

    public static void setSnakeStacks(net.minecraft.world.entity.player.Player player, int value) {
        setSnakeStacks((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSnakeStacks(net.minecraft.world.entity.LivingEntity player, int value) {
        SNAKE_STACKS.set(player, Math.max(0, value));
    }

    public static int getSpentCounterExtras(net.minecraft.world.entity.player.Player player) {
        return getSpentCounterExtras((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSpentCounterExtras(net.minecraft.world.entity.LivingEntity player) {
        return SPENT_COUNTER_EXTRAS.get(player);
    }

    public static void setSpentCounterExtras(net.minecraft.world.entity.player.Player player, int value) {
        setSpentCounterExtras((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSpentCounterExtras(net.minecraft.world.entity.LivingEntity player, int value) {
        SPENT_COUNTER_EXTRAS.set(player, Math.max(0, value));
    }

    // 风水师立牌(zhao)+ 两张符卡(fu_card / huo_card)

    /**
     * 「白泽赐福」状态机**真值**:是否处于生效期(附件与效果实例两处一致,由玩家级 tick 维持)。
     *
     * <p>与 1.21.1 侧同名同型(规格 §9.1 冻结名)。仅服务端使用(可见载体是效果实例,客户端由原生效果同步),
     * 故不 {@code .sync()}、不加入 {@code SYNCED_KEYS}。
     */
    public static final AttachedDataKey<Boolean> ZHAO_BLESSING_ACTIVE =
            register(AttachedDataKey.builder("zhao_blessing_active", Codec.BOOL, () -> false).build());

    public static boolean isZhaoBlessingActive(net.minecraft.world.entity.LivingEntity player) {
        return ZHAO_BLESSING_ACTIVE.get(player);
    }

    public static void setZhaoBlessingActive(net.minecraft.world.entity.LivingEntity player, boolean value) {
        ZHAO_BLESSING_ACTIVE.set(player, value);
    }

    /**
     * 「白泽赐福」的 **2 分钟倒计时是否已启动**。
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

    public static boolean isZhaoBlessingTimerStarted(net.minecraft.world.entity.LivingEntity player) {
        return ZHAO_BLESSING_TIMER_STARTED.get(player);
    }

    public static void setZhaoBlessingTimerStarted(net.minecraft.world.entity.LivingEntity player, boolean value) {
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

    public static int getZhaoOverflowBonus(net.minecraft.world.entity.LivingEntity player) {
        return ZHAO_OVERFLOW_BONUS.get(player);
    }

    public static void setZhaoOverflowBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        ZHAO_OVERFLOW_BONUS.set(player, Math.max(0, value));
    }

    public static float getZhaoOverflowRemainder(net.minecraft.world.entity.LivingEntity player) {
        return ZHAO_OVERFLOW_REMAINDER.get(player);
    }

    public static void setZhaoOverflowRemainder(net.minecraft.world.entity.LivingEntity player, float value) {
        ZHAO_OVERFLOW_REMAINDER.set(player, Math.max(0.0F, value));
    }

    /**
     * 把一次**溢出治疗量**累加进攻击力加成:整数部分进 {@link #ZHAO_OVERFLOW_BONUS},
     * 小数部分留在 {@link #ZHAO_OVERFLOW_REMAINDER}(下一次溢出可能与余数凑成新的整数点)
     * —— 规格 §5.2「禁止无声丢数」的选项一(余数也存进附件),与 1.21.1 逐字同形。
     */
    public static void addZhaoOverflowBonus(net.minecraft.world.entity.LivingEntity player, float overflow) {
        if (overflow <= 0.0F) return;
        float total = getZhaoOverflowRemainder(player) + overflow;
        int whole = (int) Math.floor(total);
        setZhaoOverflowRemainder(player, total - whole);
        if (whole > 0) {
            setZhaoOverflowBonus(player, getZhaoOverflowBonus(player) + whole);
        }
    }

    /** 溢出加成的**唯一回收动作**(整数 + 余数一并归零;幂等) */
    public static void clearZhaoOverflowBonus(net.minecraft.world.entity.LivingEntity player) {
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
        return getHuoCardNextDamageTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getHuoCardNextDamageTick(net.minecraft.world.entity.LivingEntity entity) {
        return HUO_CARD_NEXT_DAMAGE_TICK.get(entity);
    }

    public static void setHuoCardNextDamageTick(net.minecraft.world.entity.player.Player player, long value) {
        setHuoCardNextDamageTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setHuoCardNextDamageTick(net.minecraft.world.entity.LivingEntity entity, long value) {
        HUO_CARD_NEXT_DAMAGE_TICK.set(entity, Math.max(0L, value));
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

    public static final AttachedDataKey<Integer> REPULSION_CYCLE_BONUS =
            register(AttachedDataKey.builder("repulsion_cycle_bonus", Codec.INT, () -> 0).sync().build());

    public static int getRepulsionCycleBonus(net.minecraft.world.entity.player.Player player) {
        return getRepulsionCycleBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getRepulsionCycleBonus(net.minecraft.world.entity.LivingEntity player) {
        return REPULSION_CYCLE_BONUS.get(player);
    }

    public static void setRepulsionCycleBonus(net.minecraft.world.entity.player.Player player, int count) {
        setRepulsionCycleBonus((net.minecraft.world.entity.LivingEntity) player, count);
    }

    public static void setRepulsionCycleBonus(net.minecraft.world.entity.LivingEntity player, int count) {
        REPULSION_CYCLE_BONUS.set(player, count);
    }

    public static final AttachedDataKey<Integer> HIRO_START_OVER =
            register(AttachedDataKey.builder("hiro_start_over", Codec.INT, () -> 0).build());

    public static final AttachedDataKey<Integer> HIRO_GROWTH =
            register(AttachedDataKey.builder("hiro_growth", Codec.INT, () -> 0).build());

    public static final AttachedDataKey<Optional<HiroRevival>> HIRO_REVIVAL =
            register(AttachedDataKey.builder("hiro_revival", HiroRevival.OPTIONAL_CODEC, Optional::empty).build());

    public static final AttachedDataKey<Optional<UUID>> HIRO_MARK_OWNER =
            register(AttachedDataKey.builder("hiro_mark_owner", UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static final AttachedDataKey<Integer> EMA_CYCLE_BONUS =
            register(AttachedDataKey.builder("ema_cycle_bonus", Codec.INT, () -> 0).sync().build());

    public static int getEmaCycleBonus(net.minecraft.world.entity.LivingEntity holder) {
        return EMA_CYCLE_BONUS.get(holder);
    }

    public static void setEmaCycleBonus(net.minecraft.world.entity.LivingEntity holder, int count) {
        EMA_CYCLE_BONUS.set(holder, count);
    }

    public static final AttachedDataKey<Integer> EMA_TEAMMATE_EQUIP =
            register(AttachedDataKey.builder("ema_teammate_equip", Codec.INT, () -> 0).build());

    public static int getEmaTeammateEquip(net.minecraft.world.entity.LivingEntity holder) {
        return EMA_TEAMMATE_EQUIP.get(holder);
    }

    public static void setEmaTeammateEquip(net.minecraft.world.entity.LivingEntity holder, int count) {
        EMA_TEAMMATE_EQUIP.set(holder, count);
    }


    public static int getFuCardCycleBonus(net.minecraft.world.entity.player.Player player) {
        return getFuCardCycleBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getFuCardCycleBonus(net.minecraft.world.entity.LivingEntity player) {
        return FU_CARD_CYCLE_BONUS.get(player);
    }

    // 计数器只增不减(归零由周期清理负责),此处仅钳制非负
    public static void setFuCardCycleBonus(net.minecraft.world.entity.player.Player player, int value) {
        setFuCardCycleBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFuCardCycleBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        FU_CARD_CYCLE_BONUS.set(player, Math.max(0, value));
    }

    // 教主立牌(teru):主动「降神」+ 被动「狐光」
    //
    // 与 1.21.1 侧**同名同型、同语义**(先例见上方「白泽赐福」段):真值全部在**被指定目标**身上,
    // 施法者侧只有「狐光层数」「当前目标指针」「攻击加成镜像缓存」三个派生/持有值。
    // 全部键仅服务端使用(可见载体是效果实例,客户端由原生效果同步)⇒ 一律不 {@code .sync()}、
    // 不加入 {@link #SYNCED_KEYS}。
    // ⚠️ {@code teru_huguang_layers} 与 {@code teru_equip_watermark} 需**跨死亡保留**,1.20.1 侧
    // 没有 {@code copyOnDeath()}:必须加入 {@code component/AstralData#onPlayerClone} 死亡分支的白名单
    // (对应 1.21.1 的 {@code .copyOnDeath()})。

    /**
     * 降神**施加者**的 UUID(挂在被指定目标身上)= 降神是否生效的**唯一真值**(非空即生效中)。
     * 目标死亡/登出/重登一律走 {@code TeruSignItem#endDescent} 收敛。
     */
    public static final AttachedDataKey<Optional<UUID>> TERU_DESCENT_CASTER =
            register(AttachedDataKey.builder("teru_descent_caster",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getTeruDescentCaster(net.minecraft.world.entity.LivingEntity player) {
        return TERU_DESCENT_CASTER.get(player);
    }

    public static void setTeruDescentCaster(net.minecraft.world.entity.LivingEntity player, Optional<UUID> value) {
        TERU_DESCENT_CASTER.set(player, value);
    }

    /** 降神给施法者的攻击力加成快照 = ⌈目标攻击力 × 50%⌉(施法瞬间锁定) */
    public static final AttachedDataKey<Integer> TERU_DESCENT_ATK_BONUS =
            register(AttachedDataKey.builder("teru_descent_atk_bonus", Codec.INT, () -> 0).build());

    public static int getTeruDescentAtkBonus(net.minecraft.world.entity.LivingEntity player) {
        return TERU_DESCENT_ATK_BONUS.get(player);
    }

    public static void setTeruDescentAtkBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        TERU_DESCENT_ATK_BONUS.set(player, Math.max(0, value));
    }

    /** 降神给施法者的防御力加成快照 = ⌈目标防御力 × 50%⌉(消费点 = setDefenseArmorBonus,1 防御 = 1÷护甲系数 护甲) */
    public static final AttachedDataKey<Integer> TERU_DESCENT_DEF_BONUS =
            register(AttachedDataKey.builder("teru_descent_def_bonus", Codec.INT, () -> 0).build());

    public static int getTeruDescentDefBonus(net.minecraft.world.entity.LivingEntity player) {
        return TERU_DESCENT_DEF_BONUS.get(player);
    }

    public static void setTeruDescentDefBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        TERU_DESCENT_DEF_BONUS.set(player, Math.max(0, value));
    }

    /**
     * **狐光攻击基数** {@code B = 施加时的施法者攻击力(基础) + ⌈目标攻击力 × 50%⌉}（= 施法者「获得目标 50% 加成后」的快照攻击力;施法瞬间快照）。
     * 目标攻击新目标时的额外攻击 = {@code B + 消耗 1 层后剩余狐光层数}(计入骰战攻击力)。
     */
    public static final AttachedDataKey<Integer> TERU_DESCENT_ATTACK_BASE =
            register(AttachedDataKey.builder("teru_descent_attack_base", Codec.INT, () -> 0).build());

    public static int getTeruDescentAttackBase(net.minecraft.world.entity.LivingEntity player) {
        return TERU_DESCENT_ATTACK_BASE.get(player);
    }

    public static void setTeruDescentAttackBase(net.minecraft.world.entity.LivingEntity player, int value) {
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

    public static boolean isTeruDescentTimerStarted(net.minecraft.world.entity.LivingEntity player) {
        return TERU_DESCENT_TIMER_STARTED.get(player);
    }

    public static void setTeruDescentTimerStarted(net.minecraft.world.entity.LivingEntity player, boolean value) {
        TERU_DESCENT_TIMER_STARTED.set(player, value);
    }

    /** 本次降神期间已被该目标攻击过的目标 UUID 集(逗号分隔;效果结束时清空) */
    public static final AttachedDataKey<String> TERU_DESCENT_NEW_TARGETS =
            register(AttachedDataKey.builder("teru_descent_new_targets", Codec.STRING, () -> "").build());

    public static String getTeruDescentNewTargets(net.minecraft.world.entity.LivingEntity player) {
        return TERU_DESCENT_NEW_TARGETS.get(player);
    }

    public static void setTeruDescentNewTargets(net.minecraft.world.entity.LivingEntity player, String value) {
        TERU_DESCENT_NEW_TARGETS.set(player, value == null ? "" : value);
    }

    /**
     * 狐光层数(0..{@code TeruSignItem.MAX_HUGUANG} = 20;持有者 = 施法者自身)。
     * **跨死亡保留** ⇒ 必须进 {@code AstralData#onPlayerClone} 死亡白名单。
     */
    public static final AttachedDataKey<Integer> TERU_HUGUANG_LAYERS =
            register(AttachedDataKey.builder("teru_huguang_layers", Codec.INT, () -> 0).build());

    public static int getTeruHuguangLayers(net.minecraft.world.entity.player.Player player) {
        return getTeruHuguangLayers((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getTeruHuguangLayers(net.minecraft.world.entity.LivingEntity entity) {
        return TERU_HUGUANG_LAYERS.get(entity);
    }

    public static void setTeruHuguangLayers(net.minecraft.world.entity.player.Player player, int value) {
        setTeruHuguangLayers((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruHuguangLayers(net.minecraft.world.entity.LivingEntity entity, int value) {
        TERU_HUGUANG_LAYERS.set(entity, Math.max(0, value));
    }

    /** 施法者当前降神目标，跨死亡保留。旧存档缺少指针时仍可从在线玩家恢复。 */
    public static final AttachedDataKey<Optional<UUID>> TERU_DESCENT_TARGET =
            register(AttachedDataKey.builder("teru_descent_target",
                    UUIDUtil.CODEC.optionalFieldOf("id").codec(), Optional::empty).build());

    public static Optional<UUID> getTeruDescentTarget(net.minecraft.world.entity.player.Player player) {
        return getTeruDescentTarget((net.minecraft.world.entity.LivingEntity) player);
    }

    public static Optional<UUID> getTeruDescentTarget(net.minecraft.world.entity.LivingEntity entity) {
        return TERU_DESCENT_TARGET.get(entity);
    }

    public static void setTeruDescentTarget(net.minecraft.world.entity.player.Player player, Optional<UUID> value) {
        setTeruDescentTarget((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruDescentTarget(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        TERU_DESCENT_TARGET.set(entity, value);
    }

    /** 施法者侧攻击力加成**镜像缓存**(每 tick 由目标记录派生写入;攻击修饰器唯一读取方) */
    public static final AttachedDataKey<Integer> TERU_ATK_BONUS_CACHE =
            register(AttachedDataKey.builder("teru_atk_bonus_cache", Codec.INT, () -> 0).build());

    public static int getTeruAtkBonusCache(net.minecraft.world.entity.player.Player player) {
        return getTeruAtkBonusCache((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getTeruAtkBonusCache(net.minecraft.world.entity.LivingEntity entity) {
        return TERU_ATK_BONUS_CACHE.get(entity);
    }

    public static void setTeruAtkBonusCache(net.minecraft.world.entity.player.Player player, int value) {
        setTeruAtkBonusCache((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruAtkBonusCache(net.minecraft.world.entity.LivingEntity entity, int value) {
        TERU_ATK_BONUS_CACHE.set(entity, Math.max(0, value));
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
            register(AttachedDataKey.builder("teru_equip_watermark", Codec.STRING, () -> "").build());

    public static String getTeruEquipWatermark(net.minecraft.world.entity.player.Player player) {
        return getTeruEquipWatermark((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getTeruEquipWatermark(net.minecraft.world.entity.LivingEntity entity) {
        return TERU_EQUIP_WATERMARK.get(entity);
    }

    public static void setTeruEquipWatermark(net.minecraft.world.entity.player.Player player, String value) {
        setTeruEquipWatermark((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruEquipWatermark(net.minecraft.world.entity.LivingEntity entity, String value) {
        TERU_EQUIP_WATERMARK.set(entity, value == null ? "" : value);
    }

    //  超天酱立牌(kangel)+ 地雷女立牌(ame)(2026-10-16 冻结规格)
    //
    //  与 1.21.1 侧**同名同型、同语义**(先例见上方「怪力侦探立牌 sherry」段):
    //  ❗ kangel_fan_count / ame_love_layers / ame_love_cap 三个键需**跨死亡保留**
    //     —— 1.21.1 是 AttachmentType.Builder#copyOnDeath(),本线没有该方法,必须同时加入
    //     (a) {@link AstralData#onPlayerClone} 死亡分支白名单,且 (b) {@link DeathPreservedBonuses}
    //     暂存/回写表(死亡时立牌从饰品槽掉出会先触发 onUnequip → clearSignData 清零,**早于**克隆复制;
    //     两层缺一不可,理由同 rin_pages / mamushi_awakening)。kangel_fan_targets 同为 copyOnDeath 键
    //     (用户原话「粉丝数永久有效,且死亡后不会清空」⇒ 目标集必须与计数同进同退),故一并进白名单 +
    //     字符串并行表。
    //  ❗ kangel_fan_count / ame_love_layers / ame_love_cap 需**同步**(客户端 tooltip 的计数器行读它们)
    //     ⇒ 三个键进 SYNCED_KEYS;另两键(目标集 / 30 秒闸门)纯服务端判定,不 .sync()。

    /**
     * 超天酱立牌(kangel)被动「小天使请安」的**粉丝数真值**(0..10,上限见
     * {@code KangelSignItem#MAX_FANS})。
     *
     * <p><b>必须跨死亡保留</b>:用户要求「粉丝数永久有效,且死亡后不会清空。即使目标被击杀,
     * 其拥有的粉丝数一样保留」(玩家拆卸立牌后重置为 0)。目标被击杀**不**减少计数
     * (计数只随「新目标首次登记」增长)。
     *
     * <p><b>需同步</b>:客户端 tooltip 的计数器行读它(与 sherry 推理时间「读已同步效果」的口径不同
     * —— 本立牌同时把粉丝数镜像成 {@code kangel_fan} 效果图标,但**计数器行**取附件真值,
     * 由 {@code ModTooltipHandler} 在客户端直接读)⇒ 必须进 {@code SYNCED_KEYS}。
     */
    public static final AttachedDataKey<Integer> KANGEL_FAN_COUNT =
            register(AttachedDataKey.builder("kangel_fan_count", Codec.INT, () -> 0).sync().build());

    public static int getKangelFanCount(net.minecraft.world.entity.player.Player player) {
        return getKangelFanCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getKangelFanCount(net.minecraft.world.entity.LivingEntity entity) {
        return KANGEL_FAN_COUNT.get(entity);
    }

    public static void setKangelFanCount(net.minecraft.world.entity.player.Player player, int value) {
        setKangelFanCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKangelFanCount(net.minecraft.world.entity.LivingEntity entity, int value) {
        KANGEL_FAN_COUNT.set(entity, Math.max(0, value));
    }

    /**
     * **已登记目标 UUID 集**(逗号分隔) —— 「每个目标对每个超天酱玩家只计 1 个粉丝」的唯一判据。
     *
     * <p>写法与寿命都沿用 {@link #SHERRY_REASONING_TARGETS} 的字符串集口径(超
     * {@code KangelSignItem#MAX_TRACKED_TARGETS} 按最旧淘汰);**卸下立牌即清空**。
     * <b>跨死亡保留</b>(用户原话「粉丝数永久有效,且死亡后不会清空」⇒ 与计数同寿命,
     * 否则重生后计数保留而目标集清空,同一目标会被重复计成新粉丝)。
     * 不 {@code .sync()}、不进 {@code SYNCED_KEYS}:仅服务端判定,客户端不读。
     */
    public static final AttachedDataKey<String> KANGEL_FAN_TARGETS =
            register(AttachedDataKey.builder("kangel_fan_targets", Codec.STRING, () -> "").build());

    public static String getKangelFanTargets(net.minecraft.world.entity.player.Player player) {
        return getKangelFanTargets((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getKangelFanTargets(net.minecraft.world.entity.LivingEntity entity) {
        return KANGEL_FAN_TARGETS.get(entity);
    }

    public static void setKangelFanTargets(net.minecraft.world.entity.player.Player player, String value) {
        setKangelFanTargets((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKangelFanTargets(net.minecraft.world.entity.LivingEntity entity, String value) {
        KANGEL_FAN_TARGETS.set(entity, value == null ? "" : value);
    }

    /**
     * 地雷女立牌(ame)「爱」**层数真值**(0..上限)。**跨死亡保留**(用户原话「爱层数死亡后不会清空」);
     * **卸下清零**(见 {@code AmeSignItem#clearSignData})。层数的 HUD 显示走
     * {@code effect/AmeLoveEffect} 的镜像效果(层数 = {@code amplifier + 1},无限时长)。
     * <b>需同步</b>:客户端 tooltip 的「爱：当前/上限」计数器行读它 ⇒ 进 {@code SYNCED_KEYS}。
     */
    public static final AttachedDataKey<Integer> AME_LOVE_LAYERS =
            register(AttachedDataKey.builder("ame_love_layers", Codec.INT, () -> 0).sync().build());

    public static int getAmeLoveLayers(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveLayers((LivingEntity) player);
    }

    public static int getAmeLoveLayers(LivingEntity holder) {
        return AME_LOVE_LAYERS.get(holder);
    }

    public static void setAmeLoveLayers(net.minecraft.world.entity.player.Player player, int value) {
        setAmeLoveLayers((LivingEntity) player, value);
    }

    public static void setAmeLoveLayers(LivingEntity holder, int value) {
        AME_LOVE_LAYERS.set(holder, Math.max(0, value));
    }

    /** 感情过量摄入的施放快照。支持重登，不随死亡保留。 */
    public static final AttachedDataKey<Integer> AME_LOVE_AT_CAST =
            register(AttachedDataKey.builder("ame_love_at_cast", Codec.INT, () -> 0).build());

    public static int getAmeLoveAtCast(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveAtCast((LivingEntity) player);
    }

    public static int getAmeLoveAtCast(LivingEntity holder) {
        return AME_LOVE_AT_CAST.get(holder);
    }

    public static void setAmeLoveAtCast(net.minecraft.world.entity.player.Player player, int value) {
        setAmeLoveAtCast((LivingEntity) player, value);
    }

    public static void setAmeLoveAtCast(LivingEntity holder, int value) {
        AME_LOVE_AT_CAST.set(holder, Math.max(0, value));
    }

    /**
     * 地雷女立牌(ame)「爱」的**层数上限**(默认 {@code AmeSignItem#AME_LOVE_CAP_DEFAULT} = 4;
     * 主动「感情过量摄入」自然到期后按施放时的层数增长,最高 {@code AmeSignItem#AME_LOVE_CAP_MAX} = 32)。
     * **跨死亡保留**;**卸下清零**回默认值。需同步(同 {@link #AME_LOVE_LAYERS} 的计数器行)。
     */
    public static final AttachedDataKey<Integer> AME_LOVE_CAP =
            register(AttachedDataKey.builder("ame_love_cap", Codec.INT, () -> 4).sync().build());

    public static int getAmeLoveCap(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveCap((LivingEntity) player);
    }

    public static int getAmeLoveCap(LivingEntity holder) {
        return AME_LOVE_CAP.get(holder);
    }

    public static void setAmeLoveCap(net.minecraft.world.entity.player.Player player, int value) {
        setAmeLoveCap((LivingEntity) player, value);
    }

    public static void setAmeLoveCap(LivingEntity holder, int value) {
        AME_LOVE_CAP.set(holder, Math.max(1, value));
    }

    /**
     * 地雷女立牌(ame)「爱」获得闸门的**下次可获层刻**(绝对 gameTime;0 = 无闸门)。
     * 每 {@code AmeSignItem#LOVE_GAIN_INTERVAL_TICKS}(= 30 秒)最多 1 层,
     * **该闸门同时约束一心同体供给方送入的层数**。不跨死亡(重生后闸门归零 ⇒ 立刻可再获 1 层);
     * 不 {@code .sync()}、不进 {@code SYNCED_KEYS}(仅服务端判定,客户端不读)。
     */
    public static final AttachedDataKey<Long> AME_LOVE_GAIN_CD_END =
            register(AttachedDataKey.builder("ame_love_gain_cd_end", Codec.LONG, () -> 0L).build());

    public static long getAmeLoveGainCdEnd(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveGainCdEnd((LivingEntity) player);
    }

    public static long getAmeLoveGainCdEnd(LivingEntity holder) {
        return AME_LOVE_GAIN_CD_END.get(holder);
    }

    public static void setAmeLoveGainCdEnd(net.minecraft.world.entity.player.Player player, long value) {
        setAmeLoveGainCdEnd((LivingEntity) player, value);
    }

    public static void setAmeLoveGainCdEnd(LivingEntity holder, long value) {
        AME_LOVE_GAIN_CD_END.set(holder, Math.max(0L, value));
    }

    private ModAttachments() {
    }

    /** 调酒师：目标选择确认后暂存的目标 UUID（空串 = 无）。选卡取消即清空。 */
    public static final AttachedDataKey<String> JILL_PENDING_TARGET =
            register(AttachedDataKey.builder("jill_pending_target", Codec.STRING, () -> "").build());

    /** 少主：主动「强者怜悯」已选定、等待选卡确认的目标 UUID（空串 = 无；确认/取消/失败即清）。 */
    public static final AttachedDataKey<String> AL_PENDING_TARGET =
            register(AttachedDataKey.builder("al_pending_target", Codec.STRING, () -> "").build());

    /** 调酒师：主动 buff 受惠目标 UUID（空串 = 无；到期/卸下清除）。 */
    public static final AttachedDataKey<String> JILL_BUFF_TARGET =
            register(AttachedDataKey.builder("jill_buff_target", Codec.STRING, () -> "").build());

    /** 调酒师：主动 buff 到期刻（绝对 gameTime；0 = 无）。 */
    public static final AttachedDataKey<Long> JILL_BUFF_END =
            register(AttachedDataKey.builder("jill_buff_end", Codec.LONG, () -> 0L).build());

    /** 多萝西：主动窗口结束刻（0 = 无窗口）。 */
    public static final AttachedDataKey<Long> DOROTHY_WINDOW_END =
            register(AttachedDataKey.builder("dorothy_window_end", Codec.LONG, () -> 0L).sync().build());

    /** 多萝西：窗口内已结算「每人一次」的友方玩家 UUID（"uuid,uuid" 逗号分隔；每次主动施放与窗口结束时清零）。 */
    public static final AttachedDataKey<String> DOROTHY_PARTNERS_ONCE =
            register(AttachedDataKey.builder("dorothy_partners_once", Codec.STRING, () -> "").build());

    /** 多萝西：当前攻击加成总量（窗口内每人 1 点 + 满层转化值）。 */
    public static final AttachedDataKey<Integer> DOROTHY_ATTACK_BONUS =
            register(AttachedDataKey.builder("dorothy_attack_bonus", Codec.INT, () -> 0).sync().build());

    /** 多萝西：被动回血的冷却结束刻。 */
    public static final AttachedDataKey<Long> DOROTHY_HEAL_COOLDOWN_END =
            register(AttachedDataKey.builder("dorothy_heal_cooldown_end", Codec.LONG, () -> 0L).build());

    /** 修女：被动累计攻击加成。 */
    public static final AttachedDataKey<Integer> ALANA_PASSIVE_BONUS =
            register(AttachedDataKey.builder("alana_passive_bonus", Codec.INT, () -> 0).sync().build());

    /** 修女当前被动期间累计扣除的生命值。 */
    public static final AttachedDataKey<Float> ALANA_PASSIVE_DAMAGE_TAKEN =
            register(AttachedDataKey.builder("alana_passive_damage_taken", Codec.FLOAT, () -> 0.0F).build());

    /** 大肥鱼：上一 tick 的精确位置快照（x,y,z；空 = 尚无快照）。仅内存态：登录/重登后重建快照。 */
    public static final AttachedDataKey<List<Double>> DEEPSEEK_LAST_POS =
            register(AttachedDataKey.builder("deepseek_last_pos", Codec.DOUBLE.listOf(), () -> List.<Double>of())
                    .inMemory().build());

    /** 大肥鱼：摸鱼中累计的移动 tick（满 100 解除摸鱼；中途停下不清零）。仅内存态。 */
    public static final AttachedDataKey<Integer> DEEPSEEK_MOVE_TICKS =
            register(AttachedDataKey.builder("deepseek_move_ticks", Codec.INT, () -> 0).inMemory().build());

    /** 大肥鱼：主动攻/防加成结束刻（0 = 无加成）。仅内存态：与瞬态攻/防修饰符同寿命。 */
    public static final AttachedDataKey<Long> DEEPSEEK_BUFF_END =
            register(AttachedDataKey.builder("deepseek_buff_end", Codec.LONG, () -> 0L).inMemory().build());

    /** 大肥鱼：上一次 Curio tick 的 gameTime（0 = 尚未记录）。仅内存态：检测 tick 中断。 */
    public static final AttachedDataKey<Long> DEEPSEEK_LAST_TICK =
            register(AttachedDataKey.builder("deepseek_last_tick", Codec.LONG, () -> 0L).inMemory().build());

    /** 大肥鱼：静止起始刻。 */
    public static final AttachedDataKey<Long> DEEPSEEK_IDLE_SINCE =
            register(AttachedDataKey.builder("deepseek_idle_since", Codec.LONG, () -> 0L).build());

    public static String getJillPendingTarget(net.minecraft.world.entity.player.Player player) {
        return JILL_PENDING_TARGET.get(player);
    }

    public static String getAlPendingTarget(net.minecraft.world.entity.player.Player player) {
        return AL_PENDING_TARGET.get(player);
    }

    public static void setJillPendingTarget(net.minecraft.world.entity.player.Player player, String value) {
        JILL_PENDING_TARGET.set(player, value == null ? "" : value);
    }

    public static void setAlPendingTarget(net.minecraft.world.entity.player.Player player, String value) {
        AL_PENDING_TARGET.set(player, value == null ? "" : value);
    }

    public static String getJillBuffTarget(net.minecraft.world.entity.LivingEntity holder) {
        return JILL_BUFF_TARGET.get(holder);
    }

    public static void setJillBuffTarget(net.minecraft.world.entity.LivingEntity holder, String value) {
        JILL_BUFF_TARGET.set(holder, value == null ? "" : value);
    }

    public static long getJillBuffEnd(net.minecraft.world.entity.LivingEntity holder) {
        return JILL_BUFF_END.get(holder);
    }

    public static void setJillBuffEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        JILL_BUFF_END.set(holder, value);
    }

    public static long getDorothyWindowEnd(net.minecraft.world.entity.player.Player player) {
        return getDorothyWindowEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getDorothyWindowEnd(net.minecraft.world.entity.LivingEntity holder) {
        return DOROTHY_WINDOW_END.get(holder);
    }

    public static void setDorothyWindowEnd(net.minecraft.world.entity.player.Player player, long value) {
        setDorothyWindowEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setDorothyWindowEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        DOROTHY_WINDOW_END.set(holder, value);
    }

    public static int getDorothyAttackBonus(net.minecraft.world.entity.player.Player player) {
        return getDorothyAttackBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getDorothyAttackBonus(net.minecraft.world.entity.LivingEntity holder) {
        return DOROTHY_ATTACK_BONUS.get(holder);
    }

    public static void setDorothyAttackBonus(net.minecraft.world.entity.player.Player player, int value) {
        setDorothyAttackBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setDorothyAttackBonus(net.minecraft.world.entity.LivingEntity holder, int value) {
        DOROTHY_ATTACK_BONUS.set(holder, Math.max(0, value));
    }

    public static void addDorothyAttackBonus(net.minecraft.world.entity.player.Player player, int delta) {
        addDorothyAttackBonus((net.minecraft.world.entity.LivingEntity) player, delta);
    }

    public static void addDorothyAttackBonus(net.minecraft.world.entity.LivingEntity holder, int delta) {
        setDorothyAttackBonus(holder, getDorothyAttackBonus(holder) + delta);
    }

    public static long getDorothyHealCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getDorothyHealCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getDorothyHealCooldownEnd(net.minecraft.world.entity.LivingEntity holder) {
        return DOROTHY_HEAL_COOLDOWN_END.get(holder);
    }

    public static void setDorothyHealCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setDorothyHealCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setDorothyHealCooldownEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        DOROTHY_HEAL_COOLDOWN_END.set(holder, value);
    }

    public static void clearDorothyPartners(net.minecraft.world.entity.player.Player player) {
        clearDorothyPartners((net.minecraft.world.entity.LivingEntity) player);
    }

    public static void clearDorothyPartners(net.minecraft.world.entity.LivingEntity holder) {
        DOROTHY_PARTNERS_ONCE.set(holder, "");
    }

    /**
     * 返回 true 表示该友方玩家本窗口首次结算（每人每窗口一次）。
     *
     * <p>删掉 10 秒节流 —— 「每人每窗口一次」本身已足够防刷（多萝西自己叠层，
     * 不会出现反复刷的情况）；队友拿到的攻击力改由【交际花】效果承载（固定 1:00，与窗口解耦）。
     */
    public static boolean tryTriggerDorothyPartner(net.minecraft.world.entity.player.Player player, UUID other) {
        return tryTriggerDorothyPartner((net.minecraft.world.entity.LivingEntity) player, other);
    }

    public static boolean tryTriggerDorothyPartner(net.minecraft.world.entity.LivingEntity holder, UUID other) {
        String key = other.toString();
        String onceRaw = DOROTHY_PARTNERS_ONCE.get(holder);
        java.util.Set<String> once = new java.util.LinkedHashSet<>();
        if (onceRaw != null && !onceRaw.isEmpty()) {
            for (String part : onceRaw.split(",")) {
                if (!part.isEmpty()) once.add(part);
            }
        }
        // 每人一次：本窗口已结算过该队友 ⇒ 拒绝（窗口重置时 clearDorothyPartners 清零）
        if (once.contains(key)) return false;
        once.add(key);
        StringBuilder onceSb = new StringBuilder();
        for (String p : once) {
            if (onceSb.length() > 0) onceSb.append(',');
            onceSb.append(p);
        }
        DOROTHY_PARTNERS_ONCE.set(holder, onceSb.toString());
        return true;
    }

    public static int getAlanaPassiveBonus(net.minecraft.world.entity.player.Player player) {
        return ALANA_PASSIVE_BONUS.get(player);
    }

    public static void setAlanaPassiveBonus(net.minecraft.world.entity.player.Player player, int value) {
        ALANA_PASSIVE_BONUS.set(player, Math.max(0, value));
    }

    public static float getAlanaPassiveDamageTaken(net.minecraft.world.entity.player.Player player) {
        return ALANA_PASSIVE_DAMAGE_TAKEN.get(player);
    }

    public static void setAlanaPassiveDamageTaken(net.minecraft.world.entity.player.Player player, float value) {
        ALANA_PASSIVE_DAMAGE_TAKEN.set(player, value);
    }

    public static List<Double> getDeepseekLastPos(net.minecraft.world.entity.player.Player player) {
        return DEEPSEEK_LAST_POS.get(player);
    }

    public static void setDeepseekLastPos(net.minecraft.world.entity.player.Player player, List<Double> value) {
        DEEPSEEK_LAST_POS.set(player, value == null ? List.<Double>of() : value);
    }

    public static int getDeepseekMoveTicks(net.minecraft.world.entity.player.Player player) {
        return DEEPSEEK_MOVE_TICKS.get(player);
    }

    public static void setDeepseekMoveTicks(net.minecraft.world.entity.player.Player player, int value) {
        DEEPSEEK_MOVE_TICKS.set(player, Math.max(0, value));
    }

    public static long getDeepseekBuffEnd(net.minecraft.world.entity.player.Player player) {
        return DEEPSEEK_BUFF_END.get(player);
    }

    public static void setDeepseekBuffEnd(net.minecraft.world.entity.player.Player player, long value) {
        DEEPSEEK_BUFF_END.set(player, value);
    }

    public static long getDeepseekLastTick(net.minecraft.world.entity.player.Player player) {
        return DEEPSEEK_LAST_TICK.get(player);
    }

    public static void setDeepseekLastTick(net.minecraft.world.entity.player.Player player, long value) {
        DEEPSEEK_LAST_TICK.set(player, value);
    }

    public static long getDeepseekIdleSince(net.minecraft.world.entity.player.Player player) {
        return DEEPSEEK_IDLE_SINCE.get(player);
    }

    public static void setDeepseekIdleSince(net.minecraft.world.entity.player.Player player, long value) {
        DEEPSEEK_IDLE_SINCE.set(player, value);
    }

    //  垃圾桶立牌(z3000,2026-11-13)
    //  仅服务端判定；攻击层数同步给客户端 tooltip。

    public static final AttachedDataKey<Integer> Z3000_ATTACK_STACKS =
            register(AttachedDataKey.builder("z3000_attack_stacks", Codec.INT, () -> 0).sync().build());

    // 运行态镜像：Attributes.ATTACK_DAMAGE 不向客户端同步，供顶部数值栏读取。
    public static final AttachedDataKey<Integer> SYKES_ATTACK_BONUS =
            register(AttachedDataKey.builder("sykes_attack_bonus", Codec.INT, () -> 0).sync().build());

    public static int getSykesAttackBonus(net.minecraft.world.entity.LivingEntity holder) {
        return holder == null ? 0 : Math.max(0, SYKES_ATTACK_BONUS.get(holder));
    }

    public static void setSykesAttackBonus(net.minecraft.world.entity.LivingEntity holder, int value) {
        if (holder == null) return;
        int next = Math.max(0, value);
        if (getSykesAttackBonus(holder) != next) {
            SYKES_ATTACK_BONUS.set(holder, next);
        }
    }

    public static final AttachedDataKey<Integer> Z3000_HEALTHY_KILLS =
            register(AttachedDataKey.builder("z3000_healthy_kills", Codec.INT, () -> 0).build());

    public static final AttachedDataKey<Long> Z3000_LAST_COOLDOWN_REDUCTION =
            register(AttachedDataKey.builder("z3000_last_cooldown_reduction", Codec.LONG, () -> 0L).build());

    public static int getZ3000AttackStacks(net.minecraft.world.entity.player.Player player) {
        return getZ3000AttackStacks((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getZ3000AttackStacks(net.minecraft.world.entity.LivingEntity holder) {
        return Z3000_ATTACK_STACKS.get(holder);
    }

    public static void setZ3000AttackStacks(net.minecraft.world.entity.player.Player player, int value) {
        setZ3000AttackStacks((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setZ3000AttackStacks(net.minecraft.world.entity.LivingEntity holder, int value) {
        Z3000_ATTACK_STACKS.set(holder, Math.max(0, value));
    }

    public static int getZ3000HealthyKills(net.minecraft.world.entity.player.Player player) {
        return getZ3000HealthyKills((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getZ3000HealthyKills(net.minecraft.world.entity.LivingEntity holder) {
        return Z3000_HEALTHY_KILLS.get(holder);
    }

    public static void setZ3000HealthyKills(net.minecraft.world.entity.player.Player player, int value) {
        setZ3000HealthyKills((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setZ3000HealthyKills(net.minecraft.world.entity.LivingEntity holder, int value) {
        Z3000_HEALTHY_KILLS.set(holder, Math.max(0, value));
    }

    public static long getZ3000LastCooldownReduction(net.minecraft.world.entity.player.Player player) {
        return getZ3000LastCooldownReduction((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getZ3000LastCooldownReduction(net.minecraft.world.entity.LivingEntity holder) {
        return Z3000_LAST_COOLDOWN_REDUCTION.get(holder);
    }

    public static void setZ3000LastCooldownReduction(net.minecraft.world.entity.player.Player player, long value) {
        setZ3000LastCooldownReduction((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setZ3000LastCooldownReduction(net.minecraft.world.entity.LivingEntity holder, long value) {
        Z3000_LAST_COOLDOWN_REDUCTION.set(holder, value);
    }

    /** Read one actor-local deadline with the current platform's NBT API. */
    public static long actorDeadline(net.minecraft.world.entity.LivingEntity actor, String key) {
        return actor.getPersistentData().getLong(key);
    }
}
