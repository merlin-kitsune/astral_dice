package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.starengine.combat.PartyRelations;

/**
 * 随机卡牌处理类:随机卡牌的类型筛选、专属牌强制排除与向其他玩家发放的统一逻辑。
 *
 * 设计:
 * - 卡牌类别:{@link CardCategory#ALL}(全部)/ {@link CardCategory#BATTLE}(9 张战斗牌:攻击-中/大/特大 + 暗影突袭 +
 *   防御-中/大/特大 + 名刀 + 蓄力)/ {@link CardCategory#EFFECT}(仅效果牌:功能+伤害)/
 *   {@link CardCategory#HEALING}(仅治疗类效果牌)。
 * - 专属牌强制排除:通过 {@link #registerExclusiveCard} 注册的卡牌不会出现在任何随机池中
 *   (当前:活体书页、命运的指引、符卡-福/祸、撕咬、龙之咆哮、强化拒止)。
 * - 发放逻辑:统一走 {@link #giveCards},作用域(范围/团队/发放人数/是否含自己)由
 *   {@link GiveoutScope} 描述;后续角色/卡牌能力(如蛟龙立牌赠卡)复用本类。
 */
public final class RandomCardHandler {

    // 卡牌类别
    public enum CardCategory {
        /** 全部卡牌(战斗牌 + 效果牌) */
        ALL,
        /** 仅战斗牌:9 张(攻击-中/大/特大 + 暗影突袭 + 防御-中/大/特大 + 名刀 + 蓄力) */
        BATTLE,
        /** 仅效果牌(功能效果牌 + 伤害效果牌) */
        EFFECT,
        /** 仅治疗类效果牌(汉堡/巧克力蛋糕/豪华大餐) */
        HEALING
    }

    // 发放作用域
    public static final class GiveoutScope {
        /** 发放范围(格);-1 = 不限距离(全服在线玩家) */
        public double range;
        /** 是否包含发放者自己 */
        public boolean includeSelf;
        /** 是否把范围外的内置队友也计入发牌对象 */
        public boolean applyTeam;
        /** 最多发放人数;-1 = 不限 */
        public int maxTargets;

        public GiveoutScope(double range, boolean includeSelf, boolean applyTeam, int maxTargets) {
            this.range = range;
            this.includeSelf = includeSelf;
            this.applyTeam = applyTeam;
            this.maxTargets = maxTargets;
        }

        /** 全服在线玩家(不含自己) */
        public static GiveoutScope allPlayers() {
            return new GiveoutScope(-1, false, false, -1);
        }

        /** 指定范围内的玩家(不含自己) */
        public static GiveoutScope around(double range) {
            return new GiveoutScope(range, false, false, -1);
        }

        /** 指定范围内的玩家与团队队友(不含自己,不限人数) */
        public static GiveoutScope aroundWithTeam(double range) {
            return new GiveoutScope(range, false, true, -1);
        }

        /** 指定范围内的玩家与团队队友(不含自己,**最多最近 N 人**;N<0 表示不限) */
        public static GiveoutScope aroundWithTeam(double range, int maxTargets) {
            return new GiveoutScope(range, false, true, maxTargets);
        }

        /**
         * 同维度全体玩家与团队队友(不含自己,**最多最近 N 人**;N<0 表示不限)。
         * 真龙形态的「连锁反应」用此作用域:范围不再限制 ⇒ {@code range = -1}(全维度在线玩家),
         * 团队判定仍生效(有队伍时队友优先并入),人数上限与次序照 {@link #collectTargets}(距离升序)。
         */
        public static GiveoutScope wholeDimensionWithTeam(int maxTargets) {
            return new GiveoutScope(-1, false, true, maxTargets);
        }
    }

    // 专属牌注册表:随机发放强制排除(活体书页/命运的指引/符卡-福祸/撕咬/龙之咆哮)
    // 存储 DeferredItem 引用,isExclusive 时延迟解析——避免静态初始化阶段调用 .get()
    private static final Set<net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item>> EXCLUSIVE_CARDS =
            new HashSet<>();

    private RandomCardHandler() {
    }

    // 注册专属牌(不参与任何随机卡牌池)
    public static void registerExclusiveCard(net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item> item) {
        EXCLUSIVE_CARDS.add(item);
    }

    // 是否专属牌(随机发放强制排除;运行时延迟解析)
    public static boolean isExclusive(ItemStack stack) {
        for (var ref : EXCLUSIVE_CARDS) {
            if (stack.is(ref.get())) {
                return true;
            }
        }
        return false;
    }

    static {
        // 当前专属效果牌(注册引用,运行时解析,避免静态初始化 .get())
        registerExclusiveCard(ModItems.LIVING_PAGE);   // 活体书页(调查员立牌专属-伤害)
        registerExclusiveCard(ModItems.FATE_GUIDANCE_CARD); // 命运的指引(专属-功能)
        // 风水师立牌专属两张符卡:只由立牌被动/主动与「心意相连」发放,不进任何随机池
        registerExclusiveCard(ModItems.FU_CARD);       // 符卡-福
        registerExclusiveCard(ModItems.HUO_CARD);      // 符卡-祸
        // 蛟龙立牌专属战斗牌:只能由真龙形态的蛟龙立牌佩戴者发放/转换获得
        registerExclusiveCard(ModItems.ATTACK_CARD_BITE);        // 撕咬
        registerExclusiveCard(ModItems.ATTACK_CARD_DRAGON_ROAR); // 龙之咆哮
        // 怪力乱神立牌专属效果牌:只能由该立牌发放,不进任何随机池
        registerExclusiveCard(ModItems.EFFECT_CARD_REPULSION); // 强化拒止
    }

    // === 卡牌池 ===

    // 全部攻击牌(全力攻击不在随机池:仅能通过消耗"蓄力"获得,见 DiceCombatEvents.onDiceBlessingExpired)
    private static List<Item> attackCards() {
        return List.of(
                ModItems.ATTACK_CARD_MEDIUM.get(),
                ModItems.ATTACK_CARD_LARGE.get(),
                ModItems.ATTACK_CARD_EPIC.get(),
                ModItems.ATTACK_CARD_SHADOW_STRIKE.get(),
                ModItems.ATTACK_CARD_MEITO.get(),
                ModItems.ATTACK_CARD_CHARGE.get());
    }

    // 全部防御牌
    private static List<Item> defenseCards() {
        return List.of(
                ModItems.DEFENSE_CARD_MEDIUM.get(),
                ModItems.DEFENSE_CARD_LARGE.get(),
                ModItems.DEFENSE_CARD_DODGE_COUNTER.get(),
                ModItems.DEFENSE_CARD_EPIC.get());
    }

    // 公共战斗牌包括暗影突袭。全力攻击由蓄力返还，仍由随机池统一排除。
    private static List<Item> battleCards() {
        return List.of(
                ModItems.ATTACK_CARD_MEDIUM.get(),
                ModItems.ATTACK_CARD_LARGE.get(),
                ModItems.ATTACK_CARD_EPIC.get(),
                ModItems.ATTACK_CARD_SHADOW_STRIKE.get(),
                ModItems.DEFENSE_CARD_MEDIUM.get(),
                ModItems.DEFENSE_CARD_LARGE.get(),
                ModItems.DEFENSE_CARD_DODGE_COUNTER.get(),
                ModItems.DEFENSE_CARD_EPIC.get(),
                ModItems.ATTACK_CARD_MEITO.get(),
                ModItems.ATTACK_CARD_CHARGE.get());
    }

    // 治疗类效果牌，供随机治疗牌发放使用。
    private static List<Item> healingCards() {
        return List.of(
                ModItems.HAMBURGER.get(),
                ModItems.EFFECT_CARD_DONUT.get(),
                ModItems.CHOCOLATE_CAKE.get(),
                ModItems.LUXURY_FEAST.get());
    }

    // 全部效果牌(功能 + 伤害 + 治疗)
    private static List<Item> effectCards() {
        return List.of(
                ModItems.EFFECT_CARD_KING_POWER.get(),
                ModItems.EFFECT_CARD_BERSERK.get(),
                ModItems.EFFECT_CARD_UNWAVERING.get(),
                ModItems.EFFECT_CARD_FIGHT_POISON_WITH_POISON.get(),
                ModItems.MONSTER_LASER_CARD.get(),
                ModItems.MONSTER_BRICK_CARD.get(),
                ModItems.ORBITAL_STRIKE_CARD.get(),
                ModItems.DIRECTIONAL_BLAST_CARD.get(),
                ModItems.CHOCOLATE_CAKE.get(),
                ModItems.EFFECT_CARD_DONUT.get(),
                ModItems.EFFECT_CARD_RALLY.get(),
                ModItems.EFFECT_CARD_ASSAULT_CHALLENGE.get(),
                ModItems.HAMBURGER.get(),
                ModItems.LUXURY_FEAST.get(),
                ModItems.YOU_HAVE_I_HAVE.get(),
                ModItems.EXPRESS_DELIVERY.get(),
                ModItems.EFFECT_CARD_BARRICADE.get());
    }

    /**
     * 按类别获取随机卡牌池(已强制排除全部专属牌)。
     * 池由统一的攻击/防御/效果列表组合而成,避免内联重复列表漂移。
     */
    public static List<ItemStack> getCardPool(CardCategory category) {
        List<Item> items = switch (category) {
            case ALL -> {
                List<Item> all = new ArrayList<>();
                all.addAll(attackCards());
                all.addAll(defenseCards());
                all.addAll(effectCards());
                yield all;
            }
            case BATTLE -> new ArrayList<>(battleCards());
            case EFFECT -> new ArrayList<>(effectCards());
            case HEALING -> new ArrayList<>(healingCards());
        };
        items.removeIf(item -> {
            for (var ref : EXCLUSIVE_CARDS) {
                if (item == ref.get()) return true;
            }
            return false;
        });

        // 全力攻击是「蓄力」的衍生牌,绝不进任何随机池。
        items.removeIf(item -> item == ModItems.ATTACK_CARD_FULL_POWER.get());
        items.removeIf(item -> !com.merlinkitsune.astral_dice.shop.CardTradeFilter.isSellable(item));
        return items.stream().map(ItemStack::new).toList();
    }

    // 随机抽取一张(池为空返回空栈)
    public static ItemStack randomCard(CardCategory category) {
        List<ItemStack> pool = getCardPool(category);
        if (pool.isEmpty()) return ItemStack.EMPTY;
        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }

    // === 发放逻辑 ===

    // 给指定玩家随机一张卡(背包满则掉落)。两参版等价于 giver = null(发牌者未知 ⇒ 不计蛟龙立牌觉醒)。
    public static void giveCardTo(Player receiver, CardCategory category) {
        giveCardTo((net.minecraft.world.entity.LivingEntity) null, (net.minecraft.world.entity.LivingEntity) receiver, category);
    }

    public static void giveCardTo(net.minecraft.world.entity.LivingEntity receiver, CardCategory category) {
        giveCardTo(null, receiver, category);
    }

    // 给指定玩家随机一张卡(**带发牌者**:蛟龙立牌被动「湖沼之王」按 giver 计觉醒;背包满则掉落)
    public static void giveCardTo(Player giver, Player receiver, CardCategory category) {
        giveCardTo((net.minecraft.world.entity.LivingEntity) giver, (net.minecraft.world.entity.LivingEntity) receiver, category);
    }

    public static void giveCardTo(net.minecraft.world.entity.LivingEntity giver,
                                  net.minecraft.world.entity.LivingEntity receiver, CardCategory category) {
        if (receiver == null || receiver.level().isClientSide()) return;
        ItemStack card = randomCard(category);
        if (card.isEmpty()) return;
        if (receiver instanceof Player player && (giver == null || giver instanceof Player)) {
            VitaminPillChipItem.giveCard((Player) giver, player, card);
            return;
        }
        if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.giveCardFrom(giver, receiver, card)
                && !card.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(
                    receiver.level(), receiver.getX(), receiver.getY(), receiver.getZ(), card);
        }
    }

    // 给指定玩家一张固定公共牌(不走随机池;背包满则掉落)
    public static void giveFixedCardTo(Player receiver, Item card) {
        giveFixedCardTo(null, receiver, card);
    }

    // 带发牌者的固定公共牌入口(giver 透传给治愈联动/蛟龙觉醒计数)
    public static void giveFixedCardTo(Player giver, Player receiver, Item card) {
        VitaminPillChipItem.giveCard(giver, receiver, new ItemStack(card));
    }

    /**
     * 收集发放目标:范围玩家 + (可选)团队队友;排除自己(按作用域)。
     *
     * <p><b>人数上限语义</b>:{@code maxTargets >= 0} 时按**距离升序取最近 N 人**
     * (旧实现是 {@code Collections.shuffle} 随机抽样,全仓零调用;蛟龙立牌「连锁反应」需要
     * 「最近的 N 人」这一确定性次序)。距离用 {@code distanceToSqr}(同维度/同 level,不会返回 NaN),
     * 平局按 UUID 稳定排序,团队队友一并参与同一排序。
     */
    public static List<Player> collectTargets(Player giver, GiveoutScope scope) {
        if (giver.level().isClientSide()) return List.of();
        List<Player> targets = new ArrayList<>();
        if (scope.range < 0) {
            if (giver.level() instanceof ServerLevel serverLevel) {
                targets.addAll(serverLevel.players());
            }
        } else {
            targets.addAll(RadiusTargets.find(giver.level(), Player.class, giver.position(), scope.range, e -> true));
        }
        if (scope.applyTeam) {
            targets.addAll(PartyRelations.collectTeamPlayers(giver));
        }
        if (!scope.includeSelf) {
            targets.remove(giver);
        }
        List<Player> distinct = targets.stream().distinct().filter(Player::isAlive).toList();
        if (scope.maxTargets >= 0 && distinct.size() > scope.maxTargets) {
            List<Player> copy = new ArrayList<>(distinct);
            copy.sort(java.util.Comparator
                    .comparingDouble((Player p) -> p.distanceToSqr(giver))
                    .thenComparing((Player p) -> p.getUUID().toString()));
            return copy.subList(0, scope.maxTargets);
        }
        return distinct;
    }

    // 按作用域向玩家发放随机卡(返回实际发放数量;**giver 透传**到发牌漏斗)
    public static int giveCards(Player giver, CardCategory category, GiveoutScope scope) {
        List<Player> targets = collectTargets(giver, scope);
        for (Player target : targets) {
            giveCardTo(giver, target, category);
        }
        return targets.size();
    }
}
