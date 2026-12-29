package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.item.card.AddonCardRegistry;
import com.merlinkitsune.astral_dice.item.card.CardItem;
import com.merlinkitsune.starengine.api.astral.card.AddonCombatCardSpec;
import com.merlinkitsune.starengine.api.astral.combat.DiceBattleView;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;

/**
 * 卡牌类型注册表(战斗牌:攻击/防御)。
 *
 * 统一维护每张战斗牌的:
 * - 类型 id(typeId,存于 {@link AppliedStone#type()});
 * - 攻击/防御归属(isDefense);
 * - 默认耐久与费用;
 * - 对应的物品(用于卡牌栏 GUI 双向映射);
 * - 掷骰逻辑(战斗结算时由修饰器调用,返回该卡的骰点加成)。
 *
 * 新增战斗牌:注册一个 {@link CardType} 即可,GUI/战斗/费用/耐久全部自动适配,无需修改分发点。
 * 注意:护法立牌(misaki)的名刀费用折扣由 {@link #cost(String, Player)} 统一处理。
 */
public final class CardRegistry {
    public static final String DODGE_COUNTER_TYPE = "defense_dodge_counter";
    public static final double DODGE_COUNTER_BONUS = 20.0D;
    public static final int DODGE_COUNTER_COST = 3;

    /** 卡牌类型定义 */
    public record CardType(String typeId, boolean isDefense, int defaultUses, int cost,
                           Item item, DiceRoller roller) {
    }

    /** 掷骰逻辑:返回该卡在骰战中的骰点加成(可能为固定值或随机) */
    @FunctionalInterface
    public interface DiceRoller {
        int roll(DiceCombatContext ctx);
    }

    private static final Map<String, CardType> BY_ID = new LinkedHashMap<>();

    private CardRegistry() {
    }

    public static void register(CardType type) {
        BY_ID.put(type.typeId(), type);
    }

    /** One fresh stack for each item registered for use in a dice card slot. */
    public static java.util.List<ItemStack> registeredItems() {
        java.util.List<Item> items = new java.util.ArrayList<>();
        for (CardType type : BY_ID.values()) {
            if (type.item() != null && !items.contains(type.item())) {
                items.add(type.item());
            }
        }
        for (AddonCombatCardSpec spec : AddonCardRegistry.combatCards()) {
            Item item = spec.item().get();
            if (item != null && !items.contains(item)) {
                items.add(item);
            }
        }
        return items.stream().map(ItemStack::new).toList();
    }

    public static CardType get(String typeId) {
        CardType builtIn = BY_ID.get(typeId);
        if (builtIn != null) return builtIn;
        AddonCombatCardSpec addon = AddonCardRegistry.findCombatByType(typeId);
        return addon == null ? null : adaptAddonCard(addon);
    }

    private static CardType adaptAddonCard(AddonCombatCardSpec spec) {
        return new CardType(
                spec.typeId(),
                spec.defense(),
                spec.defaultUses(),
                spec.cost(),
                spec.item().get(),
                ctx -> ctx == null ? 0 : spec.roller().applyAsInt(battleView(ctx)));
    }

    private static DiceBattleView battleView(DiceCombatContext ctx) {
        int starLevel = ctx.enhancement == null ? 0 : ctx.enhancement.starLevel();
        return new DiceBattleView(ctx.attacker, ctx.target, ctx.baseDice, ctx.diceStack, starLevel,
                ctx.triggeredBlessing, ctx.misakiBurst, ctx.misakiStar, ctx.misakiStacks);
    }

    public static boolean exists(String typeId) {
        return BY_ID.containsKey(typeId) || AddonCardRegistry.findCombatByType(typeId) != null;
    }

    public static boolean isDefense(String typeId) {
        CardType builtIn = BY_ID.get(typeId);
        if (builtIn != null) return builtIn.isDefense();
        AddonCombatCardSpec addon = AddonCardRegistry.findCombatByType(typeId);
        return addon != null && addon.defense();
    }

    public static int defaultUses(String typeId) {
        return com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("card", typeId, "uses", baseUses(typeId));
    }

    public static int defaultUses(String typeId, Player viewer) {
        return com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(viewer, "card", typeId, "uses", baseUses(typeId));
    }

    public static int baseUses(String typeId) {
        // 注意:ModItems 静态初始化阶段会调用本方法,而 CardRegistry.init() 在 FMLCommonSetup 才执行,
        // 因此这里不能依赖 BY_ID(否则所有卡牌默认耐久都会错误地回退为 10)。
        // 内置卡牌默认耐久在此集中维护,CardType 注册时也使用同一组数值。
        return switch (typeId) {
            case "medium", "large", "epic", "shadow_strike" -> 10;
            // 防御牌:2026-09-26 用户裁决由 10 提升至 150,配合「每次受骰战攻击时装备的所有防御牌各扣 1 点」
            case "defense_medium", "defense_large", "defense_epic" -> 150;
            case DODGE_COUNTER_TYPE -> 50;
            case "meito" -> 5;
            case "charge" -> 1;
            case "full_power" -> 5;
            // 蛟龙立牌专属战斗牌:撕咬 1 次 / 龙之咆哮 5 次
            // ⚠️ 必须在此显式列出:ModItems 静态初始化早于 CardRegistry.init(),
            //    否则两张专属牌会静默回退为默认耐久 10。
            case "bite" -> 1;
            case "dragon_roar" -> 5;
            default -> {
                CardType t = get(typeId);
                yield t != null ? t.defaultUses() : 10;
            }
        };
    }

    /**
     * 卡牌费用(考虑护法立牌 misaki 的名刀折扣:装备护法立牌时"名刀嘎呜切"费用降低为 3)。
     */
    public static int cost(String typeId, Player player) {
        return equipmentCost(typeId, player);
    }

    public static int equipmentCost(String typeId, net.minecraft.world.entity.LivingEntity holder) {
        Player player = holder instanceof Player user ? user : null;
        CardType t = get(typeId);
        if (t == null) return 1;
        int cost = com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player, "card", typeId, "cost", t.cost());
        if (holder != null && "meito".equals(typeId)
                && com.merlinkitsune.astral_dice.item.sign.SignEquipCheck.isEquipped(holder, ModItems.MISAKI_SIGN.get())) {
            return Math.min(3, cost);
        }
        return cost;
    }

    /** 掷骰:类型不存在时返回 0 */
    public static int roll(String typeId, DiceCombatContext ctx) {
        return roll(typeId, ctx, false);
    }

    /**
     * 掷骰(maxMode=玻璃骰子:战斗牌点数始终取最大值)。
     * 仅随机骰牌(中/大/特大/名刀/防御牌)在 maxMode 下直接返回上限;
     * 固定值牌(暗影突袭/蓄力/全力攻击)仍走原 roller 以保留副作用(如 hasShadowStrike/hasFullPower)。
     */
    public static int roll(String typeId, DiceCombatContext ctx, boolean maxMode) {
        CardType t = get(typeId);
        if (t == null) return 0;
        if (maxMode && isRandomRollCard(typeId)) {
            return maxRoll(typeId);
        }
        return t.roller().roll(ctx);
    }

    /** 是否为随机骰点战斗牌(玻璃骰子取最大值仅作用于此类;固定值牌保留原掷骰副作用) */
    private static boolean isRandomRollCard(String typeId) {
        return switch (typeId) {
            case "medium", "large", "epic",
                 "defense_medium", "defense_large", "defense_epic", "meito" -> true;
            default -> false;
        };
    }

    /**
     * 卡牌点数上限(该卡掷骰可能达到的最大值;供闪避失败"攻击点数最大值"结算使用)。
     * 与攻击卡掷骰一致遍历 appliedStones,因此防御卡同样返回其点数上限(当前攻击点数结算包含全部已装卡)。
     *
     * <p>⚠️ 2026-09-26 起自然掷骰命中上限的概率已很低(随机牌 = {@code 2/(3n-1)},1~10 时仅 6.9%),
     * 因此本方法只剩两个用途:① 玻璃骰子 / 上班族「取最大值」的**保底**上限;② 卡牌栏"最低/最高"区间显示。
     */
    public static int maxRoll(String typeId) {
        return switch (typeId) {
            case "medium", "defense_medium" -> 3;
            case "large", "defense_large" -> 6;
            case "epic", "defense_epic" -> 10;
            case "shadow_strike" -> 3;
            case "meito" -> 20;
            case "charge" -> 5;
            case "full_power" -> 6;
            // 蛟龙立牌专属战斗牌:定值 3(与 roller 同值;供卡牌栏 "最低/最高" 显示与闪避失败上限结算)
            case "bite", "dragon_roar" -> 3;
            default -> 0;
        };
    }

    /** 卡牌基础点数下限，固定值牌返回其固定值。 */
    public static int minRoll(String typeId) {
        return switch (typeId) {
            case "shadow_strike", "bite", "dragon_roar" -> 3;
            case "charge" -> 5;
            case "full_power" -> 6;
            case "large", "defense_large" -> 2;
            case "epic", "defense_epic" -> 3;
            case "meito" -> 4;
            case DODGE_COUNTER_TYPE -> 0;
            default -> BY_ID.containsKey(typeId) || AddonCardRegistry.findCombatByType(typeId) == null ? 1 : 0;
        };
    }

    /** 卡牌点数范围文本,格式:最低/最高 */
    public static String rangeText(String typeId) {
        return minRoll(typeId) + "/" + maxRoll(typeId);
    }
    /** 物品 → 类型 id;非战斗牌返回 null */
    public static String itemToType(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        for (CardType t : BY_ID.values()) {
            if (t.item() != null && stack.is(t.item())) {
                return t.typeId();
            }
        }
        AddonCombatCardSpec addon = AddonCardRegistry.findCombat(stack);
        return addon != null ? addon.typeId() : null;
    }

    /**
     * 物品 → 类型 id 的**不构造 ItemStack** 版本。
     *
     * <p>datagen 期 NeoForge 还没绑定物品组件，{@code new ItemStack(...)} 会抛
     * {@code NullPointerException: Components not bound yet}，所以数据生成路径（村民交易定价）
     * 必须走这个重载。数据生成也可能早于 {@link #init()}，此时直接读取战斗牌物品的类型。
     */
    public static String itemToType(net.minecraft.world.item.Item item) {
        if (item == null) {
            return null;
        }
        for (CardType t : BY_ID.values()) {
            if (t.item() != null && t.item() == item) {
                return t.typeId();
            }
        }
        AddonCombatCardSpec addon = AddonCardRegistry.findCombatByItem(item);
        if (addon != null) {
            return addon.typeId();
        }
        return item instanceof CardItem card ? card.getCardType() : null;
    }

    /** 类型 id → 物品;未知类型回退到攻击(中) */
    public static ItemStack typeToItem(String typeId) {
        CardType t = get(typeId);
        if (t != null && t.item() != null) {
            return new ItemStack(t.item());
        }
        CardType fallback = BY_ID.get("medium");
        return fallback != null && fallback.item() != null ? new ItemStack(fallback.item()) : ItemStack.EMPTY;
    }

    // === 内置战斗牌掷骰:单次随机 + 点数越高命中率越低 ===
    // 权重 w(j) = (2n-1) - j(n = 上限-下限+1,j 为 0 基偏移);抽样实现见 DiceCombatModifiers.rollDiceDescending。
    // ⚠️ 旧口径「掷 2 次取最大值」已**删除**:该口径下满值命中率 = (2n-1)/n²(1~3 时 55.6%、1~10 时 19%),
    //    且中位数被抬到区间 67%~100% 处 —— 正是「战斗牌提供的伤害非常可观」的主因。
    // ⚠️ 本方法**不**参与玻璃骰子/上班族「取最大值」:那条路走 maxRoll()(见 roll 的 maxMode 分支)。
    private static int rollCard(String typeId) {
        return DiceCombatModifiers.rollDiceDescending(minRoll(typeId), maxRoll(typeId));
    }

    // 注册全部内置战斗牌
    public static void init() {
        // 攻击牌
        register(new CardType("medium", false, 10, 1,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_MEDIUM.get(),
                ctx -> rollCard("medium")));
        register(new CardType("large", false, 10, 2,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_LARGE.get(),
                ctx -> rollCard("large")));
        register(new CardType("epic", false, 10, 3,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_EPIC.get(),
                ctx -> rollCard("epic")));
        register(new CardType("shadow_strike", false, 10, 2,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_SHADOW_STRIKE.get(),
                ctx -> {
                    ctx.hasShadowStrike = true;
                    return 3;
                }));
        register(new CardType("meito", false, 5, 4,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_MEITO.get(),
                ctx -> rollCard("meito")));
        register(new CardType("charge", false, 1, 5,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_CHARGE.get(),
                ctx -> 5));
        register(new CardType("full_power", false, 5, 3,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_FULL_POWER.get(),
                ctx -> {
                    // 全力攻击:先提供固定 +6 攻击力,再令本次攻击的最终攻击力 +50%
                    ctx.hasFullPower = true;
                    return 6;
                }));

        // 蛟龙立牌(mamushi)专属战斗牌:定值 +3(撕咬对齐暗影突袭的定值 3)。
        // 两张牌**不参与任何随机池**(专属牌,见 RandomCardHandler.registerExclusiveCard);
        // 无配方,只能由真龙形态的蛟龙立牌佩戴者经主动技发放 / 牌转换获得。
        register(new CardType("bite", false, 1, 2,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_BITE.get(),
                ctx -> 3));
        register(new CardType("dragon_roar", false, 5, 3,
                com.merlinkitsune.astral_dice.item.ModItems.ATTACK_CARD_DRAGON_ROAR.get(),
                ctx -> 3));

        // 防御牌
        register(new CardType("defense_medium", true, 150, 1,
                com.merlinkitsune.astral_dice.item.ModItems.DEFENSE_CARD_MEDIUM.get(),
                ctx -> rollCard("defense_medium")));
        register(new CardType("defense_large", true, 150, 2,
                com.merlinkitsune.astral_dice.item.ModItems.DEFENSE_CARD_LARGE.get(),
                ctx -> rollCard("defense_large")));
        register(new CardType("defense_epic", true, 150, 3,
                com.merlinkitsune.astral_dice.item.ModItems.DEFENSE_CARD_EPIC.get(),
                ctx -> rollCard("defense_epic")));
        register(new CardType(DODGE_COUNTER_TYPE, true, defaultUses(DODGE_COUNTER_TYPE), DODGE_COUNTER_COST,
                ModItems.DEFENSE_CARD_DODGE_COUNTER.get(), ctx -> 0));
    }
}
