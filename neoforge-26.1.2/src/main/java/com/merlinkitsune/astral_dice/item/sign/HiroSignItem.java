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
        return SignEquipCheck.isEquipped(player, ModItems.HIRO_SIGN.get());
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof ServerPlayer player)) return;
        if (EmaSignItem.beginTeammateEquip(player)) addStartOver(player, EmaSignItem.HIRO_INITIAL_LAYERS);
        mirrorStartOver(player);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        EmaSignItem.endTeammateEquip(player);
        ModEffectRemoval.remove(player, ModEffects.HIRO_START_OVER);
        super.clearSignData(player, stack);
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

    private static boolean canTarget(Player player, LivingEntity target) {
        return target.isAlive() && !target.isSpectator() && player.level() == target.level()
                && TeamTargets.isHostileTo(player, target);
    }

    private static void strike(ServerLevel level, ServerPlayer player, LivingEntity target, int hit) {
        if (!player.isAlive() || player.isRemoved() || player.level() != level
                || !isEquipped(player) || !canTarget(player, target)) return;
        float hp = target.getHealth() + target.getAbsorptionAmount();
        target.hurtServer(level, ModDamageTypes.skillDamage(level, player), JUDGMENT_DAMAGE);
        if (target.getHealth() + target.getAbsorptionAmount() < hp) TrialGoals.judgment(player, target);
        if (hit + 1 < JUDGMENT_HITS) {
            EventCardService.schedule(level, HIT_SPACING_TICKS, current -> strike(current, player, target, hit + 1));
        } else if (target.isAlive() && markOwner(target).isPresent()) {
            var landing = SkillTeleport.findLanding(level, player, target, SAFE_LANDING_RADIUS);
            if (landing != null && SkillTeleport.move(player, level, landing, true)
                    && markOwner(target).filter(player.getUUID()::equals).isPresent())
                Attempt.begin(player, "chase").target = target.getUUID();
        }
    }

    public static int startOver(Player player) {
        return Math.max(0, Math.min(MAX_START_OVER, player.getData(ModAttachments.HIRO_START_OVER.get())));
    }

    private static void addStartOver(Player player, int amount) {
        player.setData(ModAttachments.HIRO_START_OVER.get(), Math.max(0, Math.min(MAX_START_OVER, startOver(player) + amount)));
        if (isEquipped(player)) mirrorStartOver(player);
    }

    private static void mirrorStartOver(Player player) {
        int count = startOver(player);
        MobEffectInstance current = player.getEffect(ModEffects.HIRO_START_OVER);
        if (current != null) {
            if (current.getAmplifier() + 1 == count) return;
            ModEffectRemoval.remove(player, ModEffects.HIRO_START_OVER);
        }
        if (count > 0) player.addEffect(new MobEffectInstance(ModEffects.HIRO_START_OVER,
                MobEffectInstance.INFINITE_DURATION, count - 1, false, false, true));
    }

    public static int revivalBonus(Player player) {
        return Math.max(0, Math.min(MAX_REVIVAL_BONUS, player.getData(ModAttachments.HIRO_GROWTH.get())));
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
            if (VitaminPillChipItem.wouldDiscardCreativeCard(player, card)) {
                player.drop(card, false);
            } else {
                Attempt.begin(player, "revival").source = teammate.getUUID();
                VitaminPillChipItem.giveCard(teammate, player, card);
                Attempt.take(player, "revival");
            }
        }
    }

    public static void onHealthDamage(LivingEntity victim, DamageSource source) {
        if (!(victim instanceof ServerPlayer player) || !(source.getEntity() instanceof LivingEntity attacker)
                || !canTarget(player, attacker) || !isEquipped(player)) return;
        mark(player, attacker);
    }

    private static void mark(ServerPlayer owner, LivingEntity target) {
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

    public static ServerPlayer markedTarget(Mob mob) {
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
        if (!(attacker instanceof Player player)
                || !markOwner(target).filter(player.getUUID()::equals).isPresent()) return 0.0F;
        return isEquipped(player) ? INCORRECT_DAMAGE_BONUS : 0.0F;
    }

    private static ServerPlayer lockedTarget(Mob mob, UUID owner) {
        if (!(mob.level() instanceof ServerLevel level)) return null;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        return player != null && player.level() == mob.level() && player.isAlive()
                && !player.isSpectator() && !NancyLuSignItem.isHidden(player) ? player : null;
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
        ServerPlayer target = lockedTarget(mob, owner);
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
        return player != null && player.hasEffect(ModEffects.HIRO_STEALTH);
    }

    public static void breakStealth(Entity attacker) {
        if (attacker instanceof ServerPlayer player && isStealthed(player)) {
            PlayerEffectProtection.removeNow(player, ModEffects.HIRO_STEALTH);
        }
    }
}
