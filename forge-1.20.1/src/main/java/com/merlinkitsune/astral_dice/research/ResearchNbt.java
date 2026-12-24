package com.merlinkitsune.astral_dice.research;

import net.minecraft.nbt.CompoundTag;

import java.util.Set;

final class ResearchNbt {
    private ResearchNbt() {}

    static int number(CompoundTag tag, String key) { return tag.getInt(key); }
    static long ticks(CompoundTag tag, String key) { return tag.getLong(key); }
    static String text(CompoundTag tag, String key) { return tag.getString(key); }
    static Set<String> keys(CompoundTag tag) { return tag.getAllKeys(); }
}
