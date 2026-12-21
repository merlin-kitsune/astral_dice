package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * 蛟龙立牌专属战斗牌(「撕咬」{@code attack_card_bite} / 「龙之咆哮」{@code attack_card_dragon_roar})
 * 的**纯工具**集合(2026-09-27,规格 §3.2)。
 *
 * <h2>为什么单独成类</h2>
 * <ul>
 *   <li>这两张牌是**战斗牌**(不是效果牌):{@link CardItem} 根类没有 {@code applyEffect} 一类的挂点,
 *       而它们的全部机制(觉醒计层 / 骰子卡牌栏转换 / 专属绑定 / 持有判据)都是**跨牌通用**的读写动作,
 *       放在立牌类里会与"立牌自身的技能状态机"混在一起;</li>
 *   <li>{@code item/sign/MamushiSignItem} 只调用这里的方法,本类**不反向依赖**立牌类
 *       (单向依赖,两线易保持一致);</li>
 *   <li>**不新建物品类**:两张牌都是普通 {@link CardItem},注册与费用/耐久由
 *       {@code ModItems} + {@link CardRegistry} 的既有表项承担(规格 §1 卡牌表)。</li>
 * </ul>
 *
 * <h2>1.20.1 平台适配</h2>
 * <ul>
 *   <li>物品数据走 {@link ModDataComponents}({@code ItemDataKey} = ItemStack NBT):读
 *       {@code getOrDefault(dice, …)}、写 {@code set(dice, …)};</li>
 *   <li>佩戴骰子经 {@link TemporaryCardUtil#findEquippedDice} 取(与临时牌、绿洲女王立牌同源);</li>
 *   <li>费用一律走 {@link CardRegistry#cost(String, Player)}(读取方传入玩家,便于按立牌联动改价),
 *       **不硬编码** 2/3;</li>
 *   <li>发牌统一走 {@link VitaminPillChipItem#giveCard(Player, Player, ItemStack)} 漏斗 ——
 *       该三参重载由 2026-09-27 批次新增(规格 §3.1),蛟龙自身发牌**必须**走它才会触发觉醒计数;
 *       两参重载等价于 {@code giver = null}(不计觉醒),本类不使用。</li>
 * </ul>
 */
public final class DragonCardUtil {

    /** 撕咬的 {@link CardRegistry} 类型 id(规格 §1:冻结值) */
    public static final String TYPE_BITE = "bite";
    /** 龙之咆哮的 {@link CardRegistry} 类型 id(规格 §1:冻结值) */
    public static final String TYPE_DRAGON_ROAR = "dragon_roar";

    private DragonCardUtil() {
    }

    //  持有判据(读时现算,不落任何状态)

    /**
     * 玩家**主物品栏**(0..35)里是否存在本模组的任意卡牌(规格 §3.2 的 D1 判据的组成部分)。
     *
     * <p>口径与 {@code HuoCardItem#countFu} 同形:只遍历 {@code getInventory().items}。
     * ⚠️ 1.20.1 的 {@code Inventory#getContainerSize()} 含护甲与副手槽 ⇒ **不得**用它遍历。
     */
    public static boolean hasAnyCardInInventory(Player player) {
        return hasAnyCardInInventory((LivingEntity) player);
    }

    public static boolean hasAnyCardInInventory(LivingEntity holder) {
        if (holder == null) return false;
        if (holder instanceof Player player) {
            for (ItemStack s : player.getInventory().items) {
                if (ModItems.isCardItem(s)) return true;
            }
            return false;
        }
        var handler = PlayerLikeTargets.find(holder);
        if (handler == null) return false;
        for (ItemStack s : handler.inventory(holder)) {
            if (s != null && !s.isEmpty() && ModItems.isCardItem(s)) return true;
        }
        return false;
    }

    /** 玩家**双手**(主手 + 副手)里是否存在本模组的任意卡牌 */
    public static boolean hasAnyCardInHands(Player player) {
        return hasAnyCardInHands((LivingEntity) player);
    }

    public static boolean hasAnyCardInHands(LivingEntity holder) {
        if (holder == null) return false;
        return ModItems.isCardItem(holder.getMainHandItem())
                || ModItems.isCardItem(holder.getOffhandItem());
    }

    /** 玩家**骰子卡牌栏**已装配的卡牌张数(全部类型;专属牌同样计入)。{@code null} 项不计。 */
    public static int countEquippedCards(Player player) {
        return countEquippedCards((LivingEntity) player);
    }

    public static int countEquippedCards(LivingEntity holder) {
        return equippedStones(holder).size();
    }

    /**
     * 玩家骰子卡牌栏里**指定类型**的装配张数({@code typeId} 走 {@link CardRegistry} 的冻结类型 id,
     * 如 {@link #TYPE_BITE} / {@link #TYPE_DRAGON_ROAR})。
     *
     * <p>「已装备」的唯一真值 = 骰子物品的 {@code weapon_enhancement.appliedStones}
     * (背包里没装配的牌不算),与 {@code NardisSignItem#countStones} 的口径一致。
     */
    public static int countEquippedType(Player player, String typeId) {
        return countEquippedType((LivingEntity) player, typeId);
    }

    public static int countEquippedType(LivingEntity holder, String typeId) {
        if (typeId == null) return 0;
        int count = 0;
        for (AppliedStone stone : equippedStones(holder)) {
            if (stone != null && !stone.deferred() && typeId.equals(stone.type())) count++;
        }
        return count;
    }

    /** 玩家当前佩戴骰子的 {@code appliedStones}(无骰子 ⇒ 空表;过滤 null 项) */
    public static List<AppliedStone> equippedStones(Player player) {
        return equippedStones((LivingEntity) player);
    }

    public static List<AppliedStone> equippedStones(LivingEntity holder) {
        if (holder == null) return List.of();
        ItemStack dice = holder instanceof Player player
                ? TemporaryCardUtil.findEquippedDice(player)
                : CurioSlotUtil.findFirstCurioMatching(holder, DiceCurioItem::isDiceItem);
        if (dice.isEmpty()) return List.of();
        WeaponEnhancement enh = ModDataComponents.WEAPON_ENHANCEMENT.getOrDefault(dice, WeaponEnhancement.EMPTY);
        List<AppliedStone> stones = enh.appliedStones();
        if (stones == null || stones.isEmpty()) return List.of();
        List<AppliedStone> out = new ArrayList<>(stones.size());
        for (AppliedStone stone : stones) {
            if (stone != null) out.add(stone);
        }
        return out;
    }

    //  发放(带发牌者 ⇒ 蛟龙觉醒计数随之生效)

    /**
     * 发放 {@code count} 张**已绑定获得者**的专属牌({@code roar = true} ⇒ 龙之咆哮,否则撕咬)。
     *
     * <p>照 {@code FuCardItem#give} / {@code HuoCardItem#give} 的既有形状:
     * <ol>
     *   <li>{@link ExclusiveCardUtil#setOwner} 把 {@code owner_uuid} 绑到**获得者**身上(规格 §2.7
     *       「与符卡-福/祸同口径」);</li>
     *   <li>走 {@link VitaminPillChipItem#giveCard(Player, Player, ItemStack)} 发牌漏斗,
     *       {@code giver} 透传 ⇒ 蛟龙立牌被动「湖沼之王」的觉醒计数(规格 §2.1)随之生效;
     *       背包满则掉落,不丢失不销毁。</li>
     * </ol>
     *
     * @param giver    发牌者(= 主动技能施放者);为 {@code null} 时不触发觉醒计数
     * @param receiver 获得者(绑定的 owner 也是此人)
     * @param roar     true = 龙之咆哮;false = 撕咬
     * @param count    张数(≤ 0 时直接返回)
     */
    public static void giveExclusiveCard(Player giver, Player receiver, boolean roar, int count) {
        giveExclusiveCard((LivingEntity) giver, (LivingEntity) receiver, roar, count);
    }

    public static void giveExclusiveCard(LivingEntity giver, LivingEntity receiver, boolean roar, int count) {
        if (receiver == null || count <= 0) return;
        if (receiver.level().isClientSide()) return;
        ItemStack stack = new ItemStack(roar ? ModItems.ATTACK_CARD_DRAGON_ROAR.get()
                : ModItems.ATTACK_CARD_BITE.get(), count);
        if (receiver instanceof Player receiverPlayer) {
            ExclusiveCardUtil.setOwner(stack, receiverPlayer);
            CardSettlement.give(giver, receiverPlayer, stack, false);
        } else {
            ExclusiveCardUtil.setActorOwner(stack, receiver);
            if (!PlayerLikeTargets.giveCardFrom(giver, receiver, stack) && !stack.isEmpty()) {
                Containers.dropItemStack(receiver.level(), receiver.getX(), receiver.getY(), receiver.getZ(), stack);
            }
        }
    }

    //  转换:撕咬 → 龙之咆哮(真龙形态)

    /**
     * **背包侧**转换:把主物品栏(0..35)与副手里的每一张 {@code attack_card_bite} 替换为**等张数**的
     * {@code attack_card_dragon_roar},并**保留 {@code owner_uuid} 绑定**(规格 §2.3 第 1 条)。
     *
     * <p>归属口径(2026-09-27 R1 修正,**两线统一**):原本**有主** ⇒ 原样保留该绑定(绝不改归属);
     * 原本**无主**(只在创造栏/命令等旁路出现,正常发放路径必先 {@code setOwner})⇒ **绑定到转换者** ——
     * 与 1.21.1 线 {@code DragonCardUtil#toRoarStack} 逐字同法,否则同一张牌在两线会得到"有主 / 无主"
     * 两种结果(无主者可被任意玩家装备)。
     *
     * <p>手法照 {@code HuoCardItem#removeAll} 的形状(逐格遍历 + 直接 {@code setItem} 覆写),
     * 不产生中间容器、不落地任何掉落物。
     *
     * @return 实际转换的张数
     */
    public static int convertInventoryBites(Player player) {
        return convertInventoryBites((LivingEntity) player);
    }

    public static int convertInventoryBites(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        if (holder instanceof Player player) {
            int moved = 0;
            List<ItemStack> items = player.getInventory().items;
            for (int i = 0; i < items.size(); i++) {
                ItemStack s = items.get(i);
                if (s.isEmpty() || !s.is(ModItems.ATTACK_CARD_BITE.get())) continue;
                moved += convertStackInPlace(player, items, i, s);
            }
            List<ItemStack> offhand = player.getInventory().offhand;
            for (int i = 0; i < offhand.size(); i++) {
                ItemStack s = offhand.get(i);
                if (s.isEmpty() || !s.is(ModItems.ATTACK_CARD_BITE.get())) continue;
                moved += convertStackInPlace(player, offhand, i, s);
            }
            return moved;
        }
        int moved = 0;
        ItemStack main = holder.getMainHandItem();
        if (!main.isEmpty() && main.is(ModItems.ATTACK_CARD_BITE.get())) {
            moved += main.getCount();
            holder.setItemInHand(InteractionHand.MAIN_HAND, toRoarStack(main, holder));
        }
        ItemStack off = holder.getOffhandItem();
        if (!off.isEmpty() && off.is(ModItems.ATTACK_CARD_BITE.get())) {
            moved += off.getCount();
            holder.setItemInHand(InteractionHand.OFF_HAND, toRoarStack(off, holder));
        }
        var handler = PlayerLikeTargets.find(holder);
        if (handler == null) return moved;
        List<ItemStack> convertedStacks = new ArrayList<>();
        int bagMoved = 0;
        Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        seen.add(main);
        seen.add(off);
        seen.add(holder.getMainHandItem());
        seen.add(holder.getOffhandItem());
        for (ItemStack s : handler.inventory(holder)) {
            if (s == null || s.isEmpty() || !seen.add(s) || !s.is(ModItems.ATTACK_CARD_BITE.get())) continue;
            int n = s.getCount();
            convertedStacks.add(toRoarStack(s, holder));
            s.shrink(n);
            bagMoved += n;
        }
        if (bagMoved > 0) {
            ActorAuthority.changed(handler, holder);
            for (ItemStack roar : convertedStacks) {
                if (!handler.giveCard(null, holder, roar) && !roar.isEmpty()) {
                    Containers.dropItemStack(holder.level(), holder.getX(), holder.getY(), holder.getZ(), roar);
                }
            }
            ActorAuthority.changed(handler, holder);
            moved += bagMoved;
        }
        return moved;
    }

    private static ItemStack toRoarStack(ItemStack bite, LivingEntity converter) {
        ItemStack converted = new ItemStack(ModItems.ATTACK_CARD_DRAGON_ROAR.get(), bite.getCount());
        Optional<UUID> owner = ModDataComponents.OWNER_UUID.getOrDefault(bite, Optional.empty());
        if (owner.isPresent()) {
            ModDataComponents.OWNER_UUID.set(converted, owner);
            String name = ModDataComponents.OWNER_NAME.get(bite);
            if (name != null && !name.isEmpty()) {
                ModDataComponents.OWNER_NAME.set(converted, name);
            }
        } else if (converter instanceof Player player) {
            ExclusiveCardUtil.setOwner(converted, player);
        } else if (converter != null) {
            ExclusiveCardUtil.setActorOwner(converted, converter);
        }
        return converted;
    }

    // 单格就地替换:等张数的龙之咆哮 + 保留原 owner_uuid 绑定(原本无主 ⇒ **绑定到转换者**,
    // 与 1.21.1 的 `DragonCardUtil#toRoarStack` 的无主分支逐字同法;有主时原样保留、绝不改归属)
    private static int convertStackInPlace(Player converter, List<ItemStack> container, int index, ItemStack bite) {
        int count = bite.getCount();
        container.set(index, toRoarStack(bite, converter));
        return count;
    }

    /**
     * **骰子侧**转换:遍历骰子 {@code weapon_enhancement.appliedStones},对每个 {@code type == "bite"}
     * 的装配项按装配顺序**逐个**转换 —— 费用由 {@link CardRegistry#equipmentCost(String, LivingEntity)} 重算
     * (撕咬 2 → 龙之咆哮 3),`runningCost + roarCost > maxCost` 的**那一项丢弃**
     * (从 {@code appliedStones} 移除),其余写回为 {@code dragon_roar}(规格 §2.3 第 2 条)。
     *
     * <p>只有新转换的牌使用龙之咆哮的当前默认耐久。已经装入的龙之咆哮保留剩余次数。
     *
     * @return 实际转换(写回为龙之咆哮)的装配项数
     */
    public static int convertEquippedBites(Player player) {
        return convertEquippedBites((LivingEntity) player);
    }

    public static int convertEquippedBites(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        if (holder instanceof Player player) {
            ItemStack dice = TemporaryCardUtil.findEquippedDice(player);
            return dice.isEmpty() ? 0 : convertDiceStones(player, dice);
        }
        int[] converted = {0};
        CurioSlotUtil.mutateFirstCurioMatching(holder, DiceCurioItem::isDiceItem,
                dice -> converted[0] = convertDiceStones(holder, dice));
        return converted[0];
    }

    private static int convertDiceStones(LivingEntity holder, ItemStack dice) {
        WeaponEnhancement enh = ModDataComponents.WEAPON_ENHANCEMENT.getOrDefault(dice, WeaponEnhancement.EMPTY);
        List<AppliedStone> stones = enh.appliedStones();
        if (stones == null || stones.isEmpty()) return 0;
        int biteCount = 0;
        for (AppliedStone stone : stones) {
            if (stone != null && TYPE_BITE.equals(stone.type())) biteCount++;
        }
        if (biteCount <= 0) return 0;

        // 费用口径与 CardInventoryMenu#saveToDice / TemporaryCardUtil#purgeEquipped 同源:CardRegistry.equipmentCost
        int roarCost = CardRegistry.equipmentCost(TYPE_DRAGON_ROAR, holder);
        int roarUses = CardRegistry.defaultUses(TYPE_DRAGON_ROAR);
        int biteCost = CardRegistry.equipmentCost(TYPE_BITE, holder);
        boolean roarIsDefense = CardRegistry.isDefense(TYPE_DRAGON_ROAR);
        boolean biteIsDefense = CardRegistry.isDefense(TYPE_BITE);
        // 基准 = 当前值 − 全部撕咬的旧费用(逐个转换前先整体扣除,故"被丢弃"的项不会重复计入)
        int runningCost = Math.max(0, enh.usedCost() - (biteIsDefense ? 0 : biteCount * biteCost));
        int runningDefenseCost = Math.max(0,
                enh.usedDefenseCost() - (biteIsDefense ? biteCount * biteCost : 0));
        List<AppliedStone> kept = new ArrayList<>(stones.size());
        int converted = 0;
        int dropped = 0;
        for (AppliedStone stone : stones) {
            if (stone == null) continue;
            if (!TYPE_BITE.equals(stone.type())) {
                kept.add(stone);
                continue;
            }
            // 费用溢出(逐项累加后超过 maxCost)⇒ 该项丢弃;其旧费用已在基准里扣除,故不再回加
            if (!roarIsDefense && runningCost + roarCost > enh.maxCost()) {
                dropped++;
                continue;
            }
            if (roarIsDefense && runningDefenseCost + roarCost > enh.maxDefenseCost()) {
                dropped++;
                continue;
            }
            if (roarIsDefense) {
                runningDefenseCost += roarCost;
            } else {
                runningCost += roarCost;
            }
            kept.add(new AppliedStone(TYPE_DRAGON_ROAR, roarUses, stone.temporary(),
                    stone.owner(), stone.blessingState(), stone.mountId(), true));
            converted++;
        }
        if (converted <= 0 && dropped <= 0) return 0;
        ModDataComponents.WEAPON_ENHANCEMENT.set(dice, new WeaponEnhancement(
                runningCost,
                enh.maxCost(),
                runningDefenseCost,
                enh.maxDefenseCost(),
                enh.starLevel(),
                kept));
        return converted;
    }
}
