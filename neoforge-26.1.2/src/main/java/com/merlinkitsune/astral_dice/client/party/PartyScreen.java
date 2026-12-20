package com.merlinkitsune.astral_dice.client.party;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.starengine.party.PartyBook;
import com.merlinkitsune.astral_dice.party.PartyMirror;
import com.merlinkitsune.astral_dice.party.PartyProtocol;
import com.merlinkitsune.astral_dice.party.PartyWire;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

public final class PartyScreen extends Screen implements PartyPanel.Surface {
    private static final Identifier SHEET =
            Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, PartyDecor.TEXTURE);
    private final Screen inventory;
    private final PartyPanel panel;
    private PartyProtocol.Page lastPage;
    private PartyProtocol.View lastView;
    private EditBox editor;
    private int left, top;
    private GuiGraphicsExtractor canvas;
    private boolean showInput;
    private int pointerX, pointerY;
    private String hoveredText;

    public PartyScreen(Screen inventory, PartyProtocol.View view, boolean quick) {
        super(Component.translatable("party.astral_dice.title"));
        this.inventory = inventory;
        this.panel = new PartyPanel(this, view, quick);
        this.lastView = view;
        this.lastPage = PartyMirror.page();
    }

    @Override protected void init() {
        String old = value();
        editor = addWidget(new EditBox(font, 0, 0, 128, 10, Component.translatable("party.astral_dice.search")));
        editor.setMaxLength(PartyBook.NAME_LENGTH);
        editor.setBordered(false);
        editor.setTextColor(PartyDecor.TEXT);
        editor.setTextShadow(false);
        editor.setValue(old);
        editor.visible = false;
        panel.open();
    }

    @Override public void tick() {
        var fresh = PartyMirror.view();
        if (fresh == null) { minecraft.setScreen(null); return; }
        var page = PartyMirror.page();
        if (lastView != fresh || lastPage != page) {
            panel.update(fresh, lastPage == page ? null : page);
            lastView = fresh;
            lastPage = page;
        }
        panel.tick();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float dt) {
        super.extractRenderState(gfx, mouseX, mouseY, dt);
        canvas = gfx;
        left = (width - panel.width()) / 2;
        top = (height - panel.height()) / 2;
        showInput = false;
        hoveredText = null;
        pointerX = mouseX - left;
        pointerY = mouseY - top;
        panel.draw(pointerX, pointerY);
        editor.visible = showInput;
        if (!showInput && editor.isFocused()) setFocused(null);
        if (showInput) editor.extractRenderState(gfx, mouseX, mouseY, dt);
        if (hoveredText != null) gfx.setTooltipForNextFrame(font, Component.literal(hoveredText), mouseX, mouseY);
        canvas = null;
    }

    static void drawRegion(GuiGraphicsExtractor gfx, int x, int y, int w, int h, int u, int v, int sw, int sh) {
        gfx.blit(RenderPipelines.GUI_TEXTURED, SHEET, x, y, (float) u, (float) v, w, h, sw, sh,
                PartyDecor.SHEET_WIDTH, PartyDecor.SHEET_HEIGHT);
    }
    @Override public void blit(int x, int y, int w, int h, int u, int v, int sw, int sh) {
        drawRegion(canvas, left + x, top + y, w, h, u, v, sw, sh);
    }
    @Override public void fill(int x, int y, int w, int h, int color) {
        canvas.fill(left + x, top + y, left + x + w, top + y + h, color);
    }
    @Override public void text(String s, int x, int y, int w, int color, boolean centered) {
        String fit = s;
        if (font.width(s) > w) {
            if (pointerX >= x && pointerX < x + w && pointerY >= y - 2 && pointerY < y + font.lineHeight + 2)
                hoveredText = s;
            fit = font.plainSubstrByWidth(s, Math.max(0, w - font.width("…"))) + "…";
        }
        canvas.text(font, fit, left + x + (centered ? (w - font.width(fit)) / 2 : 0), top + y, color, false);
    }
    @Override public String local(String key, Object... args) {
        return Component.translatable("party.astral_dice." + key, args).getString();
    }
    @Override public void field(int x, int y, int width, String hint) {
        showInput = true;
        editor.setWidth(width);
        editor.setX(left + x);
        editor.setY(top + y);
        if (!editor.isFocused() && editor.getValue().isEmpty()) text(hint, x, y, width, PartyDecor.MUTED, false);
    }
    @Override public void tip(String text) { hoveredText = text; }
    @Override public String value() { return editor == null ? "" : editor.getValue(); }
    @Override public void value(String value) { editor.setValue(value); }
    @Override public void send(PartyProtocol.Order order) { ClientPacketDistributor.sendToServer(new PartyWire.Intent(order)); }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x(), y = event.y();
        int button = event.button();
        if (button == 0 && panel.click(x - left, y - top)) return true;
        return super.mouseClicked(event, doubleClick);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_ESCAPE && panel.back()) return true;
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            panel.enter();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { if (!panel.back()) close(); }
    @Override public void close() { minecraft.setScreen(inventory); }
}
