package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.network.ListTargetActionPayload;
import com.merlinkitsune.astral_dice.network.ListTargetConfirmPayload;
import com.merlinkitsune.astral_dice.target.ListTargetEntry;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 列表目标选择器界面（独立模态 Screen，复用转账面板左侧布局与玩家样式）。
 */
public class ListTargetSelectScreen extends Screen {

    private static final int PANEL_W = 141;
    private static final int PANEL_H = 183;
    private static final int BG_W = 107;
    private static final int BG_H = 183;
    private static final int TITLE_Y = -14;

    private static final int SEARCH_X = 4;
    private static final int SEARCH_Y = 4;
    private static final int SEARCH_W = 99;
    private static final int SEARCH_H = 14;
    private static final int SEARCH_FIELD_X = 3;
    private static final int SEARCH_FIELD_Y = 2;
    private static final int SEARCH_FIELD_W = 65;
    private static final int SEARCH_FIELD_H = 10;
    private static final int SEARCH_REFRESH_X = SEARCH_X + 88;

    private static final int BACK_X = 109;
    private static final int BACK_Y = 3;
    private static final int BACK_W = 16;
    private static final int BACK_H = 16;

    private static final int CONFIRM_X = 109;
    private static final int CONFIRM_Y = 24;
    private static final int CONFIRM_W = 32;
    private static final int CONFIRM_H = 22;

    private static final int RAIL_X = 96;
    private static final int RAIL_Y = 25;
    private static final int RAIL_W = 6;
    private static final int RAIL_H = 154;
    private static final int SLIDE_X = 93;
    private static final int SLIDE_W = 12;
    private static final int SLIDE_H = 17;

    private static final int ROW_X = 2;
    private static final int ROW_RIGHT = 93;
    private static final int ROW_Y0 = 29;
    private static final int ROW_H = 18;
    private static final int ROWS = 8;

    private static final int FACE_X = 6;
    private static final int FACE_Y_OFF = 0;
    private static final int FACE_SIZE = 16;
    private static final int NAME_X = 24;
    private static final int NAME_MAX_W = 54;
    private static final int HEALTH_ICON_X = 24;
    private static final int HEALTH_ICON_Y_OFF = 9;
    private static final int HEALTH_ICON_SIZE = 7;
    private static final int HEALTH_TEXT_X = 33;
    private static final int HEALTH_TEXT_Y_OFF = 9;
    private static final int SELECT_X = 80;
    private static final int SELECT_Y_OFF = 0;
    private static final int SELECT_W = 10;
    private static final int SELECT_H = 8;

    private static final int NAME_HOLD_TICKS = 20;
    private static final int NAME_STEP_TICKS = 2;
    private static final long DOUBLE_CLICK_MS = 500L;

    private static final int COLOR_ROW_HOVER = 0x66AAAAAA;
    private static final int COLOR_GRAY = 0xFFB0B0B0;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_YELLOW = 0xFFFFFF55;
    private static final int COLOR_PINK = 0xFFFF55FF;

    private static final ResourceLocation TEX_BG = tex("shop_transfer_bg.png");
    private static final ResourceLocation TEX_SEARCH = tex("shop_transfer_search.png");
    private static final ResourceLocation TEX_BACK = tex("shop_transfer_button_back.png");
    private static final ResourceLocation TEX_CONFIRM = tex("target_button.png");
    private static final ResourceLocation TEX_CONFIRM_HIGHLIGHT = tex("target_button_highlight.png");
    private static final ResourceLocation TEX_CONFIRM_PUSH = tex("target_button_push.png");
    private static final ResourceLocation TEX_RAIL = tex("shop_transfer_slide_rail.png");
    private static final ResourceLocation TEX_SLIDE = tex("shop_transfer_slide_button.png");
    private static final ResourceLocation TEX_SELECT = tex("target_list_select.png");
    private static final ResourceLocation TEX_HEALTH = tex("target_stat_health.png");

    private final int token;
    private final String actionId;
    private final boolean teammatesOnly;

    private List<ListTargetEntry> candidates;
    private final List<ListTargetEntry> filtered = new ArrayList<>();
    private String filteredQuery = "";
    private UUID selectedPlayer;
    private int scroll;
    private int nameMarqueeTick;
    private int confirmPressTicks;
    private boolean confirmPressed;
    private boolean pendingConfirm;
    private boolean exitSent;
    private boolean closedByServer;

    private UUID lastClickPlayer;
    private long lastClickMillis;

    private int panelX;
    private int panelY;
    private EditBox searchBox;
    private ListScrollBar scrollBar;

    public ListTargetSelectScreen(int token, String actionId, boolean teammatesOnly, List<ListTargetEntry> entries) {
        super(Component.translatable("gui.astral_dice.list_target.title"));
        this.token = token;
        this.actionId = actionId;
        this.teammatesOnly = teammatesOnly;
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
        refreshFilter();
    }

    public void markClosedByServer() {
        this.closedByServer = true;
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/shop/" + name);
    }

    @Override
    protected void init() {
        super.init();
        this.panelX = (this.width - PANEL_W) / 2;
        this.panelY = (this.height - PANEL_H) / 2;
        String previousQuery = this.searchBox == null ? "" : this.searchBox.getValue();
        this.searchBox = new EditBox(this.font,
                this.panelX + SEARCH_X + SEARCH_FIELD_X,
                this.panelY + SEARCH_Y + SEARCH_FIELD_Y,
                SEARCH_FIELD_W, SEARCH_FIELD_H,
                Component.translatable("gui.astral_dice.list_target.search_hint"));
        this.searchBox.setBordered(false);
        this.searchBox.setMaxLength(16);
        this.searchBox.setValue(previousQuery);
        this.scrollBar = new ListScrollBar(this, this.panelX + SLIDE_X, this.panelY + RAIL_Y);
        refreshFilter();
    }

    @Override
    public void tick() {
        super.tick();
        this.nameMarqueeTick++;
        if (this.confirmPressTicks > 0) {
            this.confirmPressTicks--;
        }
        refreshFilterIfNeeded();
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
        PacketDistributor.sendToServer(new ListTargetActionPayload(
                this.token, ListTargetActionPayload.ACTION_CANCEL));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        refreshFilterIfNeeded();

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((float) this.panelX, (float) this.panelY, 0.0F);
        guiGraphics.drawCenteredString(this.font, this.title, PANEL_W / 2,
                Math.max(-this.panelY + 4, TITLE_Y), COLOR_WHITE);
        blitAbs(guiGraphics, TEX_BG, 0, 0, BG_W, BG_H);
        blitAbs(guiGraphics, TEX_SEARCH, SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H);

        if (this.searchBox != null && this.searchBox.getValue().isEmpty()) {
            Component hint = Component.translatable("gui.astral_dice.list_target.search_hint");
            guiGraphics.drawString(this.font, hint, SEARCH_X + SEARCH_FIELD_X,
                    SEARCH_Y + SEARCH_FIELD_Y, COLOR_WHITE);
        }

        boolean backHover = hover(mouseX, mouseY, BACK_X, BACK_Y, BACK_W, BACK_H);
        blitAbs(guiGraphics, TEX_BACK, BACK_X, BACK_Y, BACK_W, BACK_H);
        if (backHover) {
            guiGraphics.fill(BACK_X, BACK_Y, BACK_X + BACK_W, BACK_Y + BACK_H, 0x33FFFFFF);
        }

        if (this.filtered.isEmpty()) {
            boolean noMatch = !this.candidates.isEmpty();
            String key = noMatch
                    ? "gui.astral_dice.list_target.no_match"
                    : (this.teammatesOnly
                    ? "gui.astral_dice.list_target.empty_teammate"
                    : "gui.astral_dice.list_target.empty");
            guiGraphics.drawCenteredString(this.font, Component.translatable(key),
                    (ROW_X + ROW_RIGHT) / 2, ROW_Y0 + (ROWS * ROW_H) / 2 - 4, COLOR_GRAY);
        } else {
            for (int row = 0; row < ROWS; row++) {
                int idx = this.scroll + row;
                if (idx >= this.filtered.size()) {
                    break;
                }
                renderRow(guiGraphics, row, this.filtered.get(idx), mouseX, mouseY);
            }
        }

        boolean confirmable = canConfirm();
        boolean confirmHover = hover(mouseX, mouseY, CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H);
        ResourceLocation confirmTex = TEX_CONFIRM;
        if (confirmable) {
            if (confirmHover && (this.confirmPressed || this.confirmPressTicks > 0)) {
                confirmTex = TEX_CONFIRM_PUSH;
            } else if (confirmHover) {
                confirmTex = TEX_CONFIRM_HIGHLIGHT;
            }
        }
        blitAbs(guiGraphics, confirmTex, CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H);
        if (!confirmable) {
            guiGraphics.fill(CONFIRM_X, CONFIRM_Y, CONFIRM_X + CONFIRM_W, CONFIRM_Y + CONFIRM_H, 0x99000000);
        }
        guiGraphics.pose().popPose();

        if (this.searchBox != null && this.searchBox.visible) {
            this.searchBox.render(guiGraphics, mouseX, mouseY, partialTick);
        }
        if (this.scrollBar != null) {
            this.scrollBar.render(guiGraphics, mouseX, mouseY, partialTick);
        }

        renderTooltips(guiGraphics, mouseX, mouseY);
    }

    private void renderRow(GuiGraphics guiGraphics, int row, ListTargetEntry entry, int mouseX, int mouseY) {
        int rowY = ROW_Y0 + row * ROW_H;
        boolean selected = entry.id().equals(this.selectedPlayer);
        if (!selected && hover(mouseX, mouseY, ROW_X, rowY, ROW_RIGHT - ROW_X, ROW_H)) {
            guiGraphics.fill(ROW_X, rowY, ROW_RIGHT, rowY + ROW_H, COLOR_ROW_HOVER);
        }
        PlayerFaceRenderer.draw(guiGraphics, skinOf(entry.id()), FACE_X, rowY + FACE_Y_OFF, FACE_SIZE);

        Component name = Component.literal(entry.name());
        int overflow = Math.max(0, this.font.width(name) - NAME_MAX_W);
        int nameOffset = marqueeOffset(overflow);
        guiGraphics.enableScissor(this.panelX + NAME_X, this.panelY + rowY,
                this.panelX + NAME_X + NAME_MAX_W, this.panelY + rowY + ROW_H);
        boolean isSelf = this.minecraft != null && this.minecraft.player != null
                && entry.id().equals(this.minecraft.player.getUUID());
        int nameColor = isSelf ? COLOR_PINK : (entry.teammate() ? COLOR_YELLOW : COLOR_WHITE);
        guiGraphics.drawString(this.font, name, NAME_X - nameOffset, rowY, nameColor, false);
        guiGraphics.disableScissor();

        blitAbs(guiGraphics, TEX_HEALTH, HEALTH_ICON_X, rowY + HEALTH_ICON_Y_OFF, HEALTH_ICON_SIZE, HEALTH_ICON_SIZE);
        String healthText = entry.health() + "/" + entry.maxHealth();
        guiGraphics.drawString(this.font, healthText, HEALTH_TEXT_X, rowY + HEALTH_TEXT_Y_OFF, COLOR_WHITE, false);

        if (selected) {
            blitAbs(guiGraphics, TEX_SELECT, SELECT_X, rowY + SELECT_Y_OFF, SELECT_W, SELECT_H);
        }
    }

    private void renderTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hover(mouseX, mouseY, SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H)) {
            boolean refreshZone = (mouseX - this.panelX) >= SEARCH_REFRESH_X;
            guiGraphics.renderTooltip(this.font, Component.translatable(refreshZone
                    ? "gui.astral_dice.list_target.refresh"
                    : "gui.astral_dice.list_target.search_hint"), mouseX, mouseY);
        } else if (hover(mouseX, mouseY, BACK_X, BACK_Y, BACK_W, BACK_H)) {
            guiGraphics.renderTooltip(this.font,
                    Component.translatable("gui.astral_dice.list_target.back"), mouseX, mouseY);
        } else if (hover(mouseX, mouseY, CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H)) {
            guiGraphics.renderTooltip(this.font, Component.translatable(
                    this.selectedPlayer != null
                            ? "gui.astral_dice.list_target.confirm"
                            : "gui.astral_dice.list_target.select_hint"), mouseX, mouseY);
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int mx = (int) mouseX;
        int my = (int) mouseY;
        if (hover(mx, my, BACK_X, BACK_Y, BACK_W, BACK_H)) {
            clearDoubleClick();
            this.onClose();
            return true;
        }
        if (hover(mx, my, SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H)) {
            clearDoubleClick();
            if (mx >= this.panelX + SEARCH_REFRESH_X) {
                PacketDistributor.sendToServer(new ListTargetActionPayload(
                        this.token, ListTargetActionPayload.ACTION_REFRESH));
            } else if (this.searchBox != null) {
                this.setFocused(this.searchBox);
                this.searchBox.setFocused(true);
                this.searchBox.mouseClicked(mouseX, mouseY, button);
            }
            return true;
        }
        if (this.scrollBar != null && this.scrollBar.mouseClicked(mouseX, mouseY, button)) {
            clearDoubleClick();
            blurSearch();
            return true;
        }
        if (hover(mx, my, CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H)) {
            clearDoubleClick();
            this.confirmPressed = true;
            this.confirmPressTicks = 6;
            confirmSelection();
            return true;
        }
        for (int row = 0; row < ROWS; row++) {
            int idx = this.scroll + row;
            if (idx >= this.filtered.size()) {
                break;
            }
            if (hover(mx, my, ROW_X, ROW_Y0 + row * ROW_H, ROW_RIGHT - ROW_X, ROW_H)) {
                blurSearch();
                UUID clicked = this.filtered.get(idx).id();
                long now = Util.getMillis();
                this.selectedPlayer = clicked;
                if (clicked.equals(this.lastClickPlayer) && now - this.lastClickMillis <= DOUBLE_CLICK_MS) {
                    clearDoubleClick();
                    confirmSelection();
                } else {
                    this.lastClickPlayer = clicked;
                    this.lastClickMillis = now;
                }
                return true;
            }
        }
        clearDoubleClick();
        blurSearch();
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrollBar != null && this.scrollBar.isHandleDragging()) {
            return this.scrollBar.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.confirmPressed = false;
        }
        if (this.scrollBar != null && this.scrollBar.isHandleDragging()) {
            return this.scrollBar.mouseReleased(mouseX, mouseY, button);
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollBy(verticalAmount > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean searchFocused = this.searchBox != null && this.searchBox.isFocused();
        if (searchFocused && keyCode != 256 && keyCode != 258) {
            if (keyCode == 257) {
                blurSearch();
                return true;
            }
            this.searchBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        if (keyCode == 257 && canConfirm()) {
            confirmSelection();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.searchBox != null && this.searchBox.isFocused()) {
            return this.searchBox.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    private boolean canConfirm() {
        return this.selectedPlayer != null && !this.pendingConfirm && !this.closedByServer;
    }

    private void confirmSelection() {
        if (this.selectedPlayer == null) {
            ActionBars.localDeny("gui.astral_dice.list_target.select_hint");
            return;
        }
        if (this.pendingConfirm || this.closedByServer) {
            return;
        }
        this.pendingConfirm = true;
        PacketDistributor.sendToServer(new ListTargetConfirmPayload(this.token, this.selectedPlayer));
    }

    private void clearDoubleClick() {
        this.lastClickPlayer = null;
        this.lastClickMillis = 0L;
    }

    private void blurSearch() {
        if (this.searchBox != null) {
            this.searchBox.setFocused(false);
        }
        this.setFocused(null);
    }

    private void refreshFilterIfNeeded() {
        String query = this.searchBox == null ? "" : this.searchBox.getValue();
        if (!query.equals(this.filteredQuery)) {
            refreshFilter();
        }
    }

    private void refreshFilter() {
        clearDoubleClick();
        this.filteredQuery = this.searchBox == null ? "" : this.searchBox.getValue();
        String query = this.filteredQuery.trim().toLowerCase(Locale.ROOT);
        this.filtered.clear();
        int selectedRow = -1;
        for (ListTargetEntry candidate : this.candidates) {
            if (query.isEmpty() || candidate.name().toLowerCase(Locale.ROOT).contains(query)) {
                if (candidate.id().equals(this.selectedPlayer)) {
                    selectedRow = this.filtered.size();
                }
                this.filtered.add(candidate);
            }
        }
        if (selectedRow >= 0) {
            this.scroll = Mth.clamp(this.scroll, selectedRow - ROWS + 1, selectedRow);
        } else if (this.selectedPlayer != null) {
            this.selectedPlayer = null;
            this.scroll = 0;
        }
        setScroll(this.scroll);
    }

    private int maxScroll() {
        return Math.max(0, this.filtered.size() - ROWS);
    }

    private void setScroll(int row) {
        int clamped = Math.max(0, Math.min(maxScroll(), row));
        if (clamped != this.scroll) {
            clearDoubleClick();
        }
        this.scroll = clamped;
        if (this.scrollBar != null) {
            this.scrollBar.syncFromScreen(this.scroll, maxScroll());
        }
    }

    private void scrollBy(int delta) {
        setScroll(this.scroll + delta);
    }

    private int marqueeOffset(int overflow) {
        if (overflow <= 0) {
            return 0;
        }
        int travel = overflow * NAME_STEP_TICKS;
        int cycle = 2 * (NAME_HOLD_TICKS + travel);
        int t = this.nameMarqueeTick % cycle;
        if (t < NAME_HOLD_TICKS) {
            return 0;
        }
        t -= NAME_HOLD_TICKS;
        if (t < travel) {
            return t / NAME_STEP_TICKS;
        }
        t -= travel;
        if (t < NAME_HOLD_TICKS) {
            return overflow;
        }
        t -= NAME_HOLD_TICKS;
        return overflow - t / NAME_STEP_TICKS;
    }

    private boolean hover(double mouseX, double mouseY, int localX, int localY, int w, int h) {
        int x = this.panelX + localX;
        int y = this.panelY + localY;
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    private static void blitAbs(GuiGraphics guiGraphics, ResourceLocation texture, int x, int y, int w, int h) {
        guiGraphics.blit(texture, x, y, 0, 0.0F, 0.0F, w, h, w, h);
    }

    private static final class ListScrollBar extends AbstractSliderButton {
        private final ListTargetSelectScreen screen;
        private int maxRow;
        private boolean handleDragging;

        private ListScrollBar(ListTargetSelectScreen screen, int x, int y) {
            super(x, y, SLIDE_W, RAIL_H, Component.empty(), 0.0D);
            this.screen = screen;
        }

        private void syncFromScreen(int row, int maxRow) {
            this.maxRow = maxRow;
            this.value = maxRow <= 0 ? 0.0D : Math.max(0.0D, Math.min(1.0D, row / (double) maxRow));
            this.active = maxRow > 0;
            this.visible = true;
        }

        private boolean isHandleDragging() {
            return this.handleDragging;
        }

        @Override
        protected void updateMessage() {
        }

        @Override
        protected void applyValue() {
            if (this.maxRow > 0) {
                this.screen.setScroll((int) Math.round(this.value * this.maxRow));
            }
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (!this.visible) {
                return;
            }
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate((float) this.getX(), (float) this.getY(), 0.0F);
            blitAbs(guiGraphics, TEX_RAIL, (SLIDE_W - RAIL_W) / 2, 0, RAIL_W, RAIL_H);
            int travel = RAIL_H - SLIDE_H;
            blitAbs(guiGraphics, TEX_SLIDE, 0, (int) Math.round(travel * this.value), SLIDE_W, SLIDE_H);
            guiGraphics.pose().popPose();
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            int handleY = this.getY() + (int) Math.round((this.getHeight() - SLIDE_H) * this.value);
            if (mouseY >= handleY && mouseY < handleY + SLIDE_H) {
                this.handleDragging = true;
                return;
            }
            this.screen.scrollBy(mouseY < handleY ? -ROWS : ROWS);
        }

        @Override
        protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
            if (!this.handleDragging) {
                return;
            }
            double ratio = (mouseY - (this.getY() + SLIDE_H / 2.0D)) / (this.getHeight() - SLIDE_H);
            this.value = Math.max(0.0D, Math.min(1.0D, ratio));
            applyValue();
            updateMessage();
        }

        @Override
        public void onRelease(double mouseX, double mouseY) {
            this.handleDragging = false;
        }
    }
}
