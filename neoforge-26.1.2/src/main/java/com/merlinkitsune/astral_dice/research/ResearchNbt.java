package com.merlinkitsune.astral_dice.research;

import net.minecraft.nbt.CompoundTag;

import java.util.Set;

final class ResearchNbt {
    private ResearchNbt() {}

    static int number(CompoundTag tag, String key) { return tag.getIntOr(key, 0); }
    static long ticks(CompoundTag tag, String key) { return tag.getLongOr(key, 0L); }
    static String text(CompoundTag tag, String key) { return tag.getStringOr(key, ""); }
    static Set<String> keys(CompoundTag tag) { return tag.keySet(); }
}
