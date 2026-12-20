package com.merlinkitsune.astral_dice.item.dice;

import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.ItemStack;

/**
 * 骰子卡牌栏的**跨版本访问垫片**：把「数据组件 API」与「掉落签名」两处版本差异收敛在这里，
 * 好让 {@code common} 侧的 {@code item/card/DiceCardLoadout} 保持一份。
 *
 * <p>本文件三线各一份，方法语义必须完全一致；改语义请三份一起改。
 */
public final class DiceLoadoutAccess {

    // 旧客户端会合并与物品原型相等的组件。仅在这个值碰撞时随物品保存一份剩余次数。
    private static final String BASE_USES_BACKUP = "astral_dice:base_card_uses";

    private DiceLoadoutAccess() {
    }

    /** 读取骰子的卡牌栏组件；缺失返回 {@link WeaponEnhancement#EMPTY}。 */
    public static WeaponEnhancement enhancement(ItemStack dice) {
        return dice.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY);
    }

    /** 写入骰子的卡牌栏组件。 */
    public static void setEnhancement(ItemStack dice, WeaponEnhancement value) {
        dice.set(ModDataComponents.WEAPON_ENHANCEMENT.get(), value);
    }

    private static Integer savedUses(ItemStack card) {
        Integer uses = card.get(ModDataComponents.CARD_USES.get());
        if (uses != null) return uses;
        CustomData data = card.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(BASE_USES_BACKUP)) return null;
        int saved = data.copyTag().getIntOr(BASE_USES_BACKUP, 0);
        return saved > 0 ? saved : null;
    }

    /** 未记录剩余次数的牌才使用当前默认值。 */
    public static int cardUses(ItemStack card, int fallback) {
        Integer saved = savedUses(card);
        return saved == null ? fallback : saved;
    }

    /** 装入时确定剩余耐久，后续重载不改动骰子内的牌。 */
    public static AppliedStone readCard(ItemStack card, String type, boolean temporary, String owner) {
        Integer stored = savedUses(card);
        return new AppliedStone(type, stored == null ? AppliedStone.defaultUses(type) : stored,
                temporary, owner, AppliedStone.BlessingState.ACTIVE, 0L, stored == null);
    }

    public static void restoreCardUses(ItemStack card, AppliedStone stone) {
        // 仅原本没有耐久记录、未消耗且默认值未变化的牌可以回到新牌堆。
        if (stone.pristine() && stone.uses() == AppliedStone.defaultUses(stone.type())) return;
        card.set(ModDataComponents.CARD_USES.get(), stone.uses());
        // 上限随牌保存，拆栈与重载不改变收纳袋重量。旧牌组仍沿用物品的原始容量。
        card.set(DataComponents.MAX_STACK_SIZE, 1);
        if (stone.uses() == CardRegistry.baseUses(stone.type())
                && !CardRegistry.DODGE_COUNTER_TYPE.equals(stone.type())) {
            CustomData.update(DataComponents.CUSTOM_DATA, card, tag -> tag.putInt(BASE_USES_BACKUP, stone.uses()));
        }
    }

    /** 让宿主把物品掉在原地。 */
    public static void drop(Entity holder, ItemStack stack) {
        if (holder.level() instanceof net.minecraft.server.level.ServerLevel level) {
            holder.spawnAtLocation(level, stack);
        }
    }
}
