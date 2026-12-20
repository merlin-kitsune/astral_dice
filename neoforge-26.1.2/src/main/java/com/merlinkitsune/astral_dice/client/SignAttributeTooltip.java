package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignTooltip;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public record SignAttributeTooltip(List<String> values) implements TooltipComponent, ClientTooltipComponent {
    private static final int ICON_SIZE = 9;
    private static final int VALUE_GAP = 2;
    private static final int ATTRIBUTE_GAP = 7;

    private static final Identifier ATTACK = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/sign_tooltip/attack.png");
    private static final Identifier DEFENSE = Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "textures/gui/sign_tooltip/defense.png");
    private static final Identifier BOOTS = Identifier.fromNamespaceAndPath("minecraft", "textures/item/iron_boots.png");
    private static final Identifier HEART = Identifier.fromNamespaceAndPath("minecraft", "hud/heart/full");

    public static boolean isShowingUpgrades() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || !minecraft.isSameThread()) {
            return false;
        }
        var window = minecraft.getWindow();
        return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void gatherStandRows(RenderTooltipEvent.GatherComponents event) {
        var stack = event.getItemStack();
        if (!stack.isEmpty() && !SignLevelUpgrade.isSign(stack)) return;
        var minecraft = Minecraft.getInstance();
        if (minecraft == null) return;
        var window = minecraft.getWindow();
        if (window.getScreenWidth() <= 0) return;

        int screenWidth = event.getScreenWidth();
        int cursorX = (int) (minecraft.mouseHandler.getScaledXPos(window));
        int mouseX = Math.max(0, Math.min(screenWidth, cursorX));
        // Match the loader's cursor offsets and margins before it wraps text.
        int availableWidth = Math.max(mouseX - 20, screenWidth - mouseX - 16);
        if (event.getMaxWidth() > 0) availableWidth = Math.min(availableWidth, event.getMaxWidth());
        if (availableWidth <= 0) return;

        var elements = event.getTooltipElements().listIterator();
        Component previousReward = null;
        while (elements.hasNext()) {
            var text = elements.next().left();
            if (text.isEmpty()) continue;
            if (text.get() instanceof Component line && line.getContents() instanceof TranslatableContents title) {
                String key = title.getKey();
                if (SignLevelUpgrade.REWARD_LINE_KEY.equals(key)) {
                    previousReward = line;
                    elements.set(Either.right(new UpgradeRewardLine(line, availableWidth, null)));
                    continue;
                }
                if (SignLevelUpgrade.REWARD_CONTINUATION_KEY.equals(key)) {
                    elements.set(Either.right(new UpgradeRewardLine(line, availableWidth, previousReward)));
                    continue;
                }
            }
            List<String> values = SignTooltip.attributeValues(text.get());
            if (!values.isEmpty()) {
                var row = new SignAttributeTooltip(values);
                if (row.getWidth(minecraft.font) <= availableWidth) {
                    elements.set(Either.right(row));
                }
                return;
            }
        }
    }

    @Override
    public int getHeight(Font font) {
        return 11;
    }

    @Override
    public int getWidth(Font font) {
        return values.stream().mapToInt(font::width).sum()
                + values.size() * (ICON_SIZE + VALUE_GAP)
                + (values.size() - 1) * ATTRIBUTE_GAP;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        int left = x;
        for (int index = 0; index < values.size(); index++) {
            drawIcon(graphics, index, left, y);
            String value = values.get(index);
            int textX = left + ICON_SIZE + VALUE_GAP;
            graphics.text(font, value, textX, y + 1, SignTooltip.attributeColor(value));
            left = textX + font.width(value) + ATTRIBUTE_GAP;
        }
    }

    private static void drawIcon(GuiGraphicsExtractor graphics, int index, int x, int y) {
        switch (index) {
            case 0 -> graphics.blit(RenderPipelines.GUI_TEXTURED, ATTACK, x, y,
                    0.0F, 0.0F, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
            case 1 -> graphics.blit(RenderPipelines.GUI_TEXTURED, DEFENSE, x, y,
                    0.0F, 0.0F, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
            case 2 -> graphics.blit(RenderPipelines.GUI_TEXTURED, BOOTS, x, y,
                    0.0F, 0.0F, ICON_SIZE, ICON_SIZE, 16, 16, 16, 16);
            case 3 -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HEART, x, y, ICON_SIZE, ICON_SIZE);
            default -> throw new IllegalArgumentException("Unknown sign attribute index: " + index);
        }
    }

    public record UpgradeRewardLine(Component line, int availableWidth, Component previousReward) implements TooltipComponent, ClientTooltipComponent {
        @Override
        public int getHeight(Font font) {
            return 10;
        }

        @Override
        public int getWidth(Font font) {
            return Math.min(continuationIndent(font) + font.width(line), availableWidth);
        }

        private int continuationIndent(Font font) {
            if (previousReward == null) return 0;
            int prefixWidth = font.width(SignLevelUpgrade.shopRewardPrefix());
            float scale = Math.min(1.0F, (float) availableWidth / Math.max(1, font.width(previousReward)));
            return Math.min(availableWidth - 1, Math.round(prefixWidth * scale));
        }

        @Override
        public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
            int textWidth = font.width(line);
            int indent = continuationIndent(font);
            int textSpace = availableWidth - indent;
            int textX = x + indent;
            if (textWidth <= textSpace) {
                graphics.text(font, line, textX, y, 0xFFFFFFFF);
                return;
            }
            float scale = (float) textSpace / textWidth;
            var pose = graphics.pose();
            pose.pushMatrix();
            try {
                pose.translate(textX, y + (1.0F - scale) * 4.0F);
                pose.scale(scale, scale);
                graphics.text(font, line, 0, 0, 0xFFFFFFFF);
            } finally {
                pose.popMatrix();
            }
        }
    }
}
