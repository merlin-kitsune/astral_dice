package com.merlinkitsune.astral_dice.advancement;

import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.Criterion;
import java.util.HashMap;
import java.util.Set;

final class Setup {
    static AdvancementProgress progress(Set<String> keys) {
        var progress = new AdvancementProgress();
        var criteria = new HashMap<String, Criterion>();
        for (String key : keys) criteria.put(key, null);
        progress.update(criteria, keys.stream().map(key -> new String[]{key}).toArray(String[][]::new));
        return progress;
    }
}
