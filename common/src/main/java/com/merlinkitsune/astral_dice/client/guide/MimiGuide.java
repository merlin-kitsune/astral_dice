package com.merlinkitsune.astral_dice.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.merlinkitsune.astral_dice.client.KeyBindingSetup;
import com.merlinkitsune.astral_dice.client.guide.MimiBook.Place;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;
import vazkii.patchouli.client.base.ClientAdvancements;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.GuiBookEntry;
import vazkii.patchouli.client.book.gui.GuiBookLanding;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static com.merlinkitsune.astral_dice.client.guide.MimiPages.HEIGHT;
import static com.merlinkitsune.astral_dice.client.guide.MimiPages.WIDTH;

abstract class MimiGuide extends GuiBookEntry {
    private static final org.slf4j.Logger LOG = LoggerFactory.getLogger(MimiGuide.class);
    private final MimiBook index;
    private final MimiPages pages;
    private final String requestedLocale;
    private final Map<Integer, Optional<Item>> chips = new HashMap<>();
    private final Map<Integer, Integer> relatedChips = new HashMap<>();
    private final Map<Integer, String> secrets = new HashMap<>();
    private final Map<Integer, ChipResearch> researchGates = new HashMap<>();
    private final Path progress;
    private BufferedImage frame;
    private DynamicTexture texture;
    private boolean dirty = true, searching, upload;
    private String query = "";

    interface Factory { MimiGuide make(BookEntry entry) throws Exception; }

    static Screen open(Screen original, Factory factory) {
        if (!(original instanceof GuiBook gui) || original instanceof MimiGuide
                || !gui.book.id.toString().equals("astral_dice:mimi_design")) return original;
        var entries = gui.book.getContents().entries;
        var entry = entries.values().stream().filter(e -> e.getId().toString().equals("astral_dice:design"))
                .findFirst().orElse(null);
        if (entry == null || entry.isLocked() || entry.getPages().size() != 1) return original;
        if (gui instanceof GuiBookLanding) {
            if (entries.size() != 1) return original;
        } else if (!(gui instanceof GuiBookEntry page && page.getEntry() == entry)) return original;
        var data = entry.getPages().get(0).sourceObject;
        if (data == null || !data.has("mimi_design")) return original;
        try {
            if (data.get("mimi_design").getAsInt() == 1) return factory.make(entry);
        } catch (Exception invalid) {
            LOG.warn("Cannot load Mimi's design notes, using Patchouli layout", invalid);
        }
        return original;
    }

    private static String currentLocale() {
        return MimiBook.normalizeLocale(Minecraft.getInstance().getLanguageManager().getSelected());
    }

    private static String translate(String key, String fallback) {
        return key != null && !key.isBlank() && I18n.exists(key) ? I18n.get(key) : fallback;
    }

    protected MimiGuide(BookEntry entry, MimiBook.Source source, Function<String, Optional<Item>> item) throws Exception {
        super(entry.getBook(), entry);
        requestedLocale = currentLocale();
        index = new MimiBook(source, requestedLocale, AddonGuideRegistry.INSTANCE, MimiGuide::translate);
        pages = new MimiPages(index, source);
        for (var a : index.articles) {
            if (a.isBuiltin()) {
                if (a.builtinChapter() == 4 && !a.id().isEmpty()) chips.put(a.index(), item.apply(a.id()));
                if (a.builtinChapter() == 6 && !a.field("gate").isEmpty() && index.visible(a.see())) {
                    relatedChips.put(a.index(), a.see());
                }
                if (a.builtinChapter() == 13 && !a.field("gate").isEmpty()) {
                    secrets.put(a.index(), "astral_dice:party/" + a.id());
                }
            } else if (!a.gateType().isEmpty() && !a.gateId().isEmpty()) {
                switch (a.gateType().toLowerCase(Locale.ROOT)) {
                    case "advancement" -> secrets.put(a.index(), a.gateId());
                    case "chip" -> chips.put(a.index(), item.apply(a.gateId()));
                    case "research" -> {
                        for (ChipResearch topic : ChipResearch.values()) {
                            if (topic.id().equalsIgnoreCase(a.gateId())) {
                                researchGates.put(a.index(), topic);
                                break;
                            }
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        var client = Minecraft.getInstance();
        progress = client.gameDirectory.toPath().resolve("config/astral_dice/mimi-" + client.player.getUUID() + ".json");
        restore();
        refreshLocks(client);
        drawPage();
    }

    private void restore() {
        if (!Files.isRegularFile(progress)) return;
        try {
            var save = JsonParser.parseString(Files.readString(progress)).getAsJsonObject();
            String spreadKey = save.has("spreadKey") && save.get("spreadKey").isJsonPrimitive()
                    ? save.get("spreadKey").getAsString() : "";
            int legacySpread = save.has("spread") && save.get("spread").isJsonPrimitive()
                    ? save.get("spread").getAsInt() : 0;
            boolean hasBookmarkKey = save.has("bookmarkKey") && save.get("bookmarkKey").isJsonArray();
            var bookmarkKeys = new ArrayList<String>();
            if (hasBookmarkKey) {
                for (var el : save.getAsJsonArray("bookmarkKey")) {
                    if (el.isJsonPrimitive()) bookmarkKeys.add(el.getAsString());
                }
            }
            var legacyMarks = new ArrayList<Integer>();
            if (save.has("marks") && save.get("marks").isJsonArray()) {
                for (var mark : save.getAsJsonArray("marks")) {
                    if (mark.isJsonPrimitive()) legacyMarks.add(mark.getAsInt());
                }
            }
            index.restoreState(spreadKey, legacySpread, bookmarkKeys, hasBookmarkKey, legacyMarks);
        } catch (RuntimeException | IOException invalid) {
            LOG.warn("Cannot read Mimi bookmarks", invalid);
        }
    }

    private void save() {
        var data = new JsonObject();
        var marks = new JsonArray();
        index.exportLegacyMarks().forEach(marks::add);
        var bookmarkKeys = new JsonArray();
        index.exportBookmarkKeys().forEach(bookmarkKeys::add);
        data.add("marks", marks);
        data.add("bookmarkKey", bookmarkKeys);
        data.addProperty("spread", index.exportLegacySpread());
        data.addProperty("spreadKey", index.exportSpreadKey());
        try {
            Files.createDirectories(progress.getParent());
            Files.writeString(progress, data.toString());
        } catch (IOException failure) {
            LOG.warn("Cannot save Mimi bookmarks", failure);
        }
    }

    private void refreshLocks(Minecraft client) {
        var locked = new HashSet<Integer>();
        int permissions = client.player == null ? 0 : ChipResearch.permissions(client.player);
        chips.forEach((i, chip) -> {
            if (chip.isEmpty() || ChipResearch.locked(permissions, chip.get())) locked.add(i);
        });
        researchGates.forEach((i, topic) -> {
            if (client.player == null || !topic.unlocked(client.player)) locked.add(i);
        });
        relatedChips.forEach((i, source) -> {
            if (locked.contains(source)) locked.add(i);
        });
        secrets.forEach((i, key) -> {
            if (!ClientAdvancements.hasDone(key)) locked.add(i);
        });
        dirty |= index.updateLocks(locked);
    }

    private boolean current() {
        if (book.getContents().entries.get(getEntry().getId()) == getEntry() && !getEntry().isLocked()
                && requestedLocale.equals(currentLocale())) return true;
        if (minecraft.screen == this) onClose();
        return false;
    }

    @Override public void init() {
        if (!current()) return;
        super.init();
        clearWidgets();
        super.onFirstOpened();
        // Patchouli can reopen a cached reader after a key or language change.
        dirty = true;
        refreshLocks(minecraft);
    }

    @Override public void tick() {
        if (!current()) return;
        super.tick();
        refreshLocks(minecraft);
    }

    @Override public void removed() {
        index.finishReading();
        save();
        if (texture != null) release();
        texture = null;
        frame = null;
        searching = false;
        query = "";
        dirty = true;
        super.removed();
    }

    @Override public Component getNarrationMessage() {
        if (pages == null) return getTitle();
        drawPage();
        return Component.literal(pages.narration.toString());
    }

    protected abstract DynamicTexture allocate(int width, int height);
    protected abstract void transfer(DynamicTexture texture, int[] pixels);
    protected abstract void release();

    private static String keyName(KeyMapping mapping) {
        return (mapping.isUnbound() ? Component.translatable("astral_dice.guide.unbound")
                : mapping.getTranslatedKeyMessage()).getString();
    }

    private void drawPage() {
        var window = Minecraft.getInstance().getWindow();
        var raster = MimiPages.Raster.fit(window.getWidth(), window.getHeight());
        if (frame == null || frame.getWidth() != raster.width() || frame.getHeight() != raster.height()) {
            frame = new BufferedImage(raster.width(), raster.height(), BufferedImage.TYPE_INT_ARGB);
            dirty = true;
        }
        if (!dirty) return;
        pages.paint(frame, searching, query, keyName(KeyBindingSetup.OPEN_CARD_INVENTORY_KEY),
                keyName(KeyBindingSetup.ACTIVATE_SIGN_KEY));
        dirty = false;
        upload = true;
    }

    protected final void prepare() {
        drawPage();
        if (texture != null && (texture.getPixels().getWidth() != frame.getWidth()
                || texture.getPixels().getHeight() != frame.getHeight())) {
            release();
            texture = null;
        }
        if (texture == null) texture = allocate(frame.getWidth(), frame.getHeight());
        if (upload) {
            transfer(texture, ((DataBufferInt) frame.getRaster().getDataBuffer()).getData());
            texture.upload();
            upload = false;
        }
    }

    protected record View(float x, float y, float w, float h, double mouseX, double mouseY) {}

    protected final View view(int w, int h) {
        var window = minecraft.getWindow();
        int pw = Math.max(1, window.getWidth()), ph = Math.max(1, window.getHeight());
        var raster = MimiPages.Raster.fit(pw, ph);
        int vw = raster.width() * raster.zoom(), vh = raster.height() * raster.zoom();
        // The orthographic projection uses the exact GUI scale. Only mouse coordinates use rounded dimensions.
        float pixel = (float) (1.0 / window.getGuiScale());
        return new View((pw - vw) / 2 * pixel, (ph - vh) / 2 * pixel, vw * pixel, vh * pixel,
                pw * (double) pixel / Math.max(1, w), ph * (double) pixel / Math.max(1, h));
    }

    private MimiPages.Hit hit(View v, double x, double y) {
        drawPage();
        return pages.hit((x * v.mouseX - v.x) * WIDTH / v.w, (y * v.mouseY - v.y) * HEIGHT / v.h);
    }

    protected final Component hover(View v, double x, double y) {
        var h = hit(v, x, y);
        if (h == null) return null;
        return Component.literal(h.label());
    }

    private boolean changed(boolean moved) {
        if (moved) {
            dirty = true;
            playBookFlipSound(book);
        }
        return true;
    }

    private boolean search(boolean open) {
        searching = open;
        query = "";
        dirty = true;
        return true;
    }

    protected final boolean click(double x, double y, int button) {
        if (searching) {
            var v = view(width, height);
            double dx = (x * v.mouseX - v.x) * WIDTH / v.w, dy = (y * v.mouseY - v.y) * HEIGHT / v.h;
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && dx >= 392 && dx < 1488 && dy >= 376 && dy < 656)
                return true;
            return search(false);
        }
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) return changed(index.back());
        var h = hit(view(width, height), x, y);
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || h == null) return false;
        return switch (h.action()) {
            case GO -> changed(index.go(h.target()));
            case MARK -> changed(index.toggleMark());
            case SOURCE -> changed(index.cycleSourceFilter());
            case PREV -> changed(index.turn(-1));
            case NEXT -> changed(index.turn(1));
            case BACK -> changed(index.back());
            case SEARCH -> search(true);
            case CLOSE -> { onClose(); yield true; }
            default -> true;
        };
    }

    protected final boolean scroll(double vertical) {
        return searching || vertical != 0 && changed(index.turn(vertical > 0 ? -1 : 1));
    }

    protected final boolean type(int c) {
        if (!searching) return false;
        // Older clients deliver supplementary characters as two consecutive UTF-16 units.
        boolean completingPair = c <= Character.MAX_VALUE && Character.isLowSurrogate((char) c)
                && !query.isEmpty() && Character.isHighSurrogate(query.charAt(query.length() - 1));
        if (c >= 32 && c != 127 && (completingPair || query.codePointCount(0, query.length()) < 96)) {
            query += Character.toString(c);
            dirty = true;
        }
        return true;
    }

    private boolean edit(int code, boolean ctrl) {
        switch (code) {
            case GLFW.GLFW_KEY_ESCAPE -> search(false);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                if (!query.isBlank()) {
                    var destination = index.search(query);
                    search(false);
                    changed(index.go(destination));
                }
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (!query.isEmpty()) {
                    query = ctrl ? "" : query.substring(0, query.offsetByCodePoints(query.length(), -1));
                    dirty = true;
                }
            }
            case GLFW.GLFW_KEY_V -> {
                if (ctrl) minecraft.keyboardHandler.getClipboard().codePoints().limit(96).forEach(this::type);
            }
        }
        return true;
    }

    protected final boolean key(int code, int modifiers, boolean inventory) {
        boolean ctrl = (modifiers & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0;
        if (searching) return edit(code, ctrl);
        if (inventory || code == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return switch (code) {
            case GLFW.GLFW_KEY_F -> ctrl && search(true);
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP -> scroll(1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN -> scroll(-1);
            case GLFW.GLFW_KEY_HOME -> changed(index.go(Place.read(0)));
            case GLFW.GLFW_KEY_END -> changed(index.go(Place.read(index.atlas() - 1)));
            case GLFW.GLFW_KEY_M -> changed(index.go(Place.read(1)));
            case GLFW.GLFW_KEY_BACKSPACE -> changed(index.back());
            default -> false;
        };
    }
}
