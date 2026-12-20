package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.starengine.item.CuriosCompat;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.item.RenShieldHealth;

/** 深渊试剂筹码。周期治愈实际回血时提供伤害吸收。 */
public class AbyssReagentChipItem extends BaseChipItem {
    /** 装备时提供的治愈层数(卸下按名义值扣回)。 */
    public static final int EQUIP_POINTS = 2;

    /** 进入治愈周期和每分钟结算时的基础治愈层数。 */
    public static final int BOON_POINTS = EQUIP_POINTS;

    public static final float MAX_ABSORPTION = 20.0F;

    /** 撑起吸收上限的原版吸收效果时长(60 秒)。 */
    public static final int ABSORPTION_DURATION_TICKS = 1200;

    /** 原版吸收效果每级对应的数值增量(1.21.1 = MAX_ABSORPTION 上限;1.20.1 = {@code AbsoptionMobEffect} 的 {@code ±4×(级+1)})。 */
    private static final double ABSORPTION_CAP_PER_LEVEL = 4.0D;

    public AbyssReagentChipItem(Properties properties) {
        super(properties);
    }

    /** 玩家是否佩戴本筹码(总闸门:未佩戴骰子 ⇒ 本件功能一律不生效)。 */
    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (player == null) return false;
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent()
                && curios.get().findFirstCurio(s -> s.is(ModItems.ABYSS_REAGENT_CHIP.get())).isPresent();
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (ChipResearch.locked(slotContext.entity(), stack)) return;
        if (!(slotContext.entity() instanceof Player player)) return;
        HealingManager.grantAbyssReagentBase(player);
    }

    @Override
    protected void onChipUnequip(Player player, ItemStack stack) {
        HealingManager.revokeAbyssReagentOnUnequip(player);
    }

    /** 仅由治愈计时器的回血结算调用。 */
    public static void onPeriodicHealing(Player player, float effectiveHeal) {
        if (effectiveHeal <= 0.0F || player.level().isClientSide() || !isEquipped(player)) return;
        PlayerEffectProtection.restorePendingAbsorption(player);
        float before = RenShieldHealth.ordinary(player);
        MobEffectInstance current = player.getEffect(MobEffects.ABSORPTION);
        if (before > MAX_ABSORPTION
                || (before == MAX_ABSORPTION && (current == null || !PlayerEffectProtection.hasAbyssReagentAbsorption(player)))) {
            return;
        }

        float target = Math.min(MAX_ABSORPTION, before + effectiveHeal);
        int needed = Math.max(0, (int) Math.ceil(target / ABSORPTION_CAP_PER_LEVEL) - 1);
        int amplifier = Math.max(current == null ? 0 : current.getAmplifier(), needed);
        MobEffectInstance effect = new MobEffectInstance(MobEffects.ABSORPTION,
                ABSORPTION_DURATION_TICKS, amplifier, false, false, true);
        PlayerEffectProtection.applyAbsorption(player, effect, target);
    }
}
