package com.merlinkitsune.astral_dice.item.dice;

import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 下界之星骰子:全新的 T4 奇异品阶(dice_t4),由任意 T3 骰子(下界合金/绯红/末影)升级。
 *
 * 功能:
 * - 卡牌栏 12 格(由 T4 品阶固定,与星级无关,见 {@link DiceCurioItem#getCardSlots});
 *   费用点数始终按最高档(3★:攻防费用上限各 6,见
 *   {@link com.merlinkitsune.astral_dice.component.AstralGameplayConstants#cardCostForStar});
 * - 可装备筹码数量 +1(T4 筹码栏 = 5+s:0★5/1★6/2★7/3★8,见 ModItems 阶层注册);
 * - 骰子每提升 1 星级:攻击力 +2、防御力 +2(按 1 防御力 = 1÷护甲系数 护甲折算为 +4 护甲),
 *   属性随星级变化实时刷新(经 curioTick 瞬态属性修饰器)。
 */
public class NetherStarDiceItem extends DiceCurioItem {

    /** 每星级攻击力加成 */
    public static final int ATTACK_PER_STAR = 2;
    /** 每星级防御力加成(1 防御力 = 1÷护甲系数 护甲值,经 DiceCombatModifiers.setDefenseArmorBonus 折算) */
    public static final int DEFENSE_PER_STAR = 2;
    /** 星级上限(3★;卡牌槽/费用按该档配置,与最高档一致) */
    public static final int MAX_STAR = 3;

    private static final String ARMOR_MODIFIER_KEY = "dice_nether_star_dice_armor";
    private static final String ATTACK_MODIFIER_KEY = "dice_nether_star_dice_attack";

    public NetherStarDiceItem(Properties properties) {
        super(properties);
    }

    // 读取骰子实际星级(用于属性加成/筹码栏);星级 0-3 钳制
    private static int actualStar(ItemStack stack) {
        WeaponEnhancement enh = stack.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY);
        return Math.max(0, Math.min(MAX_STAR, enh.starLevel()));
    }

    // 附魔光效:奇异品阶的视觉标识(物品栏/掉落物/手持渲染均闪烁)
    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide() || slotContext.cosmetic()) return;
        if (isActiveDice(holder, stack)) applyStarAttributes(holder, stack);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide() || slotContext.cosmetic()) return;
        if (!isActiveDice(holder, stack)) {
            if (!hasActiveNetherStarDice(holder)) clearStarAttributes(holder);
            return;
        }
        if (holder.tickCount % 20 != 0) return;
        applyStarAttributes(holder, stack);
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        // Curios 官方签名:第 2 参 newStack = 将要占用槽位的栈,第 3 参 stack = 被卸下的那件骰子(按真实语义命名)
        super.onUnequip(slotContext, newStack, stack);
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide() || slotContext.cosmetic()) return;
        if (newStack != null && newStack.is(this)) {
            if (isActiveDice(holder, newStack)) applyStarAttributes(holder, newStack);
            return;
        }
        if (!hasActiveNetherStarDice(holder)) clearStarAttributes(holder);
    }

    private boolean isActiveDice(LivingEntity holder, ItemStack stack) {
        return !CompanionEquipment.merged(holder) || CompanionEquipment.INSTANCE.loadout(holder).active(stack);
    }

    private boolean hasActiveNetherStarDice(LivingEntity holder) {
        return CompanionEquipment.merged(holder) && CompanionEquipment.INSTANCE.loadout(holder).dice().is(this);
    }

    private static void applyStarAttributes(LivingEntity holder, ItemStack stack) {
        int star = actualStar(stack);
        // 防御力:每星 +DEFENSE_PER_STAR(1 防御 = 1÷护甲系数 护甲),内部按防御点传入自动折算
        DiceCombatModifiers.setDefenseArmorBonus(holder, ARMOR_MODIFIER_KEY, star * DEFENSE_PER_STAR);
        // 攻击力:每星 +ATTACK_PER_STAR
        DiceCombatModifiers.setAttackPowerBonus(holder, ATTACK_MODIFIER_KEY, star * ATTACK_PER_STAR);
    }

    private static void clearStarAttributes(LivingEntity holder) {
        DiceCombatModifiers.setDefenseArmorBonus(holder, ARMOR_MODIFIER_KEY, 0);
        DiceCombatModifiers.setAttackPowerBonus(holder, ATTACK_MODIFIER_KEY, 0);
    }
}
