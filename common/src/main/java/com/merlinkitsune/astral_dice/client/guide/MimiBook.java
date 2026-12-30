package com.merlinkitsune.astral_dice.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.merlinkitsune.starengine.api.astral.guide.GuideChapter;
import com.merlinkitsune.starengine.api.astral.guide.GuideEntry;
import com.merlinkitsune.starengine.api.astral.guide.GuideSource;
import com.merlinkitsune.starengine.api.astral.guide.MimiGuideApi;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

final class MimiBook {
    private static final Logger LOG = Logger.getLogger(MimiBook.class.getName());
    private static final String BUILTIN_SOURCE = AddonGuideRegistry.BUILTIN_SOURCE_ID;
    private static final String ALL_SOURCES = AddonGuideRegistry.ALL_FILTER_ID;
    private static final List<String> BUILTIN_KEYS = AddonGuideRegistry.BUILTIN_CHAPTER_KEYS;
    private static final Comparator<ChapterDraft> CHAPTER_ORDER =
            Comparator.comparingInt((ChapterDraft c) -> c.order).thenComparing(c -> c.key);
    private static final Comparator<ArticleDraft> ENTRY_ORDER =
            Comparator.comparingInt((ArticleDraft a) -> a.order).thenComparing(a -> a.orderId);

    interface Source {
        InputStream open(String name) throws IOException;

        default InputStream open(String namespace, String path) throws IOException {
            if (namespace == null || namespace.isBlank() || BUILTIN_SOURCE.equals(namespace)) {
                return open(path);
            }
            if (path != null && path.indexOf(':') >= 0) {
                return open(path);
            }
            return open(namespace + ":" + path);
        }

        default InputStream openNamespaced(String defaultNamespace, String ref) throws IOException {
            int colon = ref.indexOf(':');
            if (colon > 0) {
                return open(ref.substring(0, colon), ref.substring(colon + 1));
            }
            return open(defaultNamespace, ref);
        }
    }

    record SourceInfo(String sourceId, String label, String resourceNamespace) {}

    record Chapter(String key, String sourceId, String title, String cover, int start, int builtinChapter) {
        Chapter(String title, String cover, int start) {
            this(BUILTIN_SOURCE + ":" + start, BUILTIN_SOURCE, title, cover, start, start);
        }
        boolean isBuiltin() { return builtinChapter >= 0; }
    }

    record Article(int index, int chapter, String section, String title, String icon, String id,
                   String left, String right, int see, String terms, JsonObject data,
                   String key, String sourceId, int builtinIndex, int builtinChapter,
                   String itemId, String gateType, String gateId) {
        Article(int index, int chapter, String section, String title, String icon, String id,
                String left, String right, int see, String terms, JsonObject data) {
            this(index, chapter, section, title, icon, id, left, right, see, terms, data,
                    id.isEmpty() ? BUILTIN_SOURCE + ":ch" + chapter + "/idx" + index : BUILTIN_SOURCE + ":" + id,
                    BUILTIN_SOURCE, index, chapter, id.isEmpty() ? "" : BUILTIN_SOURCE + ":" + id, "", "");
        }
        boolean isBuiltin() { return BUILTIN_SOURCE.equals(sourceId); }
        int page() { return 2 * index + 1; }
        String field(String name) {
            if (!data.has(name)) return "";
            JsonElement el = data.get(name);
            return el != null && el.isJsonPrimitive() ? el.getAsString() : "";
        }
        JsonArray pairs(String name) {
            if (!data.has(name)) return new JsonArray();
            JsonElement el = data.get(name);
            return el != null && el.isJsonArray() ? el.getAsJsonArray() : new JsonArray();
        }
        int rank(String word) {
            return title.equalsIgnoreCase(word) ? 0 : title.toLowerCase(Locale.ROOT).contains(word) ? 1
                    : field("kw").toLowerCase(Locale.ROOT).contains(word) ? 2 : 3;
        }
    }

    record Status(String name, String icon, String ref, String summary, int target) {}
    enum Mode { READ, GROUP, SEARCH, MARKS }
    record Place(Mode mode, int index, int chapter, String filter) {
        static Place read(int index) { return new Place(Mode.READ, index, 0, ""); }
        static Place group(int chapter) { return new Place(Mode.GROUP, 0, chapter, ""); }
        Place at(int page) { return new Place(mode, page, chapter, filter); }
    }
    private record NavState(Place place, int tocPage) {}

    private static final class ChapterDraft {
        final String key;
        final String sourceId;
        final String resourceNamespace;
        final String title;
        final String cover;
        final int builtinChapter;
        final String afterChapterId;
        final int order;
        final List<ArticleDraft> rows = new ArrayList<>();

        ChapterDraft(String key, String sourceId, String resourceNamespace, String title, String cover,
                     int builtinChapter, String afterChapterId, int order) {
            this.key = key;
            this.sourceId = sourceId;
            this.resourceNamespace = resourceNamespace;
            this.title = title;
            this.cover = cover;
            this.builtinChapter = builtinChapter;
            this.afterChapterId = afterChapterId;
            this.order = order;
        }

        boolean isBuiltin() { return builtinChapter >= 0; }
    }

    private static final class ArticleDraft {
        final String key;
        final String sourceId;
        final String orderId;
        final String bareEntryId;
        final String section;
        final String title;
        final String icon;
        final String id;
        final String itemId;
        final String left;
        final String right;
        final int builtinSee;
        final String stringSee;
        final int builtinIndex;
        final int builtinChapter;
        final String afterEntryId;
        final int order;
        final String gateType;
        final String gateId;
        final String terms;
        final JsonObject data;

        ArticleDraft(String key, String sourceId, String orderId, String bareEntryId, String section,
                     String title, String icon, String id, String itemId, String left, String right,
                     int builtinSee, String stringSee, int builtinIndex, int builtinChapter,
                     String afterEntryId, int order, String gateType, String gateId, String terms, JsonObject data) {
            this.key = key;
            this.sourceId = sourceId;
            this.orderId = orderId;
            this.bareEntryId = bareEntryId;
            this.section = section;
            this.title = title;
            this.icon = icon;
            this.id = id;
            this.itemId = itemId;
            this.left = left;
            this.right = right;
            this.builtinSee = builtinSee;
            this.stringSee = stringSee;
            this.builtinIndex = builtinIndex;
            this.builtinChapter = builtinChapter;
            this.afterEntryId = afterEntryId;
            this.order = order;
            this.gateType = gateType;
            this.gateId = gateId;
            this.terms = terms;
            this.data = data;
        }

        boolean isBuiltin() { return builtinIndex >= 0; }
    }

    record Ui(
            String bookTitle, String bookSubtitle,
            String tabCover, String tabToc, String tabChapter, String tabStatus,
            String tabSearch, String tabMarks, String tabBack, String tabClose,
            String tabMarkAdd, String tabMarkRemove, String tabSection, String tabPrev, String tabNext,
            String searchPlaceholder, String searchModalTitle, String searchModalHint,
            String searchEmptyTitle, String searchEmptyHint,
            String marksEmptyTitle, String marksEmptyHint,
            String keyHintPrefix, String allSections,
            String headingCover, String headingOpen, String headingToc, String headingTocMain,
            String headingTocLeft, String headingTocRight, String headingFaq,
            String headingStatusQuick, String headingStatusPage, String headingStatusFoot,
            String headingChapterIndex, String headingMarks, String headingSearch,
            String headingConditions, String headingUpgradeRecipe, String headingRecipe,
            String headingCards, String headingChips, String headingEvents,
            String headingTerminal, String headingAdvancements, String headingDetail,
            String footerToc, String footerCover, String footerBackToc,
            String footerPageStart, String footerIndexSuffix, String footerCount,
            String faq1, String faq2, String faq3,
            String lockedShort, String lockedChipRedacted, String lockedChipHint,
            String lockedAdvTitle, String lockedAdvHint, String lockedPermitBanner,
            String shapeless, String seeAlso, String statusChipLink, String questLink, String researchLink,
            List<String> effects
    ) {
        static Ui from(JsonObject o) {
            var eff = new ArrayList<String>();
            for (var el : o.getAsJsonArray("effects")) eff.add(el.getAsString());
            return new Ui(
                    str(o, "book_title"), str(o, "book_subtitle"),
                    str(o, "tab_cover"), str(o, "tab_toc"), str(o, "tab_chapter"), str(o, "tab_status"),
                    str(o, "tab_search"), str(o, "tab_marks"), str(o, "tab_back"), str(o, "tab_close"),
                    str(o, "tab_mark_add"), str(o, "tab_mark_remove"), str(o, "tab_section"), str(o, "tab_prev"), str(o, "tab_next"),
                    str(o, "search_placeholder"), str(o, "search_modal_title"), str(o, "search_modal_hint"),
                    str(o, "search_empty_title"), str(o, "search_empty_hint"),
                    str(o, "marks_empty_title"), str(o, "marks_empty_hint"),
                    str(o, "key_hint_prefix"), str(o, "all_sections"),
                    str(o, "heading_cover"), str(o, "heading_open"), str(o, "heading_toc"), str(o, "heading_toc_main"),
                    str(o, "heading_toc_left"), str(o, "heading_toc_right"), str(o, "heading_faq"),
                    str(o, "heading_status_quick"), str(o, "heading_status_page"), str(o, "heading_status_foot"),
                    str(o, "heading_chapter_index"), str(o, "heading_marks"), str(o, "heading_search"),
                    str(o, "heading_conditions"), str(o, "heading_upgrade_recipe"), str(o, "heading_recipe"),
                    str(o, "heading_cards"), str(o, "heading_chips"), str(o, "heading_events"),
                    str(o, "heading_terminal"), str(o, "heading_advancements"), str(o, "heading_detail"),
                    str(o, "footer_toc"), str(o, "footer_cover"), str(o, "footer_back_toc"),
                    str(o, "footer_page_start"), str(o, "footer_index_suffix"), str(o, "footer_count"),
                    str(o, "faq_1"), str(o, "faq_2"), str(o, "faq_3"),
                    str(o, "locked_short"), str(o, "locked_chip_redacted"), str(o, "locked_chip_hint"),
                    str(o, "locked_adv_title"), str(o, "locked_adv_hint"), str(o, "locked_permit_banner"),
                    str(o, "shapeless"), str(o, "see_also"), str(o, "status_chip_link"), str(o, "quest_link"), str(o, "research_link"),
                    List.copyOf(eff)
            );
        }
        private static String str(JsonObject o, String key) { return o.get(key).getAsString(); }
        String statusPage(int current, int total) { return String.format(Locale.ROOT, headingStatusPage, current, total); }
        String statusFoot(int num) { return String.format(Locale.ROOT, headingStatusFoot, num); }
        String pageStart(int page) { return String.format(Locale.ROOT, footerPageStart, page); }
        String indexSuffix(String chapter) { return String.format(Locale.ROOT, footerIndexSuffix, chapter); }
        String count(int n) { return String.format(Locale.ROOT, footerCount, n); }
        String seeAlsoText(String title) { return String.format(Locale.ROOT, seeAlso, title); }
        String statusChipText(String name) { return String.format(Locale.ROOT, statusChipLink, name); }
        String questText(String title) { return String.format(Locale.ROOT, questLink, title); }
        String researchText(String title) { return String.format(Locale.ROOT, researchLink, title); }
    }

    static String normalizeLocale(String code) {
        if (code == null || code.isBlank()) return "en_us";
        String lc = code.toLowerCase(Locale.ROOT);
        if (lc.startsWith("zh_tw") || lc.startsWith("zh_hk") || lc.startsWith("zh_mo") || lc.equals("lzh")) return "zh_tw";
        if (lc.startsWith("zh")) return "zh_cn";
        if (lc.startsWith("ja")) return "ja_jp";
        return "en_us";
    }

    final String locale;
    final Ui ui;
    final List<Chapter> chapters = new ArrayList<>();
    final List<Article> articles = new ArrayList<>();
    final List<Status> statuses = new ArrayList<>();
    final Map<String, Integer> titles = new HashMap<>(), titlesLower = new HashMap<>(), items = new HashMap<>();
    final Map<String, Integer> keysToIndex = new HashMap<>();
    final JsonObject sprites;
    final Set<Integer> marks = new LinkedHashSet<>();
    final Set<String> bookmarkKeys = new LinkedHashSet<>();
    private final List<SourceInfo> addonSources;
    private final Map<String, SourceInfo> sourceInfoById = new LinkedHashMap<>();
    private final List<String> sourceFilterOrder;
    private final int builtinAtlas;
    private final int[] builtinToMerged;
    private final int[] builtinChapterToMerged;
    private final ArrayDeque<NavState> history = new ArrayDeque<>();
    private final Set<Integer> crossReferencedChips = new HashSet<>();
    private Pattern concealed;
    private Set<Integer> hidden = Set.of();
    private String sourceFilter = ALL_SOURCES;
    Place pos = Place.read(0);
    int tocPage;
    int lastRead;

    MimiBook(Source source) throws IOException {
        this(source, "zh_cn", null, (key, fallback) -> fallback);
    }

    MimiBook(Source source, String requestedLocale) throws IOException {
        this(source, requestedLocale, null, (key, fallback) -> fallback);
    }

    MimiBook(Source source, String requestedLocale, MimiGuideApi addons,
             BiFunction<String, String, String> translator) throws IOException {
        BiFunction<String, String, String> tr = translator != null ? translator : (key, fallback) -> fallback;
        String loc = normalizeLocale(requestedLocale);
        JsonObject canonical;
        try (var in = new InputStreamReader(source.open("content.json"), StandardCharsets.UTF_8)) {
            canonical = JsonParser.parseReader(in).getAsJsonObject();
        }
        JsonObject root = canonical;
        String chosen = "zh_cn";
        if (!loc.equals("zh_cn")) {
            try (var in = new InputStreamReader(source.open("content_" + loc + ".json"), StandardCharsets.UTF_8)) {
                root = JsonParser.parseReader(in).getAsJsonObject();
                chosen = loc;
            } catch (IOException missing) {
                // Fall back to canonical zh_cn content if a partial resource pack omits this locale.
                root = canonical;
                chosen = "zh_cn";
            }
        }
        locale = chosen;
        try (var in = new InputStreamReader(source.open("ui_strings.json"), StandardCharsets.UTF_8)) {
            var allUi = JsonParser.parseReader(in).getAsJsonObject();
            var section = allUi.has(locale) ? allUi.getAsJsonObject(locale) : allUi.getAsJsonObject("zh_cn");
            ui = Ui.from(section);
        }
        // Identify gated chips that are actually cross-referenced by name in another canonical zh_cn article.
        // Restricting redaction to those prevents short localized titles (e.g. EN "Target", JA "的") from corrupting unrelated prose.
        var canonRows = new ArrayList<JsonObject>();
        for (var chEl : canonical.getAsJsonArray("chapters")) {
            for (var rEl : chEl.getAsJsonObject().getAsJsonArray("rows")) {
                canonRows.add(rEl.getAsJsonObject());
            }
        }
        var crossReferencedBuiltin = new HashSet<Integer>();
        for (int ci = 0; ci < canonRows.size(); ci++) {
            var cr = canonRows.get(ci);
            if (cr.get("chapter").getAsInt() != 4 || !cr.has("gate") || cr.get("gate").getAsString().isEmpty()) continue;
            String ct = cr.get("title").getAsString();
            if (ct.isEmpty()) continue;
            for (int oi = 0; oi < canonRows.size(); oi++) {
                if (oi == ci) continue;
                var or = canonRows.get(oi);
                if (or.get("l").getAsString().contains(ct) || or.get("r").getAsString().contains(ct)
                        || or.get("title").getAsString().contains(ct) || or.get("kw").getAsString().contains(ct)
                        || or.get("ref").getAsString().contains(ct)) {
                    crossReferencedBuiltin.add(ci);
                    break;
                }
            }
        }
        sprites = root.has("sprites") ? root.getAsJsonObject("sprites") : canonical.getAsJsonObject("sprites");

        var builtinChapters = new ArrayList<ChapterDraft>();
        int builtinCount = 0;
        for (var element : root.getAsJsonArray("chapters")) {
            var chapter = element.getAsJsonObject();
            int h = builtinChapters.size();
            String chapterKey = h < BUILTIN_KEYS.size() ? BUILTIN_KEYS.get(h) : BUILTIN_SOURCE + ":" + h;
            var chDraft = new ChapterDraft(chapterKey, BUILTIN_SOURCE, BUILTIN_SOURCE,
                    chapter.get("title").getAsString(), chapter.get("cover").getAsString(), h, null, 0);
            for (var row : chapter.getAsJsonArray("rows")) {
                var a = row.getAsJsonObject();
                int i = builtinCount++;
                String title = a.get("title").getAsString(), id = a.get("id").getAsString();
                StringBuilder terms = new StringBuilder();
                for (String field : List.of("title", "kw", "id", "section", "l", "ref", "r")) {
                    // Hidden achievement names may occur in an unlocked parent's list of children.
                    if (h != 13 || !field.equals("r")) terms.append(a.get(field).getAsString()).append(' ');
                }
                if (a.has("grid")) for (var pair : a.getAsJsonArray("grid")) {
                    terms.append(pair.getAsJsonArray().get(0).getAsString()).append(' ');
                }
                if (a.has("shapeless") && a.get("shapeless").getAsBoolean()) terms.append(ui.shapeless());
                int see = a.get("go").getAsInt() / 2;
                if (a.get("page").getAsInt() != 2 * i + 1 || a.get("chapter").getAsInt() != h
                        || a.has("grid") && a.getAsJsonArray("grid").size() != 9) {
                    throw new IOException("Invalid spread " + i);
                }
                String key = id.isEmpty() ? BUILTIN_SOURCE + ":ch" + h + "/idx" + i : BUILTIN_SOURCE + ":" + id;
                String itemId = id.isEmpty() ? "" : BUILTIN_SOURCE + ":" + id;
                chDraft.rows.add(new ArticleDraft(
                        key, BUILTIN_SOURCE, key, id, a.get("section").getAsString(), title, a.get("ico").getAsString(),
                        id, itemId, a.get("l").getAsString(), a.get("r").getAsString(), see, "", i, h,
                        null, 0, "", "", terms.toString().toLowerCase(Locale.ROOT), a
                ));
            }
            builtinChapters.add(chDraft);
        }
        builtinAtlas = builtinCount;
        var rawStatuses = new ArrayList<Status>();
        for (var element : root.getAsJsonArray("status")) {
            var s = element.getAsJsonObject();
            rawStatuses.add(new Status(s.get("label").getAsString(), s.get("ico").getAsString(), s.get("ref").getAsString(),
                    s.get("summary").getAsString(), s.get("go").getAsInt() / 2));
        }
        if (builtinChapters.size() != 15 || builtinAtlas < 3 || rawStatuses.isEmpty()
                || builtinChapters.stream().flatMap(c -> c.rows.stream()).anyMatch(a -> a.builtinSee < 0 || a.builtinSee >= builtinAtlas)
                || rawStatuses.stream().anyMatch(s -> s.target < 0 || s.target >= builtinAtlas)) {
            throw new IOException("Invalid book index");
        }

        // Load registered addon sources, chapters, and entries (skipping any whose JSON is missing or invalid).
        var registeredSources = new LinkedHashMap<String, SourceInfo>();
        var loadedAddonChapters = new ArrayList<ChapterDraft>();
        var pendingAddonEntries = new ArrayList<PendingEntry>();
        var usedKeys = new HashSet<String>();
        for (var ch : builtinChapters) for (var r : ch.rows) usedKeys.add(r.key);

        if (addons != null && (!addons.chapters().isEmpty() || !addons.entries().isEmpty())) {
            for (GuideSource gs : addons.sources()) {
                String label = resolveLabel(tr, gs.displayNameKey(), gs.fallbackName(), gs.sourceId());
                registeredSources.put(gs.sourceId(), new SourceInfo(gs.sourceId(), label, gs.resourceNamespace()));
            }
            for (GuideChapter gc : addons.chapters()) {
                SourceInfo info = registeredSources.get(gc.sourceId());
                if (info == null) {
                    LOG.log(Level.WARNING, "Skipping guide chapter {0}: unregistered source {1}",
                            new Object[]{gc.chapterId(), gc.sourceId()});
                    continue;
                }
                ChapterDraft ch = loadAddonChapter(source, info, gc, loc, tr, usedKeys);
                if (ch != null) loadedAddonChapters.add(ch);
            }
        }

        List<ChapterDraft> mergedChapters = mergeChapters(builtinChapters, loadedAddonChapters);

        if (addons != null && !addons.entries().isEmpty()) {
            for (GuideEntry ge : addons.entries()) {
                SourceInfo info = registeredSources.get(ge.sourceId());
                if (info == null) {
                    LOG.log(Level.WARNING, "Skipping guide entry {0}: unregistered source {1}",
                            new Object[]{ge.entryId(), ge.sourceId()});
                    continue;
                }
                ChapterDraft target = findChapter(mergedChapters, ge.targetCategory());
                if (target == null) {
                    LOG.log(Level.WARNING, "Skipping guide entry {0}: target category {1} not found",
                            new Object[]{ge.entryId(), ge.targetCategory()});
                    continue;
                }
                ArticleDraft draft = loadAddonEntry(source, info, ge, loc, usedKeys);
                if (draft != null) pendingAddonEntries.add(new PendingEntry(target, draft));
            }
        }

        mergeEntriesIntoChapters(mergedChapters, pendingAddonEntries);

        // Emit final chapter/article indices and build remap tables.
        builtinToMerged = new int[builtinAtlas];
        java.util.Arrays.fill(builtinToMerged, -1);
        builtinChapterToMerged = new int[builtinChapters.size()];
        java.util.Arrays.fill(builtinChapterToMerged, -1);

        var finalDrafts = new ArrayList<ArticleDraft>();
        var activeAddonSourceIds = new LinkedHashSet<String>();
        for (int chIdx = 0; chIdx < mergedChapters.size(); chIdx++) {
            ChapterDraft ch = mergedChapters.get(chIdx);
            if (ch.builtinChapter >= 0 && ch.builtinChapter < builtinChapterToMerged.length) {
                builtinChapterToMerged[ch.builtinChapter] = chIdx;
            }
            int start = finalDrafts.size();
            chapters.add(new Chapter(ch.key, ch.sourceId, ch.title, ch.cover, start, ch.builtinChapter));
            for (ArticleDraft row : ch.rows) {
                int idx = finalDrafts.size();
                if (row.builtinIndex >= 0 && row.builtinIndex < builtinToMerged.length) {
                    builtinToMerged[row.builtinIndex] = idx;
                } else {
                    activeAddonSourceIds.add(row.sourceId);
                }
                finalDrafts.add(row);
                keysToIndex.putIfAbsent(row.key, idx);
                titles.putIfAbsent(row.title, idx);
                titlesLower.putIfAbsent(row.title.toLowerCase(Locale.ROOT), idx);
                if (!row.id.isEmpty()) items.putIfAbsent(row.id, idx);
                if (!row.itemId.isEmpty()) items.putIfAbsent(row.itemId, idx);
                if (!row.bareEntryId.isEmpty()) items.putIfAbsent(row.sourceId + ":" + row.bareEntryId, idx);
            }
        }

        for (int idx = 0; idx < finalDrafts.size(); idx++) {
            ArticleDraft d = finalDrafts.get(idx);
            int chIdx = findArticleChapter(idx);
            int see = -1;
            if (d.isBuiltin()) {
                see = resolveBuiltin(d.builtinSee);
            } else if (!d.stringSee.isEmpty()) {
                see = resolveSeeLink(d.stringSee, d.sourceId);
            }
            articles.add(new Article(
                    idx, chIdx, d.section, d.title, d.icon, d.id, d.left, d.right, see, d.terms, d.data,
                    d.key, d.sourceId, d.builtinIndex, d.builtinChapter, d.itemId, d.gateType, d.gateId
            ));
        }

        for (Status s : rawStatuses) {
            int remapped = resolveBuiltin(s.target);
            statuses.add(new Status(s.name, s.icon, s.ref, s.summary, remapped));
        }
        for (int bi : crossReferencedBuiltin) {
            int merged = resolveBuiltin(bi);
            if (merged >= 0) crossReferencedChips.add(merged);
        }

        var activeList = new ArrayList<SourceInfo>();
        for (String sid : activeAddonSourceIds) {
            SourceInfo info = registeredSources.get(sid);
            if (info != null) {
                activeList.add(info);
                sourceInfoById.put(sid, info);
            }
        }
        addonSources = List.copyOf(activeList);
        if (addonSources.isEmpty()) {
            sourceFilterOrder = List.of();
        } else {
            var order = new ArrayList<String>();
            order.add(ALL_SOURCES);
            order.add(BUILTIN_SOURCE);
            for (var info : addonSources) order.add(info.sourceId());
            sourceFilterOrder = List.copyOf(order);
        }
    }

    private record PendingEntry(ChapterDraft target, ArticleDraft draft) {}

    private int findArticleChapter(int articleIndex) {
        int ch = 0;
        for (int i = 1; i < chapters.size(); i++) {
            if (chapters.get(i).start() <= articleIndex) ch = i;
            else break;
        }
        return ch;
    }

    private static String resolveLabel(BiFunction<String, String, String> tr, String key, String fallback, String defaultId) {
        String base = (fallback == null || fallback.isBlank()) ? defaultId : fallback;
        String resolved = tr.apply(key, base);
        return (resolved == null || resolved.isBlank()) ? base : resolved;
    }

    private static String normalizeAddonIcon(String raw, String namespace, String fallbackItemId, JsonObject sprites) {
        String icon = raw == null ? "" : raw.strip();
        if (icon.isEmpty()) {
            if (fallbackItemId != null && !fallbackItemId.isBlank()) {
                int colon = fallbackItemId.indexOf(':');
                if (colon > 0) {
                    return fallbackItemId.substring(0, colon) + ":textures/item/"
                            + fallbackItemId.substring(colon + 1) + ".png";
                }
            }
            return "star";
        }
        if (sprites != null && sprites.has(icon)) return icon;
        if (icon.indexOf(':') >= 0) return icon;
        if (icon.indexOf('/') >= 0) return namespace + ":" + icon;
        return icon;
    }

    private static JsonObject copyWithNormalizedIcons(JsonObject raw, String namespace, JsonObject sprites) {
        JsonObject out = raw.deepCopy();
        for (String field : List.of("large", "actor")) {
            if (out.has(field) && out.get(field).isJsonPrimitive()) {
                String v = out.get(field).getAsString();
                if (!v.isBlank()) {
                    out.addProperty(field, normalizeAddonIcon(v, namespace, null, sprites));
                }
            }
        }
        for (String arrField : List.of("grid", "supply", "stages")) {
            if (!out.has(arrField) || !out.get(arrField).isJsonArray()) continue;
            for (var el : out.getAsJsonArray(arrField)) {
                if (!el.isJsonArray()) continue;
                var pair = el.getAsJsonArray();
                if (pair.size() >= 2 && pair.get(1).isJsonPrimitive()) {
                    String v = pair.get(1).getAsString();
                    if (!v.isBlank()) {
                        pair.set(1, new com.google.gson.JsonPrimitive(normalizeAddonIcon(v, namespace, null, sprites)));
                    }
                }
            }
        }
        if (out.has("altar") && out.get("altar").isJsonObject()) {
            JsonObject altar = out.getAsJsonObject("altar");
            if (altar.has("power_icon") && altar.get("power_icon").isJsonPrimitive()) {
                String v = altar.get("power_icon").getAsString();
                if (!v.isBlank()) {
                    altar.addProperty("power_icon", normalizeAddonIcon(v, namespace, null, sprites));
                }
            }
            if (altar.has("result") && altar.get("result").isJsonArray()) {
                var res = altar.getAsJsonArray("result");
                if (res.size() >= 2 && res.get(1).isJsonPrimitive()) {
                    String v = res.get(1).getAsString();
                    if (!v.isBlank()) {
                        res.set(1, new com.google.gson.JsonPrimitive(normalizeAddonIcon(v, namespace, null, sprites)));
                    }
                }
            }
            if (altar.has("ingredients") && altar.get("ingredients").isJsonArray()) {
                for (var el : altar.getAsJsonArray("ingredients")) {
                    if (!el.isJsonArray()) continue;
                    var pair = el.getAsJsonArray();
                    if (pair.size() >= 2 && pair.get(1).isJsonPrimitive()) {
                        String v = pair.get(1).getAsString();
                        if (!v.isBlank()) {
                            pair.set(1, new com.google.gson.JsonPrimitive(normalizeAddonIcon(v, namespace, null, sprites)));
                        }
                    }
                }
            }
        }
        return out;
    }

    private static String optStr(JsonObject obj, String key) {
        if (!obj.has(key)) return "";
        JsonElement el = obj.get(key);
        return el != null && el.isJsonPrimitive() ? el.getAsString() : "";
    }

    private static String uniqueKey(String preferred, Set<String> usedKeys) {
        if (usedKeys.add(preferred)) return preferred;
        int n = 2;
        while (!usedKeys.add(preferred + "_" + n)) n++;
        return preferred + "_" + n;
    }

    private JsonObject openLocalizedJson(Source source, String defaultNamespace, String jsonBasePath, String loc) {
        String ns = defaultNamespace;
        String base = jsonBasePath.strip();
        int colon = base.indexOf(':');
        if (colon > 0) {
            ns = base.substring(0, colon);
            base = base.substring(colon + 1);
        }
        while (base.startsWith("/")) base = base.substring(1);
        if (base.endsWith(".json")) base = base.substring(0, base.length() - 5);
        if (base.isEmpty()) return null;

        var candidates = new LinkedHashSet<String>();
        if (!loc.equals("zh_cn")) candidates.add(base + "_" + loc + ".json");
        candidates.add(base + ".json");
        if (!loc.equals("zh_cn")) candidates.add(base + "_zh_cn.json");
        candidates.add(base + "/" + loc + ".json");
        if (!loc.equals("zh_cn")) candidates.add(base + "/zh_cn.json");

        for (String path : candidates) {
            try (InputStream raw = source.open(ns, path);
                 var reader = new InputStreamReader(raw, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (parsed != null && parsed.isJsonObject()) return parsed.getAsJsonObject();
                LOG.log(Level.WARNING, "Guide JSON {0}:{1} is not an object", new Object[]{ns, path});
                return null;
            } catch (IOException missing) {
                // Probe next locale fallback.
            } catch (RuntimeException badJson) {
                LOG.log(Level.WARNING, "Invalid guide JSON " + ns + ":" + path, badJson);
                return null;
            }
        }
        return null;
    }

    private ChapterDraft loadAddonChapter(Source source, SourceInfo info, GuideChapter gc, String loc,
                                          BiFunction<String, String, String> tr, Set<String> usedKeys) {
        JsonObject obj = openLocalizedJson(source, info.resourceNamespace(), gc.jsonBasePath(), loc);
        if (obj == null || !obj.has("rows") || !obj.get("rows").isJsonArray()) {
            LOG.log(Level.WARNING, "Skipping guide chapter {0}: missing or invalid JSON at {1}:{2}",
                    new Object[]{gc.chapterId(), info.resourceNamespace(), gc.jsonBasePath()});
            return null;
        }
        String jsonTitle = optStr(obj, "title");
        String title = jsonTitle.isBlank() ? resolveLabel(tr, gc.titleKey(), gc.chapterId(), gc.chapterId()) : jsonTitle;
        String rawCover = optStr(obj, "cover");
        if (rawCover.isBlank()) rawCover = gc.coverTexture();
        String cover = normalizeAddonIcon(rawCover, info.resourceNamespace(), null, sprites);
        var draft = new ChapterDraft(gc.chapterId(), gc.sourceId(), info.resourceNamespace(),
                title, cover, -1, gc.afterChapterId(), gc.order());

        int rowIdx = 0;
        for (JsonElement el : obj.getAsJsonArray("rows")) {
            if (!el.isJsonObject()) continue;
            JsonObject row = el.getAsJsonObject();
            String rawId = optStr(row, "id");
            String fallbackKey = gc.sourceId() + ":" + gc.chapterId() + "/row" + rowIdx;
            String preferredKey = rawId.isBlank() ? fallbackKey : (rawId.indexOf(':') >= 0 ? rawId : gc.sourceId() + ":" + rawId);
            String itemId = rawId.indexOf(':') >= 0 ? rawId : "";
            String gateType = optStr(row, "gate_type");
            String gateId = optStr(row, "gate_id");
            ArticleDraft ad = buildAddonArticleDraft(row, info, preferredKey, rawId, itemId, null, rowIdx,
                    gateType, gateId, usedKeys);
            if (ad != null) draft.rows.add(ad);
            rowIdx++;
        }
        if (draft.rows.isEmpty()) {
            LOG.log(Level.WARNING, "Skipping guide chapter {0}: no valid rows", gc.chapterId());
            return null;
        }
        return draft;
    }

    private ArticleDraft loadAddonEntry(Source source, SourceInfo info, GuideEntry ge, String loc, Set<String> usedKeys) {
        JsonObject obj = openLocalizedJson(source, info.resourceNamespace(), ge.jsonBasePath(), loc);
        if (obj == null) {
            LOG.log(Level.WARNING, "Skipping guide entry {0}: missing or invalid JSON at {1}:{2}",
                    new Object[]{ge.entryId(), info.resourceNamespace(), ge.jsonBasePath()});
            return null;
        }
        String preferredKey = ge.entryId().indexOf(':') >= 0 ? ge.entryId() : ge.sourceId() + ":" + ge.entryId();
        String itemId = ge.itemId() != null ? ge.itemId() : "";
        String gateType = ge.gateType() != null ? ge.gateType() : optStr(obj, "gate_type");
        String gateId = ge.gateId() != null ? ge.gateId() : optStr(obj, "gate_id");
        return buildAddonArticleDraft(obj, info, preferredKey, ge.entryId(), itemId,
                ge.afterEntryId(), ge.order(), gateType, gateId, usedKeys);
    }

    private ArticleDraft buildAddonArticleDraft(JsonObject raw, SourceInfo info, String preferredKey,
                                                String bareEntryId, String itemId, String afterEntryId,
                                                int order, String gateType, String gateId, Set<String> usedKeys) {
        String title = optStr(raw, "title").strip();
        if (title.isEmpty()) {
            LOG.log(Level.WARNING, "Skipping guide article {0}: missing title", preferredKey);
            return null;
        }
        if (raw.has("grid") && (!raw.get("grid").isJsonArray() || raw.getAsJsonArray("grid").size() != 9)) {
            LOG.log(Level.WARNING, "Skipping guide article {0}: grid must have 9 cells", preferredKey);
            return null;
        }
        JsonObject data = copyWithNormalizedIcons(raw, info.resourceNamespace(), sprites);
        String section = optStr(data, "section").strip();
        if (section.isEmpty()) section = info.label();
        String id = optStr(data, "id").strip();
        if (id.isEmpty()) id = itemId.isEmpty() ? bareEntryId : itemId;
        String effectiveItemId = itemId.isEmpty() ? (id.indexOf(':') >= 0 ? id : "") : itemId;
        String icon = normalizeAddonIcon(optStr(data, "ico"), info.resourceNamespace(), effectiveItemId, sprites);
        String left = optStr(data, "l");
        String right = optStr(data, "r");
        String go = optStr(data, "go").strip();
        String key = uniqueKey(preferredKey, usedKeys);

        StringBuilder terms = new StringBuilder();
        for (String field : List.of("title", "kw", "id", "section", "l", "ref", "r")) {
            terms.append(optStr(data, field)).append(' ');
        }
        terms.append(info.label()).append(' ');
        if (data.has("grid") && data.get("grid").isJsonArray()) {
            for (var el : data.getAsJsonArray("grid")) {
                if (el.isJsonArray() && el.getAsJsonArray().size() >= 1 && el.getAsJsonArray().get(0).isJsonPrimitive()) {
                    terms.append(el.getAsJsonArray().get(0).getAsString()).append(' ');
                }
            }
        }
        if (data.has("altar") && data.get("altar").isJsonObject()) {
            JsonObject altar = data.getAsJsonObject("altar");
            terms.append(optStr(altar, "power_label")).append(' ');
            if (altar.has("result") && altar.get("result").isJsonArray()) {
                var res = altar.getAsJsonArray("result");
                if (res.size() >= 1 && res.get(0).isJsonPrimitive()) {
                    terms.append(res.get(0).getAsString()).append(' ');
                }
            }
            if (altar.has("ingredients") && altar.get("ingredients").isJsonArray()) {
                for (var el : altar.getAsJsonArray("ingredients")) {
                    if (el.isJsonArray() && el.getAsJsonArray().size() >= 1 && el.getAsJsonArray().get(0).isJsonPrimitive()) {
                        terms.append(el.getAsJsonArray().get(0).getAsString()).append(' ');
                    }
                }
            }
        }
        if (data.has("shapeless") && data.get("shapeless").isJsonPrimitive() && data.get("shapeless").getAsBoolean()) {
            terms.append(ui.shapeless());
        }
        return new ArticleDraft(
                key, info.sourceId(), bareEntryId.isEmpty() ? key : bareEntryId, bareEntryId,
                section, title, icon, id, effectiveItemId, left, right,
                -1, go, -1, -1, afterEntryId, order,
                gateType == null ? "" : gateType, gateId == null ? "" : gateId,
                terms.toString().toLowerCase(Locale.ROOT), data
        );
    }

    private static ChapterDraft findChapter(List<ChapterDraft> list, String ref) {
        if (ref == null || ref.isBlank()) return null;
        String trimmed = ref.strip();
        for (ChapterDraft ch : list) {
            if (ch.key.equals(trimmed)) return ch;
        }
        if (trimmed.startsWith(BUILTIN_SOURCE + ":")) {
            String shortKey = trimmed.substring(BUILTIN_SOURCE.length() + 1);
            for (ChapterDraft ch : list) {
                if (ch.isBuiltin() && ch.key.equals(shortKey)) return ch;
            }
        }
        if (trimmed.matches("[0-9]{1,2}")) {
            int bi = Integer.parseInt(trimmed);
            for (ChapterDraft ch : list) {
                if (ch.builtinChapter == bi) return ch;
            }
        }
        for (ChapterDraft ch : list) {
            if (ch.title.equalsIgnoreCase(trimmed)) return ch;
        }
        return null;
    }

    private static List<ChapterDraft> mergeChapters(List<ChapterDraft> builtin, List<ChapterDraft> addon) {
        if (addon.isEmpty()) return new ArrayList<>(builtin);
        var all = new ArrayList<ChapterDraft>(builtin);
        all.addAll(addon);
        var byAnchor = new HashMap<ChapterDraft, List<ChapterDraft>>();
        var tail = new ArrayList<ChapterDraft>();
        for (ChapterDraft ch : addon) {
            ChapterDraft anchor = findChapter(all, ch.afterChapterId);
            if (anchor == null || anchor == ch) tail.add(ch);
            else byAnchor.computeIfAbsent(anchor, ignored -> new ArrayList<>()).add(ch);
        }
        byAnchor.values().forEach(list -> list.sort(CHAPTER_ORDER));
        tail.sort(CHAPTER_ORDER);

        var out = new ArrayList<ChapterDraft>();
        var emitted = new HashSet<ChapterDraft>();
        for (ChapterDraft b : builtin) emitChapterTree(b, byAnchor, emitted, out);
        for (ChapterDraft t : tail) emitChapterTree(t, byAnchor, emitted, out);
        // Emit any cyclic anchors deterministically so valid chapters are never dropped.
        var remaining = addon.stream().filter(c -> !emitted.contains(c)).sorted(CHAPTER_ORDER).toList();
        for (ChapterDraft rem : remaining) emitChapterTree(rem, byAnchor, emitted, out);
        return out;
    }

    private static void emitChapterTree(ChapterDraft node, Map<ChapterDraft, List<ChapterDraft>> byAnchor,
                                        Set<ChapterDraft> emitted, List<ChapterDraft> out) {
        if (!emitted.add(node)) return;
        out.add(node);
        List<ChapterDraft> children = byAnchor.get(node);
        if (children != null) {
            for (ChapterDraft child : children) emitChapterTree(child, byAnchor, emitted, out);
        }
    }

    private static ArticleDraft findAnchorEntry(List<ArticleDraft> pool, String ref, String sourceId) {
        if (ref == null || ref.isBlank()) return null;
        String trimmed = ref.strip();
        for (ArticleDraft a : pool) {
            if (a.key.equals(trimmed)) return a;
        }
        String builtinKey = BUILTIN_SOURCE + ":" + trimmed;
        for (ArticleDraft a : pool) {
            if (a.key.equals(builtinKey)) return a;
        }
        String sourceKey = sourceId + ":" + trimmed;
        for (ArticleDraft a : pool) {
            if (a.key.equals(sourceKey)) return a;
        }
        for (ArticleDraft a : pool) {
            if (!a.id.isEmpty() && a.id.equals(trimmed)) return a;
            if (!a.bareEntryId.isEmpty() && a.bareEntryId.equals(trimmed)) return a;
        }
        return null;
    }

    private static void mergeEntriesIntoChapters(List<ChapterDraft> chapters, List<PendingEntry> pending) {
        if (pending.isEmpty()) return;
        var grouped = new HashMap<ChapterDraft, List<ArticleDraft>>();
        for (PendingEntry pe : pending) {
            grouped.computeIfAbsent(pe.target, ignored -> new ArrayList<>()).add(pe.draft);
        }
        for (var entry : grouped.entrySet()) {
            ChapterDraft ch = entry.getKey();
            List<ArticleDraft> addons = entry.getValue();
            List<ArticleDraft> base = new ArrayList<>(ch.rows);
            List<ArticleDraft> pool = new ArrayList<>(base);
            pool.addAll(addons);

            var byAnchor = new HashMap<ArticleDraft, List<ArticleDraft>>();
            var tail = new ArrayList<ArticleDraft>();
            for (ArticleDraft a : addons) {
                ArticleDraft anchor = findAnchorEntry(pool, a.afterEntryId, a.sourceId);
                if (anchor == null || anchor == a) tail.add(a);
                else byAnchor.computeIfAbsent(anchor, ignored -> new ArrayList<>()).add(a);
            }
            byAnchor.values().forEach(list -> list.sort(ENTRY_ORDER));
            tail.sort(ENTRY_ORDER);

            var out = new ArrayList<ArticleDraft>();
            var emitted = new HashSet<ArticleDraft>();
            if (ch.builtinChapter == 0 && base.size() >= 3) {
                // Keep Cover (0), TOC (1), and FAQ (2) pinned at their canonical spread indices.
                for (int i = 0; i < 3; i++) {
                    emitted.add(base.get(i));
                    out.add(base.get(i));
                }
                for (int i = 0; i < 3; i++) {
                    List<ArticleDraft> children = byAnchor.get(base.get(i));
                    if (children != null) tail.addAll(children);
                }
                tail.sort(ENTRY_ORDER);
                for (int i = 3; i < base.size(); i++) emitEntryTree(base.get(i), byAnchor, emitted, out);
            } else {
                for (ArticleDraft b : base) emitEntryTree(b, byAnchor, emitted, out);
            }
            for (ArticleDraft t : tail) emitEntryTree(t, byAnchor, emitted, out);
            var remaining = addons.stream().filter(a -> !emitted.contains(a)).sorted(ENTRY_ORDER).toList();
            for (ArticleDraft rem : remaining) emitEntryTree(rem, byAnchor, emitted, out);
            ch.rows.clear();
            ch.rows.addAll(out);
        }
    }

    private static void emitEntryTree(ArticleDraft node, Map<ArticleDraft, List<ArticleDraft>> byAnchor,
                                      Set<ArticleDraft> emitted, List<ArticleDraft> out) {
        if (!emitted.add(node)) return;
        out.add(node);
        List<ArticleDraft> children = byAnchor.get(node);
        if (children != null) {
            for (ArticleDraft child : children) emitEntryTree(child, byAnchor, emitted, out);
        }
    }

    private int resolveSeeLink(String ref, String sourceId) {
        Integer idx = keysToIndex.get(ref);
        if (idx != null) return idx;
        idx = keysToIndex.get(sourceId + ":" + ref);
        if (idx != null) return idx;
        idx = keysToIndex.get(BUILTIN_SOURCE + ":" + ref);
        if (idx != null) return idx;
        idx = items.get(ref);
        if (idx != null) return idx;
        idx = titles.get(ref);
        if (idx != null) return idx;
        idx = titlesLower.get(ref.toLowerCase(Locale.ROOT));
        return idx != null ? idx : -1;
    }

    int resolveBuiltin(int oldBuiltinIndex) {
        if (oldBuiltinIndex < 0 || oldBuiltinIndex >= builtinToMerged.length) return -1;
        return builtinToMerged[oldBuiltinIndex];
    }

    int resolveBuiltinChapter(int oldBuiltinChapter) {
        if (oldBuiltinChapter < 0 || oldBuiltinChapter >= builtinChapterToMerged.length) return -1;
        return builtinChapterToMerged[oldBuiltinChapter];
    }

    boolean hasAddonSources() { return !addonSources.isEmpty(); }
    List<SourceInfo> addonSources() { return addonSources; }
    List<String> sourceFilterIds() { return sourceFilterOrder; }
    String sourceFilter() { return sourceFilter; }

    String sourceLabel(String sourceId) {
        if (ALL_SOURCES.equals(sourceId)) return allSourceLabel();
        if (BUILTIN_SOURCE.equals(sourceId)) return builtinSourceLabel();
        SourceInfo info = sourceInfoById.get(sourceId);
        return info != null ? info.label() : sourceId;
    }

    String sourceFilterLabel() { return sourceLabel(sourceFilter); }

    String sourcePrefix() {
        return switch (locale) {
            case "zh_tw" -> "來源";
            case "zh_cn" -> "来源";
            case "ja_jp" -> "提供";
            default -> "Source";
        };
    }

    String addonBadgeText(String sourceId) {
        String label = sourceLabel(sourceId);
        String prefix = switch (locale) {
            case "zh_tw" -> "附屬：";
            case "zh_cn" -> "附属：";
            case "ja_jp" -> "アドオン：";
            default -> "Addon: ";
        };
        return prefix + label;
    }

    private String allSourceLabel() {
        return switch (locale) {
            case "zh_tw" -> "全部來源";
            case "zh_cn" -> "全部来源";
            case "ja_jp" -> "すべて";
            default -> "All";
        };
    }

    private String builtinSourceLabel() {
        return switch (locale) {
            case "zh_tw" -> "星之骰戲";
            case "zh_cn" -> "星之骰戏";
            case "ja_jp" -> "アストラルダイス";
            default -> "Astral Dice";
        };
    }

    boolean matchesSource(Article a) {
        return ALL_SOURCES.equals(sourceFilter) || a.sourceId().equals(sourceFilter);
    }

    boolean cycleSourceFilter() {
        if (!hasAddonSources()) return false;
        int idx = sourceFilterOrder.indexOf(sourceFilter);
        String next = sourceFilterOrder.get((idx + 1) % sourceFilterOrder.size());
        return setSourceFilter(next);
    }

    boolean setSourceFilter(String target) {
        if (!hasAddonSources()) return false;
        String id = (target == null || target.isBlank()) ? ALL_SOURCES : target;
        if (!sourceFilterOrder.contains(id) || sourceFilter.equals(id)) return false;
        sourceFilter = id;
        tocPage = 0;
        if (pos.mode == Mode.GROUP && !sections().contains(pos.filter)) pos = Place.group(pos.chapter);
        if (pos.mode != Mode.READ) pos = pos.at(Math.min(pos.index, last()));
        return true;
    }

    List<Integer> tocChapters() {
        var list = new ArrayList<Integer>();
        boolean unfiltered = !hasAddonSources() || ALL_SOURCES.equals(sourceFilter);
        for (int i = 1; i < chapters.size(); i++) {
            if (unfiltered) {
                list.add(i);
                continue;
            }
            int chIdx = i;
            if (articles.stream().anyMatch(a -> a.chapter == chIdx && visible(a.index) && matchesSource(a))) {
                list.add(i);
            }
        }
        return list;
    }

    int tocPages() {
        return Math.max(1, (tocChapters().size() + 13) / 14);
    }

    int atlas() { return articles.size(); }
    int total() { return atlas() + (statuses.size() + 11) / 12; }
    boolean visible(int i) { return i >= 0 && i < atlas() && !hidden.contains(i); }
    boolean isLatin() { return locale.equals("en_us"); }
    String redact(String s) {
        return concealed == null ? s : concealed.matcher(s).replaceAll(ui.lockedChipRedacted());
    }
    String icon(Article a) {
        Integer chip = items.get(a.icon);
        return chip != null && !visible(chip) ? "star" : a.icon;
    }

    boolean updateLocks(Set<Integer> locked) {
        if (hidden.equals(locked)) return false;
        hidden = Set.copyOf(locked);
        String names = hidden.stream().filter(crossReferencedChips::contains)
                .map(articles::get).filter(a -> a.builtinChapter == 4 && a.title.length() >= 2)
                .map(a -> isLatin() ? "\\b" + Pattern.quote(a.title) + "\\b" : Pattern.quote(a.title))
                .collect(Collectors.joining("|"));
        concealed = names.isEmpty() ? null : Pattern.compile(names, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        tocPage = Math.min(tocPage, tocPages() - 1);
        if (pos.mode == Mode.GROUP && !sections().contains(pos.filter)) pos = Place.group(pos.chapter);
        pos = pos.at(Math.min(pos.index, last()));
        return true;
    }

    List<String> sections() {
        var names = new LinkedHashSet<String>();
        names.add("");
        for (var a : articles) {
            if (a.chapter == pos.chapter && visible(a.index) && matchesSource(a)) names.add(a.section);
        }
        return List.copyOf(names);
    }

    Place nextSection() {
        var names = sections();
        return new Place(Mode.GROUP, 0, pos.chapter, names.get((names.indexOf(pos.filter) + 1) % names.size()));
    }

    List<Article> results(Place p) {
        if (p.mode == Mode.MARKS) {
            return marks.stream().filter(this::visible).map(articles::get).filter(this::matchesSource).toList();
        }
        var entries = articles.stream().filter(a -> visible(a.index) && matchesSource(a));
        if (p.mode == Mode.SEARCH) return entries.filter(a -> redact(a.terms).contains(p.filter))
                .sorted(Comparator.comparingInt(a -> a.rank(p.filter))).toList();
        return entries.filter(a -> a.chapter == p.chapter && (p.filter.isEmpty() || p.filter.equals(a.section))).toList();
    }

    Place search(String query) {
        String word = query.strip().toLowerCase(Locale.ROOT);
        if (word.matches("[0-9]{1,4}")) {
            int page = Integer.parseInt(word);
            if (page > 0 && page <= atlas() * 2) return Place.read((page - 1) / 2);
        }
        if (ALL_SOURCES.equals(sourceFilter) && !visible(titlesLower.getOrDefault(word, -1))) {
            for (int i = 0; i < statuses.size(); i++) {
                var s = statuses.get(i);
                if (visible(s.target) && s.name.toLowerCase(Locale.ROOT).equals(word)) return Place.read(atlas() + i / 12);
            }
        }
        return new Place(Mode.SEARCH, 0, 0, word);
    }

    Place chapter() {
        if (pos.mode != Mode.READ) return Place.group(pos.chapter);
        if (pos.index >= atlas()) return Place.group(resolveBuiltinChapter(6));
        var entry = articles.get(pos.index);
        Place group = Place.group(entry.chapter);
        return group.at(Math.max(0, results(group).indexOf(entry) / 16));
    }

    int last() {
        if (pos.mode != Mode.READ) return Math.max(0, (results(pos).size() - 1) / 16);
        return pos.index >= atlas() ? total() - 1 : atlas() - 1;
    }

    int first() { return pos.mode == Mode.READ && pos.index >= atlas() ? atlas() : 0; }

    boolean go(Place p) {
        return go(p, 0);
    }

    private boolean go(Place p, int nextTocPage) {
        int clampedToc = (p.mode == Mode.READ && p.index == 1)
                ? Math.max(0, Math.min(nextTocPage, tocPages() - 1)) : 0;
        if (p.equals(pos) && clampedToc == tocPage) return false;
        if (p.index < 0 || p.index >= total()) return false;
        if (history.size() == 64) history.removeFirst();
        history.addLast(new NavState(pos, tocPage));
        tocPage = clampedToc;
        set(p);
        return true;
    }

    boolean turn(int delta) {
        if (pos.mode == Mode.READ && pos.index == 1 && tocPages() > 1) {
            if (delta > 0 && tocPage + 1 < tocPages()) return go(pos, tocPage + 1);
            if (delta < 0 && tocPage > 0) return go(pos, tocPage - 1);
        }
        if (pos.mode == Mode.READ && pos.index == 2 && delta < 0 && tocPages() > 1) {
            return go(Place.read(1), tocPages() - 1);
        }
        int to = pos.index + delta;
        return to >= first() && to <= last() && go(pos.at(to), 0);
    }

    void finishReading() {
        // Patchouli can reuse this screen. Keep the last spread and bookmarks, never a search or its history.
        history.clear();
        sourceFilter = ALL_SOURCES;
        tocPage = 0;
        pos = Place.read(lastRead);
    }

    boolean back() {
        if (history.isEmpty()) return false;
        NavState prev = history.removeLast();
        tocPage = Math.max(0, Math.min(prev.tocPage, tocPages() - 1));
        set(prev.place);
        return true;
    }

    void set(Place p) {
        pos = p;
        if (p.mode == Mode.READ) {
            lastRead = p.index;
            if (p.index != 1) tocPage = 0;
            else tocPage = Math.max(0, Math.min(tocPage, tocPages() - 1));
        } else {
            tocPage = 0;
            if (p.mode == Mode.GROUP && !sections().contains(p.filter)) pos = Place.group(p.chapter);
            pos = pos.at(Math.min(pos.index, last()));
        }
    }

    boolean toggleMark() {
        if (pos.mode != Mode.READ || !visible(pos.index)) return false;
        String key = articles.get(pos.index).key();
        if (!marks.remove(pos.index)) {
            marks.add(pos.index);
            bookmarkKeys.add(key);
        } else {
            bookmarkKeys.remove(key);
        }
        return true;
    }

    void restoreState(String spreadKey, int legacySpread,
                      Collection<String> savedBookmarkKeys, boolean hasBookmarkKeyField,
                      Collection<Integer> legacyMarks) {
        bookmarkKeys.clear();
        marks.clear();
        if (hasBookmarkKeyField && savedBookmarkKeys != null) {
            for (String k : savedBookmarkKeys) {
                if (k != null && !k.isBlank()) bookmarkKeys.add(k);
            }
        } else if (legacyMarks != null) {
            for (Integer n : legacyMarks) {
                if (n == null) continue;
                int merged = resolveBuiltin(n);
                if (merged >= 0 && merged < atlas()) bookmarkKeys.add(articles.get(merged).key());
            }
        }
        for (String k : bookmarkKeys) {
            Integer idx = keysToIndex.get(k);
            if (idx != null && idx >= 0 && idx < atlas()) marks.add(idx);
        }
        int restored = -1;
        if (spreadKey != null && !spreadKey.isBlank()) {
            if (spreadKey.startsWith("status:")) {
                try {
                    int offset = Integer.parseInt(spreadKey.substring("status:".length()));
                    if (offset >= 0 && atlas() + offset < total()) restored = atlas() + offset;
                } catch (NumberFormatException ignored) {
                }
            } else {
                Integer idx = keysToIndex.get(spreadKey);
                if (idx != null && idx >= 0 && idx < atlas()) restored = idx;
            }
        }
        if (restored < 0 && legacySpread >= 0) {
            if (legacySpread < builtinAtlas) {
                int merged = resolveBuiltin(legacySpread);
                if (merged >= 0) restored = merged;
            } else {
                int offset = legacySpread - builtinAtlas;
                if (atlas() + offset < total()) restored = atlas() + offset;
            }
        }
        if (restored >= 0 && restored < total()) set(Place.read(restored));
    }

    List<String> exportBookmarkKeys() {
        return List.copyOf(bookmarkKeys);
    }

    List<Integer> exportLegacyMarks() {
        var out = new ArrayList<Integer>();
        for (String k : bookmarkKeys) {
            Integer idx = keysToIndex.get(k);
            if (idx == null || idx < 0 || idx >= atlas()) continue;
            int bi = articles.get(idx).builtinIndex();
            if (bi >= 0) out.add(bi);
        }
        return out;
    }

    String exportSpreadKey() {
        if (lastRead >= atlas() && lastRead < total()) return "status:" + (lastRead - atlas());
        if (lastRead >= 0 && lastRead < atlas()) return articles.get(lastRead).key();
        return "";
    }

    int exportLegacySpread() {
        if (lastRead >= atlas() && lastRead < total()) return builtinAtlas + (lastRead - atlas());
        if (lastRead >= 0 && lastRead < atlas()) {
            int bi = articles.get(lastRead).builtinIndex();
            if (bi >= 0) return bi;
        }
        return 0;
    }
}
