package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.astral_dice.client.guide.MimiBook.Place;

import javax.imageio.ImageIO;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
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
        System.out.println(rendered + " composited spreads including chapter lists, permissions and navigation OK");
    }
}
