package com.merlinkitsune.astral_dice.advancement;

import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementRequirements;
import java.util.Set;

final class Setup {
    static AdvancementProgress progress(Set<String> keys) {
        var progress = new AdvancementProgress();
        progress.update(AdvancementRequirements.allOf(keys));
        return progress;
    }
}
