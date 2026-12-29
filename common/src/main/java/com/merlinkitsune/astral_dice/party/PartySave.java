package com.merlinkitsune.astral_dice.party;

import com.merlinkitsune.astral_dice.advancement.WitherChallenge;

import com.merlinkitsune.starengine.party.PartyBook;
import com.merlinkitsune.starengine.party.PartyPersistence;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.*;
import static com.merlinkitsune.astral_dice.party.TokenLedger.*;

/** Both halves are saved by one SavedData, so a party mutation cannot outlive its balance transfer. */
record PartySave(PartyBook book, TokenLedger ledger, InvitationCredit credit, WitherChallenge.Ledger fights,
                InvestigationProgress investigation) {
    private static final Codec<UUID> ID = Codec.STRING.xmap(UUID::fromString, UUID::toString);
    private static final Codec<Integer> COUNT = Codec.intRange(0, Integer.MAX_VALUE);
    private static final Codec<TokenLedger.Dragon> DRAGON = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, 4).fieldOf("scales").forGetter(TokenLedger.Dragon::scales),
            Codec.STRING.fieldOf("previous").forGetter(TokenLedger.Dragon::previous),
            Codec.STRING.fieldOf("pending").forGetter(TokenLedger.Dragon::pending),
            Codec.BOOL.fieldOf("paidRound").forGetter(TokenLedger.Dragon::paidRound)
    ).apply(i, TokenLedger.Dragon::new));

    private static final Codec<Account> ACCOUNT = RecordCodecBuilder.create(i -> i.group(
            COUNT.fieldOf("available").forGetter(a -> a.free),
            COUNT.fieldOf("frozen").forGetter(a -> a.frozen),
            Codec.BOOL.fieldOf("wearing").forGetter(a -> a.wearing),
            Codec.BOOL.fieldOf("active").forGetter(a -> a.active),
            Codec.BOOL.fieldOf("passive").forGetter(a -> a.passive),
            Codec.INT.fieldOf("equipment").forGetter(a -> a.equipment),
            Codec.LONG.fieldOf("joined").forGetter(a -> a.joined),
            Codec.LONG.fieldOf("generation").forGetter(a -> a.generation),
            Codec.LONG.fieldOf("exchange").forGetter(a -> a.exchange),
            Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("clocks").forGetter(a -> a.clocks),
            DRAGON.optionalFieldOf("dragon", TokenLedger.Dragon.EMPTY).forGetter(a -> a.dragon),
            COUNT.optionalFieldOf("companionBudget", 0).forGetter(a -> a.companionBudget),
            ID.listOf().optionalFieldOf("companions", List.of()).forGetter(a -> List.copyOf(a.companions))
    ).apply(i, (free, frozen, wearing, active, passive, equipment, joined, generation, exchange, clocks, dragon, budget, companions) -> {
        Account a = new Account();
        a.free = free;
        a.frozen = frozen;
        a.wearing = wearing;
        a.active = active;
        a.passive = passive;
        a.equipment = equipment;
        a.joined = joined;
        a.generation = generation;
        a.exchange = exchange;
        a.clocks.putAll(clocks);
        a.dragon = dragon;
        a.companionBudget = budget;
        a.companions.addAll(companions);
        return a;
    }));

    private static final Codec<Fund> FUND = RecordCodecBuilder.create(i -> i.group(
            COUNT.fieldOf("available").forGetter(f -> f.free),
            COUNT.fieldOf("frozen").forGetter(f -> f.frozen),
            ID.listOf().fieldOf("members").forGetter(f -> List.copyOf(f.eligible))
    ).apply(i, (free, frozen, members) -> {
        Fund fund = new Fund(members);
        fund.free = free;
        fund.frozen = frozen;
        return fund;
    }));

    static final Codec<TokenLedger> TOKENS = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(ID, ACCOUNT).fieldOf("accounts").forGetter(t -> t.accounts),
            Codec.unboundedMap(ID, FUND.listOf()).fieldOf("funds").forGetter(t -> t.pools)
    ).apply(i, (accounts, pools) -> {
        TokenLedger t = new TokenLedger();
        t.accounts.putAll(accounts);
        pools.forEach((id, funds) -> t.pools.put(id, new ArrayList<>(funds)));
        t.attach(() -> {});
        return t;
    }));

    // A pre-wallet 1.20/1.21 save contains just "parties". 26.1 used the bare PartyBook codec.
    /** Party invitations only store the guest and the party. A leadership transfer must not transfer credit. */
    static final class InvitationCredit {
        final Map<UUID, Map<UUID, UUID>> senders = new HashMap<>();
        final Set<UUID> pending = new HashSet<>();

        void sent(UUID guest, UUID party, UUID sender) {
            senders.computeIfAbsent(guest, unused -> new HashMap<>()).put(party, sender);
        }

        UUID joined(UUID guest, UUID party) {
            var invitations = senders.remove(guest);
            return invitations == null ? null : invitations.get(party);
        }

        UUID declined(UUID guest, UUID party) {
            var invitations = senders.get(guest);
            if (invitations == null) return null;
            UUID sender = invitations.remove(party);
            if (invitations.isEmpty()) senders.remove(guest);
            return sender;
        }

        void prune(PartyBook book, long now) {
            senders.entrySet().removeIf(entry -> {
                entry.getValue().keySet().removeIf(id -> !book.invited(id, entry.getKey(), now));
                return entry.getValue().isEmpty();
            });
        }
    }

    private static final Codec<InvitationCredit> CREDIT = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(ID, Codec.unboundedMap(ID, ID)).fieldOf("senders").forGetter(s -> s.senders),
            ID.listOf().fieldOf("pending").forGetter(s -> List.copyOf(s.pending))
    ).apply(i, (senders, pending) -> {
        var credit = new InvitationCredit();
        senders.forEach((id, map) -> credit.senders.put(id, new HashMap<>(map)));
        credit.pending.addAll(pending);
        return credit;
    }));

    private static final Codec<InvestigationProgress> INVESTIGATION = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(ID, Codec.unboundedMap(ID, Codec.intRange(
                    InvestigationProgress.MIN_STAGE, InvestigationProgress.MAX_STAGE)))
                    .fieldOf("detectives").forGetter(p -> p.detectives),
            ID.listOf().fieldOf("pendingResets").forGetter(p -> List.copyOf(p.pendingResets))
    ).apply(i, (detectives, pendingResets) -> {
        var progress = new InvestigationProgress();
        detectives.forEach((partyId, map) -> {
            if (!map.isEmpty()) progress.detectives.put(partyId, new HashMap<>(map));
        });
        progress.pendingResets.addAll(pendingResets);
        return progress;
    }));

    static final Codec<PartySave> CODEC = RecordCodecBuilder.create(i -> i.group(
            PartyPersistence.CODEC.fieldOf("parties").forGetter(PartySave::book),
            TOKENS.optionalFieldOf("tokens").forGetter(s -> Optional.of(s.ledger)),
            CREDIT.optionalFieldOf("invitationCredit").forGetter(s -> Optional.of(s.credit)),
            WitherChallenge.Ledger.CODEC.optionalFieldOf("witherChallenges").forGetter(s -> Optional.of(s.fights)),
            INVESTIGATION.optionalFieldOf("investigation").forGetter(s -> Optional.of(s.investigation))
    ).apply(i, (book, ledger, credit, fights, investigation) -> new PartySave(book, ledger.orElseGet(TokenLedger::new),
            credit.orElseGet(InvitationCredit::new), fights.orElseGet(WitherChallenge.Ledger::new),
            investigation.orElseGet(InvestigationProgress::new))));

    PartySave(PartyBook book, TokenLedger ledger, InvitationCredit credit, WitherChallenge.Ledger fights) {
        this(book, ledger, credit, fights, new InvestigationProgress());
    }

    PartySave(PartyBook book, TokenLedger ledger) { this(book, ledger, new InvitationCredit(), new WitherChallenge.Ledger()); }

    PartySave(PartyBook book) { this(book, new TokenLedger()); }
    PartySave() { this(new PartyBook()); }
}
