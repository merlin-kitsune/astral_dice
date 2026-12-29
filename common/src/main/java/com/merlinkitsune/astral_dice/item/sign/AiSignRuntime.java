package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.AiEffect;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.party.PartyManager;
import com.merlinkitsune.astral_dice.party.TokenWallet;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** One instance per server save. Casts and hit contexts never leak to another world. */
public final class AiSignRuntime {
    public static final int SUPPORT_RANGE = 32;
    final Outsourcing orders = new Outsourcing();
    final Permissions permits = new Permissions();
    final DragonSkill dragons = new DragonSkill();
    final GeminiSkill twins = new GeminiSkill();
    private final Set<LivingEntity> companions = Collections.newSetFromMap(new WeakHashMap<>());

    public static AiSignRuntime get(ServerPlayer p) { return PartyManager.ai(server(p)); }
    public static AiSignRuntime get(LivingEntity entity) { return PartyManager.ai(server(entity)); }
    static MinecraftServer server(ServerPlayer p) { return ((ServerLevel) p.level()).getServer(); }
    static MinecraftServer server(LivingEntity entity) { return ((ServerLevel) entity.level()).getServer(); }
    static boolean live(ServerPlayer p) {
        return p != null && p.isAlive() && !p.isSpectator() && server(p).getPlayerList().getPlayer(p.getUUID()) == p;
    }
    static boolean live(LivingEntity entity) {
        if (entity instanceof ServerPlayer p) return live(p);
        return ActorAuthority.live(entity);
    }
    static boolean active(ServerPlayer p, Item sign) {
        return live(p) && BaseSignItem.equippedSignStack(p).is(sign) && CurioSlotUtil.hasDiceEquipped(p);
    }
    static boolean active(LivingEntity entity, Item sign) {
        if (entity instanceof ServerPlayer p) return active(p, sign);
        return live(entity) && SignEquipCheck.isEquipped(entity, sign);
    }
    static boolean together(ServerPlayer p, ServerPlayer other) {
        return p == other || TeamTargets.isFriendly(p, other);
    }
    static boolean together(LivingEntity a, LivingEntity b) {
        return a == b || TeamTargets.isFriendly(a, b);
    }
    static boolean supports(ServerPlayer p, ServerPlayer other) {
        return live(other) && (together(p, other) || p.level() == other.level()
                && p.distanceToSqr(other) <= SUPPORT_RANGE * SUPPORT_RANGE && !TeamTargets.isHostileTo(p, other));
    }
    static boolean supports(LivingEntity a, LivingEntity b) {
        return live(b) && (together(a, b) || a.level() == b.level()
                && a.distanceToSqr(b) <= SUPPORT_RANGE * SUPPORT_RANGE && !TeamTargets.isHostileTo(a, b));
    }
    static List<ServerPlayer> online(ServerPlayer p) { return server(p).getPlayerList().getPlayers(); }
    static List<ServerPlayer> online(LivingEntity entity) { return server(entity).getPlayerList().getPlayers(); }
    static List<LivingEntity> trackedCompanions(LivingEntity context) {
        var set = get(context).companions;
        if (set.isEmpty()) return List.of();
        return new ArrayList<>(set);
    }
    static List<LivingEntity> activeAiAllies(LivingEntity caster) {
        List<LivingEntity> allies = new ArrayList<>();
        for (ServerPlayer other : online(caster)) {
            if (caster != other && live(other) && together(caster, other)
                    && TokenWallet.isAiSign(BaseSignItem.equippedSignStack(other))
                    && CurioSlotUtil.hasDiceEquipped(other)) {
                allies.add(other);
            }
        }
        for (LivingEntity other : trackedCompanions(caster)) {
            if (caster != other && live(other) && together(caster, other)
                    && PlayerLikeTargets.supports(other, PlayerLikeTargets.Capability.SIGNS)
                    && TokenWallet.isAiSign(BaseSignItem.equippedSignStack(other))
                    && CurioSlotUtil.hasDiceEquipped(other)) {
                allies.add(other);
            }
        }
        return allies;
    }
    static void coins(ServerPlayer player, int amount) {
        if (amount > 0) ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), amount));
    }
    static void coins(LivingEntity entity, int amount) {
        if (amount <= 0) return;
        if (entity instanceof ServerPlayer player) {
            coins(player, amount);
            return;
        }
        ServerPlayer owner = ActorAuthority.owner(entity);
        if (owner != null) {
            ResourceConversion.giveStarCoins(owner, amount);
        }
    }

    public static void trackCompanion(LivingEntity actor) {
        if (actor == null || actor instanceof Player || !(actor.level() instanceof ServerLevel)) return;
        if (TokenWallet.isAiSign(BaseSignItem.equippedSignStack(actor))) {
            get(actor).companions.add(actor);
            if (CurioSlotUtil.hasDiceEquipped(actor)) {
                TokenWallet.equipCompanion(actor);
            }
        }
    }

    public static void untrackCompanion(LivingEntity actor) {
        if (actor == null || actor instanceof Player || !(actor.level() instanceof ServerLevel)) return;
        get(actor).companions.remove(actor);
        TokenWallet.unequipCompanion(actor);
    }

    public static void resumeCompanion(LivingEntity actor) {
        if (actor == null || actor instanceof Player || !(actor.level() instanceof ServerLevel level)) return;
        trackCompanion(actor);
        UUID id = actor.getUUID();
        // EntityJoinLevelEvent can run before the entity is inserted into level storage, where ActorAuthority.live is false.
        com.merlinkitsune.astral_dice.event.EventCardService.schedule(level, 1, world -> {
            if (world.getEntity(id) instanceof LivingEntity current && ActorAuthority.live(current)) {
                resumeCompanionNow(current);
            }
        });
    }

    private static void resumeCompanionNow(LivingEntity actor) {
        AiSignRuntime runtime = get(actor);
        if (!runtime.orders.isAccepted(actor)) AiEffect.ORDER.clear(actor);
        if (!runtime.permits.hasGrant(actor)) {
            AiEffect.PERMIT.clear(actor);
            DiceCombatModifiers.setAttackPowerBonus(actor, "claude_permit", 0);
        }
        if (!runtime.twins.hasActive(actor)) AiEffect.TWINS.clear(actor);
        Outsourcing.restoreBonus(actor);
        DragonSkill.restore(actor);
        trackCompanion(actor);
    }

    public static void meleeHit(ServerPlayer p, LivingEntity victim, boolean battle) {
        meleeHit((LivingEntity) p, victim, battle);
    }

    public static void meleeHit(LivingEntity p, LivingEntity victim, boolean battle) {
        if (p == null || p.level().isClientSide()) return;
        Permissions.usedAttack(p);
        if (battle && Outsourcing.busy(p)
                && com.merlinkitsune.astral_dice.combat.DiceCombatEvents.isBlessingTarget(victim, p))
            Outsourcing.combatHit(p);
    }

    public static void login(ServerPlayer p) {
        // Clear obsolete bonuses before the first attack of an upgraded save.
        if (ModAttachments.getDeepseekBuffEnd(p) > 0) {
            ModAttachments.setDeepseekBuffEnd(p, 0);
            DiceCombatModifiers.setAttackPowerBonus(p, "deepseek_buff_attack", 0);
            DiceCombatModifiers.setDefenseArmorBonus(p, "deepseek_buff_armor", 0);
            SignAttributeUtil.remove(p, Attributes.MOVEMENT_SPEED, "deepseek_buff_speed");
        }
        AiEffect.OLD_FISHING.clear(p);
        AiEffect.ORDER.clear(p);
        AiEffect.PERMIT.clear(p);
        AiEffect.TWINS.clear(p);
        DiceCombatModifiers.setAttackPowerBonus(p, "claude_permit", 0);
        Outsourcing.restoreBonus(p);
        DragonSkill.restore(p);
    }

    public static void unequip(Player player) {
        unequip((LivingEntity) player);
    }

    public static void unequip(LivingEntity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel)) return;
        AiSignRuntime runtime = get(entity);
        runtime.orders.cancelIssued(entity);
        runtime.permits.unequip(entity);
        runtime.dragons.unequip(entity);
        runtime.twins.clear(entity);
        if (!(entity instanceof Player)) {
            runtime.companions.remove(entity);
            TokenWallet.unequipCompanion(entity);
        }
    }

    public static void unequipDeepseek(LivingEntity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel)) return;
        AiSignRuntime runtime = get(entity);
        runtime.orders.cancelIssued(entity);
        recheckTrackedCompanion(runtime, entity);
    }

    public static void unequipClaude(LivingEntity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel)) return;
        AiSignRuntime runtime = get(entity);
        runtime.permits.unequip(entity);
        recheckTrackedCompanion(runtime, entity);
    }

    public static void unequipGpt(LivingEntity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel)) return;
        AiSignRuntime runtime = get(entity);
        runtime.dragons.unequip(entity);
        recheckTrackedCompanion(runtime, entity);
    }

    public static void unequipGemini(LivingEntity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel)) return;
        AiSignRuntime runtime = get(entity);
        runtime.twins.clear(entity);
        recheckTrackedCompanion(runtime, entity);
    }

    private static void recheckTrackedCompanion(AiSignRuntime runtime, LivingEntity entity) {
        if (!(entity instanceof Player) && !TokenWallet.isAiSign(BaseSignItem.equippedSignStack(entity))) {
            runtime.companions.remove(entity);
            TokenWallet.unequipCompanion(entity);
        }
    }

    public void disconnected(ServerPlayer player) {
        orders.cancelPlayer(player);
        permits.cancelPlayer(player);
        dragons.disconnected(player);
        twins.clear(player);
    }

    public void tick(MinecraftServer server) {
        SignPlans.expire(server);
        long now = server.overworld().getGameTime();
        if (!companions.isEmpty()) {
            var it = companions.iterator();
            while (it.hasNext()) {
                LivingEntity actor = it.next();
                if (actor == null) {
                    it.remove();
                    continue;
                }
                if (actor.isRemoved()) {
                    Entity.RemovalReason reason = actor.getRemovalReason();
                    if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED || !actor.isAlive()) {
                        TokenWallet.unequipCompanion(actor);
                    }
                    it.remove();
                } else if (!actor.isAlive()) {
                    TokenWallet.unequipCompanion(actor);
                    it.remove();
                } else if (ActorAuthority.live(actor)) {
                    if (!TokenWallet.isAiSign(BaseSignItem.equippedSignStack(actor)) || !CurioSlotUtil.hasDiceEquipped(actor)) {
                        TokenWallet.unequipCompanion(actor);
                        it.remove();
                    } else {
                        TokenWallet.equipCompanion(actor);
                    }
                }
            }
        }
        orders.tick(now);
        permits.tick(now);
        dragons.tick(now);
        twins.tick(now);
    }
}
