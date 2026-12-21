package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class PartyTerminalScreen extends Screen implements MenuAccess<PartyTerminalMenu>, TerminalView.Canvas {
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();
    private final PartyTerminalMenu menu;
    private final TerminalView view;
    private GuiGraphics gui;
    private float scale;
    private int left;
    private int top;

    public PartyTerminalScreen(PartyTerminalMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        this.view = new TerminalView(menu, this);
    }

    @Override
    public PartyTerminalMenu getMenu() { return menu; }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    protected void init() {
        scale = TerminalLayout.scale(width, height);
        left = TerminalLayout.originX(width, scale);
        top = TerminalLayout.originY(height, scale);
    }

    @Override
    public void onClose() {
        if (minecraft.player != null) minecraft.player.closeContainer();
        super.onClose();
    }

    @Override
    public void project(com.merlinkitsune.astral_dice.research.ProjectProtocol.Order order) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.merlinkitsune.astral_dice.research.ProjectWire.Intent(order));
    }

    @Override
    public void command(int command) {
        if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, command);
    }

    private int localX(double x) { return (int) Math.floor((x - left) / scale); }
    private int localY(double y) { return (int) Math.floor((y - top) / scale); }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        gui = graphics;
        push(left, top, scale);
        ItemStack tooltip = view.draw(localX(mouseX), localY(mouseY));
        graphics.pose().popPose();
        if (!tooltip.isEmpty()) graphics.renderTooltip(font, tooltip, mouseX, mouseY);
        gui = null;
    }

    private void push(float x, float y, float factor) {
        gui.pose().pushPose();
        gui.pose().translate(x, y, 0);
        gui.pose().scale(factor, factor, 1);
    }

    @Override
    public void image(String name, int x, int y, int u, int v, int w, int h, int tw, int th) {
        ResourceLocation texture = TEXTURES.computeIfAbsent(name,
                key -> ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/terminal/" + key + ".png"));
        gui.blit(texture, x, y, 0, (float) u, (float) v, w, h, tw, th);
    }

    @Override
    public void fill(int x, int y, int w, int h, int color) {
        gui.fill(x, y, x + w, y + h, color);
    }

    @Override
    public int measure(String text) { return font.width(text); }

    @Override
    public void text(String text, int x, int y, int width, int color, boolean center) {
        int size = font.width(text);
        if (size == 0) return;
        float factor = Math.min(1F, (float) width / size);
        int start = center ? Math.round(x - size * factor / 2) : x;
        if (factor == 1) {
            gui.drawString(font, text, start, y, color, false);
        } else {
            push(start, y + Math.round(4 * (1 - factor)), factor);
            gui.drawString(font, text, 0, 0, color, false);
            gui.pose().popPose();
        }
    }

    @Override
    public void item(ItemStack stack, int x, int y, int size, boolean count) {
        if (stack.isEmpty()) return;
        push(x, y, size / 16F);
        gui.renderItem(stack, 0, 0);
        if (count) gui.renderItemDecorations(font, stack, 0, 0);
        gui.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return button == 0 && view.press(localX(x), localY(y));
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return button == 0 && view.release(localX(x), localY(y));
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(key, scan))) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
