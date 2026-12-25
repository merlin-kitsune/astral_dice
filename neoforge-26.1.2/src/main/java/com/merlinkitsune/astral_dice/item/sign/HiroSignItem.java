package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.advancement.TrialGoals;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.EventCardService;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.event.SkillTeleport;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.chip.WarpEngineChipItem;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import com.merlinkitsune.starengine.target.SignSelectionGate;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Optional;
import java.util.UUID;
import com.merlinkitsune.astral_dice.network.ChatNotices;

@EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class HiroSignItem extends BaseSignItem {
    public static final String SIGN_ID = "astral_dice:hiro_sign";
    public static final String ACTION_ID = "hiro_judgment";
    public static final double JUDGMENT_RANGE = 12.0D;
    public static final int JUDGMENT_HITS = 3;
    public static final float JUDGMENT_DAMAGE = 1.0F;
    public static final int HIT_SPACING_TICKS = 10;
    public static final int SAFE_LANDING_RADIUS = 2;
    public static final int MAX_START_OVER = 5;
    public static final int MAX_REVIVAL_BONUS = 20;
    public static final double REVIVAL_MARK_RADIUS = 16.0D;
    public static final float INCORRECT_DAMAGE_BONUS = 3.0F;

    static {
        TargetSelectionRegistry.register(new JudgmentAction());
    }

    public HiroSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.HIRO_SIGN.get());
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (holder instanceof ServerPlayer player && EmaSignItem.beginTeammateEquip(player)) {
            addStartOver(player, EmaSignItem.HIRO_INITIAL_LAYERS);
        }
        mirrorStartOver(holder);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        EmaSignItem.endTeammateEquip(player);
        ModEffectRemoval.remove(player, ModEffects.HIRO_START_OVER);
        super.clearSignData(player, stack);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        ModEffectRemoval.remove(holder, ModEffects.HIRO_START_OVER);
        super.clearEntitySignData(holder, stack);
    }

    private static final class JudgmentAction implements TargetSelectionAction {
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
            return JUDGMENT_RANGE;
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            var pending = SignSelectionGate.take(player, ACTION_ID);
            if (pending == null || !isEquipped(player) || !canTarget(player, target)
                    || player.distanceToSqr(target) > JUDGMENT_RANGE * JUDGMENT_RANGE) return;
            addStartOver(player, 1);
            recordActiveCooldown(player, SIGN_ID);
            CurrentCoreChipItem.onActiveSkillUsed(player);
            completeTargetedSkill(player, pending.stack());
            ServerLevel level = (ServerLevel) player.level();
            strike(level, player, target, 0);
        }
    }

    public static boolean canTarget(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || target == caster || !target.isAlive() || target.isSpectator()
                || caster.level() != target.level() || !TeamTargets.isHostileTo(caster, target)) return false;
        return caster instanceof Player || com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(caster, target);
    }

    public static boolean castJudgment(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || !(caster.level() instanceof ServerLevel level)
                || !caster.isAlive() || caster.isRemoved() || !isEquipped(caster) || !canTarget(caster, target)
                || caster.distanceToSqr(target) > JUDGMENT_RANGE * JUDGMENT_RANGE) return false;
        addStartOver(caster, 1);
        strike(level, caster, target, 0);
        return true;
    }

    private static void strike(ServerLevel level, LivingEntity caster, LivingEntity target, int hit) {
        if (!caster.isAlive() || caster.isRemoved() || caster.level() != level
                || !isEquipped(caster) || !canTarget(caster, target)) return;
        float hp = target.getHealth() + target.getAbsorptionAmount();
        target.hurtServer(level, ModDamageTypes.skillDamage(level, caster), JUDGMENT_DAMAGE);
        if (caster instanceof ServerPlayer player && target.getHealth() + target.getAbsorptionAmount() < hp) {
            TrialGoals.judgment(player, target);
        }
        if (hit + 1 < JUDGMENT_HITS) {
            EventCardService.schedule(level, HIT_SPACING_TICKS, current -> strike(current, caster, target, hit + 1));
        } else if (target.isAlive() && markOwner(target).isPresent()) {
            var landing = SkillTeleport.findLanding(level, caster, target, SAFE_LANDING_RADIUS);
            if (landing != null) {
                if (caster instanceof ServerPlayer player) {
                    if (SkillTeleport.move(player, level, landing, true)
                            && markOwner(target).filter(player.getUUID()::equals).isPresent())
                        Attempt.begin(player, "chase").target = target.getUUID();
                } else {
                    SkillTeleport.moveActor(caster, level, landing, true);
                }
            }
        }
    }

    public static int startOver(Player player) {
        return startOver((LivingEntity) player);
    }

    public static int startOver(LivingEntity holder) {
        return Math.max(0, Math.min(MAX_START_OVER, holder.getData(ModAttachments.HIRO_START_OVER.get())));
    }

    private static void addStartOver(LivingEntity holder, int amount) {
        holder.setData(ModAttachments.HIRO_START_OVER.get(), Math.max(0, Math.min(MAX_START_OVER, startOver(holder) + amount)));
        if (isEquipped(holder)) mirrorStartOver(holder);
    }

    private static void mirrorStartOver(LivingEntity holder) {
        int count = startOver(holder);
        MobEffectInstance current = holder.getEffect(ModEffects.HIRO_START_OVER);
        if (current != null) {
            if (current.getAmplifier() + 1 == count) return;
            ModEffectRemoval.remove(holder, ModEffects.HIRO_START_OVER);
        }
        if (count > 0) holder.addEffect(new MobEffectInstance(ModEffects.HIRO_START_OVER,
                MobEffectInstance.INFINITE_DURATION, count - 1, false, false, true));
    }

    public static int revivalBonus(Player player) {
        return revivalBonus((LivingEntity) player);
    }

    public static int revivalBonus(LivingEntity holder) {
        return Math.max(0, Math.min(MAX_REVIVAL_BONUS, holder.getData(ModAttachments.HIRO_GROWTH.get())));
    }

    public static void captureDeath(ServerPlayer player) {
        ItemStack sign = SignEquipCheck.findActiveSign(player, ModItems.HIRO_SIGN.get());
        Optional<HiroRevival> pending = sign.isEmpty() ? Optional.empty() : Optional.of(new HiroRevival(
                player.level().dimension(), player.position(), startOver(player) > 0,
                SignSkillUpgrade.HIRO_REVIVAL_STEALTH_TICKS.value(sign, 0) > 0,
                WarpEngineChipItem.isEquipped(player)));
        player.setData(ModAttachments.HIRO_REVIVAL.get(), pending);
    }

    public static void onRespawn(ServerPlayer player) {
        if (player.getData(ModAttachments.HIRO_REVIVAL.get()).isEmpty()) return;
        var server = ((ServerLevel) player.level()).getServer();
        // Fallback for login or respawns handled outside the vanilla packet listener.
        server.schedule(new TickTask(server.getTickCount(), () -> settleRespawn(player)));
    }

    public static void settleRespawn(ServerPlayer player) {
        if (!player.isAlive() || player.isRemoved() || player.connection == null
                || player.connection.player != player
                || ((ServerLevel) player.level()).getServer().getPlayerList().getPlayer(player.getUUID()) != player) return;
        HiroRevival death = player.getData(ModAttachments.HIRO_REVIVAL.get()).orElse(null);
        if (death == null) return;
        player.setData(ModAttachments.HIRO_REVIVAL.get(), Optional.empty());
        finishRespawn(player, death);
    }

    private static void finishRespawn(ServerPlayer player, HiroRevival death) {
        var server = ((ServerLevel) player.level()).getServer();
        if (death.returnToDeath() && startOver(player) > 0) {
            ServerLevel destination = server.getLevel(death.dimension());
            if (destination != null && death.position().y >= destination.getMinY()
                    && SkillTeleport.move(player, destination, death.position(), true, death.warpEngine())) {
                addStartOver(player, -1);
                player.setData(ModAttachments.HIRO_GROWTH.get(), Math.min(MAX_REVIVAL_BONUS, revivalBonus(player) + 1));
                refreshUpgradeAttributes(player);
                if (death.stealth()) {
                    PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.HIRO_STEALTH,
                            SignSkillUpgrade.HIRO_REVIVAL_STEALTH_TICKS.upgradedValue(), 0, false, false, true));
                    NancyLuSignItem.clearNearbyMobTargets(player);
                }
                for (LivingEntity target : RadiusTargets.find(destination, LivingEntity.class, player.position(),
                        REVIVAL_MARK_RADIUS, nearby -> canTarget(player, nearby))) {
                    mark(player, target);
                }
            }
        }
        for (Player teammate : PartyRelations.collectTeamPlayers(player)) {
            if (!teammate.isAlive() || !EmaSignItem.isEquipped(teammate)) continue;
            ItemStack card = RandomCardHandler.randomCard(RandomCardHandler.CardCategory.ALL);
            if (card.isEmpty()) continue;
            net.minecraft.network.chat.Component cardName = card.getHoverName().copy();
            if (VitaminPillChipItem.wouldDiscardCreativeCard(player, card)) {
                player.drop(card, false);
            } else {
                Attempt.begin(player, "revival").source = teammate.getUUID();
                VitaminPillChipItem.giveCard(teammate, player, card);
                Attempt.take(player, "revival");
            }
            ChatNotices.sendToOther(teammate, player, "msg.astral_dice.card_received_from",
                    teammate.getDisplayName(), cardName);
        }
    }

    public static void onHealthDamage(LivingEntity victim, DamageSource source) {
        if (victim == null || victim.level().isClientSide() || !(source.getEntity() instanceof LivingEntity attacker)
                || !canTarget(victim, attacker) || !isEquipped(victim)) return;
        mark(victim, attacker);
    }

    private static void mark(LivingEntity owner, LivingEntity target) {
        if (markOwner(target).isPresent()) return;
        target.setData(ModAttachments.HIRO_MARK_OWNER.get(), Optional.of(owner.getUUID()));
        restoreMark(target);
        SignControls.applied(owner, target, SignControls.Kind.INCORRECT);
        if (target instanceof Mob mob) enforceMarkedTarget(mob);
    }

    public static void restoreMark(LivingEntity target) {
        if (target.isAlive() && !target.hasEffect(ModEffects.HIRO_INCORRECT) && markOwner(target).isPresent()) {
            target.addEffect(new MobEffectInstance(ModEffects.HIRO_INCORRECT,
                    MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
        }
    }

    static boolean releaseMark(LivingEntity target, UUID owner) {
        if (markOwner(target).filter(owner::equals).isEmpty()) return false;
        target.setData(ModAttachments.HIRO_MARK_OWNER.get(), Optional.empty());
        return true;
    }

    public static boolean hasMark(LivingEntity target) {
        return markOwner(target).isPresent();
    }

    public static LivingEntity markedTarget(Mob mob) {
        return markOwner(mob).map(owner -> lockedTarget(mob, owner)).orElse(null);
    }

    static Optional<UUID> markOwner(LivingEntity target) {
        return target.getData(ModAttachments.HIRO_MARK_OWNER.get());
    }

    public static boolean isMarkLocked(LivingEntity target, MobEffectInstance removed) {
        return target.isAlive() && removed != null && removed.getEffect().equals(ModEffects.HIRO_INCORRECT)
                && markOwner(target).isPresent();
    }

    public static float markedDamageBonus(LivingEntity attacker, LivingEntity target) {
        if (attacker == null || !markOwner(target).filter(attacker.getUUID()::equals).isPresent()) return 0.0F;
        return isEquipped(attacker) ? INCORRECT_DAMAGE_BONUS : 0.0F;
    }

    private static LivingEntity lockedTarget(Mob mob, UUID owner) {
        if (!(mob.level() instanceof ServerLevel level)) return null;
        LivingEntity target = level.getServer().getPlayerList().getPlayer(owner);
        if (target == null && level.getEntity(owner) instanceof LivingEntity living) {
            target = living;
        }
        return target != null && target.level() == mob.level() && target.isAlive()
                && !target.isSpectator() && !NancyLuSignItem.isHidden(target) ? target : null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) return;
        markOwner(mob).ifPresent(owner -> event.setNewAboutToBeSetTarget(lockedTarget(mob, owner)));
    }

    /** Some hostile AI also stores the attack target in its brain. */
    public static void enforceMarkedTarget(Mob mob) {
        UUID owner = markOwner(mob).orElse(null);
        if (owner == null || !(mob.level() instanceof ServerLevel)) return;
        LivingEntity target = lockedTarget(mob, owner);
        if (mob.getTarget() != target) mob.setTarget(target);
        var brain = mob.getBrain();
        if (brain.checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)
                && brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) != target) {
            if (target == null) brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            else brain.setMemory(MemoryModuleType.ATTACK_TARGET, target);
        }
        if (brain.checkMemory(MemoryModuleType.ANGRY_AT, MemoryStatus.REGISTERED)) {
            Optional<UUID> anger = target == null ? Optional.empty() : Optional.of(target.getUUID());
            if (!anger.equals(brain.getMemory(MemoryModuleType.ANGRY_AT))) {
                if (anger.isPresent()) brain.setMemory(MemoryModuleType.ANGRY_AT, anger.get());
                else brain.eraseMemory(MemoryModuleType.ANGRY_AT);
            }
        }
    }

    public static boolean isStealthed(Player player) {
        return isStealthed((LivingEntity) player);
    }

    public static boolean isStealthed(LivingEntity holder) {
        return holder != null && holder.hasEffect(ModEffects.HIRO_STEALTH);
    }

    public static void breakStealth(Entity attacker) {
        if (attacker instanceof LivingEntity living && !living.level().isClientSide() && isStealthed(living)) {
            if (NancyLuSignItem.isEquipped(living) && ModAttachments.getNancyLuHiddenUntil(living) > 0) return;
            PlayerEffectProtection.removeNow(living, ModEffects.HIRO_STEALTH);
        }
    }
}
