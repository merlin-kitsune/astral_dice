package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.advancement.CardGoals;
import com.merlinkitsune.astral_dice.item.chip.BattleChipItem;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.sign.LinglingSignManager;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.chip.InfiniteGridChipItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;


import java.util.ArrayList;
import java.util.List;
import com.merlinkitsune.astral_dice.item.ModItems;

/**
 * 管理效果牌的出牌轮次。每次成功出牌都按当时的充能状态重新计时，
 * 无充能时为 {@value #COOLDOWN_SECONDS} 秒，有充能时上限为 {@value #CHARGE_COOLDOWN_CAP_SECONDS} 秒。
 * 冷却到期后重置本轮计数和逐轮奖励，牌面效果的持续时间独立计算。
 *
 * <p>冷却期间仍可用完本轮剩余次数。{@link #getMaxAllowed} 实时汇总基础次数、
 * 装备和临时加成，单轮最多 {@value AstralGameplayConstants#MAX_EFFECT_CARD_PLAYS} 张。
 * 客户端预检与服务端确认共用 {@link #isBlocked}。
 */
public final class EffectCardPeriod {
    private EffectCardPeriod() {
    }

    /** 效果牌公共冷却的基础时长，单位为秒。 */
    public static final int COOLDOWN_SECONDS = 45;
    /** 至少有 1 层充能时的公共冷却上限，单位为秒。 */
    public static final int CHARGE_COOLDOWN_CAP_SECONDS = 30;
    public static final int BASE_PLAYS = 1;

    // === 出牌数来源(可扩展) ===
    @FunctionalInterface
    public interface ExtraPlaySource {
        boolean isActive(Player player);

        // 出牌数加成(默认 +1;需要其他数值时匿名类覆写)
        default int amount() {
            return 1;
        }
    }

    // === 效果待定来源(可扩展):效果牌使用后是否仍在生效 ===
    @FunctionalInterface
    public interface EffectPendingSource {
        boolean isActive(Player player);

        // 供调试命令列出或清除效果。纯逻辑来源可返回 null。
        default MobEffect effect() {
            return null;
        }
    }

    private static final List<ExtraPlaySource> FIXED_SOURCES = new ArrayList<>();
    private static final List<ExtraPlaySource> TEMPORARY_SOURCES = new ArrayList<>();
    private static final List<EffectPendingSource> EFFECT_PENDING_SOURCES = new ArrayList<>();

    // 注册固定出牌数来源(佩戴即提供)
    public static void registerFixedSource(ExtraPlaySource source) {
        FIXED_SOURCES.add(source);
    }

    // 注册临时出牌数来源(效果/技能状态驱动)
    public static void registerTemporarySource(ExtraPlaySource source) {
        TEMPORARY_SOURCES.add(source);
    }

    // 注册效果待定来源(效果牌使用后判定其效果是否仍在生效)
    public static void registerEffectPendingSource(EffectPendingSource source) {
        EFFECT_PENDING_SOURCES.add(source);
    }

    // 将可查询和清除的牌面效果登记到调试列表。
    public static void registerEffectPendingSource(MobEffect effect) {
        registerEffectPendingSource(new EffectPendingSource() {
            @Override
            public boolean isActive(Player player) {
                return player.hasEffect(effect);
            }

            @Override
            public MobEffect effect() {
                return effect;
            }
        });
    }

    /** 供 clearcardeffect 使用的已注册效果列表，去重并跳过没有对应效果的来源。 */
    public static List<MobEffect> effectPendingEffects() {
        List<MobEffect> effects = new ArrayList<>();
        for (EffectPendingSource source : EFFECT_PENDING_SOURCES) {
            MobEffect effect = source.effect();
            if (effect != null && !effects.contains(effect)) {
                effects.add(effect);
            }
        }
        return List.copyOf(effects);
    }

    /**
     * 效果待定来源的**只读**视图(与 {@link #effectPendingSourceIds()} 一一对应、同序)——供调试命令
     * {@code /astralparty dump} 逐条输出「每个来源自己的 {@code isActive} 结果」。
     *
     * <p>返回 {@link List#copyOf} 的不可变副本,调用方无法改动注册表;顺序 = 注册顺序(静态块里的
     * 注册次序,长期稳定),因此输出行序稳定。本方法**只读**、不改变注册语义。
     *
     * <p>{@link #effectPendingEffects()} 是「去重后的效果清单」(可清对象),本方法是「逐条来源」
     * (可判定对象)——两者同源但用途不同,不要互相替代。
     */
    public static List<EffectPendingSource> effectPendingSources() {
        return List.copyOf(EFFECT_PENDING_SOURCES);
    }

    /**
     * 与 {@link #effectPendingSources()} **一一对应、同序**的稳定来源标识(调试输出用)。
     *
     * <p>效果驱动的来源取其效果注册 id 的**路径段**(如 {@code living_page}),这样标识既稳定
     * (不依赖匿名类的 {@code toString} / 对象身份哈希)又和效果注册 id 对得上;纯逻辑来源
     * (当前不存在)退化为按注册顺序的 {@code source_N}。同一效果被注册多次时,第 2 条起追加
     * {@code #2}、{@code #3} 保证唯一(当前 9 条来源各自对应不同效果,不会走到该分支)。
     */
    public static List<String> effectPendingSourceIds() {
        List<String> ids = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int i = 0; i < EFFECT_PENDING_SOURCES.size(); i++) {
            String base = pendingSourceId(EFFECT_PENDING_SOURCES.get(i), i);
            String unique = base;
            int suffix = 2;
            while (!seen.add(unique)) {
                unique = base + "#" + suffix++;
            }
            ids.add(unique);
        }
        return List.copyOf(ids);
    }

    private static String pendingSourceId(EffectPendingSource source, int index) {
        MobEffect effect = source.effect();
        if (effect != null) {
            net.minecraft.resources.ResourceLocation id =
                    net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getKey(effect);
            if (id != null) {
                return id.getPath();
            }
        }
        return "source_" + index;
    }

    static {
        // 装备提供的额外出牌次数。
        registerFixedSource(p -> hasCurio(p, ModItems.BIG_BACKPACK_CHIP.get()));
        registerFixedSource(p -> hasCurio(p, ModItems.NINJA_STAR_CHIP.get()));
        registerFixedSource(InfiniteGridChipItem::isEquipped);
        registerFixedSource(new ExtraPlaySource() {
            public boolean isActive(Player p) { return BattleChipItem.equipped(p, ModItems.ANCIENT_STAFF_CHIP); }
            public int amount() { return BattleChipItem.STAFF_PLAYS; }
        });
        // 临时加成按当前效果和本轮标记计算。
        registerTemporarySource(EffectCardPeriod::fateExtraPlay);     // 命运的指引效果(存在即 +1,覆盖式,不累计)
        registerTemporarySource(p -> ModAttachments.isCandyChipPlayBonusActive(p)); // 可口糖果:满血使用效果牌触发(每轮一次)
        registerTemporarySource(p -> ModAttachments.isSatellitePlayBonusActive(p)); // 探天卫星:使用轨道炮后触发(每 1:00 一次)
        // 立牌主动技能的一次性 +1 不再注册为"来源"(它是一次性授予、不是可由谓词反复判定的状态),
        // 直接由 EffectCardPeriod 的出牌轮自有字段承载,见 getMaxAllowed 的 EFFECT_CARD_BONUS_PLAYS。

        // 调试命令单独查询这些效果，出牌轮次由公共冷却决定。
        registerEffectPendingSource(ModEffects.MONSTER_LASER.get());
        registerEffectPendingSource(ModEffects.MONSTER_BRICK.get());
        registerEffectPendingSource(ModEffects.ORBITAL_STRIKE.get());
        registerEffectPendingSource(ModEffects.DIRECTIONAL_BLAST.get());
        registerEffectPendingSource(ModEffects.FATE_GUIDANCE.get());
        registerEffectPendingSource(ModEffects.KING_POWER.get());
        registerEffectPendingSource(ModEffects.BERSERK.get());
        registerEffectPendingSource(ModEffects.UNWAVERING.get());
    }

    static boolean fateExtraPlay(net.minecraft.world.entity.LivingEntity holder) {
        return holder.hasEffect(ModEffects.FATE_GUIDANCE.get());
    }

    /** 下次出牌启动的公共冷却时长，单位为 tick。 */
    public static long cooldownTicks(Player player) {
        return ChargeManager.effectCardCooldownTicks(player, COOLDOWN_SECONDS * 20L);
    }

    // 当前出牌数上限 = min(基础 1 + 固定 + 临时 + 本周期一次性追加, MAX_EFFECT_CARD_PLAYS)(实时计算)
    public static int getMaxAllowed(Player player) {
        int permit = player instanceof net.minecraft.server.level.ServerPlayer server
                ? com.merlinkitsune.astral_dice.item.sign.Permissions.plays(server)
                : com.merlinkitsune.astral_dice.party.AiSignals.extra(player);
        return Math.min(AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS, ordinaryPlays(player) + permit);
    }

    static int ordinaryPlays(Player player) {
        return Math.min(AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS, uncappedPlays(player));
    }

    public static int uncappedPlays(Player player) {
        int extra = SignSkillUpgrade.KOMACHI_EXTRA_PLAYS.value(player, 0);
        for (ExtraPlaySource source : FIXED_SOURCES) {
            if (source.isActive(player)) extra += source.amount();
        }
        for (ExtraPlaySource source : TEMPORARY_SOURCES) {
            if (source.isActive(player)) extra += source.amount();
        }
        // 活体书页:命中(前)已有 ≥3 层标记的目标时在本周期内累计 +1(仅当前周期,周期归零时清除;
        // 可叠加,非"效果存在即 +1"的开关式;补记入口 = grantLivingPageCycleBonus,且该入口自身封顶 9)
        extra += ModAttachments.getLivingPageCycleBonus(player);
        // 符卡-福随本轮出牌累加，强化拒止的立牌奖励另计。
        extra += ModAttachments.getFuCardCycleBonus(player);
        extra += EmaSignItem.extraPlaysThisRound(player);
        // 立牌主动技能一次性追加(仅当前出牌轮有效,周期结束由 clearRoundBonuses 清除)
        if (CurioSlotUtil.hasDiceEquipped(player)) {
            extra += getBonusPlays(player);
            int repulsionPlays = ModAttachments.getRepulsionCycleBonus(player);
            if (repulsionPlays > 0 && LinglingSignManager.isEquipped(player)) extra += repulsionPlays;
        }
        // 防御性下界:附件被写成负值(异常/溢出)时不得让上限退化为 0 或负数——
        // 否则 count >= max 恒成立,出牌会被永久判定为"已打满"
        if (extra < 0) extra = 0;
        // 单轮出牌数固定封顶(常量 9,不写入配置文件)
        return BASE_PLAYS + extra;
    }

    /**
     * 当前出牌轮由立牌主动技能一次性追加的出牌数(0/1)。
     * 与"固定/临时来源"不同,它是一次性**授予**的结果,不是可由谓词反复判定的状态。
     */
    public static int getBonusPlays(Player player) {
        return ModAttachments.getEffectCardBonusPlays(player);
    }

    /**
     * 授予「当前出牌轮 +1 张出牌数」的一次性效果(立牌主动技能入口)。
     *
     * <p><b>一次性</b>:同一出牌轮内只授予一次,不累积、不跨轮保留(周期结束时由
     * {@link #clearRoundBonuses} 清除,不需要也不允许调用方自行清理);出牌轮上限仍受
     * {@link AstralGameplayConstants#MAX_EFFECT_CARD_PLAYS} 封顶约束。
     *
     * @return true = 本次授予成功;false = 本轮已授予过(调用方据此拒绝技能释放,且不得消耗主动技能冷却)
     */
    public static boolean grantBonusPlay(Player player) {
        if (getBonusPlays(player) > 0) return false;
        ModAttachments.setEffectCardBonusPlays(player, 1);
        return true;
    }

    /**
     * 符卡-福每次成功使用都给本轮增加 1 次出牌机会，与忍者的额外次数叠加。
     * 加成计入 {@link #getMaxAllowed}，本次出牌仍照常重置冷却。
     */
    public static boolean grantFuCardBonusPlay(Player player) {
        return grantCycleBonusPlays(player, 1);
    }

    /** Cumulative extra plays granted by a card in the current round, under the shared play cap. */
    public static boolean grantCycleBonusPlays(Player player, int plays) {
        return grantCycleBonusPlays(player, plays, ModAttachments::getFuCardCycleBonus, ModAttachments::setFuCardCycleBonus);
    }

    public static void grantEmaCycleBonus(Player player) {
        grantCycleBonusPlays(player, EmaSignItem.EXTRA_EFFECT_CARD_PLAYS, ModAttachments::getEmaCycleBonus,
                (owner, plays) -> {
                    if (plays == EmaSignItem.EXTRA_EFFECT_CARD_PLAYS) ModAttachments.setEmaCycleBonus(owner, plays);
                });
    }

    public static boolean grantRepulsionCycleBonus(Player player, int plays) {
        return grantCycleBonusPlays(player, plays, ModAttachments::getRepulsionCycleBonus, ModAttachments::setRepulsionCycleBonus);
    }

    private static boolean grantCycleBonusPlays(Player player, int plays, ToIntFunction<Player> getBonus,
                                               ObjIntConsumer<Player> setBonus) {
        if (player == null || plays <= 0) return false;
        long cooldown = ModAttachments.getEffectCardCooldownEnd(player);
        // 计时已结束时，先清除旧回合再计入这张牌的奖励。
        if (cooldown > 0 && player.level().getGameTime() >= cooldown) {
            finishRound(player);
        }
        int current = getBonus.applyAsInt(player);
        int cap = AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS;
        if (current >= cap) return false;
        setBonus.accept(player, current + Math.min(plays, cap - current));
        return true;
    }

    /**
     * 活体书页「连续出牌」补记:命中**前**已有 ≥3 层标记的目标时,本出牌周期出牌数 +1。
     *
     * <p><b>用户裁决(2026-09-25)</b>:仅当命中标记层数 ≥ 3 才应用出牌数 +1,且严格遵守
     * 「单轮出牌数封顶 {@link AstralGameplayConstants#MAX_EFFECT_CARD_PLAYS}」的全局规则。
     * 判定用的层数由调用方({@code combat/LivingPageImpact#resolve})在**施加本次 1 层标记之前**读取。
     *
     * <p>命中可能晚于出牌。若出牌计数已清零，跳过这次补记。
     *
     * <p>与 {@link #grantBonusPlay} 的区别:后者是立牌主动技能的**一次性**授予(同一轮只成功一次),
     * 本方法每次满足条件的命中都可累加,但累加值本身也封顶
     * {@link AstralGameplayConstants#MAX_EFFECT_CARD_PLAYS}(避免周期长期不结算时无界增长)。
     *
     * @return true = 本次补记成功(+1);false = 未补记(本轮已归零或已达封顶)
     */
    public static boolean grantLivingPageCycleBonus(Player player) {
        if (player == null) return false;
        if (getPlayCount(player) <= 0) return false;
        int current = ModAttachments.getLivingPageCycleBonus(player);
        if (current >= AstralGameplayConstants.MAX_EFFECT_CARD_PLAYS) return false;
        ModAttachments.setLivingPageCycleBonus(player, current + 1);
        return true;
    }

    /**
     * 出牌轮归零:清除全部"仅当前出牌轮有效"的出牌数加成与标记。
     * {@link #forceResetRound} 统一清理到期回合和忍者宽限期满的强制重置
     * (玩家死亡清理自 2026-09-15「S4-C6 清理无效项」裁决后不再调用:这些键不是随死亡复制,
     * 新实体上本就是默认值),禁止在别处各自列一遍
     * (历史上分散清理曾导致状态残留与"上限中途下降"的永久锁死 BUG)。
     *
     * <p>⚠️ 本方法原有一行 {@code ElectricGloveChipItem.disarmAoe(player)}
     * (解除电击手套的「周期武装」)随「周期溅伤 → 该牌本次扩散」改造**一并移除** ——
     * 新版电击手套不再持有任何玩家级武装状态,自然没有「周期归零时要清」的东西。
     * (旧注释里那条 {@code forceResetRound} 与 {@code tick} 清理口径不等价的教训仍有效:
     * 本方法仍是"两条轮次完全重置路径共用同一套清理口径"的唯一落点。)
     */
    public static void clearRoundBonuses(Player player) {
        CardGoals.reset(player);
        com.merlinkitsune.astral_dice.item.sign.DragonSkill.newRound(player);
        ModAttachments.setEffectCardBonusPlays(player, 0);
        ModAttachments.setCandyChipPlayBonusActive(player, false);
        ModAttachments.setSatellitePlayBonusActive(player, false);
        ModAttachments.setLivingPageCycleBonus(player, 0);
        // 清除出牌带来的累计追加次数。
        ModAttachments.setFuCardCycleBonus(player, 0);
        ModAttachments.setRepulsionCycleBonus(player, 0);
        ModAttachments.setEmaCycleBonus(player, 0);
        // ⚠️ 原有的 ElectricGloveChipItem.disarmAoe(player) 已随电击手套改造移除
        //    (新版不再持有任何玩家级武装状态)。
    }

    /**
     * 回合完成后通知立牌主动技能。已有冷却尚未结束或仅修复冷却计时的回合仍在进行。
     *
     * <p>用途:忍者立牌主动"忍术连击"的锁定跟随出牌周期,其主动冷却从"该轮出牌状态完全重置那一刻"开始
     * (见 {@code BaseSignItem#onEffectCardRoundReset})。
     */
    public static void onRoundFullyReset(Player player) {
        com.merlinkitsune.astral_dice.item.sign.BaseSignItem.onEffectCardRoundReset(player);
    }

    /**
     * 强制重置当前出牌轮(忍者主动"宽限 1:00 内未出任何效果牌"的保险,见
     * {@code BaseSignItem#tickSignActiveLock}):出牌数、出牌冷却与全部"每轮一次"标记一并归零
     * (与 {@link #tick} 和 {@link #registerPlay} 处理轮次到期时共用清理逻辑)。
     *
     * <p>**不**回调 {@link #onRoundFullyReset}:调用方自行决定后续迁移
     * (忍者在此之后立即让自己的主动技能进入冷却)。
     */
    public static void forceResetRound(Player player) {
        ModAttachments.setEffectCardCooldownEnd(player, 0);
        ModAttachments.setEffectCardPlayCount(player, 0);
        clearRoundBonuses(player);
    }

    private static void finishRound(Player player) {
        forceResetRound(player);
        onRoundFullyReset(player);
    }

    // 本轮已出牌数
    public static int getPlayCount(Player player) {
        return ModAttachments.getEffectCardPlayCount(player);
    }

    /** 到期即进入新一轮，即使清理计数的 tick 尚未执行也可出牌。 */
    public static boolean isBurstFull(Player player) {
        long cdEnd = ModAttachments.getEffectCardCooldownEnd(player);
        if (cdEnd > 0 && player.level().getGameTime() >= cdEnd) return false;
        int count = getPlayCount(player);
        if (count <= 0) return false;
        return count >= getMaxAllowed(player);
    }

    // 冷却是否进行中
    public static boolean isCooldownActive(Player player) {
        long cdEnd = ModAttachments.getEffectCardCooldownEnd(player);
        return cdEnd > 0 && player.level().getGameTime() < cdEnd;
    }

    /** 供调试命令查询仍在生效的牌面效果。该结果不参与出牌判定。 */
    public static boolean isEffectPending(Player player) {
        for (EffectPendingSource source : EFFECT_PENDING_SOURCES) {
            if (source.isActive(player)) {
                return true;
            }
        }
        return false;
    }

    /** 公共冷却剩余的游戏刻数。 */
    public static long getRemainingBlockTicks(Player player) {
        long now = player.level().getGameTime();
        return Math.max(0, ModAttachments.getEffectCardCooldownEnd(player) - now);
    }

    // 公共冷却剩余秒数，向上取整。
    public static int getRemainingBlockSeconds(Player player) {
        return (int) Math.ceil(getRemainingBlockTicks(player) / 20.0);
    }

    /** 本轮出牌次数用尽时才拦截出牌。 */
    public static boolean isBlocked(Player player) {
        return isBurstFull(player);
    }

    /**
     * 通过 {@link #isBlocked} 检查并成功使用效果牌后，登记本次出牌。
     * 每次登记都按 {@link #cooldownTicks} 计算到期时刻。两次出牌之间的充能变化不会改写已有倒计时。
     */
    public static void registerPlay(Player player) {
        // 忍者主动"锁定(生效中)"期的出牌佐证(第二批「三态化」第 4 条):期内**出过任何效果牌**即置真。
        // 唯一置真入口(registerPlay 全仓唯一调用点 = BaseEffectCardItem 的服务端出牌路径);
        // 该标记跨周期边界保持(不能读 play_count / bonus_plays,两者都会被周期边界归零)。
        if (!player.level().isClientSide() && com.merlinkitsune.astral_dice.item.sign.BaseSignItem
                .isSignActiveLocked(player)) {
            ModAttachments.setSignActiveLockPlayed(player, true);
        }
        long now = player.level().getGameTime();
        long cooldown = ModAttachments.getEffectCardCooldownEnd(player);
        int played = ModAttachments.getEffectCardPlayCount(player);
        // 先清理已到期的轮次，或缺少冷却记录且次数已用尽的旧计数。
        if ((cooldown > 0 && now >= cooldown)
                || (cooldown <= 0 && played > 0 && played >= getMaxAllowed(player))) {
            finishRound(player);
        }
        int count = ModAttachments.getEffectCardPlayCount(player) + 1;
        ModAttachments.setEffectCardPlayCount(player, count);
        long cooldownTicks = cooldownTicks(player);
        ModAttachments.setEffectCardCooldownEnd(player, now + cooldownTicks);
    }

    /** 公共冷却到期时结算本轮。若旧计数已达上限且缺少到期时间，补记一次冷却以便恢复。 */
    public static void tick(Player player) {
        long now = player.level().getGameTime();
        long cooldown = ModAttachments.getEffectCardCooldownEnd(player);
        int played = ModAttachments.getEffectCardPlayCount(player);
        if (cooldown > 0 && now < cooldown) return;          // 冷却进行中:不动
        if (cooldown <= 0) {
            if (played <= 0) return;                          // 无残留(不凭空开冷却)
            if (played < getMaxAllowed(player)) return;
            long recoverTicks = cooldownTicks(player);
            ModAttachments.setEffectCardCooldownEnd(player, now + recoverTicks);
            return;
        }
        finishRound(player);
    }

    private static boolean hasCurio(Player player, net.minecraft.world.item.Item item) {
        var curios = com.merlinkitsune.starengine.item.CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(item)).isPresent();
    }
}
