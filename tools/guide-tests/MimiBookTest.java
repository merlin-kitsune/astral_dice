package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.astral_dice.client.guide.MimiBook.Place;
import com.merlinkitsune.starengine.api.astral.guide.GuideChapter;
import com.merlinkitsune.starengine.api.astral.guide.GuideEntry;
import com.merlinkitsune.starengine.api.astral.guide.GuideSource;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Offline test of the same compositor and navigation state as the three clients. */
public final class MimiBookTest {
    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    private static void checkRaster(MimiBook book, MimiPages pages) {
        for (int[] sample : new int[][]{
                {1280, 720, 1068, 600, 1}, {1920, 1080, 1600, 900, 1},
                {2560, 1440, 1068, 600, 2}, {3840, 2160, 1600, 900, 2}}) {
            var raster = MimiPages.Raster.fit(sample[0], sample[1]);
            check(raster.equals(new MimiPages.Raster(sample[2], sample[3], sample[4])), "page size " + raster);
        }
        for (int[] size : new int[][]{{854, 480}, {1067, 599}, {1366, 768}, {1367, 769}, {2560, 1421}, {3440, 1440}}) {
            var r = MimiPages.Raster.fit(size[0], size[1]);
            check(r.zoom() >= 1 && r.width() * r.zoom() <= size[0] && r.height() * r.zoom() <= size[1], "fit " + r);
        }
        book.set(Place.read(20));
        pages.paint(new BufferedImage(1600, 900, BufferedImage.TYPE_INT_ARGB), false);
        var targets = List.copyOf(pages.hits);
        check(targets.stream().anyMatch(hit -> hit.label().equals("空白立牌")), "recipe link");
        pages.paint(new BufferedImage(1068, 600, BufferedImage.TYPE_INT_ARGB), false);
        check(targets.equals(pages.hits), "changing resolution must preserve logical links");
        var a = book.articles.get(20);
        book.articles.set(20, new MimiBook.Article(a.index(), a.chapter(), a.section(), a.title(), a.icon(), a.id(),
                "8 米", a.right(), a.see(), a.terms(), a.data()));
        var sample = new BufferedImage(1068, 600, BufferedImage.TYPE_INT_ARGB);
        pages.paint(sample, false);
        book.articles.set(20, a);
        // First body line at x=126. The 8 px digit must leave the next 8 px space untouched.
        int digit = 0, han = 0;
        for (int y = 146; y < 162; y++) for (int x = 126; x < 158; x++) {
            if (sample.getRGB(x, y) != 0xff402d32) continue;
            if (x < 134) digit++;
            else if (x >= 142) han++;
            else throw new AssertionError("half-width glyph overflow at " + x);
        }
        check(digit > 0 && han > 0, "mixed Unifont glyphs");
        book.set(Place.read(0));
    }

    private static void checkCompactIndex(MimiBook book, MimiPages pages) {
        // 720p and 1440p share the same source pixels. Compare the whole chapter name
        // with the 16 px body glyphs before the client applies its integer zoom.
        var frame = new BufferedImage(1068, 600, BufferedImage.TYPE_INT_ARGB);
        book.set(Place.group(1));
        pages.paint(frame, false);
        var query = new BufferedImage(1068, 600, BufferedImage.TYPE_INT_ARGB);
        pages.paint(query, true, "骰子图鉴");
        int strokes = 0;
        for (int y = 0; y < 16; y++) for (int x = 0; x < 4 * 16; x++) {
            boolean stroke = query.getRGB(258 + x, 286 + y) == 0xff15616a;
            if (stroke) strokes++;
            check((frame.getRGB(147 + x, 40 + y) == 0xff86522a) == stroke, "chapter header glyph");
            check((frame.getRGB(177 + x, 102 + y) == 0xff86522a) == stroke, "index subtitle glyph");
        }
        check(strokes > 0, "missing reference glyphs");
        book.set(Place.read(0));
    }

    private static void checkKeyHints(MimiBook book, MimiPages pages, int w, int h, int size) {
        var frame = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        var reference = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int x = Math.round(222f * w / MimiPages.WIDTH);
        int top = Math.round(911f * h / MimiPages.HEIGHT) - size * 14 / 16;
        int input = Math.round(455f * w / MimiPages.WIDTH);
        int inputTop = Math.round(519f * h / MimiPages.HEIGHT) - size / 2;
        for (int page : new int[]{7, 37, 131, 893, 895}) {
            book.set(Place.read(page / 2));
            boolean skill = page == 37 || page == 895;
            String key = skill ? "J" : "H";
            String label = "当前按键　" + key;
            pages.paint(frame, false, "", "H", "J");
            check(pages.narration.toString().contains(label), "binding on page " + page);
            // Compare the entire line against the same text in the book's native input font.
            pages.paint(reference, true, label);
            int strokes = 0;
            for (int dy = 0; dy < size; dy++) for (int dx = 0; dx < size * 11 / 2; dx++) {
                boolean stroke = reference.getRGB(input + dx, inputTop + dy) == 0xff15616a;
                check(stroke == (frame.getRGB(x + dx, top + dy) == 0xff15616a), "binding font " + page);
                if (stroke && dx >= 5 * size) strokes++;
            }
            check(strokes > 0, "missing key glyph " + key);
            pages.paint(frame, false, "", "鼠标中键", "未绑定");
            check(pages.narration.toString().contains("当前按键　" + (skill ? "未绑定" : "鼠标中键")), "rebind");
        }
        String longKey = "Ctrl + Shift + ".repeat(6) + "F12";
        pages.paint(frame, false, "", "H", longKey);
        check(pages.hit(250, 900).label().equals("当前按键　" + longKey), "full key on hover");
        pages.paint(frame, true, "", "H", longKey);
        check(pages.hits.isEmpty() && !pages.narration.toString().contains("当前按键　"), "search hides key hint");
        book.set(Place.read(0));
    }

    private static void checkInput(MimiPages pages, int w, int h, int size) {
        var frame = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int left = Math.round(455f * w / MimiPages.WIDTH), right = Math.round(1425f * w / MimiPages.WIDTH);
        int top = Math.round(519f * h / MimiPages.HEIGHT) - size / 2;
        String longQuery = "米米 123 立牌 ".repeat(9) + "看板娘";
        for (String query : List.of("", "看板娘", "米𠀀米", longQuery)) {
            pages.paint(frame, true, query);
            check(pages.hits.isEmpty() && pages.narration.toString().endsWith(query + "\n"), "search state");
            int last = -1;
            for (int x = left - 4; x < right + 4; x++) for (int y = top - 3; y < top + size + 3; y++) {
                if (frame.getRGB(x, y) != 0xff15616a) continue;
                check(x >= left && x < right && y >= top - 2 && y < top + size + 2, "input bounds");
                last = x;
            }
            check(last >= left, "missing caret");
            if (query.equals(longQuery)) check(last >= right - size, "long input scroll");
            if (query.equals("米𠀀米")) check(last == left + 3*size + size/6 + Math.max(1, size/12) - 1,
                    "the supplementary character must advance the caret once");
            for (int y = top; y < top + size; y++)
                check(frame.getRGB(last, y) == 0xff15616a, "caret must span one native line");
        }
    }

    private static byte[] samplePng(Color color) throws IOException {
        var img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        var g = img.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, 16, 16);
        g.dispose();
        var out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    private static void expectThrows(Class<? extends Throwable> expected, Runnable action, String label) {
        try {
            action.run();
        } catch (Throwable err) {
            if (expected.isInstance(err)) return;
            throw new AssertionError(label + " threw " + err + " instead of " + expected.getSimpleName(), err);
        }
        throw new AssertionError(label + " did not throw " + expected.getSimpleName());
    }

    private static MimiBook.Source compositeSource(MimiBook.Source base, Map<String, byte[]> virtualFiles) {
        return new MimiBook.Source() {
            @Override
            public java.io.InputStream open(String name) throws IOException {
                byte[] hit = virtualFiles.get(name);
                if (hit != null) return new ByteArrayInputStream(hit);
                return base.open(name);
            }

            @Override
            public java.io.InputStream open(String namespace, String path) throws IOException {
                byte[] hit = virtualFiles.get(namespace + ":" + path);
                if (hit != null) return new ByteArrayInputStream(hit);
                if (!AddonGuideRegistry.BUILTIN_SOURCE_ID.equals(namespace)) {
                    throw new java.io.FileNotFoundException(namespace + ":" + path);
                }
                return base.open(namespace, path);
            }
        };
    }

    private static void checkRegistryValidation() {
        var reg = new AddonGuideRegistry();
        expectThrows(IllegalArgumentException.class,
                () -> reg.registerSource(new GuideSource("all", "k", "All", "mock_addon")), "reserved all");
        expectThrows(IllegalArgumentException.class,
                () -> reg.registerSource(new GuideSource("astral_dice", "k", "Core", "astral_dice")), "reserved core");
        var src = new GuideSource("mock_addon", "guide.mock_addon", "MockAddon", "mock_addon");
        reg.registerSource(src);
        expectThrows(IllegalArgumentException.class, () -> reg.registerSource(src), "dup source");
        expectThrows(IllegalArgumentException.class,
                () -> reg.registerChapter(new GuideChapter("unknown", "mock_addon:x", "t", "", null, 0, "mimi/x")),
                "unregistered chapter source");
        expectThrows(IllegalArgumentException.class,
                () -> reg.registerChapter(new GuideChapter("mock_addon", "dice", "t", "", null, 0, "mimi/x")),
                "reserved built-in chapterId");
        var ch = new GuideChapter("mock_addon", "mock_addon:extra", "t", "", "dice", 1, "mimi/extra");
        reg.registerChapter(ch);
        expectThrows(IllegalArgumentException.class, () -> reg.registerChapter(ch), "dup chapter");
        expectThrows(IllegalArgumentException.class,
                () -> reg.registerEntry(new GuideEntry("unknown", "e1", "dice", null, 0, "mimi/e1", null, null, null)),
                "unregistered entry source");
        var entry = new GuideEntry("mock_addon", "e1", "dice", null, 0, "mimi/e1", null, null, null);
        reg.registerEntry(entry);
        expectThrows(IllegalArgumentException.class, () -> reg.registerEntry(entry), "dup entry");
        reg.freeze();
        check(reg.isFrozen(), "frozen flag");
        expectThrows(IllegalStateException.class,
                () -> reg.registerSource(new GuideSource("s2", "k", "S2", "s2")), "write source after freeze");
        expectThrows(IllegalStateException.class,
                () -> reg.registerChapter(new GuideChapter("mock_addon", "mock_addon:x2", "t", "", null, 0, "mimi/x2")),
                "write chapter after freeze");
        expectThrows(IllegalStateException.class,
                () -> reg.registerEntry(new GuideEntry("mock_addon", "e2", "dice", null, 0, "mimi/e2", null, null, null)),
                "write entry after freeze");
    }

    private static void checkAddonExtensibility(MimiBook.Source baseFiles, MimiBook baseBook, MimiPages basePages, Font reader) throws Exception {
        checkRegistryValidation();
        BufferedImage frame = new BufferedImage(1600, 900, BufferedImage.TYPE_INT_ARGB);

        // 1. Zero-addon parity (explicit empty registry + ghost source with missing/invalid JSONs).
        var emptyReg = new AddonGuideRegistry();
        MimiBook emptyBook = new MimiBook(baseFiles, "zh_cn", emptyReg, (k, f) -> f);
        MimiPages emptyPages = new MimiPages(emptyBook, baseFiles);
        check(emptyBook.atlas() == baseBook.atlas() && emptyBook.total() == baseBook.total()
                && emptyBook.chapters.size() == 15 && !emptyBook.hasAddonSources()
                && emptyBook.sourceFilterIds().isEmpty() && !emptyBook.cycleSourceFilter(), "empty addon parity");
        baseBook.set(Place.read(1));
        basePages.paint(frame, false);
        var baseTocHits = List.copyOf(basePages.hits);
        emptyBook.set(Place.read(1));
        emptyPages.paint(frame, false);
        check(baseTocHits.equals(emptyPages.hits), "zero-addon TOC hits identical");
        check(emptyPages.hits.stream().noneMatch(h -> h.action() == MimiPages.Action.SOURCE), "no source tab with zero addons");

        var ghostReg = new AddonGuideRegistry();
        ghostReg.registerSource(new GuideSource("ghost_addon", "g.ghost", "Ghost", "ghost_addon"));
        ghostReg.registerChapter(new GuideChapter("ghost_addon", "ghost_addon:missing", "g.missing", "", "dice", 1, "mimi/no_such_chapter"));
        ghostReg.registerEntry(new GuideEntry("ghost_addon", "ghost_missing", "dice", null, 0, "mimi/no_such_entry", null, null, null));
        ghostReg.registerEntry(new GuideEntry("ghost_addon", "ghost_bad_json", "dice", null, 1, "mimi/bad_json", null, null, null));
        ghostReg.registerEntry(new GuideEntry("ghost_addon", "ghost_no_title", "dice", null, 2, "mimi/no_title", null, null, null));
        ghostReg.registerEntry(new GuideEntry("ghost_addon", "ghost_bad_grid", "chips", null, 3, "mimi/bad_grid", null, null, null));
        ghostReg.registerEntry(new GuideEntry("ghost_addon", "ghost_bad_cat", "nonexistent_cat", null, 4, "mimi/valid_unused", null, null, null));
        Map<String, byte[]> ghostFiles = Map.of(
                "ghost_addon:mimi/bad_json.json", "{not-json".getBytes(StandardCharsets.UTF_8),
                "ghost_addon:mimi/no_title.json", "{\"l\":\"body\"}".getBytes(StandardCharsets.UTF_8),
                "ghost_addon:mimi/bad_grid.json", "{\"title\":\"Bad\",\"grid\":[[\"a\",\"b\"]]}".getBytes(StandardCharsets.UTF_8),
                "ghost_addon:mimi/valid_unused.json", "{\"title\":\"Unused\",\"l\":\"x\"}".getBytes(StandardCharsets.UTF_8)
        );
        MimiBook ghostBook = new MimiBook(compositeSource(baseFiles, ghostFiles), "zh_cn", ghostReg, (k, f) -> f);
        check(ghostBook.atlas() == 454 && ghostBook.chapters.size() == 15 && !ghostBook.hasAddonSources(),
                "missing/invalid addon assets must be skipped with zero blank pages");

        // 2. Full addon fixture with two valid sources + one ghost source, custom PNG icon, missing PNG fallback,
        //    chapters (anchored + chained + tail), and entries in built-in categories ("dice", "chips").
        var virtual = new HashMap<String, byte[]>(ghostFiles);
        virtual.put("mock_addon:textures/item/mock_icon.png", samplePng(new Color(0x33, 0xaa, 0xdd)));
        virtual.put("mock_addon:mimi/ch_a.json", """
                {
                  "title": "Mock Alpha",
                  "cover": "mock_addon:textures/item/mock_icon.png",
                  "rows": [
                    {
                      "id": "alpha_one",
                      "section": "Guide",
                      "title": "Alpha Entry",
                      "ico": "mock_addon:textures/item/mock_icon.png",
                      "l": "Left body mock_alpha_token",
                      "r": "Right body details",
                      "kw": "alpha_kw",
                      "go": "astral_dice:golden_dice"
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8));
        virtual.put("mock_addon:mimi/ch_a_en_us.json", """
                {
                  "title": "Mock Alpha EN",
                  "cover": "mock_addon:textures/item/mock_icon.png",
                  "rows": [
                    {
                      "id": "alpha_one",
                      "section": "Guide",
                      "title": "Alpha Entry EN",
                      "ico": "mock_addon:textures/item/mock_icon.png",
                      "l": "English mock_alpha_token",
                      "r": "Right body EN",
                      "go": "astral_dice:golden_dice"
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8));
        virtual.put("mock_addon:mimi/ch_sub.json", """
                {
                  "title": "Mock Sub",
                  "cover": "star",
                  "rows": [
                    {
                      "id": "sub_one",
                      "section": "Sub",
                      "title": "Sub Entry",
                      "ico": "mock_addon:textures/item/missing_icon.png",
                      "l": "Sub body mock_sub_token",
                      "r": "Missing PNG falls back cleanly"
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8));
        virtual.put("mock_addon:mimi/ch_b.json", """
                {
                  "title": "Mock Beta",
                  "cover": "star",
                  "rows": [
                    {
                      "id": "beta_one",
                      "section": "Beta",
                      "title": "Beta Entry",
                      "ico": "star",
                      "l": "Beta body mock_beta_token",
                      "r": "Ordered after Alpha"
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8));
        virtual.put("other_addon:mimi/ch_tail.json", """
                {
                  "title": "Other Tail",
                  "cover": "star",
                  "rows": [
                    {
                      "id": "tail_one",
                      "section": "Tail",
                      "title": "Tail Entry",
                      "ico": "star",
                      "l": "Tail body other_tail_token",
                      "r": "Appended at end"
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8));
        virtual.put("mock_addon:mimi/dice_a.json", """
                {
                  "section": "Addon Dice",
                  "title": "Mock Dice A",
                  "ico": "mock_addon:textures/item/mock_icon.png",
                  "l": "First inserted dice mock_unique_token",
                  "r": "Follows golden dice",
                  "go": "astral_dice:golden_dice"
                }
                """.getBytes(StandardCharsets.UTF_8));
        virtual.put("mock_addon:mimi/dice_b.json", """
                {
                  "section": "Addon Dice",
                  "title": "Mock Dice B",
                  "ico": "mock_addon:textures/item/mock_icon.png",
                  "l": "Second inserted dice",
                  "r": "Ordered after Mock Dice A"
                }
                """.getBytes(StandardCharsets.UTF_8));
        virtual.put("mock_addon:mimi/chip_x.json", """
                {
                  "section": "Addon Chip",
                  "title": "Mock Chip X",
                  "ico": "mock_addon:textures/item/mock_icon.png",
                  "l": "Custom chip mock_chip_token",
                  "r": "Recipe grid included",
                  "grid": [
                    ["", ""], ["星币", "star_coin"], ["", ""],
                    ["星币", "star_coin"], ["空白筹码", "blank_chip"], ["星币", "star_coin"],
                    ["", ""], ["星币", "star_coin"], ["", ""]
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8));

        var reg = new AddonGuideRegistry();
        reg.registerSource(new GuideSource("mock_addon", "guide.mock_addon", "MockAddon", "mock_addon"));
        reg.registerSource(new GuideSource("other_addon", "guide.other_addon", "OtherAddon", "other_addon"));
        reg.registerSource(new GuideSource("ghost_addon", "guide.ghost_addon", "GhostAddon", "ghost_addon"));
        reg.registerChapter(new GuideChapter("mock_addon", "mock_addon:ch_b", "g.b", "", "dice", 20, "mimi/ch_b"));
        reg.registerChapter(new GuideChapter("mock_addon", "mock_addon:ch_a", "g.a", "", "dice", 10, "mimi/ch_a"));
        reg.registerChapter(new GuideChapter("mock_addon", "mock_addon:ch_sub", "g.sub", "", "mock_addon:ch_a", 0, "mimi/ch_sub"));
        reg.registerChapter(new GuideChapter("other_addon", "other_addon:ch_tail", "g.tail", "", null, 5, "mimi/ch_tail"));
        reg.registerChapter(new GuideChapter("ghost_addon", "ghost_addon:missing", "g.m", "", "dice", 1, "mimi/no_such_chapter"));
        reg.registerEntry(new GuideEntry("mock_addon", "dice_b", "dice", "golden_dice", 20, "mimi/dice_b", "mock_addon:dice_b", null, null));
        reg.registerEntry(new GuideEntry("mock_addon", "dice_a", "dice", "golden_dice", 10, "mimi/dice_a", "mock_addon:dice_a", null, null));
        reg.registerEntry(new GuideEntry("mock_addon", "chip_x", "chips", null, 1, "mimi/chip_x", "mock_addon:chip_x", "research", "healing"));
        reg.freeze();

        // Snapshot canonical built-in targets BEFORE addon shifts indices.
        String oldTitle20 = baseBook.articles.get(20).title();
        String oldTitle100 = baseBook.articles.get(100).title();
        String oldStatus0Ref = baseBook.articles.get(baseBook.statuses.get(0).target()).id();
        String oldGoldenKey = baseBook.articles.get(baseBook.items.get("golden_dice")).key();

        MimiBook.Source mixedSource = compositeSource(baseFiles, virtual);
        MimiBook ext = new MimiBook(mixedSource, "zh_cn", reg, (k, f) -> f);
        MimiPages extPages = new MimiPages(ext, mixedSource);

        // Even old registrations anchored to dice cannot split the built-in chapters.
        check(ext.chapters.size() == 19, "merged chapters count: " + ext.chapters.size());
        for (int i = 0; i < 15; i++) {
            check(ext.chapters.get(i).key().equals(baseBook.chapters.get(i).key()), "builtin chapter " + i);
        }
        check(ext.chapters.get(14).key().equals("terms"), "terms precede addons");
        check(ext.chapters.get(15).key().equals("other_addon:ch_tail"), "first addon by order");
        check(ext.chapters.get(16).key().equals("mock_addon:ch_a"), "alpha after terms");
        check(ext.chapters.get(17).key().equals("mock_addon:ch_sub"), "addon anchor");
        check(ext.chapters.get(18).key().equals("mock_addon:ch_b"), "beta after alpha subtree");
        check(ext.atlas() == 454 + 7, "merged article count: " + ext.atlas());

        // Entry insertion order inside built-in "dice" chapter.
        int goldenIdx = ext.items.get("golden_dice");
        int diceAIdx = ext.keysToIndex.get("mock_addon:dice_a");
        int diceBIdx = ext.keysToIndex.get("mock_addon:dice_b");
        check(diceAIdx > goldenIdx + 1 && diceBIdx == diceAIdx + 1 && diceBIdx + 1 == ext.chapters.get(2).start(), "addon dice at chapter end");
        check(ext.articles.get(diceAIdx).see() == goldenIdx, "addon string go link resolves to merged golden_dice");
        check(ext.articles.get(ext.statuses.get(0).target()).id().equals(oldStatus0Ref), "status target remapped cleanly");
        check(ext.keysToIndex.get(oldGoldenKey) == goldenIdx, "built-in key remapped cleanly");

        // Localization fallback: en_us uses ch_a_en_us.json; ja_jp falls back to ch_a.json.
        MimiBook extEn = new MimiBook(mixedSource, "en_us", reg, (k, f) -> f);
        check(extEn.chapters.get(16).title().equals("Mock Alpha EN"), "en_us addon chapter localization");
        MimiBook extJa = new MimiBook(mixedSource, "ja_jp", reg, (k, f) -> f);
        check(extJa.chapters.get(16).title().equals("Mock Alpha"), "ja_jp addon fallback to base JSON");

        // Source filtering & search index rebuild (ghost_addon excluded).
        check(ext.hasAddonSources(), "has addon sources");
        check(ext.sourceFilterIds().equals(List.of("all", "astral_dice", "mock_addon", "other_addon")),
                "active source filter list: " + ext.sourceFilterIds());
        check(ext.results(ext.search("mock_unique_token")).size() == 1, "search finds addon entry");
        check(ext.results(ext.search("金骰子")).stream().anyMatch(a -> a.index() == goldenIdx), "search finds built-in under all");
        check(ext.cycleSourceFilter() && ext.sourceFilter().equals("astral_dice"), "cycle -> astral_dice");
        check(ext.results(ext.search("mock_unique_token")).isEmpty(), "astral_dice filter hides addon");
        check(ext.results(ext.search("金骰子")).stream().anyMatch(a -> a.index() == goldenIdx), "astral_dice filter keeps built-in");
        check(ext.cycleSourceFilter() && ext.sourceFilter().equals("mock_addon"), "cycle -> mock_addon");
        check(ext.results(ext.search("mock_unique_token")).size() == 1, "mock_addon filter keeps own entry");
        check(ext.results(ext.search("金骰子")).isEmpty(), "mock_addon filter hides built-in");
        check(ext.results(ext.search("other_tail_token")).isEmpty(), "mock_addon filter hides other_addon");
        check(ext.tocChapters().equals(List.of(1, 4, 16, 17, 18)),
                "tocChapters filtered to mock_addon: " + ext.tocChapters());
        check(ext.cycleSourceFilter() && ext.sourceFilter().equals("other_addon"), "cycle -> other_addon");
        check(ext.results(ext.search("other_tail_token")).size() == 1, "other_addon filter keeps own entry");
        check(ext.cycleSourceFilter() && ext.sourceFilter().equals("all"), "cycle -> all");

        // TOC pagination (> 14 chapters -> 2 TOC pages).
        check(ext.tocPages() == 2, "tocPages with 18 chapters: " + ext.tocPages());
        ext.go(Place.read(0));
        extPages.paint(frame, false);
        check(extPages.narration.toString().contains("+5 "), "home overflow entry");
        check(ext.go(Place.read(1)) && ext.tocPage == 0, "enter TOC page 0");
        extPages.paint(frame, false);
        check(extPages.hits.stream().anyMatch(h -> h.action() == MimiPages.Action.SOURCE), "source tab on TOC");
        check(ext.turn(1) && ext.pos.index() == 1 && ext.tocPage == 1, "turn to TOC page 1");
        extPages.paint(frame, false);
        check(extPages.narration.toString().contains("附属：MockAddon"), "TOC shows addon label");
        check(extPages.narration.toString().contains("2 / 2"), "TOC page indicator");
        check(ext.turn(1) && ext.pos.index() == 2, "turn from TOC page 1 to FAQ");
        check(ext.turn(-1) && ext.pos.index() == 1 && ext.tocPage == 1, "turn back from FAQ to TOC page 1");
        check(ext.back() && ext.pos.index() == 2 && ext.back() && ext.pos.index() == 1 && ext.tocPage == 1, "history preserves tocPage");

        // Render addon entry with real PNG icon, missing PNG fallback, source badge, and built-in entry without badge.
        ext.set(Place.read(diceAIdx));
        extPages.paint(frame, false);
        check(extPages.narration.toString().contains("附属：MockAddon"), "source badge narration on addon entry");
        check(extPages.hits.stream().noneMatch(h -> h.action() == MimiPages.Action.SOURCE), "no source tab in READ detail");
        int pngBlue = 0;
        for (int y = 100; y < 220; y++) for (int x = 180; x < 300; x++) {
            if ((frame.getRGB(x, y) & 0x00ffffff) == 0x33aadd) pngBlue++;
        }
        check(pngBlue > 100, "custom addon PNG texture rendered instead of '?' fallback");
        ext.set(Place.read(goldenIdx));
        extPages.paint(frame, false);
        check(!extPages.narration.toString().contains("MockAddon"), "no source badge on built-in entry");

        // Verify long Chinese addon label ("车万女仆：星骰") fits cleanly without clipping or out-of-bounds hits.
        var cnReg = new AddonGuideRegistry();
        cnReg.registerSource(new GuideSource("tlm_sample", "guide.tlm_sample", "车万女仆：星骰", "tlm_sample"));
        cnReg.registerChapter(new GuideChapter("tlm_sample", "tlm_sample:maid_coop", "g.mc", "", "party", 10, "mimi/ch_cn"));
        cnReg.freeze();
        var cnFiles = new HashMap<String, byte[]>(virtual);
        cnFiles.put("tlm_sample:mimi/ch_cn.json", """
                {
                  "title": "女仆协同",
                  "cover": "star",
                  "rows": [
                    {
                      "id": "cn_one",
                      "section": "准备",
                      "title": "装备栏与前置",
                      "ico": "star",
                      "l": "附属测试条目",
                      "r": "正文内容"
                    }
                  ]
                }
                """.getBytes(StandardCharsets.UTF_8));
        MimiBook.Source cnSource = compositeSource(baseFiles, cnFiles);
        MimiBook cnBook = new MimiBook(cnSource, "zh_cn", cnReg, (k, f) -> f);
        MimiPages cnPages = new MimiPages(cnBook, cnSource);
        int cnEntryIdx = cnBook.keysToIndex.get("tlm_sample:cn_one");
        for (var cnFrame : new BufferedImage[]{frame, new BufferedImage(1068, 600, BufferedImage.TYPE_INT_ARGB)}) {
            String dim = cnFrame.getWidth() + "x" + cnFrame.getHeight();
            cnBook.set(Place.read(1));
            check(cnBook.turn(1) && cnBook.tocPage == 1, "addon chapter on second page");
            cnPages.paint(cnFrame, false);
            check(cnPages.narration.toString().contains("附属：车万女仆：星骰"), "TOC renders full Chinese addon label (" + dim + ")");
            var cnTocMiss = new TreeSet<String>();
            cnPages.narration.codePoints().filter(c -> !Character.isWhitespace(c) && !reader.canDisplay(c))
                    .forEach(c -> cnTocMiss.add(Character.toString(c)));
            check(cnTocMiss.isEmpty(), "cn TOC missing pixel font glyphs (" + dim + "): " + cnTocMiss);
            for (var hit : cnPages.hits) {
                check(hit.x() >= 0 && hit.y() >= 0 && hit.x() + hit.w() <= MimiPages.WIDTH
                        && hit.y() + hit.h() <= MimiPages.HEIGHT, "cn TOC hit bounds (" + dim + ") " + hit);
            }
            cnBook.set(Place.read(cnEntryIdx));
            cnPages.paint(cnFrame, false);
            check(cnPages.narration.toString().contains("附属：车万女仆：星骰"), "detail badge renders full Chinese addon label (" + dim + ")");
            var cnDetailMiss = new TreeSet<String>();
            cnPages.narration.codePoints().filter(c -> !Character.isWhitespace(c) && !reader.canDisplay(c))
                    .forEach(c -> cnDetailMiss.add(Character.toString(c)));
            check(cnDetailMiss.isEmpty(), "cn detail missing pixel font glyphs (" + dim + "): " + cnDetailMiss);
            for (var hit : cnPages.hits) {
                check(hit.x() >= 0 && hit.y() >= 0 && hit.x() + hit.w() <= MimiPages.WIDTH
                        && hit.y() + hit.h() <= MimiPages.HEIGHT, "cn detail hit bounds (" + dim + ") " + hit);
            }
        }

        // Verify addon sub-entry with missing PNG and chip entry with recipe grid render cleanly.
        int subIdx = ext.keysToIndex.get("mock_addon:sub_one");
        int chipIdx = ext.keysToIndex.get("mock_addon:chip_x");
        for (int idx : List.of(subIdx, chipIdx, ext.keysToIndex.get("mock_addon:alpha_one"),
                ext.keysToIndex.get("mock_addon:beta_one"), ext.keysToIndex.get("other_addon:tail_one"))) {
            ext.set(Place.read(idx));
            extPages.paint(frame, false);
            for (var hit : extPages.hits) {
                check(hit.x() >= 0 && hit.y() >= 0 && hit.x() + hit.w() <= MimiPages.WIDTH
                        && hit.y() + hit.h() <= MimiPages.HEIGHT, "addon hit bounds " + hit);
            }
        }
        ext.set(Place.group(1));
        extPages.paint(frame, false);
        check(extPages.hits.stream().anyMatch(h -> h.action() == MimiPages.Action.SOURCE), "source tab on GROUP");
        ext.set(ext.search("mock_unique_token"));
        extPages.paint(frame, false);
        check(extPages.hits.stream().anyMatch(h -> h.action() == MimiPages.Action.SOURCE), "source tab on SEARCH");
        ext.set(new Place(MimiBook.Mode.MARKS, 0, 0, ""));
        extPages.paint(frame, false);
        check(extPages.hits.stream().anyMatch(h -> h.action() == MimiPages.Action.SOURCE), "source tab on MARKS");

        // 3. Stable bookmark migration from legacy int array + survival across addon toggle off/on.
        ext.restoreState("", 20, List.of(), false, List.of(20, 100));
        check(ext.articles.get(ext.lastRead).title().equals(oldTitle20), "legacy spread 20 migrated to exact built-in article");
        Place marksPlace = new Place(MimiBook.Mode.MARKS, 0, 0, "");
        var migratedTitles = ext.results(marksPlace).stream().map(MimiBook.Article::title).toList();
        check(migratedTitles.equals(List.of(oldTitle20, oldTitle100)), "legacy marks migrated without shifting: " + migratedTitles);
        check(ext.go(Place.read(diceAIdx)) && ext.toggleMark(), "bookmark addon entry");
        var savedKeys = ext.exportBookmarkKeys();
        var savedLegacy = ext.exportLegacyMarks();
        String savedSpreadKey = ext.exportSpreadKey();
        int savedLegacySpread = ext.exportLegacySpread();
        check(savedKeys.contains("mock_addon:dice_a") && savedKeys.size() == 3, "exported bookmark keys include addon");
        check(savedLegacy.equals(List.of(20, 100)), "exported legacy marks keep built-in indices: " + savedLegacy);

        // Toggle addon off -> built-in bookmarks stay intact, addon key survives in export.
        MimiBook toggledOff = new MimiBook(baseFiles, "zh_cn", null, (k, f) -> f);
        toggledOff.restoreState(savedSpreadKey, savedLegacySpread, savedKeys, true, savedLegacy);
        var offTitles = toggledOff.results(marksPlace).stream().map(MimiBook.Article::title).toList();
        check(offTitles.equals(List.of(oldTitle20, oldTitle100)), "addon off keeps built-in marks unshifted: " + offTitles);
        var offExportKeys = toggledOff.exportBookmarkKeys();
        check(offExportKeys.equals(savedKeys), "addon off preserves missing addon bookmarkKey");

        // Toggle addon back on -> addon bookmark restores cleanly.
        MimiBook toggledOn = new MimiBook(mixedSource, "zh_cn", reg, (k, f) -> f);
        toggledOn.restoreState(toggledOff.exportSpreadKey(), toggledOff.exportLegacySpread(), offExportKeys, true, toggledOff.exportLegacyMarks());
        check(toggledOn.results(marksPlace).size() == 3, "addon re-added restores all 3 bookmarks");
        check(toggledOn.results(marksPlace).stream().anyMatch(a -> a.key().equals("mock_addon:dice_a")),
                "addon bookmark restored after re-enable");
    }

    public static void main(String[] args) throws Exception {
        Path assets = Path.of("common/src/main/resources/assets/astral_dice/mimi");
        MimiBook.Source files = name -> Files.newInputStream(name.equals("unifont.zip") ? Path.of(args[0]) : assets.resolve(name));
        for (String locale : List.of("zh_cn", "zh_tw", "en_us", "ja_jp")) {
            MimiBook localized = new MimiBook(files, locale);
            for (var icon : List.of("mob_effect/cutter_blade_ready", "attack_card_full_power")) {
                var matches = localized.statuses.stream().filter(s -> s.icon().equals(icon)).toList();
                check(matches.size() == 1 && localized.sprites.has(icon), locale + " indicator " + icon);
                var status = matches.get(0);
                String item = icon.equals("attack_card_full_power") ? icon : "cutter_blade_chip";
                check(status.target() == localized.items.get(item), locale + " source " + item);
                check(status.ref().equals(localized.articles.get(status.target()).title()), locale + " reference " + item);
            }
            check(localized.statuses.stream().noneMatch(s -> s.icon().equals("mob_effect/cutter_ready")),
                    locale + " duplicate utility knife");
            int soup = localized.items.get("psychedelic_seafood_soup_chip");
            String title = localized.articles.get(soup).title();
            var search = localized.search(title);
            check(localized.results(search).stream().anyMatch(a -> a.id().equals("claude_sign")), locale + " soup reference");
            localized.updateLocks(Set.of(soup));
            check(!localized.redact(title).equals(title), locale + " hidden soup name");
            check(localized.results(search).isEmpty(), locale + " locked soup references");
            localized.updateLocks(Set.of());
            check(localized.results(search).stream().anyMatch(a -> a.index() == soup), locale + " unlocked soup");
            var locFont = Font.createFont(Font.TRUETYPE_FONT, assets.resolve(MimiPages.fontFile(locale)).toFile());
            var locPages = new MimiPages(localized, files);
            var locFrame = new BufferedImage(1600, 900, BufferedImage.TYPE_INT_ARGB);
            var locMissing = new TreeSet<String>();
            for (int n = 0; n < localized.total() + localized.chapters.size(); n++) {
                boolean group = n >= localized.total();
                localized.set(group ? Place.group(n - localized.total()) : Place.read(n));
                do {
                    locPages.paint(locFrame, false);
                    locPages.narration.codePoints()
                            .filter(c -> !Character.isWhitespace(c) && !locFont.canDisplay(c))
                            .forEach(c -> locMissing.add(Character.toString(c)));
                } while (group && localized.turn(1));
            }
            check(locMissing.isEmpty(), locale + " font " + MimiPages.fontFile(locale) + " missing glyphs: " + locMissing);
        }
        MimiBook book = new MimiBook(files);
        MimiPages pages = new MimiPages(book, files);
        var reader = Font.createFont(Font.TRUETYPE_FONT, assets.resolve("reader.ttf").toFile());
        var missing = new TreeSet<String>();
        checkRaster(book, pages);
        checkCompactIndex(book, pages);
        checkKeyHints(book, pages, 1068, 600, 16);
        checkKeyHints(book, pages, 1600, 900, 24);
        checkInput(pages, 1068, 600, 16);
        checkInput(pages, 1600, 900, 24);
        BufferedImage frame = new BufferedImage(1600, 900, BufferedImage.TYPE_INT_ARGB);
        check(book.atlas() == 454 && book.total() == 462 && book.statuses.size() == 94, "content");
        check(book.articles.stream().filter(a -> a.data().has("grid")).count() == 66, "recipes");
        int chip = book.titles.get("惊涛御守");
        int hidden = book.titles.get("这张券我先用");
        int parent = book.titles.get("退潮又涨潮");
        Place marks = new Place(MimiBook.Mode.MARKS, 0, 0, "");
        check(book.go(Place.read(chip)) && book.toggleMark(), "bookmark");
        check(book.go(Place.read(hidden)) && book.toggleMark() && book.back(), "back");
        check(book.pos.index() == chip && book.results(marks).size() == 2, "history");
        check(book.search("42").equals(Place.read(20)), "even page");
        check(book.search("908").equals(Place.read(453)), "last page");
        check(book.results(book.search("星盘")).stream().anyMatch(a -> a.data().has("grid")), "ingredient search");
        check(book.results(book.search("闪避反击")).get(0).title().equals("闪避反击"), "exact title");
        check(book.search("传送门放置隐形").index() >= book.atlas(), "status search");
        check(book.go(Place.group(4)) && book.go(book.nextSection()) && !book.pos.filter().isBlank(), "category");
        var locked = new HashSet<Integer>();
        for (var a : book.articles) if (!a.field("gate").isEmpty()) locked.add(a.index());
        check(locked.size() == 60, "53 chips, 2 related articles, 5 secret challenges");
        int rendered = 0;
        for (boolean restrict : List.of(false, true)) {
            Set<Integer> blocked = restrict ? locked : Set.of();
            book.updateLocks(blocked);
            check(book.results(marks).isEmpty() == restrict, "bookmark filtering");
            check(book.results(book.search("惊涛御守")).isEmpty() == restrict, "chip references");
            check(book.results(book.search("这张券我先用")).isEmpty() == restrict, "challenge references");
            for (int n = 0; n < book.total() + book.chapters.size(); n++) {
                boolean group = n >= book.total();
                book.set(group ? Place.group(n - book.total()) : Place.read(n));
                do {
                    pages.paint(frame, false);
                    pages.narration.codePoints().filter(c -> !Character.isWhitespace(c) && !reader.canDisplay(c))
                            .forEach(c -> missing.add(Character.toString(c)));
                    rendered++;
                    if (!group && n == parent) check(pages.narration.toString().contains("惊涛御守") != restrict, "redaction");
                    if (!group && blocked.contains(n))
                        check(!pages.narration.toString().contains(book.articles.get(n).title()), "narration " + n);
                    if (!group && n >= 2 && n < book.atlas() && !blocked.contains(n)) {
                        var icon = pages.hit(250, 150);
                        check(icon != null && icon.w() == 104 && icon.h() == 104 && icon.x() == 222 && icon.y() == 128, "icon " + n);
                    }
                    for (var hit : pages.hits) {
                        if (hit.target() != null && hit.target().mode() == MimiBook.Mode.READ)
                            check(!blocked.contains(hit.target().index()), "locked link " + hit);
                        check(hit.x() >= 0 && hit.y() >= 0 && hit.x() + hit.w() <= MimiPages.WIDTH
                                && hit.y() + hit.h() <= MimiPages.HEIGHT, "bounds " + hit);
                    }
                    if (args.length > 1 && !group && !restrict && Set.of(0, 20, 58, 100, 243, 244, 450).contains(n)) {
                        Files.createDirectories(Path.of(args[1]));
                        ImageIO.write(frame, "png", Path.of(args[1], "spread-" + (2*n+1) + ".png").toFile());
                    }
                } while (group && book.turn(1));
            }
        }
        book.updateLocks(Set.of());
        check(missing.isEmpty(), "book text requires a fallback font for " + missing);
        check(book.results(marks).size() == 2, "restore after grant");
        book.set(Place.read(book.atlas()));
        check(!book.turn(-1), "status atlas boundary");
        book.set(Place.read(453));
        check(!book.turn(1), "body boundary");
        pages.paint(frame, true);
        check(pages.hits.isEmpty(), "search modal");
        book.go(Place.read(20));
        book.go(book.search("星盘"));
        book.go(Place.group(2));
        book.finishReading();
        check(book.pos.equals(Place.read(20)) && !book.back(), "cached screen keeps only the last spread");
        check(book.results(marks).size() == 2, "bookmarks survive closing");
        book.sprites.remove("gui/event/investigation_stage_revelation");
        var partial = new MimiPages(book, files);
        book.set(Place.read(0));
        partial.paint(frame, false);
        book.set(Place.read(book.titles.get("调查阶段与奖励")));
        partial.paint(frame, false);
        check(partial.hits.stream().anyMatch(h -> h.label().equals("真相揭露")), "missing art retains the stage");
        checkAltarLayout(files);
        checkAddonExtensibility(files, book, pages, reader);
        System.out.println(rendered + " composited spreads including chapter lists, permissions, addons and navigation OK");
    }

    private static void checkAltarLayout(MimiBook.Source baseFiles) throws Exception {
        var reg = new AddonGuideRegistry();
        reg.registerSource(new GuideSource("altar_test", "g.altar_test", "AltarTest", "altar_test"));
        reg.registerChapter(new GuideChapter("altar_test", "altar_ch", "g.altar_ch", "", "party", 1, "mimi/altar_ch"));
        Map<String, byte[]> vf = Map.of(
                "altar_test:textures/item/mock.png", samplePng(new Color(0xee, 0xaa, 0x33)),
                "altar_test:mimi/altar_ch.json", """
                        {
                          "title": "Altar Test",
                          "cover": "altar_test:textures/item/mock.png",
                          "rows": [
                            {
                              "id": "altar_six",
                              "section": "Craft",
                              "title": "Altar Six",
                              "ico": "altar_test:textures/item/mock.png",
                              "l": "Altar 6 test",
                              "r": "Details",
                              "altar": {
                                "power": "1.00",
                                "power_label": "P 点",
                                "power_icon": "altar_test:textures/item/mock.png",
                                "result": ["Out Item", "altar_test:textures/item/mock.png"],
                                "ingredients": [
                                  ["IngA", "altar_test:textures/item/mock.png"],
                                  ["IngB", "altar_test:textures/item/mock.png"],
                                  ["IngC", "altar_test:textures/item/mock.png"],
                                  ["IngD", "altar_test:textures/item/mock.png"],
                                  ["IngE", "altar_test:textures/item/mock.png"],
                                  ["IngF", "altar_test:textures/item/mock.png"]
                                ]
                              }
                            }
                          ]
                        }
                        """.getBytes(StandardCharsets.UTF_8)
        );
        MimiBook altarBook = new MimiBook(compositeSource(baseFiles, vf), "zh_cn", reg, (k, f) -> f);
        MimiPages altarPages = new MimiPages(altarBook, compositeSource(baseFiles, vf));
        check(!altarBook.results(altarBook.search("IngF")).isEmpty(), "altar ingredient searchable");
        Integer idx = altarBook.keysToIndex.get("altar_test:altar_six");
        check(idx != null, "altar entry indexed");
        altarBook.set(Place.read(idx));
        for (int[] dim : new int[][]{{1600, 900}, {1068, 600}}) {
            altarPages.paint(new BufferedImage(dim[0], dim[1], BufferedImage.TYPE_INT_ARGB), false);
            check(altarPages.narration.toString().contains("x1.00"), "altar power rendered");
            check(altarPages.hits.stream().anyMatch(h -> h.label().equals("IngA")), "altar ingA hit");
            check(altarPages.hits.stream().anyMatch(h -> h.label().equals("Out Item")), "altar result hit");
            for (var hit : altarPages.hits) {
                check(hit.x() >= 0 && hit.y() >= 0 && hit.x() + hit.w() <= MimiPages.WIDTH
                        && hit.y() + hit.h() <= MimiPages.HEIGHT, "altar hit bounds " + hit);
            }
        }
    }
}
