package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.event.SkillTeleport;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.target.SelectorTargets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class AssaultChallengeCardItem extends BaseEffectCardItem {
    public static final String TYPE_ID = "assault_challenge";
    public static final double LOCK_RANGE = 16.0D;
    public static final int LANDING_RADIUS = 2;

    static {
        registerSelectorAction(TYPE_ID, TargetType.CREATURE_OR_RIVAL, false, LOCK_RANGE, AssaultChallengeCardItem::canTarget);
    }

    public AssaultChallengeCardItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String cardTypeId() {
        return TYPE_ID;
    }

    @Override
    public String selectorActionId() {
        return TYPE_ID;
    }

    @Override
    protected boolean tryApplyEffect(Level level, Player user, LivingEntity target, ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel) || !(user instanceof ServerPlayer player)
                || !target.isAlive() || !canTarget(user, target)) return false;
        Vec3 landing = SkillTeleport.findLanding(serverLevel, player, target, LANDING_RADIUS);
        return landing != null && SkillTeleport.move(player, serverLevel, landing, true);
    }

    @Override
    protected String effectRejectionMessage() {
        return "msg.astral_dice.assault_challenge_no_landing";
    }

    private static boolean canTarget(Player user, LivingEntity target) {
        return !target.isSpectator() && !TeamTargets.isFriendly(user, target)
                && SelectorTargets.matches(TargetType.CREATURE_OR_RIVAL, user, target);
    }
}
