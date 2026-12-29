package com.merlinkitsune.astral_dice.item.dice;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

/**
 * 骰子阶层定义：统一描述某款骰子的 Curios 动态筹码栏规则与卡牌栏格数。
 *
 * <p>本类位于主项目 {@code common} 源码根，三条加载器线共用同一份实现；
 * 不依赖任何加载器 API。
 *
 * <p>卡牌栏格数由骰子品质（品阶）决定，与星级无关；
 * 筹码栏数量是“当前星级下的绝对格数”，由 {@link #targetChipSlots(int)} 返回。
 *
 * <p>item 使用 {@link Supplier} 延迟解析，禁止在 ModItems 静态初始化阶段调用
 * {@code DeferredHolder.get()}（注册表未加载会抛 IllegalStateException）。
 *
 * @param id        骰子类型 id（如 dice/golden_dice/diamond_dice/netherite_dice）
 * @param item      对应骰子物品供应器（用于匹配；运行时才解析）
 * @param chipSlots 筹码栏绝对数量：输入星级返回筹码栏格数
 * @param cardSlots 卡牌栏总格数（按品阶固定，攻防各半；与星级无关）
 * @param tierLevel 可选显式品阶等级（0..4；-1 表示未指定，回退到物品标签）
 */
public record DiceTier(String id, Supplier<Item> item,
                       IntUnaryOperator chipSlots,
                       int cardSlots,
                       int tierLevel) {

    public DiceTier {
        // 在注册时规范化一次。单项查询和列表快照共享同一个算子，保持视图相等。
        IntUnaryOperator raw = java.util.Objects.requireNonNull(chipSlots, "chipSlots");
        chipSlots = star -> Math.max(0, raw.applyAsInt(Math.max(0, star)));
        if (tierLevel < -1) {
            throw new IllegalArgumentException("tierLevel must be >= -1: " + tierLevel);
        }
    }

    /** 兼容既有 4 参构造：未显式指定品阶时默认 {@code -1}（由标签判定）。 */
    public DiceTier(String id, Supplier<Item> item,
                    IntUnaryOperator chipSlots,
                    int cardSlots) {
        this(id, item, chipSlots, cardSlots, -1);
    }

    /** 筹码栏目标数量（必须佩戴骰子才有；未佩戴时由调用方回退 0）。 */
    public int targetChipSlots(int starLevel) {
        return com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("dice", id, "chipSlots" + starLevel, chipSlots.applyAsInt(starLevel));
    }

    public boolean matches(ItemStack stack) {
        Item it = item.get();
        return it != null && stack.is(it);
    }
}
