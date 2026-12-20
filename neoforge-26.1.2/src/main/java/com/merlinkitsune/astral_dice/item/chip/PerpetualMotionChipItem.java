package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 永动机筹码:
 * <ul>
 *   <li>触发骰神赐福时,若当前充能**不足 6 点**则补充至 6 点(已达标不再增加,不溢出;
 *       触发点位于 {@code DiceCombatEvents} 骰神赐福新周期开始处);</li>
 *   <li><b>原版近战冷却 -50%</b>(2026-10-15 用户裁决追加能力):装备期间攻击冷却时长减半。</li>
 * </ul>
 *
 * 攻击速度翻倍使原版攻击冷却减半。骰战计算蓄力时单独抵消这条修饰器。
 */
public class PerpetualMotionChipItem extends BaseChipItem {
    /** 触发骰神赐福时补足的充能目标层数(仅补足,不叠加) */
    public static final int CHARGE_TARGET = 6;

    /**
     * 攻击速度倍率(属性修饰器 {@code ADD_MULTIPLIED_TOTAL} 的取值)。
     * <p>1.0 = 属性终值 ×2 ⇒ 攻击冷却时长 -50%(见类注释的换算)。
     */
    public static final double ATTACK_SPEED_MULTIPLIER = 1.0D;

    public PerpetualMotionChipItem(Properties properties) {
        super(properties);
    }

    /** 注册完成后再按物品名生成基础 ID。 */
    public static Identifier attackSpeedModifierId() {
        return BaseChipItem.attributeModifierId(ModItems.PERPETUAL_MOTION.get(), "attack_speed");
    }

    public static AttributeModifier equippedAttackSpeedModifier(Player player, AttributeInstance speed) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inventory -> inventory.findFirstCurio(ModItems.PERPETUAL_MOTION.get()))
                .map(result -> speed.getModifier(slottedModifierId(attackSpeedModifierId(), result.slotContext().index())))
                .orElse(null);
    }

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
        return CurioAttributeModifiers.builder()
                .addModifier(Attributes.ATTACK_SPEED, new AttributeModifier(attackSpeedModifierId(),
                        ATTACK_SPEED_MULTIPLIER, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), "chip")
                .build();
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.PERPETUAL_MOTION.get())).isPresent();
    }

    /** 触发骰神赐福时调用:佩戴永动机且当前充能不足 {@link #CHARGE_TARGET} 点时,补充至该值 */
    public static void onBlessingStart(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        int current = ChargeManager.getStacks(player);
        if (current >= CHARGE_TARGET) return;
        ChargeManager.addStacks(player, CHARGE_TARGET - current);
    }
}
