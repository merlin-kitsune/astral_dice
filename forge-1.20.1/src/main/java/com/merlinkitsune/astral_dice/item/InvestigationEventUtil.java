package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ConcealmentEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.AstralEventDispatcher;
import com.merlinkitsune.astral_dice.event.AstralEventIds;
import com.merlinkitsune.astral_dice.event.GlobalEventAudience;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;
import java.util.UUID;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/** 调查目标的击杀归属和隐匿调查各阶段的效果。 */
@Mod.EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class InvestigationEventUtil {
    private InvestigationEventUtil() {
    }

    /** 隐匿调查各阶段持续 1:00。 */
    public static final int CONCEALMENT_TICKS = 1200;

    private static void triggerByKill(Player killer, Player applier) {
        if (applier == null || killer == null) return;
        AstralEventDispatcher.trigger(killer, applier, AstralEventIds.INVESTIGATION_STAGE,
                AstralEventTrigger.INVESTIGATION_KILL);
    }

    public static void applyStage(ServerLevel level, Player triggerer, Player target,
                                  AstralEvent event, AstralEventTrigger source, int stage) {
        int duration = event.defaultDurationTicks();
        int concealmentAmp;
        double markRadius;
        int markStacks;
        if (stage <= 1) {
            concealmentAmp = 0;
            markRadius = 0.0D;
            markStacks = 0;
        } else if (stage == 2) {
            concealmentAmp = 1;
            markRadius = 6.0D;
            markStacks = 1;
        } else if (stage == 3) {
            concealmentAmp = 1;
            markRadius = 12.0D;
            markStacks = 2;
        } else {
            concealmentAmp = 2;
            markRadius = 16.0D;
            markStacks = 3;
        }
        ConcealmentEffect.apply(target, duration, concealmentAmp);
        target.addEffect(new MobEffectInstance(ModEffects.INVESTIGATION_BONUS.get(), duration, Math.max(0, Math.min(3, stage - 1)), false, false, true));
        if (markStacks > 0 && markRadius > 0.0D) {
            for (LivingEntity hostile : RadiusTargets.find(level, LivingEntity.class, target.position(), markRadius,
                    e -> e != target && e.isAlive() && !e.isSpectator() && PartyRelations.isHostileTo(target, e))) {
                for (int i = 0; i < markStacks; i++) {
                    MarkManager.apply(hostile);
                }
            }
        }
        if (source == AstralEventTrigger.INVESTIGATION_KILL && target == triggerer) {
            sendInvestigationActionBar(target);
        }
    }

    private static void sendInvestigationActionBar(Player player) {
        if (player instanceof ServerPlayer sp) {
            ChatNotices.send(sp, "msg.astral_dice.investigation_event_triggered");
        }
    }

    private static Player resolveKillTriggerer(ServerLevel level, Entity entity) {
        if (entity instanceof Player player) return player;
        if (entity instanceof LivingEntity living) {
            ServerPlayer companionOwner = com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.owner(living);
            if (companionOwner != null) return GlobalEventAudience.findEligible(level, companionOwner.getUUID());
            if (MaidHealing.isMaid(living) && entity instanceof OwnableEntity ownable) {
                UUID ownerId = ownable.getOwnerUUID();
                return ownerId != null ? GlobalEventAudience.findEligible(level, ownerId) : null;
            }
        }
        return null;
    }

    private static boolean isMaidKill(Entity entity) {
        return entity instanceof LivingEntity living
                && (com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(living)
                        || (MaidHealing.isMaid(living) && entity instanceof OwnableEntity));
    }

    private static LivingEntity resolveLiving(ServerLevel level, UUID id) {
        if (level == null || id == null) return null;
        if (level.getEntity(id) instanceof LivingEntity living) return living;
        for (ServerLevel world : level.getServer().getAllLevels()) {
            if (world != level && world.getEntity(id) instanceof LivingEntity living) return living;
        }
        return null;
    }

    private static void applyStageToLiving(LivingEntity target, int stage, int duration) {
        if (target == null || !target.isAlive() || !(target.level() instanceof ServerLevel level)) return;
        int concealmentAmp;
        double markRadius;
        int markStacks;
        if (stage <= 1) {
            concealmentAmp = 0;
            markRadius = 0.0D;
            markStacks = 0;
        } else if (stage == 2) {
            concealmentAmp = 1;
            markRadius = 6.0D;
            markStacks = 1;
        } else if (stage == 3) {
            concealmentAmp = 1;
            markRadius = 12.0D;
            markStacks = 2;
        } else {
            concealmentAmp = 2;
            markRadius = 16.0D;
            markStacks = 3;
        }
        ConcealmentEffect.apply(target, duration, concealmentAmp);
        target.addEffect(new MobEffectInstance(ModEffects.INVESTIGATION_BONUS.get(),
                duration, Math.max(0, Math.min(3, stage - 1)), false, false, true));
        if (markStacks > 0 && markRadius > 0.0D) {
            for (LivingEntity hostile : RadiusTargets.find(level, LivingEntity.class, target.position(), markRadius,
                    e -> e != target && e.isAlive() && !e.isSpectator() && PartyRelations.isHostileTo(target, e))) {
                for (int i = 0; i < markStacks; i++) {
                    MarkManager.apply(hostile);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onUndercoverInvestigationKill(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) return;
        if (!target.hasEffect(ModEffects.UNDERCOVER_INVESTIGATION.get())) return;
        Entity sourceEntity = event.getSource().getEntity();
        Player killer = resolveKillTriggerer(level, sourceEntity);
        boolean maidKill = isMaidKill(sourceEntity);
        if (killer == null && !maidKill) return;
        Optional<UUID> source = ModAttachments.getUndercoverSource(target);
        if (source.isEmpty()) return;
        Player applier = level.getServer().getPlayerList().getPlayer(source.get());
        if (applier != null) {
            if (!SignEquipCheck.isEquipped(applier, ModItems.BONNIE_SIGN.get())) return;
            // 女仆击杀但主人不在线时，由在线的施加者单独触发（不拉入离线主人）。
            triggerByKill(killer != null ? killer : applier, applier);
            ModAttachments.setUndercoverSource(target, Optional.empty());
            return;
        }
        LivingEntity applierEntity = resolveLiving(level, source.get());
        if (applierEntity == null || !applierEntity.isAlive()
                || !SignEquipCheck.isEquipped(applierEntity, ModItems.BONNIE_SIGN.get())) return;
        int stage = ModAttachments.getInvestigationStage(applierEntity);
        int next = stage >= 4 ? 1 : stage + 1;
        ModAttachments.setInvestigationStage(applierEntity, next);
        applyStageToLiving(applierEntity, stage, CONCEALMENT_TICKS);
        if (sourceEntity instanceof LivingEntity killerLiving && killerLiving != applierEntity
                && killerLiving.isAlive() && PartyRelations.isSameTeam(applierEntity, killerLiving)) {
            applyStageToLiving(killerLiving, stage, CONCEALMENT_TICKS);
        }
        if (stage >= 4) {
            for (Player ally : com.merlinkitsune.astral_dice.combat.TeamTargets.collectTeamPlayers(applierEntity)) {
                if (ally != sourceEntity) applyStageToLiving(ally, stage, CONCEALMENT_TICKS);
            }
        }
        ModAttachments.setUndercoverSource(target, Optional.empty());
    }

    @SubscribeEvent
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.isCanceled()) return;
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() == null) return;
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (effect.getEffect() == ModEffects.UNDERCOVER_INVESTIGATION.get()) {
            ModAttachments.setUndercoverSource(entity, Optional.empty());
        } else if (effect.getEffect() == ModEffects.CONCEALMENT.get()) {
            ConcealmentEffect.clearAggroBroken(entity.getUUID());
        }
    }

    @SubscribeEvent
    public static void onConcealmentExpired(MobEffectEvent.Expired event) {
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() == null || effect.getEffect() != ModEffects.CONCEALMENT.get()) return;
        LivingEntity entity = event.getEntity();
        if (!entity.level().isClientSide()) ConcealmentEffect.clearAggroBroken(entity.getUUID());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            ConcealmentEffect.clearAggroBroken(event.getEntity());
        }
    }
}
