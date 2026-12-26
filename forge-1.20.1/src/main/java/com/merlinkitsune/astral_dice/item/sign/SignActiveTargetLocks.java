package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import java.util.WeakHashMap;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import net.minecraft.server.MinecraftServer;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.UUID;

/** 以目标身上的本次施放效果为权威，包括首次有效攻击前的无限时长。 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public final class SignActiveTargetLocks {
    static final String JILL = "astral_dice:jill_sign";
    private static final List<String> TARGET_SIGNS = List.of(ZhaoSignItem.SIGN_ID, TeruSignItem.SIGN_ID, JILL);
    // 只记录计时器校正实际移除过的效果。玩家 tick 在校正完成后立即核对。
    private static final Map<Player, Set<String>> TIMER_CORRECTIONS = new WeakHashMap<>();

    private SignActiveTargetLocks() {
    }

    static boolean tracks(String signId) {
        return TARGET_SIGNS.contains(signId);
    }

    static void begin(Player caster, LivingEntity target, String signId) {
        begin((LivingEntity) caster, target, signId);
    }

    static void begin(LivingEntity caster, LivingEntity target, String signId) {
        var server = serverOf(caster);
        if (server == null) return;
        var storage = SignActiveTargetStorage.get(server);
        storage.state.begin(caster.getUUID(), target.getUUID(), signId, caster.level().getGameTime());
        storage.setDirty();
    }

    static boolean isActive(Player caster, String signId) {
        return isActive((LivingEntity) caster, signId);
    }

    static boolean isActive(LivingEntity caster, String signId) {
        var server = serverOf(caster);
        if (server == null) return false;
        var cast = SignActiveTargetStorage.get(server).state.get(caster.getUUID());
        if (cast == null || !cast.signId().equals(signId) || !cast.active()) return false;

        LivingEntity target = findTarget(caster, cast.target());
        // 区块卸载时状态随实体保存，效果仍由目标的计时器决定。
        return target == null || (target.isAlive() && hasEffect(target, signId) && isTargetEffectEnabled(target, signId));
    }

    static int actorLockTicks(LivingEntity caster, String signId) {
        var server = serverOf(caster);
        if (server == null) return 0;
        var storage = SignActiveTargetStorage.find(server);
        if (storage == null) return 0;
        var cast = storage.state.get(caster.getUUID());
        if (cast == null || !cast.signId().equals(signId) || !cast.active()) return 0;
        LivingEntity target = findTarget(caster, cast.target());
        if (target == null) return 1;
        if (!target.isAlive() || !isTargetEffectEnabled(target, signId)) return 0;
        MobEffectInstance effect = targetEffect(target, signId);
        if (effect == null) return 0;
        if (effect.isInfiniteDuration()) return 1;
        return Math.max(0, effect.getDuration());
    }

    static UUID activeTargetId(LivingEntity caster, String signId) {
        var server = serverOf(caster);
        if (server == null) return null;
        var storage = SignActiveTargetStorage.find(server);
        if (storage == null) return null;
        var cast = storage.state.get(caster.getUUID());
        return cast != null && cast.active() && cast.signId().equals(signId) ? cast.target() : null;
    }

    static boolean hasOtherActiveCast(LivingEntity caster, String signId) {
        var server = serverOf(caster);
        if (server == null) return false;
        var storage = SignActiveTargetStorage.find(server);
        if (storage == null) return false;
        var cast = storage.state.get(caster.getUUID());
        return cast != null && cast.active() && !cast.signId().equals(signId) && isActive(caster, cast.signId());
    }

    static long consumeEndTime(Player caster, String signId, long now) {
        return consumeEndTime((LivingEntity) caster, signId, now);
    }

    static long consumeEndTime(LivingEntity caster, String signId, long now) {
        var server = serverOf(caster);
        if (server == null) return now;
        var storage = SignActiveTargetStorage.find(server);
        if (storage == null) return now;
        var existing = storage.state.get(caster.getUUID());
        if (existing == null || !existing.signId().equals(signId)) return now;
        var cast = storage.state.remove(caster.getUUID());
        storage.setDirty();
        if (cast.active()) {
            LivingEntity target = findTarget(caster, cast.target());
            if (target != null) clearCompletedEffect(target, cast.signId());
        }
        return !cast.active() ? Math.min(cast.endedAt(), now) : now;
    }

    /** 仅结束该目标上的这类效果，每个施法者分别结算自己的冷却。 */
    static void endEffect(LivingEntity target, String signId) {
        var server = serverOf(target);
        if (server == null) return;
        var storage = SignActiveTargetStorage.find(server);
        if (storage == null || !storage.state.end(target.getUUID(), signId, target.level().getGameTime())) return;
        storage.setDirty();
        clearCompletedEffect(target, signId);
    }

    private static void clearCompletedEffect(LivingEntity target, String signId) {
        if (target instanceof Player player) {
            String effectId = switch (signId) {
                case ZhaoSignItem.SIGN_ID -> "astral_dice:zhao_blessing";
                case TeruSignItem.SIGN_ID -> "astral_dice:teru_descent";
                case JILL -> "astral_dice:jill_mixed";
                default -> null;
            };
            if (effectId != null) {
                EffectTimerGuard.forget(player, effectId);
                PlayerEffectProtection.forget(player, effectId);
            }
        }
        if (JILL.equals(signId)) JillSignItem.clearMixedModifiers(target);
    }

    static boolean hasActiveCast(LivingEntity target, String signId) {
        var server = serverOf(target);
        if (server == null) return false;
        var storage = SignActiveTargetStorage.find(server);
        return storage != null && storage.state.hasActiveCast(target.getUUID(), signId);
    }

    static boolean ownsActiveCast(Player caster, LivingEntity target, String signId) {
        return ownsActiveCast((LivingEntity) caster, target, signId);
    }

    static boolean ownsActiveCast(LivingEntity caster, LivingEntity target, String signId) {
        var storage = SignActiveTargetStorage.find(serverOf(caster));
        if (storage == null) return false;
        var cast = storage.state.get(caster.getUUID());
        return cast != null && cast.active() && cast.signId().equals(signId) && cast.target().equals(target.getUUID());
    }

    /** 已发给他人的效果独立计时，自用效果仍要求佩戴骰子。 */
    static boolean isTargetEffectEnabled(LivingEntity target, String signId) {
        var server = serverOf(target);
        if (server == null) return false;
        var storage = SignActiveTargetStorage.find(server);
        if (storage == null) return false;
        UUID casterId = storage.state.activeCaster(target.getUUID(), signId);
        if (casterId == null) return false;
        if (!casterId.equals(target.getUUID())) return true;
        return CurioSlotUtil.hasDiceEquipped(target);
    }

    static void endCastsOnDiceRemoval(Player caster) {
        endCastsOnDiceRemoval((LivingEntity) caster);
    }

    static void endCastsOnDiceRemoval(LivingEntity caster) {
        var storage = SignActiveTargetStorage.find(serverOf(caster));
        if (storage == null) return;
        var cast = storage.state.get(caster.getUUID());
        if (cast == null || !cast.active()) return;
        if (!cast.target().equals(caster.getUUID())) return;
        storage.state.end(cast.target(), cast.signId(), caster.level().getGameTime());
        storage.setDirty();

        LivingEntity target = findTarget(caster, cast.target());
        if (target == null) return;
        clearCompletedEffect(target, cast.signId());
        switch (cast.signId()) {
            case ZhaoSignItem.SIGN_ID -> ZhaoSignItem.endBlessing(target);
            case TeruSignItem.SIGN_ID -> TeruSignItem.endDescent(target);
            case JILL -> ModEffectRemoval.remove(target, ModEffects.JILL_MIXED.get());
            default -> { }
        }
    }

    private static MobEffectInstance targetEffect(LivingEntity target, String signId) {
        return switch (signId) {
            case ZhaoSignItem.SIGN_ID -> target.getEffect(ModEffects.ZHAO_BLESSING.get());
            case TeruSignItem.SIGN_ID -> target.getEffect(ModEffects.TERU_DESCENT.get());
            case JILL -> target.getEffect(ModEffects.JILL_MIXED.get());
            default -> null;
        };
    }

    private static boolean hasEffect(LivingEntity target, String signId) {
        MobEffectInstance effect = targetEffect(target, signId);
        return effect != null && (effect.isInfiniteDuration() || effect.getDuration() > 0);
    }

    private static MinecraftServer serverOf(LivingEntity entity) {
        return entity.level() instanceof ServerLevel level ? level.getServer() : null;
    }

    static LivingEntity findTarget(LivingEntity caster, UUID targetId) {
        if (caster.getUUID().equals(targetId)) return caster;
        var server = ((ServerLevel) caster.level()).getServer();
        var player = server.getPlayerList().getPlayer(targetId);
        if (player != null) return player;
        if (caster.level() instanceof ServerLevel current && current.getEntity(targetId) instanceof LivingEntity living) {
            return living;
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (level != caster.level() && level.getEntity(targetId) instanceof LivingEntity living) return living;
        }
        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectAdded(MobEffectEvent.Added event) {
        var effect = event.getEffectInstance();
        if (effect != null && effect.getEffect().equals(ModEffects.control(SignControls.Kind.SLOW))
                && SignControls.replacesActive(event.getEntity(), effect)) {
            SignControls.changed(event.getEntity(), effect);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        SignControls.changed(event.getEntity(), event.getEffectInstance());
        String signId = signIdForEffect(event.getEffectInstance());
        if (signId != null) endEffect(event.getEntity(), signId);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.isCanceled()) return;
        var effect = event.getEffectInstance();
        SignControls.changed(event.getEntity(), effect);
        String signId = signIdForEffect(effect);
        if (signId == null) return;
        LivingEntity target = event.getEntity();
        // 首次有效攻击会在同一调用内把白泽赐福或降神从无限时长切换成有限时长。
        boolean startingTimer = ModEffectRemoval.isInternal() && effect.isInfiniteDuration()
                && ((ZhaoSignItem.SIGN_ID.equals(signId) && ModAttachments.isZhaoBlessingTimerStarted(target))
                || (TeruSignItem.SIGN_ID.equals(signId) && ModAttachments.isTeruDescentTimerStarted(target)));
        if (startingTimer) return;
        if (EffectTimerGuard.isForcedRemoval()) {
            if (target instanceof Player player && hasActiveCast(player, signId)) {
                TIMER_CORRECTIONS.computeIfAbsent(player, ignored -> new HashSet<>()).add(signId);
            }
            return;
        }
        endEffect(target, signId);
    }

    /** 在计时器校正返回后收尾，效果重施与施法者的锁定 tick 之间无需排队。 */
    public static void finishEffectCorrections(Player target) {
        Set<String> corrected = TIMER_CORRECTIONS.remove(target);
        if (corrected == null) return;
        for (String signId : corrected) {
            if (hasEffect(target, signId)) continue;
            switch (signId) {
                case ZhaoSignItem.SIGN_ID -> ZhaoSignItem.endBlessing(target);
                case TeruSignItem.SIGN_ID -> TeruSignItem.endDescent(target);
                case JILL -> endEffect(target, JILL);
            }
        }
    }

    static String signIdForEffect(MobEffectInstance effect) {
        if (effect == null) return null;
        var type = effect.getEffect();
        if (type == ModEffects.ZHAO_BLESSING.get()) return ZhaoSignItem.SIGN_ID;
        if (type == ModEffects.TERU_DESCENT.get()) return TeruSignItem.SIGN_ID;
        if (type == ModEffects.JILL_MIXED.get()) return JILL;
        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        endTargetCasts(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTargetLoaded(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity target)) return;
        SignControls.loaded(target);
        if (target instanceof Player) return;
        // An unloaded target's effect is saved with the entity. Its cast can end while the entity is absent.
        if (target.hasEffect(ModEffects.ZHAO_BLESSING.get())) {
            if (!hasActiveCast(target, ZhaoSignItem.SIGN_ID)) {
                ZhaoSignItem.endBlessing(target);
            } else {
                ZhaoSignItem.trackEntityBlessing(target);
            }
        }
        if (target.hasEffect(ModEffects.TERU_DESCENT.get())) {
            if (!hasActiveCast(target, TeruSignItem.SIGN_ID)) {
                TeruSignItem.endDescent(target);
            } else {
                TeruSignItem.trackEntityDescent(target);
            }
        }
        if (com.merlinkitsune.astral_dice.item.MaidHealing.isMaid(target) && !target.hasEffect(ModEffects.JILL_MIXED.get())) {
            JillSignItem.clearMixedModifiers(target);
        } else if (target.hasEffect(ModEffects.JILL_MIXED.get()) && !hasActiveCast(target, JILL)) {
            PlayerEffectProtection.removeNow(target, ModEffects.JILL_MIXED.get());
            JillSignItem.clearMixedModifiers(target);
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof LivingEntity living) {
            var reason = living.getRemovalReason();
            if (reason != null && reason.shouldDestroy()) {
                endTargetCasts(living);
                SignChoiceSessions.clear(living.getUUID());
            }
        }
    }

    private static void endTargetCasts(LivingEntity target) {
        SignControls.forget(target);
        for (String signId : TARGET_SIGNS) endEffect(target, signId);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player target = event.getEntity();
        if (hasActiveCast(target, ZhaoSignItem.SIGN_ID)) ZhaoSignItem.endBlessing(target);
        if (hasActiveCast(target, TeruSignItem.SIGN_ID)) TeruSignItem.endDescent(target);
        if (hasActiveCast(target, JILL)) {
            endEffect(target, JILL);
            PlayerEffectProtection.removeNow(target, ModEffects.JILL_MIXED.get());
        }
    }
}
