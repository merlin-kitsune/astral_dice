package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.combat.DiceCombatParticipants;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ClaudeSignItem extends AiTargetSignItem {
    public static final String SIGN_ID = "astral_dice:claude_sign", ACTION_ID = "claude_ban";
    public static final int TARGET_RANGE = 16, BAN_RADIUS = 4, ALLY_PERMIT_RADIUS = 8, BAN_TICKS = 30 * 20;

    public ClaudeSignItem(Properties properties) {
        super(properties, SIGN_ID, ACTION_ID, TARGET_RANGE, TargetType.LIVING, true);
    }

    public static int banTicks(ItemStack stack) { return SignSkillUpgrade.CLAUDE_BAN_TICKS.value(stack, BAN_TICKS); }

    public static boolean isPlayerLike(LivingEntity entity) {
        return PlayerLikeTargets.isPlayerLike(entity) || DiceCombatParticipants.isParticipant(entity);
    }

    @Override protected boolean eligible(Player caster, LivingEntity target) {
        return eligible((LivingEntity) caster, target);
    }

    static boolean eligible(LivingEntity caster, LivingEntity target) {
        return ally(caster, target) || hostile(caster, target);
    }

    @Override protected boolean cast(ServerPlayer player, LivingEntity target, ItemStack stack) {
        Permissions.cast(player, target, stack);
        return true;
    }

    @Override protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        AiSignRuntime.unequipClaude(player);
    }

    @Override public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        AiSignRuntime.unequipClaude(holder);
    }
}
