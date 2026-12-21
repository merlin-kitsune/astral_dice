package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.starengine.api.party.PartyApi;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

/** 队伍目标包含已登记随从，关系与其持骰、技能和个人数据分别判定。 */
public final class TeamTargets {

    private TeamTargets() {
    }

    /** 是否为自己、同队玩家或双方的已登记随从。 */
    public static boolean isFriendly(Player viewer, Entity other) {
        return isFriendly((LivingEntity) viewer, other);
    }

    public static boolean isFriendly(LivingEntity viewer, Entity other) {
        return !(other instanceof Player player && player.isSpectator()) && PartyRelations.isSameTeam(viewer, other);
    }

    /** 其他同队在线非旁观玩家（非玩家随从返回其在线主人及同队玩家）。 */
    public static List<Player> collectTeamPlayers(LivingEntity actor) {
        if (actor == null || !(actor.level() instanceof ServerLevel level)) return List.of();
        if (actor instanceof Player player) return PartyRelations.collectTeamPlayers(player);
        List<Player> party = new ArrayList<>();
        for (Player candidate : level.getServer().getPlayerList().getPlayers()) {
            if (!candidate.isSpectator() && PartyRelations.isSameTeam(actor, candidate)) {
                party.add(candidate);
            }
        }
        return party;
    }

    /** 本人、其他在线队友及各自附近的已注册随从。 */
    public static List<LivingEntity> collectFriendlyLiving(Player player, double radius) {
        LinkedHashMap<UUID, LivingEntity> result = new LinkedHashMap<>();
        if (player == null || player.level().isClientSide()) return List.of();
        result.put(player.getUUID(), player);
        if (PartyRelations.hasTeam(player)) {
            for (Player teammate : PartyRelations.collectTeamPlayers(player)) {
                if (teammate != null && teammate.isAlive()) {
                    result.putIfAbsent(teammate.getUUID(), teammate);
                }
            }
        }
        List<Player> anchors = new ArrayList<>();
        for (LivingEntity entity : result.values()) {
            if (entity instanceof Player anchor) anchors.add(anchor);
        }
        for (Player anchor : anchors) {
            for (LivingEntity ally : RadiusTargets.find(anchor.level(), LivingEntity.class, anchor.position(), radius,
                    entity -> entity != anchor && entity.isAlive() && isFriendly(anchor, entity))) {
                result.putIfAbsent(ally.getUUID(), ally);
            }
        }
        return new ArrayList<>(result.values());
    }

    /** A declared rivalry survives logout or respawn. Never infer permission from a missing owner. */
    public static boolean companionMayHarm(LivingEntity actor, LivingEntity target, UUID principal) {
        if (!(actor.level() instanceof ServerLevel level) || !level.getServer().isPvpAllowed()
                || target.isSpectator() || PartyRelations.isSameTeam(actor, target)) return false;
        UUID source = PartyApi.companionOwner(actor).orElse(null);
        if (source == null) return false;
        var players = level.getServer().getPlayerList();
        Player caster = players.getPlayer(source);
        if (caster != null && caster.isSpectator()) return false;
        if (caster != null && caster.isAlive() && !caster.isRemoved()) return mayHarmPrincipal(caster, target, principal);

        return declaredRival(level, source, caster, principal, players.getPlayer(principal));
    }

    /** Either missing owner limits the fight to declared enemies. Vanilla protection still applies. */
    public static boolean mayHarmPrincipal(Player caster, LivingEntity target, UUID principal) {
        if (!(caster.level() instanceof ServerLevel level) || !level.getServer().isPvpAllowed()
                || caster.isSpectator() || target.isSpectator() || PartyRelations.isSameTeam(caster, target)) return false;
        Player owner = level.getServer().getPlayerList().getPlayer(principal);
        if (owner != null && owner.isAlive() && !owner.isRemoved())
            return !owner.isSpectator() && caster.canHarmPlayer(owner);
        return !(target instanceof Player) && declaredRival(level, caster.getUUID(), caster, principal, owner);
    }

    private static boolean declaredRival(ServerLevel level, UUID source, Player caster, UUID principal, Player victim) {
        if (victim != null && victim.isSpectator()) return false;
        return PartyApi.find(level.getServer()).map(api -> {
            var scoreboard = level.getScoreboard();
            var team = caster == null ? scoreboard.getPlayersTeam(api.memberName(source)) : caster.getTeam();
            var other = victim == null ? scoreboard.getPlayersTeam(api.memberName(principal)) : victim.getTeam();
            return permittedWithoutOwner(api.relation(source, principal), team == null || team.isAllowFriendlyFire(),
                    team != null && team.isAlliedTo(other));
        }).orElse(false);
    }

    static boolean permittedWithoutOwner(PartyApi.Relation relation, boolean friendlyFire, boolean vanillaAllies) {
        return relation == PartyApi.Relation.DECLARED && (friendlyFire || !vanillaAllies);
    }

    /** Taunts exclude players while retaining PvP protections for their companions. */
    public static boolean canTauntMob(Player caster, LivingEntity target) {
        return canTauntMob((LivingEntity) caster, target);
    }

    public static boolean canTauntMob(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || target instanceof Player || !target.isAlive()
                || !isHostileTo(caster, target)) return false;
        UUID owner = PartyRelations.principalId(target);
        if (owner == null) return true;
        return caster instanceof Player player
                ? mayHarmPrincipal(player, target, owner)
                : companionMayHarm(caster, target, owner);
    }

    /** 敌对目标须从观察者所在的队伍判断。 */
    public static boolean isHostileTo(Player viewer, Entity target) {
        return isHostileTo((LivingEntity) viewer, target);
    }

    public static boolean isHostileTo(LivingEntity viewer, Entity target) {
        if (viewer == null || target == null) return false;
        if (isFriendly(viewer, target)) return false;
        return PartyRelations.isHostileTo(viewer, target);
    }
}
