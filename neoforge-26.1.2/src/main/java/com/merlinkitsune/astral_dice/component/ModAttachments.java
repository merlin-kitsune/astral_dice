package com.merlinkitsune.astral_dice.component;

import com.merlinkitsune.astral_dice.item.sign.SignReequipState;
import com.merlinkitsune.astral_dice.item.sign.HiroRevival;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.CombatPowerSnapshot;
import com.merlinkitsune.astral_dice.network.CombatPowerSnapshotPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.item.sign.FenSignItem;
import com.merlinkitsune.astral_dice.shop.CardShopShelf;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModAttachments {
    // ⚠️ 26.1.2 迁移:NeoForge 的 AttachmentType.Builder#serialize 已**只接受 MapCodec<T> 或
    // IAttachmentSerializer<T>**(旧的 Codec<T> 重载被删),故本文件所有 `.serialize(<codec>.fieldOf("value"))` 一律包成
    // `<codec>.fieldOf("value")` —— 序列化形状由「裸值」变为「{value: <值>}」。
    // 26.1.2 是新版本线,不存在需要兼容的旧存档;1.21.1 侧写法保持原样(两侧不共享源码)。
    private static final Logger LOGGER = LoggerFactory.getLogger(ModAttachments.class);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, AstralDiceMod.MODID);

    static {
        // 只读取旧存档的磨刀石冷却，保存时丢弃，不再参与战斗。
        ATTACHMENTS.register("whetstone_guard_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                .serialize(Codec.LONG.fieldOf("value"), ignored -> false)
                .build());
    }

    // Transient. A new observer needs the paused fuse, even without the mob's effect list.
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CLAUDE_PAUSED_FUSE =
            ATTACHMENTS.register("claude_paused_fuse", () -> AttachmentType.builder(() -> 0)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<CombatPowerSnapshot>> COMBAT_POWER_SNAPSHOT =
            ATTACHMENTS.register("combat_power_snapshot", () -> AttachmentType.builder(() -> CombatPowerSnapshot.UNAVAILABLE)
                    .build());

    public static CombatPowerSnapshot getCombatPowerSnapshot(Player player) {
        return player.getData(COMBAT_POWER_SNAPSHOT.get());
    }

    public static void resetCombatPowerSnapshot(ServerPlayer player) {
        player.removeData(COMBAT_POWER_SNAPSHOT.get());
    }

    public static void setCombatPowerSnapshot(Player player, CombatPowerSnapshot snapshot) {
        player.setData(COMBAT_POWER_SNAPSHOT.get(), snapshot);
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.connection != null
                && serverPlayer.connection.hasChannel(CombatPowerSnapshotPayload.TYPE)) {
            PacketDistributor.sendToPlayer(serverPlayer,
                    new CombatPowerSnapshotPayload(snapshot.attack(), snapshot.defense()));
        }
    }

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CHIP_RESEARCH =
            ATTACHMENTS.register("chip_research", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static int chipResearch(Player player) {
        return player.getData(CHIP_RESEARCH.get());
    }

    public static void setChipResearch(ServerPlayer player, int mask) {
        player.setData(CHIP_RESEARCH.get(), mask);
    }

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> PACK_RESEARCH =
            ATTACHMENTS.register("pack_research", () -> AttachmentType.builder(() -> 0)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static int packResearch(Player player) {
        return player.getData(PACK_RESEARCH.get());
    }

    public static void setPackResearch(ServerPlayer player, int mask) {
        player.setData(PACK_RESEARCH.get(), mask);
    }

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> PACK_VALUES =
            ATTACHMENTS.register("pack_values", () -> AttachmentType.builder(() -> "")
                    .sync(ByteBufCodecs.STRING_UTF8)
                    .build());

    public static String packValues(Player player) {
        return player.getData(PACK_VALUES.get());
    }

    public static void setPackValues(ServerPlayer player, String mask) {
        player.setData(PACK_VALUES.get(), mask);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> PLAYER_STARLIGHT =
            ATTACHMENTS.register("player_starlight", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 八面骰筹码:骰神赐福触发时累计的骰点总和(每满 8 点 +1 星光,达到 32 星光后归 0)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> EIGHT_SIDED_ROLL_ACCUM =
            ATTACHMENTS.register("eight_sided_roll_accum", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 效果牌:当前周期内已连续出牌数
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> EFFECT_CARD_PLAY_COUNT =
            ATTACHMENTS.register("effect_card_play_count", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 出牌轮一次性追加的出牌数(0/1):由立牌主动技能(忍者「忍术连击」)授予,**仅当前出牌轮有效**——
    // 不是可累积、可跨轮保留的"出牌银行";周期结束时由 EffectCardPeriod 统一清除,
    // 立牌装卸不影响(授予即已消耗)。授予入口见 EffectCardPeriod#grantBonusPlay。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> EFFECT_CARD_BONUS_PLAYS =
            ATTACHMENTS.register("effect_card_bonus_plays", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static int getEffectCardBonusPlays(net.minecraft.world.entity.player.Player player) {
        return getEffectCardBonusPlays((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getEffectCardBonusPlays(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(EFFECT_CARD_BONUS_PLAYS.get()) ? player.getData(EFFECT_CARD_BONUS_PLAYS.get()) : 0;
    }

    public static void setEffectCardBonusPlays(net.minecraft.world.entity.player.Player player, int value) {
        setEffectCardBonusPlays((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setEffectCardBonusPlays(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(EFFECT_CARD_BONUS_PLAYS.get(), Math.max(0, value));
    }

    // 活体书页(effect_card_living_page):本周期活体书页累计的出牌数加成(0,1,2,…)。
    // 每次使用活体书页 +1(可累计;不是"效果存在即 +1"的开关式),周期归零时由 EffectCardPeriod 清除。
    // 注意:与"调查员已用页数"(rin_pages,永久、无上限)无关,不可复用后者做本周期计数。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> LIVING_PAGE_CYCLE_BONUS =
            ATTACHMENTS.register("living_page_cycle_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static int getLivingPageCycleBonus(net.minecraft.world.entity.player.Player player) {
        return getLivingPageCycleBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getLivingPageCycleBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(LIVING_PAGE_CYCLE_BONUS.get()) ? player.getData(LIVING_PAGE_CYCLE_BONUS.get()) : 0;
    }

    // 计数器只增不减(归零由周期清理负责),此处仅钳制非负
    public static void setLivingPageCycleBonus(net.minecraft.world.entity.player.Player player, int value) {
        setLivingPageCycleBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setLivingPageCycleBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(LIVING_PAGE_CYCLE_BONUS.get(), Math.max(0, value));
    }

    // 「符卡-福」(风水师立牌专属牌,2026-09-26 用户裁决 B)本周期专属出牌数计数器:
    // 语义 = **本出牌周期内打出符卡-福的次数**,每次打出 +1(按次累加,不是"每轮一次"的开关式),
    // 与忍者立牌主动的一次性槽位(EFFECT_CARD_BONUS_PLAYS)**彻底解耦** —— 两者可叠加。
    // 由 EffectCardPeriod#grantFuCardBonusPlay 写入、getMaxAllowed 计入 extra(受 min(9, 1+extra) 封顶)、
    // clearRoundBonuses 周期归零;**不复用** LIVING_PAGE_CYCLE_BONUS(那是活体书页的计数)。
    // .sync 依据:客户端预检 BaseEffectCardItem#isBlockedOnClient → EffectCardPeriod#isBurstFull
    // → getMaxAllowed 需要在本轮上限上看到同一份额外出牌数(否则客户端会误判"已打满"),
    // 与 EFFECT_CARD_BONUS_PLAYS / LIVING_PAGE_CYCLE_BONUS 两个同级计数器同址同步。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> FU_CARD_CYCLE_BONUS =
            ATTACHMENTS.register("fu_card_cycle_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> REPULSION_CYCLE_BONUS =
            ATTACHMENTS.register("repulsion_cycle_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static int getRepulsionCycleBonus(net.minecraft.world.entity.player.Player player) {
        return getRepulsionCycleBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getRepulsionCycleBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(REPULSION_CYCLE_BONUS.get()) ? player.getData(REPULSION_CYCLE_BONUS.get()) : 0;
    }

    public static void setRepulsionCycleBonus(net.minecraft.world.entity.player.Player player, int count) {
        setRepulsionCycleBonus((net.minecraft.world.entity.LivingEntity) player, count);
    }

    public static void setRepulsionCycleBonus(net.minecraft.world.entity.LivingEntity player, int count) {
        player.setData(REPULSION_CYCLE_BONUS.get(), count);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> HIRO_START_OVER =
            ATTACHMENTS.register("hiro_start_over", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> HIRO_GROWTH =
            ATTACHMENTS.register("hiro_growth", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_INT)
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<HiroRevival>>> HIRO_REVIVAL =
            ATTACHMENTS.register("hiro_revival", () -> AttachmentType.<Optional<HiroRevival>>builder(Optional::empty)
                    .serialize(HiroRevival.OPTIONAL_CODEC.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> HIRO_MARK_OWNER =
            ATTACHMENTS.register("hiro_mark_owner", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> EMA_CYCLE_BONUS =
            ATTACHMENTS.register("ema_cycle_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static int getEmaCycleBonus(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(EMA_CYCLE_BONUS.get()) ? holder.getData(EMA_CYCLE_BONUS.get()) : 0;
    }

    public static void setEmaCycleBonus(net.minecraft.world.entity.LivingEntity holder, int count) {
        holder.setData(EMA_CYCLE_BONUS.get(), count);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> EMA_TEAMMATE_EQUIP =
            ATTACHMENTS.register("ema_teammate_equip", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static int getEmaTeammateEquip(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(EMA_TEAMMATE_EQUIP.get()) ? holder.getData(EMA_TEAMMATE_EQUIP.get()) : 0;
    }

    public static void setEmaTeammateEquip(net.minecraft.world.entity.LivingEntity holder, int count) {
        holder.setData(EMA_TEAMMATE_EQUIP.get(), count);
    }


    public static int getFuCardCycleBonus(net.minecraft.world.entity.player.Player player) {
        return getFuCardCycleBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getFuCardCycleBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(FU_CARD_CYCLE_BONUS.get()) ? player.getData(FU_CARD_CYCLE_BONUS.get()) : 0;
    }

    public static void setFuCardCycleBonus(net.minecraft.world.entity.player.Player player, int value) {
        setFuCardCycleBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFuCardCycleBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(FU_CARD_CYCLE_BONUS.get(), Math.max(0, value));
    }

    // 效果牌公共冷却的到期游戏刻。每次成功出牌时更新，重置轮次时清零。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> EFFECT_CARD_COOLDOWN_END =
            ATTACHMENTS.register("effect_card_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    // 记录本次实际时长，仅供冷却遮罩使用。途中增减充能不改变本轮进度比例。
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> EFFECT_CARD_COOLDOWN_DURATION =
            ATTACHMENTS.register("effect_card_cooldown_duration", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    // 史莱姆立牌:上次受击触发被动的游戏刻，-1 表示从未触发。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> LULU_LAST_HURT_TICK =
            ATTACHMENTS.register("lulu_last_hurt_tick", () -> AttachmentType.builder(() -> -1L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getLuluLastHurtTick(net.minecraft.world.entity.player.Player player) {
        return player.getData(LULU_LAST_HURT_TICK.get());
    }

    public static void setLuluLastHurtTick(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(LULU_LAST_HURT_TICK.get(), value);
    }

    // 抽奖盒(event_drawer):上次购买后的冷却结束时刻(level.getGameTime() + 6000,即 5:00;
    // now < until 表示冷却中,0 = 无冷却)。判定在服务端,随 .sync 下发供客户端预检/显示。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> EVENT_DRAWER_COOLDOWN_UNTIL =
            ATTACHMENTS.register("event_drawer_cooldown_until", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .copyOnDeath()
                    .build());

    public static long getEventDrawerCooldownUntil(net.minecraft.world.entity.player.Player player) {
        return player.getData(EVENT_DRAWER_COOLDOWN_UNTIL.get());
    }

    public static void setEventDrawerCooldownUntil(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(EVENT_DRAWER_COOLDOWN_UNTIL.get(), value);
    }

    // 抽奖盒(event_drawer):上次**投入空白筹码**的时刻(level.getGameTime();0 = 从未投入)。
    // 用途 = 投入间隔(2400t = 2:00,与筹码商店 ChipShopBlock#BLANK_INSERT_COOLDOWN_TICKS 同口径),
    // 0 兼作「从未投入」哨兵 ⇒ 首次投入不参与冷却判定。判定只在服务端,故**不 .sync**。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> EVENT_DRAWER_BLANK_INSERT_AT =
            ATTACHMENTS.register("event_drawer_blank_insert_at", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static long getEventDrawerBlankInsertAt(net.minecraft.world.entity.player.Player player) {
        return player.getData(EVENT_DRAWER_BLANK_INSERT_AT.get());
    }

    public static void setEventDrawerBlankInsertAt(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(EVENT_DRAWER_BLANK_INSERT_AT.get(), value);
    }

    // 玩家和女仆各自保存治愈层数，装备补给只结算给玩家。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> HEALING_POINTS =
            ATTACHMENTS.register("healing_points", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    public static int getHealingPoints(net.minecraft.world.entity.LivingEntity holder) {
        return Math.max(0, Math.min(AstralGameplayConstants.MAX_HEALING, holder.getData(HEALING_POINTS.get())));
    }

    public static void setHealingPoints(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(HEALING_POINTS.get(), Math.max(0, Math.min(AstralGameplayConstants.MAX_HEALING, value)));
    }

    // 治愈周期的服务端截止刻，0 表示未开始。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> HEALING_TIMER_END =
            ATTACHMENTS.register("healing_timer_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getHealingTimerEnd(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(HEALING_TIMER_END.get());
    }

    public static void setHealingTimerEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(HEALING_TIMER_END.get(), Math.max(0, value));
    }


    // 魔法秘典筹码:效果牌使用计数(每使用 3 张复制最后一张)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MAGIC_TOME_USE_COUNT =
            ATTACHMENTS.register("magic_tome_use_count", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 魔法秘典筹码:最后一张使用的效果牌类型(king_power/berserk/unwavering)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> MAGIC_TOME_LAST_CARD =
            ATTACHMENTS.register("magic_tome_last_card", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    // 忍者立牌(komachi):效果牌使用计数(独立于魔法秘典与周期计数,每使用 3 张复制最后一张)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> KOMACHI_USE_COUNT =
            ATTACHMENTS.register("komachi_use_count", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 忍者立牌(komachi):最后一张使用的效果牌类型
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> KOMACHI_LAST_CARD =
            ATTACHMENTS.register("komachi_last_card", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    // 忍者立牌(komachi):效果牌伤害增益(每使用 3 张效果牌 +1,无上限,卸下立牌重置;死亡重生保留)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> KOMACHI_DAMAGE_BONUS =
            ATTACHMENTS.register("komachi_damage_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .copyOnDeath()
                    .build());

    // 小猪存钱罐筹码:效果牌使用计数(每使用 2 张获得 3 星币;卸下筹码重置)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> PIGGY_BANK_USE_COUNT =
            ATTACHMENTS.register("piggy_bank_use_count", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getPiggyBankUseCount(net.minecraft.world.entity.player.Player player) {
        return player.getData(PIGGY_BANK_USE_COUNT.get());
    }

    public static void setPiggyBankUseCount(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(PIGGY_BANK_USE_COUNT.get(), Math.max(0, value));
    }

    // 手电筒-强光筹码:已发放过星光的敌对目标 UUID(逗号分隔;同一目标仅 +1 层星光)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> FLASHLIGHT_GRANTED_TARGETS =
            ATTACHMENTS.register("flashlight_granted_targets", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    public static String getFlashlightGrantedTargets(net.minecraft.world.entity.player.Player player) {
        return player.getData(FLASHLIGHT_GRANTED_TARGETS.get());
    }

    public static void setFlashlightGrantedTargets(net.minecraft.world.entity.player.Player player, String value) {
        player.setData(FLASHLIGHT_GRANTED_TARGETS.get(), value == null ? "" : value);
    }

    public static int getMagicTomeUseCount(net.minecraft.world.entity.player.Player player) {
        return player.getData(MAGIC_TOME_USE_COUNT.get());
    }

    public static void setMagicTomeUseCount(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(MAGIC_TOME_USE_COUNT.get(), Math.max(0, value));
    }

    public static String getMagicTomeLastCard(net.minecraft.world.entity.player.Player player) {
        return player.getData(MAGIC_TOME_LAST_CARD.get());
    }

    public static void setMagicTomeLastCard(net.minecraft.world.entity.player.Player player, String value) {
        player.setData(MAGIC_TOME_LAST_CARD.get(), value);
    }

    public static int getKomachiUseCount(net.minecraft.world.entity.player.Player player) {
        return getKomachiUseCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getKomachiUseCount(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(KOMACHI_USE_COUNT.get());
    }
    public static void setKomachiUseCount(net.minecraft.world.entity.player.Player player, int value) {
        setKomachiUseCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKomachiUseCount(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(KOMACHI_USE_COUNT.get(), Math.max(0, value));
    }

    public static String getKomachiLastCard(net.minecraft.world.entity.player.Player player) {
        return getKomachiLastCard((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getKomachiLastCard(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(KOMACHI_LAST_CARD.get());
    }

    public static void setKomachiLastCard(net.minecraft.world.entity.player.Player player, String value) {
        setKomachiLastCard((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKomachiLastCard(net.minecraft.world.entity.LivingEntity player, String value) {
        player.setData(KOMACHI_LAST_CARD.get(), value);
    }

    public static int getKomachiDamageBonus(net.minecraft.world.entity.player.Player player) {
        return getKomachiDamageBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getKomachiDamageBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(KOMACHI_DAMAGE_BONUS.get()) ? player.getData(KOMACHI_DAMAGE_BONUS.get()) : 0;
    }

    public static void setKomachiDamageBonus(net.minecraft.world.entity.player.Player player, int value) {
        setKomachiDamageBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKomachiDamageBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(KOMACHI_DAMAGE_BONUS.get(), Math.max(0, value));
    }

    // 命运的指引激活截止时刻(gameTime 毫秒? 否:tick)。使用后写入 now+6000;功能检查用 now < until
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> FATE_ACTIVE_UNTIL =
            ATTACHMENTS.register("fate_active_until", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getFateActiveUntil(net.minecraft.world.entity.player.Player player) {
        return getFateActiveUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getFateActiveUntil(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(FATE_ACTIVE_UNTIL.get()) ? player.getData(FATE_ACTIVE_UNTIL.get()) : 0L;
    }

    public static void setFateActiveUntil(net.minecraft.world.entity.player.Player player, long value) {
        setFateActiveUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFateActiveUntil(net.minecraft.world.entity.LivingEntity player, long value) {
        player.setData(FATE_ACTIVE_UNTIL.get(), value);
    }

    // 调查员立牌(rin):已使用的活体书页数量(活体书页伤害永久+1 的来源,移除立牌后重置;死亡重生保留)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> RIN_PAGES =
            ATTACHMENTS.register("rin_pages", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .copyOnDeath()
                    .build());

    // 虚弱印记来源:施加该印记的玩家 UUID(仅该玩家获得击杀后奖励,印记结束/目标死亡后清除)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> WEAK_MARK_SOURCE =
            ATTACHMENTS.register("weak_mark_source", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    /** Owner of the ongoing shield. Older shields have no recorded caster. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> REN_SHIELD_CASTER =
            ATTACHMENTS.register("ren_shield_caster", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> JILL_SWIFTNESS_CASTER =
            ATTACHMENTS.register("jill_swiftness_caster", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    public static Optional<UUID> getJillSwiftnessCaster(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(JILL_SWIFTNESS_CASTER.get()) ? holder.getData(JILL_SWIFTNESS_CASTER.get()) : Optional.empty();
    }

    public static void setJillSwiftnessCaster(net.minecraft.world.entity.LivingEntity holder, Optional<UUID> value) {
        holder.setData(JILL_SWIFTNESS_CASTER.get(), value);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> JILL_SWIFTNESS_TARGET =
            ATTACHMENTS.register("jill_swiftness_target", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    public static Optional<UUID> getJillSwiftnessTarget(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(JILL_SWIFTNESS_TARGET.get()) ? holder.getData(JILL_SWIFTNESS_TARGET.get()) : Optional.empty();
    }

    public static void setJillSwiftnessTarget(net.minecraft.world.entity.LivingEntity holder, Optional<UUID> value) {
        holder.setData(JILL_SWIFTNESS_TARGET.get(), value);
    }

    // 保留旧存档的反击来源和护盾分项注册，避免加载时丢失已注册的附件类型。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> REN_COUNTER_CASTER =
            ATTACHMENTS.register("ren_counter_caster", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> REN_SHIELD_COUNTER_CHARGES =
            ATTACHMENTS.register("ren_shield_counter_charges", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static Optional<UUID> getRenShieldCaster(net.minecraft.world.entity.player.Player player) {
        return getRenShieldCaster((net.minecraft.world.entity.LivingEntity) player);
    }

    public static Optional<UUID> getRenShieldCaster(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(REN_SHIELD_CASTER.get());
    }

    public static void setRenShieldCaster(net.minecraft.world.entity.player.Player player, Optional<UUID> caster) {
        setRenShieldCaster((net.minecraft.world.entity.LivingEntity) player, caster);
    }

    public static void setRenShieldCaster(net.minecraft.world.entity.LivingEntity holder, Optional<UUID> caster) {
        holder.setData(REN_SHIELD_CASTER.get(), caster);
    }


    public static Optional<UUID> getWeakMarkSource(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(WEAK_MARK_SOURCE.get());
    }

    public static void setWeakMarkSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        entity.setData(WEAK_MARK_SOURCE.get(), value);
    }

    // 调查目标的施加者 UUID，用于归属击杀事件进度。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> UNDERCOVER_SOURCE =
            ATTACHMENTS.register("undercover_source", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    // 隐匿调查个人进度为 1..4，摘牌或离队时回到 1。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> INVESTIGATION_STAGE =
            ATTACHMENTS.register("investigation_stage", () -> AttachmentType.builder(() -> 1)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 枪匠破绽的施加者，随目标存档。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> MOSES_BROKEN_SOURCE =
            ATTACHMENTS.register("moses_broken_source", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    public static Optional<UUID> getMosesBrokenSource(net.minecraft.world.entity.LivingEntity entity) {
        return entity.hasData(MOSES_BROKEN_SOURCE.get()) ? entity.getData(MOSES_BROKEN_SOURCE.get()) : Optional.empty();
    }

    public static void setMosesBrokenSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        entity.setData(MOSES_BROKEN_SOURCE.get(), value);
    }

    // 手电筒-爆闪筹码:**该玩家**已发放过星光的**目标 UUID 集**(逗号分隔;**玩家级**附件)。
    // 判重粒度 = **玩家 × 目标**:同一目标对不同佩戴者各可发放一次(旧口径的**目标实体级**附件
    // 已随本次改动删除 —— 它让目标被**任何**玩家首次攻击后即置位,后出手的佩戴者拿不到)。
    // 写法沿用同族的玩家级字符串集口径(见 {@link #FLASHLIGHT_GRANTED_TARGETS} / {@link #SHERRY_REASONING_TARGETS});
    // 读写方 = FlashlightBurstChipItem#onAttack,记录上限见该类 MAX_TRACKED_TARGETS(满则不再发放)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> FLASHLIGHT_BURST_TARGETS =
            ATTACHMENTS.register("flashlight_burst_targets", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    public static String getFlashlightBurstTargets(net.minecraft.world.entity.player.Player player) {
        return player.getData(FLASHLIGHT_BURST_TARGETS.get());
    }

    public static void setFlashlightBurstTargets(net.minecraft.world.entity.player.Player player, String value) {
        player.setData(FLASHLIGHT_BURST_TARGETS.get(), value == null ? "" : value);
    }

    // 财运签筹码:当前骰神赐福周期是否已发放过(玩家级,每个赐福周期一次)。
    // 由 DiceCombatEvents 在**骰神赐福新周期开始处**复位(与 cursed_sword_blessing_triggered 同批同处复位),
    // 由 FortuneStickChipItem#onHostileKill 置位(照 CursedSwordChipItem 的「每赐福周期一次」先例)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> FORTUNE_STICK_BLESSING_CLAIMED =
            ATTACHMENTS.register("fortune_stick_blessing_claimed", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean isFortuneStickBlessingClaimed(net.minecraft.world.entity.player.Player player) {
        return player.getData(FORTUNE_STICK_BLESSING_CLAIMED.get());
    }

    public static void setFortuneStickBlessingClaimed(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(FORTUNE_STICK_BLESSING_CLAIMED.get(), value);
    }

    // 深渊试剂筹码:「装备时 +2 治愈点」的装备会话闸门(玩家级,持久化)。
    // ⚠️ 为什么必须持久化:Curios 只持久化 stacks、**不持久化 previousStacks** ⇒ 登录 / 重生 / 切维度后
    //    首 tick 的 prevStack 恒为空栈而槽里有物品,Curios 把这判成一次装备变化并**重放 onEquip**
    //    (与医疗箱 GRANT_BIT / StarLightManager GRANT_BIT 同一根因)⇒ "空槽守卫"挡不住,会重复加分。
    // 仅记录本次装备实际发放过层数。重生保留的装备由 HealingManager 阻止重放。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> ABYSS_REAGENT_GRANTED =
            ATTACHMENTS.register("abyss_reagent_granted", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean hasAbyssReagentGrant(net.minecraft.world.entity.player.Player player) {
        return player.getData(ABYSS_REAGENT_GRANTED.get());
    }

    /** 申领装备闸门:未申领过则置位并返回 true,已申领过(重复 onEquip / Curios 重放)返回 false。 */
    public static boolean claimAbyssReagentGrant(net.minecraft.world.entity.player.Player player) {
        if (hasAbyssReagentGrant(player)) return false;
        player.setData(ABYSS_REAGENT_GRANTED.get(), true);
        return true;
    }

    /** 释放装备闸门(卸下 / 死亡时调用,与 {@link #claimAbyssReagentGrant} 配对)。 */
    public static void releaseAbyssReagentGrant(net.minecraft.world.entity.player.Player player) {
        if (hasAbyssReagentGrant(player)) {
            player.setData(ABYSS_REAGENT_GRANTED.get(), false);
        }
    }

    public static Optional<UUID> getUndercoverSource(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(UNDERCOVER_SOURCE.get());
    }

    public static void setUndercoverSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        entity.setData(UNDERCOVER_SOURCE.get(), value);
    }

    public static int getInvestigationStage(net.minecraft.world.entity.player.Player player) {
        return getInvestigationStage((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getInvestigationStage(net.minecraft.world.entity.LivingEntity holder) {
        return Math.max(1, Math.min(4, holder.getData(INVESTIGATION_STAGE.get())));
    }

    public static void setInvestigationStage(net.minecraft.world.entity.player.Player player, int value) {
        setInvestigationStage((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setInvestigationStage(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(INVESTIGATION_STAGE.get(), Math.max(1, Math.min(4, value)));
    }

    public static int getStarlight(net.minecraft.world.entity.LivingEntity living) {
        int raw = living.getData(PLAYER_STARLIGHT.get());
        int value = Math.max(0, Math.min(AstralGameplayConstants.STARLIGHT_CAP, raw));
        if (raw > value && !living.level().isClientSide()) {
            migrateStarlightGrants(living, raw);
            living.setData(PLAYER_STARLIGHT.get(), value);
        }
        return value;
    }

    public static void setStarlight(net.minecraft.world.entity.LivingEntity living, int value) {
        if (living instanceof ServerPlayer) migrateStarlightGrants(living, living.getData(PLAYER_STARLIGHT.get()));
        value = Math.max(0, Math.min(AstralGameplayConstants.STARLIGHT_CAP, value));
        living.setData(PLAYER_STARLIGHT.get(), value);
    }

    private static void migrateStarlightGrants(net.minecraft.world.entity.LivingEntity living, int previousValue) {
        if (previousValue > AstralGameplayConstants.STARLIGHT_CAP && living instanceof ServerPlayer player) {
            StarLightManager.trimEquipGrantsForCap(player, previousValue - AstralGameplayConstants.STARLIGHT_CAP);
        }
    }

    public static int getEightSidedAccum(net.minecraft.world.entity.player.Player player) {
        return player.getData(EIGHT_SIDED_ROLL_ACCUM.get());
    }

    public static void setEightSidedAccum(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(EIGHT_SIDED_ROLL_ACCUM.get(), value);
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SignReequipState>> SIGN_REEQUIP =
            ATTACHMENTS.register("sign_reequip", () -> AttachmentType.builder(() -> SignReequipState.EMPTY)
                    .serialize(SignReequipState.CODEC.fieldOf("value"))
                    .copyOnDeath().build());

    public static SignReequipState getSignReequip(Player player) {
        return player.getData(SIGN_REEQUIP.get());
    }

    public static void setSignReequip(Player player, SignReequipState state) {
        player.setData(SIGN_REEQUIP.get(), state);
    }

    // NeoForge 会对存档中未注册的附件报错。只读取旧数据，保存时舍弃，不同步也不公开访问器。
    static {
        ATTACHMENTS.register("sign_ready_type", () -> AttachmentType.builder(() -> 0)
                .serialize(Codec.INT.fieldOf("value"), ignored -> false).build());
        ATTACHMENTS.register("sign_ready_expire", () -> AttachmentType.builder(() -> 0L)
                .serialize(Codec.LONG.fieldOf("value"), ignored -> false).build());
    }

    // 冷却和生效期统一保存到 sign_state，登录时迁移仍有意义的旧字段。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SignState>> SIGN_STATE =
            ATTACHMENTS.register("sign_state", () -> AttachmentType.builder(() -> SignState.EMPTY)
                    .serialize(SignState.CODEC.fieldOf("value"))
                    .sync(SignState.STREAM_CODEC)
                    .copyOnDeath()
                    .build());

    private static SignState signState(net.minecraft.world.entity.player.Player player) {
        SignState state = player.getData(SIGN_STATE.get());
        return state == null ? SignState.EMPTY : state;
    }

    private static void updateSignState(net.minecraft.world.entity.player.Player player,
                                        java.util.function.UnaryOperator<SignState> update) {
        SignState current = signState(player);
        SignState next = update.apply(current);
        // 值未变则不写(等价于旧实现"写同一个值",但省掉无谓的存档/同步开销)
        if (!next.equals(current)) {
            player.setData(SIGN_STATE.get(), next);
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
        String legacyLockSign = player.getData(SIGN_ACTIVE_LOCK_SIGN.get());
        SignState legacy = new SignState(
                player.getData(SIGN_ACTIVE_COOLDOWN_END.get()),
                player.getData(SIGN_ACTIVE_MAX_COOLDOWN.get()),
                legacyLockSign == null ? "" : legacyLockSign,
                player.getData(SIGN_ACTIVE_LOCK_END.get()),
                player.getData(SIGN_ACTIVE_REDUCTION_POOL.get()),
                player.getData(SIGN_ACTIVE_LOCK_GRACE_END.get()),
                player.getData(SIGN_ACTIVE_LOCK_PLAYED.get()),
                player.getData(SIGN_ACTIVE_LOCK_LAST_SEEN.get()));
        if (SignState.EMPTY.equals(legacy)) return;
        player.setData(SIGN_STATE.get(), legacy);
        LOGGER.info("AP_SIGN_STATE_MIGRATED:player={}:from=legacy", player.getGameProfile().name());
    }

    // 立牌主动技能冷却结束时刻(玩家级,不受立牌装卸影响;0 表示无冷却)。
    // 注册保留(旧存档可读 + 迁移来源);读写一律走 sign_state。
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SIGN_ACTIVE_COOLDOWN_END =
            ATTACHMENTS.register("sign_active_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getSignActiveCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_cooldown_end();
    }

    public static void setSignActiveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveCooldownEnd(value));
    }

    // 卡牌商店:大酬宾促销窗口结束时刻(gameTime 绝对值;0/已过期 = 不在促销期)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SHOP_PROMOTION_UNTIL =
            ATTACHMENTS.register("shop_promotion_until", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static long getShopPromotionUntil(net.minecraft.world.entity.player.Player player) {
        return player.getData(SHOP_PROMOTION_UNTIL.get());
    }

    public static void setShopPromotionUntil(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(SHOP_PROMOTION_UNTIL.get(), value);
    }

    // 卡牌商店:二级转账的玩家级冷却结束时刻(gameTime;60 秒;跨界面/跨商店保留)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SHOP_TRANSFER_COOLDOWN_END =
            ATTACHMENTS.register("shop_transfer_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static long getShopTransferCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(SHOP_TRANSFER_COOLDOWN_END.get());
    }

    public static void setShopTransferCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(SHOP_TRANSFER_COOLDOWN_END.get(), value);
    }

    // 卡牌商店:「本轮已经转账过」(2026-10-26 用户裁决:买牌 / 星光兑换只开换架周期,**不**锁转账;
    // 转账锁独立成这一位 —— 只有本轮真的转过账才锁,到点换架时随周期一起清零)。
    // 仅服务端权威;客户端经菜单 DataSlot[9] 同步读,不在玩家附件层 .sync()。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SHOP_TRANSFER_USED =
            ATTACHMENTS.register("shop_transfer_used", () -> AttachmentType.builder(() -> Boolean.FALSE)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static boolean isShopTransferUsed(net.minecraft.world.entity.player.Player player) {
        return player.getData(SHOP_TRANSFER_USED.get());
    }

    public static void setShopTransferUsed(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(SHOP_TRANSFER_USED.get(), value);
    }

    // 卡牌商店:货架存档(任务O §1.3,2026-10-09 用户裁决「重新进店不得刷新卡牌」)。改造前货架只活在菜单字段里,
    // 开店时无条件重抽 ⇒ 关店再开店就换一批;现在货架落在这里(随玩家存档持久化),只有「沙漏归 0」那一刻
    // (服务端 tick: shop/CardShopCycleTicker)或大酬宾事件才会重抽覆写,开店只读(shop/CardShopShelf)。
    // 仅服务端使用,不同步客户端(客户端照旧靠货架槽位同步读同一批卡)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CardShopShelf>> SHOP_SHELF =
            ATTACHMENTS.register("shop_shelf", () -> AttachmentType.builder(() -> CardShopShelf.EMPTY)
                    .serialize(CardShopShelf.CODEC.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    // 筹码商店:候选与运行态存档(2026-10-12 用户裁决 Q9/R16「未购买退出 ⇒ 候选逐字不变」)。
    // 与 SHOP_SHELF 完全同型:菜单只读、重抽入口只有三处(shop/ChipShopOpener#ensureOffers 的进店补抽、
    // ChipShopMenu#handleRefresh、购买成功)。
    // 刷新次数**不再随时间自动恢复**(2026-10-24 用户裁决,原时间驱动的自动恢复 ticker 已整个删除);
    // 现有两条来源 = 铁砧取走升星成品(event/AnvilUpgradeHandler#onAnvilRepair 授予 1 次)
    // + 方块投入空白筹码(ChipShopBlock)。
    // .copyOnDeath() 依据:死亡若回默认值就等于「自动补满到初值」,与「死亡也不能把状态重置」冲突;
    // 同时保证旧存档里已攒下的次数(可能 > 初值)跨死亡保留。forge-1.20.1 侧对应 AstralData 的 kept 白名单。
    // 仅服务端使用,不同步客户端(客户端靠菜单隐藏槽位读同一批候选 + DataSlot 读价格/次数/品质码)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ChipShopState>> CHIP_SHOP_STATE =
            ATTACHMENTS.register("chip_shop_state", () -> AttachmentType.builder(() -> ChipShopState.EMPTY)
                    .serialize(ChipShopState.CODEC.fieldOf("value"))
                    .copyOnDeath()
                    .build());


    // 立牌主动技能"本次冷却实际使用的最大冷却 tick"(路线 A:所有减免方一律读它作基准,不再各自重算;
    // 0 表示缺失/无冷却,减免方回退旧行为;仅服务端使用,无需同步客户端)。
    // ① 直接开始冷却时，与 SignState 中的冷却结束时间一起写入。
    // ② 进入"锁定(生效中)"态时先写入基准(锁定期间减免方照旧读它并累加进 SIGN_ACTIVE_REDUCTION_POOL),
    //    冷却起点火时再改写为扣池后的实际冷却 effective = max(0, 基准 − 池)。
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SIGN_ACTIVE_MAX_COOLDOWN =
            ATTACHMENTS.register("sign_active_max_cooldown", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getSignActiveMaxCooldown(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_max_cooldown();
    }

    public static void setSignActiveMaxCooldown(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveMaxCooldown(value));
    }

    // 立牌主动技能「本次冷却基准的**未折电池**版本」:与 SIGN_ACTIVE_MAX_COOLDOWN 在同一处写入,
    // 记录施放时立牌的基础冷却，跳过额外电池的减免。
    // 用途 = 命运指引卡把「最大冷却」减半时的基准 —— 电池只作用于立牌主动冷却本身,
    // 不得连带砍掉本卡的减半收益。仅服务端使用,故不 .sync()(0 = 缺失,读取方按老存档回退)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SIGN_ACTIVE_MAX_COOLDOWN_BASE =
            ATTACHMENTS.register("sign_active_max_cooldown_base", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static long getSignActiveMaxCooldownBase(net.minecraft.world.entity.player.Player player) {
        return player.getData(SIGN_ACTIVE_MAX_COOLDOWN_BASE.get());
    }

    public static void setSignActiveMaxCooldownBase(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(SIGN_ACTIVE_MAX_COOLDOWN_BASE.get(), value);
    }

    // ===== 立牌主动技能"三态化"(可用 / 锁定-生效中 / 冷却)的玩家级状态 =====
    // 2026-09-25 用户裁决(第二批):主动技能施加的"带时长效果/自身计时器"跑完之前处于**锁定(生效中)**态,
    // 期间按键无效;锁定结束**必起冷却**(无空档)。全部键仅服务端使用(判定只在服务端 performSkill /
    // 各减免方 / 玩家级 tick),故一律不 .sync()(客户端 tooltip 不显示"生效中",保持零客户端改动)。

    // 锁定态标记:正在生效中的主动所属立牌的**物品注册 id**("" = 未锁定)。判定见 BaseSignItem#isSignActiveLocked
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> SIGN_ACTIVE_LOCK_SIGN =
            ATTACHMENTS.register("sign_active_lock_sign", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    // 锁定态的硬上界:触发时刻算定的"本技能施加的全部计时器到期刻取 max"
    // (0 = 无自身计时器,仅忍者使用——其锁定跟随出牌周期,由周期完全重置结束)
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SIGN_ACTIVE_LOCK_END =
            ATTACHMENTS.register("sign_active_lock_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 锁定期间累计的冷却减免池(tick):锁定结束起冷却时一次性抵扣并归零
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SIGN_ACTIVE_REDUCTION_POOL =
            ATTACHMENTS.register("sign_active_reduction_pool", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 忍者立牌专用:宽限到期刻(触发主动时刻 + 1:00;0 = 宽限已失效/不适用)
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SIGN_ACTIVE_LOCK_GRACE_END =
            ATTACHMENTS.register("sign_active_lock_grace_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 忍者立牌专用:本次锁定/宽限期内是否已出过任何效果牌(true = 宽限保险失效,遵循出牌周期)
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SIGN_ACTIVE_LOCK_PLAYED =
            ATTACHMENTS.register("sign_active_lock_played", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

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
    // 仅服务端使用(与上面 5 个锁定键同性质),故一律不 .sync()。
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SIGN_ACTIVE_LOCK_LAST_SEEN =
            ATTACHMENTS.register("sign_active_lock_last_seen", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getSignActiveLockLastSeen(net.minecraft.world.entity.player.Player player) {
        return signState(player).sign_active_lock_last_seen();
    }

    public static void setSignActiveLockLastSeen(net.minecraft.world.entity.player.Player player, long value) {
        updateSignState(player, state -> state.withSignActiveLockLastSeen(value));
    }

    // 保留旧键的解码，登录后从存档清除。
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> LEGACY_SIGN_ACTIVE_LOCK_INTERRUPTED =
            ATTACHMENTS.register("sign_active_lock_interrupted", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static void clearLegacySignLockInterruption(Player player) {
        player.removeData(LEGACY_SIGN_ACTIVE_LOCK_INTERRUPTED.get());
    }

    // 末影骰子:不死图腾效果冷却结束时刻(玩家级,0 表示未进入冷却)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> ENDER_DIE_TOTEM_COOLDOWN_END =
            ATTACHMENTS.register("ender_die_totem_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    public static long getEnderDieTotemCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(ENDER_DIE_TOTEM_COOLDOWN_END.get());
    }

    public static void setEnderDieTotemCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(ENDER_DIE_TOTEM_COOLDOWN_END.get(), value);
    }

    // 跃迁引擎:传送门/Waystone 传送获得充能的共享冷却结束时刻(玩家级,0 表示无冷却;仅服务端使用)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> WARP_ENGINE_PORTAL_COOLDOWN_END =
            ATTACHMENTS.register("warp_engine_portal_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getWarpEnginePortalCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(WARP_ENGINE_PORTAL_COOLDOWN_END.get());
    }

    public static void setWarpEnginePortalCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(WARP_ENGINE_PORTAL_COOLDOWN_END.get(), value);
    }

    // 效果牌出牌周期计时相关
    public static int getEffectCardPlayCount(net.minecraft.world.entity.player.Player player) {
        return getEffectCardPlayCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getEffectCardPlayCount(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(EFFECT_CARD_PLAY_COUNT.get()) ? player.getData(EFFECT_CARD_PLAY_COUNT.get()) : 0;
    }

    public static void setEffectCardPlayCount(net.minecraft.world.entity.player.Player player, int value) {
        setEffectCardPlayCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setEffectCardPlayCount(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(EFFECT_CARD_PLAY_COUNT.get(), value);
    }

    public static long getEffectCardCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getEffectCardCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getEffectCardCooldownEnd(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(EFFECT_CARD_COOLDOWN_END.get()) ? player.getData(EFFECT_CARD_COOLDOWN_END.get()) : 0L;
    }

    public static void setEffectCardCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setEffectCardCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static long getEffectCardCooldownDuration(net.minecraft.world.entity.player.Player player) {
        return player.hasData(EFFECT_CARD_COOLDOWN_DURATION.get())
                ? player.getData(EFFECT_CARD_COOLDOWN_DURATION.get()) : 0L;
    }

    public static void setEffectCardCooldownEnd(net.minecraft.world.entity.LivingEntity player, long value) {
        if (player instanceof net.minecraft.server.level.ServerPlayer) {
            long duration = value > 0 ? Math.max(0L, value - player.level().getGameTime()) : 0L;
            player.setData(EFFECT_CARD_COOLDOWN_DURATION.get(), duration);
        }
        player.setData(EFFECT_CARD_COOLDOWN_END.get(), value);
    }

    public static int getRinPages(net.minecraft.world.entity.player.Player player) {
        return getRinPages((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getRinPages(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(RIN_PAGES.get()) ? player.getData(RIN_PAGES.get()) : 0;
    }

    public static void setRinPages(net.minecraft.world.entity.player.Player player, int value) {
        setRinPages((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRinPages(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(RIN_PAGES.get(), value);
    }

    // === 新筹码附件(魔法箭袋/缓冲盾牌/星币锤) ===

    // 魔法箭袋筹码:是否已记录"本次使用的效果牌"(一次触发周期内)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> MAGIC_QUIVER_TRACKING =
            ATTACHMENTS.register("magic_quiver_tracking", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    // 魔法箭袋筹码:记录的**本次使用**的效果牌类型(living_page/railgun/... 由 cardTypeId 给出)
    // ⚠️ 附件注册 id 仍为历史名 `magic_quiver_first_card`(2026-10-15 语义由「第一张」改为
    //    「本次使用的那张」,刻意**不改 key** 以保留既有存档中的值)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> MAGIC_QUIVER_LAST_CARD =
            ATTACHMENTS.register("magic_quiver_first_card", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    // 魔法箭袋筹码:触发冷却结束时刻(1 分钟;0 表示无冷却)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MAGIC_QUIVER_COOLDOWN_END =
            ATTACHMENTS.register("magic_quiver_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 缓冲盾牌筹码:触发冷却结束时刻(1 分钟;0 表示无冷却)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> BUFFER_SHIELD_COOLDOWN_END =
            ATTACHMENTS.register("buffer_shield_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 星币锤筹码:本次骰神赐福的攻击力加成(进入赐福时设置,赐福结束/卸下清除)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> STAR_COIN_HAMMER_BONUS =
            ATTACHMENTS.register("star_coin_hammer_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 「装备时获得 N 层星光」类筹码/立牌的**发放闸门**(位掩码;位含义见 StarLightManager.GRANT_BIT_*)。
    // 为什么需要:Curios 只持久化 stacks、**不持久化 previousStacks** ⇒ 登录 / 重生 / 切维度后
    // 首 tick 的 prevStack 恒为空栈而槽里有物品,Curios 会把这判成一次装备变化并**重放 onEquip**
    // (1.21.1 curios 9.5.1 的 tick 轮询 / 1.20.1 5.14.1 同构)。所以"空槽守卫"挡不住这条路径
    // (重放时它恰好就是空栈),只有玩家级、持久化的闸门能区分"真的新装上"与"登录重放"。
    // 必须持久化(随附件存档)且**不 `.sync()`**(仅服务端判定,客户端不读)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> STARLIGHT_EQUIP_GRANT_FLAGS =
            ATTACHMENTS.register("starlight_equip_grant_flags", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 「装备时获得 N 层星光」的**发放账本**:每枚 4 bit 存「本次装备**实际**获得的星光量」(0..15),
    // 槽位顺序 = `StarLightManager.GRANT_BIT_*` 的位号(bit0 → 最低 4 bit)。
    // 为什么必须记账:「卸除即扣除」这条**全筹码底线**要按实际值扣 —— 星光已到上限时装备**一点没涨**,
    // 照名义值扣就是白扣玩家自己攒的星光。必须持久化且**不 `.sync()`**(仅服务端判定)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> STARLIGHT_EQUIP_GRANT_AMOUNTS =
            ATTACHMENTS.register("starlight_equip_grant_amounts", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 医疗箱筹码「装备触发」的**发放闸门**(位掩码;位含义见 HealingManager.GRANT_BIT_MEDKIT_*)。
    // 为什么需要:Curios 只持久化 stacks、**不持久化 previousStacks** ⇒ 登录 / 重生 / 切维度后首 tick 的
    // prevStack 恒为空栈而槽里有物品,Curios 会把这判成一次装备变化并**重放 onEquip** ⇒ "空槽守卫"挡不住。
    // 闸门的作用是把「Curios 重放」与「我们自己发起的生命周期触发」**二选一**(否则同一时点会触发两次)。
    // 必须持久化(随附件存档)且**不 `.sync()`/不进 SYNCED_KEYS**(仅服务端判定,客户端不读)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MEDKIT_EQUIP_GRANT_FLAGS =
            ATTACHMENTS.register("medkit_equip_grant_flags", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 医疗箱筹码「装备触发」的**发放账本**:每件 4 bit 存「本次装备会话**实际**获得的治愈层数」(0..15),
    // 槽位顺序 = `HealingManager.GRANT_BIT_MEDKIT_*` 的位号(bit0 → 最低 4 bit)。
    // 为什么必须记账:层数已到上限(32)时装备**一点没涨**,照名义值回撤就是白扣玩家自己攒的层数。
    // 必须持久化且**不 `.sync()`/不进 SYNCED_KEYS**(仅服务端判定)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MEDKIT_EQUIP_GRANT_AMOUNTS =
            ATTACHMENTS.register("medkit_equip_grant_amounts", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 诅咒之剑筹码:累计击杀不少于 20 血的敌对目标获得的攻击力加成(只有真正卸下筹码才清除;死亡不清)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CURSED_SWORD_BONUS =
            ATTACHMENTS.register("cursed_sword_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .copyOnDeath()
                    .build());

    // 诅咒之剑筹码:当前骰神赐福期间是否已触发过击杀加成(每个赐福周期最多一次)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> CURSED_SWORD_BLESSING_TRIGGERED =
            ATTACHMENTS.register("cursed_sword_blessing_triggered", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    // 可口糖果筹码:当前效果牌出牌轮次是否已触发过"满血时出牌数+1"(每个轮次最多一次)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> CANDY_CHIP_PLAY_BONUS =
            ATTACHMENTS.register("candy_chip_play_bonus", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .sync(ByteBufCodecs.BOOL)
                    .build());

    // 探天卫星筹码:补充轨道炮冷却结束时刻
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SATELLITE_GIVE_COOLDOWN_END =
            ATTACHMENTS.register("satellite_give_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 探天卫星筹码:当前效果牌出牌轮次是否已触发过"使用轨道炮后出牌数+1"(每轮最多一次;
    // 触发时机受 SATELLITE_PLAY_BONUS_COOLDOWN_END 限制,每 1:00 至多触发一次)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SATELLITE_PLAY_BONUS =
            ATTACHMENTS.register("satellite_play_bonus", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .sync(ByteBufCodecs.BOOL)
                    .build());

    // 探天卫星筹码:"使用轨道炮后出牌数+1"的触发冷却结束时刻(每 1:00 至多触发一次;0 表示无冷却)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SATELLITE_PLAY_BONUS_COOLDOWN_END =
            ATTACHMENTS.register("satellite_play_bonus_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    // 骇客立牌:被动类型(0=无,1=攻击,2=防御)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> NANCY_LU_PASSIVE_TYPE =
            ATTACHMENTS.register("nancy_lu_passive_type", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 骇客立牌:主动"远程侵入"攻击力加成数值
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> NANCY_LU_ACTIVE_BONUS =
            ATTACHMENTS.register("nancy_lu_active_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 骇客立牌:主动攻击力加成结束时刻
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> NANCY_LU_ACTIVE_BONUS_UNTIL =
            ATTACHMENTS.register("nancy_lu_active_bonus_until", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 骇客立牌:主动"完全隐身"结束时刻
    // (同步到客户端:client/NancyLuClientEvents 据此在隐身期间取消自身渲染)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> NANCY_LU_HIDDEN_UNTIL =
            ATTACHMENTS.register("nancy_lu_hidden_until", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    // 看板娘立牌:被动"主动技能返还"累计的战斗牌数量(每累计 25 张返还战斗牌获得一个随机筹码)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MIMI_RETURNED_CARD_COUNT =
            ATTACHMENTS.register("mimi_returned_card_count", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    // 骇客立牌:末影珍珠传送伤害免疫结束时刻
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> NANCY_LU_ENDER_PEARL_IMMUNE_UNTIL =
            ATTACHMENTS.register("nancy_lu_ender_pearl_immune_until", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getMagicQuiverCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(MAGIC_QUIVER_COOLDOWN_END.get());
    }

    public static void setMagicQuiverCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(MAGIC_QUIVER_COOLDOWN_END.get(), value);
    }

    public static long getBufferShieldCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(BUFFER_SHIELD_COOLDOWN_END.get());
    }

    public static void setBufferShieldCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(BUFFER_SHIELD_COOLDOWN_END.get(), value);
    }

    public static int getStarCoinHammerBonus(net.minecraft.world.entity.player.Player player) {
        return player.getData(STAR_COIN_HAMMER_BONUS.get());
    }

    public static void setStarCoinHammerBonus(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(STAR_COIN_HAMMER_BONUS.get(), Math.max(0, value));
    }

    public static int getStarlightEquipGrantFlags(net.minecraft.world.entity.player.Player player) {
        return getStarlightEquipGrantFlags((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getStarlightEquipGrantFlags(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(STARLIGHT_EQUIP_GRANT_FLAGS.get());
    }

    public static void setStarlightEquipGrantFlags(net.minecraft.world.entity.player.Player player, int value) {
        setStarlightEquipGrantFlags((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setStarlightEquipGrantFlags(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(STARLIGHT_EQUIP_GRANT_FLAGS.get(), value);
    }

    public static int getStarlightEquipGrantAmounts(net.minecraft.world.entity.player.Player player) {
        return player.getData(STARLIGHT_EQUIP_GRANT_AMOUNTS.get());
    }

    public static void setStarlightEquipGrantAmounts(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(STARLIGHT_EQUIP_GRANT_AMOUNTS.get(), value);
    }

    public static int getMedkitEquipGrantFlags(net.minecraft.world.entity.player.Player player) {
        return player.getData(MEDKIT_EQUIP_GRANT_FLAGS.get());
    }

    public static void setMedkitEquipGrantFlags(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(MEDKIT_EQUIP_GRANT_FLAGS.get(), value);
    }

    public static int getMedkitEquipGrantAmounts(net.minecraft.world.entity.player.Player player) {
        return player.getData(MEDKIT_EQUIP_GRANT_AMOUNTS.get());
    }

    public static void setMedkitEquipGrantAmounts(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(MEDKIT_EQUIP_GRANT_AMOUNTS.get(), value);
    }

    public static int getCursedSwordBonus(net.minecraft.world.entity.player.Player player) {
        return Math.max(0, Math.min(AstralGameplayConstants.CURSED_SWORD_CAP, player.getData(CURSED_SWORD_BONUS.get())));
    }

    public static void setCursedSwordBonus(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(CURSED_SWORD_BONUS.get(), Math.max(0, Math.min(AstralGameplayConstants.CURSED_SWORD_CAP, value)));
    }

    public static boolean getCursedSwordBlessingTriggered(net.minecraft.world.entity.player.Player player) {
        return player.getData(CURSED_SWORD_BLESSING_TRIGGERED.get());
    }

    public static void setCursedSwordBlessingTriggered(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(CURSED_SWORD_BLESSING_TRIGGERED.get(), value);
    }

    public static boolean isCandyChipPlayBonusActive(net.minecraft.world.entity.player.Player player) {
        return player.getData(CANDY_CHIP_PLAY_BONUS.get());
    }

    public static void setCandyChipPlayBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(CANDY_CHIP_PLAY_BONUS.get(), value);
    }

    public static long getSatelliteGiveCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getSatelliteGiveCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getSatelliteGiveCooldownEnd(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(SATELLITE_GIVE_COOLDOWN_END.get());
    }

    public static void setSatelliteGiveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setSatelliteGiveCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSatelliteGiveCooldownEnd(net.minecraft.world.entity.LivingEntity entity, long value) {
        entity.setData(SATELLITE_GIVE_COOLDOWN_END.get(), Math.max(0, value));
    }

    public static boolean isSatellitePlayBonusActive(net.minecraft.world.entity.player.Player player) {
        return isSatellitePlayBonusActive((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isSatellitePlayBonusActive(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(SATELLITE_PLAY_BONUS.get());
    }

    public static void setSatellitePlayBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        setSatellitePlayBonusActive((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSatellitePlayBonusActive(net.minecraft.world.entity.LivingEntity entity, boolean value) {
        entity.setData(SATELLITE_PLAY_BONUS.get(), value);
    }

    public static long getSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getSatellitePlayBonusCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(SATELLITE_PLAY_BONUS_COOLDOWN_END.get());
    }

    public static void setSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setSatellitePlayBonusCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSatellitePlayBonusCooldownEnd(net.minecraft.world.entity.LivingEntity entity, long value) {
        entity.setData(SATELLITE_PLAY_BONUS_COOLDOWN_END.get(), Math.max(0, value));
    }

    public static int getNancyLuPassiveType(net.minecraft.world.entity.player.Player player) {
        return getNancyLuPassiveType((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getNancyLuPassiveType(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(NANCY_LU_PASSIVE_TYPE.get());
    }

    public static void setNancyLuPassiveType(net.minecraft.world.entity.player.Player player, int value) {
        setNancyLuPassiveType((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuPassiveType(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(NANCY_LU_PASSIVE_TYPE.get(), Math.max(0, value));
    }

    public static int getNancyLuActiveBonus(net.minecraft.world.entity.player.Player player) {
        return getNancyLuActiveBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getNancyLuActiveBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(NANCY_LU_ACTIVE_BONUS.get());
    }

    public static void setNancyLuActiveBonus(net.minecraft.world.entity.player.Player player, int value) {
        setNancyLuActiveBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuActiveBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(NANCY_LU_ACTIVE_BONUS.get(), Math.max(0, value));
    }

    public static long getNancyLuActiveBonusUntil(net.minecraft.world.entity.player.Player player) {
        return getNancyLuActiveBonusUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getNancyLuActiveBonusUntil(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(NANCY_LU_ACTIVE_BONUS_UNTIL.get());
    }

    public static void setNancyLuActiveBonusUntil(net.minecraft.world.entity.player.Player player, long value) {
        setNancyLuActiveBonusUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuActiveBonusUntil(net.minecraft.world.entity.LivingEntity player, long value) {
        player.setData(NANCY_LU_ACTIVE_BONUS_UNTIL.get(), Math.max(0, value));
    }

    public static long getNancyLuHiddenUntil(net.minecraft.world.entity.player.Player player) {
        return getNancyLuHiddenUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getNancyLuHiddenUntil(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(NANCY_LU_HIDDEN_UNTIL.get());
    }

    public static void setNancyLuHiddenUntil(net.minecraft.world.entity.player.Player player, long value) {
        setNancyLuHiddenUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuHiddenUntil(net.minecraft.world.entity.LivingEntity player, long value) {
        player.setData(NANCY_LU_HIDDEN_UNTIL.get(), Math.max(0, value));
    }

    public static int getMimiReturnedCardCount(net.minecraft.world.entity.player.Player player) {
        return getMimiReturnedCardCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getMimiReturnedCardCount(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(MIMI_RETURNED_CARD_COUNT.get());
    }

    public static void setMimiReturnedCardCount(net.minecraft.world.entity.player.Player player, int value) {
        setMimiReturnedCardCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMimiReturnedCardCount(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(MIMI_RETURNED_CARD_COUNT.get(), Math.max(0, value));
    }

    public static long getNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.player.Player player) {
        return getNancyLuEnderPearlImmuneUntil((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(NANCY_LU_ENDER_PEARL_IMMUNE_UNTIL.get());
    }

    public static void setNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.player.Player player, long value) {
        setNancyLuEnderPearlImmuneUntil((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setNancyLuEnderPearlImmuneUntil(net.minecraft.world.entity.LivingEntity player, long value) {
        player.setData(NANCY_LU_ENDER_PEARL_IMMUNE_UNTIL.get(), Math.max(0, value));
    }

    // === 大当家立牌(fen)附件 ===

    // 养精蓄锐层数(玩家级,上限见 FenSignItem.MAX_RECHARGE)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> FEN_RECHARGE =
            ATTACHMENTS.register("fen_recharge", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 上次触发骰神赐福的时刻(用于"1 分钟未触发赐福 → 养精蓄锐 +1 层")
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> FEN_LAST_BLESSING_TICK =
            ATTACHMENTS.register("fen_last_blessing_tick", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    // 注:"战斗爽·溅射"已改为被动单次效果,由 DiceCombatEvents 的局部变量承载,不再需要附件

    public static int getFenRecharge(net.minecraft.world.entity.player.Player player) {
        return getFenRecharge((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getFenRecharge(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(FEN_RECHARGE.get());
    }

    public static void setFenRecharge(net.minecraft.world.entity.player.Player player, int value) {
        setFenRecharge((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFenRecharge(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(FEN_RECHARGE.get(), Math.max(0, value));
    }

    public static long getFenLastBlessingTick(net.minecraft.world.entity.player.Player player) {
        return getFenLastBlessingTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getFenLastBlessingTick(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(FEN_LAST_BLESSING_TICK.get());
    }

    public static void setFenLastBlessingTick(net.minecraft.world.entity.player.Player player, long value) {
        setFenLastBlessingTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFenLastBlessingTick(net.minecraft.world.entity.LivingEntity player, long value) {
        player.setData(FEN_LAST_BLESSING_TICK.get(), value);
    }

    // 以毒攻毒:记录生命恢复 II 的触发时刻(中毒 8 秒后)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> FIGHT_POISON_WITH_POISON_REGEN_AT =
            ATTACHMENTS.register("fight_poison_with_poison_regen_at", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.player.Player player) {
        return getFightPoisonWithPoisonRegenAt((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(FIGHT_POISON_WITH_POISON_REGEN_AT.get()) ? player.getData(FIGHT_POISON_WITH_POISON_REGEN_AT.get()) : 0L;
    }

    public static void setFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.player.Player player, long value) {
        setFightPoisonWithPoisonRegenAt((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFightPoisonWithPoisonRegenAt(net.minecraft.world.entity.LivingEntity player, long value) {
        player.setData(FIGHT_POISON_WITH_POISON_REGEN_AT.get(), value);
    }

    // 防御牌是否已在当前骰神赐福期间消耗过耐久(怪物近战攻击触发,每个赐福期间最多一次)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> DEFENSE_CARD_CONSUMED_BLESSING =
            ATTACHMENTS.register("defense_card_consumed_blessing", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean isDefenseCardConsumedThisBlessing(net.minecraft.world.entity.player.Player player) {
        return player.getData(DEFENSE_CARD_CONSUMED_BLESSING.get());
    }

    public static void setDefenseCardConsumedThisBlessing(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(DEFENSE_CARD_CONSUMED_BLESSING.get(), value);
    }

    // 肉弹战车立牌(pandaman)被动:吃汉堡累计的生命值上限加成(卸下立牌时清除)
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> PANDAMAN_MAX_HEALTH_BONUS =
            ATTACHMENTS.register("pandaman_max_health_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    public static int getPandamanMaxHealthBonus(net.minecraft.world.entity.player.Player player) {
        return getPandamanMaxHealthBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getPandamanMaxHealthBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(PANDAMAN_MAX_HEALTH_BONUS.get());
    }

    public static void setPandamanMaxHealthBonus(net.minecraft.world.entity.player.Player player, int value) {
        setPandamanMaxHealthBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setPandamanMaxHealthBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(PANDAMAN_MAX_HEALTH_BONUS.get(), Math.max(0, value));
    }

    // 嘲讽来源:肉弹战车立牌(pandaman)主动施加"嘲讽"的玩家 UUID
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> PANDAMAN_TAUNT_SOURCE =
            ATTACHMENTS.register("pandaman_taunt_source", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    public static Optional<UUID> getPandamanTauntSource(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(PANDAMAN_TAUNT_SOURCE.get());
    }

    public static void setPandamanTauntSource(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        entity.setData(PANDAMAN_TAUNT_SOURCE.get(), value);
    }

    // 恋的规则书:是否已在当前世界为玩家发放过首次加入的规则书(仅服务端持久化,无需同步)
    // 「死亡重生保留」(2026-09-15 用户裁决,必须遵守):口径是「仅在玩家第一次进入世界发放一次,
    // 此后任何情况下都不再自动发放」⇒ 本键**必须随死亡复制**:否则死亡后新实体回默认 false,
    // 而发放挂在 PlayerLoggedInEvent ⇒ 下次登录必再发一本(实测缺陷,且 keepInventory 下书仍在背包)。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> GUIDE_BOOK_GIVEN =
            ATTACHMENTS.register("guide_book_given", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<List<String>>> UNLOCKED_SIGN_POTENTIALS =
            ATTACHMENTS.register("unlocked_sign_potentials", () -> AttachmentType.builder(() -> List.<String>of())
                    .serialize(Codec.STRING.listOf().fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static boolean isGuideBookGiven(net.minecraft.world.entity.player.Player player) {
        return player.getData(GUIDE_BOOK_GIVEN.get());
    }

    public static void setGuideBookGiven(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(GUIDE_BOOK_GIVEN.get(), value);
    }

    // 计时器守卫:本模组有时长效果的结束时刻记录(效果注册名 → 结束 tick + 重施加参数)。
    // 仅服务端使用,序列化持久化;由 EffectTimerGuard 维护,保证效果严格按 20t/s 流动。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String,
            com.merlinkitsune.starengine.event.EffectTimerGuard.TimerEntry>>> EFFECT_TIMER_ENDS =
            ATTACHMENTS.register("effect_timer_ends",
                    () -> AttachmentType.<Map<String,
                            com.merlinkitsune.starengine.event.EffectTimerGuard.TimerEntry>>builder(
                                    () -> new HashMap<>())
                            .serialize(Codec.unboundedMap(Codec.STRING,
                                    com.merlinkitsune.starengine.event.EffectTimerGuard.TimerEntry.CODEC).fieldOf("value"))
                            .build());

    // === 新筹码:原初核心 / 电击手套 / 安全气囊 ===

    /** 赋能:下一层递减的到期时刻(gameTime;0 表示无计时器) */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> EMPOWER_DECAY_AT =
            ATTACHMENTS.register("empower_decay_at", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    // ⚠️ 电击手套的「本周期已武装」附件键 `electric_glove_aoe` 已于 2026-10-05 **整个移除**:
    //    扩散改为绑定「该牌本次造成的那一次伤害」(见 item/chip/ElectricGloveChipItem 类头),
    //    不再存在任何玩家级武装状态 ⇒ 既不需要附件、也不需要跨线同步键。
    //    旧存档里残留的同名 NBT 不会被读取(NeoForge 只按**已注册**的键反序列化)⇒ 无副作用。

    /** 安全气囊:触发冷却结束时刻(1:00;0 表示无冷却) */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> AIRBAG_COOLDOWN_END =
            ATTACHMENTS.register("airbag_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .build());

    /**
     * 安全气囊:**受击充能**冷却结束时刻(15 秒;0 表示无冷却;2026-10-15 用户裁决追加能力)。
     *
     * <p>⚠️ 与「保命无效化」的 {@link #AIRBAG_COOLDOWN_END}(1:00)**完全独立**:两条能力各自计时,
     * 互不干扰(保命冷却中照样能靠受击攒充能,反之亦然)。仅服务端使用,不 {@code .sync()}。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> AIRBAG_HIT_CHARGE_COOLDOWN_END =
            ATTACHMENTS.register("airbag_hit_charge_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    /** 电磁炮雷击的冷却结束时刻。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> RAILGUN_COOLDOWN_END =
            ATTACHMENTS.register("railgun_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> ELECTRIC_GLOVE_COOLDOWN_END =
            ATTACHMENTS.register("electric_glove_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .sync(ByteBufCodecs.VAR_LONG)
                    .copyOnDeath()
                    .build());

    /**
     * 游戏大师立牌(ren):最后一次「持有鼠鼠护盾」的世界时刻 —— 被动「鼠鼠救我」的 5 分钟计时基准。
     * 玩家级、**非同步**(仅服务端使用);跨重登继续累加(persisted 于 level.dat 的 Time)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> REN_SHIELD_LAST_SEEN_TICK =
            ATTACHMENTS.register("ren_shield_last_seen_tick", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    /**
     * 旧版鼠鼠护盾的普通吸收基线，仅在首次读取旧存档时使用。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> REN_SHIELD_BASELINE_ABSORPTION =
            ATTACHMENTS.register("ren_shield_baseline_absorption", () -> AttachmentType.builder(() -> 0.0F)
                    .serialize(Codec.FLOAT.fieldOf("value"))
                    .build());

    /** 独立保存护盾剩余生命。负数只用于标记尚未迁移的旧数据。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> REN_SHIELD_HEALTH =
            ATTACHMENTS.register("ren_shield_health", () -> AttachmentType.builder(() -> -1.0F)
                    .serialize(Codec.FLOAT.fieldOf("value"))
                    .build());

    /**
     * 游戏大师立牌(ren):当前那份「抗性提升」是否由本护盾施加(放大器 0 且带此标记才在清空时移除,
     * 玩家的药水或更高等级一律保留)。玩家级、非同步。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> REN_SHIELD_OWN_RESISTANCE =
            ATTACHMENTS.register("ren_shield_own_resistance", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    /** 玩家共享的反击层数。保留旧存档键，死亡不继承。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> REN_COUNTER_CHARGES =
            ATTACHMENTS.register("ren_counter_charges", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> FEATHER_ATTACK =
            ATTACHMENTS.register("feather_attack", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SNAKE_STACKS =
            ATTACHMENTS.register("snake_stacks", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SPENT_COUNTER_EXTRAS =
            ATTACHMENTS.register("spent_counter_extras", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static long getEmpowerDecayAt(net.minecraft.world.entity.player.Player player) {
        return player.getData(EMPOWER_DECAY_AT.get());
    }

    public static void setEmpowerDecayAt(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(EMPOWER_DECAY_AT.get(), Math.max(0, value));
    }

    public static long getAirbagCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(AIRBAG_COOLDOWN_END.get());
    }

    public static void setAirbagCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(AIRBAG_COOLDOWN_END.get(), Math.max(0, value));
    }

    public static long getAirbagHitChargeCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(AIRBAG_HIT_CHARGE_COOLDOWN_END.get());
    }

    public static void setAirbagHitChargeCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(AIRBAG_HIT_CHARGE_COOLDOWN_END.get(), Math.max(0, value));
    }

    public static long getRailgunCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(RAILGUN_COOLDOWN_END.get());
    }

    public static void setRailgunCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(RAILGUN_COOLDOWN_END.get(), Math.max(0, value));
    }

    public static long getElectricGloveCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(ELECTRIC_GLOVE_COOLDOWN_END.get());
    }

    public static void setElectricGloveCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(ELECTRIC_GLOVE_COOLDOWN_END.get(), Math.max(0, value));
    }

    public static long getRenShieldLastSeenTick(net.minecraft.world.entity.player.Player player) {
        return getRenShieldLastSeenTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getRenShieldLastSeenTick(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(REN_SHIELD_LAST_SEEN_TICK.get());
    }

    public static void setRenShieldLastSeenTick(net.minecraft.world.entity.player.Player player, long value) {
        setRenShieldLastSeenTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldLastSeenTick(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(REN_SHIELD_LAST_SEEN_TICK.get(), Math.max(0L, value));
    }

    public static float getRenShieldBaselineAbsorption(net.minecraft.world.entity.player.Player player) {
        return getRenShieldBaselineAbsorption((net.minecraft.world.entity.LivingEntity) player);
    }

    public static float getRenShieldBaselineAbsorption(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(REN_SHIELD_BASELINE_ABSORPTION.get());
    }

    public static void setRenShieldBaselineAbsorption(net.minecraft.world.entity.player.Player player, float value) {
        setRenShieldBaselineAbsorption((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldBaselineAbsorption(net.minecraft.world.entity.LivingEntity holder, float value) {
        holder.setData(REN_SHIELD_BASELINE_ABSORPTION.get(), Math.max(0.0F, value));
    }

    public static float getRenShieldHealth(net.minecraft.world.entity.player.Player player) {
        return getRenShieldHealth((net.minecraft.world.entity.LivingEntity) player);
    }

    public static float getRenShieldHealth(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(REN_SHIELD_HEALTH.get());
    }

    public static void setRenShieldHealth(net.minecraft.world.entity.player.Player player, float value) {
        setRenShieldHealth((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldHealth(net.minecraft.world.entity.LivingEntity holder, float value) {
        holder.setData(REN_SHIELD_HEALTH.get(), Math.max(0.0F, value));
    }

    public static boolean isRenShieldOwnResistance(net.minecraft.world.entity.player.Player player) {
        return isRenShieldOwnResistance((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isRenShieldOwnResistance(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(REN_SHIELD_OWN_RESISTANCE.get());
    }

    public static void setRenShieldOwnResistance(net.minecraft.world.entity.player.Player player, boolean value) {
        setRenShieldOwnResistance((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenShieldOwnResistance(net.minecraft.world.entity.LivingEntity holder, boolean value) {
        holder.setData(REN_SHIELD_OWN_RESISTANCE.get(), value);
    }

    // 登录时合并旧版闪避反击牌的余额。新授予的层数统一写入 REN_COUNTER_CHARGES。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> DODGE_COUNTER_CHARGES =
            ATTACHMENTS.register("dodge_counter_charges", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getDodgeCounterCharges(Player player) {
        return player.getData(DODGE_COUNTER_CHARGES.get());
    }

    public static void setDodgeCounterCharges(Player player, int value) {
        player.setData(DODGE_COUNTER_CHARGES.get(), value);
    }

    public static int getRenCounterCharges(net.minecraft.world.entity.player.Player player) {
        return getRenCounterCharges((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getRenCounterCharges(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(REN_COUNTER_CHARGES.get()) ? player.getData(REN_COUNTER_CHARGES.get()) : 0;
    }

    public static void setRenCounterCharges(net.minecraft.world.entity.player.Player player, int value) {
        setRenCounterCharges((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setRenCounterCharges(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(REN_COUNTER_CHARGES.get(), Math.max(0, value));
    }

    public static int getFeatherAttack(net.minecraft.world.entity.player.Player player) {
        return getFeatherAttack((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getFeatherAttack(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(FEATHER_ATTACK.get()) ? player.getData(FEATHER_ATTACK.get()) : 0;
    }

    public static void setFeatherAttack(net.minecraft.world.entity.player.Player player, int value) {
        setFeatherAttack((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setFeatherAttack(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(FEATHER_ATTACK.get(), Math.max(0, value));
    }

    public static int getSnakeStacks(net.minecraft.world.entity.player.Player player) {
        return getSnakeStacks((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSnakeStacks(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(SNAKE_STACKS.get()) ? player.getData(SNAKE_STACKS.get()) : 0;
    }

    public static void setSnakeStacks(net.minecraft.world.entity.player.Player player, int value) {
        setSnakeStacks((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSnakeStacks(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(SNAKE_STACKS.get(), Math.max(0, value));
    }

    public static int getSpentCounterExtras(net.minecraft.world.entity.player.Player player) {
        return getSpentCounterExtras((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSpentCounterExtras(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(SPENT_COUNTER_EXTRAS.get()) ? player.getData(SPENT_COUNTER_EXTRAS.get()) : 0;
    }

    public static void setSpentCounterExtras(net.minecraft.world.entity.player.Player player, int value) {
        setSpentCounterExtras((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSpentCounterExtras(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(SPENT_COUNTER_EXTRAS.get(), Math.max(0, value));
    }

    // 风水师立牌与符卡的玩家状态。
    //  键名与口径 = docs/features/fengshui-sign-spec.md §9.1(**冻结**)。
    //  同步策略:五个键一律**只** .serialize(....fieldOf("value")),**不** .sync(...) —— 它们的读取方全在服务端
    //  (玩家级 tick 的状态机/周期伤害、骰战攻击修饰器),玩家可见载体是**效果实例**(由原版效果
    //  同步包呈现),故不额外写包(同口径先例见下方 zhao_prev_blessing 的"仅服务端使用,无需同步")。

    /**
     * 「白泽赐福」是否处于**生效期**(状态机真值,§4.4)。
     *
     * <p>与"效果实例是否存在"是两件事:效果实例是玩家可见载体(图标/时长),本键是服务端状态机的
     * 真值 —— 例如断线重登时效果被强制移除而本键被显式复位(§4.7),两者靠玩家级 tick 的自检对齐。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> ZHAO_BLESSING_ACTIVE =
            ATTACHMENTS.register("zhao_blessing_active", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean isZhaoBlessingActive(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(ZHAO_BLESSING_ACTIVE.get());
    }

    public static void setZhaoBlessingActive(net.minecraft.world.entity.LivingEntity player, boolean value) {
        player.setData(ZHAO_BLESSING_ACTIVE.get(), value);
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
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> ZHAO_BLESSING_TIMER_STARTED =
            ATTACHMENTS.register("zhao_blessing_timer_started", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean isZhaoBlessingTimerStarted(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(ZHAO_BLESSING_TIMER_STARTED.get());
    }

    public static void setZhaoBlessingTimerStarted(net.minecraft.world.entity.LivingEntity player, boolean value) {
        player.setData(ZHAO_BLESSING_TIMER_STARTED.get(), value);
    }

    /**
     * 「白泽赐福」待跳过的骰神赐福**结束次数**(0/1;§4.5 两分支)。
     *
     * <p>语义(需求文本「持续到下一次骰神赐福结束」):
     * <ul>
     *   <li>施加时目标**不在**骰神赐福 ⇒ 写 0:待其触发骰神赐福、该次进度**结束后**移除赐福;</li>
     *   <li>施加时目标**已在**骰神赐福 ⇒ 写 1:**跳过当前这次**结束,等**下一次**骰神赐福结束后移除。</li>
     * </ul>
     * 由玩家级 tick 的**下降沿**每读到一次骰神赐福结束就读一次(§4.4):&gt;0 则减 1 并保留,否则移除。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ZHAO_BLESSING_SKIP_CYCLES =
            ATTACHMENTS.register("zhao_blessing_skip_cycles", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getZhaoBlessingSkipCycles(net.minecraft.world.entity.player.Player player) {
        return player.getData(ZHAO_BLESSING_SKIP_CYCLES.get());
    }

    public static void setZhaoBlessingSkipCycles(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(ZHAO_BLESSING_SKIP_CYCLES.get(), Math.max(0, value));
    }

    /**
     * **上一 tick**是否处于骰神赐福(下降沿检测专用;§4.4 冻结决定)。
     *
     * <p>为什么不用 {@code MobEffectEvent.Expired}:该事件在"效果被外力移除(ModEffectRemoval /
     * 其它 mod / 死亡 / 重连清场)"时**不触发**(先例 {@code item/HealingManager} 明确不可依赖);
     * 而"上一 tick 有、这一 tick 没有"的下降沿把**两条结束路径统一**,且不会像同时订阅 Expired 那样
     * **重复消费**跳过计数。本键只有服务端 tick 读写,不显示,故不 .sync()。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> ZHAO_PREV_BLESSING =
            ATTACHMENTS.register("zhao_prev_blessing", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean isZhaoPrevBlessing(net.minecraft.world.entity.player.Player player) {
        return player.getData(ZHAO_PREV_BLESSING.get());
    }

    public static void setZhaoPrevBlessing(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(ZHAO_PREV_BLESSING.get(), value);
    }

    /**
     * 「白泽赐福」期间由**溢出治疗**等量转化而来的攻击力加成(**整数**,§5.2/§5.3)。
     *
     * <p>写入方 = {@code item/sign/ZhaoSignItem#onLivingHeal}(溢出量 = 请求治疗量 − 实际恢复量,
     * 溢出 ≤ 0 时不写);读取方 = {@code combat/DiceCombatModifiers} 的攻击修饰器(加算项);
     * **唯一的回收点** = 「白泽赐福」被移除/复位时归 0 —— 不留残留,也不影响任何其它来源的攻击力。
     *
     * <p><b>取整余数</b>:溢出量按 {@code (int) Math.floor(...)} 整数化写入本键,余数留在
     * {@link #ZHAO_OVERFLOW_REMAINDER} 的浮点累加器里继续累积(§5.2「禁止无声丢数」的选项一)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ZHAO_OVERFLOW_BONUS =
            ATTACHMENTS.register("zhao_overflow_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    /** 溢出治疗取整后的**余数累加器**(&lt; 1 的尾数;见 {@link #ZHAO_OVERFLOW_BONUS}) */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> ZHAO_OVERFLOW_REMAINDER =
            ATTACHMENTS.register("zhao_overflow_remainder", () -> AttachmentType.builder(() -> 0.0F)
                    .serialize(Codec.FLOAT.fieldOf("value"))
                    .build());

    public static int getZhaoOverflowBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(ZHAO_OVERFLOW_BONUS.get());
    }

    public static void setZhaoOverflowBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(ZHAO_OVERFLOW_BONUS.get(), Math.max(0, value));
    }

    public static float getZhaoOverflowRemainder(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(ZHAO_OVERFLOW_REMAINDER.get());
    }

    public static void setZhaoOverflowRemainder(net.minecraft.world.entity.LivingEntity player, float value) {
        player.setData(ZHAO_OVERFLOW_REMAINDER.get(), Math.max(0.0F, value));
    }

    /**
     * 把一次**溢出治疗量**累加进攻击力加成:整数部分进 {@link #ZHAO_OVERFLOW_BONUS},
     * 小数部分留在 {@link #ZHAO_OVERFLOW_REMAINDER}(下一次溢出可能与余数凑成新的整数点)
     * ⇒ 逐次治疗不会因反复向下取整而无声丢数。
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

    /** 一次性清空溢出治疗加成的两个键(整数部分 + 余数累加器) */
    public static void clearZhaoOverflowBonus(net.minecraft.world.entity.LivingEntity player) {
        setZhaoOverflowBonus(player, 0);
        setZhaoOverflowRemainder(player, 0.0F);
    }

    /**
     * 「厄运」(符卡-祸 的镜像效果)下一次周期伤害的**绝对结算刻**(gameTime;0 = 未起算)。
     *
     * <p><b>计时器与结算分离</b>(验收第 6 条):该键只在「持有张数 0 → &gt;0」时起算一次,此后
     * **只由结算推进**(每次结算后 += 2:00),持卡张数在 &gt;0 区间内的增减**一律不写本键**
     * —— 所以张数变化不会重置/推迟计时器,而每次结算造成的伤害取「**结算时刻**的当前张数」。
     * 张数归 0 时属于"整段清除"(同时移除厄运效果),此时把本键一并归 0(§9.2)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> HUO_CARD_NEXT_DAMAGE_TICK =
            ATTACHMENTS.register("huo_card_next_damage_tick", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getHuoCardNextDamageTick(net.minecraft.world.entity.player.Player player) {
        return getHuoCardNextDamageTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getHuoCardNextDamageTick(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(HUO_CARD_NEXT_DAMAGE_TICK.get());
    }

    public static void setHuoCardNextDamageTick(net.minecraft.world.entity.player.Player player, long value) {
        setHuoCardNextDamageTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setHuoCardNextDamageTick(net.minecraft.world.entity.LivingEntity entity, long value) {
        entity.setData(HUO_CARD_NEXT_DAMAGE_TICK.get(), Math.max(0L, value));
    }

    //  教主立牌(teru):主动「降神」+ 被动「狐光」
    //
    //  真值划分(见 docs/features/teru-sign-spec.md §2):
    //  - 降神的状态**真值全部在「被指定目标」身上**(caster UUID + 三个快照值 + 状态机三键 + 已攻击目标集);
    //  - 施法者侧只有「狐光层数」「当前目标指针」「攻击加成镜像缓存」三个派生/持有值
    //    ⇒ 施法者死亡/重登后由玩家级 tick 从目标记录**自动重建**加成,只有「目标效果结束/目标死亡/目标登出」
    //      才会真正移除(需求:「施法者的加成只能在目标效果结束时移除」);
    //  - 施法者加成走派生缓存(而不是每次攻击扫描在线玩家),攻击修饰器只读一个整数。
    //
    //  全部键均**不 .sync()**:可见载体是效果实例(降神/狐光的图标由原版效果同步呈现),
    //  其余值只在服务端 tick 与骰战链路读写(同 zhao_* 五键口径,见上行注释)。

    /**
     * 降神**施加者**的 UUID(挂在被指定目标身上)。
     *
     * <p><b>降神是否生效的唯一真值</b>:非空 ⇒ 生效中;清空 ⇒ 已结束。目标死亡/登出/重登一律走
     * {@code item/sign/TeruSignItem#endDescent} 收敛(移除效果 + 清记录 + 清施法者缓存)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> TERU_DESCENT_CASTER =
            ATTACHMENTS.register("teru_descent_caster", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .build());

    public static Optional<UUID> getTeruDescentCaster(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(TERU_DESCENT_CASTER.get());
    }

    public static void setTeruDescentCaster(net.minecraft.world.entity.LivingEntity player, Optional<UUID> value) {
        player.setData(TERU_DESCENT_CASTER.get(), value);
    }

    /** 降神给施法者的**攻击力加成快照** = ⌈目标攻击力 × 50%⌉(施法瞬间锁定,后续目标成长不计入) */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TERU_DESCENT_ATK_BONUS =
            ATTACHMENTS.register("teru_descent_atk_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getTeruDescentAtkBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(TERU_DESCENT_ATK_BONUS.get());
    }

    public static void setTeruDescentAtkBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(TERU_DESCENT_ATK_BONUS.get(), Math.max(0, value));
    }

    /** 降神给施法者的**防御力加成快照** = ⌈目标防御力 × 50%⌉(消费点 = setDefenseArmorBonus,1 防御 = 1÷护甲系数 护甲) */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TERU_DESCENT_DEF_BONUS =
            ATTACHMENTS.register("teru_descent_def_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getTeruDescentDefBonus(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(TERU_DESCENT_DEF_BONUS.get());
    }

    public static void setTeruDescentDefBonus(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(TERU_DESCENT_DEF_BONUS.get(), Math.max(0, value));
    }

    /**
     * **狐光攻击基数** {@code B = 施加时的施法者攻击力(基础) + ⌈目标攻击力 × 50%⌉}（= 施法者「获得目标 50% 加成后」的快照攻击力;施法瞬间快照）。
     *
     * <p>目标攻击新目标时的额外攻击 = {@code B + 消耗 1 层后剩余狐光层数},作为骰战**攻击力**加算。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TERU_DESCENT_ATTACK_BASE =
            ATTACHMENTS.register("teru_descent_attack_base", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getTeruDescentAttackBase(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(TERU_DESCENT_ATTACK_BASE.get());
    }

    public static void setTeruDescentAttackBase(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(TERU_DESCENT_ATTACK_BASE.get(), Math.max(0, value));
    }

    /**
     * 「降神」的 **2 分钟倒计时是否已启动**(2026-09-27 用户裁决新增;挂在**被指定目标**身上)。
     *
     * <p>语义与 {@link #ZHAO_BLESSING_TIMER_STARTED} 逐字相同(同一批裁决):效果施加瞬间即生效,
     * 但倒计时必须等**被施加者首次实施合格近战攻击**后才启动，且**只启动一次**。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> TERU_DESCENT_TIMER_STARTED =
            ATTACHMENTS.register("teru_descent_timer_started", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean isTeruDescentTimerStarted(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(TERU_DESCENT_TIMER_STARTED.get());
    }

    public static void setTeruDescentTimerStarted(net.minecraft.world.entity.LivingEntity player, boolean value) {
        player.setData(TERU_DESCENT_TIMER_STARTED.get(), value);
    }

    /**
     * 降神待跳过的**骰神赐福结束次数**(0/1;挂在被指定目标身上,语义与 {@link #ZHAO_BLESSING_SKIP_CYCLES} 逐字相同):
     * 施法时目标已在骰神赐福 ⇒ 1(跳过当前这次,等下一次结束才移除);否则 0。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TERU_DESCENT_SKIP_CYCLES =
            ATTACHMENTS.register("teru_descent_skip_cycles", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getTeruDescentSkipCycles(net.minecraft.world.entity.player.Player player) {
        return player.getData(TERU_DESCENT_SKIP_CYCLES.get());
    }

    public static void setTeruDescentSkipCycles(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(TERU_DESCENT_SKIP_CYCLES.get(), Math.max(0, value));
    }

    /**
     * **上一 tick**被指定目标是否处于骰神赐福(下降沿检测专用;挂在目标身上)。
     *
     * <p>为什么不用 {@code MobEffectEvent.Expired}:该事件在外力移除/死亡/重连清场时不触发
     * (先例 {@code item/HealingManager} 已写明),下降沿把两条结束路径统一且不会重复消费跳过计数。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> TERU_PREV_BLESSING =
            ATTACHMENTS.register("teru_prev_blessing", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    public static boolean isTeruPrevBlessing(net.minecraft.world.entity.player.Player player) {
        return player.getData(TERU_PREV_BLESSING.get());
    }

    public static void setTeruPrevBlessing(net.minecraft.world.entity.player.Player player, boolean value) {
        player.setData(TERU_PREV_BLESSING.get(), value);
    }

    /**
     * **本次降神期间已被该目标攻击过的目标 UUID 集**(逗号分隔;效果结束时清空)。
     *
     * <p>「攻击一个新目标」= 该 UUID 不在本集中;首次命中即登记并消耗 1 层狐光。
     * 写法沿用 {@link #FLASHLIGHT_GRANTED_TARGETS} 的字符串集口径。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> TERU_DESCENT_NEW_TARGETS =
            ATTACHMENTS.register("teru_descent_new_targets", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    public static String getTeruDescentNewTargets(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(TERU_DESCENT_NEW_TARGETS.get());
    }

    public static void setTeruDescentNewTargets(net.minecraft.world.entity.LivingEntity player, String value) {
        player.setData(TERU_DESCENT_NEW_TARGETS.get(), value == null ? "" : value);
    }

    /**
     * 狐光层数(0..{@code TeruSignItem.MAX_HUGUANG} = 20;持有者 = 施法者自身)。
     *
     * <p><b>为什么是第 4 个 {@code .copyOnDeath()} 键</b>:需求明确「狐光层数跨死亡/重登保留」;
     * 而 1.21.1 的非 copyOnDeath 附件在重生后的**新实体**上回默认值
     * (口径见 {@code event/PlayerLifecycleHandler} 的 S4-C6 注释)⇒ 不加这一条就会在死亡时静默清零。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TERU_HUGUANG_LAYERS =
            ATTACHMENTS.register("teru_huguang_layers", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static int getTeruHuguangLayers(net.minecraft.world.entity.player.Player player) {
        return getTeruHuguangLayers((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getTeruHuguangLayers(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(TERU_HUGUANG_LAYERS.get());
    }

    public static void setTeruHuguangLayers(net.minecraft.world.entity.player.Player player, int value) {
        setTeruHuguangLayers((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruHuguangLayers(net.minecraft.world.entity.LivingEntity entity, int value) {
        entity.setData(TERU_HUGUANG_LAYERS.get(), Math.max(0, value));
    }

    /**
     * 施法者侧**当前降神目标**指针(拒绝重复施放的判据;失效可由玩家级 tick 自愈重建)。
     *
     * <p>注意:真正生效判据仍是「目标身上 {@link #TERU_DESCENT_CASTER} == 我」——本键只是指针缓存,
     * 指针跨死亡保留；旧存档缺少指针时可扫描在线玩家找回。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Optional<UUID>>> TERU_DESCENT_TARGET =
            ATTACHMENTS.register("teru_descent_target", () -> AttachmentType.<Optional<UUID>>builder(Optional::empty)
                    .serialize(UUIDUtil.CODEC.optionalFieldOf("id").codec().fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static Optional<UUID> getTeruDescentTarget(net.minecraft.world.entity.player.Player player) {
        return getTeruDescentTarget((net.minecraft.world.entity.LivingEntity) player);
    }

    public static Optional<UUID> getTeruDescentTarget(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(TERU_DESCENT_TARGET.get());
    }

    public static void setTeruDescentTarget(net.minecraft.world.entity.player.Player player, Optional<UUID> value) {
        setTeruDescentTarget((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruDescentTarget(net.minecraft.world.entity.LivingEntity entity, Optional<UUID> value) {
        entity.setData(TERU_DESCENT_TARGET.get(), value);
    }

    /**
     * 施法者侧**攻击力加成镜像缓存**(每 tick 由目标记录派生写入;攻击修饰器唯一读取方)。
     *
     * <p>派生而非独立真值:目标记录消失(效果结束/目标死亡/登出)时同 tick 归 0,
     * 因此不存在「效果已结束却仍吃加成」的残留。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TERU_ATK_BONUS_CACHE =
            ATTACHMENTS.register("teru_atk_bonus_cache", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getTeruAtkBonusCache(net.minecraft.world.entity.player.Player player) {
        return getTeruAtkBonusCache((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getTeruAtkBonusCache(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(TERU_ATK_BONUS_CACHE.get());
    }

    public static void setTeruAtkBonusCache(net.minecraft.world.entity.player.Player player, int value) {
        setTeruAtkBonusCache((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruAtkBonusCache(net.minecraft.world.entity.LivingEntity entity, int value) {
        entity.setData(TERU_ATK_BONUS_CACHE.get(), Math.max(0, value));
    }

    /**
     * **装备计层防刷水位**(挂在**行为者**身上):`类型=历史最大同时装备张数;…`(只升不降)。
     *
     * <p>为什么去重必须落在玩家侧、而不是卡牌物品上的标记:{@code screen/CardInventoryMenu} 的
     * {@code saveToDice} 只把卡牌写成 {@code AppliedStone(type, uses)} 并**销毁物品栈**,
     * 再次打开卡牌栏由 {@code loadFromDice} 经 {@code CardRegistry.typeToItem} **重建全新 ItemStack**
     * ⇒ 任何物品级标记都会被这一轮销毁+重建抹掉,只有玩家侧持久水位能跨「插入→卸除→再插入」存活。
     *
     * <p><b>为什么也 {@code .copyOnDeath()}</b>:水位若在死亡时归 0,玩家就能靠「死一次 → 再装备一次」
     * 刷层(每次死亡后可重新领取同装备张数的一份),故与 {@link #TERU_HUGUANG_LAYERS} 同口径跨死亡保留。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> TERU_EQUIP_WATERMARK =
            ATTACHMENTS.register("teru_equip_watermark", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static String getTeruEquipWatermark(net.minecraft.world.entity.player.Player player) {
        return getTeruEquipWatermark((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getTeruEquipWatermark(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(TERU_EQUIP_WATERMARK.get());
    }

    public static void setTeruEquipWatermark(net.minecraft.world.entity.player.Player player, String value) {
        setTeruEquipWatermark((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setTeruEquipWatermark(net.minecraft.world.entity.LivingEntity entity, String value) {
        entity.setData(TERU_EQUIP_WATERMARK.get(), value == null ? "" : value);
    }

    //  蛟龙立牌(mamushi)「湖沼之王 / 真龙形态」
    //
    //  键名 / 类型 / 同步 / 死亡策略 = docs/features/mamushi-sign-spec.md §1(冻结):
    //  - mamushi_awakening:int,.sync()(客户端 tooltip 要读觉醒层数)+ .copyOnDeath()
    //    (死亡不重置;与 rin_pages 同口径,另在 DeathPreservedBonuses 存第 3 槽位兜底
    //     —— 死亡时立牌先掉出 ⇒ Curios 轮询先触发 clearSignData 清零,早于克隆复制);
    //  - mamushi_bite_bonus_active:boolean,**不**同步(判定与消费全在服务端骰战链路);

    /**
     * 蛟龙立牌「觉醒」层数(0 起;{@code >= MamushiSignItem.AWAKEN_MAX} 且佩戴 ⇒ 真龙形态锁存态)。
     *
     * <p>写入方 = {@code item/sign/MamushiSignItem}(给他人发牌按受益人去重计层 / 撕咬触发赐福时
     * 每张 +1 层);读取方 = 本类同步视图(客户端 tooltip 的「觉醒：x/8」与真龙形态标注行)、
     * 骰战攻击修饰器(撕咬加成 {@code min(觉醒,4)} 与真龙形态 +5)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MAMUSHI_AWAKENING =
            ATTACHMENTS.register("mamushi_awakening", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .copyOnDeath()
                    .build());

    /**
     * 撕咬加成锁存位:本次骰神赐福触发时**装备过撕咬**(且佩戴蛟龙立牌)即置 true,
     * 赐福结束时清除(或由立牌 tick 的兜底自检清除)。
     *
     * <p><b>为什么必须锁存</b>:撕咬耐久 1 ⇒ 同一击稍后就会被 {@code consumeAttackCardDurabilityOnce}
     * 消耗掉,若加成条件写成"撕咬仍在装备中",加成会在同一击内立刻失效(规格 §2.6)。
     * 仅服务端读写,故不 {@code .sync()}。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> MAMUSHI_BITE_BONUS_ACTIVE =
            ATTACHMENTS.register("mamushi_bite_bonus_active", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    /** 觉醒层数(缺省 0;不设上限:D4「不消耗、不回落,继续累加」) */
    public static int getMamushiAwakening(net.minecraft.world.entity.player.Player player) {
        return getMamushiAwakening((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getMamushiAwakening(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(MAMUSHI_AWAKENING.get());
    }

    /** 写入觉醒层数(仅钳制非负;上限由读取方语义决定,见 {@link #MAMUSHI_AWAKENING}) */
    public static void setMamushiAwakening(net.minecraft.world.entity.player.Player player, int value) {
        setMamushiAwakening((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMamushiAwakening(net.minecraft.world.entity.LivingEntity entity, int value) {
        entity.setData(MAMUSHI_AWAKENING.get(), Math.max(0, value));
    }

    /** 撕咬加成是否处于锁存态(见 {@link #MAMUSHI_BITE_BONUS_ACTIVE}) */
    public static boolean isMamushiBiteBonusActive(net.minecraft.world.entity.player.Player player) {
        return isMamushiBiteBonusActive((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isMamushiBiteBonusActive(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(MAMUSHI_BITE_BONUS_ACTIVE.get());
    }

    public static void setMamushiBiteBonusActive(net.minecraft.world.entity.player.Player player, boolean value) {
        setMamushiBiteBonusActive((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMamushiBiteBonusActive(net.minecraft.world.entity.LivingEntity entity, boolean value) {
        entity.setData(MAMUSHI_BITE_BONUS_ACTIVE.get(), value);
    }

    //  金鲤立牌 souri：独立计数器（用户裁决：不复用蛟龙觉醒）
    //
    //  键名 / 类型 / 同步 / 死亡策略 = docs/features/souri-sign-spec.md §1：
    //  - souri_awakening:int,.sync()+.copyOnDeath()（遗留独立计数器；26.1.2 线里金鲤不再
    //    有「觉醒→形态」转换，只在 clearAll 归零，保留附件以与 1.21.1 存档口径一致）；
    //  - souri_gold_scales:int,.sync()（客户端 tooltip 要读层数）+ .copyOnDeath()
    //    （死亡掉落立牌不算主动卸下 ⇒ 层数不丢，见 SouriSignManager#clearAll）。

    /** 金鲤觉醒层数（独立计数器；0 起，无形态转换，仅作立牌自身资源） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SOURI_AWAKENING =
            ATTACHMENTS.register("souri_awakening", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .copyOnDeath()
                    .build());

    /** 金鳞层数（0..4；达 4 触发金鲤化龙，并把场上未拾取的葫芦饮转为仙酿） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SOURI_GOLD_SCALES =
            ATTACHMENTS.register("souri_gold_scales", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .copyOnDeath()
                    .build());

    public static int getSouriAwakening(net.minecraft.world.entity.player.Player player) {
        return player.getData(SOURI_AWAKENING.get());
    }

    public static void setSouriAwakening(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(SOURI_AWAKENING.get(), Math.max(0, value));
    }

    public static int getSouriGoldScales(net.minecraft.world.entity.player.Player player) {
        return getSouriGoldScales((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSouriGoldScales(net.minecraft.world.entity.LivingEntity player) {
        return player.hasData(SOURI_GOLD_SCALES.get()) ? player.getData(SOURI_GOLD_SCALES.get()) : 0;
    }

    public static void setSouriGoldScales(net.minecraft.world.entity.player.Player player, int value) {
        setSouriGoldScales((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSouriGoldScales(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(SOURI_GOLD_SCALES.get(), Math.max(0, value));
    }

    //  小猎手立牌 inkshadow：放置窗口 / 槽位锁 / 被动层数 / 门对寿命
    //
    //  全部只有 .serialize 无 .sync：这些状态只在服务端判定（客户端不读），不需要每 tick
    //  走附件同步通道；需要的视觉表达由 mob_effect（inkshadow_stack HUD）与实体本身承担。
    //  序列化形状按 26.1.2 线口径写成 .serialize(Codec.X.fieldOf("value"))（1.21.1 是裸 Codec）。

    /** 放置窗口内「起始门」实体 UUID 的字符串形式（空串 = 无窗口） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> INKSHADOW_PENDING_UUID =
            ATTACHMENTS.register("inkshadow_pending_uuid", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    /** 放置窗口内起始门所在维度（{@code dimension().location().toString()}，空串 = 无窗口） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> INKSHADOW_PENDING_DIM =
            ATTACHMENTS.register("inkshadow_pending_dim", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    /** 放置窗口截止 tick（0 = 无窗口） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> INKSHADOW_PENDING_DEADLINE =
            ATTACHMENTS.register("inkshadow_pending_deadline", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());
    /** 起始门坐标(BlockPos.asLong;Long.MIN_VALUE = 无)。起点门区块卸载后按此坐标强制加载再解析实体。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> INKSHADOW_PENDING_POS =
            ATTACHMENTS.register("inkshadow_pending_pos", () -> AttachmentType.builder(() -> Long.MIN_VALUE)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    /** 放置窗口内被锁定的 hotbar 槽位（-1 = 无锁；窗口结束/作废时解除） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> INKSHADOW_LOCKED_SLOT =
            ATTACHMENTS.register("inkshadow_locked_slot", () -> AttachmentType.builder(() -> -1)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    /** 被动「双生之影」层数（0..无上限；攻击加成由 inkShadowSignManager 直接挂修饰符） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> INKSHADOW_STACKS =
            ATTACHMENTS.register("inkshadow_stacks", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    /** 被动层数过期 tick（0 = 无层数） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> INKSHADOW_STACKS_EXPIRE =
            ATTACHMENTS.register("inkshadow_stacks_expire", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    /** 活跃门对过期 tick 列表（逗号分隔；门对建立时追加、刷新时剪掉过期项） */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> INKSHADOW_PAIR_EXPIRIES =
            ATTACHMENTS.register("inkshadow_pair_expiries", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    public static String getInkShadowPendingUuid(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_PENDING_UUID.get()) ? holder.getData(INKSHADOW_PENDING_UUID.get()) : "";
    }

    public static void setInkShadowPendingUuid(net.minecraft.world.entity.LivingEntity holder, String value) {
        holder.setData(INKSHADOW_PENDING_UUID.get(), value == null ? "" : value);
    }

    public static String getInkShadowPendingDim(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_PENDING_DIM.get()) ? holder.getData(INKSHADOW_PENDING_DIM.get()) : "";
    }

    public static void setInkShadowPendingDim(net.minecraft.world.entity.LivingEntity holder, String value) {
        holder.setData(INKSHADOW_PENDING_DIM.get(), value == null ? "" : value);
    }

    public static long getInkShadowPendingDeadline(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_PENDING_DEADLINE.get()) ? holder.getData(INKSHADOW_PENDING_DEADLINE.get()) : 0L;
    }

    public static void setInkShadowPendingDeadline(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(INKSHADOW_PENDING_DEADLINE.get(), Math.max(0L, value));
    }
    public static long getInkShadowPendingPos(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_PENDING_POS.get()) ? holder.getData(INKSHADOW_PENDING_POS.get()) : Long.MIN_VALUE;
    }

    public static void setInkShadowPendingPos(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(INKSHADOW_PENDING_POS.get(), value);
    }

    public static int getInkShadowLockedSlot(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_LOCKED_SLOT.get()) ? holder.getData(INKSHADOW_LOCKED_SLOT.get()) : -1;
    }

    public static void setInkShadowLockedSlot(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(INKSHADOW_LOCKED_SLOT.get(), value < 0 ? -1 : value);
    }

    public static int getInkShadowStacks(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_STACKS.get()) ? holder.getData(INKSHADOW_STACKS.get()) : 0;
    }

    public static void setInkShadowStacks(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(INKSHADOW_STACKS.get(), Math.max(0, value));
    }

    public static long getInkShadowStacksExpire(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_STACKS_EXPIRE.get()) ? holder.getData(INKSHADOW_STACKS_EXPIRE.get()) : 0L;
    }

    public static void setInkShadowStacksExpire(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(INKSHADOW_STACKS_EXPIRE.get(), Math.max(0L, value));
    }

    public static String getInkShadowPairExpiries(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(INKSHADOW_PAIR_EXPIRIES.get()) ? holder.getData(INKSHADOW_PAIR_EXPIRIES.get()) : "";
    }

    public static void setInkShadowPairExpiries(net.minecraft.world.entity.LivingEntity holder, String value) {
        holder.setData(INKSHADOW_PAIR_EXPIRIES.get(), value == null ? "" : value);
    }

    /**
     * 怪力侦探立牌(sherry)「推理时间」**层数真值**(0..5)。
     *
     * <p><b>为什么必须带 {@code .copyOnDeath()}</b>:用户要求「玩家**死亡不清**推理时间」——
     * 1.21.1 的非 copyOnDeath 附件在重生后的**新实体**上回默认值,不复制就会在死亡时静默清零。
     * 层数的 HUD 显示走 {@code effect/SherryReasoningEffect} 的镜像效果(该效果在死亡时被清空,
     * 重生后由 {@code SherrySignItem#onCurioTick} 按本附件重建)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SHERRY_REASONING_LAYERS =
            ATTACHMENTS.register("sherry_reasoning_layers", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static int getSherryReasoningLayers(net.minecraft.world.entity.player.Player player) {
        return getSherryReasoningLayers((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getSherryReasoningLayers(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(SHERRY_REASONING_LAYERS.get());
    }

    public static void setSherryReasoningLayers(net.minecraft.world.entity.player.Player player, int value) {
        setSherryReasoningLayers((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSherryReasoningLayers(net.minecraft.world.entity.LivingEntity player, int value) {
        player.setData(SHERRY_REASONING_LAYERS.get(), Math.max(0, value));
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
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> SHERRY_REASONING_TARGETS =
            ATTACHMENTS.register("sherry_reasoning_targets", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .build());

    public static String getSherryReasoningTargets(net.minecraft.world.entity.player.Player player) {
        return getSherryReasoningTargets((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getSherryReasoningTargets(net.minecraft.world.entity.LivingEntity player) {
        return player.getData(SHERRY_REASONING_TARGETS.get());
    }

    public static void setSherryReasoningTargets(net.minecraft.world.entity.player.Player player, String value) {
        setSherryReasoningTargets((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setSherryReasoningTargets(net.minecraft.world.entity.LivingEntity player, String value) {
        player.setData(SHERRY_REASONING_TARGETS.get(), value == null ? "" : value);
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
     * (同「精密技巧」等未声明死亡保留的附件),故**不**加 {@code .copyOnDeath()}、也不进 1.20.1 的白名单。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> HANNA_DOLL_CRAFT_LAYERS =
            ATTACHMENTS.register("hanna_doll_craft_layers", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    /** 人偶师立牌(hanna)「人偶完成」状态(「人偶制作」满 7 层归零转换而来;卸下立牌时清除)。不 {@code .sync()}。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> HANNA_DOLL_COMPLETE =
            ATTACHMENTS.register("hanna_doll_complete", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .build());

    /** 人偶师立牌(hanna)被动「幻想千金」的 1:00 触发冷却截止刻(绝对 gameTime;只用于掷出 6 点)。仅服务端。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> HANNA_FANTASY_COOLDOWN_END =
            ATTACHMENTS.register("hanna_fantasy_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    /** 路过友方发币与制作人偶共用此间隔，掷 6 单独计时。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> HANNA_PASS_COOLDOWN_END =
            ATTACHMENTS.register("hanna_pass_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    /** 人偶师立牌(hanna)被动「挚友祝福」的 1:00 触发冷却截止刻(与「幻想千金」各自独立)。仅服务端。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> HANNA_BLESSING_COOLDOWN_END =
            ATTACHMENTS.register("hanna_blessing_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static int getHannaDollCraftLayers(net.minecraft.world.entity.player.Player player) {
        return getHannaDollCraftLayers((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getHannaDollCraftLayers(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(HANNA_DOLL_CRAFT_LAYERS.get());
    }

    public static void setHannaDollCraftLayers(net.minecraft.world.entity.player.Player player, int value) {
        setHannaDollCraftLayers((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setHannaDollCraftLayers(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(HANNA_DOLL_CRAFT_LAYERS.get(), Math.max(0, value));
    }

    public static boolean getHannaDollComplete(net.minecraft.world.entity.player.Player player) {
        return getHannaDollComplete((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean getHannaDollComplete(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(HANNA_DOLL_COMPLETE.get());
    }

    public static void setHannaDollComplete(net.minecraft.world.entity.player.Player player, boolean value) {
        setHannaDollComplete((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setHannaDollComplete(net.minecraft.world.entity.LivingEntity holder, boolean value) {
        holder.setData(HANNA_DOLL_COMPLETE.get(), value);
    }

    public static long getHannaFantasyCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getHannaFantasyCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getHannaFantasyCooldownEnd(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(HANNA_FANTASY_COOLDOWN_END.get());
    }

    public static void setHannaFantasyCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setHannaFantasyCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setHannaFantasyCooldownEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(HANNA_FANTASY_COOLDOWN_END.get(), Math.max(0L, value));
    }

    public static long getHannaPassCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getHannaPassCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getHannaPassCooldownEnd(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(HANNA_PASS_COOLDOWN_END.get());
    }

    public static void setHannaPassCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setHannaPassCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setHannaPassCooldownEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(HANNA_PASS_COOLDOWN_END.get(), Math.max(0L, value));
    }

    public static long getHannaBlessingCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return getHannaBlessingCooldownEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getHannaBlessingCooldownEnd(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(HANNA_BLESSING_COOLDOWN_END.get());
    }

    public static void setHannaBlessingCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setHannaBlessingCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setHannaBlessingCooldownEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(HANNA_BLESSING_COOLDOWN_END.get(), Math.max(0L, value));
    }

    /**
     * 「飞星」筹码(紫色飞星 / 金色飞星)的 **共享**触发冷却截止刻(绝对 gameTime)。
     * <p>两枚筹码同时装备时共用同一计时器 ⇒ 只此一键。该计时器**不创建任何效果**,
     * 仅在 tooltip 中显示剩余秒数。仅服务端。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> SHOOTING_STAR_COOLDOWN_END =
            ATTACHMENTS.register("shooting_star_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getShootingStarCooldownEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(SHOOTING_STAR_COOLDOWN_END.get());
    }

    public static void setShootingStarCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(SHOOTING_STAR_COOLDOWN_END.get(), Math.max(0L, value));
    }

    /**
     * 机械师立牌 megas 被动「物资补充」的下一次发放基准刻（绝对 gameTime，long）。
     *
     * <p>手牌 &lt; 6 张时每 1:00（1200 tick）自动获得 1 张随机卡牌；本键记录「下一次允许发放」的
     * 绝对刻，由 {@code MegasSignItem#onCurioTick} 每 tick 判定到期并推进。仅服务端使用，
     * <b>不 sync</b>（客户端无需预检，tooltip 不读它）。
     *
     * <p>26.1.2 迁移:按本文件头部约定, {@code .serialize} 须包成 {@code .fieldOf("value")}。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> MEGAS_RESUPPLY_NEXT_TICK =
            ATTACHMENTS.register("megas_resupply_next_tick", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getMegasResupplyNextTick(net.minecraft.world.entity.player.Player player) {
        return getMegasResupplyNextTick((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getMegasResupplyNextTick(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(MEGAS_RESUPPLY_NEXT_TICK.get());
    }

    public static void setMegasResupplyNextTick(net.minecraft.world.entity.player.Player player, long value) {
        setMegasResupplyNextTick((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setMegasResupplyNextTick(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(MEGAS_RESUPPLY_NEXT_TICK.get(), Math.max(0L, value));
    }

    //  超天酱立牌(kangel)+ 地雷女立牌(ame)（2026-10-16 冻结规格）

    /**
     * 超天酱立牌(kangel)被动「小天使请安」的**粉丝数真值**(0..10,上限见
     * {@code KangelSignItem#MAX_FANS})。
     *
     * <p><b>必须带 {@code .copyOnDeath()}</b>:用户要求「粉丝数永久有效,且死亡后不会清空。
     * 即使目标被击杀,其拥有的粉丝数一样保留」(玩家拆卸立牌后重置为 0)。目标被击杀**不**减少计数
     * (计数只随「新目标首次登记」增长)。
     *
     * <p><b>需 {@code .sync()}</b>:客户端 tooltip 的计数器行读它(与 sherry 推理时间「读已同步效果」
     * 的口径不同 —— 本立牌同时把粉丝数镜像成 {@code kangel_fan} 效果图标,但**计数器行**取附件真值,
     * 由 {@code ModTooltipHandler} 在客户端直接读)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> KANGEL_FAN_COUNT =
            ATTACHMENTS.register("kangel_fan_count", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .sync(ByteBufCodecs.INT)
                    .build());

    public static int getKangelFanCount(net.minecraft.world.entity.player.Player player) {
        return getKangelFanCount((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getKangelFanCount(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(KANGEL_FAN_COUNT.get());
    }

    public static void setKangelFanCount(net.minecraft.world.entity.player.Player player, int value) {
        setKangelFanCount((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKangelFanCount(net.minecraft.world.entity.LivingEntity entity, int value) {
        entity.setData(KANGEL_FAN_COUNT.get(), Math.max(0, value));
    }

    /**
     * **已登记目标 UUID 集**(逗号分隔) —— 「每个目标对每个超天酱玩家只计 1 个粉丝」的唯一判据。
     *
     * <p>写法与寿命都沿用 {@link #SHERRY_REASONING_TARGETS} 的字符串集口径(超
     * {@code KangelSignItem#MAX_TRACKED_TARGETS} 按最旧淘汰);**卸下立牌即清空**。
     * <b>跨死亡保留</b>(用户原话「粉丝数永久有效,且死亡后不会清空」⇒ 与计数同寿命)。
     * 不 {@code .sync()}:仅服务端判定,客户端不读。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> KANGEL_FAN_TARGETS =
            ATTACHMENTS.register("kangel_fan_targets", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static String getKangelFanTargets(net.minecraft.world.entity.player.Player player) {
        return getKangelFanTargets((net.minecraft.world.entity.LivingEntity) player);
    }

    public static String getKangelFanTargets(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(KANGEL_FAN_TARGETS.get());
    }

    public static void setKangelFanTargets(net.minecraft.world.entity.player.Player player, String value) {
        setKangelFanTargets((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setKangelFanTargets(net.minecraft.world.entity.LivingEntity entity, String value) {
        entity.setData(KANGEL_FAN_TARGETS.get(), value == null ? "" : value);
    }

    /**
     * 地雷女立牌(ame)「爱」**层数真值**(0..上限)。**跨死亡保留**(用户原话「爱层数死亡后不会清空」);
     * **卸下清零**(见 {@code AmeSignItem#clearSignData})。层数的 HUD 显示走
     * {@code effect/AmeLoveEffect} 的镜像效果(层数 = {@code amplifier + 1},无限时长)。
     * <b>需 {@code .sync()}</b>:客户端 tooltip 的「爱：当前/上限」计数器行读它。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> AME_LOVE_LAYERS =
            ATTACHMENTS.register("ame_love_layers", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .sync(ByteBufCodecs.INT)
                    .build());

    public static int getAmeLoveLayers(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveLayers((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getAmeLoveLayers(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(AME_LOVE_LAYERS.get());
    }

    public static void setAmeLoveLayers(net.minecraft.world.entity.player.Player player, int value) {
        setAmeLoveLayers((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setAmeLoveLayers(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(AME_LOVE_LAYERS.get(), Math.max(0, value));
    }

    /** 感情过量摄入的施放快照。支持重登，不随死亡保留。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> AME_LOVE_AT_CAST =
            ATTACHMENTS.register("ame_love_at_cast", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static int getAmeLoveAtCast(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveAtCast((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getAmeLoveAtCast(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(AME_LOVE_AT_CAST.get());
    }

    public static void setAmeLoveAtCast(net.minecraft.world.entity.player.Player player, int value) {
        setAmeLoveAtCast((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setAmeLoveAtCast(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(AME_LOVE_AT_CAST.get(), Math.max(0, value));
    }

    /**
     * 地雷女立牌(ame)「爱」的**层数上限**(默认 {@code AmeSignItem#AME_LOVE_CAP_DEFAULT} = 4;
     * 主动「感情过量摄入」自然到期后按施放时的层数增长,最高 {@code AmeSignItem#AME_LOVE_CAP_MAX} = 32)。
     * **跨死亡保留**;**卸下清零**回默认值。需 {@code .sync()}(同 {@link #AME_LOVE_LAYERS} 的计数器行)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> AME_LOVE_CAP =
            ATTACHMENTS.register("ame_love_cap", () -> AttachmentType.builder(() -> 4)
                    .serialize(Codec.INT.fieldOf("value"))
                    .copyOnDeath()
                    .sync(ByteBufCodecs.INT)
                    .build());

    public static int getAmeLoveCap(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveCap((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getAmeLoveCap(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(AME_LOVE_CAP.get());
    }

    public static void setAmeLoveCap(net.minecraft.world.entity.player.Player player, int value) {
        setAmeLoveCap((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setAmeLoveCap(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(AME_LOVE_CAP.get(), Math.max(1, value));
    }

    /**
     * 地雷女立牌(ame)「爱」获得闸门的**下次可获层刻**(绝对 gameTime;0 = 无闸门)。
     * 每 {@code AmeSignItem#LOVE_GAIN_INTERVAL_TICKS}(= 30 秒)最多 1 层,
     * **该闸门同时约束一心同体供给方送入的层数**。不跨死亡(重生后闸门归零 ⇒ 立刻可再获 1 层);
     * 不 {@code .sync()}(仅服务端判定,客户端不读)。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> AME_LOVE_GAIN_CD_END =
            ATTACHMENTS.register("ame_love_gain_cd_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static long getAmeLoveGainCdEnd(net.minecraft.world.entity.player.Player player) {
        return getAmeLoveGainCdEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getAmeLoveGainCdEnd(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(AME_LOVE_GAIN_CD_END.get());
    }

    public static void setAmeLoveGainCdEnd(net.minecraft.world.entity.player.Player player, long value) {
        setAmeLoveGainCdEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setAmeLoveGainCdEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(AME_LOVE_GAIN_CD_END.get(), Math.max(0L, value));
    }

    /**
     * 怪力乱神立牌(lingling)「拦截者」的**首次装备发放标记**(§4.1):
     * {@code true} = 该玩家已享受过一次「首次装备发 2 张强化拒止」。
     * 不 {@code .sync()}(仅服务端判定);**必须 {@code copyOnDeath}**(§4.1「一生一次」跨死亡保留)。
     * **不得**改用 {@code StarLightManager.claimEquipGrant} —— 那条链卸下会 release ⇒ 可刷。
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> LINGLING_GRANTED =
            ATTACHMENTS.register("lingling_granted", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"))
                    .copyOnDeath()
                    .build());

    public static boolean isLinglingGranted(net.minecraft.world.entity.player.Player player) {
        return isLinglingGranted((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isLinglingGranted(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(LINGLING_GRANTED.get());
    }

    public static void setLinglingGranted(net.minecraft.world.entity.player.Player player, boolean value) {
        setLinglingGranted((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setLinglingGranted(net.minecraft.world.entity.LivingEntity holder, boolean value) {
        holder.setData(LINGLING_GRANTED.get(), value);
    }

    /** 调酒师：目标选择确认后暂存的目标 UUID（空串 = 无）。选卡取消即清空。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> JILL_PENDING_TARGET =
            ATTACHMENTS.register("jill_pending_target", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value")).build());

    /** 调酒师：主动 buff 受惠目标 UUID（空串 = 无；到期/卸下清除）。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> JILL_BUFF_TARGET =
            ATTACHMENTS.register("jill_buff_target", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value")).build());

    /** 调酒师：主动 buff 到期刻（绝对 gameTime；0 = 无）。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> JILL_BUFF_END =
            ATTACHMENTS.register("jill_buff_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value")).build());

    // ── 少主立牌「双赢」：筹码商店限时折扣（双方各一次；不叠加、只刷新）──
    // 刻意**不进 ChipShopState**：那是玩家存档里的商店运行态（候选/次数/冷却），折扣是短时段 buff，
    // 且要能挂在附属注册的类玩家生物身上；口径见 shop/ChipShopDiscounts。

    /** 筹码折扣面额（星币；0 = 无折扣）。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> CHIP_DISCOUNT_AMOUNT =
            ATTACHMENTS.register("chip_discount_amount", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value")).sync(ByteBufCodecs.VAR_INT).build());

    /** 筹码折扣截止时刻（世界 gameTime；0 = 无折扣）。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> CHIP_DISCOUNT_UNTIL =
            ATTACHMENTS.register("chip_discount_until", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value")).sync(ByteBufCodecs.VAR_LONG).build());

    /** 筹码折扣面额（星币；0 = 无折扣）。 */
    public static int getChipDiscountAmount(net.minecraft.world.entity.LivingEntity living) {
        return living.getData(CHIP_DISCOUNT_AMOUNT.get());
    }

    public static void setChipDiscountAmount(net.minecraft.world.entity.LivingEntity living, int value) {
        living.setData(CHIP_DISCOUNT_AMOUNT.get(), Math.max(0, value));
    }

    /** 筹码折扣截止时刻（世界 gameTime；0 = 无折扣）。 */
    public static long getChipDiscountUntil(net.minecraft.world.entity.LivingEntity living) {
        return living.getData(CHIP_DISCOUNT_UNTIL.get());
    }

    public static void setChipDiscountUntil(net.minecraft.world.entity.LivingEntity living, long value) {
        living.setData(CHIP_DISCOUNT_UNTIL.get(), value);
    }

    /** 少主：目标选择确认后暂存的目标 UUID（空串 = 无）。选卡取消即清空。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> AL_PENDING_TARGET =
            ATTACHMENTS.register("al_pending_target", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value")).build());

    public static String getAlPendingTarget(net.minecraft.world.entity.player.Player player) {
        return player.getData(AL_PENDING_TARGET.get());
    }

    public static void setAlPendingTarget(net.minecraft.world.entity.player.Player player, String value) {
        player.setData(AL_PENDING_TARGET.get(), value == null ? "" : value);
    }

    /** 多萝西：主动窗口结束刻（0 = 无窗口）。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> DOROTHY_WINDOW_END =
            ATTACHMENTS.register("dorothy_window_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value")).sync(ByteBufCodecs.VAR_LONG).build());

    /** 多萝西：窗口内已结算「每人一次」的友方玩家 UUID（"uuid,uuid" 逗号分隔；每次主动施放与窗口结束时清零）。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> DOROTHY_PARTNERS_ONCE =
            ATTACHMENTS.register("dorothy_partners_once", () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING.fieldOf("value")).build());

    /** 多萝西：当前攻击加成总量（窗口内每人 1 点 + 满层转化值）。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> DOROTHY_ATTACK_BONUS =
            ATTACHMENTS.register("dorothy_attack_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value")).sync(ByteBufCodecs.VAR_INT).build());

    /** 多萝西：被动回血的冷却结束刻。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> DOROTHY_HEAL_COOLDOWN_END =
            ATTACHMENTS.register("dorothy_heal_cooldown_end", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value")).build());

    /** 修女：被动累计攻击加成。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ALANA_PASSIVE_BONUS =
            ATTACHMENTS.register("alana_passive_bonus", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value")).sync(ByteBufCodecs.VAR_INT).build());

    /** 修女当前被动期间累计扣除的生命值。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> ALANA_PASSIVE_DAMAGE_TAKEN =
            ATTACHMENTS.register("alana_passive_damage_taken", () -> AttachmentType.builder(() -> 0.0F)
                    .serialize(Codec.FLOAT.fieldOf("value")).build());

    /** 大肥鱼：上一 tick 的精确位置快照（x,y,z；空 = 尚无快照）。仅内存态：登录/重登后重建快照。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<List<Double>>> DEEPSEEK_LAST_POS =
            ATTACHMENTS.register("deepseek_last_pos", () -> AttachmentType.builder(() -> List.<Double>of())
                    .build());

    /** 大肥鱼：摸鱼中累计的移动 tick（满 100 解除摸鱼；中途停下不清零）。仅内存态。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> DEEPSEEK_MOVE_TICKS =
            ATTACHMENTS.register("deepseek_move_ticks", () -> AttachmentType.builder(() -> 0)
                    .build());

    /** 大肥鱼：主动攻/防加成结束刻（0 = 无加成）。仅内存态：与瞬态攻/防修饰符同寿命。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> DEEPSEEK_BUFF_END =
            ATTACHMENTS.register("deepseek_buff_end", () -> AttachmentType.builder(() -> 0L)
                    .build());

    /** 大肥鱼：上一次 Curio tick 的 gameTime（0 = 尚未记录）。仅内存态：检测 tick 中断。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> DEEPSEEK_LAST_TICK =
            ATTACHMENTS.register("deepseek_last_tick", () -> AttachmentType.builder(() -> 0L)
                    .build());

    /** 大肥鱼：静止起始刻。 */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> DEEPSEEK_IDLE_SINCE =
            ATTACHMENTS.register("deepseek_idle_since", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value")).build());

    public static String getJillPendingTarget(net.minecraft.world.entity.player.Player player) {
        return player.getData(JILL_PENDING_TARGET.get());
    }

    public static void setJillPendingTarget(net.minecraft.world.entity.player.Player player, String value) {
        player.setData(JILL_PENDING_TARGET.get(), value == null ? "" : value);
    }

    public static String getJillBuffTarget(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(JILL_BUFF_TARGET.get()) ? holder.getData(JILL_BUFF_TARGET.get()) : "";
    }

    public static void setJillBuffTarget(net.minecraft.world.entity.LivingEntity holder, String value) {
        holder.setData(JILL_BUFF_TARGET.get(), value == null ? "" : value);
    }

    public static long getJillBuffEnd(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasData(JILL_BUFF_END.get()) ? holder.getData(JILL_BUFF_END.get()) : 0L;
    }

    public static void setJillBuffEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(JILL_BUFF_END.get(), value);
    }

    public static long getDorothyWindowEnd(net.minecraft.world.entity.player.Player player) {
        return getDorothyWindowEnd((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getDorothyWindowEnd(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(DOROTHY_WINDOW_END.get());
    }

    public static void setDorothyWindowEnd(net.minecraft.world.entity.player.Player player, long value) {
        setDorothyWindowEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setDorothyWindowEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(DOROTHY_WINDOW_END.get(), value);
    }

    public static int getDorothyAttackBonus(net.minecraft.world.entity.player.Player player) {
        return getDorothyAttackBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getDorothyAttackBonus(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(DOROTHY_ATTACK_BONUS.get());
    }

    public static void setDorothyAttackBonus(net.minecraft.world.entity.player.Player player, int value) {
        setDorothyAttackBonus((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setDorothyAttackBonus(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(DOROTHY_ATTACK_BONUS.get(), Math.max(0, value));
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
        return holder.getData(DOROTHY_HEAL_COOLDOWN_END.get());
    }

    public static void setDorothyHealCooldownEnd(net.minecraft.world.entity.player.Player player, long value) {
        setDorothyHealCooldownEnd((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setDorothyHealCooldownEnd(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(DOROTHY_HEAL_COOLDOWN_END.get(), value);
    }

    public static void clearDorothyPartners(net.minecraft.world.entity.player.Player player) {
        clearDorothyPartners((net.minecraft.world.entity.LivingEntity) player);
    }

    public static void clearDorothyPartners(net.minecraft.world.entity.LivingEntity holder) {
        holder.setData(DOROTHY_PARTNERS_ONCE.get(), "");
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
        String onceRaw = holder.getData(DOROTHY_PARTNERS_ONCE.get());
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
        holder.setData(DOROTHY_PARTNERS_ONCE.get(), onceSb.toString());
        return true;
    }

    public static int getAlanaPassiveBonus(net.minecraft.world.entity.player.Player player) {
        return player.getData(ALANA_PASSIVE_BONUS.get());
    }

    public static void setAlanaPassiveBonus(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(ALANA_PASSIVE_BONUS.get(), Math.max(0, value));
    }

    public static float getAlanaPassiveDamageTaken(net.minecraft.world.entity.player.Player player) {
        return player.getData(ALANA_PASSIVE_DAMAGE_TAKEN.get());
    }

    public static void setAlanaPassiveDamageTaken(net.minecraft.world.entity.player.Player player, float value) {
        player.setData(ALANA_PASSIVE_DAMAGE_TAKEN.get(), value);
    }

    public static List<Double> getDeepseekLastPos(net.minecraft.world.entity.player.Player player) {
        return player.getData(DEEPSEEK_LAST_POS.get());
    }

    public static void setDeepseekLastPos(net.minecraft.world.entity.player.Player player, List<Double> value) {
        player.setData(DEEPSEEK_LAST_POS.get(), value == null ? List.<Double>of() : value);
    }

    public static int getDeepseekMoveTicks(net.minecraft.world.entity.player.Player player) {
        return player.getData(DEEPSEEK_MOVE_TICKS.get());
    }

    public static void setDeepseekMoveTicks(net.minecraft.world.entity.player.Player player, int value) {
        player.setData(DEEPSEEK_MOVE_TICKS.get(), Math.max(0, value));
    }

    public static long getDeepseekBuffEnd(net.minecraft.world.entity.player.Player player) {
        return player.getData(DEEPSEEK_BUFF_END.get());
    }

    public static void setDeepseekBuffEnd(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(DEEPSEEK_BUFF_END.get(), value);
    }

    public static long getDeepseekLastTick(net.minecraft.world.entity.player.Player player) {
        return player.getData(DEEPSEEK_LAST_TICK.get());
    }

    public static void setDeepseekLastTick(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(DEEPSEEK_LAST_TICK.get(), value);
    }

    public static long getDeepseekIdleSince(net.minecraft.world.entity.player.Player player) {
        return player.getData(DEEPSEEK_IDLE_SINCE.get());
    }

    public static void setDeepseekIdleSince(net.minecraft.world.entity.player.Player player, long value) {
        player.setData(DEEPSEEK_IDLE_SINCE.get(), value);
    }

    //  垃圾桶立牌(z3000,2026-11-13)
    //  仅服务端判定；攻击层数同步给客户端 tooltip。

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> Z3000_ATTACK_STACKS =
            ATTACHMENTS.register("z3000_attack_stacks", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    // 运行态镜像：Attributes.ATTACK_DAMAGE 不向客户端同步，供顶部数值栏读取。
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SYKES_ATTACK_BONUS =
            ATTACHMENTS.register("sykes_attack_bonus", () -> AttachmentType.builder(() -> 0)
                    .sync(ByteBufCodecs.VAR_INT)
                    .build());

    public static int getSykesAttackBonus(net.minecraft.world.entity.LivingEntity holder) {
        return holder != null && holder.hasData(SYKES_ATTACK_BONUS.get())
                ? Math.max(0, holder.getData(SYKES_ATTACK_BONUS.get())) : 0;
    }

    public static void setSykesAttackBonus(net.minecraft.world.entity.LivingEntity holder, int value) {
        if (holder == null) return;
        int next = Math.max(0, value);
        if (getSykesAttackBonus(holder) != next) {
            holder.setData(SYKES_ATTACK_BONUS.get(), next);
        }
    }

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> Z3000_HEALTHY_KILLS =
            ATTACHMENTS.register("z3000_healthy_kills", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("value"))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> Z3000_LAST_COOLDOWN_REDUCTION =
            ATTACHMENTS.register("z3000_last_cooldown_reduction", () -> AttachmentType.builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("value"))
                    .build());

    public static int getZ3000AttackStacks(net.minecraft.world.entity.player.Player player) {
        return getZ3000AttackStacks((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getZ3000AttackStacks(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(Z3000_ATTACK_STACKS.get());
    }

    public static void setZ3000AttackStacks(net.minecraft.world.entity.player.Player player, int value) {
        setZ3000AttackStacks((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setZ3000AttackStacks(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(Z3000_ATTACK_STACKS.get(), Math.max(0, value));
    }

    public static int getZ3000HealthyKills(net.minecraft.world.entity.player.Player player) {
        return getZ3000HealthyKills((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getZ3000HealthyKills(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(Z3000_HEALTHY_KILLS.get());
    }

    public static void setZ3000HealthyKills(net.minecraft.world.entity.player.Player player, int value) {
        setZ3000HealthyKills((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setZ3000HealthyKills(net.minecraft.world.entity.LivingEntity holder, int value) {
        holder.setData(Z3000_HEALTHY_KILLS.get(), Math.max(0, value));
    }

    public static long getZ3000LastCooldownReduction(net.minecraft.world.entity.player.Player player) {
        return getZ3000LastCooldownReduction((net.minecraft.world.entity.LivingEntity) player);
    }

    public static long getZ3000LastCooldownReduction(net.minecraft.world.entity.LivingEntity holder) {
        return holder.getData(Z3000_LAST_COOLDOWN_REDUCTION.get());
    }

    public static void setZ3000LastCooldownReduction(net.minecraft.world.entity.player.Player player, long value) {
        setZ3000LastCooldownReduction((net.minecraft.world.entity.LivingEntity) player, value);
    }

    public static void setZ3000LastCooldownReduction(net.minecraft.world.entity.LivingEntity holder, long value) {
        holder.setData(Z3000_LAST_COOLDOWN_REDUCTION.get(), value);
    }

    /** Read one actor-local deadline with the current platform's NBT API. */
    public static long actorDeadline(net.minecraft.world.entity.LivingEntity actor, String key) {
        return actor.getPersistentData().getLongOr(key, 0L);
    }
}
