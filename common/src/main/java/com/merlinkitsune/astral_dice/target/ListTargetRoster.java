package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.item.MaidHealing;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** A session keeps only identities, never chunk tickets or a client-supplied owner. */
final class ListTargetRoster {
    // Ending tracking is not necessarily a removal: HIDDEN -> TRACKED can resume
    // without a second join. Use weak keys for both levels and maids. The live
    // lookup below excludes removed, hidden and replaced instances immediately.
    private static final Map<ServerLevel, Set<LivingEntity>> LOADED = new WeakHashMap<>();

    static synchronized void joined(ServerLevel level, LivingEntity entity) {
        if (MaidHealing.isMaid(entity)) {
            LOADED.computeIfAbsent(level, ignored -> java.util.Collections.newSetFromMap(new WeakHashMap<>()))
                    .add(entity);
        }
    }

    private static synchronized List<LivingEntity> loaded(ServerLevel level) {
        var maids = LOADED.get(level);
        return maids == null ? List.of() : List.copyOf(maids);
    }

    private final Map<UUID, UUID> recipients = new HashMap<>();
    // A confirmation carries only the session token and target UUID. Never reuse an
    // already advertised UUID with another owner while an old click can still arrive.
    private final Map<UUID, UUID> advertisedOwners = new HashMap<>();
    private long nextRefresh;
    private boolean refreshQueued;

    void queueRefresh() {
        refreshQueued = true;
    }

    boolean refreshDue(ServerPlayer selector) {
        return refreshQueued && selector.level().getGameTime() >= nextRefresh;
    }

    private static boolean eligible(ServerPlayer selector, LivingEntity target, ListTargetRequest request) {
        if (!ActorAuthority.live(target) || (!request.includeSelf() && target == selector)) return false;
        if (request.scope() == ListTargetScope.TEAMMATES_ONLY && !PartyRelations.isSameTeam(selector, target))
            return false;
        return request.accepts(selector, target);
    }

    List<ListTargetEntry> collect(ServerPlayer selector, ListTargetRequest request) {
        var server = ((ServerLevel) selector.level()).getServer();
        nextRefresh = selector.level().getGameTime() + 5;
        recipients.clear();
        refreshQueued = false;
        var players = new ArrayList<>(server.getPlayerList().getPlayers());
        players.sort(Comparator.comparing((ServerPlayer p) -> p != selector)
                .thenComparing(p -> !PartyRelations.isSameTeam(selector, p))
                .thenComparing(p -> p.getName().getString(), String.CASE_INSENSITIVE_ORDER));
        Map<UUID, List<LivingEntity>> maids = new HashMap<>();
        if (request.includesMaids()) {
            for (ServerLevel level : server.getAllLevels()) {
                for (LivingEntity maid : loaded(level)) {
                    if (level.getEntity(maid.getUUID()) != maid || !PlayerLikeTargets.isPlayerLike(maid)) continue;
                    ServerPlayer owner = ActorAuthority.owner(maid);
                    if (owner != null && eligible(selector, maid, request))
                        maids.computeIfAbsent(owner.getUUID(), ignored -> new ArrayList<>()).add(maid);
                }
            }
        }
        var entries = new ArrayList<ListTargetEntry>();
        var eligiblePlayers = new HashSet<UUID>();
        for (ServerPlayer player : players)
            if (eligible(selector, player, request)) eligiblePlayers.add(player.getUUID());
        int spare = Math.max(0, ListTargetEntry.LIMIT - eligiblePlayers.size());
        for (ServerPlayer owner : players) {
            if (entries.size() >= ListTargetEntry.LIMIT) break;
            UUID ownerId = owner.getUUID();
            if (eligiblePlayers.contains(ownerId)) {
                entries.add(ListTargetEntry.of(owner, PartyRelations.isSameTeam(selector, owner)));
                recipients.put(ownerId, ownerId);
            }
            // Excluding the caster must not exclude their maids.
            var group = maids.get(ownerId);
            if (group == null) continue;
            group.sort(Comparator.comparing(LivingEntity::getUUID));
            for (LivingEntity maid : group) {
                if (spare == 0 || entries.size() >= ListTargetEntry.LIMIT) break;
                UUID firstOwner = advertisedOwners.putIfAbsent(maid.getUUID(), ownerId);
                if (firstOwner != null && !firstOwner.equals(ownerId)) continue;
                if (recipients.putIfAbsent(maid.getUUID(), ownerId) != null) continue;
                entries.add(ListTargetEntry.maid(maid, owner, PartyRelations.isSameTeam(selector, maid)));
                spare--;
            }
        }
        return List.copyOf(entries);
    }

    LivingEntity resolve(ServerPlayer selector, UUID id, ListTargetRequest request) {
        UUID expected = recipients.get(id);
        if (expected == null) return null;
        var server = ((ServerLevel) selector.level()).getServer();
        if (expected.equals(id)) {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            return eligible(selector, player, request) ? player : null;
        }
        for (ServerLevel level : server.getAllLevels()) {
            if (!(level.getEntity(id) instanceof LivingEntity maid)) continue;
            ServerPlayer owner = ActorAuthority.owner(maid);
            return owner != null && expected.equals(owner.getUUID()) && MaidHealing.isMaid(maid)
                    && PlayerLikeTargets.isPlayerLike(maid) && eligible(selector, maid, request) ? maid : null;
        }
        return null;
    }
}
