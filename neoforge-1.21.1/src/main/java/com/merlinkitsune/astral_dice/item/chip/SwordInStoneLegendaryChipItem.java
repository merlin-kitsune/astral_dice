package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.combat.SwordInStoneRainManager;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 石中剑-传说：自身骰神赐福结束后，对 24 格内所有敌对目标降下金绿色石中剑；
 * 剑尖到达目标头顶时才结算状态种数与总层数之和的技能伤害，最低 4 点。
 *
 * <p>层数 = 每个 MobEffectInstance 的 amplifier + 1 之和；统计时排除刚刚结束的骰神赐福本身。
 */
public class SwordInStoneLegendaryChipItem extends BaseChipItem {
    public static final double RADIUS = 24.0;

    public SwordInStoneLegendaryChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(LivingEntity entity) {
        if (entity == null) return false;
        if (!CurioSlotUtil.hasDiceEquipped(entity)) return false;
        var curios = CuriosApi.getCuriosInventory(entity);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.SWORD_IN_STONE_LEGENDARY_CHIP.get())).isPresent();
    }

    public static void onBlessingEnd(Player player) {
        if (player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        if (player.isDeadOrDying()) return;
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        int damage = 0;
        for (MobEffectInstance instance : player.getActiveEffects()) {
            if (instance.getEffect().value() == ModEffects.DICE_BLESSING.get()) continue;
            damage += instance.getAmplifier() + 2;
        }
        damage = Math.max(4, damage);
        SwordInStoneRainManager.launch(serverLevel, player, RADIUS, damage);
    }
}
