package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.combat.DamageNumberAggregator;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.MisfortuneEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 「符卡-祸」(风水师立牌 zhao 的专属伤害效果牌)。
 *
 * <h2>使用</h2>
 * 沿用效果牌基类的「手持即选择」路径:主手手持自动开启目标选择会话,目标类型
 * {@link TargetType#CREATURE_OR_RIVAL} —— 即**效果牌口径**的敌对目标
 * (敌对生物 ∪ 中立生物(宠物除外) ∪ **未驯服的可驯服生物**,口径见 {@code combat/CreatureTargets})
 * **并含「非同队伍的玩家」**({@code target/SelectorTargets} 把该类型路由到
 * {@code CreatureTargets#isCreatureTarget} 与「非队友玩家」两处;
 * 队友玩家 / 被动生物 / 村民 / 自己**不可选**,{@code allowSelf=false})。确认后对目标造成 <b>1</b> 点伤害。
 * <p>⚠️ 本牌与活体书页改用**效果牌专用**口径(比立牌选择器的 {@code ENEMY_OR_RIVAL}
 * 多出「未驯服的狼/猫/鹦鹉」与「无主的马/驴/骡/骆驼/羊驼」);⚠️ **立牌选择器口径本身不变**。
 *
 * <h2>持有代价(厄运)</h2>
 * <ul>
 *   <li><b>厄运效果层数 == 持有张数</b>:由 {@link #tick} 每 20 tick 把背包(主背包 + 副手)里的
 *       符卡-祸总张数镜像到 {@code astral_dice:misfortune}(张数 0 ⇒ 无该效果);</li>
 *   <li><b>每 2:00 周期伤害</b>:伤害 = 「**结算时刻**当前张数」;计时器(附件
 *       {@code ModAttachments#HUO_CARD_NEXT_DAMAGE_TICK},绝对刻)只在首次持有时起算一次,
 *       此后**只由结算推进**——发牌/用牌/丢弃都不改写它
 *       ⇒ 张数增减**不影响计时器**(计时器与结算分离)。</li>
 * </ul>
 *
 * <p><b>2026-09-20 变更</b>:原先的「持有期间禁止丢弃」(Q 键丢弃被拒 / 拖出 GUI 兜底退还 /
 * 潜影盒・收纳袋拒绝收纳)**已按用户指令整体移除** —— 本牌现在可以自由丢弃与收纳,
 * 持有代价只保留上面的厄运层数与 2:00 周期伤害。
 *
 * <p>图标 = {@code images/符卡-祸.png}(实装路径 {@code textures/item/huo_card.png});
 * 厄运图标 = {@code images/厄运.png}({@code textures/mob_effect/misfortune.png})。
 */
public class HuoCardItem extends BaseEffectCardItem {

    public static final String ACTION_ID = "huo_card";

    /**
     * 锁定范围（格）：「符卡-祸」的初始射程。
     *
     * <p>该值同时决定客户端准星的射线长度、半径高亮圆与服务端确认允许的最大距离（距离一律
     * 按三维计算，含垂直高度差）。声明值上限 32 格；玩家侧加成（探天卫星筹码 / 书页射程）经
     * {@code target/SelectorRangeModifiers} 统一生效。半径契约见 AGENTS.md 第 15 条。
     */
    public static final double LOCK_RANGE = 32.0D;

    /** 对敌对目标造成的伤害 */
    public static final float DAMAGE = 1.0F;

    public static float hitDamage(Player player) {
        return hitDamage((LivingEntity) player);
    }

    private static float hitDamage(LivingEntity player) {
        return DAMAGE + SignLevelSixUpgrade.effectCardDamageBonus(player);
    }

    /** 「厄运」周期伤害间隔:2:00 */
    public static final int CURSE_PERIOD_TICKS = 2400;

    static {
        // 效果牌口径的敌对目标(含非同队玩家):TargetType.CREATURE_OR_RIVAL;不可对自己使用
        registerSelectorAction(ACTION_ID, TargetType.CREATURE_OR_RIVAL, false, LOCK_RANGE);
    }

    public HuoCardItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String cardTypeId() {
        return ACTION_ID;
    }

    @Override
    protected boolean isExclusive() {
        return true;
    }

    @Override
    public String selectorActionId() {
        return ACTION_ID;
    }

    @Override
    protected void applyEffect(Level level, Player user, LivingEntity applyTo, ItemStack stack) {
        cast(level, user, applyTo, stack);
        ExclusiveCardUtil.bindIfAbsent(stack, user);
    }

    static boolean cast(Level level, LivingEntity user, LivingEntity applyTo, ItemStack stack) {
        if (applyTo != null && applyTo.isAlive()) {
            // 对目标造成效果牌魔法伤害，击杀归属沿用施放者。
            DamageSource huoSource = ModDamageTypes.cardSpell(level, user, stack, applyTo);
            float damage = hitDamage(user);
            // 跳数字：不自行发包，登记组别后由 DamageNumberAggregator 取终值
            DamageNumberAggregator.tag(applyTo, huoSource, DamageNumberAggregator.Group.SPELL);
            // 法术伤害源 getEntity() 仍指施放者 ⇒ 必须走「内部波及结算窗口」，否则会被当成玩家直接攻击重走骰战
            boolean hit;
            DiceCombatEvents.beginAoe();
            try {
                hit = applyTo.hurt(huoSource, damage);
            } finally {
                DiceCombatEvents.endAoe();
            }
            // 命中音效：与活体书页同一分档口径，在**被击中位置**播放
            if (hit || user instanceof Player)
                CardSettlement.after("impact sound", () -> playHitSound(applyTo.level(), applyTo, (int) damage));
            return hit;
        }
        return false;
    }

    //  厄运:层数镜像 + 每 2:00 周期伤害(计时器与结算分离)

    /**
     * 玩家当前持有的符卡-祸总张数(**主物品栏 + 副手**;唯一的"持有张数"真值来源)。
     *
     * <p>口径 = 主物品栏 {@code player.getInventory().items}(与
     * {@code item/chip/SmartWatchChipItem#countCards} 一致)**加上副手**
     * {@code player.getOffhandItem()} —— 2026-09-19 用户裁决:副手持有的符卡-祸**同样计入**
     * 厄运层数与周期伤害(此前只算主物品栏属缺陷)。**放进普通容器后仍不计入**
     * (容器标签页/末影箱等都不算"持有"),这正是"持有代价"这条机制的既有形状。
     * ⚠️ 1.20.1 的 {@code Inventory#getContainerSize()} 含护甲与副手槽 ⇒ 本方法**不得**用它遍历
     * (否则副手既被计入、又会被下面的副手读取重复计一次);只遍历 {@code items} + 单独读一次副手,
     * 与 1.21.1 逐字同形。
     */
    private static final Set<LivingEntity> ACTIVE_ENTITY_HUO_HOLDERS =
            Collections.newSetFromMap(new WeakHashMap<>());

    public static void trackEntity(LivingEntity entity) {
        if (entity != null && !(entity instanceof Player) && !entity.level().isClientSide()) {
            ACTIVE_ENTITY_HUO_HOLDERS.add(entity);
        }
    }

    public static void untrackEntity(LivingEntity entity) {
        if (entity != null) {
            ACTIVE_ENTITY_HUO_HOLDERS.remove(entity);
        }
    }

    public static void tickTrackedEntities(MinecraftServer server) {
        if (server == null || ACTIVE_ENTITY_HUO_HOLDERS.isEmpty()) return;
        for (LivingEntity holder : List.copyOf(ACTIVE_ENTITY_HUO_HOLDERS)) {
            if (holder == null || holder.isRemoved() || !holder.isAlive() || holder.level().isClientSide()) {
                ACTIVE_ENTITY_HUO_HOLDERS.remove(holder);
                continue;
            }
            if (holder.level().getServer() != server) continue;
            if (holder.tickCount % 20 != 0) continue;
            tick(holder);
            if (count(holder) <= 0) {
                ACTIVE_ENTITY_HUO_HOLDERS.remove(holder);
            }
        }
    }

    public static int count(Player player) {
        if (player == null) return 0;
        int total = 0;
        for (ItemStack s : player.getInventory().items) {
            if (!s.isEmpty() && s.is(ModItems.HUO_CARD.get())) total += s.getCount();
        }
        // 副手:2026-09-19 用户裁决「副手持有也要加厄运层数」⇒ 单独计入(不遍历 getContainerSize)
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.is(ModItems.HUO_CARD.get())) total += off.getCount();
        return total;
    }

    public static int count(LivingEntity holder) {
        if (holder == null) return 0;
        if (holder instanceof Player player) return count(player);
        int total = 0;
        Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        ItemStack main = holder.getMainHandItem();
        if (!main.isEmpty() && seen.add(main) && main.is(ModItems.HUO_CARD.get())) total += main.getCount();
        ItemStack off = holder.getOffhandItem();
        if (!off.isEmpty() && seen.add(off) && off.is(ModItems.HUO_CARD.get())) total += off.getCount();
        var handler = PlayerLikeTargets.find(holder);
        if (handler != null) {
            for (ItemStack s : handler.inventory(holder)) {
                if (s != null && !s.isEmpty() && seen.add(s) && s.is(ModItems.HUO_CARD.get())) {
                    total += s.getCount();
                }
            }
        }
        return total;
    }

    /**
     * 移除背包(主背包 + 副手)里的**全部**符卡-祸,返回移除的总张数。
     * 不触碰「厄运」计时器(计时器与持有张数解耦)。
     */
    public static int removeAll(Player player) {
        if (player == null || player.level().isClientSide()) return 0;
        int removed = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || !s.is(ModItems.HUO_CARD.get())) continue;
            removed += s.getCount();
            inv.setItem(i, ItemStack.EMPTY);
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.is(ModItems.HUO_CARD.get())) {
            removed += off.getCount();
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
        return removed;
    }

    public static int removeAll(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        if (holder instanceof Player player) return removeAll(player);
        int removed = 0;
        ItemStack main = holder.getMainHandItem();
        if (!main.isEmpty() && main.is(ModItems.HUO_CARD.get())) {
            removed += main.getCount();
            holder.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        ItemStack off = holder.getOffhandItem();
        if (!off.isEmpty() && off.is(ModItems.HUO_CARD.get())) {
            removed += off.getCount();
            holder.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
        var handler = PlayerLikeTargets.find(holder);
        if (handler != null) {
            int bagRemoved = 0;
            Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());
            seen.add(main);
            seen.add(off);
            seen.add(holder.getMainHandItem());
            seen.add(holder.getOffhandItem());
            for (ItemStack s : handler.inventory(holder)) {
                if (s == null || s.isEmpty() || !seen.add(s) || !s.is(ModItems.HUO_CARD.get())) continue;
                int n = s.getCount();
                s.shrink(n);
                bagRemoved += n;
            }
            if (bagRemoved > 0) {
                ActorAuthority.changed(handler, holder);
                removed += bagRemoved;
            }
        }
        return removed;
    }

    /**
     * 把玩家的全部符卡-祸转换为等量的符卡-福(风水师立牌主动「白泽赐福」的施法者侧效果)。
     *
     * @return 实际转换的张数(0 = 一张符卡-祸都没有)
     */
    public static int convertAllToFu(Player player) {
        return convertAllToFu((LivingEntity) player);
    }

    public static int convertAllToFu(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        int moved = removeAll(holder);
        if (moved <= 0) return 0;
        FuCardItem.give(holder, holder, moved);
        refreshCurseState(holder);
        return moved;
    }

    /**
     * 发放 {@code count} 张**已绑定获得者**的符卡-祸(风水师立牌被动「福祸相倚」的发放入口)。
     *
     * <p>发放统一走 {@code VitaminPillChipItem#giveCard}(既有发牌入口:成功入包时触发维生素药丸;
     * 背包满则掉落、不丢弃不销毁)。**不触碰「厄运」计时器** —— 发牌只改张数,计时器与结算分离。
     */
    public static void give(Player receiver, Player owner, int count) {
        give((LivingEntity) receiver, (LivingEntity) owner, count);
    }

    public static void give(LivingEntity receiver, LivingEntity owner, int count) {
        if (receiver == null || owner == null || count <= 0) return;
        if (receiver.level().isClientSide()) return;
        ItemStack stack = new ItemStack(ModItems.HUO_CARD.get(), count);
        if (owner instanceof Player ownerPlayer) {
            ExclusiveCardUtil.setOwner(stack, ownerPlayer);
        } else {
            ExclusiveCardUtil.setActorOwner(stack, owner);
        }
        if (receiver instanceof Player receiverPlayer) {
            VitaminPillChipItem.giveCard(receiverPlayer, stack);
        } else {
            CardSettlement.giveOrDrop(receiver, stack);
            trackEntity(receiver);
        }
    }

    /** 发放 1 张已绑定获得者的符卡-祸(便捷重载) */
    public static void give(Player receiver, Player owner) {
        give((LivingEntity) receiver, (LivingEntity) owner, 1);
    }

    public static void give(LivingEntity receiver, LivingEntity owner) {
        give(receiver, owner, 1);
    }

    /** 立即把「厄运」层数镜像成当前张数(不做结算、不动计时器) */
    public static void refreshCurseState(Player player) {
        refreshCurseState((LivingEntity) player);
    }

    public static void refreshCurseState(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        int count = count(holder);
        if (count <= 0) {
            MisfortuneEffect.clear(holder);
            return;
        }
        MisfortuneEffect.mirror(holder, count);
        if (!(holder instanceof Player)) {
            trackEntity(holder);
        }
    }

    /**
     * 每 20 tick 驱动(由 {@code event/PlayerTickEvents#onPlayerTick} 调用):
     * ① 到期则按**当前张数**结算一次周期伤害;② 把「厄运」层数镜像成当前张数。
     *
     * <p><b>计时器与结算分离</b>的证据就是本方法里的三处写法:计时器只在
     * 「张数 0 → &gt;0 且当前未起算」时写一次({@code next = now + 2:00}),
     * 之后**只做 {@code next += 2:00} 的推进**,不因为张数变化重新起算;张数归 0 时
     * 按 §9.2 冻结口径**整段清除**(清效果 + 计时器归 0 ⇒ 下一次持有时重新起算),
     * 故「N&gt;0 区间内的张数增减不影响计时器」。
     *
     * <p><b>追赶上限</b>:玩家离线/卡顿导致到期刻已过去很久时,只补结算**一次**并把计时器
     * 重定到 {@code now + 2:00}(不按离线时长累加伤害,避免登录即被秒)。
     */
    public static void tick(Player player) {
        tick((LivingEntity) player);
    }

    public static void tick(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        int count = count(holder);
        long now = holder.level().getGameTime();
        long next = ModAttachments.getHuoCardNextDamageTick(holder);
        if (count <= 0) {
            // N=0:既无该效果、也无周期伤害;计时器一并归 0(下一次持有时重新起算;§9.2 冻结口径)
            MisfortuneEffect.clear(holder);
            if (next != 0L) {
                ModAttachments.setHuoCardNextDamageTick(holder, 0L);
            }
            return;
        }
        if (next <= 0) {
            // 首次持有:起算一次(此后只由结算推进)
            ModAttachments.setHuoCardNextDamageTick(holder, now + CURSE_PERIOD_TICKS);
        } else if (now >= next) {
            // 结算:伤害 = 结算时刻当前张数
            applyCurseDamage(holder, count);
            long advanced = next + CURSE_PERIOD_TICKS;
            if (advanced <= now) advanced = now + CURSE_PERIOD_TICKS;
            ModAttachments.setHuoCardNextDamageTick(holder, advanced);
        }
        MisfortuneEffect.mirror(holder, count);
    }

    /** 按当前持有的符卡-祸张数结算一次厄运自伤。 */
    private static void applyCurseDamage(LivingEntity holder, int amount) {
        if (amount <= 0) return;
        holder.hurt(ModDamageTypes.selfDamage(holder.level(), null), (float) amount);
        // 命中音效：周期伤害同样按 < / >= 阈值分档（在持有者位置播放）
        playHitSound(holder.level(), holder, amount);
    }

    /** 「重击」分档阈值（与活体书页的 {@code LIVING_PAGE_BIG_HIT_THRESHOLD} 同值）。 */
    private static final int BIG_HIT_THRESHOLD = 8;

    /**
     * 命中音效（2026-09-27 用户裁决：符卡-祸 与活体书页统一分档口径）。
     *
     * <p>本次伤害 &lt; {@value #BIG_HIT_THRESHOLD} ⇒ 普通命中音；&gt;= 则该值 ⇒ 重击音。
     * 在**被击中者位置**播放（附近玩家都听得到）。
     */
    private static void playHitSound(net.minecraft.world.level.Level level,
                                    net.minecraft.world.entity.Entity at, int dealt) {
        if (level == null || at == null || level.isClientSide()) return;
        com.merlinkitsune.astral_dice.audio.SoundPlayback.playAt(level,
                at.getX(), at.getY(), at.getZ(),
                (dealt >= BIG_HIT_THRESHOLD
                        ? com.merlinkitsune.astral_dice.audio.ModSounds.DAMAGE_EFFECT_CARD_BIGHIT
                        : com.merlinkitsune.astral_dice.audio.ModSounds.DAMAGE_EFFECT_CARD_HIT).get());
    }

}
