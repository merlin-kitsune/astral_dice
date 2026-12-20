package com.merlinkitsune.astral_dice.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

final class MimiBook {
    interface Source { InputStream open(String name) throws IOException; }
    record Chapter(String title, String cover, int start) {}
    record Article(int index, int chapter, String section, String title, String icon, String id,
                   String left, String right, int see, String terms, JsonObject data) {
        int page() { return 2 * index + 1; }
        String field(String name) { return data.has(name) ? data.get(name).getAsString() : ""; }
        JsonArray pairs(String name) { return data.has(name) ? data.getAsJsonArray(name) : new JsonArray(); }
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
    final JsonObject sprites;
    final Set<Integer> marks = new LinkedHashSet<>();
    private final ArrayDeque<Place> history = new ArrayDeque<>();
    private final Set<Integer> crossReferencedChips = new java.util.HashSet<>();
    private Pattern concealed;
    private Set<Integer> hidden = Set.of();
    Place pos = Place.read(0);
    int lastRead;

    MimiBook(Source source) throws IOException {
        this(source, "zh_cn");
    }

    MimiBook(Source source, String requestedLocale) throws IOException {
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
                    crossReferencedChips.add(ci);
                    break;
                }
            }
        }
        sprites = root.has("sprites") ? root.getAsJsonObject("sprites") : canonical.getAsJsonObject("sprites");
        for (var element : root.getAsJsonArray("chapters")) {
            var chapter = element.getAsJsonObject();
            int h = chapters.size();
            chapters.add(new Chapter(chapter.get("title").getAsString(), chapter.get("cover").getAsString(), articles.size()));
            for (var row : chapter.getAsJsonArray("rows")) {
                var a = row.getAsJsonObject();
                int i = articles.size();
                String title = a.get("title").getAsString(), id = a.get("id").getAsString();
                StringBuilder terms = new StringBuilder();
                for (String field : List.of("title","kw","id","section","l","ref","r")) {
                    // Hidden achievement names may occur in an unlocked parent's list of children.
                    if (h != 13 || !field.equals("r")) terms.append(a.get(field).getAsString()).append(' ');
                }
                if (a.has("grid")) for (var pair : a.getAsJsonArray("grid")) {
                    terms.append(pair.getAsJsonArray().get(0).getAsString()).append(' ');
                }
                if (a.has("shapeless") && a.get("shapeless").getAsBoolean()) terms.append(ui.shapeless());
                int see = a.get("go").getAsInt() / 2;
                if (a.get("page").getAsInt() != 2*i+1 || a.get("chapter").getAsInt() != h
                        || a.has("grid") && a.getAsJsonArray("grid").size() != 9) throw new IOException("Invalid spread "+i);
                articles.add(new Article(i, h, a.get("section").getAsString(), title, a.get("ico").getAsString(),
                        id, a.get("l").getAsString(), a.get("r").getAsString(), see,
                        terms.toString().toLowerCase(Locale.ROOT), a));
                titles.putIfAbsent(title, i);
                titlesLower.putIfAbsent(title.toLowerCase(Locale.ROOT), i);
                if (!id.isEmpty()) items.putIfAbsent(id, i);
            }
        }
        for (var element : root.getAsJsonArray("status")) {
            var s = element.getAsJsonObject();
            statuses.add(new Status(s.get("label").getAsString(), s.get("ico").getAsString(), s.get("ref").getAsString(),
                    s.get("summary").getAsString(), s.get("go").getAsInt() / 2));
        }
        if (chapters.size() != 15 || articles.size() < 3 || statuses.isEmpty()
                || articles.stream().anyMatch(a -> !visible(a.see()))
                || statuses.stream().anyMatch(s -> !visible(s.target()))) throw new IOException("Invalid book index");
    }

    int atlas() { return articles.size(); }
    int total() { return atlas() + (statuses.size()+11)/12; }
    boolean visible(int i) { return i >= 0 && i < atlas() && !hidden.contains(i); }
    boolean isLatin() { return locale.equals("en_us"); }
    String redact(String s) {
        return concealed==null ? s : concealed.matcher(s).replaceAll(ui.lockedChipRedacted());
    }
    String icon(Article a) {
        Integer chip=items.get(a.icon);
        return chip!=null && !visible(chip) ? "star" : a.icon;
    }
    boolean updateLocks(Set<Integer> locked) {
        if (hidden.equals(locked)) return false;
        hidden = Set.copyOf(locked);
        String names = hidden.stream().filter(crossReferencedChips::contains)
                .map(articles::get).filter(a -> a.chapter==4 && a.title.length() >= 2)
                .map(a -> isLatin() ? "\\b" + Pattern.quote(a.title) + "\\b" : Pattern.quote(a.title))
                .collect(Collectors.joining("|"));
        concealed = names.isEmpty() ? null : Pattern.compile(names, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        if (pos.mode == Mode.GROUP && !sections().contains(pos.filter)) pos = Place.group(pos.chapter);
        pos = pos.at(Math.min(pos.index, last()));
        return true;
    }
    List<String> sections() {
        var names = new LinkedHashSet<String>();
        names.add("");
        for (var a : articles) if (a.chapter == pos.chapter && visible(a.index)) names.add(a.section);
        return List.copyOf(names);
    }
    Place nextSection() {
        var names = sections();
        return new Place(Mode.GROUP, 0, pos.chapter, names.get((names.indexOf(pos.filter)+1)%names.size()));
    }
    List<Article> results(Place p) {
        if (p.mode == Mode.MARKS) return marks.stream().filter(this::visible).map(articles::get).toList();
        var entries = articles.stream().filter(a -> visible(a.index));
        if (p.mode == Mode.SEARCH) return entries.filter(a -> redact(a.terms).contains(p.filter))
                .sorted(Comparator.comparingInt(a -> a.rank(p.filter))).toList();
        return entries.filter(a -> a.chapter == p.chapter && (p.filter.isEmpty() || p.filter.equals(a.section))).toList();
    }
    Place search(String query) {
        String word = query.strip().toLowerCase(Locale.ROOT);
        if (word.matches("[0-9]{1,3}")) {
            int page = Integer.parseInt(word);
            if (page > 0 && page <= atlas()*2) return Place.read((page-1)/2);
        }
        if (!visible(titlesLower.getOrDefault(word,-1))) {
            for (int i=0;i<statuses.size();i++) {
                var s = statuses.get(i);
                if (visible(s.target) && s.name.toLowerCase(Locale.ROOT).equals(word)) return Place.read(atlas()+i/12);
            }
        }
        return new Place(Mode.SEARCH, 0, 0, word);
    }
    Place chapter() {
        if (pos.mode != Mode.READ) return Place.group(pos.chapter);
        if (pos.index >= atlas()) return Place.group(6);
        var entry = articles.get(pos.index);
        Place group = Place.group(entry.chapter);
        return group.at(Math.max(0, results(group).indexOf(entry)/16));
    }
    int last() {
        if (pos.mode != Mode.READ) return Math.max(0,(results(pos).size()-1)/16);
        return pos.index >= atlas() ? total()-1 : atlas()-1;
    }
    int first() { return pos.mode == Mode.READ && pos.index >= atlas() ? atlas() : 0; }
    boolean go(Place p) {
        if (p.equals(pos) || p.index < 0 || p.index >= total()) return false;
        if (history.size()==64) history.removeFirst();
        history.addLast(pos);
        set(p);
        return true;
    }
    boolean turn(int delta) {
        int to = pos.index + delta;
        return to >= first() && to <= last() && go(pos.at(to));
    }
    void finishReading() {
        // Patchouli can reuse this screen. Keep the last spread and bookmarks, never a search or its history.
        history.clear();
        pos = Place.read(lastRead);
    }
    boolean back() {
        if (history.isEmpty()) return false;
        set(history.removeLast());
        return true;
    }
    void set(Place p) {
        pos = p;
        if (p.mode == Mode.READ) lastRead = p.index;
        else {
            if (p.mode == Mode.GROUP && !sections().contains(p.filter)) pos = Place.group(p.chapter);
            pos = pos.at(Math.min(pos.index,last()));
        }
    }
    boolean toggleMark() {
        if (pos.mode != Mode.READ || !visible(pos.index)) return false;
        if (!marks.remove(pos.index)) marks.add(pos.index);
        return true;
    }
}
