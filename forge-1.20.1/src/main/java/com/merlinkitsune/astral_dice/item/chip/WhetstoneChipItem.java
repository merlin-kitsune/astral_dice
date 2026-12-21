package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.entity.player.Player;

/** 低血时提高攻击力并提供固定减伤。 */
public class WhetstoneChipItem extends BaseChipItem {
    /** 攻击力加成触发的生命比例阈值(生命值为 50% 或更低) */
    public static final float HEALTH_THRESHOLD = 0.5F;
    /** 低生命值时提供的攻击力 */
    public static final int ATTACK_BONUS = 4;
    /** 低生命值时减少的所受伤害 */
    public static final float DAMAGE_REDUCTION = 2.0F;

    public WhetstoneChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        return CompanionChips.equipped(player, ModItems.WHETSTONE_CHIP.get());
    }

    /**
     * 生命值是否为最大生命值的 50% 或更低。
     *
     * <p>吸血鬼立牌(papara)主动「汲取」生效期间:任何以血量条件决定是否生效的效果都**视为条件通过**
     * (无条件触发),故此处直接返回 true。
     */
    public static boolean isLowHealth(Player player) {
        return isLowHealth((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isLowHealth(net.minecraft.world.entity.LivingEntity holder) {
        if (holder == null) return false;
        return com.merlinkitsune.astral_dice.item.sign.PaparaSignItem.isBiteActiveForChips(holder)
                || holder.getHealth() <= holder.getMaxHealth() * HEALTH_THRESHOLD;
    }

    /** 当前攻击力加成(0 或 {@link #ATTACK_BONUS}) */
    public static int getAttackBonus(Player player) {
        return getAttackBonus((net.minecraft.world.entity.LivingEntity) player);
    }

    public static int getAttackBonus(net.minecraft.world.entity.LivingEntity holder) {
        if (!isEquipped(holder)) return 0;
        return isLowHealth(holder) ? ATTACK_BONUS : 0;
    }

    public static float modifyIncomingDamage(Player player, float damage) {
        return modifyIncomingDamage((net.minecraft.world.entity.LivingEntity) player, damage, true);
    }

    public static float modifyIncomingDamage(Player player, float damage, boolean flatReductionEnabled) {
        return modifyIncomingDamage((net.minecraft.world.entity.LivingEntity) player, damage, flatReductionEnabled);
    }

    public static float modifyIncomingDamage(net.minecraft.world.entity.LivingEntity holder, float damage, boolean flatReductionEnabled) {
        if (!flatReductionEnabled || damage <= 0.0F || !isLowHealth(holder) || !isEquipped(holder)) return damage;
        return Math.max(0.0F, damage - DAMAGE_REDUCTION);
    }
}
