package com.merlinkitsune.astral_dice.loot;

import com.merlinkitsune.astral_dice.config.ModCommonConfig;
import com.merlinkitsune.astral_dice.research.ResearchTopic;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;

/** Rolled by LootTable.fill only. Nested loot tables, vault rewards and /loot give never roll again. */
public final class MysteryFlashLoot {
    private static final Set<String> RARE = Set.of(
            "minecraft:chests/nether_bridge", "minecraft:chests/end_city_treasure",
            "minecraft:chests/bastion_bridge", "minecraft:chests/bastion_hoglin_stable",
            "minecraft:chests/bastion_other", "minecraft:chests/bastion_treasure",
            "minecraft:chests/stronghold_corridor", "minecraft:chests/stronghold_crossing",
            "minecraft:chests/stronghold_library");

    private MysteryFlashLoot() {}

    static boolean rare(String table, String extra) {
        if (RARE.contains(table)) return true;
        if (!extra.isBlank()) {
            for (String id : extra.split(",")) if (table.equals(id.trim())) return true;
        }
        return false;
    }

    static int roll(RandomSource random, boolean rare, double chance) {
        if (chance <= 0 || random.nextDouble() >= chance) return -1;
        if (rare && random.nextInt(10) == 0) return 4;
        return random.nextInt(4);
    }

    public static void append(String table, RandomSource random, List<ItemStack> loot) {
        boolean rare = rare(table, ModCommonConfig.MYSTERY_FLASH_RARE_TABLES.get());
        double chance = (rare ? ModCommonConfig.MYSTERY_FLASH_RARE_CHANCE : ModCommonConfig.MYSTERY_FLASH_CHEST_CHANCE).get();
        int index = roll(random, rare, chance);
        if (index >= 0) loot.add(new ItemStack(ResearchTopic.ALL.get(index).flash.get()));
    }

    /** Retain a rolled flash if vanilla has to truncate the shuffled list. Buried treasure keeps priority. */
    public static void keepFlash(List<ItemStack> loot, int slots) {
        if (slots < 1 || loot.size() <= slots) return;
        for (int i = slots; i < loot.size(); i++) {
            if (ResearchTopic.flashOf(loot.get(i)) != null) {
                loot.add(0, loot.remove(i));
                return;
            }
        }
    }
}
