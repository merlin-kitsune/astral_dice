package com.merlinkitsune.astral_dice.compat.bountiful;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** Reads the approved content from the owning mod files, independent of pack priority. */
final class BountifulPoolPolicy {
    private static final String BOUNTIFUL = "bountiful";
    private static final String ASTRAL = "astral_dice";

    private BountifulPoolPolicy() {
    }

    static Content load(Path bountiful, Path astral, Map<String, Path> addons,
                        Predicate<String> eligibleAddonItem) throws IOException {
        Map<String, JsonObject> pools = read(bountiful, "bounty_pools", BOUNTIFUL);
        pools.putAll(read(astral, "bounty_pools", BOUNTIFUL));
        Map<String, JsonObject> decrees = read(bountiful, "bounty_decrees", BOUNTIFUL);
        decrees.putAll(read(astral, "bounty_decrees", BOUNTIFUL));
        for (String pool : List.of("_all_objs", "_all_rews", "astral_objs", "astral_rews")) {
            if (!pools.containsKey(pool)) {
                throw new IOException("Missing bundled Bountiful pool " + pool);
            }
        }
        if (!decrees.containsKey("astral") || decrees.size() < 2) {
            throw new IOException("Missing bundled Bountiful decrees");
        }

        var addonObjectives = new LinkedHashSet<String>();
        var addonRewards = new LinkedHashSet<String>();
        for (var addon : addons.entrySet()) {
            String namespace = addon.getKey();
            if (namespace.equals(BOUNTIFUL) || namespace.equals(ASTRAL) || namespace.equals("supplementaries")) {
                continue;
            }
            Map<String, JsonObject> contributions;
            try {
                contributions = read(addon.getValue(), "bounty_pools", namespace);
            } catch (IOException | RuntimeException e) {
                LoggerFactory.getLogger(BountifulPoolPolicy.class).warn("Ignoring invalid bounty data from {}", namespace, e);
                continue;
            }
            for (var entry : contributions.entrySet()) {
                String name = entry.getKey();
                if (!name.endsWith("_objs") && !name.endsWith("_rews")) {
                    continue;
                }
                JsonObject pool = entry.getValue();
                JsonElement content = pool.get("content");
                if (content == null || !content.isJsonObject()) {
                    continue;
                }
                content.getAsJsonObject().entrySet().removeIf(item ->
                        !isAddonEntry(item.getValue(), namespace, eligibleAddonItem));
                if (content.getAsJsonObject().size() != 0) {
                    // Bountiful also deserializes this internal list. Pool.setup must build it from filtered content.
                    pool.remove("items");
                    String id = namespace + "/" + name;
                    pools.put(id, pool);
                    (name.endsWith("_objs") ? addonObjectives : addonRewards).add(id);
                }
            }
        }
        return new Content(pools, decrees, addonObjectives, addonRewards);
    }

    private static boolean isAddonEntry(JsonElement candidate, String namespace, Predicate<String> eligibleItem) {
        if (!candidate.isJsonObject()) {
            return false;
        }
        JsonObject item = candidate.getAsJsonObject();
        JsonElement type = item.get("type");
        JsonElement content = item.get("content");
        if (type == null || !type.isJsonPrimitive() || content == null || !content.isJsonPrimitive()) {
            return false;
        }
        String id = content.getAsString();
        return ("item".equals(type.getAsString()) || "minecraft:item".equals(type.getAsString()))
                && id.startsWith(namespace + ":") && eligibleItem.test(id);
    }

    static void include(JsonObject decree, String side, String vanillaPool, String astralPool,
                        Set<String> addonPools) {
        var names = new LinkedHashSet<String>();
        for (JsonElement id : decree.getAsJsonArray(side)) {
            names.add(id.getAsString());
        }
        names.add(vanillaPool);
        names.add(astralPool);
        names.addAll(addonPools);
        var array = new JsonArray();
        names.forEach(array::add);
        decree.add(side, array);
    }

    private static Map<String, JsonObject> read(Path root, String kind, String owner) throws IOException {
        Path dir = root.resolve(kind).resolve(owner);
        Map<String, JsonObject> data = new LinkedHashMap<>();
        if (!Files.isDirectory(dir)) {
            return data;
        }
        try (Stream<Path> files = Files.list(dir)) {
            for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                String name = file.getFileName().toString();
                if (!name.endsWith(".json")) {
                    continue;
                }
                try (var reader = Files.newBufferedReader(file)) {
                    data.put(name.substring(0, name.length() - 5), JsonParser.parseReader(reader).getAsJsonObject());
                }
            }
        }
        return data;
    }

    record Content(Map<String, JsonObject> pools, Map<String, JsonObject> decrees,
                   Set<String> addonObjectives, Set<String> addonRewards) {
    }
}
