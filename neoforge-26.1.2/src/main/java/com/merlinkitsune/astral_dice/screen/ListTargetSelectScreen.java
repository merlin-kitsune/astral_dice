package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.network.ListTargetActionPayload;
import com.merlinkitsune.astral_dice.network.ListTargetConfirmPayload;
import com.merlinkitsune.astral_dice.screen.ListTargetPanel.Sprite;
import com.merlinkitsune.astral_dice.target.ListTargetEntry;
import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.EnumMap;
import java.util.List;
import java.util.UUID;

public class ListTargetSelectScreen extends Screen {
    private static final EnumMap<Sprite, Identifier> TEXTURES = new EnumMap<>(Sprite.class);
    static {
        for (Sprite sprite : Sprite.values()) {
            TEXTURES.put(sprite, Identifier.fromNamespaceAndPath(sprite.namespace, sprite.path));
        }
    }

    private final int token;
    private final String actionId;
    private final ListTargetPanel panel;
    private List<ListTargetEntry> candidates;
    private EditBox searchBox;
    private boolean pendingConfirm;
    private boolean exitSent;
    private boolean closedByServer;

    public ListTargetSelectScreen(int token, String actionId, boolean teammatesOnly, List<ListTargetEntry> entries) {
        super(Component.translatable("gui.astral_dice.list_target.title"));
        this.token = token;
        this.actionId = actionId;
        this.panel = new ListTargetPanel(teammatesOnly);
        this.candidates = List.copyOf(entries);
    }

    public int token() {
        return token;
    }

    public String actionId() {
        return actionId;
    }

    public void updateCandidates(List<ListTargetEntry> entries) {
        this.candidates = List.copyOf(entries);
        this.pendingConfirm = false;
        panel.update(candidates, width, height);
        if (searchBox != null) searchBox.setY(panel.searchY());
    }

    public void markClosedByServer() {
        this.closedByServer = true;
    }

    @Override
    protected void init() {
        super.init();
        String query = searchBox == null ? "" : searchBox.getValue();
        panel.update(candidates, width, height);
        searchBox = new EditBox(font, panel.searchX(), panel.searchY(), ListTargetPanel.SEARCH_WIDTH, 10,
                Component.translatable("gui.astral_dice.list_target.search_hint"));
        searchBox.setBordered(false);
        searchBox.setMaxLength(64);
        searchBox.setResponder(panel::filter);
        searchBox.setValue(query);
    }

    @Override
    public void tick() {
        super.tick();
        panel.tick();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (!this.closedByServer) {
            sendCancelOnce();
        }
        super.onClose();
    }

    @Override
    public void removed() {
        if (!this.closedByServer && !this.exitSent) {
            sendCancelOnce();
        }
        super.removed();
    }

    private void sendCancelOnce() {
        if (this.exitSent) {
            return;
        }
        this.exitSent = true;
        ClientPacketDistributor.sendToServer(new ListTargetActionPayload(
                this.token, ListTargetActionPayload.ACTION_CANCEL));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        UUID self = minecraft.player == null ? null : minecraft.player.getUUID();
        Component tip = panel.draw(new Draw(guiGraphics), mouseX, mouseY,
                searchBox.getValue().isEmpty() && !searchBox.isFocused(), pendingConfirm, self);
        searchBox.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        if (tip != null) guiGraphics.setTooltipForNextFrame(font, tip, mouseX, mouseY);
    }

    private final class Draw implements ListTargetPanel.Canvas {
        private final GuiGraphicsExtractor g;

        Draw(GuiGraphicsExtractor g) { this.g = g; }
        public void fill(int x, int y, int w, int h, int color) { g.fill(x, y, x + w, y + h, color); }
        public void clip(int x, int y, int w, int h) { g.enableScissor(x, y, x + w, y + h); }
        public void unclip() { g.disableScissor(); }
        public int width(String text) { return font.width(text); }
        public void text(String text, int x, int y, int color) {
            g.text(font, text, x, y, color, true);
        }
        public void face(UUID id, int x, int y) {
            PlayerFaceExtractor.extractRenderState(g, skinOf(id), x, y, 16);
        }
        public void blit(Sprite sprite, int x, int y, int w, int h, int u, int v, int sw, int sh) {
            g.blit(RenderPipelines.GUI_TEXTURED, TEXTURES.get(sprite), x, y, (float) u, (float) v, w, h, sw, sh, sprite.w, sprite.h);
        }
    }

    private PlayerSkin skinOf(UUID id) {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            PlayerInfo info = this.minecraft.getConnection().getPlayerInfo(id);
            if (info != null) {
                return info.getSkin();
            }
        }
        return DefaultPlayerSkin.get(id);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.buttonInfo().button();
        if (button != 0) {
            return super.mouseClicked(event, doubleClick);
        }
        if (pendingConfirm) return true;
        var click = panel.click(mouseX, mouseY, Util.getMillis());
        if (click != ListTargetPanel.Click.SEARCH) blurSearch();
        switch (click) {
            case BACK -> onClose();
            case CONFIRM -> confirmSelection();
            case SEARCH -> {
                setFocused(searchBox);
                searchBox.setFocused(true);
                searchBox.mouseClicked(event, doubleClick);
            }
            case REFRESH -> {
                ClientPacketDistributor.sendToServer(new ListTargetActionPayload(
                        this.token, ListTargetActionPayload.ACTION_REFRESH));
            }
            case NONE -> {}
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (event.buttonInfo().button() == 0 && panel.drag(event.y())) return true;
        if (searchBox.isFocused()) return searchBox.mouseDragged(event, dragX, dragY);
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.buttonInfo().button() == 0 && panel.release()) return true;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        panel.wheel(verticalAmount);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        boolean searchFocused = this.searchBox != null && this.searchBox.isFocused();
        if (searchFocused && keyCode != 256 && keyCode != 258) {
            if ((keyCode == 257 || keyCode == 335)) {
                blurSearch();
                return true;
            }
            this.searchBox.keyPressed(event);
            return true;
        }
        if ((keyCode == 257 || keyCode == 335) && canConfirm()) {
            confirmSelection();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            return this.searchBox.charTyped(event);
        }
        return super.charTyped(event);
    }

    private boolean canConfirm() {
        return panel.selected() != null && !this.pendingConfirm && !this.closedByServer;
    }

    private void confirmSelection() {
        if (panel.selected() == null) {
            ActionBars.localDeny("gui.astral_dice.list_target.select_hint");
            return;
        }
        if (this.pendingConfirm || this.closedByServer) {
            return;
        }
        this.pendingConfirm = true;
        ClientPacketDistributor.sendToServer(new ListTargetConfirmPayload(this.token, panel.selected()));
    }

    private void blurSearch() {
        if (this.searchBox != null) {
            this.searchBox.setFocused(false);
        }
        this.setFocused(null);
    }
}
