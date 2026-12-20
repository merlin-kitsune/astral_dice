package com.merlinkitsune.astral_dice.item.sign;

import com.google.gson.JsonArray;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.UUID;

public final class SignReequipTest {
    public static void main(String[] args) {
        String ren = "ren_sign", moses = "moses_sign";
        var wearer = SignReequipState.EMPTY;
        var ally = SignReequipState.EMPTY;
        assert wearer.equip(ren, 50, 3600) == wearer;
        wearer = wearer.remove(ren).remove(moses).remove(ren);
        var json = SignReequipState.CODEC.encodeStart(JsonOps.INSTANCE, wearer).result().orElseThrow();
        wearer = SignReequipState.CODEC.parse(JsonOps.INSTANCE, json).result().orElseThrow();
        assert wearer.pending().size() == 2 && wearer.until() == 0;
        assert wearer.equip("jasmine_sign", 1000, 2400) == wearer;
        var first = wearer.equip(ren, 12000, 3600);
        assert first.until() == 15600 && first.ticks() == 3600;
        assert first.equip(ren, 12100, 3600) == first;
        var overlapping = first.equip(moses, 12200, 2400);
        assert overlapping.until() == 15600 && overlapping.pending().isEmpty();
        var second = first.clearDeadline().equip(moses, 12200, 2400);
        assert second.until() == 14600 && second.ticks() == 2400;
        assert ally.pending().isEmpty() && ally.equip(ren, 13000, 3600).until() == 0;
        assert SignReequipCooldown.required(ren) && SignReequipCooldown.required("hanna_sign");
        assert !SignReequipCooldown.required("misaki_sign") && !SignReequipCooldown.required("luka_sign");
        assert !SignReequipCooldown.required("jasmine_sign");

        UUID caster = UUID.randomUUID(), target = UUID.randomUUID(), another = UUID.randomUUID();
        var state = new SignActiveTargetState();
        state.begin(caster, target, "astral_dice:teru_sign", 15);
        state.reserveFoxFire(state.get(caster), 4);
        state.begin(another, caster, "astral_dice:zhao_sign", 26);
        var loaded = roundTrip(state);
        assert loaded.get(caster).reserve() == 4;
        assert loaded.get(another).reserve() == -1;
        assert loaded.activeCaster(target, "astral_dice:teru_sign").equals(caster);
        assert loaded.end(target, "astral_dice:teru_sign", 900);
        assert loaded.get(caster).reserve() == -1 && loaded.get(another).active();
        var value = SignActiveTargetState.CODEC.encodeStart(JsonOps.INSTANCE, state).result().orElseThrow().getAsJsonObject();
        var legacy = value.getAsJsonArray("active").deepCopy();
        legacy.forEach(c -> c.getAsJsonObject().remove("fox_fire"));
        var upgraded = SignActiveTargetState.CODEC.parse(JsonOps.INSTANCE, legacy).result().orElseThrow();
        assert upgraded.get(caster).active() && upgraded.get(caster).reserve() == -1;
        assert upgraded.controls.saved().isEmpty();

        var ban = new SignControls.Entry(target, SignControls.Kind.BAN, caster, true);
        var taunt = new SignControls.Entry(target, SignControls.Kind.TAUNT, another, false);
        var entries = new JsonArray();
        for (var entry : List.of(ban, taunt)) {
            entries.add(SignControls.Entry.CODEC.encodeStart(JsonOps.INSTANCE, entry).result().orElseThrow());
        }
        value.add("controls", entries);
        var saved = SignActiveTargetState.CODEC.parse(JsonOps.INSTANCE, value).result().orElseThrow();
        assert saved.controls.saved().containsAll(List.of(ban, taunt));
        assert roundTrip(saved).controls.saved().size() == 2;

        assert !SignControls.supersedes(0, 1150, 0, 200);
        assert !SignControls.supersedes(0, 1150, 0, 1150);
        assert !SignControls.supersedes(1, 60, 0, 1200);
        assert !SignControls.supersedes(0, -1, 0, 1200);
        assert SignControls.supersedes(0, 1150, 0, 1200);
        assert SignControls.supersedes(0, 1150, 1, 200);
        assert SignControls.supersedes(0, 1150, 0, -1);
        assert !saved.controls.retireOnLoad(taunt, true);
        assert saved.controls.retireOnLoad(ban, false);
        assert !saved.controls.retireOnLoad(ban, true);
        assert saved.controls.saved().equals(List.of(taunt));
        assert saved.controls.retireOnLoad(taunt, false);
        assert roundTrip(saved).controls.saved().isEmpty();
        var newer = new SignControls.Entry(target, SignControls.Kind.BAN, another, false);
        var current = new SignControls(List.of(ban, newer));
        assert !current.retireOnLoad(ban, true);
        assert current.saved().equals(List.of(newer));
        System.out.println("Re-equip, beneficiary isolation, overlapping locks, controls and legacy casts passed");
    }

    private static SignActiveTargetState roundTrip(SignActiveTargetState state) {
        var encoded = SignActiveTargetState.CODEC.encodeStart(JsonOps.INSTANCE, state).result().orElseThrow();
        return SignActiveTargetState.CODEC.parse(JsonOps.INSTANCE, encoded).result().orElseThrow();
    }
}
