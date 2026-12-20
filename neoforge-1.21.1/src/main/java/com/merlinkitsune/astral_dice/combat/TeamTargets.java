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
        return !(other instanceof Player player && player.isSpectator()) && PartyRelations.isSameTeam(viewer, other);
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

    /**
     * Keep vanilla player protections for an online owner, even across dimensions.
     * Without a live owner only a declared enemy companion can pass on a PvP level.
     */
    public static boolean mayHarmPrincipal(Player caster, LivingEntity target, UUID principal) {
        if (!(caster.level() instanceof ServerLevel level) || PartyRelations.isSameTeam(caster, target)) return false;
        Player owner = level.getServer().getPlayerList().getPlayer(principal);
        if (owner != null) return !owner.isSpectator() && caster.canHarmPlayer(owner);
        if (target instanceof Player || !level.getServer().isPvpAllowed()
                || !Boolean.TRUE.equals(PartyRelations.playerHostility(caster, target))) return false;
        var vanilla = caster.getTeam();
        if (vanilla == null || vanilla.isAllowFriendlyFire()) return true;
        // Vanilla keeps scoreboard membership by player name after logout. No profile lookup.
        return PartyApi.find(level.getServer()).map(api -> {
            String name = api.memberName(principal);
            return !vanilla.isAlliedTo(level.getScoreboard().getPlayersTeam(name));
        }).orElse(false);
    }

    /** Taunts exclude players while retaining PvP protections for their companions. */
    public static boolean canTauntMob(Player caster, LivingEntity target) {
        if (target instanceof Player || !target.isAlive() || !isHostileTo(caster, target)) return false;
        UUID owner = PartyRelations.principalId(target);
        return owner == null || mayHarmPrincipal(caster, target, owner);
    }

    /** 敌对目标须从观察者所在的队伍判断。 */
    public static boolean isHostileTo(Player viewer, Entity target) {
        if (target == null) return false;
        if (isFriendly(viewer, target)) return false;
        return PartyRelations.isHostileTo(viewer, target);
    }
}
