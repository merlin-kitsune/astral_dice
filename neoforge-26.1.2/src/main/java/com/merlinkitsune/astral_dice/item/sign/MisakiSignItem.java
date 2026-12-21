package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.combat.AttackFx;
import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.target.SignSelectionGate;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class MisakiSignItem extends BaseSignItem implements SignStackCounters {
    public static final String SIGN_ID = "astral_dice:misaki_sign";
    public static final String ACTION_ID = "misaki_sakura_slash";

    static {
        TargetSelectionRegistry.register(new SakuraSlashAction());
    }

    public MisakiSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    private static final class SakuraSlashAction implements TargetSelectionAction {
        @Override
        public String id() {
            return ACTION_ID;
        }

        @Override
        public TargetType targetType() {
            return TargetType.ENEMY_OR_RIVAL;
        }

        @Override
        public double radius() {
            return MisakiSkill.ACTIVE_RANGE;
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            var pending = SignSelectionGate.take(player, ACTION_ID);
            if (pending == null || !canTarget(player, target)) return;
            ItemStack stand = SignEquipCheck.findActiveSign(player, ModItems.MISAKI_SIGN.get());
            if (!(stand.getItem() instanceof MisakiSignItem sign)) return;
            if (!cast((ServerLevel) player.level(), player, target, stand)) {
                sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.target_select.invalid_target");
                return;
            }
            boolean locked = sign.lockForEffect(player, player.level().getGameTime(), player.getEffect(ModEffects.MISAKI_BURST));
            recordActiveCooldown(player, SIGN_ID, locked);
            CurrentCoreChipItem.onActiveSkillUsed(player);
            completeTargetedSkill(player, pending.stack());
        }
    }

    public static boolean canTarget(Player caster, LivingEntity target) {
        return validTarget(caster, target) && TeamTargets.isHostileTo(caster, target)
                && (!(target instanceof Player player) || caster.canHarmPlayer(player));
    }

    private static boolean validTarget(LivingEntity caster, LivingEntity target) {
        return caster.isAlive() && target != null && target != caster && target.isAlive()
                && !target.isSpectator() && caster.level() == target.level();
    }

    private static boolean cast(ServerLevel level, LivingEntity caster, LivingEntity target, ItemStack stand) {
        int stacks = stand.getOrDefault(ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
        var impact = target.position();
        if (!target.hurtServer(level, ModDamageTypes.skillDamage(level, caster), activeDamage(stand))) return false;
        if (!caster.isAlive() || SignEquipCheck.findActiveSign(caster, ModItems.MISAKI_SIGN.get()) != stand) return false;
        AttackFx.SAKURA.begin(caster, target, impact).impact(target, impact);
        SoundPlayback.playAt(level, impact.x, impact.y, impact.z, ModSounds.MISAKI_BLADE.get());
        PlayerEffectProtection.apply(caster,
                new MobEffectInstance(ModEffects.MISAKI_BURST, MisakiSkill.ACTIVE_DURATION_TICKS, 0, false, false, true));

        boolean exchange = stacks >= MisakiSkill.MAX_SWORD_AURA;
        if (exchange && !(caster instanceof Player)
                && !PlayerLikeTargets.giveItem(caster, new ItemStack(ModItems.ATTACK_CARD_MEITO.get()))) {
            return true;
        }
        int next = MisakiSkill.swordAuraAfterCast(stacks, meitoExchangeCost(stand));
        stand.set(ModDataComponents.MISAKI_SIGN_STACKS.get(), next);
        if (exchange && caster instanceof Player player) {
            VitaminPillChipItem.giveCard(player, new ItemStack(ModItems.ATTACK_CARD_MEITO.get()));
            Adv.step(player, "h06", "exchanged");
        }
        return true;
    }

    public static int activeDamage(ItemStack stand) {
        return SignSkillUpgrade.MISAKI_ACTIVE_DAMAGE.value(stand, MisakiSkill.ACTIVE_DAMAGE);
    }

    public static int meitoExchangeCost(ItemStack stand) {
        return SignSkillUpgrade.MISAKI_MEITO_COST.value(stand, MisakiSkill.MEITO_EXCHANGE_COST);
    }

    public static int meitoRequiredAura(ItemStack stand) {
        return MisakiSkill.MAX_SWORD_AURA;
    }

    @Override
    public void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        stack.set(ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        if (stack != null && !stack.isEmpty()) {
            stack.set(ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
        }
        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(holder, ModEffects.MISAKI_BURST);
    }

    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.MISAKI_BURST);
    }

    public static int getMeitoCost(Player player) {
        return hasMisakiEquipped(player) ? 3 : AppliedStone.cost(player, "meito");
    }

    public static int effectiveCost(LivingEntity holder, String type) {
        return effectiveCost(holder instanceof Player player ? player : null, type);
    }

    public static int effectiveCost(Player player, String type) {
        return "meito".equals(type) ? getMeitoCost(player) : AppliedStone.cost(player, type);
    }

    public static boolean hasMisakiEquipped(Player player) {
        return SignEquipCheck.isEquipped(player, ModItems.MISAKI_SIGN.get());
    }

    @Override
    protected boolean activateForEntity(LivingEntity owner) {
        if (!(owner.level() instanceof ServerLevel level) || !(owner instanceof Mob mob)) {
            return SignEntitySkills.deny("misaki", owner, "no_combat_target");
        }
        return activateAt(owner, mob.getTarget());
    }

    boolean activateAt(LivingEntity owner, LivingEntity target) {
        if (!(owner.level() instanceof ServerLevel level)) return false;
        if (!validTarget(owner, target) || owner.distanceToSqr(target) > MisakiSkill.ACTIVE_RANGE * MisakiSkill.ACTIVE_RANGE
                || (owner instanceof OwnableEntity ownable && ownable.getOwner() instanceof Player player
                    && !TeamTargets.isHostileTo(player, target))) {
            return SignEntitySkills.deny("misaki", owner, "no_combat_target");
        }
        if (owner.hasEffect(ModEffects.MISAKI_BURST)) return SignEntitySkills.deny("misaki", owner, "active");
        ItemStack stand = SignEquipCheck.findActiveSign(owner, ModItems.MISAKI_SIGN.get());
        return !stand.isEmpty() && cast(level, owner, target, stand)
                && SignEntitySkills.ok("misaki", owner, MisakiSkill.ACTIVE_DURATION_TICKS);
    }

    @Override
    protected int actorLockTicks(LivingEntity actor) {
        var effect = actor.getEffect(ModEffects.MISAKI_BURST);
        return effect == null ? 0 : Math.max(0, effect.getDuration());
    }
}
