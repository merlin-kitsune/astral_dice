package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;
import com.merlinkitsune.astral_dice.item.FriendlyHealing;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import com.merlinkitsune.starengine.combat.PartyRelations;

/** 骰神赐福结束时，范围内的佩戴者和同队玩家获得治愈并恢复生命。 */
public class BigBowlStewChipItem extends BaseChipItem {
    /** 作用范围(格) */
    public static final double RANGE = 16.0;
    public static final int HEALING_POINTS = 2;
    /** 赐福结束后恢复的生命值(♥) */
    public static final float HEAL_AMOUNT = 2f;

    public BigBowlStewChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.BIG_BOWL_STEW_CHIP.get())).isPresent();
    }

    public static void onBlessingEnd(Player player) {
        if (player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        if (player.isDeadOrDying()) return;
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        double rangeSqr = RANGE * RANGE;
        for (ServerPlayer sp : serverLevel.players()) {
            if (sp.isSpectator() || !PartyRelations.isSameTeam(player, sp)) continue;
            if (sp.distanceToSqr(player) > rangeSqr) continue;
            FriendlyHealing.giveLayers(player, sp, HEALING_POINTS);
            sp.heal(HEAL_AMOUNT);
        }
    }
}
