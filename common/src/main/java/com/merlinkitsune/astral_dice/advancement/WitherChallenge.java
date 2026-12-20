package com.merlinkitsune.astral_dice.advancement;

import com.merlinkitsune.astral_dice.party.PartyManager;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.List;

/** A failed party stays disqualified for this boss, including after a respawn. */
public final class WitherChallenge {
    private static final Codec<UUID> ID = Codec.STRING.xmap(UUID::fromString, UUID::toString);
    private static final Codec<WitherChallenge> FIGHT = RecordCodecBuilder.create(i -> i.group(
            ID.listOf().fieldOf("participants").forGetter(f -> List.copyOf(f.participants)),
            Codec.BOOL.fieldOf("failed").forGetter(f -> f.failed)
    ).apply(i, (players, failed) -> {
        var fight = new WitherChallenge();
        fight.participants.addAll(players);
        fight.failed = failed;
        return fight;
    }));

    private final Set<UUID> participants = new HashSet<>();
    private boolean failed;

    private WitherChallenge() {}

    /** Stored with this server's party book. Chunk unloads never start a new encounter. */
    public static final class Ledger {
        private final Map<UUID, Map<UUID, WitherChallenge>> fights = new HashMap<>();
        public static final Codec<Ledger> CODEC = Codec.unboundedMap(ID, Codec.unboundedMap(ID, FIGHT))
                .xmap(values -> {
                    var ledger = new Ledger();
                    values.forEach((boss, teams) -> ledger.fights.put(boss, new HashMap<>(teams)));
                    return ledger;
                }, ledger -> ledger.fights);

        private Runnable changed = () -> {};

        public void attach(Runnable changed) {
            this.changed = changed;
        }

        void join(UUID boss, UUID party, UUID user) {
            var fight = fights.computeIfAbsent(boss, unused -> new HashMap<>())
                    .computeIfAbsent(party, unused -> new WitherChallenge());
            if (!fight.failed && fight.participants.add(user)) changed.run();
        }

        public void left(UUID member) {
            for (var groups : fights.values()) for (var fight : groups.values()) {
                if (!fight.failed && fight.participants.contains(member)) {
                    fight.failed = true;
                    changed.run();
                }
            }
        }

        void remove(UUID boss, Entity.RemovalReason reason) {
            if (reason != Entity.RemovalReason.KILLED && reason != Entity.RemovalReason.DISCARDED) return;
            if (fights.remove(boss) != null) changed.run();
        }

        Map<UUID, Set<UUID>> finish(UUID boss) {
            var groups = fights.remove(boss);
            if (groups == null) return Map.of();
            changed.run();
            Map<UUID, Set<UUID>> winners = new HashMap<>();
            groups.forEach((id, fight) -> {
                if (!fight.failed && fight.participants.size() >= 2)
                    winners.put(id, Set.copyOf(fight.participants));
            });
            return winners;
        }
    }

    public static void removed(Entity entity) {
        if (entity instanceof WitherBoss boss && boss.level() instanceof ServerLevel level) {
            PartyManager.witherChallenges(level.getServer()).remove(boss.getUUID(), boss.getRemovalReason());
        }
    }

    public static void hurt(LivingEntity victim, Entity attacker, float loss) {
        if (!(loss > 0) || !(victim instanceof WitherBoss boss) || !(boss.level() instanceof ServerLevel level)) return;
        var ledger = PartyManager.witherChallenges(level.getServer());
        if (attacker instanceof ServerPlayer p && !p.isSpectator()) {
            UUID party = PartyRelations.partyId(p);
            if (party != null) ledger.join(boss.getUUID(), party, p.getUUID());
        }
        if (boss.getHealth() > 0) return;
        ledger.finish(boss.getUUID()).forEach((id, participants) -> {
            for (UUID user : participants) {
                var p = Adv.online(boss, user);
                if (p == null || !p.isAlive() || !id.equals(PartyRelations.partyId(p))) return;
            }
            for (UUID user : participants) Adv.award(Adv.online(boss, user), "h12");
        });
    }

    public static void healed(Entity healer, LivingEntity patient, float before) {
        if (patient.getHealth() <= before || !(patient.level() instanceof ServerLevel level)
                || !Adv.teammates(healer, patient)) return;
        var ledger = PartyManager.witherChallenges(level.getServer());
        if (ledger.fights.isEmpty()) return;
        UUID party = PartyRelations.partyId(patient);
        ledger.fights.forEach((boss, groups) -> {
            var fight = groups.get(party);
            if (fight != null && !fight.failed && fight.participants.contains(patient.getUUID())
                    && level.getEntity(boss) instanceof WitherBoss loaded && loaded.isAlive()
                    && fight.participants.add(healer.getUUID())) ledger.changed.run();
        });
    }

    public static void instant(LivingEntity patient, boolean start, Entity source) {
        if (!(patient instanceof ServerPlayer)) return;
        if (start) {
            Attempt.begin(patient, "instant").count = Float.floatToIntBits(patient.getHealth());
            return;
        }
        var hp = Attempt.take(patient, "instant");
        if (hp == null) return;
        float before = Float.intBitsToFloat(hp.count);
        if (source != null) healed(source, patient, before);
        else {
            var cast = Attempt.take(patient, "slime");
            if (cast == null || patient.getHealth() <= before) return;
            if (cast.ready) Adv.award(patient, "h34");
            healed(Adv.online(patient, cast.source), patient, before);
        }
    }
}
