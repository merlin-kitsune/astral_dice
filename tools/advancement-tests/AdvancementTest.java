package com.merlinkitsune.astral_dice.advancement;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.entity.Entity;

/** Exercises the generated AND requirements against this loader's vanilla advancement progress. */
public final class AdvancementTest {
    private static void check(boolean condition, String id) {
        if (!condition) throw new AssertionError(id);
    }

    private static void encounterChecks() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        UUID party = UUID.randomUUID(), boss = UUID.randomUUID(), other = UUID.randomUUID();
        var ledger = new WitherChallenge.Ledger();
        ledger.join(boss, party, a);
        ledger.join(boss, party, b);
        ledger.left(a);
        ledger.remove(boss, Entity.RemovalReason.UNLOADED_TO_CHUNK);
        ledger.join(other, party, b);
        ledger.remove(other, Entity.RemovalReason.UNLOADED_TO_CHUNK);
        var codec = WitherChallenge.Ledger.CODEC;
        var saved = codec.encodeStart(NbtOps.INSTANCE, ledger).result().orElseThrow();
        var restored = codec.parse(NbtOps.INSTANCE, saved).result().orElseThrow();
        // A lost failure record would let these two teammates qualify again.
        restored.join(boss, party, b);
        restored.join(boss, party, c);
        restored.join(other, party, c);
        check(restored.finish(boss).isEmpty(), "failed encounter survived a reload");
        check(restored.finish(other).equals(Map.of(party, Set.of(b, c))), "separate boss");
        check(restored.finish(other).isEmpty(), "no second award");
        for (var reason : new Entity.RemovalReason[]{Entity.RemovalReason.DISCARDED, Entity.RemovalReason.KILLED}) {
            restored.join(other, party, a);
            restored.join(other, party, b);
            restored.remove(other, reason);
            check(restored.finish(other).isEmpty(), "permanent removal: " + reason);
        }
        var sources = new HashSet<>(Set.of(a, b));
        var cast = new TrialGoals.Throw(sources, Set.of(), null);
        sources.add(c);
        cast.landed.addAll(sources);
        check(!cast.threeReasoned(), "reasoning must precede launch");
        var later = new TrialGoals.Throw(sources, Set.of(), null);
        later.landed.addAll(sources);
        check(later.threeReasoned(), "three qualifying landings");
    }

    public static void main(String[] args) throws Exception {
        encounterChecks();
        Map<String, JsonObject> nodes = new HashMap<>();
        try (var files = Files.newDirectoryStream(Path.of(args[0]), "*.json")) {
            for (Path file : files) {
                String id = file.getFileName().toString().replace(".json", "");
                nodes.put(id, JsonParser.parseString(Files.readString(file)).getAsJsonObject());
            }
        }
        check(nodes.size() == 112, "expected 109 display nodes and 3 indexes");
        int count = 0;
        for (var entry : nodes.entrySet()) {
            String id = entry.getKey();
            var node = entry.getValue();
            check(!node.has("requirements"), "unexpected non-default requirements for " + id);
            var criteria = node.getAsJsonObject("criteria");
            check(criteria.size() > 0, id);
            var progress = Setup.progress(criteria.keySet());
            check(!progress.grantProgress("nonexistent"), id);
            for (String key : criteria.keySet()) {
                check(criteria.getAsJsonObject(key).get("trigger").getAsString().equals("minecraft:impossible"), id);
                check(!progress.isDone() && progress.grantProgress(key) && !progress.grantProgress(key), id + "/" + key);
                count++;
            }
            String key = criteria.keySet().iterator().next();
            check(progress.isDone() && progress.revokeProgress(key) && !progress.isDone()
                    && progress.grantProgress(key) && progress.isDone(), id);
            if (id.endsWith("_index")) {
                check(!node.has("display") && !node.has("parent"), id);
                continue;
            }
            var display = node.getAsJsonObject("display");
            check(display.getAsJsonObject("icon").has(args[1]), id);
            check(!display.getAsJsonObject("title").get("fallback").getAsString().isBlank(), id);
            check(!display.getAsJsonObject("description").get("fallback").getAsString().isBlank(), id);
            var path = new HashSet<String>();
            String cursor = id;
            while (!cursor.equals("n01")) {
                check(path.add(cursor) && nodes.containsKey(cursor) && nodes.get(cursor).has("parent"), id);
                String parent = nodes.get(cursor).get("parent").getAsString();
                check(parent.startsWith("astral_dice:party/"), id);
                cursor = parent.substring("astral_dice:party/".length());
            }
        }
        check(!nodes.get("n01").has("parent") && !nodes.containsKey("n20"), "reviewed root and merged node");
        check(nodes.get("n21").getAsJsonObject("criteria").keySet().equals(Set.of("core", "done")), "n21");
        check(!nodes.get("n21").getAsJsonObject("display").getAsJsonObject("description").get("fallback").getAsString().contains("大侦探或史莱姆"), "n21 generic description");
        check(nodes.get("n28").get("parent").getAsString().equals("astral_dice:party/n01")
                && nodes.get("n28").getAsJsonObject("display").get("frame").getAsString().equals("task"), "n28");
        check(nodes.get("n29").get("parent").getAsString().equals("astral_dice:party/n28")
                && nodes.get("n29").getAsJsonObject("display").get("frame").getAsString().equals("goal")
                && nodes.get("n29").getAsJsonObject("criteria").keySet().equals(Set.of("starlight", "healing", "mark", "charge", "advanced")), "n29");
        check(nodes.get("h72").get("parent").getAsString().equals("astral_dice:party/n21")
                && nodes.get("h72").getAsJsonObject("display").get("frame").getAsString().equals("challenge"), "h72");
        for (var potentialAdv : Map.of("h05", "fanny_sign", "h68", "lulu_sign", "h72", "jasmine_sign").entrySet()) {
            var display = nodes.get(potentialAdv.getKey()).getAsJsonObject("display");
            check(display.getAsJsonObject("icon").get(args[1]).getAsString().equals("astral_dice:" + potentialAdv.getValue()), potentialAdv.getKey() + " icon");
            check(display.get("announce_to_chat").getAsBoolean(), potentialAdv.getKey() + " announce");
        }
        for (var group : Map.of("n17", 81, "n18", 13, "n19", 42).entrySet()) {
            var index = nodes.get(group.getKey() + "_index").getAsJsonObject("criteria");
            check(index.size() == group.getValue() && index.keySet().stream().noneMatch(k -> k.startsWith("blank_")), group.getKey());
            for (int i = 1; i <= 4; i++) {
                String id = group.getKey() + "_" + i;
                var steps = nodes.get(id).getAsJsonObject("criteria");
                check(steps.size() == (index.size() * i + 3) / 4, id);
                for (int j = 1; j <= steps.size(); j++) check(steps.has(String.valueOf(j)), id);
            }
        }
        for (int first : new int[]{1, 6}) {
            int second = 7 - first;
            int streak = CombatGoals.nextStreak(0, 0, first, false);
            streak = CombatGoals.nextStreak(streak, first, second, true);
            check(CombatGoals.nextStreak(streak, second, first, true) == 3, "paired streak");
            check(CombatGoals.nextStreak(streak, second, first, false) == 1, "forced pairing");
            check(CombatGoals.nextStreak(streak, second, second, true) == 1, "duplicate face");
        }
        System.out.println("PASS " + nodes.size() + " nodes, " + count + " vanilla criteria");
    }
}
