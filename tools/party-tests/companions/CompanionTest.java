package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.starengine.api.party.PartyApi;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.starengine.party.PartyBook;
import com.merlinkitsune.starengine.target.SelectorTargets;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;

import static com.merlinkitsune.starengine.api.party.PartyApi.Result.OK;

/** Only the Minecraft entity shapes are doubles. No world, owner entity lookup or dice capability exists. */
public final class CompanionTest {
    private static final class Maid extends LivingEntity {
        private static final EntityType<Maid> TYPE = new EntityType<>();
        private UUID owner;
        Maid(UUID owner) { super(TYPE); this.owner = owner; }
    }

    private static void check(boolean result, String description) {
        if (!result) throw new AssertionError(description);
    }

    private static void relation(LivingEntity a, LivingEntity b, boolean ally, boolean enemy) {
        check(PartyApi.sameTeam(a, b) == ally && PartyApi.sameTeam(b, a) == ally, "ally symmetry");
        check(PartyRelations.isHostileTo(a, b) == enemy && HostileTargets.isHostile(b, a) == enemy, "enemy symmetry");
        if (a instanceof Player p) {
            check(SelectorTargets.matches(TargetType.ENEMY_OR_RIVAL, p, b) == enemy, "offensive selector");
            check(SelectorTargets.matches(TargetType.NON_HOSTILE, p, b) != enemy, "support selector");
            check(SelectorTargets.matches(TargetType.CREATURE_OR_RIVAL, p, b) != ally, "neutral or enemy selector");
        }
    }

    public static void main(String[] args) {
        var book = new PartyBook();
        var player = new Player();
        UUID a = player.getUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        var mine = new Maid(a);
        var other = new Maid(a);
        var ally = new Maid(b);
        var rival = new Maid(c);
        PartyApi.registerCompanion(Maid.TYPE, maid -> maid.owner);
        // The entity doubles deliberately have no scoreboard or third-party team APIs.
        var stranger = new Player();
        check(!PartyRelations.hasResolver(), "unbound at startup");
        relation(player, stranger, false, false);
        relation(player, mine, true, false);
        relation(mine, ally, false, false);
        check(!PartyRelations.hasTeam(player) && PartyRelations.collectTeamPlayers(player).isEmpty(),
                "no implicit roster before the host installs its resolver");
        check(!TargetType.ENEMY_OR_RIVAL.matches(player, stranger)
                && TargetType.CREATURE_OR_RIVAL.matches(player, stranger), "neutral without host");
        PartyRelations.installResolver(new PartyRelations.Resolver() {
            public UUID partyId(Entity entity, UUID id) { return book.id(id); }
            public boolean hostile(Entity entity, UUID x, UUID y, boolean combat) {
                return combat ? book.hostile(x, y) : book.fixed(x, y);
            }
        });

        relation(player, mine, true, false);
        relation(mine, other, true, false);
        relation(mine, ally, false, false);
        try {
            PartyRelations.installResolver(null);
            throw new AssertionError("the installed resolver was cleared");
        } catch (IllegalStateException expected) {
            check(PartyRelations.hasResolver(), "authority retained");
        }
        check(!PartyRelations.hasTeam(mine) && !PartyRelations.hasTeam(player) && book.teams().isEmpty(), "solo virtual group");
        check(PartyRelations.principalId(new LivingEntity(new EntityType<>())) == null, "other species");
        check(book.create(a, 1) == OK && book.create(c, 2) == OK, "create both parties");
        UUID first = book.id(a), second = book.id(c);
        check(book.invite(a, first, b, 0) == OK && book.respond(b, first, true, 1) == OK, "join");
        relation(player, ally, true, false);
        relation(ally, mine, true, false);
        check(first.equals(PartyRelations.partyId(ally)), "owner party follows join");
        check(book.team(first).members().size() == 2 && book.id(ally.getUUID()) == null
                && book.id(mine.getUUID()) == null && !a.equals(mine.getUUID()), "players only in roster");
        check(book.attacked(a, c), "temporary player hostility");
        relation(player, rival, false, false);
        relation(mine, rival, false, false);
        PartyApi.registerCompanion(Maid.TYPE, maid -> maid.owner, true);
        check(PartyApi.companionOwner(mine).orElseThrow().equals(a), "registered principal");
        check(PartyApi.companionOwner(player).isEmpty(), "players are not companions");
        relation(player, rival, false, true);
        relation(mine, rival, false, true);
        relation(ally, rival, false, false);
        check(SelectorTargets.matchesEntity(TargetType.ENEMY_OR_RIVAL, rival, mine, false), "actor selector");
        check(!SelectorTargets.matchesEntity(TargetType.NON_HOSTILE, mine, rival, false), "hostile support");
        check(SelectorTargets.matchesEntity(TargetType.NON_HOSTILE, mine, ally, false), "allied support");
        check(!SelectorTargets.matchesEntity(TargetType.NON_HOSTILE, mine, mine, false), "explicit self requirement");
        book.endCombat(a);
        relation(mine, rival, false, false);
        check(book.mark(a, first, second, true, true) == OK, "declare");
        relation(player, rival, false, true);
        relation(ally, rival, false, true);
        var audience = book.new Audience(a::equals);
        check(audience.onlineCount(a) == 1, "no duplicate counts");
        var roster = audience.allies(a);
        check(roster.equals(Set.of(a, b)) && audience.declared(a).equals(Set.of(c)), "offline owners only");
        PartyMirror.receive(new PartyProtocol.View(a, first, "party", 1, true, 2, 1, 0, roster,
                audience.declared(a), Set.of(), null));
        check(PartyMirror.id(b).equals(first) && PartyMirror.hostile(a, c, false), "mirror knows offline owners");
        PartyMirror.receive(null);
        check(book.mark(a, first, second, true, false) == OK, "revoke");
        relation(ally, rival, false, false);
        check(book.leave(b, first, b) == OK, "leave");
        relation(mine, ally, false, false);
        check(book.mark(a, first, b, false, true) == OK, "mark solo player");
        relation(mine, ally, false, true);
        ally.owner = a;
        relation(mine, ally, true, false);
        ally.owner = null;
        check(PartyRelations.principalId(ally) == null && !PartyApi.sameTeam(mine, ally), "untamed");
        check(book.disband(a, first) == OK, "disband");
        relation(player, mine, true, false);
        check(PartyRelations.partyId(mine) == null, "return to solo");
        System.out.println("Companion relations passed on real party, declaration, selector and mirror code");
    }
}
