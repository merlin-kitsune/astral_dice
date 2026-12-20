package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.combat.ElectricShockDamage;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.event.RailgunStrikeScheduler;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.starengine.item.CuriosCompat;

/** An effect-card hit schedules one skill lightning strike. */
public class ElectricGloveChipItem extends BaseChipItem {
    public static final int COOLDOWN_TICKS = 20 * 60;
    private static final float STRIKE_DAMAGE = 2.0F;

    public ElectricGloveChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        // 总闸门(骰子装备和卸除调整):未佩戴骰子 ⇒ 本件功能一律不生效(数值保留)
        if (player == null) return false;
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent()
                && curios.get().findFirstCurio(s -> s.is(ModItems.ELECTRIC_GLOVE_CHIP.get())).isPresent();
    }

    public static boolean isOnCooldown(Player player) {
        return player.level().getGameTime() < ModAttachments.getElectricGloveCooldownEnd(player);
    }

    public static void onEffectCardHit(Player player, LivingEntity target) {
        if (!(player instanceof ServerPlayer attacker) || !(player.level() instanceof ServerLevel level)
                || isOnCooldown(player) || !isEquipped(player)) return;
        if (RailgunStrikeScheduler.schedule(level, target, attacker, RailgunStrikeScheduler.StrikeKind.GLOVE,
                (world, center, cause, attemptedVictims) -> ElectricShockDamage.strike(world, center, ModDamageTypes.skillDamage(world, cause), STRIKE_DAMAGE,
                        victim -> victim == target || TeamTargets.isHostileTo(cause, victim), attemptedVictims,
                        () -> ChargeManager.addStacks(cause, 1)))) {
            ModAttachments.setElectricGloveCooldownEnd(player, level.getGameTime() + COOLDOWN_TICKS);
        }
    }
}
