package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.astral_dice.advancement.WitherChallenge;

import com.merlinkitsune.astral_dice.advancement.Attempt;



import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.starengine.party.PartyBook;
import static com.merlinkitsune.starengine.api.party.PartyApi.*;

import com.merlinkitsune.astral_dice.combat.DiceCombatParticipants;
import com.merlinkitsune.astral_dice.config.ModCommonConfig;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.chip.BufferShieldChipItem;
import com.merlinkitsune.astral_dice.item.sign.SignHookDispatcher;
import com.merlinkitsune.astral_dice.item.sign.AiSignRuntime;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.combat.InternalDamageWindows;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.party.PartyService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

import java.util.*;

import static com.merlinkitsune.astral_dice.party.PartyProtocol.*;

/** Server-thread authority. Transient network state lives alongside the save, never across worlds. */
public final class PartyManager {
    public interface InvestigationHooks {
        boolean holdsDetectiveSign(ServerPlayer player);
        int getPersonalStage(ServerPlayer player);
        void resetPersonalStage(ServerPlayer player);
        void clearTeamBonus(ServerPlayer player);
    }

    private static final InvestigationHooks NOOP_INVESTIGATION = new InvestigationHooks() {
        @Override public boolean holdsDetectiveSign(ServerPlayer player) { return false; }
        @Override public int getPersonalStage(ServerPlayer player) { return 0; }
        @Override public void resetPersonalStage(ServerPlayer player) {}
        @Override public void clearTeamBonus(ServerPlayer player) {}
    };

    private static InvestigationHooks investigationHooks = NOOP_INVESTIGATION;

    public static void installInvestigationHooks(InvestigationHooks hooks) {
        investigationHooks = hooks == null ? NOOP_INVESTIGATION : hooks;
    }

    private final PartyStorage storage;
    private final PartyBook book;
    private final PartySave.InvitationCredit invitations;
    private final WitherChallenge.Ledger fights;
    private final InvestigationProgress investigation;
    private final InvestigationQueue investigations = new InvestigationQueue();
    private record Burst(long tick, int used) {}
    private final Map<UUID, View> lastSent = new HashMap<>();
    private final Map<UUID, Burst> requests = new HashMap<>();
    private PartyService service;
    private final Set<UUID> pending = new HashSet<>();
    private boolean changed;

    final TokenWallet tokens;
    private final AiSignRuntime signs = new AiSignRuntime();

    public static AiSignRuntime ai(MinecraftServer server) { return get(server).signs; }

    public static WitherChallenge.Ledger witherChallenges(MinecraftServer server) {
        return get(server).fights;
    }

    PartyManager(PartyStorage storage, PartySave save) {
        this.storage = storage;
        this.book = save.book();
        this.invitations = save.credit();
        this.fights = save.fights();
        this.fights.attach(storage::setDirty);
        this.investigation = save.investigation();
        this.investigation.attach(storage::setDirty);
        this.tokens = new TokenWallet(save, storage::setDirty);
    }

    private static PartyManager get(MinecraftServer server) {
        PartyManager manager = PartyStorage.get(server).manager;
        if (manager.service == null) {
            manager.service = new PartyService(server, manager.book, PartyManager::enabled,
                    change -> manager.committed(server, change));
        }
        return manager;
    }

    public static void install() {
        PartyService.install(server -> get(server).service);
        PartyRelations.installResolver(new PartyRelations.Resolver() {
            @Override public UUID partyId(Entity context, UUID player) {
                if (context.level() instanceof ServerLevel level)
                    return get(level.getServer()).book.id(player);
                return PartyMirror.id(player);
            }
            @Override public List<UUID> members(Player player) {
                if (!(player.level() instanceof ServerLevel level)) return List.of();
                Team team = get(level.getServer()).book.of(player.getUUID());
                return team == null ? List.of() : team.members();
            }
            @Override public boolean hostile(Entity context, UUID viewer, UUID target, boolean includeCombat) {
                if (context.level() instanceof ServerLevel level) {
                    PartyBook book = get(level.getServer()).book;
                    return includeCombat ? book.hostile(viewer, target) : book.fixed(viewer, target);
                }
                return PartyMirror.hostile(viewer, target, includeCombat);
            }
            @Override public UUID ownerId(Entity entity) {
                if (entity instanceof LivingEntity living && entity instanceof OwnableEntity linked
                        && (DiceCombatParticipants.isParticipant(living) || PlayerLikeTargets.isPlayerLike(living)))
                    return PartyOwner.id(linked);
                return null;
            }
        });
    }

    public static InvestigationQueue.Membership investigationMembership(ServerPlayer player) {
        return get(((ServerLevel) player.level()).getServer()).investigations.membership(player.getUUID());
    }

    public static InvestigationQueue.Ticket reserveInvestigation(ServerPlayer owner, int shared) {
        PartyManager manager = get(((ServerLevel) owner.level()).getServer());
        return manager.investigations.reserve(owner.getUUID(), investigationHooks.getPersonalStage(owner), shared);
    }

    public static int resolveTeamInvestigationStage(ServerPlayer player) {
        MinecraftServer server = ((ServerLevel) player.level()).getServer();
        PartyManager manager = get(server);
        UUID partyId = manager.book.id(player.getUUID());
        if (partyId == null) {
            return InvestigationProgress.clampStage(investigationHooks.getPersonalStage(player));
        }
        manager.syncOnlineDetectives(server, manager.book.team(partyId));
        return manager.investigation.teamStage(partyId);
    }

    public static void syncInvestigationDetective(ServerPlayer player) {
        MinecraftServer server = ((ServerLevel) player.level()).getServer();
        PartyManager manager = get(server);
        UUID partyId = manager.book.id(player.getUUID());
        if (partyId != null && investigationHooks.holdsDetectiveSign(player)) {
            manager.investigation.syncDetective(partyId, player.getUUID(), investigationHooks.getPersonalStage(player));
        }
    }

    public static void onDetectiveStageChanged(ServerPlayer player, int newPersonalStage) {
        MinecraftServer server = ((ServerLevel) player.level()).getServer();
        PartyManager manager = get(server);
        UUID partyId = manager.book.id(player.getUUID());
        if (partyId != null) {
            manager.investigation.syncDetective(partyId, player.getUUID(), newPersonalStage);
        }
    }

    public static void onDetectiveUnequipped(ServerPlayer player) {
        MinecraftServer server = ((ServerLevel) player.level()).getServer();
        PartyManager manager = get(server);
        manager.investigations.unequip(player.getUUID());
        investigationHooks.resetPersonalStage(player);
        UUID partyId = manager.book.id(player.getUUID());
        if (partyId == null) return;
        Team team = manager.book.team(partyId);
        if (team != null) {
            for (UUID memberId : team.members()) {
                if (memberId.equals(player.getUUID())) continue;
                ServerPlayer online = server.getPlayerList().getPlayer(memberId);
                if (online != null && investigationHooks.holdsDetectiveSign(online)) {
                    manager.investigation.syncDetective(partyId, memberId, investigationHooks.getPersonalStage(online));
                }
            }
        }
        if (manager.investigation.removeDetective(partyId, player.getUUID()) && team != null) {
            for (UUID memberId : team.members()) {
                ServerPlayer online = server.getPlayerList().getPlayer(memberId);
                if (online != null) investigationHooks.clearTeamBonus(online);
            }
        }
    }

    private void syncOnlineDetectives(MinecraftServer server, Team team) {
        if (team == null) return;
        for (UUID memberId : team.members()) {
            ServerPlayer online = server.getPlayerList().getPlayer(memberId);
            if (online != null && investigationHooks.holdsDetectiveSign(online)) {
                investigation.syncDetective(team.id(), memberId, investigationHooks.getPersonalStage(online));
            }
        }
    }

    public static void login(ServerPlayer player) {
        PartyManager manager = get(((ServerLevel) player.level()).getServer());
        UUID actor = player.getUUID();
        manager.lastSent.remove(actor);
        manager.tokens.reset(actor);
        AiSignRuntime.login(player);
        Adv.login(player);
        if (manager.invitations.pending.remove(actor)) {
            Adv.award(player, "n23");
            manager.storage.setDirty();
        }
        if (manager.book.remember(actor, player.getName().getString()) && manager.book.savesName(actor))
            manager.storage.setDirty();
        if (manager.investigation.consumePendingReset(actor)) {
            investigationHooks.resetPersonalStage(player);
        } else {
            UUID partyId = manager.book.id(actor);
            if (partyId != null && investigationHooks.holdsDetectiveSign(player)) {
                manager.investigation.syncDetective(partyId, actor, investigationHooks.getPersonalStage(player));
            }
        }
        manager.changed = true;
    }

    public static void logout(ServerPlayer player) {
        PartyManager manager = get(((ServerLevel) player.level()).getServer());
        endCombat(player);
        manager.lastSent.remove(player.getUUID());
        manager.tokens.reset(player.getUUID());
        manager.requests.remove(player.getUUID());
        manager.investigations.cancel(player.getUUID());
        manager.service.disconnected(player.getUUID());
        manager.book.forgetNameIfUnused(player.getUUID());
        manager.changed = true;
    }

    public static void endCombat(ServerPlayer player) {
        PartyManager manager = get(((ServerLevel) player.level()).getServer());
        manager.fights.left(player.getUUID());
        Attempt.reset(player);
        manager.signs.disconnected(player);
        Set<UUID> affected = manager.service.endCombat(player.getUUID());
        if (!affected.isEmpty()) {
            manager.pending.add(player.getUUID());
            manager.pending.addAll(affected);
        }
    }

    /** Called before the POST reactions and after a real health write, even for a projectile in flight. */
    public static void onHealthLoss(LivingEntity target, DamageSource source, float amount) {
        if (!(amount > 0.0F) || !(target instanceof ServerPlayer victim)
                || !(source.getEntity() instanceof ServerPlayer attacker)
                || !(victim.level() instanceof ServerLevel level) || attacker == victim
                || attacker.isSpectator() || victim.isSpectator()
                || InternalDamageWindows.isInCounterChain()
                || (InternalDamageWindows.isInternalAoe() && !ModDamageTypes.targetsCardVictim(source, victim))) return;
        if (source.is(DamageTypes.THORNS) || DamageRuleRegistry.isCounter(source)
                || source.is(ModDamageTypes.CARD_COST) || source.is(ModDamageTypes.UNREDUCIBLE_DAMAGE)
                || source.is(ModDamageTypes.SELF_DAMAGE) || source.is(ModDamageTypes.EXTRA_DAMAGE)
                || source.is(ModDamageTypes.MONEY_BOMB)) return;
        MinecraftServer server = level.getServer();
        UUID a = attacker.getUUID(), b = victim.getUUID();
        // Ignore projectiles belonging to a previous session or a pre-respawn entity.
        if (server.getPlayerList().getPlayer(a) != attacker || server.getPlayerList().getPlayer(b) != victim
                || !attacker.isAlive()) return;
        // A lethal write can still consume a totem. Only the death/logout events end combat.
        var hit = DamageRuleRegistry.currentHit(source, victim);
        if (hit != null && hit.hasHealthMeasurement()) amount = hit.actualHealthDamage();
        if (!(amount > 0.0F)) return;
        PartyManager manager = get(server);
        if (!manager.service.onAttack(a, b)) return;
        manager.pending.add(a);
        manager.pending.add(b);
        // PRE already handled known rivals. For a first hit on a neutral player, both
        // hostile-only hooks were skipped. Dispatch once now that the hit is confirmed.
        if (!manager.book.fixed(a, b)) {
            SignHookDispatcher.fireHurtHooks(victim, source, amount);
            BufferShieldChipItem.onHurt(victim, source, amount);
        }
    }

    /** Coalesce changes. A new fight only invalidates its participants. */
    public static void tick(MinecraftServer server) {
        PartyManager manager = get(server);
        long now = server.overworld().getGameTime();
        manager.signs.tick(server);
        manager.tokens.tick(server);
        if (manager.book.expire(now)) {
            manager.invitations.prune(manager.book, now);
            manager.persist();
        }
        if (!manager.changed && manager.pending.isEmpty()) return;
        PartyBook.Audience audience = manager.book.new Audience(id -> server.getPlayerList().getPlayer(id) != null);
        if (manager.changed) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                manager.send(audience, player, now, null);
            }
            manager.changed = false;
        } else {
            for (UUID uuid : manager.pending) {
                ServerPlayer player = server.getPlayerList().getPlayer(uuid);
                if (player != null) manager.send(audience, player, now, null);
            }
        }
        manager.pending.clear();
    }

    public static boolean sameParty(MinecraftServer server, UUID a, UUID b) {
        if (server == null || a == null || b == null || a.equals(b)) return false;
        PartyBook book = get(server).book;
        UUID pa = book.id(a);
        return pa != null && pa.equals(book.id(b));
    }

    public static Component prefixedMessage(String key, Object... args) {
        return Component.translatable("party.astral_dice.notify.prefix")
                .withStyle(ChatFormatting.GOLD)
                .append(Component.literal(" "))
                .append(Component.translatable(key, args).withStyle(ChatFormatting.RESET));
    }

    private static void notifyPlayer(MinecraftServer server, UUID playerId, Set<UUID> sent, String key, Object... args) {
        if (playerId == null || (sent != null && !sent.add(playerId))) return;
        ServerPlayer online = server.getPlayerList().getPlayer(playerId);
        if (online != null) {
            online.sendSystemMessage(prefixedMessage(key, args));
        }
    }

    private static void notifyTeam(MinecraftServer server, Team team, Set<UUID> sent, String key, Object... args) {
        if (team == null) return;
        for (UUID member : team.members()) {
            notifyPlayer(server, member, sent, key, args);
        }
    }

    private void persist() {
        storage.setDirty();
        changed = true;
    }

    public static void handle(ServerPlayer sender, Order order) {
        MinecraftServer server = ((ServerLevel) sender.level()).getServer();
        if (server.getPlayerList().getPlayer(sender.getUUID()) != sender) return;
        if (!server.isSameThread()) throw new IllegalStateException("Party changes must run on the server thread");
        get(server).respond(server, sender, order);
    }

    private void respond(MinecraftServer server, ServerPlayer sender, Order order) {
        long now = server.overworld().getGameTime();
        UUID actor = sender.getUUID();
        // Allow a poll and a click in the same tick. External queries have their own throttle.
        Burst burst = requests.get(actor);
        int used = burst == null || burst.tick() != now ? 0 : burst.used();
        if (used >= 4) return;
        requests.put(actor, new Burst(now, used + 1));
        Reply reply = order.action() == Action.READ ? new Reply(Result.OK, 0)
                : service.api().execute(sender, new Command(order.action(), order.party(), order.target(), order.color()));
        int available = 0;
        if (order.tab() == Tab.IMPORT && book.leads(actor, book.id(actor))) {
            for (Action source : IMPORT_SOURCES) {
                if (service.api().canImport(sender, source)) available |= sourceFlag(source);
            }
        }
        Set<UUID> online = new HashSet<>();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) online.add(p.getUUID());
        Page page = PartyPages.page(book, online, actor, order, reply.result(), reply.invited(), now, available);
        send(book.new Audience(online::contains), sender, now, page);
    }

    private static boolean enabled(Action action) {
        return switch (action) {
            case FTB -> ModCommonConfig.PARTY_ALLOW_FTB_INVITES.get();
            case OPAC -> ModCommonConfig.PARTY_ALLOW_OPAC_INVITES.get();
            case VANILLA -> ModCommonConfig.PARTY_ALLOW_VANILLA_INVITES.get();
            default -> false;
        };
    }

    /** The same save and sync hooks run for packets and for third-party API requests. */
    private void committed(MinecraftServer server, Change change) {
        if (change.before() != null) for (var id : change.before().members()) {
            if (change.after() == null || !change.after().members().contains(id)) fights.left(id);
        }
        if (change.after() != null) {
            for (UUID joined : change.after().members()) {
                if (change.before() == null || !change.before().members().contains(joined)) investigations.cancel(joined);
            }
            syncOnlineDetectives(server, change.after());
        }
        if (change.before() != null) {
            var removal = investigation.onRosterChange(change.before(), change.after());
            for (UUID leftId : removal.removedMembers()) {
                investigations.cancel(leftId);
                ServerPlayer online = server.getPlayerList().getPlayer(leftId);
                if (online != null) {
                    investigationHooks.resetPersonalStage(online);
                } else {
                    investigation.deferReset(leftId);
                }
            }
            if (change.after() != null && removal.emptiedParties().contains(change.after().id())) {
                for (UUID memberId : change.after().members()) {
                    ServerPlayer online = server.getPlayerList().getPlayer(memberId);
                    if (online != null) investigationHooks.clearTeamBonus(online);
                }
            }
        }
        tokens.changed(change);
        if (change.command().action() == Action.ACCEPT) {
            Adv.award(server.getPlayerList().getPlayer(change.actor()), "n23");
            UUID sender = invitations.joined(change.actor(), change.after().id());
            if (sender != null && change.after().members().contains(sender)) {
                var inviter = server.getPlayerList().getPlayer(sender);
                if (inviter != null) Adv.award(inviter, "n23");
                else invitations.pending.add(sender);
            }
        }
        Action action = change.command().action();
        if (action == Action.ACCEPT && change.after() != null) {
            String actorName = book.name(change.actor());
            String title = change.after().title();
            notifyPlayer(server, change.actor(), null, "party.astral_dice.notify.accept_self", title);
            Set<UUID> others = new HashSet<>();
            others.add(change.actor());
            notifyTeam(server, change.after(), others, "party.astral_dice.notify.accept_team", actorName, title);
        } else if (action == Action.MARK_PLAYER) {
            Team sourceTeam = change.after() != null ? change.after() : change.before();
            UUID targetPlayerId = change.command().target();
            String actorName = book.name(change.actor());
            String targetName = book.name(targetPlayerId);
            String sourceTitle = sourceTeam != null ? sourceTeam.title() : "";
            notifyTeam(server, sourceTeam, new HashSet<>(), "party.astral_dice.notify.mark_player_team", actorName, targetName);
            Set<UUID> targetSent = new HashSet<>();
            notifyPlayer(server, targetPlayerId, targetSent, "party.astral_dice.notify.marked_by_team", sourceTitle, actorName);
            notifyTeam(server, book.of(targetPlayerId), targetSent, "party.astral_dice.notify.marked_by_team", sourceTitle, actorName);
        } else if (action == Action.MARK_TEAM) {
            Team sourceTeam = change.after() != null ? change.after() : change.before();
            Team targetTeam = book.team(change.command().target());
            String actorName = book.name(change.actor());
            String sourceTitle = sourceTeam != null ? sourceTeam.title() : "";
            String targetTitle = targetTeam != null ? targetTeam.title() : "";
            notifyTeam(server, sourceTeam, new HashSet<>(), "party.astral_dice.notify.mark_team_team", actorName, targetTitle);
            notifyTeam(server, targetTeam, new HashSet<>(), "party.astral_dice.notify.marked_by_team", sourceTitle, actorName);
        } else if (action == Action.UNMARK_PLAYER) {
            Team sourceTeam = change.after() != null ? change.after() : change.before();
            UUID targetPlayerId = change.command().target();
            String actorName = book.name(change.actor());
            String targetName = book.name(targetPlayerId);
            String sourceTitle = sourceTeam != null ? sourceTeam.title() : "";
            notifyTeam(server, sourceTeam, new HashSet<>(), "party.astral_dice.notify.unmark_player_team", actorName, targetName);
            Set<UUID> targetSent = new HashSet<>();
            notifyPlayer(server, targetPlayerId, targetSent, "party.astral_dice.notify.unmarked_by_team", sourceTitle, actorName);
            notifyTeam(server, book.of(targetPlayerId), targetSent, "party.astral_dice.notify.unmarked_by_team", sourceTitle, actorName);
        } else if (action == Action.UNMARK_TEAM) {
            Team sourceTeam = change.after() != null ? change.after() : change.before();
            Team targetTeam = book.team(change.command().target());
            String actorName = book.name(change.actor());
            String sourceTitle = sourceTeam != null ? sourceTeam.title() : "";
            String targetTitle = targetTeam != null ? targetTeam.title() : "";
            notifyTeam(server, sourceTeam, new HashSet<>(), "party.astral_dice.notify.unmark_team_team", actorName, targetTitle);
            notifyTeam(server, targetTeam, new HashSet<>(), "party.astral_dice.notify.unmarked_by_team", sourceTitle, actorName);
        }
        if (change.recipients().isEmpty() && action != Action.DECLINE) {
            persist();
            return;
        }
        storage.setDirty();
        pending.add(change.actor());
        if (action == Action.DECLINE) {
            UUID targetPartyId = change.command().target();
            UUID inviterId = invitations.declined(change.actor(), targetPartyId);
            Team targetTeam = change.after() != null ? change.after() : change.before();
            String teamTitle = targetTeam != null ? targetTeam.title() : "";
            notifyPlayer(server, change.actor(), null, "party.astral_dice.notify.decline_self", teamTitle);
            UUID notifyTarget = (inviterId != null && server.getPlayerList().getPlayer(inviterId) != null)
                    ? inviterId
                    : (targetTeam != null ? targetTeam.leader() : null);
            if (notifyTarget != null && !notifyTarget.equals(change.actor())) {
                notifyPlayer(server, notifyTarget, null, "party.astral_dice.notify.decline_inviter",
                        book.name(change.actor()), teamTitle);
            }
            return;
        }
        String teamTitle = change.after() != null ? change.after().title() : "";
        String actorName = book.name(change.actor());
        for (UUID guest : change.recipients()) {
            invitations.sent(guest, change.after().id(), change.actor());
            ServerPlayer online = server.getPlayerList().getPlayer(guest);
            if (online != null) {
                pending.add(guest);
                online.sendSystemMessage(prefixedMessage("party.astral_dice.invited", actorName, teamTitle));
            }
        }
        if (change.recipients().size() == 1) {
            UUID singleGuest = change.recipients().iterator().next();
            notifyPlayer(server, change.actor(), null, "party.astral_dice.notify.invite_sent_one",
                    book.name(singleGuest), teamTitle);
        } else if (change.recipients().size() > 1) {
            notifyPlayer(server, change.actor(), null, "party.astral_dice.notify.invite_sent_many",
                    change.recipients().size(), teamTitle);
        }
    }

    private void send(PartyBook.Audience audience, ServerPlayer player, long now, Page page) {
        if (!PartyWire.available(player)) return;
        UUID viewer = player.getUUID();
        Team party = book.of(viewer);
        Set<UUID> allies = audience.allies(viewer);
        View base = new View(viewer, book.id(viewer), party == null ? "" : party.title(),
                party == null ? 0 : party.color(), party != null && party.leader().equals(viewer),
                party == null ? 0 : party.members().size(), audience.onlineCount(viewer),
                book.invites(viewer, now).size(), allies, audience.declared(viewer), audience.temporary(viewer), null);
        if (base.equals(lastSent.put(viewer, base)) && page == null) return;
        PartyWire.send(player, page == null ? base : base.withPage(page));
    }
}
