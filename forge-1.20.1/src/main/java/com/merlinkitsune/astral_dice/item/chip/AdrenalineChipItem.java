package com.merlinkitsune.astral_dice.item.chip;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;


/**
 * 肾上腺素筹码(一般/高效):生命值为 50% 或更低时,攻击力/防御力 +3/+8。
 * - 攻击力经骰战攻击修饰器注册表(DiceCombatModifiers)计入;
 * - 防御力按「1 防御力 = 1÷护甲系数 护甲值」折算为真实护甲(curioTick 维护,见防御力折算规范);
 * - 每枚提供 20 个百分点的闪避率，两枚叠加为 40%。
 * - 一般:攻防 +3,并获得 20% 闪避;
 * - 高效:攻防 +8,并获得 20% 闪避;
 */
public class AdrenalineChipItem extends BaseChipItem {
    /** 肾上腺素-一般攻防加成 */
    public static final int BONUS_LOW = 3;
    /** 肾上腺素-高效攻防加成 */
    public static final int BONUS_HIGH = 8;

    public static final int DODGE_BONUS = 20;

    private final int bonus;

    public AdrenalineChipItem(Properties properties, int bonus) {
        super(properties);
        this.bonus = bonus;
    }

    // 是否处于触发加成状态(生命值为 50% 或更低)
    // 吸血鬼立牌「汲取」生效期间:以血量条件决定是否生效的效果视为条件通过(无条件触发)
    public static boolean isLowHp(Player player) {
        return isLowHp((LivingEntity) player);
    }

    public static boolean isLowHp(LivingEntity holder) {
        if (holder == null) return false;
        return com.merlinkitsune.astral_dice.item.sign.PaparaSignItem.isBiteActiveForChips(holder)
                || holder.getHealth() <= holder.getMaxHealth() / 2.0f;
    }

    public static boolean hasLowEquipped(Player player) {
        return hasLowEquipped((LivingEntity) player);
    }

    public static boolean hasLowEquipped(LivingEntity holder) {
        return CompanionChips.equipped(holder, ModItems.ADRENALINE_LOW.get());
    }

    public static boolean hasHighEquipped(Player player) {
        return hasHighEquipped((LivingEntity) player);
    }

    public static boolean hasHighEquipped(LivingEntity holder) {
        return CompanionChips.equipped(holder, ModItems.ADRENALINE_HIGH.get());
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        // 总闸门:未佩戴骰子或同伴筹码停用 ⇒ 本筹码的持续效果不生效
        if (!CompanionChips.equipped(holder, this)) {
            com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                    holder, "adrenaline_def_armor" + bonus, 0);
            return;
        }
        // 防御力折算真实护甲(1 防御力 = 1÷护甲系数 护甲值):触发加成状态生效,否则移除
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                holder, "adrenaline_def_armor" + bonus, isLowHp(holder) ? bonus : 0);
    }

    @Override
    protected void onChipUnequip(Player player, ItemStack stack) {
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, "adrenaline_def_armor" + bonus, 0);
    }

    @Override
    protected void onActorUnequip(LivingEntity actor, ItemStack stack) {
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                actor, "adrenaline_def_armor" + bonus, 0);
    }

    public static void reconcileArmor(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        boolean lowHp = isLowHp(holder);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                holder, "adrenaline_def_armor" + BONUS_LOW,
                lowHp && hasLowEquipped(holder) ? BONUS_LOW : 0);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                holder, "adrenaline_def_armor" + BONUS_HIGH,
                lowHp && hasHighEquipped(holder) ? BONUS_HIGH : 0);
    }

    public static int dodgeBonus(Player player) {
        return dodgeBonus((LivingEntity) player);
    }

    public static int dodgeBonus(LivingEntity holder) {
        if (!isLowHp(holder)) return 0;
        int chance = 0;
        if (hasLowEquipped(holder)) chance += DODGE_BONUS;
        if (hasHighEquipped(holder)) chance += DODGE_BONUS;
        return chance;
    }
}
