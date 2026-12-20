package com.merlinkitsune.astral_dice.compat.bountiful;

import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Optional adapter for Bountiful 6 (Forge) and 8 (NeoForge). Runs once per data reload. */
public final class BountifulReload {
    private static final Logger LOGGER = LoggerFactory.getLogger(BountifulReload.class);

    private BountifulReload() {
    }

    public static void finish(ClassLoader bountifulLoader, boolean neoForge, Path bountiful, Path astral,
                              Map<String, Path> addons, Predicate<String> eligibleAddonItem) {
        try {
            var data = BountifulPoolPolicy.load(bountiful, astral, addons, eligibleAddonItem);
            var formatClass = Class.forName("io.ejekta.bountiful.config.JsonFormats", true, bountifulLoader);
            Object formats = formatClass.getField("INSTANCE").get(null);
            Object json = formatClass.getMethod(neoForge ? "getDataPack" : "getHand").invoke(formats);
            var decoder = Class.forName("kotlinx.serialization.DeserializationStrategy", false, bountifulLoader);
            var jsonClass = Class.forName("kotlinx.serialization.json.Json", false, bountifulLoader);
            Method decode = jsonClass.getMethod("decodeFromString", decoder, String.class);
            var poolType = Class.forName("io.ejekta.bountiful.data.Pool", true, bountifulLoader);
            var decreeType = Class.forName("io.ejekta.bountiful.data.Decree", true, bountifulLoader);

            Map<String, Object> pools = decode(data.pools(), poolType, json, decode, true);
            data.addonObjectives().retainAll(pools.keySet());
            data.addonRewards().retainAll(pools.keySet());
            for (JsonObject decree : data.decrees().values()) {
                BountifulPoolPolicy.include(decree, "objectives", "_all_objs", "astral_objs", data.addonObjectives());
                BountifulPoolPolicy.include(decree, "rewards", "_all_rews", "astral_rews", data.addonRewards());
            }
            Map<String, Object> decrees = decode(data.decrees(), decreeType, json, decode, false);

            var contentClass = Class.forName("io.ejekta.bountiful.content.BountifulContent", true, bountifulLoader);
            Object content = contentClass.getField("INSTANCE").get(null);
            Object liveDecrees = contentClass.getMethod("getDecrees").invoke(content);
            if (neoForge) {
                // This also rebuilds Bountiful's pool and entry indexes.
                contentClass.getMethod("populatePools", List.class).invoke(content, List.copyOf(pools.values()));
            } else {
                replaceList(contentClass.getMethod("getPools").invoke(content), pools);
            }
            replaceList(liveDecrees, decrees);
            LOGGER.info("Applied Astral Dice bounty rules to {} pools and {} decrees", pools.size(), decrees.size());
        } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError error) {
            LOGGER.error("Could not apply Astral Dice bounty rules", error);
        }
    }

    private static Map<String, Object> decode(Map<String, JsonObject> definitions, Class<?> type, Object json,
                                              Method decode, boolean pool) throws ReflectiveOperationException {
        Object companion = type.getField("Companion").get(null);
        Object serializer = companion.getClass().getMethod("serializer").invoke(companion);
        Method canLoad = type.getMethod("getCanLoad");
        Method setId = type.getMethod(pool ? "setup" : "setId", String.class);
        Method finish = pool ? type.getMethod("finishMergedSetup") : null;
        Map<String, Object> values = new LinkedHashMap<>();
        for (var entry : definitions.entrySet()) {
            String id = entry.getKey();
            try {
                Object value = decode.invoke(json, serializer, entry.getValue().toString());
                if (!(boolean) canLoad.invoke(value)) {
                    continue;
                }
                setId.invoke(value, id);
                if (finish != null) {
                    finish.invoke(value);
                }
                values.put(id, value);
            } catch (ReflectiveOperationException error) {
                if (!id.contains("/")) {
                    throw error;
                }
                LOGGER.warn("Ignoring invalid addon bounty pool {}", id, error);
            }
        }
        return values;
    }

    @SuppressWarnings("unchecked")
    private static void replaceList(Object target, Map<String, Object> replacement) {
        List<Object> list = (List<Object>) target;
        list.clear();
        list.addAll(replacement.values());
    }
}
