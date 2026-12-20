package com.merlinkitsune.astral_dice.party;

import com.google.gson.JsonObject;
import com.merlinkitsune.starengine.party.PartyBook;
import com.merlinkitsune.starengine.party.PartyPersistence;
import java.util.UUID;
import com.mojang.serialization.JsonOps;

public final class PartyCodecTest {
    public static void main(String[] args) {
        PartyBook p = new PartyBook();
        UUID alpha = UUID.randomUUID(), beta = UUID.randomUUID(), gamma = UUID.randomUUID(), guest = UUID.randomUUID();
        p.create(alpha, 5);
        p.remember(alpha, "Alice");
        p.remember(beta, "Bob");
        p.invite(alpha, p.id(alpha), beta, 0);
        p.respond(beta, p.id(alpha), true, 1);
        p.invite(alpha, p.id(alpha), guest, 5);
        p.create(gamma, 2);
        p.mark(gamma, p.id(gamma), p.id(alpha), true, true);
        p.attacked(guest, beta);
        for (int i = 0; i < 10; i++) {
            var data = PartyPersistence.CODEC.encodeStart(JsonOps.INSTANCE, p).result().orElseThrow();
            // A pre-upgrade manual name is valid saved data. No new command accepts a custom title.
            if (i == 0) {
                var teams = data.getAsJsonObject().getAsJsonArray("teams");
                teams.get(0).getAsJsonObject().addProperty("name", "天琴");
                for (String invalid : new String[] { "bad", "1-1-1-1-1" }) {
                    JsonObject malformed = data.getAsJsonObject().deepCopy();
                    malformed.getAsJsonArray("teams").get(0).getAsJsonObject().addProperty("id", invalid);
                    if (PartyPersistence.CODEC.parse(JsonOps.INSTANCE, malformed).error().isEmpty()) throw new AssertionError();
                }
                JsonObject duplicate = data.getAsJsonObject().deepCopy();
                duplicate.getAsJsonArray("teams").get(1).getAsJsonObject().getAsJsonArray("members").add(alpha.toString());
                if (PartyPersistence.CODEC.parse(JsonOps.INSTANCE, duplicate).error().isEmpty()) throw new AssertionError();
            }
            p = PartyPersistence.CODEC.parse(JsonOps.INSTANCE, data).result().orElseThrow();
            if (!p.same(alpha, beta) || !p.name(beta).equals("Bob") || !p.invited(p.id(alpha), guest, 40)
                    || !p.hostile(gamma, beta) || p.hostile(guest, beta) || !p.of(alpha).title().equals("天琴")) throw new AssertionError();
        }
        System.out.println("10 x DFU save round trip OK, legacy names, invalid UUID and duplicate membership checks");
    }
}
