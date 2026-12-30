package com.merlinkitsune.astral_dice.client.guide;

import com.merlinkitsune.astral_dice.client.guide.MimiBook.Article;
import com.merlinkitsune.astral_dice.client.guide.MimiBook.Mode;
import com.merlinkitsune.astral_dice.client.guide.MimiBook.Place;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipInputStream;

/** Compose at a fixed design resolution only on navigation or permission changes. */
final class MimiPages {
    static final int WIDTH = 1880, HEIGHT = 1060;
    private static final int LEFT = 222, RIGHT = 1007, COLUMN = 650;
    private static final int TITLE = 48, ICON = 104, BODY = 30, LINE = 38, CELL = 88;
    private static final int INK = 0x402d32, WINE = 0x973952, TEAL = 0x15616a, BROWN = 0x86522a,
            GOLD = 0xc69558, PAPER = 0xfbf1d3;
    private static final Pattern TOKEN = Pattern.compile("[（(][0-9]+:[0-9]+[)）]|[A-Za-z0-9:%.+×/−-]+|.");
    private static final Pattern LEVEL_LINE = Pattern.compile("(?:LV|Lv)[1-6][\\s\\u3000].*");
    private static final String[] VANILLA = {"speed","weakness","slowness","hunger","darkness","regeneration",
            "resistance","instant_health","absorption","strength","mining_fatigue","blindness","nausea","poison","wither"};

    private static final Set<Integer> CARDS_HINTS = Set.of(3, 65, 446);
    private static final Set<Integer> SKILL_HINTS = Set.of(18, 447);
    private static final int IDX_DODGE_COUNTER = 81, IDX_FIGHT_POISON = 101,
            IDX_ICON_NUMBERS = 203, IDX_SCHOOL_LIMIT = 204,
            IDX_HEALING = 205, IDX_STARLIGHT = 206, IDX_MARKED = 207, IDX_CHARGE = 208,
            IDX_INVESTIGATION = 244, IDX_GAIN_STARLIGHT = 283,
            IDX_PERMIT = 296, IDX_GARBLED = 297;
    private static final List<Integer> FLASH_INDICES = List.of(298, 302, 306, 310, 314);
    private static final Map<Integer, Integer> SCHOOL_FLASH = Map.of(
            IDX_STARLIGHT, 298, IDX_HEALING, 302, IDX_MARKED, 306, IDX_CHARGE, 310);
    private static final Map<String, Integer> GATE_FLASH = Map.of(
            "星光许可", 298, "治愈许可", 302, "标记许可", 306, "充能许可", 310, "高阶许可", 314);

    enum Action { GO, BACK, SEARCH, MARK, SOURCE, NEXT, PREV, CLOSE, HINT }
    record Hit(int x, int y, int w, int h, String label, Action action, Place target) {
        boolean contains(double px, double py) { return px>=x && py>=y && px<x+w && py<y+h; }
    }
    final List<Hit> hits = new ArrayList<>();
    final StringBuilder narration = new StringBuilder();
    private final MimiBook book;
    private final MimiBook.Ui ui;
    private final MimiBook.Source source;
    private final BufferedImage paper, sheet;
    private final Map<String, BufferedImage> pictures = new HashMap<>();
    private final Set<String> missingPictures = new java.util.HashSet<>();
    private final Font font;
    private final Map<Integer,Font> sizes = new HashMap<>();
    private final byte[] advances = new byte[Character.MAX_VALUE + 1];
    private final short[] glyphRows = new short[advances.length * 16];
    private final Pattern[] effectPatterns;
    private final String weakMarkName;
    private Graphics2D g, ink;
    private double scaleX, scaleY;

    static String fontFile(String locale) {
        return switch (locale) {
            case "zh_tw" -> "reader_zh_tw.ttf";
            case "ja_jp" -> "reader_ja_jp.ttf";
            case "en_us" -> "reader_en_us.ttf";
            default -> "reader.ttf";
        };
    }

    MimiPages(MimiBook book, MimiBook.Source source) throws IOException, FontFormatException {
        this.book = book;
        this.ui = book.ui;
        this.source = source;
        try (var bg = source.open("paper.png"); var icons = source.open("sheet.png"); var ttf = openFont(source, book.locale)) {
            paper = ImageIO.read(bg);
            sheet = ImageIO.read(icons);
            font = Font.createFont(Font.TRUETYPE_FONT, ttf);
        }
        if (paper == null || sheet == null || paper.getWidth()!=1600 || paper.getHeight()!=HEIGHT) throw new IOException("Invalid art");
        loadFallback(source);
        for (var entry : book.sprites.entrySet()) {
            var a = entry.getValue().getAsJsonArray();
            pictures.put(entry.getKey(), sheet.getSubimage(a.get(0).getAsInt(),a.get(1).getAsInt(),
                    a.get(2).getAsInt(),a.get(3).getAsInt()));
        }
        if (book.isLatin()) {
            effectPatterns = new Pattern[ui.effects().size()];
            for (int i = 0; i < effectPatterns.length; i++) {
                effectPatterns[i] = Pattern.compile("\\b" + Pattern.quote(ui.effects().get(i)) + "\\b", Pattern.CASE_INSENSITIVE);
            }
        } else {
            effectPatterns = null;
        }
        weakMarkName = book.statuses.stream()
                .filter(s -> s.icon().equals("mob_effect/weak_mark"))
                .map(MimiBook.Status::name).findFirst().orElse("");
    }

    private static java.io.InputStream openFont(MimiBook.Source source, String locale) throws IOException {
        String preferred = fontFile(locale);
        if (preferred.equals("reader.ttf")) return source.open(preferred);
        try {
            return source.open(preferred);
        } catch (IOException missing) {
            return source.open("reader.ttf");
        }
    }

    // Queries may contain characters outside the book's subset. Index the BMP without per-glyph objects.
    private void loadFallback(MimiBook.Source source) throws IOException {
        try (var zip = new ZipInputStream(source.open("unifont.zip"))) {
            for (var entry=zip.getNextEntry(); entry!=null; entry=zip.getNextEntry()) {
                if (!entry.getName().endsWith(".hex")) continue;
                var reader = new BufferedReader(new InputStreamReader(zip, StandardCharsets.US_ASCII));
                String line;
                while ((line=reader.readLine())!=null) {
                    int split=line.indexOf(':');
                    if (split<4 || split>6) continue;
                    int c=Integer.parseInt(line,0,split,16);
                    if (c < 32 || c > Character.MAX_VALUE || advances[c] != 0) continue;
                    int stride=(line.length()-split-1)/16;
                    if (stride!=2 && stride!=4) continue;
                    advances[c] = (byte) (stride * 4);
                    for (int i=0;i<16;i++) {
                        int p=split+1+i*stride;
                        glyphRows[c*16+i] = (short) (Integer.parseInt(line,p,p+stride,16) << (16 - advances[c]));
                    }
                }
            }
        }
    }

    // Keep the paper near the 1360 x 900 footprint of Ren's guide at 1080p.
    record Raster(int width, int height, int zoom) {
        static Raster fit(int w, int h) {
            int full = Math.min(w / 1760, h / 990);
            int compact = Math.min(w / 1174, h / 660);
            if (full > 0 && full * 3 >= compact * 2) return new Raster(1600, 900, full);
            if (compact > 0 || w >= 1068 && h >= 600) return new Raster(1068, 600, Math.max(1, compact));
            double fit = Math.min(w / (double) WIDTH, h / (double) HEIGHT);
            return new Raster(Math.max(1, (int) (WIDTH * fit)), Math.max(1, (int) (HEIGHT * fit)), 1);
        }
    }

    void paint(BufferedImage frame, boolean searching) {
        paint(frame, searching, "");
    }

    void paint(BufferedImage frame, boolean searching, String query) {
        paint(frame, searching, query, "", "");
    }

    void paint(BufferedImage frame, boolean searching, String query, String cardsKey, String skillKey) {
        g = frame.createGraphics();
        ink = frame.createGraphics();
        hits.clear();
        narration.setLength(0);
        try {
            g.setBackground(new Color(0,true));
            g.clearRect(0,0,frame.getWidth(),frame.getHeight());
            scaleX = frame.getWidth() / (double) WIDTH;
            scaleY = frame.getHeight() / (double) HEIGHT;
            g.scale(scaleX, scaleY);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            ink.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            g.drawImage(paper,140,0,null);
            int i = book.pos.index();
            if (book.pos.mode()!=Mode.READ) directory();
            else if (i>=book.atlas()) atlas(i-book.atlas());
            else if (i==0) home();
            else if (i==1) contents();
            else if (!book.visible(i)) locked(book.articles.get(i));
            else {
                var article = book.articles.get(i);
                detail(article);
                if (!searching) {
                    if (CARDS_HINTS.contains(article.builtinIndex())) keyHint(cardsKey);
                    else if (SKILL_HINTS.contains(article.builtinIndex())) keyHint(skillKey);
                }
            }
            tabs();
            if (searching) {
                hits.clear();
                rect(0,0,WIDTH,HEIGHT,new Color(36,20,33,148));
                rect(392,376,1096,280,BROWN);
                rect(398,382,1084,268,PAPER);
                String modalTitle = ui.searchModalTitle();
                int mz = fitSize(modalTitle, 34, 1010);
                text(trimTo(modalTitle, mz, 1010),435,449,mz,TEAL);
                rect(434,479,1012,80,GOLD);
                rect(437,482,1006,74,0xfff9e8);
                text(ui.searchModalHint(),435,614,28,BROWN);
                input(query);
            }
        } finally {
            g.dispose();
            ink.dispose();
            g = ink = null;
        }
    }

    Hit hit(double x, double y) {
        for (int i=hits.size()-1;i>=0;i--) if (hits.get(i).contains(x,y)) return hits.get(i);
        return null;
    }

    private void link(int x,int y,int w,int h,String label,Place place) {
        hits.add(new Hit(x,y,w,h,label,Action.GO,place));
    }
    private void button(int x,int y,int w,int h,String label,Action action) {
        hits.add(new Hit(x,y,w,h,label,action,null));
    }
    private void rect(int x,int y,int w,int h,Color c) { g.setColor(c); g.fillRect(x,y,w,h); }
    private void rect(int x,int y,int w,int h,int color) { rect(x,y,w,h,new Color(color)); }
    private Font sized(int z) { return sizes.computeIfAbsent(z,k -> font.deriveFont((float) k)); }
    // Compact pages are also doubled at 1440p. Keep even captions at native 16 px to preserve dense strokes.
    private int textSize(int z) {
        if (scaleX < 0.56) return Math.max(1, (int) Math.round(z * scaleX));
        if (scaleX < 0.75) return z < 40 ? 16 : z < 60 ? 24 : 36;
        return z <= 25 ? 16 : z < 40 ? 24 : z < 60 ? 36 : 48;
    }

    private boolean bitmap(char c, int size) {
        return advances[c] != 0 && (size == 16 || !font.canDisplay(c));
    }

    private int pixels(String s, int size) {
        var metrics = ink.getFontMetrics(sized(size));
        int w = 0, begin = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!bitmap(c, size)) continue;
            if (begin < i) w += metrics.stringWidth(s.substring(begin, i));
            w += advances[c] * size / 16;
            begin = i + 1;
        }
        return begin < s.length() ? w + metrics.stringWidth(s.substring(begin)) : w;
    }

    private int width(String s,int z) {
        return (int) Math.ceil(pixels(s, textSize(z)) / scaleX);
    }

    private int fitSize(String s, int z, int max) {
        if (width(s, z) <= max) return z;
        for (int cand : new int[]{48, 36, 24, 16}) {
            if (cand < z && width(s, cand) <= max) return cand;
        }
        return Math.min(z, 24);
    }

    private String trimTo(String s, int z, int max) {
        if (width(s, z) <= max) return s;
        int end = s.length();
        while (end > 0) {
            end = s.offsetByCodePoints(end, -1);
            String cand = s.substring(0, end) + "…";
            if (width(cand, z) <= max) return cand;
        }
        return "…";
    }

    private void input(String query) {
        int left = (int) Math.round(455 * scaleX), right = (int) Math.round(1425 * scaleX);
        int size = textSize(BODY), top = (int) Math.round(519 * scaleY) - size/2;
        int caret = Math.max(1, size / 12), gap = Math.max(1, size / 6);
        String tail = query;
        while (!tail.isEmpty() && pixels(tail, size) + gap + caret > right - left)
            tail = tail.substring(tail.offsetByCodePoints(0, 1));
        var clip = ink.getClip();
        ink.clipRect(left, top - 2, right - left, size + 4);
        ink.setColor(new Color(TEAL));
        drawText(tail, left, top + size * 14 / 16, size);
        ink.fillRect(left + pixels(tail, size) + gap, top, caret, size);
        ink.setClip(clip);
        narration.append(query).append('\n');
    }

    private void text(String s,int x,int y,int z,int color) {
        int size = textSize(z);
        int px = (int) Math.round(x * scaleX), baseline = (int) Math.round(y * scaleY);
        ink.setColor(new Color(color));
        drawText(s, px, baseline, size);
        narration.append(s).append('\n');
    }

    private void drawText(String s, int px, int baseline, int size) {
        ink.setFont(sized(size));
        int begin = 0;
        for (int j = 0; j < s.length(); j++) {
            char c = s.charAt(j);
            if (!bitmap(c, size)) continue;
            if (begin < j) {
                String part = s.substring(begin,j);
                ink.drawString(part, px, baseline);
                px += ink.getFontMetrics().stringWidth(part);
            }
            int top = baseline - size * 14 / 16;
            for (int row = 0; row < 16; row++) {
                int bits = glyphRows[c*16 + row] & 0xffff;
                while (bits != 0) {
                    int k = Integer.numberOfLeadingZeros(bits) - 16;
                    ink.fillRect(px + k*size/16, top + row*size/16,
                            (k+1)*size/16 - k*size/16, (row+1)*size/16 - row*size/16);
                    bits ^= 0x8000 >> k;
                }
            }
            px += advances[c] * size / 16;
            begin = j+1;
        }
        if (begin < s.length()) ink.drawString(s.substring(begin), px, baseline);
    }
    private void center(String s,int x,int y,int z,int color) { text(s,x-width(s,z)/2,y,z,color); }
    private void right(String s,int x,int y,int z,int color) { text(s,x-width(s,z),y,z,color); }
    private BufferedImage loadExternalIcon(String key) {
        if (source == null || key == null || key.indexOf(':') < 0 || missingPictures.contains(key)) return null;
        int colon = key.indexOf(':');
        String ns = key.substring(0, colon);
        String rawPath = key.substring(colon + 1);
        while (rawPath.startsWith("/")) rawPath = rawPath.substring(1);
        var candidates = new java.util.LinkedHashSet<String>();
        if (rawPath.endsWith(".png")) {
            candidates.add(rawPath);
        } else if (rawPath.startsWith("textures/")) {
            candidates.add(rawPath + ".png");
        } else {
            candidates.add("textures/" + rawPath + ".png");
            candidates.add(rawPath + ".png");
        }
        for (String path : candidates) {
            try (var in = source.open(ns, path)) {
                BufferedImage img = ImageIO.read(in);
                if (img != null) {
                    pictures.put(key, img);
                    return img;
                }
            } catch (IOException | RuntimeException ignored) {
            }
        }
        missingPictures.add(key);
        return null;
    }

    private void icon(String key,int x,int y,int size) {
        var im = pictures.get(key);
        if (im == null) im = loadExternalIcon(key);
        if (im==null) {
            // A partial resource pack can omit an illustration far beyond the first spread.
            rect(x,y,size,size,GOLD);
            rect(x+3,y+3,size-6,size-6,PAPER);
            center("?",x+size/2,y+size*2/3,size/2,BROWN);
            return;
        }
        double scale = (double) size/Math.max(im.getWidth(),im.getHeight());
        int w=(int)Math.round(im.getWidth()*scale), h=(int)Math.round(im.getHeight()*scale);
        g.drawImage(im,x+(size-w)/2,y+(size-h)/2,w,h,null);
    }
    private void badge(String key,int x,int y,int size) {
        g.setColor(new Color(238,215,160,115));
        g.fillOval(x-5,y-5,size+10,size+10);
        icon(key,x,y,size);
    }
    private void tag(int x,String label) {
        tag(x, label, COLUMN - 44);
    }
    private void tag(int x,String label,int max) {
        rect(x+3,77,14,14,GOLD);
        int z = fitSize(label, 26, Math.max(40, max));
        String shown = trimTo(label, z, Math.max(40, max));
        text(shown,x+36,96,z,BROWN);
        int d=52+width(shown,z), limit = x + 44 + Math.max(40, max);
        if (x+d < limit) rect(x+d,84,limit-(x+d),2,GOLD);
    }
    private int sourceBadge(int x, String badgeText, String sourceLabel) {
        int maxText = 296;
        int z = fitSize(badgeText, 20, maxText);
        String shown = trimTo(badgeText, z, maxText);
        int bw = Math.min(314, width(shown, z) + 16);
        int bx = x + COLUMN - bw;
        rect(bx, 68, bw, 34, GOLD);
        rect(bx + 2, 70, bw - 4, 30, 0xe8d4a8);
        center(shown, bx + bw / 2, 92, z, TEAL);
        button(bx, 68, bw, 34, book.sourcePrefix() + ": " + sourceLabel, Action.HINT);
        return bw + 8;
    }
    private void foot(int x,String label) {
        int z = fitSize(label, 27, COLUMN - 48);
        String shown = trimTo(label, z, COLUMN - 48);
        int w=Math.max(0,(COLUMN-width(shown,z)-40)/2);
        if (w > 0) {
            rect(x,975,w,2,GOLD);
            rect(x+COLUMN-w,975,w,2,GOLD);
        }
        center(shown,x+COLUMN/2,986,z,BROWN);
    }
    private void footer(int i) {
        var a=book.articles.get(i);
        foot(LEFT,book.chapters.get(a.chapter()).title()+"　·　"+number(a.page()));
        foot(RIGHT,number(a.page()+1)+"　·　"+ui.tabToc());
        link(LEFT,950,COLUMN,52,ui.headingChapterIndex(),Place.group(a.chapter()));
        link(RIGHT,950,COLUMN,52,ui.tabToc(),Place.read(1));
    }
    private static String number(int p) { return (p<10?"00":p<100?"0":"")+p; }

    private int uniformSize(List<String> labels, int z, int max) {
        int out = z;
        for (String s : labels) out = Math.min(out, fitSize(s, z, max));
        return out;
    }

    private void tab(boolean left,int y,String label,Action action,Place target,boolean active,int z) {
        tab(left, y, label, label, action, target, active, z);
    }
    private void tab(boolean left,int y,String label,String tip,Action action,Place target,boolean active,int z) {
        int x=left?10:1736, c=active?WINE:TEAL;
        rect(x,y+6,134,66,0x342437);
        rect(x+6,y,122,78,0x342437);
        rect(x+4,y+9,126,60,GOLD);
        rect(x+9,y+4,116,70,GOLD);
        rect(x+7,y+12,120,54,c);
        rect(x+12,y+7,110,64,c);
        center(trimTo(label, z, 114),x+67,y+49,z,PAPER);
        hits.add(new Hit(x,y,134,78,tip,action,target));
    }
    private void tabs() {
        var p=book.pos;
        boolean read=p.mode()==Mode.READ;
        var labels = new ArrayList<>(List.of(
                ui.tabCover(), ui.tabToc(), ui.tabChapter(), ui.tabStatus(),
                ui.tabSearch(), ui.tabMarks(), ui.tabBack(), ui.tabClose()));
        String markLabel = read && book.visible(p.index()) ? (book.marks.contains(p.index()) ? ui.tabMarkRemove() : ui.tabMarkAdd()) : null;
        boolean hasSection = p.mode()==Mode.GROUP && book.sections().size()>2;
        boolean hasSource = book.hasAddonSources() && (p.mode()!=Mode.READ || p.index()==1);
        String sourceLabel = hasSource ? book.sourceFilterLabel() : null;
        if (markLabel != null) labels.add(markLabel);
        if (hasSection) labels.add(ui.tabSection());
        if (hasSource) labels.add(sourceLabel);
        if (p.index()>book.first()) labels.add(ui.tabPrev());
        if (p.index()<book.last()) labels.add(ui.tabNext());
        int tz = uniformSize(labels, 28, 114);
        tab(true,76,ui.tabCover(),Action.GO,Place.read(0),read && p.index()==0,tz);
        tab(true,163,ui.tabToc(),Action.GO,Place.read(1),read && p.index()==1,tz);
        tab(true,250,ui.tabChapter(),Action.GO,book.chapter(),p.mode()==Mode.GROUP,tz);
        tab(true,337,ui.tabStatus(),Action.GO,Place.read(book.atlas()),read && p.index()>=book.atlas(),tz);
        tab(true,424,ui.tabSearch(),Action.SEARCH,null,p.mode()==Mode.SEARCH,tz);
        tab(true,511,ui.tabMarks(),Action.GO,new Place(Mode.MARKS,0,0,""),p.mode()==Mode.MARKS,tz);
        tab(true,766,ui.tabBack(),Action.BACK,null,false,tz);
        tab(false,76,ui.tabClose(),Action.CLOSE,null,false,tz);
        if (markLabel != null) {
            boolean marked=book.marks.contains(p.index());
            tab(false,163,markLabel,Action.MARK,null,marked,tz);
        }
        if (hasSection) tab(false,163,ui.tabSection(),Action.GO,book.nextSection(),true,tz);
        if (hasSource) {
            boolean filtered = !AddonGuideRegistry.ALL_FILTER_ID.equals(book.sourceFilter());
            tab(false,250,sourceLabel,book.sourcePrefix()+": "+sourceLabel,Action.SOURCE,null,filtered,tz);
        }
        if (p.index()>book.first()) tab(true,879,ui.tabPrev(),Action.PREV,null,false,tz);
        if (p.index()<book.last()) tab(false,879,ui.tabNext(),Action.NEXT,null,false,tz);
    }

    private void keyHint(String key) {
        if (key.isEmpty()) return;
        String line = ui.keyHintPrefix() + key;
        if (width(line, BODY) > COLUMN) {
            button(LEFT, 870, COLUMN, 64, line, Action.HINT);
            line = trimTo(line, BODY, COLUMN);
        }
        text(line, LEFT, 911, BODY, TEAL);
    }

    private void jump(int x,int y,int i,String title) {
        jump(x, y, i, title, 29);
    }
    private void jump(int x,int y,int i,String title,int preferredZ) {
        if (!book.visible(i)) return;
        var dest=book.articles.get(i);
        String pg = "P."+number(dest.page())+" >";
        int maxTitle = COLUMN - 69 - width(pg, 26) - 16;
        int z = fitSize(title, preferredZ, maxTitle);
        rect(x,y+62,COLUMN,2,0xe1c088);
        icon(book.icon(dest),x+4,y+6,46);
        text(trimTo(title, z, maxTitle),x+65,y+41,z,TEAL);
        right(pg,x+COLUMN-4,y+41,26,BROWN);
        link(x,y,COLUMN,64,title,Place.read(i));
    }
    private List<String> wrap(String input,int z,int max) {
        var lines = new ArrayList<String>();
        var matcher = TOKEN.matcher(input);
        StringBuilder line = new StringBuilder();
        int length=0;
        while (matcher.find()) {
            String token=matcher.group();
            int w=width(token,z);
            int after=matcher.end();
            while (after<input.length() && "，。？：、”》！)）.,!?:;".indexOf(input.charAt(after))>=0) after++;
            if (length+w+width(input.substring(matcher.end(),after),z)>max && length>0) {
                lines.add(line.toString().stripTrailing());
                line.setLength(0);
                length=0;
                if (token.isBlank()) continue;
            }
            line.append(token);
            length+=w;
        }
        if (!line.isEmpty()) lines.add(line.toString().stripTrailing());
        return lines;
    }
    private void home() {
        var a=book.articles.get(0);
        tag(LEFT,ui.headingCover());
        icon("mimi_sign",LEFT+32,137,146);
        int titleZ = fitSize(ui.bookTitle(), 64, COLUMN - 216);
        text(ui.bookTitle(),LEFT+213,209,titleZ,WINE);
        int subZ = fitSize(ui.bookSubtitle(), 29, COLUMN - 216);
        text(ui.bookSubtitle(),LEFT+216,267,subZ,BROWN);
        rect(LEFT,320,COLUMN,2,GOLD);
        int leftZ = 32, leftStep = 47;
        var leftLines = new ArrayList<String>();
        for (String s : a.left().split("\n")) {
            if (s.startsWith("——") || s.startsWith("—")) leftLines.add("\0" + s);
            else leftLines.addAll(wrap(s, leftZ, COLUMN - 15));
        }
        if (388 + leftLines.size() * leftStep > 602) {
            leftZ = 24; leftStep = 34;
            leftLines.clear();
            for (String s : a.left().split("\n")) {
                if (s.startsWith("——") || s.startsWith("—")) leftLines.add("\0" + s);
                else leftLines.addAll(wrap(s, leftZ, COLUMN - 15));
            }
        }
        int y = leftLines.size() > 5 ? 365 : 388;
        for (String line : leftLines) {
            if (line.startsWith("\0")) right(line.substring(1),LEFT+COLUMN-8,y,leftZ,WINE);
            else { text(line,LEFT,y,leftZ,INK); y+=leftStep; }
        }
        rect(LEFT,610,COLUMN,78,GOLD);
        rect(LEFT+3,613,COLUMN-6,72,0xfffae8);
        String hint = ui.searchPlaceholder();
        int hz = fitSize(hint, 29, COLUMN - 140);
        text(trimTo(hint, hz, COLUMN - 140),LEFT+20,659,hz,TEAL);
        right("Ctrl+F",LEFT+COLUMN-20,659,26,BROWN);
        button(LEFT,610,COLUMN,78,ui.tabSearch(),Action.SEARCH);
        text(ui.headingFaq(),LEFT,748,35,TEAL);
        int faqMax = COLUMN - 69 - width("P.999 >", 26) - 16;
        int faqZ = uniformSize(List.of(ui.faq1(), ui.faq2(), ui.faq3()), 29, faqMax);
        jump(LEFT,760,book.resolveBuiltin(IDX_DODGE_COUNTER),ui.faq1(),faqZ);
        jump(LEFT,824,book.resolveBuiltin(IDX_INVESTIGATION),ui.faq2(),faqZ);
        jump(LEFT,888,book.resolveBuiltin(IDX_PERMIT),ui.faq3(),faqZ);
        foot(LEFT,ui.footerCover());
        tag(RIGHT,ui.headingOpen());
        int rz = 29, rStep = 42, rGap = 17;
        int rEst = 0;
        for (String s : a.right().split("\n")) {
            if (s.isBlank()) rEst += rGap;
            else rEst += wrap(s, rz, COLUMN - 15).size() * rStep;
        }
        if (165 + rEst > 515) { rz = 24; rStep = 31; rGap = 11; }
        y = 165;
        for (String s : a.right().split("\n")) {
            if (s.isBlank()) y += rGap;
            for (String line : wrap(s, rz, COLUMN - 15)) {
                text(line, RIGHT, y, rz, INK);
                y += rStep;
            }
        }
        text(ui.headingTocMain(),RIGHT,555,40,WINE);
        int barOff = width(ui.headingTocMain(), 40) + 18;
        if (barOff < COLUMN) rect(RIGHT+barOff,541,COLUMN-barOff,2,GOLD);
        int maxIdxName = 306 - 52 - width("999", 24) - 8;
        boolean overflow = book.chapters.size() > 15;
        int shownCount = overflow ? 13 : book.chapters.size() - 1;
        var idxTitles = new ArrayList<String>();
        for (int i = 1; i <= shownCount; i++) idxTitles.add(book.chapters.get(i).title());
        if (overflow) idxTitles.add("+" + (book.chapters.size() - 14) + " " + ui.headingToc() + " >");
        int idxZ = uniformSize(idxTitles, 28, maxIdxName);
        for (int i = 1; i <= shownCount; i++) {
            var c = book.chapters.get(i);
            int x = RIGHT + ((i - 1) % 2) * 338, top = 581 + (i - 1) / 2 * 51;
            String pg = number(2 * c.start() + 1);
            icon(c.cover(), x, top, 42);
            text(trimTo(c.title(), idxZ, maxIdxName), x + 52, top + 33, idxZ, TEAL);
            right(pg, x + 306, top + 32, 24, BROWN);
            link(x, top, 312, 51, c.title(), Place.group(i));
        }
        if (overflow) {
            int x = RIGHT + 338, top = 581 + 6 * 51;
            String more = "+" + (book.chapters.size() - 14) + " " + ui.headingToc() + " >";
            icon("mimi_sign", x, top, 42);
            text(trimTo(more, idxZ, 306 - 52), x + 52, top + 33, idxZ, WINE);
            link(x, top, 312, 51, ui.headingToc(), Place.read(1));
        }
        foot(RIGHT,ui.footerToc());
        link(RIGHT,950,COLUMN,50,ui.headingToc(),Place.read(1));
    }
    private void contents() {
        var visible = book.tocChapters();
        int tocPages = book.tocPages();
        int pageStart = book.tocPage * 14;
        int pageEnd = Math.min(visible.size(), pageStart + 14);
        boolean filtered = book.hasAddonSources() && !AddonGuideRegistry.ALL_FILTER_ID.equals(book.sourceFilter());
        int maxTitle = COLUMN - 96 - width(ui.pageStart(999), 26) - 16;
        var allTitles = new ArrayList<String>();
        for (int idx = pageStart; idx < pageEnd; idx++) {
            int i = visible.get(idx);
            String chapNum = i < 10 ? "0" + i : Integer.toString(i);
            allTitles.add(chapNum + "　" + book.chapters.get(i).title());
        }
        int rowZ = allTitles.isEmpty() ? 36 : uniformSize(allTitles, 36, maxTitle);
        int headZ = uniformSize(List.of(ui.headingTocLeft(), ui.headingTocRight()), TITLE, COLUMN);
        int footLinkZ = uniformSize(List.of(ui.headingFaq(), ui.headingStatusQuick()), 30, COLUMN);
        for (int j=0;j<2;j++) {
            int x=j==0?LEFT:RIGHT;
            String headTag = ui.headingToc() + (filtered ? " [" + book.sourceFilterLabel() + "]" : "");
            tag(x,headTag);
            String head = j==0?ui.headingTocLeft():ui.headingTocRight();
            text(head,x,170,headZ,WINE);
            for (int k=0;k<7;k++) {
                int listPos = pageStart + j * 7 + k;
                if (listPos >= pageEnd) break;
                int i = visible.get(listPos), y = 201 + k * 96;
                var c=book.chapters.get(i);
                String pg = ui.pageStart(2*c.start()+1);
                String chapNum = i < 10 ? "0" + i : Integer.toString(i);
                String full = chapNum+"　"+c.title();
                icon(c.cover(),x+6,y+6,66);
                if (c.isBuiltin()) {
                    text(trimTo(full, rowZ, maxTitle),x+96,y+51,rowZ,INK);
                } else {
                    text(trimTo(full, rowZ, maxTitle),x+96,y+39,rowZ,INK);
                    String addonTag = book.addonBadgeText(c.sourceId());
                    int az = fitSize(addonTag, 20, maxTitle);
                    text(trimTo(addonTag, az, maxTitle),x+96,y+72,az,BROWN);
                }
                right(pg,x+COLUMN-4,y+49,26,TEAL);
                rect(x,y+84,COLUMN,2,0xd7b577);
                link(x,y,464,89,ui.indexSuffix(c.title()),Place.group(i));
                link(x+464,y,COLUMN-464,89,c.title(),Place.read(c.start()));
            }
            String label=j==0?ui.headingFaq():ui.headingStatusQuick();
            text(trimTo(label, footLinkZ, COLUMN),x,931,footLinkZ,TEAL);
            link(x,886,COLUMN,60,label,Place.read(j==0?2:book.atlas()));
            String footerText = tocPages > 1
                    ? ui.tabToc() + "　·　" + (book.tocPage + 1) + " / " + tocPages
                    : ui.tabToc() + "　·　" + number(3 + j);
            foot(x, footerText);
        }
    }
    private void directory() {
        var p=book.pos;
        List<Article> list=book.results(p);
        int count=Math.max(1,(list.size()+15)/16);
        String title=switch(p.mode()) {
            case GROUP -> book.chapters.get(p.chapter()).title()+" / "+(p.filter().isEmpty()?ui.allSections():p.filter());
            case MARKS -> ui.headingMarks();
            default -> ui.headingSearch();
        };
        if (book.hasAddonSources() && !AddonGuideRegistry.ALL_FILTER_ID.equals(book.sourceFilter())) {
            title += " [" + book.sourceFilterLabel() + "]";
        }
        int maxT = COLUMN - 90 - width("999 >", 28) - 12;
        var visTitles = new ArrayList<String>();
        var visSubs = new ArrayList<String>();
        for (int n = p.index()*16; n < Math.min(list.size(), p.index()*16+16); n++) {
            var a = list.get(n);
            visTitles.add(a.title());
            String sub = book.chapters.get(a.chapter()).title()+"　"+a.section();
            if (!a.isBuiltin()) sub += "　·　"+book.addonBadgeText(a.sourceId());
            visSubs.add(sub);
        }
        int tz = visTitles.isEmpty() ? 34 : uniformSize(visTitles, 34, maxT);
        int sz = visSubs.isEmpty() ? 25 : uniformSize(visSubs, 25, maxT);
        for (int j=0;j<2;j++) {
            int x=j==0?LEFT:RIGHT;
            tag(x,title+"　·　"+(p.index()+1)+" / "+count);
            for (int k=0;k<8;k++) {
                int n=p.index()*16+j*8+k,y=127+k*102;
                if (n>=list.size()) break;
                var a=list.get(n);
                String pg = number(a.page())+" >";
                icon(book.icon(a),x,y+11,66);
                text(trimTo(a.title(), tz, maxT),x+90,y+40,tz,WINE);
                String sub = book.chapters.get(a.chapter()).title()+"　"+a.section();
                if (!a.isBuiltin()) sub += "　·　"+book.addonBadgeText(a.sourceId());
                text(trimTo(sub, sz, maxT),x+90,y+78,sz,BROWN);
                right(pg,x+COLUMN-4,y+52,28,TEAL);
                rect(x,y+95,COLUMN,2,0xe3c487);
                link(x,y,COLUMN,97,a.title(),Place.read(a.index()));
            }
        }
        if (list.isEmpty()) {
            boolean marks=p.mode()==Mode.MARKS;
            badge("mimi_sign",LEFT+253,245,144);
            String eTitle = marks?ui.marksEmptyTitle():ui.searchEmptyTitle();
            String eHint = marks?ui.marksEmptyHint():ui.searchEmptyHint();
            center(trimTo(eTitle, fitSize(eTitle, 36, COLUMN), COLUMN),LEFT+COLUMN/2,525,fitSize(eTitle, 36, COLUMN),WINE);
            center(trimTo(eHint, fitSize(eHint, 30, COLUMN), COLUMN),LEFT+COLUMN/2,600,fitSize(eHint, 30, COLUMN),INK);
        }
        int chipsCh = book.resolveBuiltinChapter(4);
        int terminalCh = book.resolveBuiltinChapter(11);
        if (p.mode()==Mode.GROUP && p.chapter()==chipsCh && book.articles.stream().anyMatch(a -> a.chapter()==chipsCh && !book.visible(a.index()))) {
            String banner = ui.lockedPermitBanner();
            int bz = fitSize(banner, 26, COLUMN);
            text(trimTo(banner, bz, COLUMN),LEFT,986,bz,TEAL);
            link(LEFT,950,COLUMN,50,book.chapters.get(terminalCh).title(),Place.group(terminalCh));
        } else foot(LEFT,ui.count(list.size()));
        foot(RIGHT,ui.footerBackToc());
        link(RIGHT,950,COLUMN,50,ui.tabToc(),Place.read(1));
    }

    private void atlas(int n) {
        int pagesCount = book.total() - book.atlas();
        var visRefs = new ArrayList<String>();
        for (int i = n*12; i < Math.min(book.statuses.size(), n*12+12); i++) {
            var s = book.statuses.get(i);
            if (book.visible(s.target())) visRefs.add(s.ref()+"  P."+(2*s.target()+1));
        }
        int rz = visRefs.isEmpty() ? 24 : uniformSize(visRefs, 24, 300);
        int nz = 34;
        for (int i = n*12; i < Math.min(book.statuses.size(), n*12+12); i++) {
            var s = book.statuses.get(i);
            if (!book.visible(s.target())) continue;
            String ref = s.ref()+"  P."+(2*s.target()+1);
            int maxName = Math.max(120, COLUMN - 108 - width(ref, rz) - 16);
            nz = Math.min(nz, fitSize(s.name(), 34, maxName));
        }
        for (int j=0;j<2;j++) {
            int x=j==0?LEFT:RIGHT;
            tag(x,ui.statusPage(n+1, pagesCount));
            for (int k=0;k<6;k++) {
                int i=n*12+j*6+k,y=134+k*134;
                if (i>=book.statuses.size()) break;
                var s=book.statuses.get(i);
                if (!book.visible(s.target())) {
                    text(ui.lockedShort(),x+12,y+70,28,BROWN);
                    continue;
                }
                badge(s.icon(),x+3,y+14,80);
                String ref = s.ref()+"  P."+(2*s.target()+1);
                int maxName = Math.max(120, COLUMN - 108 - width(ref, rz) - 16);
                text(trimTo(s.name(), nz, maxName),x+108,y+37,nz,WINE);
                right(ref,x+COLUMN-2,y+36,rz,TEAL);
                var sumLines = wrap(s.summary(), 25, COLUMN - 108);
                if (sumLines.size() <= 1) {
                    text(s.summary(),x+108,y+88,25,INK);
                } else {
                    for (int li = 0; li < Math.min(2, sumLines.size()); li++) {
                        String sl = li == 1 && sumLines.size() > 2
                                ? trimTo(sumLines.get(li) + " " + sumLines.get(2), 24, COLUMN - 108)
                                : sumLines.get(li);
                        text(sl,x+108,y+70+li*28,24,INK);
                    }
                }
                rect(x,y+116,COLUMN,2,0xd7b577);
                link(x,y,COLUMN,120,s.name()+" · "+s.ref(),Place.read(s.target()));
            }
            foot(x,ui.statusFoot(n*2+j+1));
            link(x,948,COLUMN,53,ui.tabToc(),Place.read(1));
        }
    }

    private void locked(Article a) {
        boolean secret = a.builtinChapter()==13 || "advancement".equalsIgnoreCase(a.gateType());
        tag(LEFT,book.chapters.get(a.chapter()).title());
        tag(RIGHT,ui.headingConditions());
        badge(secret?"star":"party_terminal",LEFT+273,250,ICON);
        String lt = secret?ui.lockedAdvTitle():ui.lockedShort();
        center(trimTo(lt, fitSize(lt, TITLE, COLUMN), COLUMN),LEFT+325,460,fitSize(lt, TITLE, COLUMN),WINE);
        String lh = secret?ui.lockedAdvHint():ui.lockedChipHint();
        int hy = 242;
        for (String line : wrap(lh, BODY, COLUMN)) {
            text(line, RIGHT, hy, BODY, INK);
            hy += LINE;
        }
        int advCh = book.resolveBuiltinChapter(13);
        int i = secret && advCh >= 0 ? book.chapters.get(advCh).start() : book.resolveBuiltin(IDX_PERMIT);
        if (book.visible(i)) jump(RIGHT,Math.max(310, hy+24),i,book.articles.get(i).title());
        footer(a.index());
    }

    private int measureBody(Article a,boolean right,int y,int z,int lineStep,int blankStep) {
        for (String line:book.redact(right?a.right():a.left()).split("\n")) {
            if (line.isBlank()) { y+=blankStep; continue; }
            int dx=0;
            boolean level=LEVEL_LINE.matcher(line).matches();
            boolean indent=book.chapters.get(a.chapter()).builtinChapter()==2 && (line.startsWith("　　　") || line.startsWith("   "));
            if (level || indent) {
                line=level?line.substring(3).stripLeading():line.stripLeading();
                dx=69;
            }
            if (!right) for (var material:a.pairs("supply")) {
                var pair=material.getAsJsonArray();
                if (line.startsWith(pair.get(0).getAsString()+" ×")) dx=79;
            }
            int cnt=wrap(line,z,COLUMN-dx).size();
            y+=cnt*(dx==79?78:lineStep);
        }
        return y;
    }

    private int body(Article a,boolean right,int y,int maxY) {
        int z=BODY, lineStep=LINE, blankStep=16;
        if (measureBody(a, right, y, z, lineStep, blankStep) > maxY) {
            lineStep = 31; blankStep = 10;
            if (measureBody(a, right, y, z, lineStep, blankStep) > maxY) {
                z = 24; lineStep = 24; blankStep = 8;
            }
        }
        int x=right?RIGHT:LEFT;
        for (String line:book.redact(right?a.right():a.left()).split("\n")) {
            if (line.isBlank()) { y+=blankStep; continue; }
            int dx=0;
            boolean level=LEVEL_LINE.matcher(line).matches();
            boolean indent=book.chapters.get(a.chapter()).builtinChapter()==2 && (line.startsWith("　　　") || line.startsWith("   "));
            boolean header=!level && !indent && !book.isLatin() && line.length()<24 && line.contains("　");
            if (level || indent) {
                if (level) {
                    int bh = z == BODY ? 34 : 24;
                    rect(x,y+1,58,bh,0xe8d4a8);
                    center(line.substring(0,3),x+29,y+(z==BODY?27:20),z==BODY?26:20,WINE);
                    line=line.substring(3).stripLeading();
                } else {
                    line=line.stripLeading();
                }
                dx=69;
            }
            if (!right) for (var material:a.pairs("supply")) {
                var pair=material.getAsJsonArray();
                if (line.startsWith(pair.get(0).getAsString()+" ×")) {
                    icon(pair.get(1).getAsString(),x,y,62);
                    dx=79;
                }
            }
            boolean quoted = line.startsWith("“") || line.startsWith("\"") || line.startsWith("「");
            int color=header?TEAL:quoted?WINE:INK;
            for (var s:wrap(line,z,COLUMN-dx)) {
                text(s,x+dx,y+(dx==79?45:z),z,color);
                y+=dx==79?78:lineStep;
            }
        }
        return y;
    }

    private void slot(int x,int y,int size,String key,boolean result) {
        rect(x,y,size,size,result?0xb63a64:0x9c8071);
        rect(x+4,y+4,size-8,size-8,0xfff7df);
        rect(x+4,y+4,size-12,size-12,result?0xffefe1:0xe6d6b8);
        rect(x+4,y+4,size-12,5,0xbaa688);
        rect(x+4,y+4,5,size-12,0xbaa688);
        if (!key.isEmpty()) icon(key,x+11,y+11,size-22);
    }

    private void altar(Article a, int top) {
        var altar = a.data().getAsJsonObject("altar");
        int cx = LEFT + COLUMN / 2;
        int slotSize = 84;
        var ingredients = altar.has("ingredients") && altar.get("ingredients").isJsonArray()
                ? altar.getAsJsonArray("ingredients")
                : new com.google.gson.JsonArray();
        int count = Math.min(6, ingredients.size());
        int[][] positions = switch (count) {
            case 6 -> new int[][]{
                {cx - 102, top + 12}, {cx + 18, top + 12},
                {cx - 224, top + 112}, {cx + 140, top + 112},
                {cx - 224, top + 216}, {cx + 140, top + 216}
            };
            case 5 -> new int[][]{
                {cx - 102, top + 12}, {cx + 18, top + 12},
                {cx - 224, top + 112}, {cx + 140, top + 112},
                {cx - 224, top + 216}
            };
            case 4 -> new int[][]{
                {cx - 102, top + 12}, {cx + 18, top + 12},
                {cx - 216, top + 150}, {cx + 132, top + 150}
            };
            case 3 -> new int[][]{
                {cx - 42, top + 12},
                {cx - 216, top + 164}, {cx + 132, top + 164}
            };
            case 2 -> new int[][]{
                {cx - 216, top + 128}, {cx + 132, top + 128}
            };
            case 1 -> new int[][]{
                {cx - 42, top + 12}
            };
            default -> new int[0][0];
        };
        for (int i = 0; i < count; i++) {
            var el = ingredients.get(i);
            if (!el.isJsonArray()) continue;
            var pair = el.getAsJsonArray();
            String name = pair.size() >= 1 && pair.get(0).isJsonPrimitive() ? pair.get(0).getAsString() : "";
            String key = pair.size() >= 2 && pair.get(1).isJsonPrimitive() ? pair.get(1).getAsString() : "";
            int sx = positions[i][0];
            int sy = positions[i][1];
            slot(sx, sy, slotSize, key, false);
            if (key.isEmpty()) continue;
            var dest = book.items.get(key);
            if (dest == null) button(sx, sy, slotSize, slotSize, name, Action.HINT);
            else if (book.visible(dest)) link(sx, sy, slotSize, slotSize, name, Place.read(dest));
        }

        // Center power point icon and cost text ("x1.00" / "x0.30")
        String powerIcon = altar.has("power_icon") && altar.get("power_icon").isJsonPrimitive()
                ? altar.get("power_icon").getAsString() : "";
        String powerLabel = altar.has("power_label") && altar.get("power_label").isJsonPrimitive()
                ? altar.get("power_label").getAsString() : "P";
        String powerText = altar.has("power") && altar.get("power").isJsonPrimitive()
                ? altar.get("power").getAsString() : "0.00";
        if (!powerText.startsWith("x") && !powerText.startsWith("×")) powerText = "x" + powerText;
        if (!powerIcon.isEmpty()) {
            icon(powerIcon, cx - 28, top + 130, 56);
            button(cx - 32, top + 126, 64, 64, powerLabel + " " + powerText, Action.HINT);
        }
        center(powerText, cx, top + 220, 28, BROWN);

        // Bottom arrow pointing right into the output slot
        int resSize = 98;
        int rx = cx - resSize / 2;
        int ry = top + 322;
        int ay = ry + resSize / 2;
        int ax = rx - 66;
        rect(ax, ay - 6, 32, 12, INK);
        for (int i = 0; i < 4; i++) rect(ax + 30 + i * 6, ay - 22 + i * 5, 6, 44 - i * 10, INK);

        String resName = a.title();
        String resKey = book.icon(a);
        if (altar.has("result") && altar.get("result").isJsonArray()) {
            var res = altar.getAsJsonArray("result");
            if (res.size() >= 1 && res.get(0).isJsonPrimitive() && !res.get(0).getAsString().isBlank()) {
                resName = res.get(0).getAsString();
            }
            if (res.size() >= 2 && res.get(1).isJsonPrimitive() && !res.get(1).getAsString().isBlank()) {
                resKey = res.get(1).getAsString();
            }
        }
        slot(rx, ry, resSize, resKey, true);
        var resDest = book.items.get(resKey);
        if (resDest == null || resDest == a.index()) button(rx, ry, resSize, resSize, resName, Action.HINT);
        else if (book.visible(resDest)) link(rx, ry, resSize, resSize, resName, Place.read(resDest));
    }

    private void grid(Article a,int top) {
        int x=RIGHT+26, y=top+6, ax=RIGHT+386, mid=y+CELL*3/2;
        rect(x-6,y-6,CELL*3+12,CELL*3+12,0xa58a74);
        var cells=a.pairs("grid");
        for (int i=0;i<9;i++) {
            var pair=cells.get(i).getAsJsonArray();
            String key=pair.get(1).getAsString(), name=pair.get(0).getAsString();
            int sx=x+(i%3)*CELL, sy=y+(i/3)*CELL;
            slot(sx,sy,CELL,key,false);
            if (key.isEmpty()) continue;
            var dest=book.items.get(key);
            if (dest==null) button(sx,sy,CELL,CELL,name,Action.HINT);
            else if (book.visible(dest)) link(sx,sy,CELL,CELL,name,Place.read(dest));
        }
        int cat = book.chapters.get(a.chapter()).builtinChapter();
        int shade=cat==2?0x684388:cat==1?0xa42156:TEAL;
        rect(ax-46,mid-9,60,18,shade);
        for (int i=0;i<5;i++) rect(ax+9+i*8,mid-36+i*8,8,72-i*16,shade);
        if (a.data().has("shapeless") && a.data().get("shapeless").getAsBoolean()) {
            int t=mid-91;
            for (int d:new int[]{-1,1}) {
                rect(ax-32,t+d*14-3,16,6,BROWN);
                for (int i=0;i<8;i++) rect(ax-16+i*4,t+d*(14-i*4)-3,6,6,BROWN);
                rect(ax+14,t-d*14-3,14,6,BROWN);
                for (int i=0;i<3;i++) rect(ax+20+i*5,t-d*14-12+i*5,5,24-10*i,BROWN);
            }
            button(ax-38,t-30,76,60,ui.shapeless(),Action.HINT);
        }
        slot(RIGHT+482,mid-67,134,book.icon(a),true);
        button(RIGHT+482,mid-67,134,134,a.title(),Action.HINT);
    }

    private Integer resolveRelated(String line) {
        int fw = line.indexOf('　');
        if (fw >= 0 && fw + 1 < line.length()) {
            String cand = line.substring(fw + 1).strip();
            Integer i = book.titles.get(cand);
            if (i != null) return i;
            i = book.titlesLower.get(cand.toLowerCase(java.util.Locale.ROOT));
            if (i != null) return i;
        }
        int col = line.indexOf(": ");
        if (col >= 0 && col + 2 < line.length()) {
            String cand = line.substring(col + 2).strip();
            Integer i = book.titles.get(cand);
            if (i != null) return i;
            i = book.titlesLower.get(cand.toLowerCase(java.util.Locale.ROOT));
            if (i != null) return i;
        }
        return line.length() > 3 ? book.titles.get(line.substring(3)) : null;
    }

    private void related(Article a) {
        var lines=a.right().split("\n");
        int y=132, step=lines.length>9?47:76;
        for (var line:lines) {
            Integer i=resolveRelated(line);
            if (i==null) {
                int z = fitSize(line, BODY, COLUMN);
                text(trimTo(line, z, COLUMN),RIGHT,y+31,z,TEAL);
            } else if (!book.visible(i)) continue;
            else if (step==76) jump(RIGHT,y,i,line);
            else {
                var target=book.articles.get(i);
                String pg = "P."+number(target.page())+" >";
                int maxT = COLUMN - 55 - width(pg, 26) - 12;
                int z = fitSize(line, 29, maxT);
                icon(book.icon(target),RIGHT,y,38);
                text(trimTo(line, z, maxT),RIGHT+55,y+32,z,TEAL);
                right(pg,RIGHT+COLUMN,y+32,26,BROWN);
                link(RIGHT,y,COLUMN,45,line,Place.read(i));
            }
            y+=step;
        }
    }

    private void statusLink(int i,int x,int y,int w,int z) {
        var s=book.statuses.get(i);
        icon(s.icon(),x+w/2-35,y,70);
        center(trimTo(s.name(), z, w - 8),x+w/2,y+105,z,TEAL);
        link(x,y-5,w,120,s.name()+" · "+ui.tabStatus(),Place.read(book.atlas()+i/12));
    }
    private void extras(Article a,int y,int rightY) {
        String large=a.field("large"), actor=a.field("actor");
        var statuses=new ArrayList<Integer>();
        for (int i=0;i<book.statuses.size();i++) {
            var s=book.statuses.get(i);
            if (book.visible(s.target()) && (s.target()==a.index() ||
                    a.id().equals("investigation_stage") && s.icon().equals("mob_effect/concealment"))) statuses.add(i);
        }
        if (!large.isEmpty()) {
            badge(large,LEFT+205,y+(948-y-240)/2,240);
            if (!statuses.isEmpty()) {
                int i=statuses.get(0);
                var s=book.statuses.get(i);
                int top=rightY+46;
                icon(s.icon(),RIGHT,top,80);
                String st = ui.statusChipText(s.name());
                int stz = fitSize(st, 29, COLUMN - 110);
                text(trimTo(st, stz, COLUMN - 110),RIGHT+110,top+27,stz,TEAL);
                var sumLines = wrap(s.summary(), 24, COLUMN - 110);
                for (int li = 0; li < Math.min(2, sumLines.size()); li++) {
                    text(sumLines.get(li),RIGHT+110,top+68+li*28,24,INK);
                }
                link(RIGHT,top,COLUMN,90,s.name(),Place.read(book.atlas()+i/12));
            }
        } else if (!actor.isEmpty() && !actor.equals(book.icon(a))) {
            badge(actor,LEFT+253,y+32,144);
        } else if (a.builtinChapter()==6 && SCHOOL_FLASH.containsKey(a.builtinIndex())) {
            var task=book.articles.get(book.resolveBuiltin(SCHOOL_FLASH.get(a.builtinIndex())));
            jump(LEFT,y+60,task.index(),ui.questText(task.title()));
            jump(LEFT,y+130,book.chapters.get(book.resolveBuiltinChapter(4)).start(),book.chapters.get(book.resolveBuiltinChapter(4)).title());
            if (!statuses.isEmpty()) link(LEFT,128,ICON,ICON,ui.tabStatus(),Place.read(book.atlas()+statuses.get(0)/12));
        } else if (!statuses.isEmpty() && y+150<=948) {
            int n=Math.min(3,statuses.size());
            var sNames = new ArrayList<String>();
            for (int k=0;k<n;k++) sNames.add(book.statuses.get(statuses.get(k)).name());
            int slZ = uniformSize(sNames, 25, COLUMN/n - 8);
            rect(LEFT,y+15,COLUMN,2,GOLD);
            for (int k=0;k<n;k++) statusLink(statuses.get(k),LEFT+k*COLUMN/n,y+35,COLUMN/n,slZ);
        } else if (y+128<=948) {
            List<String> icons=switch(a.builtinIndex()) {
                case IDX_SCHOOL_LIMIT, IDX_ICON_NUMBERS -> List.of("starlight","mob_effect/healing","mob_effect/marked","mob_effect/charge");
                case IDX_GAIN_STARLIGHT -> List.of("starlight","gui/token");
                case IDX_PERMIT, IDX_GARBLED -> FLASH_INDICES.stream().map(idx -> book.articles.get(book.resolveBuiltin(idx)).icon()).toList();
                default -> List.of();
            };
            for (int k=0;k<icons.size();k++) icon(icons.get(k),LEFT+(k*2+1)*325/icons.size()-48,y+26,96);
        }
        if (a.builtinChapter()==4 && !a.field("gate").isEmpty() && statuses.isEmpty()) {
            Integer flashIdx = GATE_FLASH.get(a.field("gate"));
            if (flashIdx != null) {
                var task=book.articles.get(book.resolveBuiltin(flashIdx));
                jump(RIGHT,rightY+45,task.index(),ui.researchText(task.title()));
            }
        }
        var stages=a.pairs("stages");
        for (int i=0;i<stages.size();i++) {
            var s=stages.get(i).getAsJsonArray();
            int x=RIGHT+(i*2+1)*325/stages.size()-64;
            icon(s.get(1).getAsString(),x,rightY+35,128);
            button(x,rightY+35,128,128,s.get(0).getAsString(),Action.HINT);
        }
    }

    private int vanilla(Article a,int y) {
        int cat = book.chapters.get(a.chapter()).builtinChapter();
        if (cat < 0 || cat > 8 || a.builtinIndex()==IDX_FIGHT_POISON) return y;
        var effects=new ArrayList<Integer>();
        String input=weakMarkName.isEmpty() ? (a.left()+a.right()) : (a.left()+a.right()).replace(weakMarkName,"");
        var names = ui.effects();
        for (int i=0;i<names.size();i++) {
            boolean match = effectPatterns != null ? effectPatterns[i].matcher(input).find() : input.contains(names.get(i));
            if (match) effects.add(i);
        }
        int height=(effects.size()+4)/5*112;
        if (effects.isEmpty() || y+height+22+(a.field("large").isEmpty()?0:145)>850) return y;
        int vz = 24;
        for (int i=0;i<effects.size();i++) {
            int k=effects.get(i),n=Math.min(5,effects.size()-i/5*5);
            int slotW = COLUMN / n - 8;
            vz = Math.min(vz, fitSize(names.get(k), 24, slotW));
        }
        for (int i=0;i<effects.size();i++) {
            int k=effects.get(i),n=Math.min(5,effects.size()-i/5*5);
            int x=RIGHT+(i%5*2+1)*325/n, top=y+22+i/5*112;
            icon("vanilla/"+VANILLA[k],x-32,top,64);
            int slotW = COLUMN / n - 8;
            center(trimTo(names.get(k), vz, slotW),x,top+94,vz,TEAL);
        }
        return y+height+22;
    }

    private void detail(Article a) {
        int h=a.chapter();
        int cat=book.chapters.get(h).builtinChapter();
        int tagReserve = a.isBuiltin() ? 0 : sourceBadge(LEFT, book.addonBadgeText(a.sourceId()), book.sourceLabel(a.sourceId()));
        tag(LEFT,book.chapters.get(h).title()+"　/　"+a.section(), COLUMN - 44 - tagReserve);
        link(LEFT,50,COLUMN - tagReserve,62,ui.headingChapterIndex(),Place.group(h));
        badge(book.icon(a),LEFT,128,ICON);
        int maxTitle = COLUMN - ICON - 24;
        if (width(a.title(), TITLE) <= maxTitle) {
            text(a.title(),LEFT+ICON+24,197,TITLE,WINE);
        } else {
            int tz = 36;
            var tLines = wrap(a.title(), tz, maxTitle);
            if (tLines.size() > 2) {
                tz = 24;
                tLines = wrap(a.title(), tz, maxTitle);
            }
            int step = tz == 36 ? 40 : 28;
            int startY = tLines.size() == 1 ? 193 : 168;
            for (int li = 0; li < Math.min(2, tLines.size()); li++) {
                text(tLines.get(li),LEFT+ICON+24,startY+li*step,tz,WINE);
            }
        }
        button(LEFT,128,ICON,ICON,a.title(),Action.HINT);
        boolean grid=a.data().has("grid");
        boolean altar=a.data().has("altar") && a.data().get("altar").isJsonObject();
        tag(RIGHT,grid?(cat==2?ui.headingUpgradeRecipe():ui.headingRecipe()):switch (cat) {
            case 3 -> ui.headingCards();
            case 4 -> ui.headingChips();
            case 7 -> ui.headingEvents();
            case 11 -> ui.headingTerminal();
            case 13 -> a.isBuiltin() ? ui.headingAdvancements() : ui.headingDetail();
            default -> ui.headingDetail();
        });
        int leftMaxY = altar ? 378 : 936;
        int rightStartY = 132 + (grid && cat!=2 ? 306 : 0);
        int rightMaxY = grid && cat==2 ? 562 : (book.visible(a.see()) ? 856 : 936);
        int y = altar && a.left().isBlank() ? 252 : body(a,false,252,leftMaxY);
        if (altar) {
            int altarTop = Math.max(264, Math.min(500, y + 18));
            altar(a, altarTop);
            y = altarTop + 436;
        }
        if (a.builtinChapter()==13) {
            related(a);
            extras(a,y,132);
        }
        else {
            int end=body(a,true,rightStartY,rightMaxY);
            if (grid) grid(a,cat==2?end+18:135);
            else end=vanilla(a,end);
            extras(a,y,end);
        }
        if (book.visible(a.see())) jump(RIGHT,870,a.see(),ui.seeAlsoText(book.articles.get(a.see()).title()));
        footer(a.index());
    }
}
