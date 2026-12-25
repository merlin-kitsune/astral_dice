package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.target.SelfTargetable;
import com.merlinkitsune.starengine.target.SignSelectionGate;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** All three targeted skills pay and start cooldown only after authoritative confirmation. */
public abstract class AiTargetSignItem extends BaseSignItem {
    private final String signId, action;
    private final int range;
    private final TargetType targetType;

    AiTargetSignItem(Properties properties, String signId, String action, int range, TargetType type, boolean self) {
        super(properties);
        this.signId = signId;
        this.action = action;
        this.range = range;
        this.targetType = type;
        TargetSelectionRegistry.register(new Selection(type, self));
    }

    @Override protected final String selectorActionId() { return action; }

    public static boolean supports(String action) {
        return ClaudeSignItem.ACTION_ID.equals(action) || DeepseekSignItem.ACTION_ID.equals(action)
                || GptSignItem.ACTION_ID.equals(action);
    }

    public static boolean canSelect(String id, Player player, LivingEntity target) {
        ItemStack stack = equippedSignStack(player);
        if (!(stack.getItem() instanceof AiTargetSignItem sign) || !sign.action.equals(id)
                || !target.isAlive() || target.isSpectator() || target.level() != player.level()
                || !com.merlinkitsune.astral_dice.target.TargetRangeRules.withinRange(sign.targetType, sign.range, player, target)
                || (target != player && !player.hasLineOfSight(target))) return false;
        return sign.eligible(player, target);
    }

    protected static boolean ally(Player player, LivingEntity target) {
        return ally((LivingEntity) player, target);
    }

    protected static boolean ally(LivingEntity caster, LivingEntity target) {
        return (target instanceof Player || com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(target))
                && (target == caster || TeamTargets.isFriendly(caster, target));
    }

    public static boolean hostile(Player caster, LivingEntity target) {
        return hostile((LivingEntity) caster, target);
    }

    public static boolean hostile(LivingEntity caster, LivingEntity target) {
        return caster != null && target != null && caster.level() == target.level() && hostileAt(caster, target);
    }

    static boolean hostileAt(Player caster, LivingEntity target) {
        return hostileAt((LivingEntity) caster, target);
    }

    static boolean hostileAt(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || caster == target || !target.isAlive() || target.isSpectator()
                || TeamTargets.isFriendly(caster, target) || !TeamTargets.isHostileTo(caster, target)) return false;
        if (caster instanceof Player playerCaster) {
            if (target instanceof Player rival) return !rival.isCreative() && playerCaster.canHarmPlayer(rival);
            var ownerId = PartyRelations.principalId(target);
            return ownerId == null || !(caster.level() instanceof ServerLevel)
                    || TeamTargets.mayHarmPrincipal(playerCaster, target, ownerId);
        }
        if (target instanceof Player rival && rival.isCreative()) return false;
        return com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(caster, target);
    }

    protected abstract boolean eligible(Player player, LivingEntity target);
    protected abstract boolean cast(ServerPlayer player, LivingEntity target, ItemStack stack);

    private final class Selection implements TargetSelectionAction, SelfTargetable {
        private final TargetType type;
        private final boolean self;
        Selection(TargetType type, boolean self) { this.type = type; this.self = self; }
        @Override public String id() { return action; }
        @Override public TargetType targetType() { return type; }
        @Override public boolean allowSelf() { return self; }
        @Override public double radius() { return range; }

        @Override public void apply(ServerPlayer player, LivingEntity target) {
            var pending = SignSelectionGate.take(player, action);
            if (pending == null || !player.isAlive() || player.isSpectator() || isSignActiveLocked(player)
                    || ModAttachments.getSignActiveCooldownEnd(player) > player.level().getGameTime()
                    || !CurioSlotUtil.hasDiceEquipped(player)) return;
            ItemStack sign = equippedSignStack(player);
            if (!sign.is(AiTargetSignItem.this) || !canSelect(action, player, target) || !cast(player, target, sign)) {
                sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.target_select.invalid_target");
                return;
            }
            recordActiveCooldown(player, signId, !getSignActiveLockSignId(player).isEmpty());
            CurrentCoreChipItem.onActiveSkillUsed(player);
            completeTargetedSkill(player, sign);
        }
    }
}
