package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.shop.ShopCardChoiceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.CARD_Y;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.CONFIRM_H;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.CONFIRM_W;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.CONFIRM_X;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.CONFIRM_Y;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.FRAME_H;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.FRAME_W;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.GUI_WIDTH;
import static com.merlinkitsune.astral_dice.screen.CardChoiceRenderer.TITLE_Y;
import static com.merlinkitsune.astral_dice.shop.ShopCardChoiceMenu.CHOICE_COUNT;

public final class ShopCardChoiceScreen extends AbstractContainerScreen<ShopCardChoiceMenu> {
    private static final int GUI_HEIGHT = 120;

    private final CardChoiceRenderer cards = new CardChoiceRenderer();
    private int selected = -1;
    private boolean submitted;

    public ShopCardChoiceScreen(ShopCardChoiceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.cards.clearCache();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        for (int i = 0; i < CHOICE_COUNT; i++) {
            this.cards.draw(graphics, this.font, this.menu.choice(i), this.leftPos + cardX(i),
                    this.topPos + CARD_Y, this.selected == i);
        }
        if (this.selected >= 0) {
            boolean hovered = !this.submitted && isHovering(CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H, mouseX, mouseY);
            CardChoiceRenderer.drawConfirm(graphics, this.leftPos + CONFIRM_X, this.topPos + CONFIRM_Y, hovered);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawCenteredString(this.font, this.title, GUI_WIDTH / 2, TITLE_Y, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int hovered = cardAt(mouseX, mouseY);
        if (hovered >= 0) {
            graphics.renderTooltip(this.font, this.menu.choice(hovered), mouseX, mouseY);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.cards.tick();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.submitted) {
            return false;
        }

        int choice = cardAt(mouseX, mouseY);
        if (choice >= 0) {
            this.selected = choice;
            return true;
        }
        if (this.selected >= 0 && isHovering(CONFIRM_X, CONFIRM_Y, CONFIRM_W, CONFIRM_H, mouseX, mouseY)
                && this.minecraft != null && this.minecraft.gameMode != null) {
            this.submitted = true;
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, this.selected);
            return true;
        }
        return false;
    }

    private int cardAt(double mouseX, double mouseY) {
        for (int i = 0; i < CHOICE_COUNT; i++) {
            if (isHovering(cardX(i), CARD_Y, FRAME_W, FRAME_H, mouseX, mouseY)) {
                return i;
            }
        }
        return -1;
    }

    private static int cardX(int index) {
        return CardChoiceRenderer.cardX(index, CHOICE_COUNT);
    }
}
