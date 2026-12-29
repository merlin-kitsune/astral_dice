package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.starengine.api.astral.guide.GuideChapter;
import com.merlinkitsune.starengine.api.astral.guide.GuideEntry;
import com.merlinkitsune.starengine.api.astral.guide.GuideSource;
import com.merlinkitsune.starengine.api.astral.guide.MimiGuideApi;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Thread-safe registry for addon chapters and entries in Mimi's Design Guide.
 *
 * <p>Pure Java with zero client-only or Minecraft imports so setup code can register entries on
 * either logical side before {@link #freeze()} is called.
 */
public final class AddonGuideRegistry implements MimiGuideApi {
    public static final String BUILTIN_SOURCE_ID = "astral_dice";
    public static final String ALL_FILTER_ID = "all";
    public static final List<String> BUILTIN_CHAPTER_KEYS = List.of(
            "cover",
            "dice",
            "signs",
            "cards",
            "chips",
            "combat",
            "statuses",
            "events",
            "party",
            "shops",
            "anvil",
            "terminal",
            "materials",
            "advancements",
            "terms"
    );

    public static final AddonGuideRegistry INSTANCE = new AddonGuideRegistry();

    private final Map<String, GuideSource> sources = new LinkedHashMap<>();
    private final Map<String, GuideChapter> chapters = new LinkedHashMap<>();
    private final Map<String, GuideEntry> entries = new LinkedHashMap<>();
    private volatile List<GuideSource> sourceSnapshot = List.of();
    private volatile List<GuideChapter> chapterSnapshot = List.of();
    private volatile List<GuideEntry> entrySnapshot = List.of();
    private volatile boolean frozen;

    AddonGuideRegistry() {
    }

    @Override
    public synchronized void registerSource(GuideSource source) {
        requireMutable();
        Objects.requireNonNull(source, "source");
        String id = source.sourceId();
        if (BUILTIN_SOURCE_ID.equals(id) || ALL_FILTER_ID.equals(id)) {
            throw new IllegalArgumentException("Reserved guide sourceId: " + id);
        }
        if (sources.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate guide sourceId: " + id);
        }
        sources.put(id, source);
        sourceSnapshot = List.copyOf(sources.values());
    }

    @Override
    public synchronized void registerChapter(GuideChapter chapter) {
        requireMutable();
        Objects.requireNonNull(chapter, "chapter");
        if (!sources.containsKey(chapter.sourceId())) {
            throw new IllegalArgumentException("Unregistered guide sourceId: " + chapter.sourceId());
        }
        String id = chapter.chapterId();
        if (BUILTIN_CHAPTER_KEYS.contains(id)) {
            throw new IllegalArgumentException("Reserved built-in guide chapterId: " + id);
        }
        if (chapters.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate guide chapterId: " + id);
        }
        chapters.put(id, chapter);
        chapterSnapshot = List.copyOf(chapters.values());
    }

    @Override
    public synchronized void registerEntry(GuideEntry entry) {
        requireMutable();
        Objects.requireNonNull(entry, "entry");
        if (!sources.containsKey(entry.sourceId())) {
            throw new IllegalArgumentException("Unregistered guide sourceId: " + entry.sourceId());
        }
        String id = entry.entryId();
        if (entries.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate guide entryId: " + id);
        }
        entries.put(id, entry);
        entrySnapshot = List.copyOf(entries.values());
    }

    @Override
    public List<GuideSource> sources() {
        return sourceSnapshot;
    }

    @Override
    public List<GuideChapter> chapters() {
        return chapterSnapshot;
    }

    @Override
    public List<GuideEntry> entries() {
        return entrySnapshot;
    }

    public synchronized void freeze() {
        frozen = true;
    }

    @Override
    public boolean isFrozen() {
        return frozen;
    }

    private void requireMutable() {
        if (frozen) {
            throw new IllegalStateException("Mimi guide registry is frozen");
        }
    }
}
