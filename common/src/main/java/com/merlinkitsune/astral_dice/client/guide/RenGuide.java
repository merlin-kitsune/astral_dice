package com.merlinkitsune.astral_dice.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.merlinkitsune.astral_dice.client.ChipResearchDisplay;
import com.merlinkitsune.astral_dice.compat.jei.GuideRecipeBridge;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;
import vazkii.patchouli.api.PatchouliAPI;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.client.book.BookPage;
import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.gui.GuiBookEntry;
import vazkii.patchouli.client.book.gui.GuiBookLanding;
import vazkii.patchouli.common.item.ItemModBook;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Patchouli owns item lookup, entry loading, reading history and the current spread. */
abstract class RenGuide<T> extends GuiBookEntry {
    private static final int WIDTH = 1560, HEIGHT = 1020;
    private static final int RETURN = -1, HINT = -2;

    protected record Link(int x, int y, int w, int h, String label, int to) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    protected record View(int x, int y, int half, int height) {}
    private static final String CARDS = "{cards}", SKILL = "{skill}";
    private static final String LOCKED_CHIP = "{locked_chip}", LOCKED_ICON = "{locked_chip_icon}";
    private static final String MIMI_ICON = "{mimi_design}";
    private static final Component LOCKED_NAME = ChipResearchDisplay.name();
    private record Page<T>(T normal, T cards, T skill, T both) {
        T select(boolean wideCards, boolean wideSkill) {
            if (wideCards && wideSkill && both != null) return both;
            if (wideCards && cards != null) return cards;
            if (wideSkill && skill != null) return skill;
            return normal;
        }
    }
    private record Spread<T>(Page<T> left, Page<T> right, List<Link> links, List<Link> captions, String narration) {}
    private final Map<Link, Link> wideBoxes = new IdentityHashMap<>();
    private boolean wideCards, wideSkill;
    private boolean recipeUnavailable;
    private final KeyMapping cards;
    private final KeyMapping skill;
    private final List<Spread<T>> sheets = new ArrayList<>();
    private int reading;

    static Screen open(Screen screen, Function<BookEntry, ? extends RenGuide<?>> factory) {
        if (!(screen instanceof GuiBook gui) || screen instanceof RenGuide<?>
                || !gui.book.id.toString().equals("astral_dice:astral_guide")) return screen;
        var contents = gui.book.getContents();
        BookEntry rules = contents.entries.values().stream()
                .filter(e -> e.getId().toString().equals("astral_dice:rules")).findFirst().orElse(null);
        if (rules == null || rules.isLocked()) return screen;
        if (gui instanceof GuiBookLanding) {
            // Keep Patchouli's category index reachable when a pack adds entries.
            if (contents.entries.size() != 1) return screen;
        } else if (!(gui instanceof GuiBookEntry page && page.getEntry() == rules)) return screen;

        // Resource packs may supply an ordinary Patchouli entry instead of the illustrated layout.
        List<BookPage> pages = rules.getPages();
        if (pages.size() < 4 || pages.size() % 2 != 0) return screen;
        for (int i = 0; i < pages.size(); i++) {
            JsonObject page = pages.get(i).sourceObject;
            if (page == null || !page.has("ren_text") || !page.has("images")
                    || (i % 2 == 0 && !page.has("ren_links"))) return screen;
        }
        RenGuide<?> reader;
        try {
            reader = factory.apply(rules);
        } catch (RuntimeException malformed) {
            // Patchouli can still display image pages with malformed optional reader metadata.
            LoggerFactory.getLogger(RenGuide.class).warn("Ignoring invalid rulebook layout", malformed);
            return screen;
        }
        reader.spread = Math.max(0, Math.min(gui.getSpread(), reader.directory()));
        return reader;
    }

    protected RenGuide(BookEntry rules, Function<String, T> texture, KeyMapping cards, KeyMapping skill) {
        super(rules.getBook(), rules);
        this.cards = cards;
        this.skill = skill;
        List<BookPage> pages = rules.getPages();
        for (int i = 0; i < pages.size(); i += 2) {
            JsonObject left = pages.get(i).sourceObject, right = pages.get(i + 1).sourceObject;
            List<Link> links = new ArrayList<>();
            for (JsonElement element : left.getAsJsonArray("ren_links")) {
                JsonObject link = element.getAsJsonObject();
                String label = link.get("label").getAsString();
                int target = link.has("to") ? link.get("to").getAsBigDecimal().intValueExact() : HINT;
                if (label.isBlank() || target < HINT || target >= pages.size() / 2)
                    throw new IllegalArgumentException("Invalid rulebook link");
                Link normal = linkBox(link.getAsJsonArray("rect"), label, target);
                links.add(normal);
                if (link.has("wide_rect") && target == HINT && (CARDS.equals(label) || SKILL.equals(label))) {
                    wideBoxes.put(normal, linkBox(link.getAsJsonArray("wide_rect"), label, target));
                }
            }
            List<Link> captions = links.stream().filter(l -> l.to == HINT
                    && (CARDS.equals(l.label) || SKILL.equals(l.label) || LOCKED_CHIP.equals(l.label))).toList();
            sheets.add(new Spread<>(page(left, texture), page(right, texture), links, captions,
                    left.get("ren_text").getAsString() + "\n" + right.get("ren_text").getAsString()));
        }
    }

    private static Link linkBox(JsonArray box, String label, int target) {
        if (box.size() != 4) throw new IllegalArgumentException("Invalid rulebook rectangle");
        int x = box.get(0).getAsBigDecimal().intValueExact();
        int y = box.get(1).getAsBigDecimal().intValueExact();
        int w = box.get(2).getAsBigDecimal().intValueExact();
        int h = box.get(3).getAsBigDecimal().intValueExact();
        if (x < 0 || y < 0 || w <= 0 || h <= 0 || x > WIDTH - w || y > HEIGHT - h)
            throw new IllegalArgumentException("Invalid rulebook rectangle");
        return new Link(x, y, w, h, label, target);
    }

    private static <T> Page<T> page(JsonObject data, Function<String, T> texture) {
        T normal = texture.apply(data.getAsJsonArray("images").get(0).getAsString());
        JsonObject wide = data.getAsJsonObject("ren_wide");
        if (wide == null) return new Page<>(normal, null, null, null);
        return new Page<>(normal,
                wide.has("cards") ? texture.apply(wide.get("cards").getAsString()) : null,
                wide.has("skill") ? texture.apply(wide.get("skill").getAsString()) : null,
                wide.has("both") ? texture.apply(wide.get("both").getAsString()) : null);
    }

    private Link displayed(Link link) {
        if ((wideCards && CARDS.equals(link.label)) || (wideSkill && SKILL.equals(link.label)))
            return wideBoxes.getOrDefault(link, link);
        return link;
    }

    private boolean keepOpen() {
        if (book.getContents().entries.get(getEntry().getId()) == getEntry() && !getEntry().isLocked()) {
            return true;
        }
        // Resizing may also initialize background layers. Never pop the screen above us.
        if (minecraft.screen == this) onClose();
        return false;
    }

    @Override
    public void tick() {
        if (keepOpen()) super.tick();
    }

    @Override
    public void init() {
        // Reload may reinitialize the old screen. Calling super.init() would cache it in the new book.
        if (!keepOpen()) return;
        super.init();
        recipeUnavailable = false;
        // Recheck cached readers after a rebind. Short labels like F1 still fit the small keycap.
        int shortKeyWidth = font.lineHeight * 3 / 2;
        wideCards = font.width(keyName(cards)) > shortKeyWidth;
        wideSkill = font.width(keyName(skill)) > shortKeyWidth;
        clearWidgets(); // The ribbon and side tabs replace Patchouli's stock buttons.
        super.onFirstOpened();
    }

    @Override
    public Component getNarrationMessage() {
        return Component.literal(resolve(sheets.get(spread).narration()));
    }

    private static String keyName(KeyMapping mapping) {
        return (mapping.isUnbound() ? Component.translatable("astral_dice.guide.unbound")
                : mapping.getTranslatedKeyMessage()).getString();
    }

    // Patchouli may reuse a reader after the controls screen changed the player's bindings.
    protected final String resolve(String text) {
        if (text.contains(CARDS)) text = text.replace(CARDS, keyName(cards));
        if (text.contains(SKILL)) text = text.replace(SKILL, keyName(skill));
        return text;
    }

    protected final Component label(Link link) {
        // Keep the styled component intact so Minecraft selects obfuscated glyphs each frame.
        return switch (link.label) {
            case LOCKED_CHIP, LOCKED_ICON -> LOCKED_NAME;
            case MIMI_ICON -> Component.translatable(recipeUnavailable
                    ? "astral_dice.guide.recipe_unavailable" : "astral_dice.mimi_design.name");
            default -> Component.literal(resolve(link.label));
        };
    }

    @FunctionalInterface
    protected interface CaptionPainter {
        void draw(Component text, float x, float y, float scale, int color);
    }

    protected final void drawCaptions(View v, CaptionPainter painter) {
        float sx = 2f * v.half / WIDTH, sy = (float) v.height / HEIGHT;
        for (Link caption : sheets.get(spread).captions()) {
            Link box = displayed(caption);
            Component name = label(box);
            int width = font.width(name);
            if (width == 0) continue;
            float scale = Math.min((box.w - 10) * sx / width, (box.h - 10) * sy / font.lineHeight);
            float x = v.x + (box.x + box.w / 2f) * sx - width * scale / 2;
            float y = v.y + (box.y + box.h / 2f) * sy - (font.lineHeight - 1) * scale / 2;
            painter.draw(name, x, y, scale, LOCKED_CHIP.equals(box.label) ? 0xFF845660 : 0xFF913811);
        }
    }

    protected final T leftTexture() { return sheets.get(spread).left().select(wideCards, wideSkill); }
    protected final T rightTexture() { return sheets.get(spread).right().select(wideCards, wideSkill); }
    private int directory() { return sheets.size() - 1; }

    protected final View view(int w, int h) {
        double scale = Math.min((double) w / WIDTH, (double) h / HEIGHT);
        // Snap near-integer framebuffer scales, irrespective of the selected GUI size.
        double pixels = Math.min(minecraft.getWindow().getWidth() / (double) WIDTH,
                minecraft.getWindow().getHeight() / (double) HEIGHT);
        if (pixels >= 1 && pixels < Math.floor(pixels) * 1.12) scale *= Math.floor(pixels) / pixels;
        int half = (int) Math.round(WIDTH * scale / 2);
        int height = (int) Math.round(HEIGHT * scale);
        return new View(w / 2 - half, (h - height) / 2, half, height);
    }

    protected final Link hover(View v, double x, double y) {
        Link link = findLink(v, x, y, false);
        if (link == null || !MIMI_ICON.equals(link.label)) recipeUnavailable = false;
        return link;
    }

    private Link findLink(View v, double x, double y, boolean click) {
        Link row = null;
        double px = (x - v.x) * WIDTH / (2 * v.half), py = (y - v.y) * HEIGHT / v.height;
        List<Link> links = sheets.get(spread).links();
        for (int i = links.size() - 1; i >= 0; i--) {
            Link link = displayed(links.get(i));
            if (!link.contains(px, py)) continue;
            // Item hints sit inside clickable rows. Only the row handles a click.
            if (link.to == HINT && !MIMI_ICON.equals(link.label)) {
                if (!click) return link;
            } else if (row == null) {
                row = link;
            }
        }
        return row;
    }

    private boolean turn(int target) {
        if (target == RETURN) target = reading;
        if (target < 0 || target > directory() || target == spread) return false;
        if (spread != directory()) reading = spread;
        spread = target;
        playBookFlipSound(book);
        return true;
    }

    protected final boolean click(double x, double y, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) return toggleDirectory();
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false;
        Link hit = findLink(view(width, height), x, y, true);
        if (hit == null) return false;
        if (!MIMI_ICON.equals(hit.label)) return turn(hit.to);
        openMimi();
        return true;
    }

    private void openMimi() {
        if (minecraft.player == null) return;
        var id = book.id.withPath("mimi_design");
        var inventory = minecraft.player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof ItemModBook)) continue;
            // Both books use patchouli:guide_book. Compare the book ID even on renamed copies.
            var guide = ItemModBook.getBook(stack);
            if (guide != null && id.equals(guide.id)) {
                PatchouliAPI.get().openBookGUI(id);
                return;
            }
        }
        recipeUnavailable = !GuideRecipeBridge.show(PatchouliAPI.get().getBookStack(id));
    }

    private boolean toggleDirectory() {
        return turn(spread == directory() ? RETURN : directory());
    }

    protected final boolean scroll(double amount) {
        if (amount == 0 || spread == directory()) return false;
        int next = spread + (amount > 0 ? -1 : 1);
        return next >= 0 && next < directory() && turn(next);
    }

    protected final boolean key(int key, boolean inventory) {
        if (inventory) {
            onClose();
            return true;
        }
        return switch (key) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP -> scroll(1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN -> scroll(-1);
            case GLFW.GLFW_KEY_HOME -> turn(0);
            case GLFW.GLFW_KEY_END -> turn(directory() - 1);
            case GLFW.GLFW_KEY_M -> toggleDirectory();
            case GLFW.GLFW_KEY_ESCAPE -> {
                if (spread == directory()) toggleDirectory();
                else onClose();
                yield true;
            }
            default -> false;
        };
    }
}
