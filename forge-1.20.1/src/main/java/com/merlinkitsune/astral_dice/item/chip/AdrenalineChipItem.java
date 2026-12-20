package com.merlinkitsune.astral_dice.item.chip;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;

import com.merlinkitsune.astral_dice.item.ModItems;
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
        if (player == null) return false;
        return player.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.PAPARA_BITE.get())
                || player.getHealth() <= player.getMaxHealth() / 2.0f;
    }

    public static boolean hasLowEquipped(Player player) {
        return hasCurio(player, ModItems.ADRENALINE_LOW.get());
    }

    public static boolean hasHighEquipped(Player player) {
        return hasCurio(player, ModItems.ADRENALINE_HIGH.get());
    }

    private static boolean hasCurio(Player player, net.minecraft.world.item.Item item) {
        if (player == null) return false;
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(item)).isPresent();
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        // 总闸门:未佩戴骰子 ⇒ 本筹码的持续效果不生效(数值保留)
        if (slotContext.entity() instanceof net.minecraft.world.entity.player.Player gatePlayer
                && !CurioSlotUtil.hasDiceEquipped(gatePlayer)) {
            return;
        }
        // 防御力折算真实护甲(1 防御力 = 1÷护甲系数 护甲值):触发加成状态生效,否则移除
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, "adrenaline_def_armor" + bonus, isLowHp(player) ? bonus : 0);
    }

    @Override
    protected void onChipUnequip(Player player, ItemStack stack) {
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, "adrenaline_def_armor" + bonus, 0);
    }

    public static int dodgeBonus(Player player) {
        if (!isLowHp(player)) return 0;
        int chance = 0;
        if (hasLowEquipped(player)) chance += DODGE_BONUS;
        if (hasHighEquipped(player)) chance += DODGE_BONUS;
        return chance;
    }
}
