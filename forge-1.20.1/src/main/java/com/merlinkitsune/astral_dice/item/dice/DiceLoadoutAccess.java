package com.merlinkitsune.astral_dice.item.dice;

import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * 骰子卡牌栏的**跨版本访问垫片**：把「数据组件 API」与「掉落签名」两处版本差异收敛在这里，
 * 好让 {@code common} 侧的 {@code item/card/DiceCardLoadout} 保持一份。
 *
 * <p>本文件三线各一份，方法语义必须完全一致；改语义请三份一起改。
 * Forge 1.20.1 使用 {@code starengine ItemDataKey}（NBT shim），
 * 1.21.1 与 26.1.2 走原版 {@code DataComponentType}。
 */
public final class DiceLoadoutAccess {

    private static final String SINGLE_CARD = "astral_dice:single_card";

    private DiceLoadoutAccess() {
    }

    /** 读取骰子的卡牌栏组件；缺失返回 {@link WeaponEnhancement#EMPTY}。 */
    public static WeaponEnhancement enhancement(ItemStack dice) {
        return ModDataComponents.WEAPON_ENHANCEMENT.getOrDefault(dice, WeaponEnhancement.EMPTY);
    }

    /** 写入骰子的卡牌栏组件。 */
    public static void setEnhancement(ItemStack dice, WeaponEnhancement value) {
        ModDataComponents.WEAPON_ENHANCEMENT.set(dice, value);
    }

    // 旧版整合包可能降低过耐久上限，未写单张标记的旧牌组仍接受原容量。
    public static int stackLimit(ItemStack card) {
        return card.getTag() != null && card.getTag().getBoolean(SINGLE_CARD) ? 1 : 16;
    }

    private static Integer savedUses(ItemStack card) {
        return ModDataComponents.CARD_USES.getOrDefault(card, null);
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
        ModDataComponents.CARD_USES.set(card, stone.uses());
        card.getOrCreateTag().putBoolean(SINGLE_CARD, true);
    }

    /** 让宿主把物品掉在原地。 */
    public static void drop(Entity holder, ItemStack stack) {
        holder.spawnAtLocation(stack);
    }
}
