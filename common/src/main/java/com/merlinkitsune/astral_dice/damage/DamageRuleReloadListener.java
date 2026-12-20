package com.merlinkitsune.astral_dice.damage;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

/** Reads the active server data packs before replacing the live rules. */
public class DamageRuleReloadListener extends SimplePreparableReloadListener<DamageRuleRegistry.Snapshot> {
    static final String SOURCES = "astral_dice/damage_sources";
    static final String MITIGATIONS = "astral_dice/damage_mitigation";
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
    private static final Set<String> SOURCE_FIELDS = Set.of(
            "category", "bypass_armor", "bypass_invulnerability_frames", "builtin_reduction", "builtin_protection");
    private static final Set<String> MITIGATION_FIELDS =
            Set.of("enabled", "source", "category", "target_type", "multiplier", "immune");
    private static final Map<ResourceManager, DamageRuleRegistry.Snapshot> PREPARED =
            Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    protected DamageRuleRegistry.Snapshot prepare(ResourceManager resources, ProfilerFiller profiler) {
        return decode(read(resources, SOURCES), read(resources, MITIGATIONS));
    }

    @Override
    protected void apply(DamageRuleRegistry.Snapshot rules, ResourceManager resources, ProfilerFiller profiler) {
        PREPARED.put(resources, rules);
    }

    /** Selects the snapshot for the resource manager that the server has accepted. */
    public static void activate(ResourceManager activeResources) {
        DamageRuleRegistry.Snapshot rules = PREPARED.remove(activeResources);
        if (rules != null) DamageRuleRegistry.install(rules);
    }

    public static void deactivate() {
        DamageRuleRegistry.install(new DamageRuleRegistry.Snapshot(Map.of(), java.util.List.of()));
    }

    private static Map<String, JsonObject> read(ResourceManager resources, String directory) {
        Map<String, JsonObject> files = new TreeMap<>();
        for (var entry : resources.listResources(directory, id -> id.getPath().endsWith(".json")).entrySet()) {
            var id = entry.getKey();
            String path = id.getPath();
            String ruleId = id.getNamespace() + ":" + path.substring(directory.length() + 1, path.length() - 5);
            try (var reader = entry.getValue().openAsReader()) {
                files.put(ruleId, JsonParser.parseReader(reader).getAsJsonObject());
            } catch (IOException | RuntimeException error) {
                throw new IllegalArgumentException("Cannot read damage rule " + id, error);
            }
        }
        return files;
    }

    static DamageRuleRegistry.Snapshot decode(Map<String, JsonObject> sourceFiles, Map<String, JsonObject> mitigationFiles) {
        Map<String, DamageRuleRegistry.SourceRule> sources = new TreeMap<>();
        for (var entry : sourceFiles.entrySet()) {
            try {
                JsonObject json = entry.getValue();
                checkFields(json, SOURCE_FIELDS);
                sources.put(entry.getKey(), new DamageRuleRegistry.SourceRule(category(json),
                        bool(json, "bypass_armor"), bool(json, "bypass_invulnerability_frames"),
                        bool(json, "builtin_reduction"), bool(json, "builtin_protection")));
            } catch (RuntimeException error) {
                throw new IllegalArgumentException("Invalid damage source rule " + entry.getKey(), error);
            }
        }
        var mitigations = new ArrayList<DamageRuleRegistry.Mitigation>();
        for (var entry : new TreeMap<>(mitigationFiles).entrySet()) {
            try {
                JsonObject json = entry.getValue();
                checkFields(json, MITIGATION_FIELDS);
                if (Boolean.FALSE.equals(bool(json, "enabled"))) continue;
                String source = selector(json, "source");
                DamageRuleRegistry.Category category = category(json);
                String target = selector(json, "target_type");
                float multiplier = multiplier(json);
                mitigations.add(new DamageRuleRegistry.Mitigation(source, category, target, multiplier));
            } catch (RuntimeException error) {
                throw new IllegalArgumentException("Invalid damage mitigation rule " + entry.getKey(), error);
            }
        }
        return new DamageRuleRegistry.Snapshot(sources, mitigations);
    }

    private static float multiplier(JsonObject json) {
        boolean immune = Boolean.TRUE.equals(bool(json, "immune"));
        if (!json.has("multiplier")) {
            if (immune) return 0.0F;
            throw new IllegalArgumentException("Expected multiplier or immune: true");
        }
        JsonElement field = json.get("multiplier");
        if (!field.isJsonPrimitive() || !field.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("multiplier must be a number");
        }
        double multiplier = field.getAsDouble();
        if (!Double.isFinite(multiplier) || multiplier < 0 || multiplier > 1 || immune) {
            throw new IllegalArgumentException("Use a multiplier from 0 to 1, or immune: true");
        }
        return (float) multiplier;
    }

    private static DamageRuleRegistry.Category category(JsonObject json) {
        String category = string(json, "category");
        return category == null ? null : DamageRuleRegistry.Category.parse(category);
    }

    private static String selector(JsonObject json, String key) {
        String value = string(json, key);
        if (value != null && !ID.matcher(value).matches()) {
            throw new IllegalArgumentException(key + " must be a namespaced ID");
        }
        return value;
    }

    private static String string(JsonObject json, String key) {
        JsonElement field = json.get(key);
        if (field == null) return null;
        if (!field.isJsonPrimitive() || !field.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(key + " must be a string");
        }
        return field.getAsString();
    }

    private static Boolean bool(JsonObject json, String key) {
        JsonElement field = json.get(key);
        if (field == null) return null;
        if (!field.isJsonPrimitive() || !field.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(key + " must be a boolean");
        }
        return field.getAsBoolean();
    }

    private static void checkFields(JsonObject json, Set<String> allowed) {
        for (String key : json.keySet()) {
            if (!allowed.contains(key)) throw new IllegalArgumentException("Unknown damage rule field " + key);
        }
    }
}
