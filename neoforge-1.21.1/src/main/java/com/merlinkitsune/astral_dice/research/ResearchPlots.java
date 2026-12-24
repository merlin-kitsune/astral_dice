package com.merlinkitsune.astral_dice.research;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.core.HolderLookup;

/** Per-dimension ownership of standing quest crops. Only a player's journal stores credit. */
final class ResearchPlots extends SavedData {
    private static final Factory<ResearchPlots> FACTORY = new Factory<>(
            () -> new ResearchPlots(new CompoundTag()), (tag, provider) -> new ResearchPlots(tag), null);

    private final CompoundTag plots;

    private ResearchPlots(CompoundTag plots) {
        this.plots = plots;
    }

    static ResearchPlots get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "astral_dice_research_plots");
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return plots.copy();
    }

    void plant(long pos, String planter) {
        String key = Long.toString(pos);
        if (planter == null && !plots.contains(key)) return;
        if (planter == null) plots.remove(key);
        else plots.putString(key, planter);
        setDirty();
    }

    boolean owns(long pos, String planter) {
        String key = Long.toString(pos);
        return plots.contains(key) && planter.equals(ResearchNbt.text(plots, key));
    }

    boolean harvest(long pos, String planter) {
        String key = Long.toString(pos);
        if (!plots.contains(key)) return false;
        boolean own = planter.equals(ResearchNbt.text(plots, key));
        plots.remove(key);
        setDirty();
        return own;
    }

    void placeOre(long pos) {
        String key = "ore:" + pos;
        if (plots.contains(key)) return;
        plots.putBoolean(key, true);
        setDirty();
    }

    boolean consumeOre(long pos) {
        String key = "ore:" + pos;
        if (!plots.contains(key)) return false;
        plots.remove(key);
        setDirty();
        return true;
    }
}
