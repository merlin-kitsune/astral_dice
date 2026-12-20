package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;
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
        if (player == null || !CurioSlotUtil.hasDiceEquipped(player)) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent()
                && curios.get().findFirstCurio(s -> s.is(ModItems.WHETSTONE_CHIP.get())).isPresent();
    }

    /**
     * 生命值是否为最大生命值的 50% 或更低。
     *
     * <p>吸血鬼立牌(papara)主动「汲取」生效期间:任何以血量条件决定是否生效的效果都**视为条件通过**
     * (无条件触发),故此处直接返回 true。
     */
    public static boolean isLowHealth(Player player) {
        if (player == null) return false;
        return player.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.PAPARA_BITE.get())
                || player.getHealth() <= player.getMaxHealth() * HEALTH_THRESHOLD;
    }

    /** 当前攻击力加成(0 或 {@link #ATTACK_BONUS}) */
    public static int getAttackBonus(Player player) {
        if (!isEquipped(player)) return 0;
        return isLowHealth(player) ? ATTACK_BONUS : 0;
    }

    public static float modifyIncomingDamage(Player player, float damage) {
        return modifyIncomingDamage(player, damage, true);
    }

    public static float modifyIncomingDamage(Player player, float damage, boolean flatReductionEnabled) {
        if (!flatReductionEnabled || damage <= 0.0F || !isLowHealth(player) || !isEquipped(player)) return damage;
        return Math.max(0.0F, damage - DAMAGE_REDUCTION);
    }
}
