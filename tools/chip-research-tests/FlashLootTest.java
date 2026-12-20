package com.merlinkitsune.astral_dice.loot;

import net.minecraft.util.RandomSource;
import java.util.Arrays;

public final class FlashLootTest {
    private static void check(boolean pass, String key) {
        if (!pass) throw new AssertionError(key);
    }

    public static void run() {
        String extra = "tree:chests/relic, mod:treasure ";
        for (String id : new String[]{"tree:chests/relic", "mod:treasure", "minecraft:chests/end_city_treasure",
                "minecraft:chests/nether_bridge", "minecraft:chests/bastion_other", "minecraft:chests/stronghold_library"}) {
            check(MysteryFlashLoot.rare(id, extra), "rare " + id);
        }
        check(!MysteryFlashLoot.rare("minecraft:chests/village/village_weaponsmith", extra), "village");
        check(!MysteryFlashLoot.rare("other:chests/end_city_treasure", extra), "namespace");
        RandomSource rng = RandomSource.create(751306L);
        int[] ordinary = new int[5], rare = new int[5];
        for (int i = 0; i < 1_000_000; i++) {
            int first = MysteryFlashLoot.roll(rng, false, .08);
            int second = MysteryFlashLoot.roll(rng, true, .15);
            if (first != -1) ordinary[first]++;
            if (second != -1) rare[second]++;
        }
        check(ordinary[4] == 0, "ordinary chest gave a neon drive");
        check(Math.abs(rare[4] - 15000) < 750, "neon distribution");
        for (int i = 0; i < 4; i++) {
            check(Math.abs(ordinary[i] - 20000) < 1000, "ordinary weighting");
            check(Math.abs(rare[i] - 33750) < 1200, "rare weighting");
        }
        check(MysteryFlashLoot.roll(rng, true, 0) == -1 && MysteryFlashLoot.roll(rng, false, 1) >= 0, "config bounds");
        System.out.println("PASS 1M rolls per pool, ordinary " + Arrays.toString(ordinary) + ", rare " + Arrays.toString(rare));
    }
}
